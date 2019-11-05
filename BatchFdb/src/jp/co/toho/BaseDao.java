package jp.co.toho;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


/**
 * バッチ処理のDataAccessObjectの基底クラス。
 *
 * @author m.iiduka
 * @version Rev 11.9.20 追加接続付きコンストラクタ追加 by 吉村
 */
public abstract class BaseDao {
	
	/** 接続用URL */
	private String url;
	/** 接続用ユーザ */
	private String user;
	/** 接続用パスワード */
	private String password;
	/** コネクションオブジェクト */
	protected Connection conn;	
	/** 接続用URL（追加接続） */
	private String extendUrl;
	/** 接続用ユーザ（追加接続） */
	private String extendUser;
	/** 接続用パスワード（追加接続） */
	private String extendPassword;
	/** コネクションオブジェクト（追加接続） */
	protected Connection extendConn;

	/**
	 * コンストラクタ
	 *
	 * @param url 接続用URL
	 * @param user 接続用ユーザ
	 * @param password 接続用パスワード
	 */
	protected BaseDao(String url, String user, String password) {
		this.url = url;
		this.user = user;
		this.password = password;
	}
	
	/**
	 * コンストラクタ。
	 * 
	 * @param url 接続用URL
	 * @param user 接続用ユーザ
	 * @param password 接続用パスワード
	 * @param extendUrl 接続用URL（追加接続）
	 * @param extendUser 接続用ユーザ（追加接続）
	 * @param extendPassword 接続用パスワード（追加接続）
	 */
	protected BaseDao(String url, String user, String password, String extendUrl, String extendUser, String extendPassword) {
		this(url, user, password);
		this.extendUrl = extendUrl;
		this.extendUser = extendUser;
		this.extendPassword = extendPassword;
	}
	
	/**
	 * データベースと接続します。
	 */
	protected void open() {
		try {
			Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
			this.conn = DriverManager.getConnection(this.url, this.user , this.password);
		} catch (SQLException e) {
			throw new DataAccessException(e);
		} catch (ClassNotFoundException e) {
			throw new DataAccessException(e);
		}
	}
	
	/**
	 * データベースと接続します（追加接続）。
	 */
	protected void openExtend() {
		try {
			Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
			this.extendConn = DriverManager.getConnection(this.extendUrl, this.extendUser, this.extendPassword);
		} catch (SQLException e) {
			throw new DataAccessException(e);
		} catch (ClassNotFoundException e) {
			throw new DataAccessException(e);
		}
	}
	
	/**
	 * データベースと接続を終了します。
	 */
	public void close() {
		this.close(this.conn);
		this.conn = null;
		this.close(this.extendConn);
		this.extendConn = null;
	}
	
	/**
	 * コネクションをクローズします。
	 * 
	 * @param conn クローズするコネクション
	 */
	protected void close(Connection conn) {
		if (conn != null) {
			try {
				conn.close();
			} catch (SQLException ignore) {
			}
		}
	}

	/**
	 * ステートメントをクローズします。
	 * 
	 * @param stmt クローズするステートメント
	 */
	protected void close(PreparedStatement stmt) {
		if (stmt != null) {
			try {
				stmt.close();
			} catch (SQLException ignore) {
			}
		}
	}

	/**
	 * 結果セットをクローズします。
	 * 
	 * @param rs クローズする結果セット
	 */
	protected void close(ResultSet rs) {
		if (rs != null) {
			try {
				rs.close();
			} catch (SQLException ignore) {
			}
		}
	}
}
