#!/usr/bin/env python3
"""Compute on-demand CI build plans from git diff and Gradle module graph."""

from __future__ import annotations

import argparse
import json
import os
import re
import subprocess
import sys
from collections import deque
from dataclasses import dataclass, field
from pathlib import Path

ALL_PLATFORMS = ("android", "desktop", "js", "wasmJs", "macos", "ios")

SOURCE_SET_PLATFORMS: dict[str, tuple[str, ...]] = {
    "commonMain": ALL_PLATFORMS,
    "skikoMain": ("desktop", "js", "wasmJs", "macos", "ios"),
    "darwinMain": ("macos", "ios"),
    "macosMain": ("macos",),
    "macosArm64Main": ("macos",),
    "macosX64Main": ("macos",),
    "iosMain": ("ios",),
    "iosArm64Main": ("ios",),
    "iosSimulatorArm64Main": ("ios",),
    "iosX64Main": ("ios",),
    "desktopMain": ("desktop",),
    "webMain": ("js", "wasmJs"),
    "wasmJsMain": ("wasmJs",),
    "jsMain": ("js",),
    "androidMain": ("android",),
    "main": ("android",),
    "debug": ("android",),
    "release": ("android",),
    "benchmarkRelease": ("android",),
    "nonMinifiedRelease": ("android",),
}

TEST_SOURCE_SET_PLATFORMS: dict[str, tuple[str, ...]] = {
    "commonTest": ("desktop", "js", "wasmJs", "macos", "ios"),
    "skikoTest": ("desktop", "js", "wasmJs", "macos", "ios"),
    "darwinTest": ("macos", "ios"),
    "desktopTest": ("desktop",),
    "webTest": ("js", "wasmJs"),
    "wasmJsTest": ("wasmJs",),
    "jsTest": ("js",),
    "macosTest": ("macos",),
    "macosArm64Test": ("macos",),
    "iosTest": ("ios",),
    "iosSimulatorArm64Test": ("ios",),
    "androidTest": ("android",),
    "androidHostTest": ("android",),
}

GLOBAL_PREFIXES = (
    "build-logic/",
    "gradle/",
)

GLOBAL_FILES = {
    "build.gradle.kts",
    "settings.gradle.kts",
    "gradle.properties",
    "gradlew",
    "gradlew.bat",
    ".github/workflows/test.yml",
    ".github/scripts/affected.py",
}

EXCLUDED_MODULE_PREFIXES = (":docs:",)

ZERO_SHA = "0" * 40


@dataclass
class ModuleInfo:
    path: str  # e.g. ":miuix-ui", ":example:shared"
    rel_dir: str  # e.g. "miuix-ui", "example/shared"
    platforms: set[str] = field(default_factory=set)
    deps: set[str] = field(default_factory=set)
    test_platforms: set[str] = field(default_factory=set)
    is_android_app: bool = False
    is_android_test_module: bool = False


def to_camel_segment(segment: str) -> str:
    parts = re.split(r"[-_]", segment)
    if not parts:
        return segment
    return parts[0] + "".join(p[:1].upper() + p[1:] for p in parts[1:] if p)


def gradle_project_accessor(module_path: str) -> str:
    segments = [s for s in module_path.split(":") if s]
    return ".".join(to_camel_segment(s) for s in segments)


def dir_has_files(path: Path) -> bool:
    if not path.is_dir():
        return False
    for _, _, files in os.walk(path):
        if files:
            return True
    return False


