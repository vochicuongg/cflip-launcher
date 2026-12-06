# HISTORY — CFlip Launcher

Dated changelog with commit refs, moved out of `CLAUDE.md` (text carried over
unchanged from the previous `CLAUDE.md`, 2026-12-07). Newest first. Read only
when you need background.

## History

- **2026-11-21 — group editor scroll fix (`e63d1b2`, remote main head):** the
  editor was clipped to a sliver on the cover; now scrolls as one surface.
  **Awaiting the owner's device check.**
- **2026-11-21 — group-order protection (`7cc9cb0`)** + **Vietnamese sorting
  (`e83ba51`)**: `AppSort.labelComparator()` uses a `java.text.Collator` for
  `Locale("vi", "VN")`; signature element `sortVi2`.
- **2026-11-21 — widget icon source (`efa78ac`)**: launcher-activity icons
  (see Layout in `CLAUDE.md`); signature gained `iconSrc2`.
- **2026-11-21 — state-true tiles (`e724309`):** every taskbar button shows
  its active state truthfully. QS grid: Wi-Fi (`WifiManager.isWifiEnabled`;
  manifest gained `ACCESS_WIFI_STATE`), Bluetooth, Internet
  (`Settings.Global` `mobile_data`), NFC (fill+label only), rotate/torch/DND,
  plus the vc35 settings-opening tiles (**Dữ liệu / Chia sẻ Internet / Máy bay
  / Vị trí**) via `tileRow` returning the card+label `Pair` (hotspot via
  reflective `getWifiApState` == 13 with dark fallback; airplane via
  `airplane_mode_on`; location via `isLocationEnabled`). Owner confirmed the
  Dữ liệu fix ("Ổn rồi").
- **2026-11-21 — design stage 1 (`567f85a`):** QS tiles became filled rounded
  cards; tab-bar close became a circular unit; section labels letter-spaced;
  widget cell radius 12→16 dp.
- **2026-11-21 — burst dead-zone fix (`8db09fe`):** both openers post the
  single-tap runnable with `tapBurstWindowMs` (**900 ms**) instead of
  `doubleTapTimeout` (500 ms). Accepted trade-off: a lone single tap now waits
  900 ms instead of 500 ms. **Awaiting device test** (slow double-tap = Lock
  from the dimmed state, triple-tap too).
- **2026-11-21 — tap bursts (`e273a79`) then burst hardening +
  `CFlipGesture` diagnostics (`96f7d51`):** object-level `lastTapUpAt`; a
  cancelled CLEAN press (≤400 ms, unmoved) counts as a tap.
- **2026-11-21 — case-friendly double-tap + `CFlipAppGrid` diagnostics
  (`29ec61c`):** ≥500 ms double-tap window, 6 dp edge insets.
- **2026-11-21 — double-tap regression fix (`3d0a2d6`):** rounded-rect hit
  area (cr = 0.55 × half), guard skipped while `pendingSingleTap`.
- **2026-11-21 — opener touch-area fix (`d54fa91`):** swipe-bar window shrunk
  to hug the visible bar; bubble got a hit-test + `FLAG_NOT_TOUCH_MODAL`.
- **2026-11-21 — Accessibility → Quick Panel (`f3aab67`):** if the Quick
  Panel feature is enabled, switching Accessibility ON shows the Quick Panel
  immediately; if off, nothing.
- **2026-11-20 — widget snapshot architecture (`499fffc`) + disk persistence
  (`96d016b`):** see "Facts proven on device" in `CLAUDE.md`. Owner confirmed
  the placed widget is stable ("ổn áp"). Full diagnosis report (outside the
  repo, on the owner's machine): `~/workspace/widget-lag-analysis/BAO-CAO-WIDGET-LAG.md`.
- **2026-11-20 — hotfix (`cb0feec`):** an assumption imported from the
  reference app (delayed notify / non-null loading view) broke the widget:
  it showed ONLY folder tiles, every app cell empty. Origin of golden rule 2.
- **2026-11-20 — `vc30-code-only` merged into `main`** via PR #1 (merge commit
  `2bec391`, 260 commits, +17,595/−1,472). Main now carries vc258 + the widget
  lag fix. Remote branch `vc30-code-only` was 292 vs 33 commits ahead, with
  extra Custom Groups, BootReceiver, swipe indicator, etc.
- **2026-11-20 — competitor-name sweep:** owner's explicit direction; swept
  across all 46 tracked text files (the slider class became `PanelSlider`).

## Samsung notification-shade investigation — details (CLOSED 2026-11-21)

- All in-app routes failed on-device, including a non-short-circuiting
  diagnostic sequence (`bf94ee5`): GLOBAL_ACTION_NOTIFICATIONS,
  GLOBAL_ACTION_QUICK_SETTINGS, status-bar reflection
  (`expandNotificationsPanel`; manifest has `EXPAND_STATUS_BAR`), accessibility
  `dispatchGesture` pull-downs (dispatched + COMPLETED per `CFlipShade` log,
  but a11y gestures never reach display 1). Earlier fallback chains
  short-circuited on the first route returning `true`.
- **REA verdict** on the pulled SystemUI APK (96,798,651 bytes; full report
  outside the repo: `~/workspace/systemui-analysis/FINDINGS.md`): the
  swipe→panel path is entirely internal (`SubScreenQuickPanelWindowView` →
  `SubScreenQSEventHandler` → `SubScreenQuickPanelWindowController`); the cover
  controller's `animateExpandSettingsPanel` is never registered with
  CommandQueue; it does not implement `expandNotificationsPanel`;
  `SubHomeActivity` ignores its intent; the only subscreen receiver handles
  collapse only. SystemUI broadcasts `com.android.systemui.subscreen.EXPANDED`
  / `COLLAPSED` (not protected) — CFlip could LISTEN, receive-only.
- **Final state** (`ab87055`): diagnostics removed; "Thông báo" tile opens
  CFlip's own notifications tab (`selectTab(1)`);
  `QuickControls.expandNotificationShade` + `EXPAND_STATUS_BAR` remain as
  unused utilities.

## Related work (outside this repo)

- **G Navigation APK reverse engineering** (tracked goal): APKPure XAPK v2 for
  G Navigation (`com.gnavigation.mobile`, v2.0/code 1582, minSdk 32,
  targetSdk 36; base APK signed v2+v3) in `~/workspace/apk-analysis/`.
  Report: `~/workspace/apk-analysis/BAO-CAO-REA.md`. REA tooling: skill
  `reverse_engineer_anything`, connector `custom.rea` (rea-agents 6.9.0) with
  Temurin JDK 21 and audited jadx-headless-mcp under `engines/`; **apktool is
  NOT installed — do not install without asking.**
- **Design skills** installed 2026-11-21 on the owner's machine
  (`~/workspace/custom-skills/`): `ui-ux-pro-max`, `design-system`,
  `ui-styling`, `frontend-design`, `theme-factory`, `mobile-app-ui-design`.
- **GitHub pushes (previous agent environment)** went through the connector
  `push-files` (UTF-8 text only, no binaries; the VM shell had no GitHub
  credentials). Remote verification via `get_file_contents` with
  `ref` = `refs/heads/main`.
