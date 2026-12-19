# 衝刺 — 中五第一學期考試溫習手帳

單頁離線溫習計劃工具（2026-12-18 → 2027-01-20），無任何框架或外部網絡依賴，可於 Android WebView（`file:///android_asset/index.html`）或 iPad Safari / Chrome 使用。

- 網頁版：https://edwinguan11.github.io/sprint/
- Android APK：https://edwinguan11.github.io/sprint/sprint-1.0.1.apk

## 檔案
- `index.html` — 主程式（HTML / CSS / JS 全部內嵌）
- `tasks.js` — 溫習計劃與考試日程資料（`window.PLAN`）
- `manifest.webmanifest` — PWA 清單
- `sw.js` — 離線快取 Service Worker
- `android/` — WebView APK 外殼（`python android/build_apk.py`，帶 `VC`/`VN` 環境變數）

## 本機啟動
```sh
python -m http.server 8000
```
然後開啟 `http://localhost:8000/`。

## 資料儲存
所有完成紀錄、積分帳本、複習隊列、自訂任務、番茄鐘記錄與設定均**只儲存於裝置的 `localStorage`（鍵名 `sprint_v1`）**，不會上傳到任何伺服器。建議定期喺「進度 → 設定 → 匯出備份」備份 JSON。
