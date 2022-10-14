/**
 * 
 */
package jp.co.aspit.report.logging;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import jp.co.aspit.report.exception.SvfException;
import jp.co.aspit.report.utility.SvfPropertiesLoader;

/**
 * 帳票処理のログ出力。
 * 
 * @author R.Suzuki
 */
public class SvfLogging {
	
	/** 日付フォーマット -- ログ出力用 */
	private static final SimpleDateFormat DATE_FORMAT_OUTPUT = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
	/** 日付フォーマット -- バックアップファイル名用 */
	private static final SimpleDateFormat DATE_FORMAT_BKUP = new SimpleDateFormat("yyyyMMddHHmmss");
	/** ログファイルサイズ */
	private static final int FILE_BYTE_MAX_SIZE = 2000000;
	/** 操作ユーザID */
	private static String userId = null;
	/** 操作プログラムID */
	private static String pgId = null;
	/** ログファイルパス(イベント) */
	private static String logFilePathEvent = null;
	/** ログファイルパス(エラー) */
	private static String logFilePathError = null;
	/** イベントログ出力フラグ */
	private static boolean eventOutput;
	
	/**
	 * ログ初期化を行う。
	 * 
	 * @param userId 操作ユーザID
	 * @param pgId 操作プログラムID
	 * 
	 * @throws SvfException 
	 */
	public static void initialize(String userId, String pgId) throws SvfException {
		
		// プロパティ設定
		SvfLogging.userId = userId;
		SvfLogging.pgId = pgId;
		SvfLogging.logFilePathEvent = SvfPropertiesLoader.getLogFolder() + "" + SvfPropertiesLoader.getLogFileName() + ".txt";
		SvfLogging.logFilePathError = SvfPropertiesLoader.getLogFolder() + "err_" + SvfPropertiesLoader.getLogFileName() + ".txt";
		SvfLogging.eventOutput = (SvfPropertiesLoader.getLogFlg() == 1);
		
		
		// 出力フォルダ作成
		File logDir = new File(SvfPropertiesLoader.getLogFolder());
		if (logDir.exists() == false)
		{
			if (logDir.mkdirs() == false)
			{
				throw new SvfException("ログ出力フォルダ作成エラー");
			}
		}
		
		// 出力フォルダ作成(バックアップ)
		String bkupDirPath = SvfPropertiesLoader.getLogFolder() + "bkup\\";
		File bkupDir = new File(bkupDirPath);
		if (bkupDir.exists() == false)
		{
			if (bkupDir.mkdirs() == false)
			{
				throw new SvfException("ログバックアップフォルダ作成エラー");
			}
		}
		
		// ファイルオブジェクト取得
		File fileEvent = new File(logFilePathEvent);
		File fileError = new File(logFilePathError);
		
		
		// 指定サイズ以上の場合退避
		if (fileEvent.length() >= FILE_BYTE_MAX_SIZE)
		{
			fileEvent.renameTo(new File(bkupDirPath + SvfPropertiesLoader.getLogFileName() + DATE_FORMAT_BKUP.format(Calendar.getInstance().getTime()) + ".txt"));
			fileEvent = null;
			fileEvent = new File(logFilePathEvent);
		}
		if (fileError.length() >= FILE_BYTE_MAX_SIZE)
		{
			fileError.renameTo(new File(bkupDirPath + "err_" + SvfPropertiesLoader.getLogFileName() + DATE_FORMAT_BKUP.format(Calendar.getInstance().getTime()) + ".txt"));
			fileError = null;
			fileError = new File(logFilePathError);
		}
		
		
		// ログファイル作成
		if (fileEvent.exists() == false)
		{
			try {
				if (fileEvent.createNewFile() == false)
				{
					throw new SvfException("イベントログ出力ファイル作成エラー");
				}
			} catch (IOException e) {
				throw new SvfException("イベントログ出力ファイル作成エラー:" + e.toString());
			}
		}
		if (fileError.exists() == false)
		{
			try {
				if (fileError.createNewFile() == false)
				{
					throw new SvfException("エラーログ出力ファイル作成エラー");
				}
			} catch (IOException e) {
				throw new SvfException("エラーログ出力ファイル作成エラー:" + e.toString());
			}
		}
		
	}
	
	/**
	 * イベントログ出力を行う。
	 *
	 * @param message ログメッセージ
	 */
	public static void eventlog(String message) {
		if (eventOutput == false)
		{
			return;
		}
		
		// 出力文字列の作成
		StringBuffer sb = new StringBuffer();
		sb.append("USER：");
		sb.append(userId);
		sb.append("　PGID：");
		sb.append(pgId);
		sb.append("　発生時間：");
		sb.append(DATE_FORMAT_OUTPUT.format(Calendar.getInstance().getTime()));
		sb.append("　処理内容：");
		sb.append(message);
		sb.append(System.getProperty("line.separator"));
		
		// ファイルに書き込み
		FileWriter fw = null;
		try{
			fw = new FileWriter(logFilePathEvent, true);
			fw.write(sb.toString());
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try	{
				fw.close();
			} catch (IOException e)	{
				e.printStackTrace();
			}
		}
	}

	/**
	 * エラー出力を行う。
	 *
	 * @param message ログメッセージ
	 */
	public static void errorlog(String message) {
		// 出力文字列の作成
		StringBuffer sb = new StringBuffer();
		sb.append("【ERROR】");
		sb.append(DATE_FORMAT_OUTPUT.format(Calendar.getInstance().getTime()));
		sb.append(" 【USER】");
		sb.append(userId);
		sb.append(" 【PGID】");
		sb.append(pgId);
		sb.append(" 【詳細】");
		sb.append(message);
		sb.append(System.getProperty("line.separator"));
		
		// ファイルに書き込み
		FileWriter fw = null;
		try{
			fw = new FileWriter(logFilePathError, true);
			fw.write(sb.toString());
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try	{
				fw.close();
			} catch (IOException e)	{
				e.printStackTrace();
			}
		}

	}
	
	
}
