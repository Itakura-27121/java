package jp.co.toho.batchrep.eigyodr;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jp.co.toho.BaseLogging;
import jp.co.toho.batchrep.ReportDao;
import jp.co.toho.util.WrapedPreparedStatement;

/**
 * 営業日報用のDAO実装クラスです。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
public class EigyoDRDao extends ReportDao {
	/**
	 * コンストラクタ。
	 * 
	 * @param url 接続用URL
	 * @param user 接続用ユーザ
	 * @param password 接続用パスワード
	 */
	protected EigyoDRDao(String url, String user, String password) {
		super(url, user, password);
	}

	/**
	 * 帳票データ取得用ストアドプロシージャ呼び出し処理。<br>
	 * 営業日報Ver。
	 * 
	 * @param queryString ストアドプロシージャ呼び出しクエリ
	 * @param sessionId セッションID
	 * @param createDate 作成日時
	 * @return 帳票データリスト(キー:SHEET_KEY、値:List(値:Map(キー:項目名、値:値)))
	 * @throws SQLException DBアクセスエラー発生時
	 */
	public Map<String, List<Map<String, String>>> callSelectReportDataProcedure(String queryString, String sessionId, String createDate)
			throws SQLException {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}

		PreparedStatement stmt = null;
		ResultSet rs = null;
		ResultSetMetaData rsmd = null;
		WrapedPreparedStatement wrapedStmt;
		try {
			stmt = this.conn.prepareStatement(queryString);
			wrapedStmt = new WrapedPreparedStatement(stmt, queryString);
			wrapedStmt.setString(1, sessionId);
			wrapedStmt.setString(2, createDate);

			BaseLogging.eventlog("帳票データ取得処理 【SQL】" + wrapedStmt.getSqlString());

			rs = stmt.executeQuery();
			rsmd = rs.getMetaData();
			Map<String, List<Map<String, String>>> resultMap = new LinkedHashMap<String, List<Map<String, String>>>();
			String beforeKey = null;
			List<Map<String, String>> mapList = new ArrayList<Map<String, String>>();
			while (rs.next()) {
				Map<String, String> map = new HashMap<String, String>();
				for (int columnIndex = 1; columnIndex <= rsmd.getColumnCount(); columnIndex++) {
					map.put(rsmd.getColumnLabel(columnIndex), rs.getString(columnIndex));
				}
				String sheetKey = map.get(EigyoDRMain.SHEET_KEY);
				if (beforeKey != null && !beforeKey.equals(sheetKey)) {
					resultMap.put(beforeKey, mapList);
					mapList = new ArrayList<Map<String, String>>();
				}
				beforeKey = sheetKey;
				mapList.add(map);
			}
			if (beforeKey != null) {
				resultMap.put(beforeKey, mapList);
			}
			return resultMap;
		} finally {
			close(rs);
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}
	}
}
