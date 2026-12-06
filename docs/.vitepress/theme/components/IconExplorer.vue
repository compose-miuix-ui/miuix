<template>
  <div class="icon-explorer">
    <div class="icon-explorer-toolbar">
      <div class="icon-explorer-search" @click="onSearchSurfaceClick">
        <svg class="icon-explorer-search-icon" viewBox="0 0 24 24" aria-hidden="true">
          <path
            d="M10.5 3a7.5 7.5 0 1 0 4.55 13.46l4.74 4.75 1.42-1.42-4.75-4.74A7.5 7.5 0 0 0 10.5 3Zm0 2a5.5 5.5 0 1 1 0 11 5.5 5.5 0 0 1 0-11Z"
            fill="currentColor"
          />
        </svg>
        <input
          ref="searchInput"
          v-model="query"
          type="search"
          :placeholder="t.searchPlaceholder"
          :aria-label="t.searchPlaceholder"
          @keydown.esc.prevent="clearQuery"
        />
        <button
          v-if="query"
          class="icon-explorer-clear"
          type="button"
          :aria-label="t.clear"
          @click="clearQuery"
        >
          <svg viewBox="0 0 20 20" aria-hidden="true">
            <circle cx="10" cy="10" r="10" fill="currentColor" opacity="0.3" />
            <path
              d="M6.7 6.7 13.3 13.3M13.3 6.7 6.7 13.3"
              fill="none"
              stroke="var(--miuix-color-surface-container-high)"
              stroke-linecap="round"
              stroke-width="1.5"
            />
          </svg>
        </button>
      </div>

      <div class="icon-explorer-weight">
        <div class="icon-explorer-weight-track" :style="{ '--weight-fill': weightFill }">
          <span
            v-for="(weight, index) in weights"
            :key="weight.label"
            class="icon-explorer-weight-point"
            :class="{ 'is-filled': index <= activeIndex }"
            :style="{ left: pointOffset(index) }"
            :title="`${weight.label} · ${weight.value}f`"
          />
          <input
            ref="sliderRef"
            id="icon-explorer-weight-slider"
            :value="activeIndex"
            type="range"
            min="0"
            :max="maxWeightIndex"
            step="1"
            :aria-label="t.weight"
            :aria-valuetext="weightAriaText"
            @input="onWeightInput"
          />
        </div>
        <span class="icon-explorer-weight-value">{{ weightLabel }}</span>
      </div>
    </div>

    <div class="icon-explorer-status" aria-live="polite">
      <span>{{ statusText }}</span>
      <span v-if="copied" class="icon-explorer-copied">{{ copied }}</span>
    </div>

    <p v-if="status === 'loading'" class="icon-explorer-message">{{ t.loading }}</p>
    <p v-else-if="status === 'error'" class="icon-explorer-message icon-explorer-error">
      {{ t.error }}
    </p>
    <template v-else>
      <p v-if="!results.length" class="icon-explorer-message">{{ t.noResults }}</p>
      <template v-else>
        <template v-for="group in displayGroups" :key="group.letter ?? 'search'">
          <h3 v-if="group.letter" class="icon-explorer-group-title">{{ group.letter }}</h3>
          <div class="icon-explorer-grid">
            <button
              v-for="item in group.items"
              :key="item.name"
              class="icon-explorer-item"
              :class="{ 'is-alias-match': !!item.matchedAlias }"
              type="button"
              :title="`${t.openIcon}: ${item.name}`"
              @click="openIcon(item.name, $event)"
              @contextmenu.prevent="copyName(item.name)"
            >
              <img
                class="icon-explorer-icon"
                :src="iconSrc(item.name)"
                :alt="item.name"
                width="32"
                height="32"
                loading="lazy"
              />
              <span class="icon-explorer-name">
                <template v-for="(part, index) in highlightParts(item)" :key="index">
                  <mark v-if="part.hit" class="icon-explorer-hit">{{ part.text }}</mark>
                  <template v-else>{{ part.text }}</template>
                </template>
              </span>
            </button>
          </div>
        </template>
      </template>
    </template>

    <Teleport to="body">
      <div
        v-if="selectedIcon"
        class="icon-explorer-modal"
        role="dialog"
        aria-modal="true"
        :aria-label="selectedIcon"
        @click.self="closeModal"
      >
        <div ref="dialogRef" class="icon-explorer-dialog" tabindex="-1">
          <div class="icon-explorer-dialog-header">
            <div>
              <div class="icon-explorer-dialog-title">{{ selectedIcon }}</div>
            </div>
            <div class="icon-explorer-dialog-actions">
              <span v-if="copied" class="icon-explorer-dialog-copied">{{ copied }}</span>
              <button
                ref="closeButton"
                type="button"
                class="icon-explorer-dialog-close"
                :aria-label="t.close"
                @click="closeModal"
              >
                ×
              </button>
            </div>
          </div>

          <div v-if="enlargedWeight" class="icon-explorer-enlarged">
            <button type="button" class="icon-explorer-back" @click="enlargedWeight = null">
              ← {{ t.back }}
            </button>
            <img
              class="icon-explorer-large-icon"
              :src="weightIconSrc(enlargedWeight)"
              :alt="`${selectedIcon} ${enlargedWeight.label}`"
            />
            <div class="icon-explorer-large-label">
              {{ enlargedWeight.label }} · {{ enlargedWeight.value }}f
            </div>
          </div>

          <div v-else class="icon-explorer-weight-grid">
            <button
              v-for="weight in presets"
              :key="weight.label"
              type="button"
              class="icon-explorer-weight-card"
              :title="t.clickToEnlarge"
              @click="enlargedWeight = weight"
            >
              <img
                :src="weightIconSrc(weight)"
                :alt="`${selectedIcon} ${weight.label}`"
                width="48"
                height="48"
              />
              <span>{{ weight.label }}</span>
              <span class="icon-explorer-weight-card-value">{{ weight.value }}f</span>
            </button>
          </div>

          <div v-if="aliases.length" class="icon-explorer-alias-tags">
            <span
              v-for="alias in aliases"
              :key="alias"
              class="icon-explorer-alias-tag"
              :class="{ 'is-style': alias === 'filled' || alias === 'outlined' }"
            >
              {{ alias }}
            </span>
          </div>

          <div class="icon-explorer-copy-list">
            <div class="icon-explorer-copy-row">
              <span class="icon-explorer-copy-content">{{ selectedIcon }}</span>
              <button
                type="button"
                class="icon-explorer-copy-action"
                @click="copyName(selectedIcon)"
              >
                {{ t.copy }}
              </button>
            </div>
            <div class="icon-explorer-copy-row">
              <span class="icon-explorer-copy-content">MiuixIcons.Symbol.{{ selectedIcon }}</span>
              <button type="button" class="icon-explorer-copy-action" @click="copyFullName">
                {{ t.copy }}
              </button>
            </div>
            <div class="icon-explorer-copy-row">
              <span class="icon-explorer-copy-content">
                {{ svgCode || (svgLoading ? t.svgLoading : "") }}
              </span>
              <button
                type="button"
                class="icon-explorer-copy-action"
                :disabled="!svgCode"
                @click="copySvg"
              >
                {{ t.copy }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from "vue";
import { useData, withBase } from "vitepress";
import { iconAliases } from "../data/iconAliases";

interface WeightPreset {
  label?: string;
  folder: string;
  value: number;
  preset?: boolean;
}

interface IconManifest {
  weights: WeightPreset[];
  icons: string[];
  styles?: Record<string, "filled" | "outlined" | null>;
}

interface IconResult {
  name: string;
  matchedAlias: string;
}

interface IconGroup {
  letter: string | null;
  items: IconResult[];
}

const { lang } = useData();

const t = computed(() =>
  lang.value === "zh_CN"
    ? {
        searchPlaceholder: "搜索图标……",
        clear: "清除搜索",
        weight: "字重",
        openIcon: "查看图标",
        copy: "复制",
        copied: "已复制",
        copyFailed: "复制失败",
        close: "关闭",
        back: "返回字重列表",
        clickToEnlarge: "点击放大",
        loading: "正在加载图标…",
        svgLoading: "正在加载 SVG…",
        error: "图标列表加载失败，请尝试运行 ./gradlew :docs:iconGen:generateIcons 重新生成。",
        noResults: "没有找到匹配的图标",
        resultCount: (count: number) => `${count} 个图标`,
      }
    : {
        searchPlaceholder: "Search icons……",
        clear: "Clear search",
        weight: "Weight",
        openIcon: "View icon",
        copy: "Copy",
        copied: "Copied",
        copyFailed: "Copy failed",
        close: "Close",
        back: "Back to weights",
        clickToEnlarge: "Click to enlarge",
        loading: "Loading icons…",
        svgLoading: "Loading SVG…",
        error: "Could not load the icon list. Try running ./gradlew :docs:iconGen:generateIcons.",
        noResults: "No matching icons found",
        resultCount: (count: number) => `${count} icon${count === 1 ? "" : "s"}`,
      },
);

const status = ref<"loading" | "ready" | "error">("loading");
const manifest = ref<IconManifest>({ weights: [], icons: [] });
const query = ref("");
const activeIndex = ref(0);
const renderIndex = ref(0);
const copied = ref("");
const searchInput = ref<HTMLInputElement | null>(null);
const sliderRef = ref<HTMLInputElement | null>(null);
const trackWidth = ref(0);
const selectedIcon = ref("");
const svgCode = ref("");
const svgLoading = ref(false);
const enlargedWeight = ref<WeightPreset | null>(null);
const closeButton = ref<HTMLButtonElement | null>(null);
const dialogRef = ref<HTMLDivElement | null>(null);
let copyTimer: number | undefined;
let renderTimer: number | undefined;
let resizeObserver: ResizeObserver | undefined;
let svgRequestId = 0;
let openerElement: HTMLElement | null = null;

const normalize = (value: string) =>
  value.toLowerCase().replace(/[^a-z0-9\u4e00-\u9fff]/g, "");

const normalizedQuery = computed(() => normalize(query.value.trim()));
const weights = computed(() => manifest.value.weights);
const presets = computed(() => weights.value.filter((weight) => weight.preset));
const iconStyles = computed(() => manifest.value.styles ?? {});
const aliases = computed(() => {
  const base = iconAliases[selectedIcon.value] ?? [];
  const style = iconStyles.value[selectedIcon.value];
  return style ? base.concat(style) : base;
});
const maxWeightIndex = computed(() => Math.max(weights.value.length - 1, 0));
const currentWeight = computed<WeightPreset>(
  () =>
    weights.value[renderIndex.value] ?? {
      label: "Regular",
      folder: "w330",
      value: 330,
    },
);
const activeWeight = computed(() => weights.value[activeIndex.value] ?? currentWeight.value);
const weightLabel = computed(
  () => `${activeWeight.value.label} · ${activeWeight.value.value}f`,
);
const weightAriaText = computed(() => `${weightLabel.value}`);
const thumbSize = ref(30);

function pointOffset(index: number) {
  const count = weights.value.length;
  const width = trackWidth.value;
  const thumb = thumbSize.value;
  if (count <= 1 || width <= 0) return "0px";
  return `${thumb / 2 + (index / (count - 1)) * (width - thumb)}px`;
}

const weightFill = computed(() => pointOffset(activeIndex.value));

const results = computed<IconResult[]>(() => {
  const needle = normalizedQuery.value;
  const byName: IconResult[] = [];
  const byAlias: IconResult[] = [];

  for (const name of manifest.value.icons) {
    if (!needle || normalize(name).includes(needle)) {
      byName.push({ name, matchedAlias: "" });
      continue;
    }
    const style = iconStyles.value[name];
    const terms = style ? (iconAliases[name] ?? []).concat(style) : iconAliases[name] ?? [];
    const alias = terms.find((term) => normalize(term).includes(needle));
    if (alias) byAlias.push({ name, matchedAlias: alias });
  }

  byName.sort((a, b) => a.name.localeCompare(b.name));
  byAlias.sort((a, b) => a.name.localeCompare(b.name));
  return byName.concat(byAlias);
});

const displayGroups = computed<IconGroup[]>(() => {
  if (normalizedQuery.value) return [{ letter: null, items: results.value }];
  const groups = new Map<string, IconResult[]>();
  results.value.forEach((item) => {
    const letter = item.name.charAt(0).toUpperCase();
    const list = groups.get(letter) ?? [];
    list.push(item);
    groups.set(letter, list);
  });
  return [...groups.entries()]
    .sort(([a], [b]) => a.localeCompare(b))
    .map(([letter, items]) => ({ letter, items }));
});

const statusText = computed(() => {
  if (status.value !== "ready") return "";
  return t.value.resultCount(results.value.length);
});

function highlightParts(item: IconResult) {
  const name = item.name;
  const needle = normalizedQuery.value;
  if (item.matchedAlias || !needle) return [{ text: name, hit: false }];

  const index = normalize(name).indexOf(needle);
  if (index < 0) return [{ text: name, hit: false }];

  return [
    { text: name.slice(0, index), hit: false },
    { text: name.slice(index, index + needle.length), hit: true },
    { text: name.slice(index + needle.length), hit: false },
  ].filter((part) => part.text.length > 0);
}

function iconSrc(name: string) {
  return withBase(`/icons/symbol/${currentWeight.value.folder}/${name}.svg`);
}

function weightIconSrc(weight: WeightPreset, name = selectedIcon.value) {
  return withBase(`/icons/symbol/${weight.folder}/${name}.svg`);
}

const FOCUSABLE_SELECTOR =
  'a[href], button:not([disabled]), input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])';

function focusableInDialog(): HTMLElement[] {
  const dialog = dialogRef.value;
  if (!dialog) return [];
  return Array.from(dialog.querySelectorAll<HTMLElement>(FOCUSABLE_SELECTOR)).filter(
    (element) => element.getClientRects().length > 0,
  );
}

function openIcon(name: string, event?: MouseEvent) {
  const target = event?.currentTarget;
  const active = document.activeElement;
  openerElement =
    target instanceof HTMLElement
      ? target
      : active instanceof HTMLElement
        ? active
        : null;
  selectedIcon.value = name;
  enlargedWeight.value = null;
  nextTick(() => closeButton.value?.focus());
}

function closeModal() {
  const opener = openerElement;
  openerElement = null;
  selectedIcon.value = "";
  enlargedWeight.value = null;
  nextTick(() => {
    if (opener?.isConnected) opener.focus();
  });
}

function clearQuery() {
  query.value = "";
  searchInput.value?.blur();
}

function onSearchSurfaceClick(event: MouseEvent) {
  const target = event.target;
  if (target instanceof Element && target.closest(".icon-explorer-clear")) return;
  searchInput.value?.focus();
}

function updateTrackWidth() {
  const slider = sliderRef.value;
  if (!slider) return;
  trackWidth.value = slider.clientWidth;
  const cssThumb = Number.parseFloat(
    getComputedStyle(slider).getPropertyValue("--icon-explorer-thumb-size"),
  );
  if (Number.isFinite(cssThumb) && cssThumb > 0) thumbSize.value = cssThumb;
}

function onWeightInput(event: Event) {
  updateTrackWidth();
  activeIndex.value = Number((event.target as HTMLInputElement).value);
  window.clearTimeout(renderTimer);
  renderTimer = window.setTimeout(() => {
    renderIndex.value = activeIndex.value;
  }, 120);
}

function flashCopied(message: string) {
  copied.value = message;
  window.clearTimeout(copyTimer);
  copyTimer = window.setTimeout(() => {
    copied.value = "";
  }, 2000);
}

function sanitizeSvg(text: string) {
  return text
    .replace(/<style>[\s\S]*?<\/style>/, "")
    .replace(/fill="var\(--icon-color\)"/g, 'fill="currentColor"')
    .trim();
}

async function loadSvgCode() {
  const requestId = ++svgRequestId;
  const name = selectedIcon.value;
  const weight = enlargedWeight.value ?? currentWeight.value;

  if (!name) {
    svgLoading.value = false;
    svgCode.value = "";
    return;
  }

  svgCode.value = "";
  svgLoading.value = true;
  try {
    const response = await fetch(weightIconSrc(weight, name));
    const text = response.ok ? await response.text() : "";
    if (requestId !== svgRequestId) return;
    svgCode.value = text ? sanitizeSvg(text) : "";
  } catch {
    if (requestId !== svgRequestId) return;
    svgCode.value = "";
  } finally {
    if (requestId === svgRequestId) svgLoading.value = false;
  }
}

async function copyText(text: string) {
  try {
    await navigator.clipboard.writeText(text);
    flashCopied(t.value.copied);
  } catch {
    flashCopied(t.value.copyFailed);
  }
}

function copyFullName() {
  void copyText(`MiuixIcons.Symbol.${selectedIcon.value}`);
}

function copyName(name: string) {
  void copyText(name);
}

function copySvg() {
  if (!svgCode.value) return;
  void copyText(svgCode.value);
}

function onKeydown(event: KeyboardEvent) {
  if (!selectedIcon.value) return;

  if (event.key === "Escape") {
    event.preventDefault();
    if (enlargedWeight.value) enlargedWeight.value = null;
    else closeModal();
    return;
  }

  if (event.key !== "Tab") return;

  const dialog = dialogRef.value;
  if (!dialog) return;

  const focusable = focusableInDialog();
  if (!focusable.length) {
    event.preventDefault();
    dialog.focus();
    return;
  }

  const first = focusable[0];
  const last = focusable[focusable.length - 1];
  const active = document.activeElement;

  if (!(active instanceof HTMLElement) || !dialog.contains(active)) {
    event.preventDefault();
    (event.shiftKey ? last : first).focus();
    return;
  }

  if (event.shiftKey && active === first) {
    event.preventDefault();
    last.focus();
  } else if (!event.shiftKey && active === last) {
    event.preventDefault();
    first.focus();
  }
}

watch(selectedIcon, (name) => {
  document.body.style.overflow = name ? "hidden" : "";
});

watch([selectedIcon, currentWeight, enlargedWeight], () => {
  void loadSvgCode();
});

onMounted(async () => {
  window.addEventListener("keydown", onKeydown);
  window.addEventListener("resize", updateTrackWidth);
  if (sliderRef.value) {
    updateTrackWidth();
    resizeObserver = new ResizeObserver(updateTrackWidth);
    resizeObserver.observe(sliderRef.value);
  }
  try {
    const response = await fetch(withBase("/icons/symbol/manifest.json"));
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    const data = (await response.json()) as IconManifest;
    manifest.value = data;
    const regularIndex = data.weights.findIndex((weight) => weight.label === "Regular");
    activeIndex.value = regularIndex >= 0 ? regularIndex : 0;
    renderIndex.value = activeIndex.value;
    await nextTick();
    if (sliderRef.value) sliderRef.value.value = String(activeIndex.value);
    status.value = "ready";
  } catch {
    status.value = "error";
  }
});

onUnmounted(() => {
  window.removeEventListener("keydown", onKeydown);
  window.removeEventListener("resize", updateTrackWidth);
  resizeObserver?.disconnect();
  window.clearTimeout(renderTimer);
  window.clearTimeout(copyTimer);
  document.body.style.overflow = "";
});
</script>

<style scoped>
.icon-explorer {
  --icon-explorer-card: var(--vp-c-bg-soft);
  --icon-explorer-border: var(--vp-c-divider);
  --icon-explorer-control-height: 30px;
  --icon-explorer-search-height: 34px;
  --icon-explorer-thumb-size: 30px;
  margin: 24px 0 8px;
}

.icon-explorer-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 16px 24px;
  align-items: center;
  justify-content: space-between;
}

