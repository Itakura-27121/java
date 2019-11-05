package jp.co.toho;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

import jp.co.toho.util.UtilityCompare;

/**
 * バッチ処理のログ出力。
 * 
 * @author m.iiduka
 * @version Rev 11.10.12 オーバライドメソッド等の追加 by 吉村
 * @version Rev 14.7.23 isDebug()を追加 by 吉村
 */
public class BaseLogging {

	private static Logger eventLogger = null;
	private static Logger errorLogger = null;
	private final static int FILE_BYTE = 2000000; // 2M
	/** checkPointLog用 */
	private static DateFormat checkPointDf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss SSS");
	/** checkPointLog用 */
	private static long before = 0L;

	/**
	 * ログ初期化を行う。
	 * 
	 * @param outputFlg 出力フラグ（1:出力...以下は機能強化分→0以下出力しない、2:デバッグログ抑制）
	 * @param outputPath
	 * @param fileName
	 * @throws IOException
	 * @throws SecurityException
	 */
	public static void inisitalize(String outputFlg, String outputPath, String fileName) throws SecurityException, IOException {
		// イベントログ出力フラグ(1:出力)
		Level eventLogLevel = Level.OFF;
		if (UtilityCompare.isNumeric(outputFlg) == true) {
			int outputLv = Integer.parseInt(outputFlg);
			if (outputLv < 100) {
				if (outputLv == 1) {
					eventLogLevel = Level.ALL;
				}
				if (outputLv == 2) {
					eventLogLevel = Level.INFO;
				}
			} else {
				if (outputLv <= Level.FINEST.intValue()) { // 100～300
					eventLogLevel = Level.FINEST;
				} else if (outputLv <= Level.FINER.intValue()) { // 301～400
					eventLogLevel = Level.FINER;
				} else if (outputLv <= Level.FINE.intValue()) { // 401～500
					eventLogLevel = Level.FINE;
				} else if (outputLv <= Level.CONFIG.intValue()) { // 501～700
					eventLogLevel = Level.CONFIG;
				} else if (outputLv <= Level.INFO.intValue()) { // 701～800
					eventLogLevel = Level.INFO;
				} else if (outputLv <= Level.WARNING.intValue()) { // 801～900
					eventLogLevel = Level.WARNING;
				} else if (outputLv <= Level.SEVERE.intValue()) { // 901～1000
					eventLogLevel = Level.SEVERE;
				} else { // 1001～
					eventLogLevel = Level.ALL;
				}
			}
		}

		// ファイル移動（2Mバイトを超える場合)
		Calendar cal1 = Calendar.getInstance(); // (1)オブジェクトの生成
		int year = cal1.get(Calendar.YEAR); // (2)現在の年を取得
		int month = cal1.get(Calendar.MONTH) + 1; // (3)現在の月を取得
		int day = cal1.get(Calendar.DATE); // (4)現在の日を取得
		int hour = cal1.get(Calendar.HOUR_OF_DAY); // (5)現在の時を取得
		int minute = cal1.get(Calendar.MINUTE); // (6)現在の分を取得
		int second = cal1.get(Calendar.SECOND); // (7)現在の秒を取得
		String date = String.valueOf(year) + String.valueOf(month) + String.valueOf(day) + String.valueOf(hour) + String.valueOf(minute)
				+ String.valueOf(second);

		java.io.File file = new java.io.File(outputPath + fileName + ".txt"); // 移動元
		long size = file.length();
		if (size >= FILE_BYTE) {
			// java.io.File file = new java.io.File(logOutPutPath + fileName + ".txt"); // 移動元
			java.io.File file2 = new java.io.File(outputPath + "bkup\\" + fileName + date + ".txt"); // 移動先
			file.renameTo(file2);
		}
		java.io.File error_file = new java.io.File(outputPath + "err_" + fileName + ".txt"); // 移動元
		long size2 = error_file.length();
		if (size2 >= FILE_BYTE) {
			// java.io.File error_file = new java.io.File(logOutPutPath + "err_" + fileName + ".txt"); // 移動元
			java.io.File error_file2 = new java.io.File(outputPath + "bkup\\" + "err_" + fileName + date + ".txt"); // 移動先
			error_file.renameTo(error_file2);
		}

		// javahello.loggingという名前のLoggerを生成
		eventLogger = Logger.getLogger("java.logging.event");
		errorLogger = Logger.getLogger("java.logging.error");
		// FileHandlerを生成
		FileHandler fhEvent;
		FileHandler fhError;
		fhEvent = new FileHandler(outputPath + fileName + ".txt", true);
		fhError = new FileHandler(outputPath + "err_" + fileName + ".txt", true);

		// Formatterを設定します
		fhEvent.setFormatter(new BaseFormatter());
		fhError.setFormatter(new BaseFormatter());
		// ログの出力先を追加
		eventLogger.addHandler(fhEvent);
		errorLogger.addHandler(fhError);
		// ログの出力レベルを設定
		eventLogger.setLevel(eventLogLevel);
		errorLogger.setLevel(Level.ALL);

	}

