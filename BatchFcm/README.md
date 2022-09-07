# このプログラムについて

このプログラムはモバイルアプリ（勤怠シフトアプリ）用に、FCMによるPUSH通知を行うためのプログラムです。

引数で指定されたidを元にプッシュ通知のための以下の情報を取得し、firebaseのCloud Messagingへ送信します。

- タイトル
- メッセージボディ
- FCMトークン
- プロジェクトID(`aspit-app-5388d`固定)

## 要件

このプログラムが動作するためには、カレントディレクトリに`service-account.json`ファイルが必要です。

## 出力

このプログラムはカレントディレクトリにBatchFcm-YYYY-MM-DD.logファイルをログ出力します。


## eclipseでの開発において

- jp.aspit.batch.fcm.Main に引数を渡してJavaアプリケーションとして実行すると実行出来ます。
- GradleタスクのdistZipを実行すると、実行のためのファイルが`build\distributions\BatchFcm.zip`に作成されます。
- Gradleタスクがうまく初期化できていない場合以下を確認してください

- Gradleバージョン : 実績があるのは6.3です。
- Gradle実行時のJava ホーム : 実績があるのはJava11です
- 「プロジェクトと外部の依存関係」がプロジェクト配下にない場合は、「Gradle」-「Gradleプロジェクトのリフレッシュ」を実行してください