.icon-explorer-search {
  display: flex;
  flex: 1 1 260px;
  gap: 6px;
  align-items: center;
  max-width: 420px;
  height: var(--icon-explorer-search-height);
  padding: 0 12px;
  background: var(--miuix-color-surface-container-high);
  border-radius: 999px;
}

.icon-explorer-search-icon {
  flex: 0 0 auto;
  width: 15px;
  height: 15px;
  color: var(--miuix-color-on-surface-container-high);
}

.icon-explorer-search input {
  flex: 1 1 auto;
  min-width: 0;
  height: 100%;
  padding: 0;
  font-family: inherit;
  font-size: 13px;
  font-weight: 500;
  color: var(--vp-c-text-1);
  caret-color: var(--vp-c-brand-1);
  appearance: none;
  background: transparent;
  border: 0;
  outline: none;
}

.icon-explorer-search input::placeholder {
  font-weight: 500;
  color: var(--miuix-color-on-surface-container-high);
}

.icon-explorer-search input::-webkit-search-cancel-button {
  display: none;
}

.icon-explorer-clear {
  display: grid;
  flex: 0 0 auto;
  place-items: center;
  width: 15px;
  height: 15px;
  padding: 0;
  color: var(--vp-c-text-1);
  background: transparent;
  border: 0;
  border-radius: 50%;
  cursor: pointer;
}

