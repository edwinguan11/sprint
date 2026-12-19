# 衝刺 — 中五第一學期考試溫習 App（build spec）

Build **one** front-end app for Edwin (HK S5 student, exam 2027-01-08 → 01-20). Everything lives in this folder. You write ONLY the files listed under "Deliverables". Do not rename or edit `tasks.js` (data is final); do not create extra pages or a build step.

## 1. Deliverables

| file | what |
|---|---|
| `index.html` | The whole app: HTML + `<style>` + `<script>` inline, plus `<script src="tasks.js"></script>` before the app script. ~1500–2500 lines is fine. |
| `manifest.webmanifest` | PWA manifest: name 「衝刺」, short_name 「衝刺」, start_url "./index.html", display "standalone", background_color "#f4eee1", theme_color "#1f5f52", icons `icon-192.png` and `icon-512.png`. |
| `sw.js` | Cache-first service worker: cache `./`, `index.html`, `tasks.js`, `manifest.webmanifest`, the two icons; bump cache name on change. Register only if `navigator.serviceWorker` exists. |
| `README.md` | 15 lines: what it is, how to run (`python -m http.server`), data lives in localStorage only. |

No frameworks, no CDN, no external fonts/images/network calls (the app is used **offline** inside an Android WebView in mainland China and on iPad Safari). Vanilla JS (ES2019 ok), no modules/imports (plain `<script>`), one file. All UI text in **繁體中文（香港口語書面）**. Icons must be inline SVG (hand-drawn feel: 1.8px stroke, round caps, no fills except tiny dots). No emoji in the UI except where specified.

## 2. Data contract

`tasks.js` sets `window.PLAN`:

```
PLAN.title, PLAN.examStart (ISO, +08:00), PLAN.dailyGoal (120)
PLAN.stages[] = { id, from, to, name, note, slots: { slotKey: "時段標籤" } }
PLAN.exams[] = { date, name, time, room, note }
PLAN.tips[] = { k, t, b }
PLAN.days[] = { date:"YYYY-MM-DD", stage:1..4, exams:["YYYY-MM-DD"], tasks:[ { id, slot, sub, min, pts, title, detail? } ] }
```
- `sub` ∈ math | chi | eng | ict | bafs | csd | prep | other. Define in app:
  `math 數學 #2f6690`, `chi 中文 #b0442c`, `eng 英文 #2f7d5c`, `ict ICT #6b4e8f`, `bafs BAFS #a5701c`, `csd 公社 #4c6b3a`, `prep 準備 #6f6a5f`, `other 其他 #6f6a5f`.
- `slot` key is looked up in that day's stage `slots` for the label.
- `exams[]` on a day lists dates into `PLAN.exams` — render as a **non-tickable exam strip** in that day's card (red ink, time, room, note).
- 34 days, 2026-12-18 → 2027-01-20. Do not hardcode dates in logic — read from `PLAN.days`.

### State (localStorage key `sprint_v1`)

```js
{
  v: 1,
  done: { [taskId]: { at: isoString, rating: 0|1|2, note: "" } },   // rating 0 未評 / 1 生疏 / 2 普通 / 3 熟
  custom: [ { id:"c_"+ts, date, slot:"after", sub, title, min, pts, detail:"" } ],
  ledger: [ { ts, pts, kind:"task"|"review"|"focus"|"allclear"|"streak"|"adjust", ref:"taskId|day|''", label } ],
  reviews: [ { id, taskId, title, sub, stage:0|1|2, due:"YYYY-MM-DD", added:"YYYY-MM-DD" } ],
  focus: [ { at: iso, min: 25, taskId: "" } ],
  allclear: [ "YYYY-MM-DD" ],
  settings: { goal: 120, theme: "auto"|"light"|"dark", sound: true },
  seen: { intro: true }
}
```
- Total points = sum of `ledger[].pts`. Every award appends a ledger row; unticking removes that task's `kind:"task"` row. Never store a running total separately.
- `DONE(taskId)` accepts tasks from PLAN.days or `custom`. Custom task pts = `5*Math.round((10+min*0.4)/5)` (min 5..180), min 0 not allowed for custom.
- Migration safety: wrap `JSON.parse` in try/catch; unknown fields ignored; a corrupt state must not white-screen (fall back to empty state + show a toast).

