package jp.co.toho.batchfdb.recipeoriginprice;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;
import jp.co.toho.batchfdb.BatchFdbDao;
import jp.co.toho.util.WrapedPreparedStatement;

/**
 * バッチ処理のDataAccessObjectの実装クラスです。
 *
 * @author y.ikematsu
 */
public class RecipeOriginPriceDao extends BatchFdbDao  {
	
	/** ステータス番号：正常終了 */
	static final int STATUS_NUM_COMPLETE = 100;
	/** ステータス番号：【エラー】該当食材がない */
	static final int STATUS_NUM_ERR_NONEXIST_FOOD = 996;
	/** ステータス番号：【エラー】エクセル出力に失敗 */
	static final int STATUS_NUM_ERR_OUTPUT_EXCEL = 997;
	/** ステータス番号：【エラー】FDB情報の取得に失敗 */
	static final int STATUS_NUM_ERR_GET_FDB_INFO = 998;
	/** ステータス番号：【エラー】メニュー展開に失敗 */
	static final int STATUS_NUM_ERR_DEPLOY_MENU = 999;
	
	/**
	 * @param url
	 * @param user
	 * @param password
	 */
	protected RecipeOriginPriceDao(String url, String user, String password) {
		super(url, user, password);
	}
	
	
	/** 出力対象データ件数を取得するSQL(WM_レシピ原価表より) */
	private static final String SQL_SELECT_DATA_COUNT =
		"SELECT COUNT(*) AS 件数 FROM WM_商品ﾚｼﾋﾟ原価表" +
		" WHERE SESSIONID = ? " +
		"   AND 作成日時  = ? "
		;
	
	/** WMより表示対象項目を取得するSQL */
	private static final String SQL_SELECT_WM_ITEM =
	"(SELECT " + 
	"		WM_商品ﾚｼﾋﾟ原価表.特定食材CD, " +
	"		WM_商品ﾚｼﾋﾟ原価表.特定食材名, " +
	"		WM_商品ﾚｼﾋﾟ原価表.数量, " +
	"		WM_商品ﾚｼﾋﾟ原価表.単価, " +
	"       数量*単価 as 商品原価, " +
	"		WM_商品ﾚｼﾋﾟ原価表.ﾒﾆｭｰ名称, " +
	"		WM_商品ﾚｼﾋﾟ原価表.開始日, " +
	"		WM_商品ﾚｼﾋﾟ原価表.終了日, " +
	"		WM_商品ﾚｼﾋﾟ原価表.売価, " +
	"		WM_商品ﾚｼﾋﾟ原価表.原価, " +
	"		WM_商品ﾚｼﾋﾟ原価表.原価率, " +
	"		WM_商品ﾚｼﾋﾟ原価表.メーカーコード, " +
	"		WM_商品ﾚｼﾋﾟ原価表.メーカープライベートコード, " +
	"		WM_商品ﾚｼﾋﾟ原価表.共通商品コード, " +
	"		WM_商品ﾚｼﾋﾟ原価表.大分類CD, " +
	"		WM_商品ﾚｼﾋﾟ原価表.食材CD, " +
	"		WM_商品ﾚｼﾋﾟ原価表.基本食材CD, " +
	"		WM_商品ﾚｼﾋﾟ原価表.半製品ﾌﾗｸﾞ, " +
	"		WM_商品ﾚｼﾋﾟ原価表.単位, " +
	"		M_FDB商品情報_商品基本他.[メーカー名（正式メーカー名）] " +		
	"		REPLACE_SELECT_TBL_NAME "+
	"	FROM WM_商品ﾚｼﾋﾟ原価表 " +
	"	REPLACE_JOIN_TBL_NAME " +
	"	WHERE " +
	"		SESSIONID = ? and " +
	"		作成日時 = ? and  " +
	"		(自社登録フラグ = 0 or 自社登録フラグ is null)  " +
	"	)UNION( " +
	"	SELECT  " +
	"		WM_商品ﾚｼﾋﾟ原価表.特定食材CD, " +
	"		WM_商品ﾚｼﾋﾟ原価表.特定食材名, " +
	"		WM_商品ﾚｼﾋﾟ原価表.数量, " +
	"		WM_商品ﾚｼﾋﾟ原価表.単価, " +
	"       数量*単価 as 商品原価, " +
	"		WM_商品ﾚｼﾋﾟ原価表.ﾒﾆｭｰ名称, " +
	"		WM_商品ﾚｼﾋﾟ原価表.開始日, " +
	"		WM_商品ﾚｼﾋﾟ原価表.終了日, " +
	"		WM_商品ﾚｼﾋﾟ原価表.売価, " +
	"		WM_商品ﾚｼﾋﾟ原価表.原価, " +
	"		WM_商品ﾚｼﾋﾟ原価表.原価率, " +
	"		WM_商品ﾚｼﾋﾟ原価表.メーカーコード, " +
	"		WM_商品ﾚｼﾋﾟ原価表.メーカープライベートコード, " +
	"		WM_商品ﾚｼﾋﾟ原価表.共通商品コード, " +
	"		WM_商品ﾚｼﾋﾟ原価表.大分類CD, " +
	"		WM_商品ﾚｼﾋﾟ原価表.食材CD, " +
	"		WM_商品ﾚｼﾋﾟ原価表.基本食材CD, " +
	"		WM_商品ﾚｼﾋﾟ原価表.半製品ﾌﾗｸﾞ, " +
	"		WM_商品ﾚｼﾋﾟ原価表.単位, " +
	"		M_FDB商品情報_商品基本他_企業.[メーカー名（正式メーカー名）] " +	
	"		REPLACE_SELECT_TBL_KIGYO_NAME "+  
	"	FROM WM_商品ﾚｼﾋﾟ原価表 " +
	"	REPLACE_JOIN_TBL_KIGYO_NAME " +
	"	WHERE " +
	"		SESSIONID = ? and " +
	"		作成日時 = ? and  " +
	"		自社登録フラグ = 1) " +
	"	ORDER BY " +
	"		大分類CD, 食材CD, 基本食材CD, 特定食材CD "
	;
	