.icon-explorer-clear svg {
  width: 15px;
  height: 15px;
}

.icon-explorer-clear:hover circle {
  opacity: 0.4;
}

.icon-explorer-clear:focus-visible {
  outline: 2px solid var(--vp-c-brand-1);
  outline-offset: 2px;
}

.icon-explorer-weight {
  display: flex;
  flex: 0 1 300px;
  gap: 10px;
  align-items: center;
  font-size: 13px;
  color: var(--vp-c-text-2);
}

.icon-explorer-weight-track {
  position: relative;
  display: flex;
  flex: 1 1 auto;
  align-items: center;
  min-width: 90px;
  height: var(--icon-explorer-control-height);
  background: linear-gradient(
    to right,
    var(--vp-c-brand-1) 0%,
    var(--vp-c-brand-1) var(--weight-fill),
    var(--miuix-slider-background) var(--weight-fill),
    var(--miuix-slider-background) 100%
  );
  border-radius: 999px;
}

.icon-explorer-weight-point {
  position: absolute;
  z-index: 0;
  top: 50%;
  width: 6px;
  height: 6px;
  margin: -3px 0 0 -3px;
  background: var(--miuix-slider-key-point);
  border-radius: 50%;
  pointer-events: none;
}

.icon-explorer-weight-point.is-filled {
  background: var(--miuix-slider-key-point-foreground);
}

