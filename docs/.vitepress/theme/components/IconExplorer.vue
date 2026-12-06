<template>
  <div class="icon-explorer">
    <div class="icon-explorer-toolbar">
      <div class="icon-explorer-weight">
        <div class="icon-explorer-weight-heading">
          <span>{{ t.weight }}</span>
          <span class="icon-explorer-weight-value">{{ activeWeight }}f</span>
        </div>
        <div class="icon-explorer-weight-track" :style="{ '--weight-position': pointOffset(activeWeight) }">
          <span v-for="weight in weights" :key="weight.value" class="icon-explorer-weight-point"
            :class="{ 'is-filled': weight.value <= activeWeight }" :style="{ left: pointOffset(weight.value) }"
            aria-hidden="true" />
          <input v-if="status === 'ready'" v-model.number="activeWeight" type="range" :min="minWeight" :max="maxWeight"
            step="1" :aria-label="t.weight" :aria-valuetext="`${activeWeight}f`" @input="onWeightInput"
            @change="commitWeight" />
        </div>
      </div>
      <div class="icon-explorer-search-row">
        <div class="icon-explorer-search">
          <label class="icon-explorer-search-field">
            <svg class="icon-explorer-search-icon" viewBox="0 0 24 24" aria-hidden="true">
              <path
                d="M10.5 3a7.5 7.5 0 1 0 4.55 13.46l4.74 4.75 1.42-1.42-4.75-4.74A7.5 7.5 0 0 0 10.5 3Zm0 2a5.5 5.5 0 1 1 0 11 5.5 5.5 0 0 1 0-11Z"
                fill="currentColor" />
            </svg>
            <input ref="searchInput" v-model="query" type="search" :placeholder="t.searchPlaceholder"
              :aria-label="t.searchPlaceholder" @keydown.esc.prevent="clearQuery" />
          </label>
          <button v-if="query" class="icon-explorer-clear" type="button" :aria-label="t.clear" @click="clearQuery"
            @mousedown.prevent>
            <svg viewBox="0 0 20 20" aria-hidden="true">
              <circle cx="10" cy="10" r="10" fill="currentColor" opacity="0.3" />
              <path d="M6.7 6.7 13.3 13.3M13.3 6.7 6.7 13.3" fill="none"
                stroke="var(--miuix-color-surface-container-high)" stroke-linecap="round" stroke-width="1.5" />
            </svg>
          </button>
        </div>
        <div class="icon-explorer-status" aria-live="polite">
          <span>{{ statusText }}</span>
          <span v-if="copyFeedback && !copyFeedback.action" class="icon-explorer-copied">{{ copyFeedback.message
          }}</span>
        </div>
      </div>
    </div>

    <p v-if="status === 'loading'" class="icon-explorer-message">{{ t.loading }}</p>
    <p v-else-if="status === 'error'" class="icon-explorer-message icon-explorer-error">
      {{ t.error }}
    </p>
    <div v-else v-memo="[displayGroups, normalizedQuery, t]" class="icon-explorer-results">
      <p v-if="!results.length" class="icon-explorer-message">{{ t.noResults }}</p>
      <template v-else>
        <template v-for="group in displayGroups" :key="group.letter ?? 'search'">
          <h3 v-if="group.letter" class="icon-explorer-group-title">{{ group.letter }}</h3>
          <div class="icon-explorer-grid">
            <button v-for="item in group.items" :key="item.name" class="icon-explorer-item" type="button"
              :title="`${t.openIcon}: ${item.name}`" @click="openIcon(item.name, $event)"
              @contextmenu.prevent="copyText(item.name)">
              <img v-observe-icon="item.name" class="icon-explorer-icon" alt="" width="32" height="32" />
              <span class="icon-explorer-caption">
                <span v-if="item.matchIndex < 0" class="icon-explorer-name">{{ item.name }}</span>
                <span v-else class="icon-explorer-name">{{ item.name.slice(0, item.matchIndex) }}<mark
                    class="icon-explorer-hit">{{ item.name.slice(item.matchIndex, item.matchIndex +
                      normalizedQuery.length) }}</mark>{{ item.name.slice(item.matchIndex + normalizedQuery.length)
                    }}</span>
                <span v-if="item.matchedAlias" class="icon-explorer-alias">{{ item.matchedAlias }}</span>
              </span>
            </button>
          </div>
        </template>
      </template>
    </div>

    <Teleport to="body">
      <dialog ref="dialogRef" class="icon-explorer-dialog" :aria-label="selectedIcon" @cancel.prevent="closeModal"
        @click.self="closeModal">
        <div v-if="selectedIcon" class="icon-explorer-detail">
          <header class="icon-explorer-dialog-header">
            <div class="icon-explorer-dialog-identity">
              <h2 class="icon-explorer-dialog-title">{{ selectedIcon }}</h2>
              <code>{{ fullName }}</code>
            </div>
            <button class="icon-explorer-dialog-close" type="button" autofocus :aria-label="t.close"
              @click="closeModal" />
          </header>

          <figure class="icon-explorer-detail-preview">
            <img :src="detailPreview.src" alt="" width="80" height="80" />
            <figcaption>{{ detailIndex === 0 ? t.currentWeight : detailPreview.label }} · {{ detailPreview.value }}f
            </figcaption>
          </figure>

          <div class="icon-explorer-detail-weights" role="group" :aria-label="t.weight">
            <button v-for="(preview, index) in detailPreviews" :key="index" type="button"
              :aria-pressed="detailIndex === index" @click="detailIndex = index">
              <img :src="preview.src" alt="" width="64" height="64" />
              <span>{{ preview.label }}</span>
              <span class="icon-explorer-detail-weight-value">{{ preview.value }}f</span>
            </button>
          </div>

          <div v-if="aliases.length || selectedStyle" class="icon-explorer-alias-tags">
            <span v-for="alias in aliases" :key="alias" class="icon-explorer-alias-tag">{{ alias }}</span>
            <span v-if="selectedStyle" class="icon-explorer-alias-tag is-style">{{ selectedStyle }}</span>
          </div>

          <footer class="icon-explorer-detail-footer">
            <div class="icon-explorer-detail-actions">
              <button v-for="action in copyActions" :key="action.id" type="button" :aria-label="action.label"
                @click="copyText(action.text, action.id)">
                <span :class="{ 'copy-label-hidden': copyFeedback?.action === action.id }">{{ action.label }}</span>
                <span v-if="copyFeedback?.action === action.id" class="copy-feedback" role="status">{{
                  copyFeedback.message
                }}</span>
              </button>
            </div>
          </footer>
        </div>
      </dialog>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, ref, shallowRef } from "vue";
