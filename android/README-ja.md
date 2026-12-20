# Dobby Control — Android ネイティブ APK

**ブリッジも VPS も使わず** ドローンを操縦するネイティブアプリ。スマホがドローンの
Wi-Fi に接続し、`192.168.1.1` へ直接 UDP で通信します。

## APK をダウンロード (ビルド不要)

push のたびに GitHub Actions が APK をビルドし、ここに公開します:
**Releases → `apk-latest` → `app-debug.apk`**
(または Actions タブ → 最新の run → アーティファクト `dobby-control-apk`)。

スマホで: `app-debug.apk` をダウンロードし、ブラウザに対して「提供元不明のアプリの
インストール」を許可してインストールします。

## 使い方

1. スマホを Wi-Fi **Dobby-0bdcd5** (パスワード `zerotech`) に接続します。
2. アプリを開きます。UDP は自動でドローンの Wi-Fi 経由にルーティングされます
   (インターネットがなくても動作。並行してインターネットを使いたい場合は 4G を
   有効のままにします)。
3. 最初のテストは **プロペラを外した状態** で。**アーム** スイッチを入れてから
   ジョイスティックを操作します。**CAM** で映像表示を開始します。

左ジョイスティック: 上昇/下降 + ヨー。右: 前進/後退 + 平行移動。

## 自分でビルドする (Android Studio)

Android Studio で `android/` フォルダを開き「Build APK」を実行します。
またはコマンドラインで: `gradle assembleDebug` (APK は
`app/build/outputs/apk/debug/` に生成されます)。

## 要確認

- **離陸 / 着陸**: バイト列はキャプチャで要確認。`DroneLink.kt` で
  `cmdTakeoff` / `cmdLand` を設定してください (例: `Pair(0x51, 0x2C)`)。
  `null` のままの間は、ボタンは何も送信しません (安全のため)。
- **映像**: 標準的な RTP H.264 のデパケタイズ (単一 NAL + FU-A + STAP-A)。
  あなたのドローンでは未検証で、調整が必要になる場合があります。

---

## 多言語化 (i18n)

UI 文言はフランス語・英語・日本語に対応し、**端末のロケール** に従って Android が
自動で切り替えます。日本語端末では日本語、フランス語端末ではフランス語、それ以外は
英語 (デフォルト) になります。文言は Android の文字列リソースで管理しています:

- `app/src/main/res/values/strings.xml` — 英語 (デフォルト / フォールバック)
- `app/src/main/res/values-ja/strings.xml` — 日本語
- `app/src/main/res/values-fr/strings.xml` — フランス語 (元の文言)

開発者向けのログ文言 (`Logger.*` など) は翻訳対象外で、コード内にそのまま残して
あります。