.icon-explorer-weight-track input[type="range"] {
  position: relative;
  z-index: 1;
  width: 100%;
  height: 100%;
  padding: 0;
  margin: 0;
  appearance: none;
  -webkit-appearance: none;
  background: transparent;
  border: 0;
  border-radius: 999px;
  outline: none;
  cursor: pointer;
}

.icon-explorer-weight-track input[type="range"]::-webkit-slider-runnable-track {
  height: 100%;
  background: transparent;
  border: 0;
  border-radius: 999px;
}

.icon-explorer-weight-track input[type="range"]::-webkit-slider-thumb {
  -webkit-appearance: none;
  box-sizing: border-box;
  width: var(--icon-explorer-thumb-size);
  height: var(--icon-explorer-thumb-size);
  margin: 0;
  background: #fff;
  border: 5px solid var(--vp-c-brand-1);
  border-radius: 50%;
  cursor: pointer;
}

.icon-explorer-weight-track input[type="range"]::-moz-range-thumb {
  box-sizing: border-box;
  width: var(--icon-explorer-thumb-size);
  height: var(--icon-explorer-thumb-size);
  margin: 0;
  background: #fff;
  border: 5px solid var(--vp-c-brand-1);
  border-radius: 50%;
  cursor: pointer;
}

.icon-explorer-weight-track input[type="range"]::-moz-range-track {
  height: 100%;
  background: transparent;
  border: 0;
}