import type { ObjectDirective } from "vue";
import { useData, withBase } from "vitepress";
import { iconAliases } from "../data/iconAliases";
import { createSymbolRenderer, maxWeight, minWeight, regularWeight } from "../data/variableSymbol";
import type { EncodedSymbol, SymbolColors } from "../data/variableSymbol";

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
  colors: SymbolColors;
  outlines: Record<string, EncodedSymbol>;
}
interface IconResult {
  name: string;
  matchIndex: number;
  matchedAlias?: string;
}

interface IconGroup {
  letter: string | null;
  items: IconResult[];
}

const { lang } = useData();

const t = computed(() =>
  lang.value === "zh_CN"
    ? {
      searchPlaceholder: "按名称或别名搜索",
      clear: "清除搜索",
      weight: "字重",
      openIcon: "查看图标",
      copyName: "复制 Icon 名称",
      copyImport: "复制 Import 路径",
      copySvg: "复制 SVG 代码",
      copied: "已复制",
      copyFailed: "复制失败",
      close: "关闭",
      current: "当前",
      currentWeight: "当前字重",
      loading: "正在加载图标…",
      error: "图标列表加载失败，请尝试运行 ./gradlew :docs:iconGen:generateIcons 重新生成。",
      noResults: "没有找到匹配的图标",
      resultCount: (count: number) => `${count} 个图标`,
    }
    : {
      searchPlaceholder: "Search by name or alias",
      clear: "Clear search",
      weight: "Weight",
      openIcon: "View icon",
      copyName: "Copy icon name",
      copyImport: "Copy import path",
      copySvg: "Copy SVG code",
      copied: "Copied",
      copyFailed: "Copy failed",
      close: "Close",
      current: "Current",
      currentWeight: "Current weight",
      loading: "Loading icons…",
      error: "Could not load the icon list. Try running ./gradlew :docs:iconGen:generateIcons.",
      noResults: "No matching icons found",
      resultCount: (count: number) => `${count} icon${count === 1 ? "" : "s"}`,
    },
);

