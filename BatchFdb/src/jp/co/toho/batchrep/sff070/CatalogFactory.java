package jp.co.toho.batchrep.sff070;

import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;
import jp.co.toho.batchrep.ReportDao;
import jp.co.toho.batchrep.ReportFactory;
import jp.co.toho.batchrep.ReportMain;
import jp.co.toho.batchrep.ReportParameters;

/**
 * 食の安心（規格書・カタログ）用ファクトリクラス。
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
public class CatalogFactory extends ReportFactory {

	/** CatalogDaoインスタンス */
	private CatalogDao dao;

	/**
	 * CatalogDaoを生成して返却する。
	 * 
	 * @return CatalogDaoインスタンス。
	 * @see jp.co.toho.batchrep.ReportFactory#getReportDao()
	 */
	@Override
	public ReportDao getReportDao() {
		return getCatalogDao();
	}

	/**
	 * CatalogDaoを生成して返却する。
	 * 
	 * @return CatalogDaoインスタンス。
	 * @return
	 */
	private synchronized CatalogDao getCatalogDao() {
		if (dao == null) {
			dao = new CatalogDao(BatchFdbPropertiesLoader.getDbUrl(), BatchFdbPropertiesLoader.getDbUser(), BatchFdbPropertiesLoader.getDbPass(),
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
		return new CatalogMain(params, getCatalogDao());
	}

}
