# TODO-234: No dark flash on load for users who picked the light theme

**Type:** Bug (follow-up to TODO-231)
**Area:** Frontend
**Priority:** Low

## Problem

`index.html` ships with `data-theme="dark"` (the TODO-231 default), and the stored
choice is applied by `initApp` in `app.js`, which runs on `DOMContentLoaded`. A user who
picked the light theme sees the dark page for a moment on every load or refresh before it
switches to light.

Found by `/code-review` on the TODO-231 change.

## Why it was not fixed in TODO-231

The fix needs a small inline script in `<head>` that reads `localStorage` before the first
paint. That is a second place that knows the storage key and the default theme, and the
Jest harness only mounts `<body>`, so it cannot be tested the same way. It deserves its own
change and a decision on how to test it, rather than widening TODO-231.

## Acceptance criteria

- **AC-1** With `light` stored, the first paint is already light (no dark frame).
- **AC-2** The storage key and default theme are still defined in one place.
- **AC-3** Both test suites stay green.