const status = ref<"loading" | "ready" | "error">("loading");
const manifest = shallowRef<IconManifest>({ weights: [], icons: [], colors: ["#000000", "#FFFFFF"], outlines: {} });
const query = ref("");
const activeWeight = ref(regularWeight);
const renderWeight = ref(regularWeight);
const renderers = new Map<string, ReturnType<typeof createSymbolRenderer>>();
const observedIcons = new WeakMap<HTMLImageElement, { name: string; weight?: number }>();
const visibleIcons = new Set<HTMLImageElement>();
let iconObserver: IntersectionObserver;
type CopyAction = "name" | "import" | "svg";
const copyFeedback = ref<{ message: string; action?: CopyAction }>();
const searchInput = ref<HTMLInputElement | null>(null);
const selectedIcon = ref("");
const detailIndex = ref(0);
const dialogRef = ref<HTMLDialogElement | null>(null);
const fullName = computed(() => `MiuixIcons.Symbol.${selectedIcon.value}`);
const detailPreviews = computed(() => {
  const name = selectedIcon.value;
  if (!name) return [];
  const render = symbolRenderer(name);
  const byWeight = new Map<number, { svg: string; src: string }>();
  return [{ label: t.value.current, value: renderWeight.value }, ...presets.value].map(({ label, value }) => {
    let preview = byWeight.get(value);
    if (!preview) {
      const svg = render(value);
      preview = { svg, src: `data:image/svg+xml,${encodeURIComponent(svg)}` };
      byWeight.set(value, preview);
    }
    return { label, value, ...preview };
  });
});
const detailPreview = computed(() => detailPreviews.value[detailIndex.value]);
const copyActions = computed(() => [
  { id: "name", label: t.value.copyName, text: selectedIcon.value },
  { id: "import", label: t.value.copyImport, text: `import top.yukonga.miuix.kmp.icon.symbol.${selectedIcon.value}` },
  { id: "svg", label: t.value.copySvg, text: detailPreview.value?.svg ?? "" },
] as const);
let copyTimer: number | undefined;
let copyRequestId = 0;
let renderFrame: number | undefined;
let openerElement: HTMLElement | null = null;

const normalize = (value: string) =>
  value.toLowerCase().replace(/[^a-z0-9\u4e00-\u9fff]/g, "");

const normalizedQuery = computed(() => normalize(query.value.trim()));
const weights = computed(() => manifest.value.weights);
const presets = computed(() => weights.value.filter((weight) => weight.preset));
const iconStyles = computed(() => manifest.value.styles ?? {});
const aliases = computed(() => iconAliases[selectedIcon.value] ?? []);
const selectedStyle = computed(() => iconStyles.value[selectedIcon.value]);
function pointOffset(weight: number) {
  const fraction = (weight - minWeight) / (maxWeight - minWeight);
  return `calc(var(--weight-radius) + (100% - var(--weight-size)) * ${fraction})`;
}

const searchIndex = computed(() => [...manifest.value.icons].sort((a, b) => a.localeCompare(b)).map((name) => {
  const aliases = iconAliases[name] ?? [];
  const style = iconStyles.value[name];
  const terms = style ? [...aliases, style] : aliases;
  return { name, normalizedName: normalize(name), terms: terms.map((term) => ({ term, normalized: normalize(term) })) };
}));

