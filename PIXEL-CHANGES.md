# Smart Island 7.9.2 Pixel テスト版

2026-12-26 変更。上流 https://github.com/agupta07505/SmartIsland の v7.9.2（471ae14bdc2453e2331655ad2f54053dc310fc7c）をベースにした非公式の改変版です。原著作権表示と GPL v3 の LICENSE を保持しています。

## ビルド

Windows、JDK 17、Android SDK 36 を使用。ANDROID_HOME と JAVA_HOME を設定し、ルートで次を実行します。

    .\gradlew.bat :app:assembleDebug

出力は app/build/outputs/apk/debug/app-debug.apk です。debug のみ applicationId に .pixeltest を追加し、アプリ名を Smart Island Test に変更しています。デバッグ鍵は同梱していません。他の環境で作った APK では署名が変わります。

## 変更ファイル

- app/build.gradle.kts、app/src/main/AndroidManifest.xml で既存アプリと共存できるようにしました。
- TimerStopwatchParser.kt で android.metrics の value、countDown、zeroElapsedRealtime を読み取り、端末起動後の経過時間との差をミリ秒単位で算出します。有効な期限が複数ある場合は最も近い将来の期限を選び、すべて期限切れなら 0 とします。従来形式も残しています。
- SmartIslandNotificationListenerService.kt で動作中のタイマーに新形式を優先し、既存の秒表示が切り捨てる分を補正します。音楽通知の削除や古いカードの整理時に再取得を要求します。明示的に閉じた音楽カードの曲名を記録し、同じ曲名での再投稿を抑えます。
- MediaSessionWatcher.kt で再生中に曲名が空になった場合の直前の情報を保持し、通知の消失時に対象の再生セッションを読み直します。定期ポーリングは追加していません。
- GoneCardGuard.kt で再生セッション由来のカードを通知欄との照合による削除から除外しました。
- PixelRegressionTest.kt に残り時間、期限切れ、カウントアップ、値欠落、複数期限、音楽カードの回帰テストを追加しました。
