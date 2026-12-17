# Channel MP3 Watcher

権利・許諾を得ているYouTubeチャンネルの新着動画を監視するAndroidアプリです。現在はRSSで新着を検知し、動画をYouTubeで開くところまで実装しています。

## 初回設定

1. YouTube Studioまたはチャンネルページから対象チャンネルの `UC...` 形式のチャンネルIDを確認します。
2. `app/src/main/kotlin/jp/channelmp3/watcher/MainActivity.kt` の `CHANNEL_ID_REQUIRED` を置き換えます。
3. ビルドして端末へインストールします。

## MP3変換について

YouTube公式APIは動画の音声ファイルを直接提供しません。権利確認済みの自分の動画だけを処理するため、次の段階では管理下の変換バックエンド（例: `POST /audio` に videoId を渡し、許諾済みMP3のHTTPS URLを返すサービス）を接続してください。アプリへ第三者動画の抽出機能を組み込まない設計です。

## ビルド

Android Studioで開き、Gradle同期後に `assembleDebug` を実行してください。生成物は `app/build/outputs/apk/debug/app-debug.apk` です。
