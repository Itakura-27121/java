package jp.co.toho.batchfdb;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jp.co.toho.BaseDao;
import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;
import jp.co.toho.util.WrapedPreparedStatement;

/**
 * バッチ処理のDataAccessObjectの実装クラスです。
 *
 * @author m.iiduka
 * @version Rev 11.9.20 追加接続付きコンストラクタ追加 by 吉村
 */
public class BatchFdbDao extends BaseDao {

	/**
	 * コンストラクタ
	 *
	 * @param url 接続用URL
	 * @param user 接続用ユーザ
	 * @param password 接続用パスワード
	 */
	protected BatchFdbDao(String url, String user, String password) {
		super(url, user, password);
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
	protected BatchFdbDao(String url, String user, String password, String extendUrl, String extendUser, String extendPassword) {
		super(url, user, password, extendUrl, extendUser, extendPassword);
	}
	
	/** W_処理状況より情報を取得するSQL	 */
	private static final String SQL_SELECT_PROGRESS_PERCENT =
		"SELECT" +
		" COUNT(*) PRPGRESS_NUM " +
		"FROM" +
		" W_処理状況 " +
		"WHERE" +
		" SESSIONID = ? AND" +
		" 作成日時 = ? ";
	
	/** W_処理状況を登録するSQL	 */
	private static final String SQL_INSERT_PROGRESS_PERCENT =
		"INSERT INTO" +
		" W_処理状況" +
		" ([SESSIONID],[作成日時],[処理率]) " +
		" VALUES (?,?,?)";
	
	/** W_処理状況を更新するSQL	 */
	private static final String SQL_UPDATE_PROGRESS_PERCENT =
		"UPDATE W_処理状況 " +
		"SET " +
		" 処理率 = ? " +
		"WHERE " +
		" SESSIONID = ? AND" +
		" 作成日時 = ? ";
	

	/**
	 * W_処理状況の存在チェック
	 *
	 * @param sessionid
	 * @param createDate
	 * @return 登録がある場合、true
	 */
	public boolean selectProgressPercent(String sessionid,String createDate) {
		
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		ResultSet rs = null;
		int parameterIndex = 1;
		
		try {
			
			WrapedPreparedStatement wrapedStmt;
			
			stmt = this.conn.prepareStatement(SQL_SELECT_PROGRESS_PERCENT);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_PROGRESS_PERCENT);
			wrapedStmt.setString(parameterIndex++, sessionid); //SESSIONID
			wrapedStmt.setString(parameterIndex++, createDate); //作成日時
			
			// SQL発行
			rs = stmt.executeQuery();
			
			if (rs.next()) {
				autoConnect = (rs.getInt("PRPGRESS_NUM") > 0);
			}
		
		} catch (SQLException e) {
			
			BaseLogging.errorlog("[0001]【" + e + "】" + e.getMessage()); //エラーログ
			BaseLogging.errorlog("SESSIONID=" + sessionid + " " + "作成日時=" + createDate); //エラーログ
			throw new DataAccessException(e.getMessage(), e);
		
		} finally {
			
			close(rs);
			close(stmt);
			if (autoConnect) {
				this.close();
			}
			
		}
		
		return autoConnect;
	}
	
	/**
	 * W_処理状況の登録。
	 *
	 * @param sessionid
	 * @param createDate
	 * @param parsent 処理率
	 * @return 検索結果
	 */
	public int insertProgressPercent(String sessionid,String createDate,Integer parsent) {

		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		
		try {
			
			stmt = this.conn.prepareStatement(SQL_INSERT_PROGRESS_PERCENT);
			WrapedPreparedStatement wrapedStmt = new WrapedPreparedStatement(stmt, SQL_INSERT_PROGRESS_PERCENT);
			wrapedStmt.setString(parameterIndex++, sessionid); //SESSIONID
			wrapedStmt.setString(parameterIndex++, createDate); //作成日時
			wrapedStmt.setInt(parameterIndex++, parsent);
			
			// SQL発行
			return stmt.executeUpdate();
			
		} catch (SQLException e) {
			
			BaseLogging.errorlog("[0002]【" + e + "】" + e.getMessage()); //エラーログ
			BaseLogging.errorlog("SESSIONID=" + sessionid + " " + "作成日時=" + createDate); //エラーログ
			throw new DataAccessException(e.getMessage(), e);
		
		} finally {
			
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		
		}
		
	}
	
	/**
	 * W_処理状況の更新。
	 *
	 * @param sessionid
	 * @param createDate
	 * @param parsent 処理率
	 * @return 検索結果
	 */
	public int updateProgressPercent(String sessionid,String createDate,Integer parsent) {

		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		
		try {
			
			stmt = this.conn.prepareStatement(SQL_UPDATE_PROGRESS_PERCENT);
			WrapedPreparedStatement wrapedStmt = new WrapedPreparedStatement(stmt, SQL_UPDATE_PROGRESS_PERCENT);
			wrapedStmt.setInt(parameterIndex++, parsent);
			wrapedStmt.setString(parameterIndex++, sessionid); //SESSIONID
			wrapedStmt.setString(parameterIndex++, createDate); //作成日時
			
			// SQL発行
			return stmt.executeUpdate();
			
		} catch (SQLException e) {
			
			BaseLogging.errorlog("[0003]【" + e + "】" + e.getMessage()); //エラーログ
			BaseLogging.errorlog("SESSIONID=" + sessionid + " " + "作成日時=" + createDate); //エラーログ
			throw new DataAccessException(e.getMessage(), e);
		
		} finally {
			
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		
		}
	}
	
}
