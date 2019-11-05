package jp.co.toho.batchrep;

/**
 * ReportDaoの処理率設定封印版です。
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
public abstract class ReportDaoNoProgress extends ReportDao {
	/**
	 * コンストラクタ。
	 * 
	 * @param url 接続用URL
	 * @param user 接続用ユーザ
	 * @param password 接続用パスワード
	 */
	protected ReportDaoNoProgress(String url, String user, String password) {
		super(url, user, password);
	}

	/**
	 * コンストラクタ。
	 * 
	 * @param url 接続用URL
	 * @param user 接続用ユーザ
	 * @param password 接続用パスワード
	 * @param extendUrl 接続用URL（追加接続）
	 * @param extendUser 接続用ユーザ（追加接続）
	 * @param extendPassword 接続用パスワード（追加接続）
	 */
	protected ReportDaoNoProgress(String url, String user, String password, String extendUrl, String extendUser, String extendPassword) {
		super(url, user, password, extendUrl, extendUser, extendPassword);
	}

	/**
	 * 処理率設定処理を封印。
	 * 
	 * @param sessionid SESSIONID
	 * @param createDate 作成日時
	 * @param percent 処理パーセント
	 */
	public void setProgress(String sessionid, String createDate, int percent) {
		// 何もしない
	}
}
