// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

export const minWeight = 150;
export const regularWeight = 330;
export const maxWeight = 700;

export type SymbolColors = [light: string, dark: string];
export type EncodedSymbol = [
  outline: string,
  advanceWidth: number,
  advanceWidthDeltaMin: number,
  advanceWidthDeltaMax: number,
  ascent: number,
  height: number,
  fill: string | null,
];

// Matches BASE91_ALPHABET and decodeSymbolOutline in SymbolOutline.kt.
const alphabet = "!#%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[]^_`abcdefghijklmnopqrstuvwxyz{|}~";
const digits = new Uint8Array(128);
for (let i = 0; i < alphabet.length; i++) digits[alphabet.charCodeAt(i)] = i;

function decodeBase91(encoded: string) {
  const bytes = new Uint8Array(Math.ceil(encoded.length * 7 / 8));
  let offset = 0;
  let buffer = 0;
  let pendingBits = 0;
  let i = 0;
  for (; i + 1 < encoded.length; i += 2) {
    const pair = digits[encoded.charCodeAt(i)] + 91 * digits[encoded.charCodeAt(i + 1)];
    buffer |= pair << pendingBits;
    pendingBits += (pair & 8191) > 88 ? 13 : 14;
    while (pendingBits >= 8) {
      bytes[offset++] = buffer;
      buffer >>>= 8;
      pendingBits -= 8;
    }
  }
  if (i < encoded.length) bytes[offset] = buffer | (digits[encoded.charCodeAt(i)] << pendingBits);
  return bytes;
}

function decodeOutline(encoded: string) {
  const bytes = decodeBase91(encoded);
  let offset = 0;
  function readUnsigned() {
    let value = 0;
    let shift = 0;
    while (true) {
      const byte = bytes[offset++];
      value |= (byte & 127) << shift;
      if (byte < 128) return value;
      shift += 7;
    }
  }
  function readSigned() {
    const value = readUnsigned();
    return (value >>> 1) ^ -(value & 1);
  }

  const contourCount = readUnsigned();
  const pointCount = readUnsigned();
  const contourEnds = new Int32Array(contourCount);
  let lastPoint = -1;
  for (let i = 0; i < contourCount; i++) {
    lastPoint += readUnsigned();
    contourEnds[i] = lastPoint;
  }
  const bitEnd = offset + Math.ceil(pointCount / 8);
  const curveBits = bytes.slice(offset, bitEnd);
  offset = bitEnd;

  const coordinates = new Int16Array(pointCount * 6);
  let x = 0;
  let y = 0;
  for (let i = 0; i < coordinates.length; i += 6) {
    x += readSigned();
    y += readSigned();
    coordinates[i] = x;
    coordinates[i + 1] = y;
  }
  for (const deltaOffset of [2, 4]) {
    for (let i = deltaOffset; i < coordinates.length; i += 6) {
      coordinates[i] = readSigned();
      coordinates[i + 1] = readSigned();
    }
  }
  return { contourEnds, curveBits, coordinates };
}

export function createSymbolRenderer(symbol: EncodedSymbol, [light, dark]: SymbolColors) {
  const [encoded, width, widthDeltaMin, widthDeltaMax, ascent, height, fill] = symbol;
  const { contourEnds, curveBits, coordinates } = decodeOutline(encoded);
  const style = fill === null
    ? `<style>:root{--icon-color:${light};}@media (prefers-color-scheme: dark){:root{--icon-color:${dark};}}</style>`
    : "";
  const pathFill = fill ?? "var(--icon-color)";
  const onCurve = (index: number) => (curveBits[index >>> 3] & (1 << (index & 7))) !== 0;
  const midpoint = (a: number, b: number) => Math.fround(a + b) * 0.5;
  const format = (value: number) => Math.round(value * 10000) / 10000;
  const point = (x: number, y: number) => `${format(x)} ${format(y)}`;

  return (weight: number) => {
    const lighter = weight < regularWeight;
    const deltaOffset = lighter ? 2 : 4;
    const endpoint = lighter ? minWeight : maxWeight;
    const fraction = Math.fround((weight - regularWeight) / (endpoint - regularWeight));
    const interpolate = (base: number, delta: number) => Math.fround(base + Math.fround(delta * fraction));
    const x = (index: number) => interpolate(coordinates[index * 6], coordinates[index * 6 + deltaOffset]);
    const y = (index: number) => Math.fround(ascent - interpolate(coordinates[index * 6 + 1], coordinates[index * 6 + deltaOffset + 1]));
    const viewportWidth = interpolate(width, lighter ? widthDeltaMin : widthDeltaMax);

    let path = "";
    let start = 0;
    for (const end of contourEnds) {
      if (end <= start) {
        start = end + 1;
        continue;
      }
      // Consecutive off-curve points imply an on-curve midpoint.
      const startOn = onCurve(start);
      const endOn = onCurve(end);
      const first = startOn ? start + 1 : start;
      const last = !startOn && endOn ? end - 1 : end;
      const startX = startOn ? x(start) : endOn ? x(end) : midpoint(x(end), x(start));
      const startY = startOn ? y(start) : endOn ? y(end) : midpoint(y(end), y(start));
      path += `M${point(startX, startY)}`;
      let pending = false;
      let controlX = 0;
      let controlY = 0;
      for (let i = first; i <= last; i++) {
        const nextX = x(i);
        const nextY = y(i);
        if (onCurve(i)) {
          path += pending ? ` Q${point(controlX, controlY)} ${point(nextX, nextY)}` : ` L${point(nextX, nextY)}`;
          pending = false;
        } else {
          if (pending) path += ` Q${point(controlX, controlY)} ${point(midpoint(controlX, nextX), midpoint(controlY, nextY))}`;
          controlX = nextX;
          controlY = nextY;
          pending = true;
        }
      }
      if (pending) path += ` Q${point(controlX, controlY)} ${point(startX, startY)}`;
      path += " Z ";
      start = end + 1;
    }
    return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${format(viewportWidth)} ${height}">${style}<path d="${path.trimEnd()}" fill="${pathFill}" fill-rule="nonzero"/></svg>`;
  };
}
