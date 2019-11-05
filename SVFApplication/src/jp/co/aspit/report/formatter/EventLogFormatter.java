/**
 * 
 */
package jp.co.aspit.report.formatter;

import java.util.Calendar;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

/**
* イベントログの出力フォーマット
*
* @author R.Suzuki
*/
public class EventLogFormatter extends BaseFormatter {
	/**
	 * 指定されたログレコードをフォーマットし、フォーマットされた文字列を返します
	 */
	public String format(LogRecord rec) {
		StringBuffer sb = new StringBuffer();
		sb.append("[");
		sb.append(rec.getLevel() + " ");
		sb.append(dateFormat.format(Calendar.getInstance().getTime()));
		sb.append("]");
		sb.append(formatMessage(rec));
		sb.append(System.getProperty("line.separator"));
		return sb.toString();
	}

	/**
	 * フォーマットされたレコードのセットのヘッダ文字列を返します
	 */
	public String getHead(Handler h) {
		return "";
	}

	/**
	 * フォーマットされたレコードセットの末尾の文字列を返します
	 */
	public String getTail(Handler h) {
		return "";
	}
}
