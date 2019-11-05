/**
 * 
 */
package jp.co.toho.util;

import java.io.File;

/**
 * ファイル操作のユーティリティクラス
 * 
 * @version 10.8.26 新規作成 By 鈴木
 */
public class UtilityFile {
	
	/** ファイル名使用禁止文字列の配列 */
	public static final String[] cFileNameNotUseChar = {"\\", "/", ":", "*", "?", "\"", "<", ">", "|"};
	
	/**
	 * ファイル名文字列から拡張子を返却する。
	 * @param str ファイル名
	 * @return 拡張子
	 */
	public static String getSuffix(String str) {
		if (str == null) {return null;}
	    int point = str.lastIndexOf(".");
	    if (point != -1) {
	        return str.substring(point + 1);
	    }
	    return str;
	}
	
	/**
	 * パスを結合して返却する。
	 * @param path1 パス1
	 * @param path2 パス2
	 * @return 結合後のパス
	 */
	public static String combinePath(String path1, String path2) {
		if (path1.endsWith("\\\\") == true) {
			return path1 + path2;
		} else if (path1.endsWith("\\") == true) {
			return path1 + "\\" + path2;
		} else {
			return path1 + "\\\\" + path2;
		}	
	}
	
	/**
	 * ファイルまたはディレクトリの削除処理を行う
	 * @param file ファイル・ディレクトリ
	 */
	public static void delete(File file){
	    if (file.exists() == false) {
	        return ;
	    }
	    
	    // ファイルの場合そのまま削除
	    if (file.isFile()) {
	    	file.delete();
	    }
	    
	    // ディレクトリの場合ファイルを中に含んでいるとエラーになるため再帰的に処理
	    if (file.isDirectory()) {
	        File[] files = file.listFiles();
	        for(int i=0; i<files.length; i++){
	        	delete(files[i]);
	        }
	        file.delete();
	    }
	}
	
	/**
	 * ファイル名に使用不可の文字を除去する
	 * @param file 対象文字列
	 * @return 除去後の文字列 
	 */
	public static String removeFileNameNotUseChar(String file) {
		for (int i=0; i<cFileNameNotUseChar.length; i++) {
			file = file.replace(cFileNameNotUseChar[i], "");
		}
		return file;
	}

	
}
