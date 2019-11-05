package jp.co.toho.batchrep.eigyodr;

import java.lang.reflect.Constructor;

import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;
import jp.co.toho.batchrep.ReportDao;
import jp.co.toho.batchrep.ReportFactory;
import jp.co.toho.batchrep.ReportMain;
import jp.co.toho.batchrep.ReportParameters;

/**
 * 営業日報用ファクトリクラス。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
public class EigyoDRFactory extends ReportFactory {

	/** EigyoDRDaoインスタンス */
	private EigyoDRDao dao;

	/**
	 * EigyoDRDaoを生成して返却します。
	 * 
	 * @return EigyoDRDaoインスタンス。
	 * @see jp.co.toho.batchrep.ReportFactory#getReportDao()
	 */
	@Override
	public ReportDao getReportDao() {
		return getEigyoDRDao();
	}

	/**
	 * EigyoDRDaoを生成して返却します。
	 * 
	 * @return EigyoDRDaoインスタンス。
	 * @return
	 */
	private synchronized EigyoDRDao getEigyoDRDao() {
		if (dao == null) {
			dao = new EigyoDRDao(BatchFdbPropertiesLoader.getDbUrl(), BatchFdbPropertiesLoader.getDbUser(), BatchFdbPropertiesLoader.getDbPass());
		}
		return dao;
	}

	/**
	 * 処理メインクラスのインスタンスを生成して取得します。
	 * 
	 * @param params パラメータ情報
	 * @return 帳票出力のメイン処理クラス
	 * @see jp.co.toho.batchrep.ReportFactory#getReportMain(jp.co.toho.batchrep.ReportParameters)
	 */
	@Override
	public ReportMain getReportMain(ReportParameters params) {
		final int reportType = params.getMstTemplateData().getReportType();
		try {
			// 通常は…以下の３つ。その気になれば、オリジナルも作れる。
			// ・Excel→jp.co.toho.batchrep.eigyodr.EigyoDRMain0
			// ・Calc→jp.co.toho.batchrep.eigyodr.EigyoDRMain1
			// ・Pdf→jp.co.toho.batchrep.eigyodr.EigyoDRMain2
			String className = "jp.co.toho.batchrep.eigyodr.EigyoDRMain" + reportType;
			Class<?> mainClass = Class.forName(className);
			Constructor<?> constructor = mainClass.getConstructor(ReportParameters.class, EigyoDRDao.class);
			return (ReportMain) constructor.newInstance(params, getEigyoDRDao());

			// メモ：拡張する場合、"jp.co.toho.batchrep.eigyodr.EigyoDRMain" + [帳票区分] のクラスを作成。
			// 必要に応じて処理をオーバライドすることで、自由な実装が可能となる。
		} catch (ClassNotFoundException e) {
			throw new IllegalArgumentException("Wrong reportType", e);
		} catch (InstantiationException e) {
			throw new IllegalArgumentException("Wrong reportType", e);
		} catch (IllegalAccessException e) {
			throw new IllegalArgumentException("Wrong reportType", e);
		} catch (Exception e) {
			throw new IllegalArgumentException("Wrong reportType", e);
		}
	}

}
