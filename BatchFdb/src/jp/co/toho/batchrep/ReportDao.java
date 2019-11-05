package jp.co.toho.batchrep;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.co.toho.BaseLogging;
import jp.co.toho.batchfdb.BatchFdbDao;
import jp.co.toho.util.WrapedPreparedStatement;

/**
 * 帳票出力用のDAOの基底クラスです。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 * @version Rev 11.9.20 追加接続付きコンストラクタ追加 by 吉村
 */
public abstract class ReportDao extends BatchFdbDao {

	/** テンプレート情報取得SQL */
	private static final String SQL_SELECT_MST_TEMPLATE_DATA = "SELECT [ﾃﾝﾌﾟﾚｰﾄID] ,[ﾌｧｲﾙ区分] ,[企業区分] ,[企業CD]"
			+ " ,[ﾃﾝﾌﾟﾚｰﾄ名称] ,[帳票種別] ,[ﾃﾝﾌﾟﾚｰﾄﾌｧｲﾙ] ,[項目定義ﾌｧｲﾙ] ,[ﾌﾟﾛｸﾞﾗﾑ種別] ,[ﾌﾟﾛｸﾞﾗﾑ定義] ,[ﾕｰｻﾞID] ,[更新日付]"
			+ " FROM [MNT_帳票ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄ] WHERE [ﾃﾝﾌﾟﾚｰﾄID] = ?";

	/**
	 * コンストラクタ。
	 * 
	 * @param url 接続用URL
	 * @param user 接続用ユーザ
	 * @param password 接続用パスワード
	 */
	protected ReportDao(String url, String user, String password) {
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
	protected ReportDao(String url, String user, String password, String extendUrl, String extendUser, String extendPassword) {
		super(url, user, password, extendUrl, extendUser, extendPassword);
	}

	/**
	 * 処理率設定処理。
	 * 
	 * @param sessionid SESSIONID
	 * @param createDate 作成日時
	 * @param percent 処理パーセント
	 */
	public void setProgress(String sessionid, String createDate, int percent) {
		if (this.selectProgressPercent(sessionid, createDate)) {
			this.updateProgressPercent(sessionid, createDate, percent);
		} else {
			this.insertProgressPercent(sessionid, createDate, percent);
		}
	}

	/**
	 * テンプレート情報取得処理。
	 * 
	 * @param templateId テンプレートID
	 * @return [MNT_帳票ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄ]のデータインスタンス
	 * @throws SQLException DBアクセスエラー発生時
	 */
	public MstTemplateData selectMstTemplateData(int templateId) throws SQLException {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}

		PreparedStatement stmt = null;
		ResultSet rs = null;
		WrapedPreparedStatement wrapedStmt;
		try {
			stmt = this.conn.prepareStatement(SQL_SELECT_MST_TEMPLATE_DATA);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_MST_TEMPLATE_DATA);
			wrapedStmt.setInt(1, templateId);

			BaseLogging.eventlog("テンプレート情報取得処理 【SQL】" + wrapedStmt.getSqlString());

			rs = stmt.executeQuery();
			if (rs.next()) {
				MstTemplateData mstTemplateData = new MstTemplateData();
				mstTemplateData.setTemplateId(rs.getInt("ﾃﾝﾌﾟﾚｰﾄID"));
				mstTemplateData.setFileKbn(rs.getInt("ﾌｧｲﾙ区分"));
				mstTemplateData.setKigyoKbn(rs.getInt("企業区分"));
				mstTemplateData.setKigyoCd(rs.getInt("企業CD"));
				mstTemplateData.setTemplateNm(rs.getString("ﾃﾝﾌﾟﾚｰﾄ名称"));
				mstTemplateData.setReportType(rs.getInt("帳票種別"));
				mstTemplateData.setTemplateFileNm(rs.getString("ﾃﾝﾌﾟﾚｰﾄﾌｧｲﾙ"));
				mstTemplateData.setDefineFileNm(rs.getString("項目定義ﾌｧｲﾙ"));
				mstTemplateData.setProgramType(rs.getInt("ﾌﾟﾛｸﾞﾗﾑ種別"));
				mstTemplateData.setProgram(rs.getString("ﾌﾟﾛｸﾞﾗﾑ定義"));
				mstTemplateData.setUserId(rs.getString("ﾕｰｻﾞID"));
				mstTemplateData.setUpdateDateString(rs.getString("更新日付"));
				return mstTemplateData;
			} else {
				return null;
			}
		} finally {
			close(rs);
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}
	}

	/**
	 * 帳票データ取得用ストアドプロシージャ呼び出し処理。<br>
	 * これは標準的な処理です。戻り値などをカスタマイズする場合は、別途メソッドを定義するか、オーバーライドしてください。
	 * 
	 * @param queryString ストアドプロシージャ呼び出しクエリ
	 * @param queryParameters ストアドプロシージャクエリ用パラメータ
	 * @return 帳票データリスト((キー:項目名、値:値)であるMapのList)
	 * @throws SQLException DBアクセスエラー発生時
	 */
	public List<Map<String, String>> callSelectReportDataProcedure(String queryString, List<Object> queryParameters) throws SQLException {
		boolean autoConnect = false;
		if (this.extendConn == null) {
			this.openExtend();
			autoConnect = true;
		}
	
		PreparedStatement stmt = null;
		ResultSet rs = null;
		ResultSetMetaData rsmd = null;
		WrapedPreparedStatement wrapedStmt;
		try {
			stmt = this.extendConn.prepareStatement(queryString);
			wrapedStmt = new WrapedPreparedStatement(stmt, queryString);
			int parameterIndex = 1;
			for (Object queryParameter : queryParameters) {
				if (queryParameter instanceof Integer) {
					wrapedStmt.setInt(parameterIndex++, (Integer) queryParameter);
				} else {
					wrapedStmt.setString(parameterIndex++, queryParameter.toString());
				}
			}
	
			BaseLogging.eventlog("帳票データ取得処理 【SQL】%1$s", wrapedStmt.getSqlString());
	
			stmt.execute();
	
			List<Map<String, String>> mapList = new ArrayList<Map<String, String>>();
			rs = stmt.getResultSet();
			while (true) {
				if (rs != null) {
					rsmd = rs.getMetaData();
					while (rs.next()) {
						if (rsmd != null) {
							// 結果リストの構築
							Map<String, String> map = new HashMap<String, String>();
							for (int columnIndex = 1; columnIndex <= rsmd.getColumnCount(); columnIndex++) {
								map.put(rsmd.getColumnLabel(columnIndex), rs.getString(columnIndex));
							}
							mapList.add(map);
						}
					}
					break;
				}
				if (stmt.getMoreResults()) {
					rs = stmt.getResultSet();
				} else {
					if (stmt.getUpdateCount() == -1) {
						break;
					}
				}
			}
			return mapList;
		} finally {
			close(rs);
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}
	}
}