## 3. Visual system — "實體溫習手帳"

It must read like a **printed study planner / exam countdown board**, not a SaaS dashboard. No purple gradients, no glassmorphism, no neon, no big rounded-pill buttons everywhere, no emoji headers, no generic "Welcome back 👋". Square-ish corners (2–8px), thin ink rules, paper.

Tokens (CSS custom properties on `:root`, override under `[data-theme="dark"]`):
```
--paper:#f4eee1; --paper-2:#fbf7ec; --paper-3:#e9e1cf; --ink:#22282c; --ink-2:#5d635f; --ink-3:#8d8a7e;
--green:#1f5f52; --green-2:#2a7a68; --red:#c2402c; --rule:#cfc5ae; --shadow: 0 1px 0 rgba(34,40,44,.08), 0 10px 24px -18px rgba(34,40,44,.45);
dark: --paper:#14181a; --paper-2:#1c2225; --paper-3:#242b2e; --ink:#ece6d6; --ink-2:#a8a595; --ink-3:#77776c; --green:#3f9c85; --red:#e2604a; --rule:#333b3c;
```
- **Paper texture**: fixed full-screen `::before` overlay with an inline SVG `feTurbulence` noise data-URI at ~0.035 opacity, `pointer-events:none`, plus a faint dotted grid (`radial-gradient` 1px dots, 22px pitch) on the page background. Content sits above it.
- **Typography**: headings `font-family: "Noto Serif TC","Songti TC","PMingLiU","Noto Serif CJK TC",Georgia,serif;` with `letter-spacing:.04em`; body `"PingFang TC","Noto Sans TC","Microsoft JhengHei",system-ui,sans-serif`. Numbers (scores, timer, counts): serif + `font-variant-numeric: tabular-nums`. Headings large & tight (28–40px), labels tiny (11–12px, letter-spacing .12em, uppercase-ish for Latin).
- **Layout**: mobile-first, single column; `max-width:560px; margin:auto;` with a **fixed bottom tab bar** (3 tabs: 今日 / 計劃 / 進度) that looks like a ticket stub: paper-2 background, 1px top rule, active tab = ink underline drawing in + slight upward tick. Safe-area padding (`env(safe-area-inset-bottom)`). On ≥820px it stays a centered 560px column (a planner, not a dashboard).
- **Subject tag**: tiny ink-stamped label, 1px border in the subject colour at 45% alpha, text in subject colour, 11px, `border-radius:3px`, slight `transform: rotate(-1.2deg)`.
- **Card**: `paper-2` bg, 1px `--rule` border, 4px radius, soft shadow, a **3px left edge in the subject colour**, and a hairline red "margin line" feel: a vertical 1px `rgba(194,64,44,.18)` line 34px from the left inside day cards. Optional tiny "tape" strip (rotated 2deg, translucent) on the "而家做呢樣" card only — 1 detail, don't overdo.
- **Completed stamp**: rubber-stamp "完成" — 1.5px double border, 2px radius, red at .8 alpha, rotate(-9deg), serif bold 12px, `mix-blend-mode:multiply`, with a mask of noise so it looks inked. Appears over the right end of the task title when done.
- **Exam strip**: red ink frame, small 「考試」 label, exam name in serif 15px, time + room in tabular numerals. No checkbox.

## 4. Screens