const results = computed<IconResult[]>(() => {
  const needle = normalizedQuery.value;
  const byName: IconResult[] = [];
  const byAlias: IconResult[] = [];
  for (const { name, normalizedName, terms } of searchIndex.value) {
    if (!needle) {
      byName.push({ name, matchIndex: -1 });
      continue;
    }
    const matchIndex = normalizedName.indexOf(needle);
    if (matchIndex >= 0) {
      byName.push({ name, matchIndex });
    } else {
      const match = terms.find(({ normalized }) => normalized.includes(needle));
      if (match) byAlias.push({ name, matchIndex: -1, matchedAlias: match.term });
    }
  }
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

function iconSrc(name: string) {
  const weight = renderWeight.value;
  const preset = weights.value.find((entry) => entry.value === weight);
  if (preset) return withBase(`/icons/symbol/${preset.folder}/${name}.svg`);
  return `data:image/svg+xml,${encodeURIComponent(symbolRenderer(name)(weight))}`;
}

function symbolRenderer(name: string) {
  let render = renderers.get(name);
  if (!render) {
    render = createSymbolRenderer(manifest.value.outlines[name], manifest.value.colors);
    renderers.set(name, render);
  }
  return render;
}

function updateIcon(image: HTMLImageElement) {
  const icon = observedIcons.get(image);
  if (!icon || icon.weight === renderWeight.value) return;
  image.src = iconSrc(icon.name);
  icon.weight = renderWeight.value;
}

const vObserveIcon: ObjectDirective<HTMLImageElement, string> = {
  mounted(image, { value: name }) {
    observedIcons.set(image, { name });
    iconObserver.observe(image);
  },
  unmounted(image) {
    iconObserver.unobserve(image);
    observedIcons.delete(image);
    visibleIcons.delete(image);
  },
};

async function openIcon(name: string, event: MouseEvent) {
  openerElement = event.currentTarget as HTMLButtonElement;
  selectedIcon.value = name;
  detailIndex.value = 0;
  copyRequestId++;
  copyFeedback.value = undefined;
  await nextTick();
  const dialog = dialogRef.value;
  if (!dialog) return;
  dialog.classList.toggle("reserve-scrollbar", window.innerWidth > document.documentElement.clientWidth);
  dialog.showModal();
}

function closeModal() {
  dialogRef.value?.close();
  selectedIcon.value = "";
  copyRequestId++;
  openerElement?.focus({ preventScroll: true });
  openerElement = null;
}

function clearQuery() {
  query.value = "";
  searchInput.value?.focus();
}

function onWeightInput() {
  renderFrame ??= requestAnimationFrame(commitWeight);
}

function commitWeight() {
  if (renderFrame !== undefined) {
    cancelAnimationFrame(renderFrame);
    renderFrame = undefined;
  }
  if (renderWeight.value === activeWeight.value) return;
  renderWeight.value = activeWeight.value;
  for (const image of visibleIcons) updateIcon(image);
}

function sanitizeSvg(text: string) {
  return text
    .replace(/<style>[\s\S]*?<\/style>/, "")
    .replace(/fill="var\(--icon-color\)"/g, 'fill="currentColor"')
    .trim();
}

async function copyText(text: string, action?: CopyAction) {
  const requestId = ++copyRequestId;
  let message: string;
  try {
    await navigator.clipboard.writeText(action === "svg" ? sanitizeSvg(text) : text);
    message = t.value.copied;
  } catch {
    message = t.value.copyFailed;
  }
  if (requestId !== copyRequestId) return;
  copyFeedback.value = { message, action };
  window.clearTimeout(copyTimer);
  copyTimer = window.setTimeout(() => {
    copyFeedback.value = undefined;
  }, 2000);
}

onMounted(async () => {
  iconObserver = new IntersectionObserver((entries) => {
    for (const { target, isIntersecting } of entries) {
      const image = target as HTMLImageElement;
      if (!observedIcons.has(image)) continue;
      if (isIntersecting) {
        visibleIcons.add(image);
        updateIcon(image);
      } else {
        visibleIcons.delete(image);
      }
    }
  });
  try {
    const response = await fetch(withBase("/icons/symbol/manifest.json"));
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    manifest.value = (await response.json()) as IconManifest;
    status.value = "ready";
  } catch {
    status.value = "error";
  }
});

onUnmounted(() => {
  copyRequestId++;
  iconObserver.disconnect();
  if (renderFrame !== undefined) cancelAnimationFrame(renderFrame);
  window.clearTimeout(copyTimer);
});
</script>

<style scoped>
.icon-explorer {
  --weight-size: 28px;
  --weight-radius: calc(var(--weight-size) / 2);
  --card-radius: 16px;
  margin: 24px 0 8px;
}

.icon-explorer-toolbar {
  display: grid;
  gap: 16px;
  margin-bottom: 16px;
}

.icon-explorer-search-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  align-items: center;
  gap: 16px;
}

.icon-explorer-search {
  display: flex;
  align-items: center;
  min-width: 0;
  min-height: 45px;
  background: var(--miuix-color-surface-container-high);
  border-radius: 999px;
}

.icon-explorer-search-field {
  display: flex;
  flex: 1;
  gap: 8px;
  align-items: center;
  align-self: stretch;
  min-width: 0;
  padding-inline: 16px 8px;
  cursor: text;
}

.icon-explorer-search-icon {
  flex: 0 0 auto;
  width: 20px;
  height: 20px;
  color: var(--miuix-color-on-surface-container-high);
}

.icon-explorer-search input {
  flex: 1 1 auto;
  min-width: 0;
  align-self: stretch;
  padding: 0;
  font-family: inherit;
  font-size: 17px;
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
  color: var(--vp-c-text-2);
}

.icon-explorer-search input::-webkit-search-cancel-button {
  display: none;
}

.icon-explorer-clear {
  display: grid;
  flex: 0 0 auto;
  place-items: center;
  width: 44px;
  height: 44px;
  padding-inline-end: 4px;
  color: var(--vp-c-text-1);
  background: transparent;
  border: 0;
  border-radius: 50%;
  cursor: pointer;
}

.icon-explorer-clear svg {
  width: 20px;
  height: 20px;
}

.icon-explorer-clear:hover circle {
  opacity: 0.4;
}

.icon-explorer-weight {
  display: grid;
  gap: 6px;
  font-size: 13px;
  color: var(--vp-c-text-2);
}

.icon-explorer-weight-heading {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
}

.icon-explorer-weight-track {
  position: relative;
  min-width: 0;
  height: var(--weight-size);
  background: var(--miuix-slider-background);
  border-radius: var(--weight-radius);
}

.icon-explorer-weight-track::before,
.icon-explorer-weight-track::after {
  position: absolute;
  border-radius: var(--weight-radius);
  content: "";
  pointer-events: none;
}

.icon-explorer-weight-track::before {
  inset: 0 auto 0 0;
  width: calc(var(--weight-position) + var(--weight-radius));
  background: var(--vp-c-brand-1);
}

.icon-explorer-weight-track::after {
  top: 50%;
  left: var(--weight-position);
  width: 20px;
  height: 20px;
  background: #fff;
  translate: -50% -50%;
  transition: scale 120ms ease-out;
}

.icon-explorer-weight-track:has(input:active)::after {
  scale: 1.127;
}

.icon-explorer-weight-track:not(:has(input))::before,
.icon-explorer-weight-track:not(:has(input))::after {
  display: none;
}

.icon-explorer-weight-point {
  position: absolute;
  top: 50%;
  width: 7px;
  height: 7px;
  background: var(--miuix-slider-key-point);
  border-radius: 50%;
  transform: translate(-50%, -50%);
  pointer-events: none;
}

.icon-explorer-weight-point.is-filled {
  background: var(--miuix-slider-key-point-foreground);
}

.icon-explorer-weight-track input {
  position: absolute;
  z-index: 1;
  top: 50%;
  width: 100%;
  height: 44px;
  padding: 0;
  margin: 0;
  appearance: none;
  background: transparent;
  border: 0;
  border-radius: 999px;
  outline: none;
  -webkit-tap-highlight-color: transparent;
  transform: translateY(-50%);
  cursor: pointer;
}

.icon-explorer-weight-track input::-webkit-slider-runnable-track {
  height: var(--weight-size);
  background: transparent;
}

.icon-explorer-weight-track input::-webkit-slider-thumb {
  appearance: none;
  width: var(--weight-size);
  height: var(--weight-size);
  background: transparent;
  border: 0;
}

.icon-explorer-weight-track input::-moz-range-thumb {
  width: var(--weight-size);
  height: var(--weight-size);
  background: transparent;
  border: 0;
}

.icon-explorer-weight-track input::-moz-range-track {
  background: transparent;
  border: 0;
}

.icon-explorer-weight-value {
  font-variant-numeric: tabular-nums;
  text-align: right;
  white-space: nowrap;
  color: var(--vp-c-text-1);
}

.icon-explorer-status {
  display: grid;
  text-align: end;
  white-space: nowrap;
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
  margin: 24px 0 10px;
  font-size: 16px;
  font-weight: 600;
  line-height: 1.3;
  color: var(--vp-c-text-1);
}

.icon-explorer-results>.icon-explorer-group-title:first-child {
  margin-top: 0;
}

.icon-explorer-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(min(100%, 106px), 1fr));
  gap: 8px;
}

