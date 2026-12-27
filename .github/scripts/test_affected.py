#!/usr/bin/env python3
"""Unit tests for .github/scripts/affected.py against the real Miuix repo graph."""

from __future__ import annotations

import sys
import unittest
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parent
REPO_ROOT = SCRIPTS_DIR.parent.parent
sys.path.insert(0, str(SCRIPTS_DIR))

import affected  # noqa: E402


def tasks_by_kind(plan: dict) -> dict[str, str]:
    out: dict[str, str] = {}
    for entry in plan["linux_matrix"]:
        out[entry["kind"]] = entry["tasks"]
    for entry in plan["apple_matrix"]:
        out[entry["name"]] = entry["tasks"]
    return out


class AffectedPlanTests(unittest.TestCase):
    def test_module_discovery_matches_expected_graph(self) -> None:
        modules = affected.discover_modules(REPO_ROOT)
        self.assertIn(":miuix-ui", modules)
        self.assertIn(":miuix-nav", modules)
        self.assertIn(":miuix-window", modules)
        self.assertIn(":example:shared", modules)
        self.assertNotIn(":docs:demo", modules)

        self.assertEqual(modules[":miuix-window"].platforms, {"desktop"})
        self.assertEqual(modules[":example:macos"].platforms, {"macos"})
        self.assertEqual(modules[":example:web"].platforms, {"wasmJs"})
        self.assertEqual(modules[":example:android"].platforms, {"android"})
        self.assertIn(":miuix-squircle", modules[":miuix-nav"].deps)
        self.assertIn(":miuix-nav", modules[":example:shared"].deps)
        self.assertEqual(
            modules[":miuix-nav"].test_platforms,
            {"desktop", "js", "wasmJs", "macos", "ios"},
        )

    def test_pr557_nav_common_main_and_desktop_test(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            [
                "miuix-nav/src/commonMain/kotlin/top/yukonga/miuix/kmp/nav/Nav.kt",
                "miuix-nav/src/desktopTest/kotlin/top/yukonga/miuix/kmp/nav/NavTest.kt",
                "docs/components/nav.md",
            ],
        )
        self.assertEqual(plan["mode"], "scoped")
        tasks = tasks_by_kind(plan)
        self.assertEqual(tasks["spotless"], "spotlessCheck")
        self.assertEqual(
            tasks["desktop"],
            ":example:desktop-nucleus:compileKotlinDesktop :example:desktop:compileKotlinDesktop :miuix-nav:desktopTest",
        )
        self.assertEqual(tasks["android"], ":example:android:assembleAndroidTest")
        self.assertEqual(
            tasks["web"],
            ":example:shared:compileKotlinJs :example:web:compileKotlinWasmJs :miuix-nav:jsBrowserTest :miuix-nav:wasmJsBrowserTest",
        )
        self.assertEqual(
            tasks["macos"],
            ":example:macos:compileKotlinMacosArm64 :miuix-nav:macosArm64Test",
        )
        self.assertEqual(
            tasks["ios-sim"],
            ":example:shared:compileKotlinIosSimulatorArm64 :miuix-nav:linkDebugTestIosSimulatorArm64",
        )

    def test_desktop_only_module_skips_apple_android_web(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            ["miuix-window/src/desktopMain/kotlin/Window.kt"],
        )
        self.assertTrue(plan["run_linux"])
        self.assertFalse(plan["run_apple"])
        tasks = tasks_by_kind(plan)
        self.assertEqual(
            set(tasks.keys()),
            {"spotless", "desktop"},
        )
        self.assertEqual(
            tasks["desktop"],
            ":example:desktop:compileKotlinDesktop :miuix-window:desktopTest",
        )

    def test_android_main_only_skips_desktop_web_apple(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            ["miuix-ui/src/androidMain/kotlin/AndroidUi.kt"],
        )
        self.assertTrue(plan["run_linux"])
        self.assertFalse(plan["run_apple"])
        tasks = tasks_by_kind(plan)
        self.assertEqual(set(tasks.keys()), {"spotless", "android"})
        self.assertEqual(tasks["android"], ":example:android:assembleAndroidTest")

    def test_skiko_main_skips_android(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            ["miuix-nav/src/skikoMain/kotlin/NavSkiko.kt"],
        )
        tasks = tasks_by_kind(plan)
        self.assertNotIn("android", tasks)
        self.assertIn("desktop", tasks)
        self.assertIn("web", tasks)
        self.assertIn("macos", tasks)
        self.assertIn("ios-sim", tasks)

    def test_macos_main_only_runs_only_macos_apple_job(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            ["miuix-glass/src/macosMain/kotlin/GlassMac.kt"],
        )
        self.assertTrue(plan["run_apple"])
        tasks = tasks_by_kind(plan)
        self.assertEqual(set(tasks.keys()), {"spotless", "macos"})
        self.assertEqual(
            tasks["macos"],
            ":example:macos:compileKotlinMacosArm64 :miuix-glass:macosArm64Test",
        )

    def test_ios_main_only_runs_only_ios_apple_job(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            ["miuix-glass/src/iosMain/kotlin/GlassIos.kt"],
        )
        self.assertTrue(plan["run_apple"])
        tasks = tasks_by_kind(plan)
        self.assertEqual(set(tasks.keys()), {"spotless", "ios-sim"})
        self.assertEqual(
            tasks["ios-sim"],
            ":example:shared:compileKotlinIosSimulatorArm64 :miuix-glass:linkDebugTestIosSimulatorArm64",
        )

    def test_darwin_main_runs_both_apple_jobs_only(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            ["miuix-blur/src/darwinMain/kotlin/BlurDarwin.kt"],
        )
        tasks = tasks_by_kind(plan)
        self.assertEqual(set(tasks.keys()), {"spotless", "macos", "ios-sim"})
        self.assertEqual(
            tasks["macos"],
            ":example:macos:compileKotlinMacosArm64 :miuix-glass:macosArm64Test",
        )
        self.assertEqual(
            tasks["ios-sim"],
            ":example:shared:compileKotlinIosSimulatorArm64 :miuix-glass:linkDebugTestIosSimulatorArm64",
        )

    def test_common_test_only_does_not_propagate_downstream(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            ["miuix-ui/src/commonTest/kotlin/UiTest.kt"],
        )
        tasks = tasks_by_kind(plan)
        self.assertEqual(
            set(tasks.keys()),
            {"spotless", "desktop", "web", "macos", "ios-sim"},
        )
        self.assertEqual(tasks["desktop"], ":miuix-ui:desktopTest")
        self.assertEqual(tasks["macos"], ":miuix-ui:macosArm64Test")
        self.assertEqual(tasks["ios-sim"], ":miuix-ui:linkDebugTestIosSimulatorArm64")

    def test_desktop_test_only_runs_single_module_desktop_test(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            ["miuix-glass/src/desktopTest/kotlin/GlassTest.kt"],
        )
        self.assertFalse(plan["run_apple"])
        tasks = tasks_by_kind(plan)
        self.assertEqual(set(tasks.keys()), {"spotless", "desktop"})
        self.assertEqual(tasks["desktop"], ":miuix-glass:desktopTest")

    def test_web_main_only_runs_web_tasks(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            ["miuix-glass/src/webMain/kotlin/GlassWeb.kt"],
        )
        self.assertFalse(plan["run_apple"])
        tasks = tasks_by_kind(plan)
        self.assertEqual(set(tasks.keys()), {"spotless", "web"})
        self.assertEqual(
            tasks["web"],
            ":example:shared:compileKotlinJs :example:web:compileKotlinWasmJs :miuix-glass:jsBrowserTest :miuix-glass:wasmJsBrowserTest",
        )

    def test_global_change_forces_full_plan(self) -> None:
        for path in [
            "gradle/libs.versions.toml",
            "build-logic/src/main/kotlin/BuildConfig.kt",
            "settings.gradle.kts",
            ".github/workflows/test.yml",
            ".github/scripts/affected.py",
        ]:
            plan = affected.compute_test_plan(REPO_ROOT, [path])
            self.assertEqual(plan["mode"], "full", msg=f"expected full for {path}")
            tasks = tasks_by_kind(plan)
            self.assertEqual(tasks["desktop"], "desktopTest")
            self.assertEqual(tasks["android"], "assembleAndroidTest")
            self.assertEqual(tasks["web"], "jsBrowserTest wasmJsBrowserTest")
            self.assertEqual(tasks["macos"], "macosArm64Test")
            self.assertEqual(tasks["ios-sim"], "linkDebugTestIosSimulatorArm64")

    def test_baselineprofile_only_runs_baselineprofile_android(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            ["baselineprofile/src/main/java/top/yukonga/baselineprofile/Gen.kt"],
        )
        self.assertFalse(plan["run_apple"])
        tasks = tasks_by_kind(plan)
        self.assertEqual(set(tasks.keys()), {"spotless", "android"})
        self.assertEqual(tasks["android"], ":baselineprofile:assemble")

    def test_non_kotlin_resource_change_skips_spotless(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            ["example/macos/resources/Miuix.icns"],
        )
        self.assertFalse(plan["run_linux"])
        self.assertTrue(plan["run_apple"])
        self.assertFalse(plan["run_planner_tests"])
        tasks = tasks_by_kind(plan)
        self.assertEqual(set(tasks.keys()), {"macos"})
        self.assertEqual(tasks["macos"], ":example:macos:compileKotlinMacosArm64")

    def test_spotless_config_triggers_spotless_only(self) -> None:
        for path in [".editorconfig", "spotless/copyright.txt"]:
            plan = affected.compute_test_plan(REPO_ROOT, [path])
            self.assertEqual(plan["mode"], "scoped")
            self.assertFalse(plan["run_apple"])
            self.assertEqual(tasks_by_kind(plan), {"spotless": "spotlessCheck"})

    def test_planner_test_change_runs_planner_tests_without_full_build(self) -> None:
        plan = affected.compute_test_plan(
            REPO_ROOT,
            [".github/scripts/test_affected.py"],
        )
        self.assertEqual(plan["mode"], "scoped")
        self.assertTrue(plan["run_planner_tests"])
        self.assertFalse(plan["run_linux"])
        self.assertFalse(plan["run_apple"])

    def test_force_push_falls_back_to_full(self) -> None:
        # HEAD is not an ancestor of HEAD~1, simulating a history-rewriting force push.
        files, reason = affected.resolve_changed_files(
            REPO_ROOT, base="HEAD", head="HEAD~1", event="push"
        )
        self.assertIsNone(files)
        self.assertIn("non-linear/force push", reason)


if __name__ == "__main__":
    unittest.main()
