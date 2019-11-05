package jp.co.toho.reportStrategy;


/**
 * 帳票出力処理オブジェクトのファクトリ。
 * 
 * @version 10.8.4 新規作成 By 鈴木
 */
public class ReportStrategyFactory {

	/**
	 * 帳票タイプ
	 */
	public enum ReportType {
		EXCEL, OPEN_OFFICE
	}

	/**
	 * 帳票出力処理オブジェクトを生成する
	 * 
	 * @param reportType 帳票タイプ
	 * @return 帳票出力処理オブジェクト
	 */
	public static IReportStrategy createStrategyReport(ReportType reportType) {
		switch (reportType) {
		case EXCEL:
			return new ConcreteExcelReportStrategy();
		case OPEN_OFFICE:
			return new ConcreteOpenOfficeReportStrategy();
		default:
			return null;
		}
	}

}