.icon-explorer-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  min-width: 0;
  min-height: 96px;
  padding: 12px 8px;
  font-family: inherit;
  text-align: center;
  cursor: pointer;
  user-select: none;
  -webkit-tap-highlight-color: transparent;
  background: var(--miuix-icon-card-surface);
  border: 0;
  border-radius: var(--card-radius);
  transition: background-color 120ms linear, scale 120ms ease-out;
}

@media (hover: hover) {
  .icon-explorer-item:hover {
    background: color-mix(in srgb, var(--miuix-icon-card-surface), var(--vp-c-text-1) 6%);
  }
}

.icon-explorer-item:focus-visible {
  outline: none;
}

.icon-explorer-item:active {
  scale: 0.96;
}

.icon-explorer-icon {
  width: 32px;
  flex: none;
  height: 32px;
  color: var(--vp-c-text-1);
}

.icon-explorer-caption {
  display: grid;
  gap: 2px;
  width: 100%;
  font-size: 12px;
  line-height: 1.3;
  overflow-wrap: anywhere;
}

.icon-explorer-name {
  font-weight: 500;
  color: var(--vp-c-text-1);
}

.icon-explorer-alias {
  font-size: 11px;
  color: var(--vp-c-text-2);
}

@media (prefers-reduced-motion: reduce) {

  .icon-explorer-item,
  .icon-explorer-weight-track::after {
    transition: none;
  }

  .icon-explorer-item:active,
  .icon-explorer-weight-track:has(input:active)::after {
    scale: 1;
  }
}

