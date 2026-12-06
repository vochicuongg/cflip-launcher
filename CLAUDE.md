# CLAUDE.md — CFlip Launcher (cflip-launcher)

Project guide for AI agents working on this repo. Read this file first. The
owner is **Cường** (GitHub `vochicuongg`). He communicates in Vietnamese;
answer in Vietnamese, short and practical. His Windows copy is `D:\cflip-launcher`.

## What this is

- **CFlip** — Cường's personal clean-room cover launcher for the **Galaxy Z
  Flip5**. Package `com.cuong.cflip`. Kotlin 2.0.20, Compose Material3,
  AGP 8.5.2, minSdk 33, target/compileSdk 35.
- **Repo:** `vochicuongg/cflip-launcher`. Remote `main` head: `e63d1b2`
  (re-check with `git ls-remote` before acting).
- **Cover screen:** AssistiveTouch-only (Presentation deleted in 3.0.0).
  `CoverControlCenter` (4-tab panel), `CoverRotateHost` (FOLLOW/LOCK),
  **4 Samsung cover widgets** (352×339, keyguard, sub_screen), notifications
  with RemoteInput reply, media controls, quick controls, mirror via
  MediaProjection.
- **Device:** Galaxy Z Flip5, USB serial `R5CW727NG0B`; Wi-Fi adb
  `192.168.0.101:42091`. Secure Folder user 150: `pm list packages` needs
  `--user 0`.
- **Build:** owner builds/installs on **Windows** (he holds the release
  keystore). The agent VM's Gradle build is broken — do not rely on it.
  After every push to `main`, report with his block:
  ```bat
  cd /d D:\cflip-launcher
  git pull
  gradlew.bat assembleRelease
  adb install -r app\build\outputs\apk\release\app-release.apk
  ```

## Golden rules (do not break these)

1. **No competitor names anywhere in this repo** — code, comments, docs, or
   commit messages. Banned: "NineFlip", "9 Flip", "Z Flip Cover Power",
   "PowerFlip". Say "the reference app" instead. (`NineFlipSlider` was
   already renamed to `PanelSlider`.)
2. **Samsung's cover host does NOT follow the stock-Android widget
   contract.** No delayed/debounced `notifyAppWidgetViewDataChanged`, no
   non-null `getLoadingView()` without on-device proof. Required: immediate
   notify in `onUpdate` AND `refreshAll`, `getLoadingView()` returns null.
3. **Shizuku is DECLINED** ("Không nên tích hợp Shizuku"). Never propose it.
4. **Group order:** apps in a user-arranged group must NOT be re-sorted
   alphabetically. Vietnamese A-Z applies only to ungrouped apps.
   (`AppSort` mode 0 is a pass-through.)
5. **Quick Panel taskbar (QS tile) design is frozen** as in `567f85a` (filled
   rounded cards, 18 dp radius, #23262B fill, mint when active). Fix tile
   *behaviour*, not its look. Proportions: 44 dp icon zone, 10 sp labels,
   tab close unit 44 dp.
6. **Ask before adding new tooling** (apktool unapproved since 2026-11-15)
   and before merging into `main` beyond authorization.
7. **Verify on the remote after every push.** Remote SHAs are authoritative.
   Never claim a push is done from the push call alone.
8. **Only the owner's on-device confirmation counts** ("ổn áp", "ngon rồi").
   A quick "Ngon luôn" with no specifics is NOT verification.

## Layout

- `app/src/main/java/com/cuong/cflip/` — all Kotlin sources.
- `widget/AppGridSnapshot.kt` — snapshot store/builder. `widget/WidgetIconCache.kt`
  — icons from each app's **launcher-activity icon** (`getLaunchIntentForPackage`
  → `getActivityIcon`, fallback `getApplicationIcon`). Samsung theme/icon-pack
  icons are NOT readable by third-party apps.
- `cover/CoverControlCenter.kt` — Quick Panel; tile state machinery
  (`tileWithLabel`, `repaintStateTile`, `tileStateRefreshers`,
  `refreshTileStates()` from `cachedReopen`).
