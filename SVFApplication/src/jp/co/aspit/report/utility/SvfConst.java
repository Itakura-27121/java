/**
 * 
 */
package jp.co.aspit.report.utility;

import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * 定数クラス
 * 
 * @author R.Suzuki
 * @version Rev 23.6.2   V2A9-397 ASPITシステム　次期システムへの移行（s-1177） 吉村
 */
public class SvfConst {
	
	/*
	 * 戻値
	 */
	/** 戻値 - 処理成功 */
	public static final int RETURN_SUCCESS = 0;
	/** 戻値 - プロパティファイルの初期化失敗 */
	public static final int RETURN_FAIL_INITIAL_PROPERTIES = 1;
	/** 戻値 - ログファイルの初期化失敗 */
	public static final int RETURN_FAIL_INITIAL_LOG = 2;
	/** 戻値 - 引数が無効 */
	public static final int RETURN_INVALID_ARGS = 3;
	/** 戻値 - 帳票作成時エラー */
	public static final int RETURN_FAIL_CREATE_REPORT = 4;
	
	/*
	 * ファイル名
	 */
	/** ファイル名 - 実行JARファイル名 */
	public static final String FILENAME_EXEC_JAR = "CreateReport.jar";
	/** ファイル名 - propertiesファイル名 */
	public static final String FILENAME_PROPERTIES = "CreateReport.properties";
	
	/*
	 * 日付フォーマット
	 */
	/** 日付フォーマット - yyyy/mm/dd */
	public static final SimpleDateFormat DATA_FORMAT_YYYYMMDD = new SimpleDateFormat("yyyy/MM/dd");
	/** 日付フォーマット - yy/mm/dd */
	public static final SimpleDateFormat DATA_FORMAT_YYMMDD = new SimpleDateFormat("yy/MM/dd");
	/** 日付フォーマット - yyyy年mm月dd日 */
	public static final SimpleDateFormat DATA_FORMAT_YYYY_MM_DD = new SimpleDateFormat("yyyy年MM月dd日");
	/** 日付フォーマット - yy年mm月dd日 */
	public static final SimpleDateFormat DATA_FORMAT_YY_MM_DD = new SimpleDateFormat("yy年MM月dd日");
	/** 日付フォーマット - 24hh:mm */
	public static final SimpleDateFormat DATA_FORMAT_24HHMM = new SimpleDateFormat("HH:mm");
	/** 日付フォーマット - 24hh:mm */
	public static final SimpleDateFormat DATA_FORMAT_AMPM_HHMM = new SimpleDateFormat("a hh:mm", Locale.US);
	
}