.icon-explorer-hit {
  color: var(--vp-c-brand-1);
  font-weight: 600;
  background: transparent;
}

:global(html:has(.icon-explorer-dialog[open])) {
  overflow-y: hidden;
}

:global(html:has(.icon-explorer-dialog.reserve-scrollbar[open])) {
  scrollbar-gutter: stable;
}

.icon-explorer-dialog {
  inset: 0;
  width: min(680px, calc(100% - 32px));
  max-width: none;
  max-height: calc(100dvh - 32px);
  margin: auto;
  padding: 0;
  overflow: auto;
  overscroll-behavior: contain;
  color: var(--vp-c-text-1);
  background: var(--vp-c-bg);
  border: 1px solid var(--vp-c-divider);
  border-radius: 24px;
  outline: none;
  box-shadow: 0 18px 60px rgb(0 0 0 / 24%);
}

.icon-explorer-dialog::backdrop {
  background: rgb(0 0 0 / 48%);
}

.icon-explorer-detail {
  container: icon-detail / inline-size;
  display: grid;
  gap: 14px;
  padding: clamp(14px, 4vw, 24px);
}

.icon-explorer-dialog-header {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  justify-content: space-between;
}

.icon-explorer-dialog-identity {
  min-width: 0;
  overflow-wrap: anywhere;
}

.icon-explorer-dialog-title {
  margin: 0 0 4px;
  font-size: 22px;
  font-weight: 600;
  line-height: 1.2;
}

