package jp.co.toho;
/**
 * データアクセスエラー発生例外クラス。
 *
 * @author m.iiduka
 */
public class DataAccessException extends RuntimeException {
    /** シリアル・バージョンID */
	private static final long serialVersionUID = 1L;

	/**
	 * 詳細メッセージに null を使用して、新規例外を構築します。
	 */
	public DataAccessException() {
		super();
	}

	/**
	 * 指定された原因と詳細メッセージ (cause==null ? null : cause.toString()) を持つ、新しい例外を構築します(通常、クラスと原因の詳細メッセージを含みます)。
	 * このコンストラクタは、例外がほかのスロー可能オブジェクト (PrivilegedActionException など) のラッパーである場合に有用です。
	 *
	 * @param message 詳細メッセージ (あとで Throwable.getMessage() メソッドで取得するために保存される)
	 * @param cause 原因 (あとで Throwable.getCause() メソッドで取得するために保存される)。(null 値が許可されており、原因が存在しないか不明であることを示す)
	 */
	public DataAccessException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * 指定された詳細メッセージを使用して、新規例外を構築します。
	 *
	 * @param message 詳細メッセージ詳細メッセージは、あとで Throwable.getMessage() メソッドで取得するために保存される
	 */
	public DataAccessException(String message) {
		super(message);
	}

	/**
	 * 説明を記入してください。
	 * cause と関連付けられた詳細メッセージが、この例外の詳細メッセージに自動的に統合されることはありません。
	 *
	 * @param cause 原因 (あとで Throwable.getCause() メソッドで取得するために保存される)。(null 値が許可されており、原因が存在しないか不明であることを示す)
	 */
	public DataAccessException(Throwable cause) {
		super(cause);
	}

}