def discover_modules(repo_root: Path) -> dict[str, ModuleInfo]:
    settings_path = repo_root / "settings.gradle.kts"
    settings_text = settings_path.read_text(encoding="utf-8")
    raw_modules = re.findall(r'include\(\s*"(:[^"]+)"\s*\)', settings_text)

    modules: dict[str, ModuleInfo] = {}
    accessor_to_module: dict[str, str] = {}

    for mod in raw_modules:
        if any(mod.startswith(prefix) for prefix in EXCLUDED_MODULE_PREFIXES):
            continue
        rel_dir = mod.lstrip(":").replace(":", "/")
        modules[mod] = ModuleInfo(path=mod, rel_dir=rel_dir)
        accessor_to_module[gradle_project_accessor(mod)] = mod

    for mod, info in modules.items():
        build_file = repo_root / info.rel_dir / "build.gradle.kts"
        if not build_file.is_file():
            continue
        text = build_file.read_text(encoding="utf-8")

        # Strip block and line comments to avoid matching commented-out dependencies/targets
        stripped = re.sub(r"/\*.*?\*/", "", text, flags=re.DOTALL)
        stripped = re.sub(r"//.*", "", stripped)

        if re.search(r"alias\(libs\.plugins\.androidApplication\)", stripped):
            info.is_android_app = True
            info.test_platforms.add("android")
        if re.search(r"alias\(libs\.plugins\.androidTest\)", stripped):
            info.is_android_test_module = True

        if re.search(r"^\s*(android|androidLibrary)\s*\{", stripped, re.MULTILINE):
            info.platforms.add("android")
        if re.search(r'jvm\(\s*"desktop"\s*\)', stripped):
            info.platforms.add("desktop")
        if re.search(r"\bmacos(Arm64|X64)\s*\(", stripped):
            info.platforms.add("macos")
        if re.search(r"\bios(Arm64|SimulatorArm64|X64)\s*\(", stripped):
            info.platforms.add("ios")
        if re.search(r"^\s*js\s*[\(\{]", stripped, re.MULTILINE):
            info.platforms.add("js")
        if re.search(r"^\s*wasmJs\s*[\(\{]", stripped, re.MULTILINE):
            info.platforms.add("wasmJs")

        for line in stripped.splitlines():
            # baselineProfile(...) wires baseline profile generation, not regular compilation/testing.
            if "baselineProfile" in line:
                continue
            for match in re.finditer(r"\bprojects\.([A-Za-z0-9_.]+)", line):
                accessor = match.group(1)
                dep = accessor_to_module.get(accessor)
                if dep and dep != mod:
                    info.deps.add(dep)
            for match in re.finditer(r'\bproject\(\s*"(:[^"]+)"\s*\)', line):
                dep = match.group(1)
                if dep in modules and dep != mod:
                    info.deps.add(dep)

        src_root = repo_root / info.rel_dir / "src"
        for src_set, plats in TEST_SOURCE_SET_PLATFORMS.items():
            if dir_has_files(src_root / src_set):
                for plat in plats:
                    if plat in info.platforms:
                        info.test_platforms.add(plat)

    return modules


def build_reverse_deps(modules: dict[str, ModuleInfo]) -> dict[str, set[str]]:
    rev: dict[str, set[str]] = {m: set() for m in modules}
    for mod, info in modules.items():
        for dep in info.deps:
            if dep in rev:
                rev[dep].add(mod)
    return rev


def transitive_deps(
    modules: dict[str, ModuleInfo], start: str, platform: str
) -> set[str]:
    visited: set[str] = set()
    queue = deque([start])
    while queue:
        cur = queue.popleft()
        if cur in visited:
            continue
        visited.add(cur)
        for dep in modules[cur].deps:
            if dep in modules and platform in modules[dep].platforms and dep not in visited:
                queue.append(dep)
    return visited


def resolve_changed_files(
    repo_root: Path,
    base: str | None,
    head: str | None,
    event: str = "pull_request",
) -> tuple[list[str] | None, str]:
    """Return (changed_files, reason). None means fallback to full build."""
    if not base or base == ZERO_SHA:
        return None, "missing or zero base SHA"

    head_ref = head or "HEAD"

    def git_exists(ref: str) -> bool:
        res = subprocess.run(
            ["git", "cat-file", "-e", f"{ref}^{{commit}}"],
            cwd=repo_root,
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL,
        )
        return res.returncode == 0

    if not git_exists(base) or not git_exists(head_ref):
        return None, f"commit not available locally ({base}..{head_ref})"

    if event == "push":
        ancestor = subprocess.run(
            ["git", "merge-base", "--is-ancestor", base, head_ref],
            cwd=repo_root,
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL,
        )
        if ancestor.returncode != 0:
            return None, f"non-linear/force push ({base} is not an ancestor of {head_ref})"
        diff_spec = f"{base}..{head_ref}"
    else:
        # Use merge-base diff (...) so PRs with an advancing target branch only inspect PR changes.
        diff_spec = f"{base}...{head_ref}"

    res = subprocess.run(
        ["git", "diff", "--name-only", diff_spec],
        cwd=repo_root,
        capture_output=True,
        text=True,
    )
    if res.returncode != 0:
        return None, f"git diff failed for {diff_spec}: {res.stderr.strip()}"

    files = [line.strip() for line in res.stdout.splitlines() if line.strip()]
    return files, f"git diff {diff_spec}"