.icon-explorer-weight-track input[type="range"]:focus-visible {
  outline: 2px solid var(--vp-c-brand-1);
  outline-offset: 3px;
}

.icon-explorer-weight-value {
  min-width: 112px;
  font-family: var(--vp-font-family-mono);
  font-variant-numeric: tabular-nums;
  text-align: right;
  white-space: nowrap;
  color: var(--vp-c-text-1);
}

.icon-explorer-status {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  min-height: 32px;
  padding: 10px 2px 18px;
  font-size: 12px;
  color: var(--vp-c-text-2);
}

.icon-explorer-copied {
  color: var(--vp-c-brand-1);
}

.icon-explorer-message {
  padding: 40px 0;
  text-align: center;
  color: var(--vp-c-text-2);
}

.icon-explorer-error {
  color: var(--vp-c-danger-1);
}

.icon-explorer-group-title {
  margin: 22px 0 10px;
  font-size: 15px;
  font-weight: 600;
  line-height: 1.3;
  color: var(--vp-c-text-1);
}

.icon-explorer-group-title:first-child {
  margin-top: 4px;
}

.icon-explorer-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(112px, 1fr));
  gap: 10px;
}

.icon-explorer-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  align-items: center;
  justify-content: center;
  min-height: 92px;
  padding: 12px 6px;
  overflow: hidden;
  font-family: inherit;
  text-align: center;
  cursor: pointer;
  background: var(--icon-explorer-card);
  border: 1px solid var(--icon-explorer-border);
  border-radius: 12px;
  transition: border-color 0.15s ease, background 0.15s ease;
}