	/** JOIN文 */
	private static final String SQL_JOIN_TBL_NAME = 
		"LEFT OUTER JOIN JOIN_TBL_NAME ON " +
	"WM_商品ﾚｼﾋﾟ原価表.メーカーコード = JOIN_TBL_NAME.メーカーコード and " +
	"WM_商品ﾚｼﾋﾟ原価表.メーカープライベートコード = JOIN_TBL_NAME.メーカープライベートコード and " +
	"WM_商品ﾚｼﾋﾟ原価表.共通商品コード = JOIN_TBL_NAME.共通商品コード  and " +
	"WM_商品ﾚｼﾋﾟ原価表.業者CD= JOIN_TBL_NAME.業者CD "
	;
	
	/** JOIN文(_企業) */
	private static final String SQL_JOIN_TBL_NAME_KIGYO = 
		"LEFT OUTER JOIN JOIN_TBL_NAME_企業 ON " +
	"WM_商品ﾚｼﾋﾟ原価表.メーカーコード = JOIN_TBL_NAME_企業.メーカーコード and " +
	"WM_商品ﾚｼﾋﾟ原価表.メーカープライベートコード = JOIN_TBL_NAME_企業.メーカープライベートコード and " +
	"WM_商品ﾚｼﾋﾟ原価表.共通商品コード = JOIN_TBL_NAME_企業.共通商品コード  "
	;

