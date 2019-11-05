package jp.co.toho.intra;

import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;

import jp.co.toho.*;

/**
* 設定ファイル読込みクラス
*
* @version 10.8.26 新規作成 By 鈴木 
*/
public class IntraPropertiesLoader {

	/** プロパティファイル名 */
	private static final String P_CON_PROPERTY_FILE_NAME = "Intra.properties";
	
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
			if (arrClassPath[i].contains(Const.FILENAME_EXEC_JAR) == true) {
				// 実行JARファイルと同じ場所にプロパティファイルがあるかをチェック
				propertiresFilePath = arrClassPath[i].replace(Const.FILENAME_EXEC_JAR, P_CON_PROPERTY_FILE_NAME);
				if ((new File(propertiresFilePath)).exists() == true) {
					break;
				} else {
					propertiresFilePath = null;
				}
			}
		}
		
		// JARと同じ場所にないまたはデバック実行の場合、カレントフォルダのファイルを利用
		if (propertiresFilePath == null) {
			propertiresFilePath = P_CON_PROPERTY_FILE_NAME;
		}
		
		configuration = new Properties();
		configuration.load(new FileInputStream(new File(propertiresFilePath)));
	}

	/**
	 * ログ出力先を取得する。
	 *
	 * @return ログ出力先パス
	 */
	public static String getLogFolder() {
		return configuration.getProperty("logFolder");
	}

	/**
	 * イベントログ出力フラグを取得する。
	 *
	 * @return イベントログ出力フラグ
	 */
	public static String getLogFlag() {
		return configuration.getProperty("logFlag");
	}
	
	/**
	 * DBURLを取得する。
	 *
	 * @return DBURL
	 */
	public static String getDbUrl() {
		return configuration.getProperty("dbUrl");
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

	/**
	 * テンプレートファイルパスを取得する。
	 *
	 * @return テンプレートファイルパス
	 */
	public static String getTemplateFilePath() {
		return configuration.getProperty("templateFilePath");
	}
	
	/**
	 * ファイル出力先パスを取得する。
	 *
	 * @return ファイル出力先パス
	 */
	public static String getOutputPath() {
		return configuration.getProperty("outputPath");
	}
	
	/**
	 * TOHO商品コード出力列を取得する。
	 *
	 * @return TOHO商品コード出力列
	 */
	public static String getTohoShnCodeOutputCol() {
		return configuration.getProperty("tohoShnCodeOutputCol");
	}

	/**
	 * TOHO商品コード出力行を取得する。
	 *
	 * @return TOHO商品コード出力行
	 */
	public static String getTohoShnCodeOutputRow() {
		return configuration.getProperty("tohoShnCodeOutputRow");
	}
	
}
