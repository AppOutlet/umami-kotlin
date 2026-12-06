# Paper → FigCraft migration — Kombu

Source: Paper file `Kombu` (`01M28E03J8VX548Y1Q1SVXX7D0`) — 5 pages, 19 artboards, ~1,300 layers, 90 tokens.
Target: `sample/kombu/Kombu.figcraft`.

Status: `[ ]` todo · `[~]` in progress · `[x]` done · `[!]` blocked / needs decision

> **Blocker (2026-12-05 00:20):** Paper's weekly MCP quota ran out again mid-run — this time
> "resets in 7 days". Reads allowed this window: one pilot board plus three more, enough to
> finish Authentication. Remaining 15 artboards need Paper Pro or the next weekly window.
> The converter (`migrate.mjs`) is written and proven; rerunning it is a one-liner.
>
> **Blocker (2026-12-04):** Paper's MCP read quota is still exhausted — every read now refuses
> ("Weekly MCP limit reached. It resets tomorrow."), including `get_tokens`; only `get_basic_info`
> answers. The Paper server is reachable again (port 29979) but rate-limited server-side.
> Done and **saved**: theme (90 variables, 15 text styles), 7 pages, Authentication • Desktop,
> component library (Brand, Tab set, Input, Button). The other 18 artboards need the quota back.
>
> **Scheduled resume:** automation `aut_242c774e3001ThI9j2kycS3Cow` fires 2026-12-04 23:48 WET
> (~3h after Paper's "resets in 3 hours"), prompting this session to continue the migration.

## 0. Prep

- [x] Control-mode FigCraft running, MCP attached, file open
- [x] Confirm fonts in FigCraft (system-ui resolves to the platform UI font with Regular/Medium/Semibold/Bold; screens use `system-ui`, token `font/sans` stays Inter)
- [x] Fidelity model: frozen absolute geometry (measured from Paper), chosen by the user
- [ ] Check Paper for prototype links / flows (storyboards) → FigCraft `proto.interaction`

## 1. Theme page

### Variables — collection `Kombu`

- [x] Colors (48): background, on-background, surface, on-surface, surface-variant,
      on-surface-variant, surface-container-lowest, surface-container-low,
      surface-container, surface-container-high, surface-container-highest,
      surface-bright, surface-dim, inverse-surface, inverse-on-surface,
      primary, on-primary, primary-container, on-primary-container, inverse-primary,
      primary-fixed, primary-fixed-dim, on-primary-fixed, on-primary-fixed-variant,
      secondary, on-secondary, secondary-container, on-secondary-container,
      secondary-fixed, secondary-fixed-dim, on-secondary-fixed, on-secondary-fixed-variant,
      tertiary, on-tertiary, tertiary-container, on-tertiary-container,
      tertiary-fixed, tertiary-fixed-dim, on-tertiary-fixed, on-tertiary-fixed-variant,
      surface-tint, error, on-error, error-container, on-error-container,
      outline, outline-variant, scrim
- [x] Radius (5): extra-small 4, small 8, medium 12, large 16, extra-large 28
- [x] Spacing (5): extra-small 8, small 16, medium 24, large 32, extra-large 40
- [x] Container (1): content 1120
- [x] Breakpoints (1): navigation-rail 840
- [x] Fonts (1): sans = Inter
- [x] Type scale (15): label-small 11, body-small 12, label-medium 12, body-medium 14,
      label-large 14, title-small 14, title-medium 16, body-large 16, title-large 22,
      headline-small 24, headline-medium 28, headline-large 32, display-small 36,
      display-medium 45, display-large 57
- [x] Weights (3): regular 400, medium 500, bold 700
- [x] Line heights (8): label-small 16, body-small 16, body-medium 20, body-large 24,
      title-large 28, headline-small 32, headline-large 40, display-large 64
- [x] Tracking (3): tight −0.02em, normal 0, wide 0.08em

### Theme page content

- [x] Color swatches (48) grouped surface / primary / secondary / tertiary / error / outline
- [x] Type specimen (size + weight + leading + tracking)
- [x] Radius, spacing, container, breakpoint specimens
- [x] Text styles mirroring the type scale; paint styles for semantic colors

## 2. Pages

- [x] Authentication (page created, empty)
- [ ] Websites (Paper: "Website")
- [x] Links (page created, empty)
- [x] Pixels (page created, empty)
- [x] Settings (page created, empty)

## 3. Artboards

### Authentication (138 nodes)

- [x] Authentication • Desktop 1440×900 — rebuilt (auto layout from the markup captured before the quota ran out; re-freeze to absolute once Paper is readable)
- [x] Authentication • Mobile 390×844
- [x] Authentication Cloud • Desktop 1440×900
- [x] Authentication Cloud • Mobile 390×844

### Websites (427 nodes)

- [ ] Website list • Desktop 1440×900
- [ ] Website list • Mobile 390×844
- [ ] Website statistics • Desktop 1440×900
- [ ] Website statistics • Mobile 390×844

### Links (377 nodes)

- [ ] Links • Desktop 1440×900
- [ ] Links • Mobile 390×844
- [ ] Link editor • Desktop 1440×900
- [ ] Link editor – Edit 1440×900
- [ ] Link editor • Mobile 390×844

### Pixels (203 nodes)

- [ ] Pixels • Desktop 1440×900
- [ ] Pixels • Mobile 390×844
- [ ] Pixel editor • Desktop 1440×900
- [ ] Pixel editor • Mobile 390×844

### Settings (152 nodes)

- [ ] Settings • Desktop 1440×900
- [ ] Settings • Mobile 390×844

## 4. Per-layer conversion rules

- [ ] Layer names preserved from Paper
- [ ] Fills bound to color variables (not raw hex), including page/artboard backgrounds
- [ ] Borders → inside strokes with `outline-variant` etc.
- [ ] Radii → radius variables (incl. pill / 28 on avatars)
- [ ] Text: family, weight, size, line height, tracking, color, alignment, wrap width
- [ ] ~90 SVG icons → editable vectors (paths), right size and paint
- [ ] Opacity, z-order, clipping on mobile status bars / overlays
- [ ] Auto-layout intent (gap, padding, alignment) where it maps cleanly
- [~] Buttons, pills, tabs, nav rows, table rows as components + instances — Brand, Tab set (State=Active/Inactive), Input, Button done from the Authentication screen; list/table rows wait for their screens
- [ ] Selection states (active tab, nav row, toggles) as variants

## 5. Verification

- [ ] Screenshot each FigCraft frame next to its Paper counterpart
- [ ] Fix text overflow / clipping per artboard
- [ ] Spot-check 3 repeating rows for lane alignment
- [ ] `design.audit` across the file (contrast, type, radii, spacing)
- [ ] Variable/style count matches Paper's 90 tokens
- [ ] Save `Kombu.figcraft`, leave FigCraft open
