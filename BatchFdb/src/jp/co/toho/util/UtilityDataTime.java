/**
 * 
 */
package jp.co.toho.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日付・時間のユーティリティクラス
 * 
 * @author Suzuki
 */
public class UtilityDataTime {
	
	/** 書式文字列(yyyyMMdd) */
	public static final String FORMAT_DATE_YYYYMMDD = "yyyyMMdd";
	/** 書式文字列(yyyy/MM/dd) */
	public static final String FORMAT_DATE_YYYY_MM_DD = "yyyy/MM/dd";
	/** 書式文字列(yyyy年MM月dd日) */
	public static final String FORMAT_DATE_YYYY__MM__DD = "yyyy年MM月dd日";
	/** 書式文字列(yyyy年MM月dd日 HH:mm) */
	public static final String FORMAT_DATE_YYYY__MM__DD_HH_MM = "yyyy年MM月dd日 HH:mm";
	
	/**
	 * 文字列を指定書式の日付文字列としてDate型に変換します。
	 * 
	 * @param dateString 日付文字列
	 * @param format 書式文字列
	 * @return Dateオブジェクト
	 * @throws ParseException 
	 */
	public static Date convertStringToDate(String dateString, String format) throws ParseException {
		if (UtilityCompare.isEmpty(dateString) == true) {
			return null;
		}
		return new SimpleDateFormat(format).parse(dateString);
	}
	
	/**
	 * Date型を指定書式の文字列に変換します。
	 * 
	 * @param date Dateオブジェクト
	 * @param format 書式文字列
	 * @return 日付文字列
	 * @throws ParseException 
	 */
	public static String convertDateToString(Date date, String format) throws ParseException {
		if (date == null) {
			return "";
		}
		SimpleDateFormat dataFormat = new SimpleDateFormat(format);
        return  dataFormat.format(date);
	}
	
	
}
