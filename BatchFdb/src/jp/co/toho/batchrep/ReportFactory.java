package jp.co.toho.batchrep;

import java.util.HashMap;
import java.util.Map;

/**
 * 帳票出力用ファクトリの基底クラス。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 * @varsion Rev 23.6.9 警告対応 by 吉村
 */
public abstract class ReportFactory {

	/** ファクトリ管理Map */
	private static Map<String, ReportFactory> reportFactoryMap = new HashMap<String, ReportFactory>();

	/**
	 * ファクトリ取得用。
	 * 
	 * @param classKeyword 処理プログラム特定キー
	 * @return ReportFactoryインスタンス
	 */
	public static synchronized ReportFactory getFactory(String classKeyword) {
		ReportFactory reportFactory = reportFactoryMap.get(classKeyword);
		if (reportFactory == null) {
			try {
				Class<?> factoryClass = Class.forName(classKeyword + "Factory");
				reportFactory = (ReportFactory) factoryClass.getDeclaredConstructor().newInstance();
				reportFactoryMap.put(classKeyword, reportFactory);
			} catch (ClassNotFoundException e) {
				throw new IllegalArgumentException("Wrong classKeyword", e);
			} catch (InstantiationException e) {
				throw new IllegalArgumentException("Wrong classKeyword", e);
			} catch (IllegalAccessException e) {
				throw new IllegalArgumentException("Wrong classKeyword", e);
			} catch (Exception e) {
				throw new IllegalArgumentException("Wrong classKeyword", e);
			}
		}
		return reportFactory;
	}

	/**
	 * DAOのインスタンスを生成して取得します。
	 * 
	 * @return ReportDaoインスタンス
	 */
	public abstract ReportDao getReportDao();

	/**
	 * 処理メインクラスのインスタンスを生成して取得します。
	 * 
	 * @param params パラメータ情報
	 * @return 帳票出力のメイン処理クラス
	 */
	public abstract ReportMain getReportMain(ReportParameters params);

}
