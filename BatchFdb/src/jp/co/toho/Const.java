/**
 * 
 */
package jp.co.toho;

import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * 定数クラス
 * 
 * @author 鈴木
 */
public class Const {
	
	/*
	 * ファイル名
	 */
	/** ファイル名 - 実行JARファイル名 */
	public static final String FILENAME_EXEC_JAR = "BatchFdb.jar";
	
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
	
	/*
	 * 規格書ファイルフォーマット
	 */
	/** シートインデックス - データ表示部 */
	public static final int KIKAKU_SHEET_INDEX_REPORT = 0;
	/** シートインデックス - 項目設定部 */
	public static final int KIKAKU_SHEET_INDEX_SETTING = 1;
	
}