### 4.1 今日 (default)
Top to bottom:
1. **Masthead**: left — date 「12月19日 · 週六」 in serif 26px with week-day; under it the stage name (e.g. 「第一階段 · 出發前伏案衝刺」) + a dashed rule. Right — a 36px round ink button that toggles light/dark (sun/moon drawn in SVG). App name 「衝刺」 small caps top-left above the date? Put a thin top line: left 「衝刺」 with a small red seal dot, right theme button.
2. **Countdown board** (the hero): dark green card (`--green`, paper-coloured text), looks like a departure board. Big line: 「距 數學 卷一 開考」, then a large countdown 「20 日 05:12:44」 — days in 44px serif, hours/min/sec in 20px, live ticking every second, tabular. When the first exam is over, roll to the **next** upcoming exam from `PLAN.exams`; after 1/20 show 「全部考完 · 辛苦了」. Under it a thin row of the next 2–3 exams as 「1/11 中文」 chips. Inside the card add a faint diagonal-stripe top edge (5px) like ticket perforation. If `today` is before the plan start, show days to 12/18 as 「溫習計劃 12/18 開始」.
3. **Score strip** (3 columns in one card, divided by 1px rules): left — **today's points** big serif number with `/ 120` and a 56px circular SVG progress ring filling (stroke draws around, animated 900ms cubic-bezier(.2,.8,.2,1)); middle — 總分 with level name; right — 連續打卡 N 日 (a small flame drawn in SVG that flickers, only when streak ≥ 1).
4. **Day strip**: horizontally scrollable 7-ish day chips (today ±4 days within the plan), each: weekday initial, day number, 3 tiny completion dots (filled = done), today = ink underline. Tap scrolls/loads that day (the whole page re-renders for the selected day, with a "返回今日" chip appearing in the masthead when not today). Selected chip uses a filled ink square.
5. **「而家做呢樣」 recommendation card** — the smart suggestion (§6). Paper card with tape strip: small label 「而家做呢樣 · 16:40」, the task title in serif 19px, a one-line reason in `--ink-2` 13px, and two buttons: primary dark ink button 「開始專注」 (opens focus timer for that task) and a text button 「換一個」 (cycles alternative suggestions). If nothing left to do today → the card shows the all-clear state with suggestion text + a secondary action (§6). This card must always exist and never be empty.
6. **Tasks of the selected day**, grouped by slot label: a small slot heading (thin rule + label, 11px letterspaced), then task cards:
   - Left: 26px square checkbox — paper bg, 1.6px ink border, 3px radius.
   - Middle: title (15px, 1.35 line-height). Meta row under it: subject tag · 「約 90 分鐘」 · 「+45 分」 (points in `--green` bold). If `detail` exists, show it in `--ink-2` 12.5px (not hidden).
   - Tap checkbox → complete: ink tick draws in (SVG path, 260ms), title gets an animated strike line (a 2px `--ink-3` line growing left→right in 220ms), the 完成 stamp slams in (scale 1.5→1, 300ms, tiny paper shake `translate` 2px), a 「+45」 chip floats up 40px and fades, the score ring/numbers roll up, haptic `navigator.vibrate(12)` and a soft tick sound (WebAudio, 900Hz sine 40ms, gain .05, only if `settings.sound`). After completion reveal a small row under the meta: 「記唔記得？ 生疏 · 普通 · 熟」 three tiny ink chips (choosing sets `rating`; 生疏/普通 schedules reviews, §5) and a 備註 textarea toggle (「加備註」).
   - Untick → reverse: remove ledger row, remove pending reviews for that task, no confetti.
   - **All-clear**: when every task of the selected day is done → award `allclear` +20 once per day (only when the day is today), fire paper-confetti (30 small rectangles in subject colours falling 900ms with rotation, CSS/JS, none left in DOM after), and shake a 「全日清晒」 stamp across the task list header. If the day is a past day being ticked late, show a tiny 「補做」 label on cards rather than a penalty.
   - Empty state for a day with no tasks: 「呢日冇安排，休息一下。」
7. **Timer launcher** row: 「番茄鐘 25 分鐘 · +5 分」 opens the focus overlay (§4.4).
8. **溫習法 card**: the day's tip (`PLAN.tips[(dayOfYear % tips.length)]`), `k` as a square seal, title, body; a 「全部溫習法」 link jumps to 進度 → 法寶典.

