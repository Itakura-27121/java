package jp.co.toho.batchrep;

import java.util.ArrayList;
import java.util.List;

import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;

/**
 * SVF実行用のProcessBuilderを作成するためのクラス。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
public class SvfProcessBuilderFactory {
	/** CreateReportのクラス名 */
	private static final String CLASS_NAME_CREATE_REPORT = "jp.co.aspit.report.output.CreateReport";

	/**
	 * SVF実行用のProcessBuilderを作成して返却する。<br>
	 * getProcessBuilder(userId, programId, outputFileName, layoutFileName, sql, "0", "0", "0", " ", " ", " ")と同じ。
	 * 
	 * @param userId ユーザID
	 * @param programId プログラムID
	 * @param outputFileName 出力ファイル名
	 * @param layoutFileName レイアウトファイル名
	 * @param sql SQL
	 * @return SVF実行用のProcessBuilder
	 */
	public static ProcessBuilder getProcessBuilder(String userId, String programId, String outputFileName, String layoutFileName, String sql) {
		return getProcessBuilder(userId, programId, outputFileName, layoutFileName, sql, "0", "0", "0", " ", " ", " ");
	}

	/**
	 * SVF実行用のProcessBuilderを作成して返却する。
	 * 
	 * @param userId ユーザID
	 * @param programId プログラムID
	 * @param outputFileName 出力ファイル名
	 * @param layoutFileName レイアウトファイル名
	 * @param sql SQL
	 * @param pFormatPage 出力形式(ページ番号)
	 * @param pFormatDate 出力形式(出力日付)
	 * @param pFormatTime 出力形式(出力時間)
	 * @param pItemBreak 改行項目(項目名1:項目名2:項目名3･･･)
	 * @param pItemAssign 設定項目(項目名1;設定値1:項目名2;設定値2･･･)
	 * @param pOutputDateTime 指定出力日時(yyyy/mm/dd hh:nn:ss)
	 * @return SVF実行用のProcessBuilder
	 */
	public static ProcessBuilder getProcessBuilder(String userId, String programId, String outputFileName, String layoutFileName, String sql,
			String pFormatPage, String pFormatDate, String pFormatTime, String pItemBreak, String pItemAssign, String pOutputDateTime) {

		// コマンドとパラメータを文字列リストとして作成
		List<String> command = new ArrayList<String>();
		command.add("java");
		command.add("-classpath");
		command.add(BatchFdbPropertiesLoader.getSvfClassPath());
		command.add(CLASS_NAME_CREATE_REPORT);

		// 以下SVFのCreateReport用パラメータ
		command.add(userId);
		command.add(programId);
		command.add(outputFileName);
		command.add(layoutFileName);
		command.add(sql);
		command.add(pFormatPage);
		command.add(pFormatDate);
		command.add(pFormatTime);
		command.add(pItemBreak);
		command.add(pItemAssign);
		command.add(pOutputDateTime);

		return new ProcessBuilder(command);
	}

}
