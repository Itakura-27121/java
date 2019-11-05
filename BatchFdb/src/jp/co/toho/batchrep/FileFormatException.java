/**
 * 
 */
package jp.co.toho.batchrep;

/**
 * 設定ファイルの設定が不正な場合に使用される例外クラスです。
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
public class FileFormatException extends Exception {

	/**
	 * 生成シリアル・バージョン
	 */
	private static final long serialVersionUID = 7076365039909766139L;

	/**
	 * 詳細メッセージに null を使用して、新規例外を構築します。原因は初期化されず、その後 Throwable.initCause(java.lang.Throwable) を呼び出すことで初期化されます。
	 */
	public FileFormatException() {
	}

	/**
	 * 指定された詳細メッセージを使用して、新規例外を構築します。原因は初期化されず、その後 Throwable.initCause(java.lang.Throwable) を呼び出すことで初期化されます。
	 * 
	 * @param message 詳細メッセージ詳細メッセージは、あとで Throwable.getMessage() メソッドで取得するために保存される
	 */
	public FileFormatException(String message) {
		super(message);
	}

	/**
	 * 指定された原因と詳細メッセージ (cause==null ? null : cause.toString()) を持つ、新しい例外を構築します
	 * (通常、クラスと原因の詳細メッセージを含みます)。このコンストラクタは、例外がほかのスロー可能オブジェクト (PrivilegedActionException など) のラッパーである場合に有用です。
	 * 
	 * @param cause 原因 (あとで Throwable.getCause() メソッドで取得するために保存される)。(null 値が許可されており、原因が存在しないか不明であることを示す)
	 */
	public FileFormatException(Throwable cause) {
		super(cause);
	}

	/**
	 * 指定された詳細メッセージおよび原因を使用して新規例外を構築します。<br>
	 * cause と関連付けられた詳細メッセージが、この例外の詳細メッセージに自動的に統合されることはありません。
	 * 
	 * @param message 詳細メッセージ (あとで Throwable.getMessage() メソッドで取得するために保存される)
	 * @param cause 原因 (あとで Throwable.getCause() メソッドで取得するために保存される)。(null 値が許可されており、原因が存在しないか不明であることを示す)
	 */
	public FileFormatException(String message, Throwable cause) {
		super(message, cause);
	}

}
