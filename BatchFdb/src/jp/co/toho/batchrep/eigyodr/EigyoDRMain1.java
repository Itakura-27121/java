package jp.co.toho.batchrep.eigyodr;

import jp.co.toho.batchrep.ReportParameters;
import jp.co.toho.reportStrategy.ReportStrategyFactory;
import jp.co.toho.reportStrategy.ReportStrategyFactory.ReportType;

/**
 * 営業日報出力処理のメインクラス(Calc用)。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
public class EigyoDRMain1 extends EigyoDRMain {

	/**
	 * コンストラクタ。
	 * 
	 * @param params パラメータ情報
	 * @param dao DAOインスタンス
	 */
	public EigyoDRMain1(ReportParameters params, EigyoDRDao dao) {
		super(params, dao);
		this.reportStrategy = ReportStrategyFactory.createStrategyReport(ReportType.OPEN_OFFICE);
	}

}