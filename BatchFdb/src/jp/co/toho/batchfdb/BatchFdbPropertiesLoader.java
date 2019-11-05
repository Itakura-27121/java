package jp.co.toho.batchfdb;

import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;

import jp.co.toho.Const;

/**
 * 設定ファイル読込みクラス
 * 
 * @version 10.8.26 新規作成 By 鈴木
 * @version Rev 11.7.8 getSvfClassPathメソッド追加 by 吉村
 * @version Rev 11.9.20 getDbXxxxExtendメソッド追加 by 吉村
 */
public class BatchFdbPropertiesLoader {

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
		for (int i = 0; i < arrClassPath.length; i++) {
			if (arrClassPath[i].contains(Const.FILENAME_EXEC_JAR) == true) {
				// 実行JARファイルと同じ場所にプロパティファイルがあるかをチェック
				propertiresFilePath = arrClassPath[i].replace("jar", "properties");
				if ((new File(propertiresFilePath)).exists() == true) {
					break;
				} else {
					propertiresFilePath = null;
				}
			}
		}

		// JARと同じ場所にないまたはデバック実行の場合、カレントフォルダのファイルを利用
		if (propertiresFilePath == null) {
			propertiresFilePath = Const.FILENAME_EXEC_JAR.replace("jar", "properties");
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
	 * Svf呼び出し用のクラスパスを取得する。
	 * 
	 * @return Svf呼び出し用のクラスパス
	 */
	public static String getSvfClassPath() {
		return configuration.getProperty("svfClassPath");
	}

	/**
	 * DBURL(追加接続)を取得する。
	 * 
	 * @return DBURL(追加接続)
	 */
	public static String getDbUrlExtend() {
		return configuration.getProperty("dbUrlExtend");
	}

	/**
	 * DBユーザー(追加接続)を取得する。
	 * 
	 * @return DBユーザー(追加接続)
	 */
	public static String getDbUserExtend() {
		return configuration.getProperty("dbUserExtend");
	}

	/**
	 * DBパスワード(追加接続)を取得する。
	 * 
	 * @return DBパスワード(追加接続)
	 */
	public static String getDbPassExtend() {
		return configuration.getProperty("dbPassExtend");
	}

}