def is_global_change(path: str) -> bool:
    if path in GLOBAL_FILES:
        return True
    return any(path.startswith(prefix) for prefix in GLOBAL_PREFIXES)


def match_module(
    path: str, modules: dict[str, ModuleInfo]
) -> tuple[str | None, str]:
    # Sort longest rel_dir first so ":example:shared" beats ":example" if ever present.
    for mod, info in sorted(
        modules.items(), key=lambda kv: len(kv[1].rel_dir), reverse=True
    ):
        prefix = info.rel_dir + "/"
        if path.startswith(prefix):
            return mod, path[len(prefix) :]
    return None, path


def select_tasks_for_platform(
    modules: dict[str, ModuleInfo],
    affected: set[str],
    platform: str,
    test_task_fn,
    compile_task_fn,
) -> list[str]:
    if not affected:
        return []

    tasks: list[str] = []
    covered: set[str] = set()

    # 1. Select test tasks for all affected modules that have tests on this platform.
    for mod in sorted(affected):
        info = modules[mod]
        if platform in info.test_platforms:
            task = test_task_fn(info)
            if task:
                tasks.append(task)
                covered.update(transitive_deps(modules, mod, platform))

    # 2. For affected modules not already covered transitively by a selected test task,
    #    compile only the maximal (leaf-most) uncovered modules so transitive deps compile once.
    uncovered = affected - covered
    if uncovered:
        covered_by_uncovered: set[str] = set()
        for mod in uncovered:
            deps = transitive_deps(modules, mod, platform) - {mod}
            covered_by_uncovered.update(deps)
        leaf_uncovered = sorted(uncovered - covered_by_uncovered)
        for mod in leaf_uncovered:
            task = compile_task_fn(modules[mod])
            if task:
                tasks.append(task)

    return sorted(set(tasks))