.icon-explorer-item:hover {
  background: var(--vp-c-brand-soft);
  border-color: var(--vp-c-brand-1);
}

.icon-explorer-icon {
  width: 32px;
  height: 32px;
  color: var(--vp-c-text-1);
}

.icon-explorer-name {
  width: 100%;
  font-size: 11px;
  line-height: 1.35;
  color: var(--vp-c-text-1);
  overflow-wrap: anywhere;
}

.icon-explorer-hit {
  color: var(--vp-c-brand-1);
  font-weight: 600;
  background: transparent;
}

.icon-explorer-modal {
  position: fixed;
  inset: 0;
  z-index: 300;
  display: grid;
  place-items: center;
  padding: 24px;
  background: rgba(0, 0, 0, 0.55);
}

.icon-explorer-dialog {
  width: min(560px, 100%);
  max-height: 85vh;
  overflow-y: auto;
  padding: 20px;
  background: var(--vp-c-bg);
  border: 1px solid var(--vp-c-divider);
  border-radius: 16px;
  box-shadow: 0 18px 60px rgba(0, 0, 0, 0.28);
}

.icon-explorer-dialog-header {
  display: flex;
  gap: 16px;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 18px;
}

.icon-explorer-dialog-title {
  font-family: var(--vp-font-family-mono);
  font-size: 14px;
  font-weight: 600;
  color: var(--vp-c-text-1);
  overflow-wrap: anywhere;
}

