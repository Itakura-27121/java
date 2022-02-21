package jp.aspit.batch.fcm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
	/** タイムアウト秒数 */
	private int timeout;
	/** コネクションオブジェクト */
	private Connection conn;

	/**
	 * コンストラクタ。
	 *
	 * @param url 接続用URL
	 * @param user 接続用ユーザ
	 * @param password 接続用パスワード
	 * @param timeout タイムアウト秒数
	 * @throws SQLException
	 * @throws ClassNotFoundException
	 */
	public Dao(String url, String user, String password, int timeout) throws ClassNotFoundException, SQLException {
		this.url = url;
		this.user = user;
		this.password = password;
		this.timeout = timeout;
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
		DriverManager.setLoginTimeout(this.timeout);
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

	/**
	 * 送信対象メッセージリスト取得処理。
	 *
	 * @param key       通知識別キー
	 * @param beginTime 処理開始日時
	 * @return 送信対象メッセージリスト
	 * @throws SQLException
	 */
	public List<Message> selectMessageList(String key, String beginTime) throws SQLException {
		this.updateZFcmSendMessageForLock(key, beginTime);

		StringBuilder builder = new StringBuilder();
		builder.append("SELECT");
		builder.append(" [通知処理ID]");
		builder.append(",[タイトル]");
		builder.append(",[メッセージボディ]");
		builder.append(",[FCMトークン]");
		builder.append(" FROM [Z_FCM送信メッセージ]");
		builder.append(" WHERE [通知識別キー] = ?");
		builder.append(" AND [メッセージ取得日時] = ?");
		builder.append(" ORDER BY");
		builder.append(" [通知処理ID]");
		String sql = builder.toString();
		List<Message> list = new ArrayList<Message>();
		try (PreparedStatement stmt = this.conn.prepareStatement(sql)) {
			stmt.setQueryTimeout(this.timeout);
			stmt.setString(1, key);
			stmt.setString(2, beginTime);
			logger.debug("selectMessageList() : {} [{}, {}]", sql, key, beginTime);
			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					Message message = new Message(
							rs.getLong("通知処理ID"),
							rs.getString("タイトル"),
							rs.getString("メッセージボディ"),
							rs.getString("FCMトークン"));
					list.add(message);
				}
			}
		}
		return list;
	}

	/**
	 * 送信メッセージ仮押さえ目的の[Z_FCM送信メッセージ]更新処理。
	 *
	 * @param key       通知識別キー
	 * @param beginTime 処理開始日時
	 * @throws SQLException
	 */
	private void updateZFcmSendMessageForLock(String key, String beginTime) throws SQLException {
		StringBuilder builder = new StringBuilder();
		builder.append("UPDATE [Z_FCM送信メッセージ] SET");
		builder.append(" [メッセージ取得日時] = ?");
		builder.append(" WHERE [通知識別キー] = ?");
		builder.append(" AND [メッセージ取得日時] IS NULL");
		String sql = builder.toString();
		try (PreparedStatement stmt = this.conn.prepareStatement(sql)) {
			stmt.setQueryTimeout(this.timeout);
			stmt.setString(1, beginTime);
			stmt.setString(2, key);
			logger.debug("updateZFcmSendMessageForLock() : {} [{}, {}]", sql, beginTime, key);
			stmt.execute();
		}
	}

	/**
	 * 送信済みメッセージ削除用の[Z_FCM送信メッセージ]削除処理。
	 *
	 * @param id 通知処理ID
	 * @throws SQLException
	 */
	public void deleteZFcmSendMessage(long id) throws SQLException {
		String sql = "DELETE FROM [Z_FCM送信メッセージ] WHERE [通知処理ID] = ?";
		try (PreparedStatement stmt = this.conn.prepareStatement(sql)) {
			stmt.setQueryTimeout(this.timeout);
			stmt.setLong(1, id);
			logger.debug("deleteZFcmSendMessage() : {} [{}]", sql, id);
			stmt.execute();
		}
	}

	/**
	 *
	 * 送信エラー登録目的の[Z_FCM送信メッセージ]更新処理。
	 *
	 * @param id           通知処理ID
	 * @param errorMessage エラーメッセージ
	 * @throws SQLException
	 */
	public void updateZFcmSendMessageForError(long id, String errorMessage) throws SQLException {
		StringBuilder builder = new StringBuilder();
		builder.append("UPDATE [Z_FCM送信メッセージ] SET");
		builder.append(" [メッセージ取得日時] = NULL");
		builder.append(",[最終エラー日時] = GETDATE()");
		builder.append(",[最終エラー] = CONVERT(nvarchar(200), ?)");
		builder.append("WHERE [通知処理ID] = ?");
		String sql = builder.toString();
		try (PreparedStatement stmt = this.conn.prepareStatement(sql)) {
			stmt.setQueryTimeout(this.timeout);
			stmt.setString(1, errorMessage);
			stmt.setLong(2, id);
			logger.debug("updateZFcmSendMessageForLock() : {} [{}, {}]", sql, errorMessage, id);
			stmt.execute();
		}
	}
}
