# AirAware 空氣品質行動助手
115 應用軟體實習 期末專題，第 12 組
第 12 組（組員資料請見課堂評量表）
（班級、組長與實際分工由組員確認）

## 1. 建置、執行
本壓縮包含 Java、XML、Manifest、Gradle 設定與原創 Lottie JSON，沒有 API 金鑰。
目前未在 Android Studio 編譯或啟動，亦未取得真實 API 回應。請先完成下列測試。
本版已補齊官方 Gradle 8.11.1 Wrapper（含 JAR 與執行檔）；仍需本機安裝 Android SDK Platform 35，並實際同步、建置、執行。

直接在 Android Studio 選 File → Open，選擇 repository 根目錄並執行 Gradle Sync。若因原有 Android Studio 環境不相容，以下為替代方式：
1. Android Studio → New Project → Empty Views Activity（不要選 Compose）。
2. Name: MyApplication；Language: Java；Package name: com.example.myapplication。
   Minimum SDK 建議 API 23。先讓空專案 Gradle Sync 成功。
3. File → Open，確認新專案所在資料夾。保留 Android Studio 產生的 gradlew、gradlew.bat、gradle/wrapper/gradle-wrapper.jar 和 local.properties。
4. 將本包的 app/src/main 整個資料夾覆蓋到新專案 app/src/main。
   如果專案仍有原本的 MainActivity.kt 或重複套件檔案，移除重複檔案；不要移除預設 Gradle Wrapper。
5. 若使用本包的完整 Gradle 設定：移除空專案同名 .kts 設定（settings.gradle.kts、build.gradle.kts、app/build.gradle.kts），
   將本包同名 .gradle 檔、gradle.properties、gradle/wrapper/gradle-wrapper.properties 放至對應路徑。
   本包指定 AGP 8.9.2 / Gradle 8.11.1 / JDK 17 / compileSdk 35 / targetSdk 34。
   SDK Manager 安裝 Android SDK Platform 35，Gradle JDK 選 Embedded JDK 17 或相容 JDK。
   或保留新專案相容的 Gradle 配置，只將 namespace/applicationId 改成上述 package、
   app dependencies 加入 implementation("com.airbnb.android:lottie:6.6.7")，
   compileSdk 設為至少 35，並確認 minSdk >=23。
6. Sync Now，Build > Make Project，選 API 34 或 35 模擬器，按 Run。
7. 首次執行須可連網。主畫面選城市，等到「已取得 API 資料」。
   若 API 被阻擋，請檢查 Logcat 的 AirAware 訊息，不要假造資料，不要停用 TLS 驗證。
8. 中文朗讀需模擬器有 TTS 引擎與繁體中文語音（設定 → 無障礙 / 文字轉語音，依系統版本而異）。

## 2. 開發架構
15 個 Java 類別、6 個 layout XML，5 個 Activity。包名 com.example.myapplication。
- MainActivity：下拉選城市、API 背景工作、主畫面、收藏、語音。
- AirApi：HTTPS GET + JSONObject/JSONArray 解析、最多 12 小時預報。
- AirReading/ForecastPoint/City/Cities/HistoryEntry：資料模型。
- Aqi：美國 AQI 分級與數值顯示。
- AirDb：SQLite 收藏與歷史；每個城市+模型時間唯一，離線快取。
- ForecastActivity/FavoritesActivity/HistoryActivity/AboutActivity：功能頁面。
- SpeechHelper：Android TextToSpeech；RowAdapter：自訂 ListView。
- activity_main.xml、activity_forecast.xml、activity_favorites.xml、activity_history.xml、
  activity_about.xml、item_row.xml。
- res/raw/air_pulse.json：原創本機動畫，API 載入時使用 Lottie。
- AndroidManifest.xml：INTERNET 權限、TTS_SERVICE 查詢、5 Activity 註冊。

## 3. 評分技術
外部 API：Open-Meteo Air Quality API（免金鑰、非商業用途）。
課堂三項：Activity/Intent、ListView/BaseAdapter、SQLiteOpenHelper。
額外也使用 Toast、AlertDialog、後台 ExecutorService。
課外延伸兩項：Lottie 動畫、Android TextToSpeech 文字轉語音。