.icon-explorer-dialog-identity code {
  font-family: var(--vp-font-family-mono);
  font-size: 12px;
  color: var(--vp-c-text-2);
}

.icon-explorer-dialog-close {
  display: grid;
  flex: 0 0 36px;
  place-items: center;
  height: 36px;
  padding: 0;
  color: var(--vp-c-text-2);
  background: var(--vp-c-bg-soft);
  border-radius: 50%;
}

.icon-explorer-dialog-close::before,
.icon-explorer-dialog-close::after {
  grid-area: 1 / 1;
  width: 14px;
  height: 1.5px;
  background: currentColor;
  border-radius: 1px;
  content: "";
  rotate: 45deg;
}

.icon-explorer-dialog-close::after {
  rotate: -45deg;
}

.icon-explorer-detail-preview {
  display: grid;
  justify-items: center;
  gap: 8px;
  margin: 0;
  padding: 16px;
  background: var(--miuix-icon-card-surface);
  border-radius: 16px;
}

.icon-explorer-detail-preview figcaption {
  font-size: 12px;
  font-variant-numeric: tabular-nums;
  color: var(--vp-c-text-2);
}

.icon-explorer-detail-weights,
.icon-explorer-detail-actions {
  display: grid;
  gap: 6px;
}

.icon-explorer-detail-weights {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.icon-explorer-detail-weights button,
.icon-explorer-detail-actions button {
  min-height: 36px;
  padding: 4px;
  font-size: 12px;
  line-height: 1.25;
  overflow-wrap: anywhere;
  background: var(--vp-c-bg-soft);
  border-radius: 10px;
}

.icon-explorer-detail-weights img,
.icon-explorer-detail-weight-value {
  display: none;
}

/* Six 90px cards and five 6px gaps. */
@container icon-detail (min-width: 570px) {
  .icon-explorer-detail-preview {
    display: none;
  }

  .icon-explorer-detail-weights {
    grid-template-columns: repeat(6, minmax(0, 1fr));
  }

  .icon-explorer-detail-weights button {
    display: grid;
    justify-items: center;
    gap: 5px;
    padding: 12px 8px;
  }

  .icon-explorer-detail-weights img,
  .icon-explorer-detail-weight-value {
    display: block;
  }

  .icon-explorer-detail-weight-value {
    font-variant-numeric: tabular-nums;
    color: var(--vp-c-text-2);
  }
}

.icon-explorer-detail-weights button:hover,
.icon-explorer-detail-actions button:not(:disabled):hover,
.icon-explorer-dialog-close:hover {
  background: var(--vp-c-default-soft);
}

.icon-explorer-detail-weights button[aria-pressed="true"] {
  color: var(--vp-c-brand-1);
  background: var(--vp-c-brand-soft);
  font-weight: 600;
}

.icon-explorer-detail button {
  user-select: none;
  -webkit-tap-highlight-color: transparent;
}

.icon-explorer-detail button:focus-visible {
  outline: none;
}

.icon-explorer-detail-footer {
  padding-top: 12px;
  border-top: 1px solid var(--vp-c-divider);
}

.icon-explorer-detail-actions {
  grid-template-columns: repeat(3, minmax(0, 1fr));
  color: var(--vp-c-brand-1);
}

.icon-explorer-detail-actions button:disabled {
  color: var(--vp-c-text-3);
}

.icon-explorer-detail-actions button {
  position: relative;
}

.copy-label-hidden {
  visibility: hidden;
}

.copy-feedback {
  position: absolute;
  inset: 0 4px;
  display: grid;
  place-items: center;
}

.icon-explorer-alias-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin: 0;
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
  margin-inline-start: auto;
  color: var(--vp-c-brand-1);
  background: var(--vp-c-brand-soft);
  border-color: var(--vp-c-brand-1);
}

@media (max-width: 640px) {
  .icon-explorer-search-row {
    grid-template-columns: minmax(0, 1fr);
    gap: 6px;
  }

  .icon-explorer-status {
    text-align: start;
  }
}
</style>
