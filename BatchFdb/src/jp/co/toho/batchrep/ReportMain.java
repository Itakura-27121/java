package jp.co.toho.batchrep;

import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;

/**
 * 帳票出力のメイン処理を定義する基底クラス。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
public abstract class ReportMain {
	/** 処理率：0 */
	public static final int PROGRESS_RATE_0 = 0;
	/** 処理率：10 */
	public static final int PROGRESS_RATE_10 = 10;
	/** 処理率：20 */
	public static final int PROGRESS_RATE_20 = 20;
	/** 処理率：30 */
	public static final int PROGRESS_RATE_30 = 30;
	/** 処理率：40 */
	public static final int PROGRESS_RATE_40 = 40;
	/** 処理率：50 */
	public static final int PROGRESS_RATE_50 = 50;
	/** 処理率：60 */
	public static final int PROGRESS_RATE_60 = 60;
	/** 処理率：70 */
	public static final int PROGRESS_RATE_70 = 70;
	/** 処理率：80 */
	public static final int PROGRESS_RATE_80 = 80;
	/** 処理率：90 */
	public static final int PROGRESS_RATE_90 = 90;
	/** 処理率：100 */
	public static final int PROGRESS_RATE_100 = 100;
	/** 処理率：900:検索データなし */
	public static final int PROGRESS_RATE_NO_DATA = 900;
	/** 処理率：999:テンプレート情報取得エラー */
	public static final int PROGRESS_RATE_GET_TEMPLATE_DATA_ERROR = 999;

	/** パラメータ情報 */
	protected ReportParameters params = null;
	/** DAOインスタンス */
	private ReportDao dao;

	/**
	 * コンストラクタ。
	 * 
	 * @param params パラメータ情報
	 */
	public ReportMain(ReportParameters params, ReportDao dao) {
		this.params = params;
		this.dao = dao;
	}

	/**
	 * 帳票出力のメイン処理。
	 */
	public abstract void mainLogic();

	/**
	 * 処理率設定処理。
	 * 
	 * @param percent 処理パーセント
	 */
	protected void setProgress(int percent) {
		try {
			this.dao.setProgress(this.params.getSessionId(), this.params.getCreateDateString(), percent);
		} catch (Exception e) {
			BaseLogging.errorlog("処理率更新中にエラーが発生しました");
			BaseLogging.errorlog(e);
			throw new DataAccessException(e);
		}
	}
}