	/** M_ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄより情報を取得するSQL */
	private static final String SQL_SELECT_FILE_TEMPLATE =
		"SELECT " +
		" ﾌｧｲﾙ名称  " +
		"FROM " +
		" M_FDBﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄ " +
		"WHERE" +
		" ﾌｧｲﾙ区分 = 2 " +
		"AND" +
		" ﾃﾝﾌﾟﾚｰﾄID = ? ";
	
	
	/**
	 * 出力対象データの登録件数を取得
	 *
	 * @param recipeArg
	 * @return 検索結果(データ登録件数)
	 * @throws DataAccessException 
	 * @author y.ikematsu
	 */
	public long selectRecipeDataCount(RecipeOriginPriceArguments recipeArg) throws DataAccessException {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		ResultSet rs = null;
		try {
			WrapedPreparedStatement wrapedStmt;
			stmt = this.conn.prepareStatement(SQL_SELECT_DATA_COUNT);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_DATA_COUNT);
			wrapedStmt.setString(parameterIndex++, recipeArg.getSessionid());  //SESSIONID
			wrapedStmt.setString(parameterIndex++, recipeArg.getCreateDate()); //作成日時
			// イベントログ
			BaseLogging.eventlog("商品レシピ原価表出力対象データ件数取得 【SQL】" + SQL_SELECT_DATA_COUNT);

			// SQL発行
			rs = stmt.executeQuery();
			Long returnNum = 0L;
			while (rs.next()) {
				returnNum = rs.getLong("件数");
			}			
			return returnNum;
			
		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new DataAccessException(e.getMessage(), e);
		} finally {
			close(rs);
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}
	}	
	
	
	/**
	 * DB検索(ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄマスタ)の実行処理。
	 *
	 * @param recipeArg 
	 * @return 検索結果
	 * @throws DataAccessException 
	 * @author y.ikematsu
	 */
	public String selectFileTemplate(RecipeOriginPriceArguments recipeArg) throws DataAccessException {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			WrapedPreparedStatement wrapedStmt;
			//通常ログイン
			stmt = this.conn.prepareStatement(SQL_SELECT_FILE_TEMPLATE);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_FILE_TEMPLATE);
			//1番目の引数にﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄIDを渡す
			wrapedStmt.setString(1, recipeArg.getFileTemplateId());
			// イベントログ
			BaseLogging.eventlog("ファイルテンプレート情報取得 【SQL】" + SQL_SELECT_FILE_TEMPLATE);
			// SQL発行
			rs = stmt.executeQuery();
						
			while (rs.next()) {
				return rs.getString(1); //ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄ名称
			}			
			
		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new DataAccessException(e.getMessage(), e);
		} finally {
			close(rs);
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}
		// ファイル名が取得できなかった場合
		return "なし";
	}
	
	/**
	 * 出力対象データの取得(WMより)
	 *
	 * @param recipeArg : 引数
	 * @param joinTblName : JOIN対象テーブル
	 * @return 検索結果
	 * @throws DataAccessException 
	 * @author y.ikematsu
	 */
	public List<RecipeOriginPriceFDBData> selectDataList(RecipeOriginPriceArguments recipeArg,
															List<String> joinTblName) throws DataAccessException {
		// 初期化
		boolean autoConnect = false;
		List<RecipeOriginPriceFDBData> getRecipeData = new ArrayList<RecipeOriginPriceFDBData>();
		
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		ResultSet rs = null;
		try {
			
			// テーブル結合(文字列置換え)
			String getWMSql = getWMGetSQL(joinTblName);
			
			WrapedPreparedStatement wrapedStmt;
			// SQL文作成
			stmt = this.conn.prepareStatement(getWMSql);
			wrapedStmt = new WrapedPreparedStatement(stmt, getWMSql);
			wrapedStmt.setString(parameterIndex++, recipeArg.getSessionid());  //SESSIONID
			wrapedStmt.setString(parameterIndex++, recipeArg.getCreateDate()); //作成日時
			wrapedStmt.setString(parameterIndex++, recipeArg.getSessionid());  //SESSIONID
			wrapedStmt.setString(parameterIndex++, recipeArg.getCreateDate()); //作成日時
			
			// イベントログ
			BaseLogging.eventlog("商品レシピ原価表出力対象データ【SQL】" + getWMSql);
			// SQL発行
			rs = stmt.executeQuery();
			while (rs.next()) {
				RecipeOriginPriceFDBData recipeData = new RecipeOriginPriceFDBData(rs);
				recipeData.setFDBInfo(rs, joinTblName);
				getRecipeData.add(recipeData);
			}
			// データを返却
			
			return getRecipeData;
			
		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new DataAccessException(e.getMessage(), e);
		} finally {
			close(rs);
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}
	}
	
	
	/**
	 * 出力対象データ取得SQL成型(JOINTBL名をつなげる)
	 *
	 * @param listTblName :　JOIN対象テーブル名
	 * @return 成型SQL文
	 * @throws DataAccessException 
	 * @author y.ikematsu
	 */
	public String getWMGetSQL(List<String> listTblName) throws DataAccessException {
		String getWMSql = SQL_SELECT_WM_ITEM;
		String joinTbl = "";
		String joinTbl_Kigyo = "";
		String selectTbl = "";
		String selectTbl_Kigyo = "";
		
		for (String tblName : listTblName) {
			
			joinTbl = joinTbl + SQL_JOIN_TBL_NAME.replace("JOIN_TBL_NAME", tblName);
			joinTbl_Kigyo = joinTbl_Kigyo + SQL_JOIN_TBL_NAME_KIGYO.replace("JOIN_TBL_NAME", tblName);
			
			selectTbl = selectTbl + "," + tblName+ ".*";
			selectTbl_Kigyo = selectTbl_Kigyo + "," + tblName + "_企業.*";
		}
		
		// 置換え
		getWMSql = getWMSql.replace("REPLACE_JOIN_TBL_NAME", joinTbl);
		getWMSql = getWMSql.replace("REPLACE_JOIN_TBL_KIGYO_NAME", joinTbl_Kigyo);
		getWMSql = getWMSql.replace("REPLACE_SELECT_TBL_NAME", selectTbl);
		getWMSql = getWMSql.replace("REPLACE_SELECT_TBL_KIGYO_NAME", selectTbl_Kigyo);

		return getWMSql;
	}

  }