	/**
	 * 性能情報用デバッグログ出力を行う。
	 * 
	 * @param message メッセージ
	 */
	public static void checkPointLog(String message) {
		long time = System.currentTimeMillis();
		long diff = (before == 0) ? 0 : time - before;
		eventLogger.log(Level.FINER, String.format("time=[%1$d] diff=[%2$d] %3$s : %4$s", time, diff, checkPointDf.format(new Date()), message));
		before = time;
	}

	/**
	 * デバッグログの出力可否を取得します。
	 * 
	 * @return デバッグログの出力可否
	 */
	public static boolean isDebug() {
		return eventLogger.getLevel().intValue() >= Level.FINE.intValue();
	}

	/**
	 * デバッグログ出力を行う。
	 * 
	 * @param format 書式文字列
	 * @param args 書式文字列内の書式指示子により参照される引数
	 */
	public static void debuglog(String format, Object... args) {
		eventLogger.log(Level.FINE, String.format(format, args));
	}

	/**
	 * イベントログ出力を行う。
	 * 
	 * @param message ログメッセージ
	 */
	public static void eventlog(String message) {
		eventLogger.log(Level.INFO, message);
	}

	/**
	 * イベントログ出力を行う。
	 * 
	 * @param format 書式文字列
	 * @param args 書式文字列内の書式指示子により参照される引数
	 */
	public static void eventlog(String format, Object... args) {
		eventLogger.log(Level.INFO, String.format(format, args));
	}

	/**
	 * エラー出力を行う。
	 * 
	 * @param message ログメッセージ
	 */
	public static void errorlog(String message) {
		errorLogger.log(Level.INFO, message);
	}

	/**
	 * エラー出力を行う。
	 * 
	 * @param e 例外オブジェクト
	 */
	public static void errorlog(Exception e) {
		StringBuilder buf = new StringBuilder();
		buf.append("【例外情報】\r\n");
		buf.append(e.toString()).append("\r\n");
		for (StackTraceElement stack : e.getStackTrace()) {
			buf.append("\tat ").append(stack.toString()).append("\r\n");
		}
		errorLogger.log(Level.INFO, buf.toString());

	}

	/**
	 * エラー出力を行う。
	 * 
	 * @param format 書式文字列
	 * @param args 書式文字列内の書式指示子により参照される引数
	 */
	public static void errorlog(String format, Object... args) {
		errorLogger.log(Level.INFO, String.format(format, args));
	}

	/**
	 * エラー文字列を作成する。
	 * 
	 * @param catchE キャッチした例外
	 * @param placeE 例外をキャッチした場所
	 * @return エラー文字列
	 */
	public static String getErrorString(Exception catchE, Exception placeE) {
		StringBuffer sb = new StringBuffer();
		sb.append("例外ｷｬｯﾁ箇所【");
		sb.append(placeE.getStackTrace()[0].getClassName());
		sb.append(":");
		sb.append(placeE.getStackTrace()[0].getMethodName());
		sb.append(":");
		sb.append(placeE.getStackTrace()[0].getLineNumber());
		sb.append("】");
		sb.append(System.getProperty("line.separator")); // 改行
		sb.append("例外発生箇所【");
		sb.append(catchE.getStackTrace()[0].getClassName());
		sb.append(":");
		sb.append(catchE.getStackTrace()[0].getMethodName());
		sb.append(":");
		sb.append(catchE.getStackTrace()[0].getLineNumber());
		sb.append("】 ");
		sb.append(catchE);
		return sb.toString();
	}

}
