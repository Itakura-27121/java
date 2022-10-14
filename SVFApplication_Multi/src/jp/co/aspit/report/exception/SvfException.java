/**
 * 
 */
package jp.co.aspit.report.exception;

/**
* 帳票処理用の例外クラス。
*
* @author R.Suzuki
*/
public class SvfException extends Exception {

	private static final long serialVersionUID = 1L;
	
	/**
	 * コンストラクタ
	 * 
	 * @param errCode SvfClientが返すエラーコード
	 */
	public SvfException(int errCode) {
		super("SVF Engine Error(Error Cd:" + Integer.toString(errCode) + ")");
	}
	
	/**
	 * コンストラクタ
	 * 
	 * @param cause エラー原因
	 */
	public SvfException(Throwable cause) {
		super(cause);
	}
	
	/**
	 * コンストラクタ
	 * 
	 * @param message エラー原因文字列
	 */
	public SvfException(String message) {
		super(message);
	}
	
	/**
	 * コンストラクタ
	 * 
	 * @param message エラー原因文字列
	 * @param cause エラー原因
	 */
	public SvfException(String message, Throwable cause) {
		super(message, cause);
	}
	
	/**
	 * ログ用の文字列取得
	 * 
	 * @return ログ用文字列
	 */
	public String getLogString() {
		StringBuffer sb = new StringBuffer();
		sb.append("[");
		sb.append(this.getStackTrace()[0].getClassName());
		sb.append(":");
		sb.append(this.getStackTrace()[0].getMethodName());
		sb.append(":");
		sb.append(this.getStackTrace()[0].getLineNumber());
		sb.append("] ");
		sb.append(this.getMessage());
		return sb.toString();
	}
}
