package jp.co.toho.util;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * SQL文字列をデバッグ出力するためのクラス。
 * PreparedStatementをラップして、パラメタを保持する。
 * getSqlString()を呼び出すことでSQL文字列を返却する。
 * 全部のメソッドを実装する気力がなかったので、PreparedStatementをimplementしていない。
 * 
 * @author t.yoshimura
 */
public class WrapedPreparedStatement {
	/** バインド変数検索用定数 */
	private final static String STR_BINDPARAM = "?";
	/** バインド変数置換用定数 */
	private final static String REGEX_BINDPARAM = "\\?";
	/** PreparedStatementオブジェクト */
	private PreparedStatement stmt;
	/** SQL文字列 */
	private String sql;
	/** パラメタ保持MAP */
	private Map<Integer, String> parametersMap = new HashMap<Integer, String>();
	/**
	 * コンストラクタ。
	 *
	 * @param stmt PreparedStatementオブジェクト
	 * @param sql SQL文字列
	 */
	public WrapedPreparedStatement(PreparedStatement stmt, String sql) {
		this.stmt = stmt;
		this.sql = sql;
	}
	/**
	 * デバッグ出力用にSQL文字列を返却する。
	 *
	 * @return SQL文字列
	 */
	public String getSqlString() {
		String sql = this.sql;
		for (int parameterIndex: this.parametersMap.keySet()) {
			String parameter = this.parametersMap.get(parameterIndex);
			if (parameter == null) {
				parameter = "null";
			}
			if (sql.indexOf(STR_BINDPARAM) >= 0) {
				sql = sql.replaceFirst(REGEX_BINDPARAM, "{"+parameter+"}");
			} else {
				sql = sql + " : over parameter {" + parameter + "}";
			}
		}
		return sql;
	}
	/**
	 * PreparedStatementオブジェクトにint型パラメタをセットすると同時に、
	 * このクラスのパラメタ保持MAPに渡されたパラメタを文字列として保持する。
	 *
	 * @param parameterIndex 最初のパラメータは 1、2 番目のパラメータは 2、... となる
	 * @param x パラメータ値
	 * @throws SQLException parameterIndex が SQL 文のパラメータマーカーに対応しない場合、データベースアクセスエラーが発生した場合、またはこのメソッドがクローズされた PreparedStatement で呼び出された場合
	 * @see java.sql.PreparedStatement#setInt(int, int) 
	 */
	public void setInt(int parameterIndex, int x) throws SQLException {
		this.stmt.setInt(parameterIndex, x);
		this.parametersMap.put(parameterIndex, Integer.toString(x));
	}
	/**
	 * PreparedStatementオブジェクトにlong型パラメタをセットすると同時に、
	 * このクラスのパラメタ保持MAPに渡されたパラメタを文字列として保持する。
	 *
	 * @param parameterIndex 最初のパラメータは 1、2 番目のパラメータは 2、... となる
	 * @param x パラメータ値
	 * @throws SQLException parameterIndex が SQL 文のパラメータマーカーに対応しない場合、データベースアクセスエラーが発生した場合、またはこのメソッドがクローズされた PreparedStatement で呼び出された場合
	 * @see java.sql.PreparedStatement#setLong(int, long) 
	 */
	public void setLong(int parameterIndex, long x) throws SQLException {
		this.stmt.setLong(parameterIndex, x);
		this.parametersMap.put(parameterIndex, Long.toString(x));
	}
	/**
	 * PreparedStatementオブジェクトにString型パラメタをセットすると同時に、
	 * このクラスのパラメタ保持MAPに渡されたパラメタを文字列として保持する。
	 *
	 * @param parameterIndex 最初のパラメータは 1、2 番目のパラメータは 2、... となる
	 * @param x パラメータ値
	 * @throws SQLException parameterIndex が SQL 文のパラメータマーカーに対応しない場合、データベースアクセスエラーが発生した場合、またはこのメソッドがクローズされた PreparedStatement で呼び出された場合
	 * @see java.sql.PreparedStatement#setString(int, String) 
	 */
	public void setString(int parameterIndex, String x) throws SQLException {
		this.stmt.setString(parameterIndex, x);
		this.parametersMap.put(parameterIndex, x);
	}
}
