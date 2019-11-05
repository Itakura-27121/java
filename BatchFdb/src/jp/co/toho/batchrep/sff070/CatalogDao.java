package jp.co.toho.batchrep.sff070;


import jp.co.toho.batchrep.ReportDaoNoProgress;

/**
 * 食の安心（規格書・カタログ）用のDAO実装クラス。
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
public class CatalogDao extends ReportDaoNoProgress {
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
	protected CatalogDao(String url, String user, String password, String extendUrl, String extendUser, String extendPassword) {
		super(url, user, password, extendUrl, extendUser, extendPassword);
	}
}
