package jp.co.aspit.report.utility;

import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;

/**
* 設定ファイル読込みクラス
*
* @author R.Suzuki
 * @version Rev 22.10.13 V2A9-81 請求システム開発支援（s-1115） 吉村
*/
public class SvfPropertiesLoader {

	/** プロパティオブジェクト */
	private static Properties configuration = null;

	/**
	 * 初期化
	 * 
	 * @throws Exception
	 */
	public static void initialize() throws Exception {
		String propertiresFilePath = null;
		
		// JAR実行の場合、同じフォルダ内のプロパティファイルを探す
		String[] arrClassPath = System.getProperty("java.class.path").split(";");
		for (int i = 0; i < arrClassPath.length; i++){
			if (arrClassPath[i].contains(SvfConst.FILENAME_EXEC_JAR) == true) {
				// 実行JARファイルと同じ場所にプロパティファイルがあるかをチェック
				propertiresFilePath = arrClassPath[i].replace(SvfConst.FILENAME_EXEC_JAR, SvfConst.FILENAME_PROPERTIES);
				if ((new File(propertiresFilePath)).exists() == true) {
					break;
				} else {
					propertiresFilePath = null;
				}
			}
		}
		
		// JARと同じ場所にないまたはデバック実行の場合、カレントフォルダのファイルを利用
		if (propertiresFilePath == null) {
			propertiresFilePath = SvfConst.FILENAME_EXEC_JAR.replace(SvfConst.FILENAME_EXEC_JAR, SvfConst.FILENAME_PROPERTIES);
		}
		
		configuration = new Properties();
		configuration.load(new FileInputStream(new File(propertiresFilePath)));
	}
	
	/**
	 * 帳票出力先フォルダを取得する。
	 *
	 * @return 帳票出力先文字列
	 */
	public static String getReportFolder() {
		return configuration.getProperty("reportFolder");
	}
	
	/**
	 * ログ出力先フォルダを取得する。
	 *
	 * @return ログ出力先文字列
	 */
	public static String getLogFolder() {
		return configuration.getProperty("logFolder");
	}
	
	/**
	 * ログファイル名を取得する。
	 *
	 * @return ログファイル名文字列
	 */
	public static String getLogFileName() {
		return configuration.getProperty("logFileName");
	}
	
	/**
	 * イベントログ出力フラグを取得する。
	 *
	 * @return ログ出力フラグ
	 */
	public static int getLogFlg() {
		return Integer.parseInt(configuration.getProperty("logFlg"));
	}
		
	/**
	 * 帳票サーバーホスト名(IP)を取得する。
	 *
	 * @return ホスト名(IP)
	 */
	public static String getReportServerHost() {
		return configuration.getProperty("reportServerHost");
	}
	
	/**
	 * 帳票サーバーポート番号を取得する。
	 *
	 * @return ポート番号
	 */
	public static String getReportServerPort() {
		return configuration.getProperty("reportServerPort");
	}
	
	/**
	 * 帳票サーバーレイアウトファイル配置フォルダを取得する。
	 *
	 * @return フォルダパス
	 */
	public static String getReportServerLayoutFolder() {
		return configuration.getProperty("reportServerLayoutFolder");
	}
	
	/**
	 * DB種別名を取得する。
	 *
	 * @return DB種別名
	 */
	public static String getDbKind() {
		return configuration.getProperty("dbKind");
	}
	
	/**
	 * DBサーバーホスト名(IP)を取得する。
	 *
	 * @return ホスト名(IP)
	 */
	public static String getDbServerHost() {
		return configuration.getProperty("dbServerHost");
	}
	
	/**
	 * DBサーバーポート番号を取得する。
	 *
	 * @return ポート番号
	 */
	public static String getDbServerPort() {
		return configuration.getProperty("dbServerPort");
	}
	
	/**
	 * DB名を取得する。
	 *
	 * @return DB名
	 */
	public static String getDbName() {
		return configuration.getProperty("dbName");
	}
	
	/**
	 * DBユーザーを取得する。
	 *
	 * @return DBユーザー
	 */
	public static String getDbUser() {
		return configuration.getProperty("dbUser");
	}
	
	/**
	 * DBパスワードを取得する。
	 *
	 * @return DBパスワード
	 */
	public static String getDbPass() {
		return configuration.getProperty("dbPass");
	}
}