### 4.2 計劃
- Header: 「全部任務」 + overall progress 「已完成 12 / 84 · 14%」 with a 3px ink progress rule.
- Filter row: 全部 / 未做 / 已完成 / 自訂 (underline segmented, not pills).
- **Stage sections** (collapsed state remembered in a module variable, default: current stage open, others closed): stage name + date range + note (italic-ish, `--ink-2`), and per stage a completion count. Under it, day rows: 「12/19 週六」 + n/m + a row of tiny dots; tapping expands to the day's task cards (same component as 今日, checkboxes work here too) with a 「＋ 加一件」 ghost button under them.
- Custom task sheet (bottom sheet, slides up 280ms, drag-handle, backdrop fade): 標題 input, 日期 (`<input type="date">`, default = selected day, clamped to plan range is NOT required), 科目 chips, 預計分鐘 number input with −/+ steppers (5–180 step 5), live 「+N 分」 preview, 儲存 button (ink, full width). Custom tasks appear with a dashed border and a 「自訂」 tag; long-press (or a small ⋯ button) → 刪除 (confirm inline, no browser confirm()).
- A fixed floating 「＋」 round ink button bottom-right above the tab bar opens the sheet.

### 4.3 進度
Sections stacked, each a paper card with a serif section title:
1. **等級**: total points big (52px serif), level name + 「距下一級仲差 N 分」 with a segmented progress rule. Levels: 0 熱身, 150 入狀態, 400 穩打穩紮, 800 越戰越勇, 1400 衝刺期, 2200 壓線衝刺, 3200 狀元. On crossing a threshold (in the tick handler) show a 1.6s full-screen seal overlay: huge red stamp with the new level name slamming in (scale 2→1, rotate -8deg) + 「升級」, then fade; plus +30 分 `kind:"adjust"`? No — level-up gives no points, just the stamp.
2. **連續**: current streak, best streak, days completed; a 34-cell heat calendar (Dec 18–Jan 20, 7 columns Mon–Sun) where each cell is tinted by completion ratio (0 = paper-3, 1 = `--green`, with 4 steps), today outlined; exam days marked with a small red dot; tap a cell → jump to that day in 今日 view.
3. **14 日積分**: SVG bar chart, bars animate height in (~500ms staggered 20ms), today bar in `--red`, others `--green`; a dashed line at `goal`; axis labels every other day (12/19, 12/21…) in 10px.
4. **各科完成度**: for each subject that has PLAN tasks: tag + `done/total` + thin bar in subject colour + 「生疏 N」 count if any. Sort by total desc.
5. **複習隊列**: due today (or overdue) review items as compact rows: title + 「第 1 次回想 · 1 日前標為生疏」 + a small ✓ button (awards +10, advances the interval, §5) and a 「跳過」 text button (pushes due +1 day). Empty: 「冇到期複習。做完任務記得評『生疏 / 普通』，呢度會自動排。」
6. **弱項**: tasks with rating 1 (生疏), grouped listing with subject tag and the date; a hint 「考前 3 日只睇呢啲同錯題簿」. Empty state text.
7. **溫習時間**: total focus minutes + 番茄 count + 今日 focus minutes; small text. 
8. **溫習法寶典**: all `PLAN.tips` as an accordion (tap to expand body; first closed). 
9. **設定**: 每日目標 (stepper 40–300 step 20), 主題 (跟系統 / 淺色 / 深色), 音效 toggle, 匯出備份 (downloads `衝刺備份-YYYYMMDD.json`; if `window.AndroidBridge && AndroidBridge.saveFile` use `AndroidBridge.saveFile(name,'application/json', btoa(unescape(encodeURIComponent(json))))`), 匯入備份 (opens a sheet with a `<textarea>` paste box + 確認匯入, validates shape, merges by replacing state, confirms inline 「會覆蓋現有記錄」), 重設 (double confirm inline). Keep all controls as thin bordered ink controls, not iOS toggles.

### 4.4 Focus overlay (番茄鐘)
Full-screen sheet over everything, page bg darkened, card is dark green 「黑板」 with paper text. Shows: task title (or 「自由專注」), mode chips 25 / 45 / 60, a large SVG ring (r=92) whose stroke drains smoothly (update via rAF or 250ms interval, computed from an **end timestamp** so backgrounding/screen-off does not drift; persist `focusTimer` in state so reopening restores), huge digits `mm:ss`, buttons 暫停/繼續 · 放棄 (closes, no points) · 完成. On natural completion: +`round(min/5)` 分 as `kind:"focus"`, push to `focus[]`, ring flashes, chime (two-note WebAudio), vibrate [15,60,15], overlay shows 「專注完成 +9 分」 with a stamp, auto-close after 1.6s. Request `navigator.wakeLock` if present (silently ignore failures). If a task was attached, offer 「順手打勾」 button in the completion state.

