package jp.co.aspit.report.formatter;

import java.text.SimpleDateFormat;
import java.util.logging.*;

/**
* バッチ処理のデータフォーマット。
*
* @author R.Suzuki
*/
public abstract class BaseFormatter extends Formatter {
	
	/** 日付フォーマット */
	protected final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
	
	/**
	 * 指定されたログレコードをフォーマットし、フォーマットされた文字列を返します
	 */
	public abstract String format(LogRecord rec);

	/**
	 * フォーマットされたレコードのセットのヘッダ文字列を返します
	 */
	public abstract String getHead(Handler h);

	/**
	 * フォーマットされたレコードセットの末尾の文字列を返します
	 */
	public abstract String getTail(Handler h);
	
}