def compute_test_plan(
    repo_root: Path,
    changed_files: list[str] | None,
    force_full: bool = False,
) -> dict:
    modules = discover_modules(repo_root)
    rev_deps = build_reverse_deps(modules)

    full = force_full or changed_files is None
    reason = "full build requested" if force_full else "diff unavailable"

    if not full:
        assert changed_files is not None
        for path in changed_files:
            if is_global_change(path):
                full = True
                reason = f"global file changed: {path}"
                break

    run_planner_tests = changed_files is not None and any(
        f in (".github/scripts/affected.py", ".github/scripts/test_affected.py")
        for f in changed_files
    )

    if full:
        linux_matrix = [
            {"label": "spotlessCheck", "kind": "spotless", "tasks": "spotlessCheck"},
            {"label": "desktopTest", "kind": "desktop", "tasks": "desktopTest"},
            {
                "label": "assembleAndroidTest",
                "kind": "android",
                "tasks": "assembleAndroidTest",
            },
            {
                "label": "jsBrowserTest wasmJsBrowserTest",
                "kind": "web",
                "tasks": "jsBrowserTest wasmJsBrowserTest",
            },
        ]
        apple_matrix = [
            {
                "name": "macos",
                "label": "macOS",
                "sdk": "macosx",
                "tasks": "macosArm64Test",
            },
            {
                "name": "ios-sim",
                "label": "iOS Simulator",
                "sdk": "iphonesimulator",
                "tasks": "linkDebugTestIosSimulatorArm64",
            },
        ]
        return {
            "mode": "full",
            "reason": reason,
            "run_planner_tests": run_planner_tests,
            "run_linux": True,
            "linux_matrix": linux_matrix,
            "run_apple": True,
            "apple_matrix": apple_matrix,
        }

    assert changed_files is not None
    run_spotless = any(
        f.endswith((".kt", ".kts"))
        or f == ".editorconfig"
        or f.startswith("spotless/")
        for f in changed_files
    )

    # Track per-platform affected modules (with propagation for Main changes, local-only for Test changes).
    affected_by_platform: dict[str, set[str]] = {p: set() for p in ALL_PLATFORMS}

    def propagate(start_mod: str, platforms: set[str]) -> None:
        for plat in platforms:
            if plat not in modules[start_mod].platforms:
                continue
            queue = deque([start_mod])
            while queue:
                cur = queue.popleft()
                if cur in affected_by_platform[plat]:
                    continue
                if plat not in modules[cur].platforms:
                    continue
                affected_by_platform[plat].add(cur)
                for downstream in rev_deps.get(cur, ()):
                    if plat in modules[downstream].platforms:
                        queue.append(downstream)

    for path in changed_files:
        # Ignore documentation, workflow metadata outside GLOBAL_FILES, and native Xcode wrapper files
        # that are not compiled by test.yml.
        if path.startswith(("docs/", "example/ios/", ".github/")):
            continue

        mod, rel = match_module(path, modules)
        if mod is None:
            continue

        info = modules[mod]
        if rel.startswith("src/"):
            parts = rel.split("/")
            src_set = parts[1] if len(parts) > 1 else ""
            if src_set in TEST_SOURCE_SET_PLATFORMS:
                for plat in TEST_SOURCE_SET_PLATFORMS[src_set]:
                    if plat in info.platforms:
                        affected_by_platform[plat].add(mod)
            elif src_set in SOURCE_SET_PLATFORMS:
                propagate(mod, set(SOURCE_SET_PLATFORMS[src_set]))
            else:
                # Unknown source set: conservatively affect all platforms of this module.
                propagate(mod, set(info.platforms))
        else:
            # Module build.gradle.kts, resources, proguard, etc.: affect all platforms of this module.
            propagate(mod, set(info.platforms))

    desktop_tasks = select_tasks_for_platform(
        modules,
        affected_by_platform["desktop"],
        "desktop",
        test_task_fn=lambda m: f"{m.path}:desktopTest",
        compile_task_fn=lambda m: f"{m.path}:compileKotlinDesktop",
    )

    def android_test_task(m: ModuleInfo) -> str | None:
        if m.is_android_app:
            return f"{m.path}:assembleAndroidTest"
        return None

    def android_compile_task(m: ModuleInfo) -> str | None:
        if m.is_android_app or m.is_android_test_module:
            return f"{m.path}:assemble"
        return f"{m.path}:compileAndroidMain"

    android_tasks = select_tasks_for_platform(
        modules,
        affected_by_platform["android"],
        "android",
        test_task_fn=android_test_task,
        compile_task_fn=android_compile_task,
    )

    js_tasks = select_tasks_for_platform(
        modules,
        affected_by_platform["js"],
        "js",
        test_task_fn=lambda m: f"{m.path}:jsBrowserTest",
        compile_task_fn=lambda m: f"{m.path}:compileKotlinJs",
    )
    wasm_tasks = select_tasks_for_platform(
        modules,
        affected_by_platform["wasmJs"],
        "wasmJs",
        test_task_fn=lambda m: f"{m.path}:wasmJsBrowserTest",
        compile_task_fn=lambda m: f"{m.path}:compileKotlinWasmJs",
    )
    web_tasks = sorted(set(js_tasks + wasm_tasks))

    macos_tasks = select_tasks_for_platform(
        modules,
        affected_by_platform["macos"],
        "macos",
        test_task_fn=lambda m: f"{m.path}:macosArm64Test",
        compile_task_fn=lambda m: f"{m.path}:compileKotlinMacosArm64",
    )
    ios_tasks = select_tasks_for_platform(
        modules,
        affected_by_platform["ios"],
        "ios",
        test_task_fn=lambda m: f"{m.path}:linkDebugTestIosSimulatorArm64",
        compile_task_fn=lambda m: f"{m.path}:compileKotlinIosSimulatorArm64",
    )

    linux_matrix: list[dict[str, str]] = []
    if run_spotless:
        linux_matrix.append(
            {"label": "spotlessCheck", "kind": "spotless", "tasks": "spotlessCheck"}
        )
    if desktop_tasks:
        linux_matrix.append(
            {
                "label": "desktopTest",
                "kind": "desktop",
                "tasks": " ".join(desktop_tasks),
            }
        )
    if android_tasks:
        linux_matrix.append(
            {
                "label": "assembleAndroidTest",
                "kind": "android",
                "tasks": " ".join(android_tasks),
            }
        )
    if web_tasks:
        linux_matrix.append(
            {
                "label": "jsBrowserTest wasmJsBrowserTest",
                "kind": "web",
                "tasks": " ".join(web_tasks),
            }
        )

    apple_matrix: list[dict[str, str]] = []
    if macos_tasks:
        apple_matrix.append(
            {
                "name": "macos",
                "label": "macOS",
                "sdk": "macosx",
                "tasks": " ".join(macos_tasks),
            }
        )
    if ios_tasks:
        apple_matrix.append(
            {
                "name": "ios-sim",
                "label": "iOS Simulator",
                "sdk": "iphonesimulator",
                "tasks": " ".join(ios_tasks),
            }
        )

    return {
        "mode": "scoped",
        "reason": f"scoped to {len(changed_files)} changed file(s)",
        "run_planner_tests": run_planner_tests,
        "run_linux": bool(linux_matrix),
        "linux_matrix": linux_matrix,
        "run_apple": bool(apple_matrix),
        "apple_matrix": apple_matrix,
    }