## 5. Points, streak, spaced review

- Task tick: +`task.pts` (`kind:"task"`). Past-day tasks: full points, no penalty. All-clear (today only, all tasks of today incl. custom done, ≥1 task): +20 once (`allclear` array).
- Streak: consecutive days ending today (or yesterday if today has no completion yet) where ≥1 task/review was completed. Award `streak` +10 at the moment the streak first reaches each multiple of 3 (3, 6, 9…), once per milestone.
- Focus session: +round(min/5).
- Review done: +10.
- Spaced review scheduling: on rating 1 (生疏) → push `{stage:0, due: today+1d}`; rating 2 (普通) → `{stage:0, due: today+3d}`; rating 3 (熟) → nothing. Completing a review: stage 0 → due +3d (stage 1); stage 1 → due +7d (stage 2); stage 2 → remove (graduated). Skipping: due +1d. Rating may be changed later; rescheduling replaces the pending review for that task. "today" = local date string `YYYY-MM-DD` (never use `toISOString().slice(0,10)` — it's UTC; write a `ymd(d)` helper). Day rollover: a single `setInterval` every 30s re-checks `ymd(new Date())` and re-renders if it changed (so the app stays correct if left open overnight).

## 6. 「而家做呢樣」 recommendation (this is the heart — make it feel smart, not random)

Inputs: current local time, selected day's remaining tasks, today's remaining, review queue due, weak subjects (rating 1), days to next exam.

Algorithm (deterministic, no randomness except 換一個 cycling):
1. If a due review exists and (selected day is today) and it is before 21:30 → candidate A: a review, reason like 「你 1 日前將《論語》標咗做生疏，今日係第 1 次回想（+10 分）。」 Put reviews **after** remaining core tasks unless it's after 20:30 or the review is overdue.
2. If the selected day has remaining tasks: pick by clock:
   - 06:00–12:30 → first remaining task of the earliest slot.
   - 12:30–18:00 → the remaining task with the **highest pts** (core).
   - 18:00–22:00 → the shortest remaining task if fewer than 90 min remain until 22:30, else the highest-pts remaining.
   - 22:00–23:30 → if a 「早睡」 task is among the remaining → that one; else the shortest remaining; reason mentions 「夜喇，做完呢件就收工」.
   - 23:30–06:00 → 「而家最緊要係睡。記憶靠睡眠鞏固，聽朝 7 點再開工。」 (no start button; show 「睇聽日」 instead).
3. Reason line must cite the real numbers: remaining count & total minutes, minutes left until 22:30, days to next exam, and (when relevant) that the subject is the next exam. Examples:
   - 「而家 16:40，今晚 22:30 前仲有 350 分鐘。今日仲有 3 項（約 180 分鐘），夠做，仲有時間覆錯題。」
   - 「下星期六 8:30 考數學，呢項係今日主攻，做完先好轉科。」
   - 「今日時間唔多：仲有 2 項（約 150 分鐘），得返 80 分鐘。先做最短嗰項開個頭。」
   - 「你嘅 ICT 有 3 項標咗生疏，考 ICT 前只剩 12 日。」
4. If the selected day is not today: skip time-of-day logic; recommend the first remaining task of that day with 「呢日仲有 N 項未做」.
5. If all today's tasks are done: title 「今日 3 項全清」, reason with points earned today and streak; actions: 如果有到期複習 → 「做複習」; else 「睇聽日嘅安排」 (switches selected day to tomorrow); if after 21:00 add 「早啲休息」 text.
6. 換一個 cycles through alternative candidates (other remaining tasks in priority order, then reviews) with a 180ms fade-slide swap.

Also: if there are unfinished tasks from **past** days, show a small dismissible-looking note under the score strip: 「有 N 項舊任務未清（最早 12/18）」 tapping jumps to the 計劃 tab filtered to 未做 — but do not nag with modals.

## 7. Animation inventory (must actually be implemented, cheap & crisp)

- Task tick: SVG path draw (stroke-dashoffset, 260ms ease-out), strike line width grow (220ms), stamp scale+rotate (300ms cubic-bezier(.34,1.56,.64,1)), subtle row shake (keyframes, 160ms), floating +pts chip (700ms, translateY -44px, opacity 1→0).
- Points counter: number tween (rAF, 500ms ease-out). Progress ring: stroke-dashoffset transition 900ms.
- Tab switch: content `opacity` 0→1 + translateY 8px→0 (220ms) with staggered cards (40ms each, max 6). Never animate `transform` on an ancestor of a fixed element (breaks fixed positioning in the Android WebView).
- Bottom sheet: translateY 100%→0 (300ms cubic-bezier(.22,1,.36,1)), backdrop fade; close reverses (220ms).
- Accordion: grid-template-rows or max-height transition 240ms.
- Countdown seconds tick: digits swap with a 120ms slide (no layout shift).
- Confetti on all-clear; seal slam on level-up; flame flicker on streak; chart bars grow; heat cells fade in staggered.
- `prefers-reduced-motion: reduce` → disable confetti/flames, keep instant state changes.
- Every tappable element: `:active` scale(.97) or bg shift, `-webkit-tap-highlight-color: transparent`, `user-select:none` except inputs. Buttons must have `cursor:pointer`, `touch-action:manipulation`.

## 8. Robutness / UX rules

- Everything must work from `file:///android_asset/index.html` (no fetch of local JSON — `tasks.js` is a script), no history API needed, no alert()/confirm()/prompt() (draw own sheets/toasts).
- Toast component: bottom above tab bar, paper-3 bg, ink text, 1.8s, slide-up 180ms; used for 「已加入 +35 分」/「已刪除」/ errors.
- Empty/edge cases: today after 1/20 → show 「考試完結」 state on 今日 (masthead + countdown card shows 全部考完, tasks list shows last day); before 12/18 → 今日 shows the first day's tasks as 預覽 with no bonus.
- No horizontal scroll except the day strip and filter row. No text smaller than 11px. Tap targets ≥ 40px. Buttons never wrap awkwardly at 360px width.
- Rendering: single `render()` per screen built from state; event delegation on the app root with `data-act` attributes. Keep it simple and bug-free rather than clever.
- Test hooks: expose `window.__app = { state, PLAN, render, reset }` for the parent's automated checks.

## 9. Acceptance checklist (verify yourself before finishing)

1. Opens with no console errors from `file://` and over `http://127.0.0.1`.
2. Today (2026-12-19) shows 3 tasks, countdown to 1/8 8:30 數學, recommendation card referencing the 3 tasks, correct stage name.
3. Ticking a task: tick animation, +45, today total 45/120, ring animates, 完成 stamp, rating chips appear; unticking reverts points to 0 and removes reviews.
4. Ticking all 3 → +20 all-clear once, confetti plays, re-ticking does not double-award.
5. 生疏 → 複習隊列 gets an item due tomorrow (check state), completing the review gives +10.
6. Custom task: add 「背 《岳陽樓記》 第 2 段」 today, 30 分鐘 → +20 分, appears in 今日 + 計劃 with 自訂 tag, deletable.
7. 計劃 tab lists 34 days in 4 stages, counts add up, expanding 12/23 shows the 2 上海 tasks, 1/8 shows the exam strip.
8. 進度: totals consistent with ledger, heat grid 34 cells, bar chart 14 bars, 各科 bars, tips accordion, export JSON opens/copies, import validates.
9. Focus timer 25 min completes in background-safe way (simulate by setting end timestamp in the past → completion awards +5 and logs session). 
10. No external network requests of any kind. Works at 360×640 and 430×932 and desktop 1280 (centered 560).
11. `data-theme="dark"` looks intentional (not just inverted), and the theme toggle persists.
