package jp.co.toho;

import java.util.logging.*;
import java.util.logging.Formatter;
import java.util.*;
import java.text.*;

/**
* バッチ処理のデータフォーマット。
*
* @author m.iiduka
*/
public class BaseFormatter extends Formatter {

	  /**
	   * 指定されたログレコードをフォーマットし、フォーマットされた文字列を返します
	   */
	  public String format(LogRecord rec) {
	    StringBuffer buf = new StringBuffer();
	    buf.append("レベル：");
	    buf.append(rec.getLevel());
	    buf.append("\r\n");
	    buf.append("ログ：");
	    buf.append(formatMessage(rec));
	    buf.append("\r\n");
	    return buf.toString();
	  }
	  /**
	   * フォーマットされたレコードのセットのヘッダ文字列を返します
	   */
	  public String getHead(Handler h) {
	    DateFormat df = DateFormat.getDateTimeInstance(DateFormat.FULL,DateFormat.FULL, Locale.JAPAN);
	    return "[" + df.format(new Date()) + "]\r\n";
	  }
	  /**
	   * フォーマットされたレコードセットの末尾の文字列を返します
	   */
	  public String getTail(Handler h) {
	    return "\n";
	  }
}