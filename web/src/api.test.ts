import assert from "node:assert/strict";
import { test } from "node:test";
import { firstUrl } from "./api.ts";

test("finds the link inside shared text", () => {
  assert.equal(firstUrl(null, "Look! https://fb.watch/abc so good"), "https://fb.watch/abc");
});

test("prefers the first field that has a link", () => {
  assert.equal(firstUrl("https://fb.watch/one", "https://fb.watch/two"), "https://fb.watch/one");
});

test("returns null when nothing was shared", () => {
  assert.equal(firstUrl(null, "no link here", null), null);
});