def write_github_output(output_path: str, plan: dict) -> None:
    with open(output_path, "a", encoding="utf-8") as fh:
        fh.write(f"mode={plan['mode']}\n")
        fh.write(
            f"run_planner_tests={'true' if plan['run_planner_tests'] else 'false'}\n"
        )
        fh.write(f"run_linux={'true' if plan['run_linux'] else 'false'}\n")
        fh.write(
            f"linux_matrix={json.dumps(plan['linux_matrix'], separators=(',', ':'))}\n"
        )
        fh.write(f"run_apple={'true' if plan['run_apple'] else 'false'}\n")
        fh.write(
            f"apple_matrix={json.dumps(plan['apple_matrix'], separators=(',', ':'))}\n"
        )


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo-root", default=".", help="Path to git repository root")
    parser.add_argument(
        "--event",
        choices=("pull_request", "push"),
        default="pull_request",
        help="GitHub event type controlling git diff semantics",
    )
    parser.add_argument("--base", default="", help="Base commit SHA")
    parser.add_argument("--head", default="HEAD", help="Head commit SHA")
    parser.add_argument(
        "--full", action="store_true", help="Force a full build plan (all targets)"
    )
    parser.add_argument(
        "--files",
        nargs="*",
        default=None,
        help="Explicit list of changed files (for testing instead of git diff)",
    )
    parser.add_argument(
        "--github-output",
        default=os.environ.get("GITHUB_OUTPUT", ""),
        help="Path to GITHUB_OUTPUT file",
    )
    args = parser.parse_args()

    repo_root = Path(args.repo_root).resolve()

    if args.full:
        changed_files: list[str] | None = None
        diff_note = "forced full"
    elif args.files is not None:
        changed_files = args.files
        diff_note = "explicit file list"
    else:
        changed_files, diff_note = resolve_changed_files(
            repo_root, args.base, args.head, event=args.event
        )

    plan = compute_test_plan(repo_root, changed_files, force_full=args.full)
    print(f"[affected] source={diff_note} mode={plan['mode']} ({plan['reason']})")
    print(json.dumps(plan, indent=2))

    if args.github_output:
        write_github_output(args.github_output, plan)

    return 0


if __name__ == "__main__":
    sys.exit(main())