.icon-explorer-dialog-actions {
  display: flex;
  flex-shrink: 0;
  gap: 8px;
  align-items: center;
}

.icon-explorer-dialog-copied {
  font-size: 11px;
  color: var(--vp-c-brand-1);
}

.icon-explorer-dialog-close,
.icon-explorer-back,
.icon-explorer-weight-card {
  font-family: inherit;
  color: var(--vp-c-text-1);
  background: var(--vp-c-bg-soft);
  border: 1px solid var(--vp-c-divider);
  border-radius: 8px;
  cursor: pointer;
  transition: border-color 0.15s ease, background 0.15s ease, color 0.15s ease;
}

.icon-explorer-dialog-close,
.icon-explorer-back {
  padding: 6px 10px;
  font-size: 12px;
  color: var(--vp-c-text-2);
}

.icon-explorer-dialog-close {
  width: 28px;
  height: 28px;
  padding: 0;
  font-size: 18px;
  line-height: 1;
}

.icon-explorer-dialog-close:hover,
.icon-explorer-back:hover,
.icon-explorer-weight-card:hover {
  color: var(--vp-c-brand-1);
  background: var(--vp-c-brand-soft);
  border-color: var(--vp-c-brand-1);
}

.icon-explorer-weight-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
}

.icon-explorer-weight-card {
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: center;
  padding: 12px 4px;
  font-size: 12px;
}

