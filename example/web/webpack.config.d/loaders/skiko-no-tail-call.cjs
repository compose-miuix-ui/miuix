// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

const lazyExport = /^(export let ([\w$]+) = )\(\.\.\.a\) => (\(\2 = loadedWasm\._\["\2"\]\)\(\.\.\.a\))/gm;

module.exports = function (source) {
  // WebKit #329421 corrupts float arguments on JS-to-Wasm tail calls.
  // The try block keeps the call out of tail position through minification.
  const patched = source.replace(lazyExport, (_, declaration, name, call) => (
    `${declaration}(...a) => { try { return ${call}; } catch (error) { throw error; } }`
  ));
  if (patched === source) {
    throw new Error("Skiko export format changed. Review the WebKit #329421 workaround.");
  }
  return patched;
};
