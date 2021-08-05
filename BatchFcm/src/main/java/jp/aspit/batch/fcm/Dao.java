package jp.aspit.batch.fcm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * FCMによるPUSH通知のDAOクラスです。
 *
 * @version Rev 21.7.29  V2A9-243 勤怠シフトアプリの開発
 */
public class Dao implements AutoCloseable {

	/** ロガー */
	private final Logger logger = LoggerFactory.getLogger(getClass());

	/** 接続用URL */
	private String url;
	/** 接続用ユーザ */
	private String user;
	/** 接続用パスワード */
	private String password;
	/** コネクションオブジェクト */
	private Connection conn;

	/**
	 * コンストラクタ。
	 *
	 * @param url 接続用URL
	 * @param user 接続用ユーザ
	 * @param password 接続用パスワード
	 * @throws SQLException
	 * @throws ClassNotFoundException
	 */
	public Dao(String url, String user, String password) throws ClassNotFoundException, SQLException {
		this.url = url;
		this.user = user;
		this.password = password;
		this.open();
	}

	/**
	 * データベースと接続します。
	 *
	 * @throws ClassNotFoundException
	 * @throws SQLException
	 */
	private void open() throws ClassNotFoundException, SQLException {
		Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
		this.conn = DriverManager.getConnection(this.url, this.user, this.password);

	}

	/**
	 * データベースと接続を終了します。
	 */
	@Override
	public void close() throws Exception {
		if (this.conn != null) {
			try {
				this.conn.close();
			} catch (SQLException ignore) {
			}
			this.conn = null;
		}
	}

	public String selectTest() throws SQLException {
		int kigyoCode = 44600000;
		int employeeCode = 1;
		String employeeName = null;

		StringBuilder builder = new StringBuilder();
		builder.append("SELECT");
		builder.append(" [企業CD]");
		builder.append(",[社員CD]");
		builder.append(",[社員区分]");
		builder.append(",[氏名]");
		builder.append(" FROM [dbo].[M_社員]");
		builder.append(" WHERE [企業CD] = ?");
		builder.append(" AND [社員CD] = ?");
		String sql = builder.toString();
		try (PreparedStatement stmt = this.conn.prepareStatement(sql)) {
			stmt.setInt(1, kigyoCode);
			stmt.setInt(2, employeeCode);
			logger.debug("selectTest() : {} [{}, {}]", sql, kigyoCode, employeeCode);
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					employeeName = rs.getString("氏名");
				}
			}
		}
		return employeeName;
	}
}