.icon-explorer-weight-card img {
  width: 40px;
  height: 40px;
}

.icon-explorer-weight-card-value {
  font-family: var(--vp-font-family-mono);
  font-size: 10px;
  color: var(--vp-c-text-3);
}

.icon-explorer-enlarged {
  display: flex;
  flex-direction: column;
  gap: 16px;
  align-items: center;
  padding: 16px 0 8px;
}

.icon-explorer-enlarged .icon-explorer-back {
  align-self: flex-start;
}

.icon-explorer-large-icon {
  width: 160px;
  height: 160px;
}

.icon-explorer-large-label {
  font-family: var(--vp-font-family-mono);
  font-size: 13px;
  color: var(--vp-c-text-2);
}

.icon-explorer-alias-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 18px;
}

.icon-explorer-alias-tag {
  padding: 3px 9px;
  font-size: 11px;
  line-height: 1.5;
  color: var(--vp-c-text-2);
  background: var(--vp-c-bg-soft);
  border: 1px solid var(--vp-c-divider);
  border-radius: 999px;
}

.icon-explorer-alias-tag.is-style {
  color: var(--vp-c-brand-1);
  background: var(--vp-c-brand-soft);
  border-color: var(--vp-c-brand-1);
}

.icon-explorer-copy-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--vp-c-divider);
}

.icon-explorer-copy-row {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.icon-explorer-copy-content {
  flex: 1 1 auto;
  min-width: 0;
  overflow: hidden;
  font-family: var(--vp-font-family-mono);
  font-size: 12px;
  line-height: 1.5;
  color: var(--vp-c-text-2);
  white-space: nowrap;
  text-overflow: ellipsis;
}

.icon-explorer-copy-action {
  flex-shrink: 0;
  padding: 0;
  font-family: inherit;
  font-size: 12px;
  color: var(--vp-c-brand-1);
  background: transparent;
  border: 0;
  cursor: pointer;
}

.icon-explorer-copy-action:disabled {
  color: var(--vp-c-text-3);
  cursor: not-allowed;
}

.icon-explorer-copy-action:hover:not(:disabled) {
  text-decoration: underline;
}

@media (max-width: 640px) {
  .icon-explorer-toolbar {
    align-items: stretch;
    flex-direction: column;
  }

  .icon-explorer-search {
    flex: 0 0 auto;
    max-width: none;
  }

  .icon-explorer-weight {
    flex-basis: auto;
  }

  .icon-explorer-weight-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .icon-explorer-dialog-header {
    flex-wrap: wrap;
  }
}
</style>
