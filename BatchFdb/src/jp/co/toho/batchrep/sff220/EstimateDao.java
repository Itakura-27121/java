package jp.co.toho.batchrep.sff220;


import jp.co.toho.batchrep.ReportDaoNoProgress;

/**
 * 食の安心（見積書・連絡票）用のDAO実装クラス。
 * 
 * @version Rev 12.10.26 No.12_008 国分(見積作成支援) 新規作成 by 吉村
 */
public class EstimateDao extends ReportDaoNoProgress {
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
	protected EstimateDao(String url, String user, String password, String extendUrl, String extendUser, String extendPassword) {
		super(url, user, password, extendUrl, extendUser, extendPassword);
	}
}
