# 衝刺 — 中五第一學期考試溫習手帳

單頁離線溫習計劃工具（2026-12-18 → 2027-01-20），無任何框架或外部網絡依賴，可於 Android WebView（`file:///android_asset/index.html`）或 iPad Safari / Chrome 使用。

- 網頁版：https://edwinguan11.github.io/sprint/
- Android APK：https://edwinguan11.github.io/sprint/sprint-1.6.1.apk

## 功能
- 34 日 / 79 項計劃任務、打勾完成、積分＋等級＋連續打卡、全清彩紙
- 「而家做呢樣」智能建議（按時間、剩餘分鐘、考試日調整）
- 番茄鐘（全屏黑板倒數、timestamp 計時，鎖屏唔走鐘）
- 間隔複習（生疏／普通／熟 → 1／3／7 日後回想）、弱項清單
- 自訂任務：可設**每天／每星期**重複至指定日期
- 專注守衛（Android）：打開 Instagram 等指定 App 即被帶返嚟攔截（需開啟無障礙服務「衝刺守衛」）

## 檔案
- `index.html` — 主程式（HTML / CSS / JS 全部內嵌）
- `tasks.js` — 溫習計劃與考試日程資料（`window.PLAN`）
- `manifest.webmanifest` / `sw.js` — PWA 清單與離線快取
- `android/` — WebView APK 外殼（`cd android && VC=<n> VN=<ver> python build_apk.py`）

## 本機啟動
```sh
python -m http.server 8000
```
然後開啟 `http://localhost:8000/`。

## 資料儲存
所有紀錄只儲存於裝置的 `localStorage`（鍵名 `sprint_v1`）；專注守衛設定存於 APK 的 SharedPreferences。建議定期「進度 → 設定 → 匯出備份」。