- `ui/GroupEditorScreen.kt` — group editor (scrolls as ONE surface; header is
  the LazyColumn's first `item {}`, search is a `stickyHeader`).
- `app/src/main/res/xml/appgrid_widget_info.xml`,
  `samsung_appgrid_widget_info.xml` — the two widget infos.
- `auto-test.py` at repo root. `read()` = Kotlin sources, `readres()` =
  `app/src/main/res`. **4 failures are pre-existing and unrelated** (brightness
  clamp/label, MainScreen position reset, Good Lock / MultiStar mention).
  Do not chase them.

## Facts proven on device

- Cover screen is **display 1**; framebuffer **748×720 at rotation=0**; status
  bar along logical y=0. Only `adb shell input -d 1 swipe 374 10 374 400 280`
  opens Samsung's cover notification panel.
- **App Grid snapshot:** ONE process-wide snapshot (top view + every group's
  members), icons pre-rendered at exact host px (**1x**, ~15–20 MB). Rebuild
  only on dataset-signature change (open group NOT in the signature). **Never
  publish an empty snapshot.** Disk persistence: JSON + one PNG per
  package+size. Icon sharpness at 1x is a standing watch item (was 2x).
- **Widget effects (`8d10bab`):** layout animation (fade + rise + scale
  0.88→1, 210 ms, 6% stagger) + pressed mint glow. Press glow is guaranteed;
  whether the host renders the cascade is **unconfirmed**.
- **Samsung shade investigation — CLOSED:** a normal app cannot open Samsung's
  cover notification panel on this SystemUI build (all in-app routes failed:
  global actions, status-bar reflection, a11y gestures). Full REA report:
  `~/workspace/systemui-analysis/FINDINGS.md` (owner's machine, outside repo).
  "Thông báo" tile now opens CFlip's own notifications tab. If revisited:
  only privileged display-1 input injection or listening to SystemUI's
  `EXPANDED`/`COLLAPSED` broadcasts (receive-only).

## Open items (re-check before acting)

- **Widget preview in Samsung's picker still blank.** `CFlipAppGrid` logcat
  still owed (`adb logcat -d -s CFlipAppGrid`); also unknown whether the
  in-app drawer preview shows apps.
- **Static-preview fallback — prepared, awaiting owner's choice:** branch
  `fix/appgrid-static-preview`, commit `578fa80` — exists **only on the
  previous agent's VM, not on the owner's machine or remote**. It adds
  `res/layout/widget_appgrid_preview.xml` (2×4 fixed sample cells) and points
  `previewLayout` at it in both widget infos. Choices: (1) push the branch to
  test first (recommended), or (2) merge straight into main. Hypothesis, not
  proven cause (no `CFlipAppGrid` log yet).
- **900 ms burst fix (`8db09fe`)** — awaiting device test (slow double-tap /
  triple-tap from dimmed state locks; lone tap waits 900 ms).
- **Group editor scroll fix (`e63d1b2`)** — awaiting device check.
- **Do NOT push** `app/src/main/res/drawable/ic_sec_*.xml` (Samsung icons,
  personal use only).
- **Likely fresh-clone build break (found 2026-12-07, not yet confirmed by a
  clean build):** tracked `cover/CoverControlCenter.kt` at `e63d1b2` uses
  `R.drawable.ic_sec_cast`, `ic_sec_notification`, `ic_sec_settings`, but no
  `ic_sec_*` resource is tracked in git — the 23 files exist only untracked on
  the owner's machine. His local build resolves them; a fresh clone (Muse's
  verification) should fail with unresolved references. Fix needs the owner's
  choice: replace those 3 with own vectors in tracked code, or keep the Samsung
  icons local-only and remove the references from `main`.

## Owner's Windows checkout (`D:\cflip-launcher`, verified 2026-12-07)

- `main` = `e63d1b2`, level with `origin/main`; no tracked file modified.
  Local branches: `main`, `samsung-icons-360-vc30` (`629e07d`, do not push),
  `samsung-icons-local` (`4d34214`), `vc30-code-only` (`f4d5a45`, vc258).
- `app/build.gradle.kts` on main: `versionCode = 258`,
  `versionName = "3.9.0-samsung-local"`, Java 17.
- **Never commit these untracked files:** `systemui.apk` (96,798,651 bytes),
  `sysui-dump.txt`, the four reference-app `log-*.txt` files (their file names
  contain a banned name, rule 1), and `CLAUDE.md` itself (it quotes the banned
  names in rule 1). Worth adding to `.gitignore` with the owner's OK.
- Zero-byte clutter in the root (`A`, `adb`, `call`, `cd`, `Compilation`,
  `copy`, `FETCH_HEAD`, `git`, `Run`, `Task`, plus `Get` with a stray Gradle
  help line) — leftovers of mistyped shell redirects; delete only with his OK.
- `D:\cflip-launcher\cflip-launcher\` is a separate nested git clone (`main`,
  `9d75735`), untracked — don't edit it by mistake.
- Agent shell here is Windows PowerShell 5.1; the owner's OneDrive profile
  fails to load in the sandbox ("Access is denied") — harmless noise.

## Working with the owner

- He also runs Mr Ben Jeep Tours (`mrbenjeeptours.com`) and Xe Máy Ngọc Mười
  (`xemayngocmuoi.com`) — separate repos; do not mix their rules in here.
- **Standing push permission (2026-11-25):** push to his repos without asking
  each time; verify on the remote and report with the pull/build/install block.
  Merging into `main` and new tooling still need his explicit word. (A push
  still surfaces an approval card he taps.)
- **Verification workflow:** after any push, the owner asks another agent
  (Muse) to **clone the repo fresh and verify** the change. Keep commits
  atomic and independently verifiable; never claim "done" without remote
  verification.
- **Agent preferences:** `D:\claude-mode\CLAUDE.md` — first reply line
  `[Slender]`, address him as Slender, reply in his language, never invent
  offsets/signatures/API behaviour, deliver complete work, honest build/test
  status, only software he is entitled to modify. That folder also holds the
  reference app's XAPK + `xapk_extracted/` (analysis material, outside repo).
- He corrects fast, often at code level, often with a screenshot. When he says
  "nội dung" he means the content inside, not the box geometry.
- **Full history:** read `docs/HISTORY.md` only when you need background
  (dated changelog with commit refs). Do not re-read it every session.
