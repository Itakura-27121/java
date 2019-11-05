/**
 *
 */
package jp.co.toho.util;

import java.util.List;
import java.util.Map;

/**
 * 比較処理のユーティリティクラス
 * 
 * @author Suzuki
 */
public class UtilityCompare {

	/**
	 * 文字列変数に入力値があるかどうかを判断する。
	 * 
	 * @param str
	 * @return 入力値がある場合False
	 */
	public static boolean isEmpty(String str) {
		return ((str == null) || "".equals(str));
	}

	/**
	 * 文字列変数が数値かどうかを判断する。
	 * 
	 * @param str
	 * @return 数値の場合True
	 */
	public static boolean isNumeric(String str) {
		try {
			Integer.parseInt(str);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	/**
	 * リストに項目があるかどうかを判断する。
	 * 
	 * @param list
	 * @return 入力値がある場合False
	 */
	public static boolean isEmpty(List<?> list) {
		if ((list != null) && (list.isEmpty() == false) && (list.size() > 0)) {
			return false;
		}
		return true;
	}

	/**
	 * マップに項目があるかどうかを判断する。
	 * 
	 * @param map
	 * @return 入力値がある場合False
	 */
	public static boolean isEmpty(Map<?,?> map) {
		if ((map != null) && (map.isEmpty() == false) && (map.size() > 0)) {
			return false;
		}
		return true;
	}
}
