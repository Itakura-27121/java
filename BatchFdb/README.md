# このプログラムについて

このプログラムは営業日報などでExcel出力を行うためのプログラムです。

## ビルド方法

- エクスポートして`C:\aspitpj\java\BatchFdb\batchfdb.jar`にJarファイルを出力してください

## 注意事項

ローカルマシン上での実行で
『SQLServerException: ドライバが SSL (Secure Sockets Layer) 暗号化による SQL Server への安全な接続を確立できませんでした。エラー: "No appropriate protocol (protocol is disabled or cipher suites are inappropriate)"。』
というエラーが出た場合、以下の回避策を実施。

1.C:\Java\jdk-17.0.7\conf\security\java.security を開く（※パスは各環境でこれと対応したパス）
2.729～730行目にあるjdk.tls.disabledAlgorithmsの設定をコメントアウト
※古くなって安全でないアルゴリズムをTLSで使用不可にする設定。
  これをコメントアウトすると安全でないものが有効になるのであまり良くはないけど回避策としてやむなし