資料來源：Open-Meteo / CAMS ENSEMBLE。
https://open-meteo.com/en/docs/air-quality-api
https://www.airnow.gov/aqi/aqi-basics/
https://github.com/airbnb/lottie-android
https://developer.android.com/reference/android/speech/tts/TextToSpeech
注意：模型估算，不是即時測站實測；使用美國 AQI，而非臺灣官方 AQI。

## 4. 功能驗收（請自己完成測試，保留實際截圖）
| 測試 | 操作及預期結果 |
|---|---|
| A | 開啟 APP，選臺北，顯示 AQI、PM2.5、PM10、原始模型時間。若失敗明確顯示錯誤。 |
| B | 改選高雄，重新查詢，資料與城市一致；快速切換城市，舊回應不覆寫新畫面。 |
| C | 點查看 12 小時預報，顯示最多 12 筆時段與數值，返回首頁。 |
| D | 加收藏，收藏頁看到該城市，點選返回；長按移除。 |
| E | 查詢後歷史頁可看到紀錄；同城市同模型時刻不重複；點選可看原預報。 |
| F | 成功查詢後關網路，重查同城市：顯示離線快取文字與舊模型時間；未查過的城市顯示無資料。 |
| G | 點語音朗讀，確認語音播放且內容同畫面。沒有中文引擎時應提示。 |
| H | 點重新查詢，確認 Lottie 在等待過程出現，回應完成後停止。 |
| I | 關閉重開 APP，收藏/紀錄仍在。清除歷史需確認，收藏不受影響。 |
| J | Android Studio Build 成功，模擬器執行無崩潰。 |

已完成的靜態檢查：Python XML 解析、資源 ID／Layout／drawable 連結與動畫 JSON 語法。
tools/SourceCheck.java 和 tools/TestAqi.java 可在有 JDK（javac）的電腦執行，尚未執行。
未取得 Android SDK 或 Emulator 的實測結果，因此不能聲稱測試 A–J 通過。

## 5. GitHub 真實分工及提交
建議分工（尚未確認）：吳天道負責 API、資料模型、AQI、主畫面、整合；張峻嘉負責 SQLite、收藏、紀錄、ListView、Lottie / TTS 的整合與驗證。
各組員都要實際理解並修改自己負責的部分，不能用單一帳號建立或冒充另一人的 commit。

建議流程（使用 GitHub Desktop、Android Studio Git 或命令列）：
1. 組長建立 public repository（例如 airaware-final），預設分支 master。
2. 上傳空骨架（含 Gradle Wrapper）。邀請組員為 collaborator。
3. 兩位分別登入自己的 GitHub 帳號，clone repository。
4. 吳天道在 feature/api-home branch 完成相關檔案，測試及 commit/push。
5. 張峻嘉在 feature/storage-accessibility branch 完成相關檔案，測試及 commit/push。
6. 在 GitHub 各開 Pull Request 到 master，組長實際 Review / Merge；若衝突一起解決。
   不要讓兩位在同一檔案上同時修改，先約定介面；MainActivity 的最後整合可獨立在 master 後續 PR。
7. 截圖 Branches、各成員的 Commits、已 Merge 的 PR 和 Insights 的 Network（若可用）。
   此包並未建立 GitHub 紀錄，不要以設計圖替代真實證據。

## 6. Demo 錄影
影片標題：第12組_AirAware空氣品質行動助手
先講動機、三款 APP 比較、系統與分工、6 項技術程式碼，
接著將模擬器放大：執行測試 A、C、D、E、F、G、H，展示實際 API 與 SQLite。
上傳 YouTube 一支包含簡報和 Demo 的影片。將 URL 填入簡報首頁與評量表，
將 GitHub URL 同時填入，並把影片權限設為老師可觀看。
繳交期限：2026/12/31 23:59；簡報依教師指示上傳 Final Project/Upload。
