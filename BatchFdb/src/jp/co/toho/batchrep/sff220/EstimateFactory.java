package jp.co.toho.batchrep.sff220;

import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;
import jp.co.toho.batchrep.ReportDao;
import jp.co.toho.batchrep.ReportFactory;
import jp.co.toho.batchrep.ReportMain;
import jp.co.toho.batchrep.ReportParameters;

/**
 * 食の安心（見積書・連絡票）用ファクトリクラス。
 * 
 * @version Rev 12.10.26 No.12_008 国分(見積作成支援) 新規作成 by 吉村
 */
public class EstimateFactory extends ReportFactory {

	/** EstimateDaoインスタンス */
	private EstimateDao dao;

	/**
	 * EstimateDaoを生成して返却する。
	 * 
	 * @return EstimateDaoインスタンス。
	 * @see jp.co.toho.batchrep.ReportFactory#getReportDao()
	 */
	@Override
	public ReportDao getReportDao() {
		return getCatalogDao();
	}

	/**
	 * EstimateDaoを生成して返却する。
	 * 
	 * @return EstimateDaoインスタンス。
	 * @return
	 */
	private synchronized EstimateDao getCatalogDao() {
		if (dao == null) {
			dao = new EstimateDao(BatchFdbPropertiesLoader.getDbUrl(), BatchFdbPropertiesLoader.getDbUser(), BatchFdbPropertiesLoader.getDbPass(),
					BatchFdbPropertiesLoader.getDbUrlExtend(), BatchFdbPropertiesLoader.getDbUserExtend(), BatchFdbPropertiesLoader.getDbPassExtend());
		}
		return dao;
	}

	/**
	 * 処理メインクラスのインスタンスを生成して返却する。
	 * 
	 * @param params パラメータ情報
	 * @return 帳票出力のメイン処理クラス
	 * @see jp.co.toho.batchrep.ReportFactory#getReportMain(jp.co.toho.batchrep.ReportParameters)
	 */
	@Override
	public ReportMain getReportMain(ReportParameters params) {
		return new EstimateMain(params, getCatalogDao());
	}

}
