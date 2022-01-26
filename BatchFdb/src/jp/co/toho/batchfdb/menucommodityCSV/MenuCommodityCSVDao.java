package jp.co.toho.batchfdb.menucommodityCSV;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;
import jp.co.toho.batchfdb.BatchFdbDao;
import jp.co.toho.batchfdb.menucommodity.MenuCommodityProductInfoSearchParameter;
import jp.co.toho.util.UtilityCompare;
import jp.co.toho.util.WrapedPreparedStatement;

/**
 * バッチ処理のDataAccessObjectの実装クラスです。
 *
 * @author y.ikematsu,吉村
 * @version Rev ??.??.?? 新規作成 by y.ikematsu
 * @version Rev 14.7.18 No.14_004 食の安心情報 アレルゲンにカシューナッツとごまを追加・カロリー表記を修正・登録情報を追加 by 吉村
 * @version Rev 15.4.20 カロリー計算の修正 by 末永
 * @version Rev 19.3.8  No.18_058 食の安心の改善要件（FDB関連）(s-902) アレルギー項目への後日登録「＊」追加によるロジック影響部分修正 by 藤本
 * @version Rev 21.3.31【保守対応】No.237 食の安心メニュー別商品情報新メニュー部門対応(help-6571) by 西野
 * @version Rev 21.11.22【保守対応】No.305 メニュー別商品情報 アレルゲン情報未入力検索時のエラー対応(help-7226) by 西野
 */
public class MenuCommodityCSVDao extends BatchFdbDao {

	/** ステータス番号：正常終了 */
	static final int STATUS_NUM_COMPLETE = 100;
	/** ステータス番号：【エラー】該当食材がない */
	static final int STATUS_NUM_ERR_NONEXIST_FOOD = 996;
	/** ステータス番号：【エラー】CSV出力に失敗 */
	static final int STATUS_NUM_ERR_OUTPUT_EXCEL = 995;
	/** ステータス番号：【エラー】FDB情報の取得に失敗 */
	static final int STATUS_NUM_ERR_GET_FDB_INFO = 998;
	/** ステータス番号：【エラー】メニュー展開に失敗 */
	static final int STATUS_NUM_ERR_DEPLOY_MENU = 999;

	/** SQL文WHERE条件置き換え用文字列() */
	private static final String SQL_REPLACE_WHERE_PRODUT_NAME = "___REP_WHERE_PNAME___";
	private static final String SQL_REPLACE_WHERE_MAKER_NAME = "___REP_WHERE_MNAME___";
	private static final String SQL_REPLACE_WHERE_JICFS_CATEGORY = "___REP_WHERE_JCAT___";
	private static final String SQL_REPLACE_WHERE_ALLERGEN = "___REP_WHERE_ALLE___";
	private static final String SQL_REPLACE_COLUMN_NAME_ALLERGEN = "___REP_COL_ALLE___";
	private static final String SQL_REPLACE_WHERE_COUNTRY = "___REP_WHERE_CNTRY___";
	private static final String SQL_REPLACE_WHERE_SOURCE = "___REP_WHERE_SOURCE___";
	private static final String SQL_REPLACE_WHERE_SOURCE_COUNTRY = "___REP_WHERE_SOURCEC___";
	private static final String SQL_REPLACE_WHERE_GENE_KBN = "___REP_WHERE_GKBN___";
	private static final String SQL_REPLACE_WHERE_ALLERGENCONTAMI = "___REP_WHERE_ALCONTAMI___";

	/**
	 * コンストラクタ
	 *
	 * @param url
	 * @param user
	 * @param password
	 */
	protected MenuCommodityCSVDao(String url, String user, String password) {
		super(url, user, password);
	}

	/** [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]に対象食材情報を登録するSQL(展開１) */
	@Deprecated
	private static final String SQL_INSERT_FOOD_RECIPE_DATA_DEPLOY_TOP_RANK =
			"INSERT INTO WM_FDBﾒﾆｭｰ別商品情報対象食材CSV (" +
					"       SESSIONID" +
					"     , 作成日時" +
					"     , 企業CD" +
					"     , 業態CD" +
					"     , 店舗CD" +
					"     , 業店区分" +
					"     , 新旧区分" +
					"     , ﾒﾆｭｰｸﾞﾙｰﾌﾟCD" +
					"     , ﾒﾆｭｰ部門CD" +
					"     , ﾒﾆｭｰCD" +
					"     , 基本食材CD" +
					"     , 食材CD" +
					"     , 半製品区分" +
					"     , 階層1CD" +
					"     , 階層2CD" +
					"     , 展開数" +
					"     , 使用数量" +
					"	  , 企業登録フラグ) " +
					"SELECT ?" +
					"     , ? " +
					"     , M_対象食材.企業CD" +
					"     , M_対象食材.業態CD" +
					"     , M_対象食材.店舗CD" +
					"     , M_対象食材.業店区分" +
					"     , M_対象食材.新旧区分" +
					"     , M_対象食材.ﾒﾆｭｰｸﾞﾙｰﾌﾟCD" +
					"     , M_対象食材.ﾒﾆｭｰ部門CD" +
					"     , M_対象食材.ﾒﾆｭｰCD" +
					"     , M_対象食材.基本食材CD" +
					"     , CASE WHEN M_対象食材.食材CD IS NULL OR M_対象食材.食材CD = ''" +
					"            THEN M_基本食材選択優先.企業食材CD" +
					"            ELSE M_対象食材.食材CD END" +
					"     , ISNULL(M_企業食材.半製品区分, M_基本食材選択優先.半製品区分)" +
					"     , CASE WHEN M_対象食材.食材CD IS NULL OR M_対象食材.食材CD = ''" +
					"            THEN M_基本食材選択優先.企業食材CD" +
					"            ELSE M_対象食材.食材CD END"
					+
					"     , '' "
					+
					"     , 1 "
					+
					"     , ISNULL(M_対象食材.使用数量, 0)"
					+
					"     , 0 "
					+
					"  FROM (SELECT DISTINCT"
					+
					"               WM_FDB対象ﾒﾆｭｰ.* "
					+
					// 基本食材CD
					"             , CASE WHEN WM_FDB対象ﾒﾆｭｰ.業店区分 = 1"
					+
					// 店舗メニュー
					"                    THEN CASE WHEN (M_店舗ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_店舗ﾚｼﾋﾟ新旧.食材CD IS NOT NULL) " +
					"                              THEN (M_店舗ﾚｼﾋﾟ新旧.基本食材CD) " +
					"                              ELSE CASE WHEN (M_店舗ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_店舗ﾚｼﾋﾟ共通.食材CD IS NOT NULL)" +
					"                                        THEN (M_店舗ﾚｼﾋﾟ共通.基本食材CD) " +
					"                                        ELSE CASE WHEN (M_業店ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ新旧.食材CD IS NOT NULL)"
					+
					"                                                  THEN (M_業店ﾚｼﾋﾟ新旧.基本食材CD)"
					+
					"                                                  ELSE CASE WHEN (M_業店ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ共通.食材CD IS NOT NULL)"
					+
					"                                                            THEN (M_業店ﾚｼﾋﾟ共通.基本食材CD) END END END END"
					+
					// 業態メニュー
					"                    ELSE CASE WHEN (M_業態ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_業態ﾚｼﾋﾟ新旧.食材CD IS NOT NULL) " +
					"                              THEN (M_業態ﾚｼﾋﾟ新旧.基本食材CD) " +
					"                              ELSE CASE WHEN (M_業態ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業態ﾚｼﾋﾟ共通.食材CD IS NOT NULL)" +
					"                                        THEN (M_業態ﾚｼﾋﾟ共通.基本食材CD) " +
					"                                        ELSE CASE WHEN (M_業店ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ新旧.食材CD IS NOT NULL)" +
					"                                                  THEN (M_業店ﾚｼﾋﾟ新旧.基本食材CD)"
					+
					"                                                  ELSE CASE WHEN (M_業店ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ共通.食材CD IS NOT NULL)"
					+
					"                                                            THEN (M_業店ﾚｼﾋﾟ共通.基本食材CD) END END END END"
					+
					"                     END 基本食材CD "
					+
					// 食材CD
					"             , CASE WHEN WM_FDB対象ﾒﾆｭｰ.業店区分 = 1"
					+
					// 店舗メニュー
					"                    THEN CASE WHEN (M_店舗ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_店舗ﾚｼﾋﾟ新旧.食材CD IS NOT NULL) " +
					"                              THEN (M_店舗ﾚｼﾋﾟ新旧.食材CD) " +
					"                              ELSE CASE WHEN (M_店舗ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_店舗ﾚｼﾋﾟ共通.食材CD IS NOT NULL)" +
					"                                        THEN (M_店舗ﾚｼﾋﾟ共通.食材CD) " +
					"                                        ELSE CASE WHEN (M_業店ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ新旧.食材CD IS NOT NULL)" +
					"                                                  THEN (M_業店ﾚｼﾋﾟ新旧.食材CD)" +
					"                                                  ELSE CASE WHEN (M_業店ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ共通.食材CD IS NOT NULL)"
					+
					"                                                            THEN (M_業店ﾚｼﾋﾟ共通.食材CD) END END END END "
					+
					// 業態メニュー
					"                    ELSE CASE WHEN (M_業態ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_業態ﾚｼﾋﾟ新旧.食材CD IS NOT NULL) " +
					"                              THEN (M_業態ﾚｼﾋﾟ新旧.食材CD) " +
					"                              ELSE CASE WHEN (M_業態ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業態ﾚｼﾋﾟ共通.食材CD IS NOT NULL)" +
					"                                        THEN (M_業態ﾚｼﾋﾟ共通.食材CD) " +
					"                                        ELSE CASE WHEN (M_業店ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ新旧.食材CD IS NOT NULL)" +
					"                                                  THEN (M_業店ﾚｼﾋﾟ新旧.食材CD)" +
					"                                                 ELSE CASE WHEN (M_業店ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ共通.食材CD IS NOT NULL)" +
					"                                                           THEN (M_業店ﾚｼﾋﾟ共通.食材CD) END END END END " +
					"                    END 食材CD "
					+
					// 使用数量
					"             , CASE WHEN WM_FDB対象ﾒﾆｭｰ.業店区分 = 1"
					+
					// 店舗メニュー
					"                    THEN CASE WHEN (M_店舗ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_店舗ﾚｼﾋﾟ新旧.食材CD IS NOT NULL) " +
					"                              THEN (M_店舗ﾚｼﾋﾟ新旧.使用数量) " +
					"                              ELSE CASE WHEN (M_店舗ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_店舗ﾚｼﾋﾟ共通.食材CD IS NOT NULL)" +
					"                                        THEN (M_店舗ﾚｼﾋﾟ共通.使用数量) " +
					"                                        ELSE CASE WHEN (M_業店ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ新旧.食材CD IS NOT NULL)" +
					"                                                  THEN (M_業店ﾚｼﾋﾟ新旧.使用数量)" +
					"                                                  ELSE CASE WHEN (M_業店ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ共通.食材CD IS NOT NULL)"
					+
					"                                                            THEN (M_業店ﾚｼﾋﾟ共通.使用数量) END END END END " +
					// 業態メニュー
					"                    ELSE CASE WHEN (M_業態ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_業態ﾚｼﾋﾟ新旧.食材CD IS NOT NULL) " +
					"                              THEN (M_業態ﾚｼﾋﾟ新旧.使用数量) " +
					"                              ELSE CASE WHEN (M_業態ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業態ﾚｼﾋﾟ共通.食材CD IS NOT NULL)" +
					"                                        THEN (M_業態ﾚｼﾋﾟ共通.使用数量) " +
					"                                        ELSE CASE WHEN (M_業店ﾚｼﾋﾟ新旧.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ新旧.食材CD IS NOT NULL)" +
					"                                                  THEN (M_業店ﾚｼﾋﾟ新旧.使用数量)" +
					"                                                 ELSE CASE WHEN (M_業店ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業店ﾚｼﾋﾟ共通.食材CD IS NOT NULL)" +
					"                                                           THEN (M_業店ﾚｼﾋﾟ共通.使用数量) END END END END " +
					"                    END 使用数量 " +
					"          FROM (SELECT *" +
					"                  FROM WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV" +
					"                 WHERE SESSIONID = ?" +
					"                   AND 作成日時 = ?" +
					"               ) WM_FDB対象ﾒﾆｭｰ " +
					"          LEFT JOIN" +
					"               (SELECT *" +
					"                  FROM M_店舗ﾚｼﾋﾟ" +
					"                 WHERE ﾒﾆｭｰ区分 = 0" +
					"               ) M_店舗ﾚｼﾋﾟ新旧 " +
					"            ON WM_FDB対象ﾒﾆｭｰ.企業CD = M_店舗ﾚｼﾋﾟ新旧.企業CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.店舗CD = M_店舗ﾚｼﾋﾟ新旧.店舗CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.ﾒﾆｭｰCD = M_店舗ﾚｼﾋﾟ新旧.ﾒﾆｭｰCD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.新旧区分 = M_店舗ﾚｼﾋﾟ新旧.新旧区分 " +
					"          LEFT JOIN" +
					"               (SELECT *" +
					"                  FROM M_店舗ﾚｼﾋﾟ" +
					"                 WHERE ﾒﾆｭｰ区分 = 0" +
					"                   AND 新旧区分 = 0" +
					"               ) M_店舗ﾚｼﾋﾟ共通 " +
					"            ON WM_FDB対象ﾒﾆｭｰ.企業CD=M_店舗ﾚｼﾋﾟ共通.企業CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.店舗CD=M_店舗ﾚｼﾋﾟ共通.店舗CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.ﾒﾆｭｰCD=M_店舗ﾚｼﾋﾟ共通.ﾒﾆｭｰCD " +
					"          LEFT JOIN" +
					"               (SELECT *" +
					"                  FROM M_ﾚｼﾋﾟ" +
					"                 WHERE ﾒﾆｭｰ区分 = 0" +
					"                   AND ﾚｼﾋﾟ区分 = 0" +
					"               ) M_業態ﾚｼﾋﾟ新旧 " +
					"            ON WM_FDB対象ﾒﾆｭｰ.企業CD=M_業態ﾚｼﾋﾟ新旧.企業CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.業態CD=M_業態ﾚｼﾋﾟ新旧.業態CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.ﾒﾆｭｰCD=M_業態ﾚｼﾋﾟ新旧.ﾒﾆｭｰCD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.新旧区分=M_業態ﾚｼﾋﾟ新旧.新旧区分 " +
					"          LEFT JOIN" +
					"               (SELECT *" +
					"                  FROM M_ﾚｼﾋﾟ" +
					"                 WHERE ﾒﾆｭｰ区分 = 0" +
					"                   AND 新旧区分 = 0" +
					"                   AND ﾚｼﾋﾟ区分 = 0" +
					"               ) M_業態ﾚｼﾋﾟ共通 " +
					"            ON WM_FDB対象ﾒﾆｭｰ.企業CD=M_業態ﾚｼﾋﾟ共通.企業CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.業態CD=M_業態ﾚｼﾋﾟ共通.業態CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.ﾒﾆｭｰCD=M_業態ﾚｼﾋﾟ共通.ﾒﾆｭｰCD " +
					"          LEFT JOIN" +
					"               (SELECT *" +
					"                  FROM M_ﾚｼﾋﾟ" +
					"                 WHERE ﾒﾆｭｰ区分 = 0" +
					"                   AND ﾚｼﾋﾟ区分 = 1" +
					"               ) M_業店ﾚｼﾋﾟ新旧 " +
					"            ON WM_FDB対象ﾒﾆｭｰ.企業CD=M_業店ﾚｼﾋﾟ新旧.企業CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.業態CD=M_業店ﾚｼﾋﾟ新旧.業態CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.ﾒﾆｭｰCD=M_業店ﾚｼﾋﾟ新旧.ﾒﾆｭｰCD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.新旧区分=M_業店ﾚｼﾋﾟ新旧.新旧区分 " +
					"          LEFT JOIN" +
					"               (SELECT *" +
					"                  FROM M_ﾚｼﾋﾟ" +
					"                 WHERE ﾒﾆｭｰ区分 = 0" +
					"                   AND 新旧区分 = 0" +
					"                   AND ﾚｼﾋﾟ区分 = 1" +
					"               ) M_業店ﾚｼﾋﾟ共通 " +
					"            ON WM_FDB対象ﾒﾆｭｰ.企業CD=M_業店ﾚｼﾋﾟ共通.企業CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.業態CD=M_業店ﾚｼﾋﾟ共通.業態CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.ﾒﾆｭｰCD=M_業店ﾚｼﾋﾟ共通.ﾒﾆｭｰCD " +
					"          LEFT JOIN" +
					"               (SELECT *" +
					"                  FROM M_ﾚｼﾋﾟ" +
					"                 WHERE ﾒﾆｭｰ区分 = 0" +
					"                   AND 新旧区分 = 0" +
					"                   AND ﾚｼﾋﾟ区分 = 3" +
					"               ) M_企業ﾚｼﾋﾟ " +
					"            ON WM_FDB対象ﾒﾆｭｰ.企業CD=M_企業ﾚｼﾋﾟ.企業CD " +
					"           AND WM_FDB対象ﾒﾆｭｰ.ﾒﾆｭｰCD=M_企業ﾚｼﾋﾟ.ﾒﾆｭｰCD " +
					"       ) M_対象食材 " +
					"  LEFT JOIN " +
					"       (SELECT 企業CD" +
					"             , 基本食材CD" +
					"             , MIN(企業食材CD) 企業食材CD" +
					"             , 半製品区分 " +
					"          FROM (SELECT M_基本食材選択.企業CD" +
					"                     , M_基本食材選択.基本食材CD" +
					"                     , M_基本食材選択.企業食材CD" +
					"                     , M_企業食材.半製品区分" +
					"                  FROM M_基本食材選択 " +
					"                 INNER JOIN" +
					"                       (SELECT 企業CD" +
					"                             , 基本食材CD" +
					"                             , MIN(優先順位) 優先順位" +
					"                          FROM M_基本食材選択" +
					"                         GROUP BY" +
					"                               企業CD" +
					"                             , 基本食材CD" +
					"                       ) M_順位 " +
					"                    ON M_基本食材選択.企業CD=M_順位.企業CD " +
					"                   AND M_基本食材選択.基本食材CD=M_順位.基本食材CD " +
					"                   AND M_基本食材選択.優先順位=M_順位.優先順位  " +
					"                 INNER JOIN" +
					"                       M_企業食材 " +
					"                    ON M_基本食材選択.企業CD = M_企業食材.企業CD " +
					"                   AND M_基本食材選択.企業食材CD = M_企業食材.企業食材CD " +
					"               ) M_食材 " +
					"         GROUP BY" +
					"               企業CD" +
					"             , 基本食材CD" +
					"             , 半製品区分" +
					"       ) M_基本食材選択優先 " +
					"    ON M_対象食材.企業CD = M_基本食材選択優先.企業CD " +
					"   AND M_対象食材.基本食材CD = M_基本食材選択優先.基本食材CD " +
					"  LEFT JOIN" +
					"       M_企業食材 " +
					"    ON M_対象食材.企業CD = M_企業食材.企業CD " +
					"   AND M_対象食材.食材CD = M_企業食材.企業食材CD " +
					" WHERE 食材CD IS NOT NULL " +
					"   AND (CASE WHEN M_対象食材.食材CD IS NULL OR M_対象食材.食材CD = ''" +
					"             THEN M_基本食材選択優先.企業食材CD" +
					"             ELSE M_対象食材.食材CD END" +
					"       ) IS NOT NULL " +
					" ";

	/** [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]に対象食材情報を登録するSQL(展開2回目以降) */
	@Deprecated
	private static final String SQL_INSERT_FOOD_RECIPE_DATA_DEPLOY_LOW_RANK =
			"INSERT INTO WM_FDBﾒﾆｭｰ別商品情報対象食材CSV (" +
					"       SESSIONID" +
					"     , 作成日時" +
					"     , 企業CD" +
					"     , 業態CD" +
					"     , 店舗CD" +
					"     , 業店区分" +
					"     , 新旧区分" +
					"     , ﾒﾆｭｰｸﾞﾙｰﾌﾟCD" +
					"     , ﾒﾆｭｰ部門CD" +
					"     , ﾒﾆｭｰCD" +
					"     , 基本食材CD" +
					"     , 食材CD" +
					"     , 半製品区分" +
					"     , 階層1CD" +
					"     , 階層2CD" +
					"     , 展開数" +
					"     , 使用数量" +
					"     , 企業登録フラグ) " +
					"SELECT ? " +
					"     , ? " +
					"     , M_展開対象食材.企業CD" +
					"     , M_展開対象食材.業態CD" +
					"     , M_展開対象食材.店舗CD" +
					"     , M_展開対象食材.業店区分" +
					"     , M_展開対象食材.新旧区分" +
					"     , M_展開対象食材.ﾒﾆｭｰｸﾞﾙｰﾌﾟCD" +
					"     , M_展開対象食材.ﾒﾆｭｰ部門CD" +
					"     , M_展開対象食材.ﾒﾆｭｰCD" +
					"     , CASE WHEN M_展開対象食材.展開基本食材CD IS NULL" +
					"            THEN M_展開対象食材.基本食材CD" +
					"            ELSE M_展開対象食材.展開基本食材CD END 基本食材CD" +
					"     , CASE WHEN (CASE WHEN ISNULL(M_展開対象食材.展開食材CD,'') = ''" +
					"                       THEN M_基本食材選択優先.企業食材CD " +
					"                       ELSE M_展開対象食材.展開食材CD END" +
					"                 ) = '' " +
					"            THEN M_展開対象食材.食材CD " +
					"            ELSE CASE WHEN ISNULL(M_展開対象食材.展開食材CD,'') = ''" +
					"                      THEN M_基本食材選択優先.企業食材CD" +
					"                      ELSE M_展開対象食材.展開食材CD END END" +
					"     , M_企業食材.半製品区分" +
					"     , M_展開対象食材.階層1CD" +
					"     , CASE WHEN (? = 2)" +
					"            THEN CASE WHEN (CASE WHEN ISNULL(M_展開対象食材.展開食材CD,'') = ''" +
					"                                 THEN M_基本食材選択優先.企業食材CD " +
					"                                  ELSE M_展開対象食材.展開食材CD END" +
					"                           ) = '' " +
					"                      THEN M_展開対象食材.食材CD " +
					"                      ELSE CASE WHEN ISNULL(M_展開対象食材.展開食材CD,'') = ''" +
					"                                THEN M_基本食材選択優先.企業食材CD" +
					"                                ELSE M_展開対象食材.展開食材CD END END" +
					"            ELSE M_展開対象食材.階層2CD END" +
					"     , ? " +
					"     , M_展開対象食材.使用数量 * ISNULL(M_展開対象食材.展開使用数量, 0) " +
					"     , 0 " +
					"  FROM (SELECT DISTINCT " +
					"               WM_FDB対象食材.SESSIONID" +
					"             , WM_FDB対象食材.作成日時" +
					"             , WM_FDB対象食材.企業CD" +
					"             , WM_FDB対象食材.業態CD" +
					"             , WM_FDB対象食材.店舗CD" +
					"             , WM_FDB対象食材.業店区分" +
					"             , WM_FDB対象食材.新旧区分" +
					"             , WM_FDB対象食材.ﾒﾆｭｰｸﾞﾙｰﾌﾟCD" +
					"             , WM_FDB対象食材.ﾒﾆｭｰ部門CD" +
					"             , WM_FDB対象食材.ﾒﾆｭｰCD" +
					"             , WM_FDB対象食材.基本食材CD" +
					"             , WM_FDB対象食材.食材CD" +
					"             , WM_FDB対象食材.使用数量" +
					// 展開基本食材CD
					"             , CASE WHEN (M_店舗ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_店舗ﾚｼﾋﾟ共通.食材CD IS NOT NULL) " +
					"                    THEN (M_店舗ﾚｼﾋﾟ共通.基本食材CD) " +
					"                    ELSE CASE WHEN (M_業態ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業態ﾚｼﾋﾟ共通.食材CD IS NOT NULL)" +
					"                              THEN (M_業態ﾚｼﾋﾟ共通.基本食材CD) " +
					"                              ELSE (M_企業ﾚｼﾋﾟ.基本食材CD) END END 展開基本食材CD" +
					// 展開食材CD
					"             , CASE WHEN (M_店舗ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_店舗ﾚｼﾋﾟ共通.食材CD IS NOT NULL) " +
					"                    THEN (M_店舗ﾚｼﾋﾟ共通.食材CD) " +
					"                    ELSE CASE WHEN (M_業態ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業態ﾚｼﾋﾟ共通.食材CD IS NOT NULL)" +
					"                              THEN (M_業態ﾚｼﾋﾟ共通.食材CD) " +
					"                              ELSE (M_企業ﾚｼﾋﾟ.食材CD) END END 展開食材CD " +
					// 展開使用数量
					"             , CASE WHEN (M_店舗ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_店舗ﾚｼﾋﾟ共通.食材CD IS NOT NULL) " +
					"                    THEN (M_店舗ﾚｼﾋﾟ共通.使用数量) " +
					"                    ELSE CASE WHEN (M_業態ﾚｼﾋﾟ共通.基本食材CD IS NOT NULL OR M_業態ﾚｼﾋﾟ共通.食材CD IS NOT NULL)" +
					"                              THEN (M_業態ﾚｼﾋﾟ共通.使用数量) " +
					"                              ELSE (M_企業ﾚｼﾋﾟ.食材CD) END END 展開使用数量 " +
					"             , WM_FDB対象食材.階層1CD" +
					"             , WM_FDB対象食材.階層2CD" +
					"          FROM (SELECT *" +
					"                  FROM WM_FDBﾒﾆｭｰ別商品情報対象食材CSV " +
					"                 WHERE SESSIONID = ?" +
					"                   AND 作成日時 = ? " +
					"                   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.半製品区分 = 1 " +
					"                   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.展開数 = ? " +
					"               ) WM_FDB対象食材 " +
					"          LEFT JOIN" +
					"               (SELECT *" +
					"                  FROM M_店舗ﾚｼﾋﾟ" +
					"                 WHERE ﾒﾆｭｰ区分 = 1" +
					"                   AND 新旧区分 = 0" +
					"               ) M_店舗ﾚｼﾋﾟ共通 " +
					"            ON WM_FDB対象食材.企業CD=M_店舗ﾚｼﾋﾟ共通.企業CD " +
					"           AND WM_FDB対象食材.店舗CD=M_店舗ﾚｼﾋﾟ共通.店舗CD " +
					"           AND WM_FDB対象食材.食材CD=M_店舗ﾚｼﾋﾟ共通.ﾒﾆｭｰCD " +
					"          LEFT JOIN" +
					"               (SELECT *" +
					"                  FROM M_ﾚｼﾋﾟ" +
					"                 WHERE ﾒﾆｭｰ区分=1" +
					"                   AND 新旧区分=0" +
					"                   AND ﾚｼﾋﾟ区分=0" +
					"               ) M_業態ﾚｼﾋﾟ共通 " +
					"            ON WM_FDB対象食材.企業CD=M_業態ﾚｼﾋﾟ共通.企業CD " +
					"           AND WM_FDB対象食材.業態CD=M_業態ﾚｼﾋﾟ共通.業態CD " +
					"           AND WM_FDB対象食材.食材CD=M_業態ﾚｼﾋﾟ共通.ﾒﾆｭｰCD " +
					"          LEFT JOIN" +
					"               (SELECT *" +
					"                  FROM M_ﾚｼﾋﾟ" +
					"                 WHERE ﾒﾆｭｰ区分=1" +
					"                   AND 新旧区分=0" +
					"                   AND ﾚｼﾋﾟ区分=3" +
					"               ) M_企業ﾚｼﾋﾟ " +
					"            ON WM_FDB対象食材.企業CD=M_企業ﾚｼﾋﾟ.企業CD " +
					"           AND WM_FDB対象食材.食材CD=M_企業ﾚｼﾋﾟ.ﾒﾆｭｰCD " +
					"       ) M_展開対象食材 " +
					"  LEFT JOIN " +
					"       (SELECT 企業CD" +
					"             , 基本食材CD" +
					"             , MIN(企業食材CD) 企業食材CD " +
					"          FROM (SELECT M_基本食材選択.企業CD" +
					"                     , M_基本食材選択.基本食材CD" +
					"                     , M_基本食材選択.企業食材CD" +
					"                  FROM M_基本食材選択 " +
					"                 INNER JOIN" +
					"                       (SELECT 企業CD" +
					"                             , 基本食材CD" +
					"                             , MIN(優先順位) 優先順位" +
					"                          FROM M_基本食材選択" +
					"                         GROUP BY" +
					"                               企業CD" +
					"                             , 基本食材CD" +
					"                       ) M_順位 " +
					"                    ON M_基本食材選択.企業CD=M_順位.企業CD " +
					"                   AND M_基本食材選択.基本食材CD=M_順位.基本食材CD " +
					"                   AND M_基本食材選択.優先順位=M_順位.優先順位" +
					"               ) M_企業食材 " +
					"         GROUP BY" +
					"               企業CD" +
					"             , 基本食材CD" +
					"       ) M_基本食材選択優先 " +
					"    ON M_展開対象食材.企業CD = M_基本食材選択優先.企業CD " +
					"   AND M_展開対象食材.展開基本食材CD = M_基本食材選択優先.基本食材CD " +
					" INNER JOIN" +
					"       M_企業食材 " +
					"    ON M_展開対象食材.企業CD = M_企業食材.企業CD " +
					"   AND CASE WHEN (CASE WHEN ISNULL(M_展開対象食材.展開食材CD,'') = ''" +
					"                        THEN M_基本食材選択優先.企業食材CD" +
					"                        ELSE M_展開対象食材.展開食材CD END" +
					"                  ) = '' " +
					"             THEN M_展開対象食材.食材CD " +
					"             ELSE (CASE WHEN ISNULL(M_展開対象食材.展開食材CD,'') = ''" +
					"                        THEN M_基本食材選択優先.企業食材CD" +
					"                        ELSE M_展開対象食材.展開食材CD END" +
					"                   ) END = M_企業食材.企業食材CD " +
					"";

	/** [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]に企業食材に対する業者／業者食材の登録 */
	@Deprecated
	private static final String SQL_UPDATE_FDB_ITEM_WORK =
			"UPDATE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV " +
					"   SET 仕入先CD = WK_企業店舗食材.仕入先CD " +
					"     , 業者食材CD = WK_企業店舗食材.業者食材CD " +
					"     , メーカーコード= CASE WHEN M_関連_企業.メーカーコード IS NULL " +
					"                  THEN CASE WHEN M_指定企業関連.メーカーコード IS NULL " +
					"						THEN M_全企業関連.メーカーコード " +
					"                       ELSE M_指定企業関連.メーカーコード  END " +
					"				   ELSE M_関連_企業.メーカーコード END " +
					"     , メーカープライベートコード = CASE WHEN M_関連_企業.メーカープライベートコード IS NULL " +
					"                  THEN CASE WHEN M_指定企業関連.メーカープライベートコード IS NULL " +
					"						THEN M_全企業関連.メーカープライベートコード " +
					"                       ELSE M_指定企業関連.メーカープライベートコード  END " +
					"				   ELSE M_関連_企業.メーカープライベートコード END " +
					"     , 共通商品コード = CASE WHEN M_関連_企業.共通商品コード IS NULL " +
					"                  THEN CASE WHEN M_指定企業関連.共通商品コード IS NULL " +
					"						THEN M_全企業関連.共通商品コード " +
					"                       ELSE M_指定企業関連.共通商品コード  END " +
					"				   ELSE M_関連_企業.共通商品コード END " +
					"     , FDBFLG = CASE WHEN M_関連_企業.FDBFLG IS NULL " +
					"                  THEN CASE WHEN M_指定企業関連.FDBFLG IS NULL " +
					"						THEN M_全企業関連.FDBFLG " +
					"                       ELSE M_指定企業関連.FDBFLG  END " +
					"				   ELSE M_関連_企業.FDBFLG END " +
					"    ,企業登録フラグ = CASE WHEN M_関連_企業.業者CD IS NULL " +
					"			       THEN CASE WHEN M_指定企業関連.業者CD IS NULL " +
					"				        THEN 0 " +
					"                   	ELSE 0 END " +
					"              	   ELSE 1 END " +
					"  FROM (SELECT T_対象食材.SESSIONID" +
					"             , T_対象食材.作成日時" +
					"             , T_対象食材.企業CD" +
					"             , T_対象食材.店舗CD" +
					"             , T_対象食材.ﾒﾆｭｰCD" +
					"             , T_対象食材.基本食材CD" +
					"             , T_対象食材.食材CD" +
					"             , T_対象食材.展開数" +
					"             , (CASE WHEN VM_企業店舗食材.新仕入先開始日 > ? THEN VM_企業店舗食材.仕入先CD ELSE VM_企業店舗食材.新仕入先CD END) 仕入先CD" +
					"             , (CASE WHEN VM_企業店舗食材.新仕入先開始日 > ? THEN VM_企業店舗食材.業者食材CD ELSE VM_企業店舗食材.新業者食材CD END) 業者食材CD" +
					"          FROM (SELECT * " +
					"                  FROM WM_FDBﾒﾆｭｰ別商品情報対象食材CSV" +
					"                 WHERE SESSIONID = ?" +
					"                   AND 作成日時 = ?" +
					"               ) T_対象食材" +
					"         INNER JOIN" +
					"               VM_企業店舗食材" +
					"            ON T_対象食材.企業CD = VM_企業店舗食材.企業CD" +
					"           AND T_対象食材.店舗CD = VM_企業店舗食材.店舗CD" +
					"           AND T_対象食材.食材CD = VM_企業店舗食材.企業食材CD" +
					"       ) WK_企業店舗食材 " +
					"  LEFT JOIN" +
					"       M_FDB商品関連 M_指定企業関連" +
					"    ON WK_企業店舗食材.企業CD     = M_指定企業関連.企業CD" +
					"   AND WK_企業店舗食材.仕入先CD   = M_指定企業関連.業者CD" +
					"   AND WK_企業店舗食材.業者食材CD = M_指定企業関連.業者食材CD" +
					"  LEFT JOIN" +
					"       M_FDB商品関連 M_全企業関連" +
					"    ON WK_企業店舗食材.仕入先CD   = M_全企業関連.業者CD" +
					"   AND WK_企業店舗食材.業者食材CD = M_全企業関連.業者食材CD" +
					"   AND M_全企業関連.企業CD = 0" +
					"  LEFT JOIN" +
					"       M_FDB商品関連_企業 M_関連_企業" +
					"    ON WK_企業店舗食材.企業CD     = M_関連_企業.企業CD " +
					"   AND WK_企業店舗食材.仕入先CD   = M_関連_企業.業者CD " +
					"   AND WK_企業店舗食材.業者食材CD = M_関連_企業.業者食材CD " +
					" WHERE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.SESSIONID=WK_企業店舗食材.SESSIONID " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.作成日時=WK_企業店舗食材.作成日時 " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD=WK_企業店舗食材.企業CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD=WK_企業店舗食材.店舗CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD=WK_企業店舗食材.ﾒﾆｭｰCD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.基本食材CD=WK_企業店舗食材.基本食材CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.食材CD=WK_企業店舗食材.食材CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.展開数=WK_企業店舗食材.展開数 " +
					" ";

	/** [TMP_レシピ展開_メニュー]⇒[WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]の登録 */
	private static final String SQL_INSERT_WORK_TABLE_FROM_TMP_RECIPE_EXPAND = ""
			+ "INSERT INTO [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV] "
			+ "([SESSIONID]"
			+ ",[作成日時]"
			+ ",[企業CD]"
			+ ",[業態CD]"
			+ ",[店舗CD]"
			+ ",[業店区分]"
			+ ",[新旧区分]"
			+ ",[ﾒﾆｭｰｸﾞﾙｰﾌﾟCD]"
			+ ",[ﾒﾆｭｰ部門CD]"
			+ ",[ﾒﾆｭｰCD]"
			+ ",[基本食材CD]"
			+ ",[食材CD]"
			+ ",[半製品区分]"
			+ ",[展開数]"
			+ ",[仕入先CD]"
			+ ",[業者食材CD]"
			+ ",[階層1CD]"
			+ ",[階層2CD]"
			+ ",[メーカーコード]"
			+ ",[メーカープライベートコード]"
			+ ",[共通商品コード]"
			+ ",[FDBFLG]"
			+ ",[使用数量]"
			+ ",[調理使用数量]"
			+ ",[企業登録フラグ]"
			+ ",[ｶﾛﾘｰ未登録ﾌﾗｸﾞ]"
			+ ",[商品標準成分表登録商品ﾌﾗｸﾞ]"
			+ ") "
			+ "SELECT"
			+ " [WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[SESSIONID]"
			+ ",[WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[作成日時]"
			+ ",[WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[企業CD]"
			+ ",[WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[業態CD]"
			+ ",[WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[店舗CD]"
			+ ",[WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[業店区分]"
			+ ",[WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[新旧区分]"
			+ ",[WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[ﾒﾆｭｰｸﾞﾙｰﾌﾟCD]"
			+ ",[WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[ﾒﾆｭｰ部門CD]"
			+ ",[WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[ﾒﾆｭｰCD]"
			+ ",'' AS [基本食材CD]"
			+ ",[TMP_レシピ展開_メニュー].[企業食材CD] AS [食材CD]"
			+ ",[TMP_レシピ展開_メニュー].[半製品区分]"
			+ ",[TMP_レシピ展開_メニュー].[階層番号] AS [展開数]"
			+ ",[M_業者企業食材].[業者CD] AS [仕入先CD]"
			+ ",[M_業者企業食材].[業者食材CD]"
			+ ",CASE [TMP_レシピ展開_メニュー].[階層番号]"
			+ " WHEN 1 THEN [TMP_レシピ展開_メニュー].[企業食材CD]"
			+ " WHEN 2 THEN [TMP_レシピ展開_メニュー].[上位半製品CD1]"
			+ " WHEN 3 THEN [TMP_レシピ展開_メニュー].[上位半製品CD1]"
			+ " END AS [階層1CD]"
			+ ",CASE [TMP_レシピ展開_メニュー].[階層番号]"
			+ " WHEN 1 THEN ''"
			+ " WHEN 2 THEN [TMP_レシピ展開_メニュー].[企業食材CD]"
			+ " WHEN 3 THEN [TMP_レシピ展開_メニュー].[上位半製品CD2]"
			+ " END AS [階層2CD]"
			+ ",ISNULL([M_FDB商品関連_企業].[メーカーコード], ISNULL(FDB商品関連_指定企業.[メーカーコード], FDB商品関連_全企業.[メーカーコード])) AS [メーカーコード]"
			+ ",ISNULL([M_FDB商品関連_企業].[メーカープライベートコード], ISNULL(FDB商品関連_指定企業.[メーカープライベートコード], FDB商品関連_全企業.[メーカープライベートコード])) AS [メーカープライベートコード]"
			+ ",ISNULL([M_FDB商品関連_企業].[共通商品コード], ISNULL(FDB商品関連_指定企業.[共通商品コード], FDB商品関連_全企業.[共通商品コード])) AS [共通商品コード]"
			+ ",ISNULL([M_FDB商品関連_企業].[FDBFLG], ISNULL(FDB商品関連_指定企業.[FDBFLG], FDB商品関連_全企業.[FDBFLG])) AS [FDBFLG]"
			+ ",[TMP_レシピ展開_メニュー].[食材利用量] AS [使用数量]"
			+ ",[TMP_レシピ展開_メニュー].[食材調理利用量] AS [調理使用数量]"
			+ ",CASE WHEN [M_FDB商品関連_企業].[TBLFLG] = 1 THEN 1 ELSE 0 END AS [企業登録フラグ]"
			+ ",1 AS [ｶﾛﾘｰ未登録ﾌﾗｸﾞ]"
			+ ",CASE WHEN [M_FDB食品標準成分表登録ﾒｰｶｰ].[ﾒｰｶｰCD] IS NOT NULL THEN 1 ELSE 0 END AS [商品標準成分表登録商品ﾌﾗｸﾞ]"
			+ " FROM [WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV]"
			+ " INNER JOIN [TMP_レシピ展開_メニュー]"
			+ " ON [TMP_レシピ展開_メニュー].[企業CD] = [WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[企業CD]"
			+ " AND [TMP_レシピ展開_メニュー].[業態CD] = [WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[業態CD]"
			+ " AND [TMP_レシピ展開_メニュー].[店舗CD] = [WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[店舗CD]"
			+ " AND [TMP_レシピ展開_メニュー].[メニューCD] = [WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[ﾒﾆｭｰCD]"
			+ " LEFT JOIN [VM_企業店舗食材]"
			+ " ON [VM_企業店舗食材].[企業CD] = [WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[企業CD]"
			+ " AND [VM_企業店舗食材].[店舗CD] = [WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[店舗CD]"
			+ " AND [VM_企業店舗食材].[企業食材CD] = [TMP_レシピ展開_メニュー].[企業食材CD]"
			+ " LEFT JOIN [M_業者企業食材]"
			+ " ON [M_業者企業食材].[業者CD] = CASE WHEN [VM_企業店舗食材].[新仕入先開始日] > ? THEN [VM_企業店舗食材].[仕入先CD] ELSE [VM_企業店舗食材].[新仕入先CD] END"
			+ " AND [M_業者企業食材].[業者食材CD] = CASE WHEN [VM_企業店舗食材].[新仕入先開始日] > ? THEN [VM_企業店舗食材].[業者食材CD] ELSE [VM_企業店舗食材].[新業者食材CD] END"
			+ " AND [M_業者企業食材].[企業CD] = [VM_企業店舗食材].[企業CD]"
			+ " LEFT JOIN [M_FDB商品関連_企業]"
			+ " ON [M_FDB商品関連_企業].[業者CD] = [M_業者企業食材].[業者CD]"
			+ " AND [M_FDB商品関連_企業].[業者食材CD] = [M_業者企業食材].[業者食材CD]"
			+ " AND [M_FDB商品関連_企業].[企業CD] = [M_業者企業食材].[企業CD]"
			+ " LEFT JOIN [M_FDB商品関連] AS FDB商品関連_指定企業"
			+ " ON FDB商品関連_指定企業.[業者CD] = [M_業者企業食材].[業者CD]"
			+ " AND FDB商品関連_指定企業.[業者食材CD] = [M_業者企業食材].[業者食材CD]"
			+ " AND FDB商品関連_指定企業.[企業CD] = [M_業者企業食材].[企業CD]"
			+ " LEFT JOIN [M_FDB商品関連] AS FDB商品関連_全企業"
			+ " ON FDB商品関連_全企業.[業者CD] = [M_業者企業食材].[業者CD]"
			+ " AND FDB商品関連_全企業.[業者食材CD] = [M_業者企業食材].[業者食材CD]"
			+ " AND FDB商品関連_全企業.[企業CD] = 0"
			+ " LEFT JOIN [M_FDB食品標準成分表登録ﾒｰｶｰ]"
			+ " ON [M_FDB食品標準成分表登録ﾒｰｶｰ].[ﾒｰｶｰCD] = ISNULL([M_FDB商品関連_企業].[メーカーコード], ISNULL(FDB商品関連_指定企業.[メーカーコード], FDB商品関連_全企業.[メーカーコード]))"
			+ " WHERE [WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[SESSIONID] = ?"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象ﾒﾆｭｰCSV].[作成日時] = ?"
			+ " AND [TMP_レシピ展開_メニュー].[開始日] <= ?"
			+ " AND [TMP_レシピ展開_メニュー].[終了日] > ?"
			+ " AND [TMP_レシピ展開_メニュー].[階層番号] <= 3"
			+ " AND ([M_業者企業食材].[商品情報管理区分] = 0 OR [TMP_レシピ展開_メニュー].[半製品区分] = 1)";

	/** 取得した企業食材に対して、非公開フラグの設定を行う */
	private static final String SQL_UPDATE_FDB_NO_OPEN_FLG =
			"UPDATE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV  " +
					"SET 非表示対象 = " +
					"CASE WHEN M_FDB商品情報条件設定_非公開商品.企業CD is not null  " +
					"THEN 1 " +
					"ELSE 0 " +
					"END " +
					"FROM  WM_FDBﾒﾆｭｰ別商品情報対象食材CSV " +
					"INNER JOIN M_FDB商品情報条件設定_非公開商品 ON " +
					"M_FDB商品情報条件設定_非公開商品.業者CD =  " +
					"CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.FDBFLG = 1 then 0 ELSE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.仕入先CD END AND " +
					"WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_FDB商品情報条件設定_非公開商品.企業CD AND " +
					"WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカーコード = M_FDB商品情報条件設定_非公開商品.メーカーコード AND " +
					"WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカープライベートコード = M_FDB商品情報条件設定_非公開商品.メーカープライベートコード AND " +
					"WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.共通商品コード = M_FDB商品情報条件設定_非公開商品.共通商品コード " +
					"INNER JOIN M_店舗 ON " +
					"M_店舗.企業CD = WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD AND " +
					"M_店舗.店舗CD = WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD " +
					"WHERE SESSIONID = ? " +
					"AND 作成日時 = ? " +
					"AND (M_FDB商品情報条件設定_非公開商品.FC区分 = M_店舗.真FC区分 or M_FDB商品情報条件設定_非公開商品.FC区分 = 9)" +
					"";

	/** [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]にカロリー情報を付加する */
	private static final String SQL_UPDATE_WORK_CALORIE = ""
			+ "UPDATE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV SET"
			+ " [ｶﾛﾘｰ] = ROUND(WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.調理使用数量 * ([M_ｶﾛﾘｰ].[ｶﾛﾘｰ] / [M_ｶﾛﾘｰ].換算係数) * 調理倍率,2)"
			+ ",[ｶﾛﾘｰ未登録ﾌﾗｸﾞ] = CASE WHEN [M_ｶﾛﾘｰ].[ｶﾛﾘｰ] IS NULL THEN 1 ELSE 0 END"
			+ " FROM WM_FDBﾒﾆｭｰ別商品情報対象食材CSV"
			+ " LEFT JOIN [M_企業食材]"
			+ " ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.[企業CD] = M_企業食材.[企業CD]"
			+ " AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.[食材CD] = M_企業食材.[企業食材CD]"
			+ " LEFT JOIN [M_ｶﾛﾘｰ]"
			+ " ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = [M_ｶﾛﾘｰ].企業CD"
			+ " AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.食材CD = [M_ｶﾛﾘｰ].企業食材CD"
			+ " AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業者食材CD = [M_ｶﾛﾘｰ].業者食材CD"
			+ " AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.仕入先CD = [M_ｶﾛﾘｰ].業者CD"
			+ " WHERE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.SESSIONID = ?"
			+ " AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.作成日時 = ?"
			+ " AND M_ｶﾛﾘｰ.企業CD Is Not Null";

	/** [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]の展開数2半製品の[ｶﾛﾘｰ未登録ﾌﾗｸﾞ]更新SQL */
	private static final String SQL_UPDATE_WORK_CALORIE_NO_REGIST_FLAG_2 = ""
			+ "UPDATE [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV] SET"
			+ " [ｶﾛﾘｰ未登録ﾌﾗｸﾞ] = TMP.ｶﾛﾘｰ未登録ﾌﾗｸﾞ"
			+ " FROM "
			+ "(SELECT"
			+ " [SESSIONID]"
			+ ",[作成日時]"
			+ ",[企業CD]"
			+ ",[店舗CD]"
			+ ",[ﾒﾆｭｰCD]"
			+ ",[階層1CD]"
			+ ",[階層2CD]"
			+ ",MAX([ｶﾛﾘｰ未登録ﾌﾗｸﾞ]) AS ｶﾛﾘｰ未登録ﾌﾗｸﾞ"
			+ " FROM [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]"
			+ " WHERE [SESSIONID] = ?"
			+ " AND [作成日時] = ?"
			+ " AND [展開数] = 3"
			+ " GROUP BY"
			+ " [SESSIONID]"
			+ ",[作成日時]"
			+ ",[企業CD]"
			+ ",[店舗CD]"
			+ ",[ﾒﾆｭｰCD]"
			+ ",[階層1CD]"
			+ ",[階層2CD]"
			+ ") AS TMP"
			+ " WHERE [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[SESSIONID] = TMP.[SESSIONID]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[作成日時] = TMP.[作成日時]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[企業CD] = TMP.[企業CD]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[店舗CD] = TMP.[店舗CD]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[ﾒﾆｭｰCD] = TMP.[ﾒﾆｭｰCD]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[展開数] = 2"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[食材CD] = TMP.[階層2CD]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[階層1CD] = TMP.[階層1CD]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[階層2CD] = TMP.[階層2CD]";

	/** [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]の展開数1半製品の[ｶﾛﾘｰ未登録ﾌﾗｸﾞ]更新SQL */
	private static final String SQL_UPDATE_WORK_CALORIE_NO_REGIST_FLAG_1 = ""
			+ "UPDATE [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV] SET"
			+ " [ｶﾛﾘｰ未登録ﾌﾗｸﾞ] = TMP.ｶﾛﾘｰ未登録ﾌﾗｸﾞ"
			+ " FROM "
			+ "(SELECT"
			+ " [SESSIONID]"
			+ ",[作成日時]"
			+ ",[企業CD]"
			+ ",[店舗CD]"
			+ ",[ﾒﾆｭｰCD]"
			+ ",[階層1CD]"
			+ ",MAX([ｶﾛﾘｰ未登録ﾌﾗｸﾞ]) AS ｶﾛﾘｰ未登録ﾌﾗｸﾞ"
			+ " FROM [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]"
			+ " WHERE [SESSIONID] = ?"
			+ " AND [作成日時] = ?"
			+ " AND [展開数] = 2"
			+ " GROUP BY"
			+ " [SESSIONID]"
			+ ",[作成日時]"
			+ ",[企業CD]"
			+ ",[店舗CD]"
			+ ",[ﾒﾆｭｰCD]"
			+ ",[階層1CD]"
			+ ") AS TMP"
			+ " WHERE [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[SESSIONID] = TMP.[SESSIONID]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[作成日時] = TMP.[作成日時]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[企業CD] = TMP.[企業CD]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[店舗CD] = TMP.[店舗CD]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[ﾒﾆｭｰCD] = TMP.[ﾒﾆｭｰCD]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[展開数] = 1"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[食材CD] = TMP.[階層1CD]"
			+ " AND [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV].[階層1CD] = TMP.[階層1CD]";

	/** ワークテーブル上の食材データを削除するSQL */
	private static final String SQL_DELETE_WORK_FOOD_DATA =
			"DELETE" +
					"  FROM WM_FDBﾒﾆｭｰ別商品情報対象食材CSV" +
					" WHERE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.SESSIONID = ?" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.作成日時 = ?" +
					"";

	/** 表示メニューに含まれない食材データを削除するSQL */
	private static final String SQL_DELETE_NOT_DISPLAY_FOOD_DATA =
			"DELETE" +
					"  FROM WM_FDBﾒﾆｭｰ別商品情報対象食材CSV" +
					" WHERE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.SESSIONID = ?" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.作成日時 = ?" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD NOT IN " +
					"";

	/** WM_FDMﾒﾆｭｰ別商品情報対象食材より表示対象のメニューコードを取得するSQL */
	private static final String SQL_SELECT_DISPLAY_MENU_LIST =
			"SELECT DISTINCT" +
					"       WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD" +
					"     , CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業店区分 = 0 " +
					"            THEN CASE WHEN ISNULL(M_ﾒﾆｭｰ.新予約日,9999/99/99) <= ? THEN M_ﾒﾆｭｰ.新ﾒﾆｭｰ名称 ELSE M_ﾒﾆｭｰ.ﾒﾆｭｰ名称 END" +
					"            ELSE CASE WHEN ISNULL(M_店舗ﾒﾆｭｰ.新予約日,9999/99/99) <= ? THEN M_店舗ﾒﾆｭｰ.新ﾒﾆｭｰ名称 ELSE M_店舗ﾒﾆｭｰ.ﾒﾆｭｰ名称 END" +
					"        END ﾒﾆｭｰ名称" +
					"  FROM WM_FDBﾒﾆｭｰ別商品情報対象食材CSV" +
					"  LEFT JOIN" +
					"       M_ﾒﾆｭｰ " +
					"    ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_ﾒﾆｭｰ.企業CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業態CD = M_ﾒﾆｭｰ.業態CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD = M_ﾒﾆｭｰ.ﾒﾆｭｰCD " +
					"  LEFT JOIN" +
					"       M_店舗ﾒﾆｭｰ " +
					"    ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_店舗ﾒﾆｭｰ.企業CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD = M_店舗ﾒﾆｭｰ.店舗CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD = M_店舗ﾒﾆｭｰ.ﾒﾆｭｰCD " +
					"  LEFT JOIN" +
					"       M_FDB商品情報_商品基本他" +
					"    ON CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.FDBFLG = 0" +
					"            THEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.仕入先CD" +
					"            ELSE 0" +
					"        END = M_FDB商品情報_商品基本他.業者CD" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカーコード = M_FDB商品情報_商品基本他.メーカーコード" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカープライベートコード = M_FDB商品情報_商品基本他.メーカープライベートコード" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.共通商品コード = M_FDB商品情報_商品基本他.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_ｱﾚﾙｹﾞﾝ他" +
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.業者CD" +
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_品質詳細" +
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_品質詳細.業者CD" +
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_品質詳細.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_品質詳細.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_品質詳細.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_品質詳細2" +
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_品質詳細2.業者CD" +
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_品質詳細2.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_品質詳細2.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_品質詳細2.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_表示1" +
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_表示1.業者CD" +
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_表示1.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_表示1.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_表示1.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_表示2" +
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_表示2.業者CD" +
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_表示2.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_表示2.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_表示2.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_商品基本他_企業" +
					"    ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_FDB商品情報_商品基本他_企業.企業CD" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカーコード = M_FDB商品情報_商品基本他_企業.メーカーコード" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカープライベートコード = M_FDB商品情報_商品基本他_企業.メーカープライベートコード" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.共通商品コード = M_FDB商品情報_商品基本他_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_品質詳細_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_品質詳細_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_品質詳細_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_品質詳細_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_品質詳細_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_品質詳細2_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_品質詳細2_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_品質詳細2_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_品質詳細2_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_品質詳細2_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_表示1_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_表示1_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_表示1_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_表示1_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_表示1_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_表示2_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_表示2_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_表示2_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_表示2_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_表示2_企業.共通商品コード" +
					" WHERE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.SESSIONID = ?" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.作成日時 = ?" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.半製品区分 Is Not Null" +
					SQL_REPLACE_WHERE_PRODUT_NAME +
					SQL_REPLACE_WHERE_MAKER_NAME +
					SQL_REPLACE_WHERE_JICFS_CATEGORY +
					SQL_REPLACE_WHERE_ALLERGEN +
					SQL_REPLACE_WHERE_ALLERGENCONTAMI +
					SQL_REPLACE_WHERE_COUNTRY +
					SQL_REPLACE_WHERE_SOURCE +
					SQL_REPLACE_WHERE_SOURCE_COUNTRY +
					SQL_REPLACE_WHERE_GENE_KBN +
					"";

	/** WM_FDMﾒﾆｭｰ別商品情報対象食材より表示対象外のメニューコードを取得するSQL */
	private static final String SQL_SELECT_NOT_DISPLAY_MENU_LIST =
			"SELECT DISTINCT" +
					"       WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD" +
					"     , CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業店区分 = 0 " +
					"            THEN CASE WHEN ISNULL(M_ﾒﾆｭｰ.新予約日,9999/99/99) <= ? THEN M_ﾒﾆｭｰ.新ﾒﾆｭｰ名称 ELSE M_ﾒﾆｭｰ.ﾒﾆｭｰ名称 END" +
					"            ELSE CASE WHEN ISNULL(M_店舗ﾒﾆｭｰ.新予約日,9999/99/99) <= ? THEN M_店舗ﾒﾆｭｰ.新ﾒﾆｭｰ名称 ELSE M_店舗ﾒﾆｭｰ.ﾒﾆｭｰ名称 END" +
					"        END ﾒﾆｭｰ名称" +
					"  FROM WM_FDBﾒﾆｭｰ別商品情報対象食材CSV" +
					"  LEFT JOIN" +
					"       M_ﾒﾆｭｰ " +
					"    ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_ﾒﾆｭｰ.企業CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業態CD = M_ﾒﾆｭｰ.業態CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD = M_ﾒﾆｭｰ.ﾒﾆｭｰCD " +
					"  LEFT JOIN" +
					"       M_店舗ﾒﾆｭｰ " +
					"    ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_店舗ﾒﾆｭｰ.企業CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD = M_店舗ﾒﾆｭｰ.店舗CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD = M_店舗ﾒﾆｭｰ.ﾒﾆｭｰCD " +
					"  LEFT JOIN" +
					"       M_FDB商品情報_商品基本他" +
					"    ON CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.FDBFLG = 0" +
					"            THEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.仕入先CD" +
					"            ELSE 0" +
					"        END = M_FDB商品情報_商品基本他.業者CD" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカーコード = M_FDB商品情報_商品基本他.メーカーコード" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカープライベートコード = M_FDB商品情報_商品基本他.メーカープライベートコード" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.共通商品コード = M_FDB商品情報_商品基本他.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_ｱﾚﾙｹﾞﾝ他" +
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.業者CD" +
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_品質詳細" +
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_品質詳細.業者CD" +
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_品質詳細.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_品質詳細.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_品質詳細.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_品質詳細2" +
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_品質詳細2.業者CD" +
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_品質詳細2.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_品質詳細2.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_品質詳細2.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_表示1" +
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_表示1.業者CD" +
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_表示1.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_表示1.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_表示1.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_表示2" +
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_表示2.業者CD" +
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_表示2.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_表示2.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_表示2.共通商品コード" +
					// _企業ﾃｰﾌﾞﾙの結合を追加
					"  LEFT JOIN" +
					"       M_FDB商品情報_商品基本他_企業" +
					"    ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_FDB商品情報_商品基本他_企業.企業CD" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカーコード = M_FDB商品情報_商品基本他_企業.メーカーコード" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカープライベートコード = M_FDB商品情報_商品基本他_企業.メーカープライベートコード" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.共通商品コード = M_FDB商品情報_商品基本他_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_品質詳細_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_品質詳細_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_品質詳細_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_品質詳細_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_品質詳細_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_品質詳細2_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_品質詳細2_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_品質詳細2_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_品質詳細2_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_品質詳細2_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_表示1_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_表示1_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_表示1_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_表示1_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_表示1_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_表示2_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_表示2_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_表示2_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_表示2_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_表示2_企業.共通商品コード" +
					" WHERE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.SESSIONID = ?" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.作成日時 = ?" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.半製品区分 Is Not Null" +
					"   AND (" +
					SQL_REPLACE_WHERE_ALLERGEN +
					SQL_REPLACE_WHERE_COUNTRY +
					SQL_REPLACE_WHERE_SOURCE_COUNTRY +
					SQL_REPLACE_WHERE_ALLERGENCONTAMI +
					"       )" +
					"";

	/** WM_FDMﾒﾆｭｰ別商品情報検索条件より情報を取得するSQL */
	private static final String SQL_SELECT_FOOD_DATA_SEARCH_PARAM =
			"SELECT 検索条件区分" +
					"     , 入力値" +
					"  FROM WM_FDBﾒﾆｭｰ別商品情報検索条件" +
					" WHERE SESSIONID = ?" +
					"   AND 作成日時 = ?" +
					"";
	/** 商品名称条件のWhere文 */
	private static final String SQL_WHERE_PRODUCT_NAME =
			" (	 CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"        M_FDB商品情報_商品基本他.メーカー正式商品名 " +
					"    ELSE " +
					"        M_FDB商品情報_商品基本他_企業.メーカー正式商品名 " +
					"    END " +
					"    LIKE ? " +
					"  OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"		M_FDB商品情報_商品基本他.[メーカー正式商品名（カナ）] " +
					"    ELSE " +
					"		M_FDB商品情報_商品基本他_企業.[メーカー正式商品名（カナ）] " +
					"    END " +
					"    LIKE ? " +
					"  OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"		M_FDB商品情報_商品基本他.[商品名・長] " +
					"    ELSE " +
					"		M_FDB商品情報_商品基本他_企業.[商品名・長] " +
					"    END " +
					"    LIKE ? " +
					"  OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"		M_FDB商品情報_商品基本他.[商品カナ名・長] " +
					"    ELSE " +
					"		M_FDB商品情報_商品基本他_企業.[商品カナ名・長] " +
					"    END " +
					"    LIKE ? " +
					"    )" +
					"";

	/** メーカー名称のWhere文 */
	private static final String SQL_WHERE_MAKER_NAME =
			" CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					" 	M_FDB商品情報_商品基本他.[メーカー名（正式メーカー名）] " +
					" ELSE " +
					" 	M_FDB商品情報_商品基本他_企業.[メーカー名（正式メーカー名）] " +
					" END " +
					" LIKE ? " +
					"";

	/** JICFSカテゴリーのWhere文 */
	private static final String SQL_WHERE_JICFS_CATEGORY =
			" CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					" 	M_FDB商品情報_商品基本他.[ＪＩＣＦＳコード（標準分類）] " +
					" ELSE " +
					" 	M_FDB商品情報_商品基本他_企業.[ＪＩＣＦＳコード（標準分類）] " +
					" END " +
					" LIKE ? " +
					"";

	/** アレルゲンコンタミのWhere文 */
	private static final String SQL_WHERE_ALLERGENCONTAMI =
			" CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"M_FDB商品情報_品質詳細.製造工場のアレルゲンコンタミ注意喚起 " +
					" ELSE " +
					"M_FDB商品情報_品質詳細_企業.製造工場のアレルゲンコンタミ注意喚起 " +
					" END " +
					" Like '%" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "%'" +
					"";

	/** アレルゲンコンタミのWhere文(含まない) */
	private static final String SQL_WHERE_ALLERGENCONTAMI_NON =
			" CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材.企業登録フラグ = 0 THEN " +
					"M_FDB商品情報_品質詳細.製造工場のアレルゲンコンタミ注意喚起 " +
					" ELSE " +
					"M_FDB商品情報_品質詳細_企業.製造工場のアレルゲンコンタミ注意喚起 " +
					" END " +
					" NOT Like '%" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "%'" +
					"";

	/** アレルゲンのWhere文 */
	private static final String SQL_WHERE_ALLERGEN =
			" CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					" 	M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					" ELSE " +
					" 	M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					" END " +
					" = ? " +
					"";

	/** アレルゲンのWhere文(含まない) */
	private static final String SQL_WHERE_ALLERGEN_NON =
			" (   CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					" 	  	M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					" 	  ELSE " +
					" 	  	M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					"     END " +
					"     <> ? " +
					"  OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"     	M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					"     ELSE " +
					"       M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					"     END " +
					"     = '' " +
					"  OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"     	M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					"     ELSE " +
					"       M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					"     END " +
					"     IS NULL) " +
					"";

	/** アレルゲンのWhere文(未入力) */
	private static final String SQL_WHERE_ALLERGEN_NOINPUT =
			" (   CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					" 	  	M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					" 	  ELSE " +
					" 	  	M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					"     END " +
					"     = '' " +
					"  OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"     	M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					"     ELSE " +
					"       M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					"     END " +
					"     = '0' " +
					"  OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"     	M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					"     ELSE " +
					"       M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.[アレルギー物質：" + SQL_REPLACE_COLUMN_NAME_ALLERGEN + "] " +
					"     END " +
					"     IS NULL) " +
					"";

	/** 原産国検索のWhere文 */
	private static final String SQL_WHERE_COUNTRY_SEARCH =
			" CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					" 	M_FDB商品情報_表示1.原産国ｺｰﾄﾞ  " +
					" ELSE " +
					" 	M_FDB商品情報_表示1_企業.原産国ｺｰﾄﾞ  " +
					" END " +
					" = ? " +
					"";

	/** 原産国検索のWhere文 */
	private static final String SQL_WHERE_COUNTRY_SEARCH_NON =
			" (   CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					" 	  	M_FDB商品情報_表示1.原産国ｺｰﾄﾞ " +
					" 	  ELSE " +
					" 	  	M_FDB商品情報_表示1_企業.原産国ｺｰﾄﾞ " +
					"     END " +
					"      = ? " +
					" AND CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"     	M_FDB商品情報_表示1.原産国ｺｰﾄﾞ " +
					"     ELSE " +
					"       M_FDB商品情報_表示1_企業.原産国ｺｰﾄﾞ " +
					"     END " +
					"     <> '' " +
					" AND CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"     	M_FDB商品情報_表示1.原産国ｺｰﾄﾞ " +
					"     ELSE " +
					"       M_FDB商品情報_表示1_企業.原産国ｺｰﾄﾞ " +
					"     END " +
					"      IS NOT NULL) " +
					"";

	/** 原産国検索のWhere文(未入力) */
	private static final String SQL_WHERE_COUNTRY_SEARCH_NOINPUT =
			" ( CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					" 	  M_FDB商品情報_表示1.原産国ｺｰﾄﾞ  " +
					"   ELSE " +
					" 	  M_FDB商品情報_表示1_企業.原産国ｺｰﾄﾞ  " +
					"   END " +
					"   = '' " +
					" OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					" 	  M_FDB商品情報_表示1.原産国ｺｰﾄﾞ  " +
					"   ELSE " +
					" 	  M_FDB商品情報_表示1_企業.原産国ｺｰﾄﾞ  " +
					"   END " +
					"   IS NULL )" +
					"";

	/** 原産国入力のWhere文 */
	private static final String SQL_WHERE_COUNTRY_INPUT =
			" 	 CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					" 	 	M_FDB商品情報_表示1.原産国  " +
					" 	 ELSE " +
					" 		M_FDB商品情報_表示1_企業.原産国 " +
					" 	 END " +
					" 	 LIKE ? " +
					" OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"	 	M_FDB商品情報_表示1.原産国ｺｰﾄﾞ  " +
					" 	 ELSE " +
					" 		M_FDB商品情報_表示1_企業.原産国ｺｰﾄﾞ  " +
					" 	 END " +
					"    IN (SELECT 国ｺｰﾄﾞ" +
					"        FROM M_FDB原材料産地検索" +
					"        WHERE 検索ｷｰﾜｰﾄﾞ LIKE ?)" +
					" OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"	 	M_FDB商品情報_表示1.原産国ｺｰﾄﾞ  " +
					" 	 ELSE " +
					" 		M_FDB商品情報_表示1_企業.原産国ｺｰﾄﾞ  " +
					" 	 END " +
					" 	 IN (SELECT M_FDBマスタコードリスト.コード値" +
					"        FROM M_FDBマスタコードリスト" +
					"        INNER JOIN" +
					"        	M_FDBマスタ項目名管理" +
					"           	ON  M_FDBマスタコードリスト.ﾏｽﾀ識別CD = M_FDBマスタ項目名管理.ﾏｽﾀ識別CD" +
					"               AND M_FDBマスタコードリスト.項目連番  = M_FDBマスタ項目名管理.項目連番" +
					"               WHERE M_FDBマスタ項目名管理.項目名 = '原産国コード'" +
					"               AND M_FDBマスタコードリスト.コード名称 LIKE ?)" +
					"";

	/** 原産国入力のWhere文(検索ｷｰﾜｰﾄﾞ) */
	private static final String SQL_WHERE_COUNTRY_INPUT_WORD =
			" OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"    	M_FDB商品情報_表示1.原産国 " +
					"    ELSE " +
					"    	M_FDB商品情報_表示1_企業.原産国 " +
					"    END " +
					"    LIKE ? " +
					"";

	/** 原材料のWhere文 */
	private static final String SQL_WHERE_SOURCE =
			"    CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"    	M_FDB商品情報_品質詳細.[原材料（個別）] " +
					"    ELSE " +
					"    	M_FDB商品情報_品質詳細_企業.[原材料（個別）] " +
					"    END " +
					"    LIKE ? " +
					"";

	/** 原材料原産地のWhere文 */
	private static final String SQL_WHERE_SOURCE_COUNTRY =
			"    CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"    	M_FDB商品情報_表示2.産地表示対象原材料の産地 " +
					"    ELSE " +
					"    	M_FDB商品情報_表示2_企業.産地表示対象原材料の産地 " +
					"    END " +
					"    LIKE ? " +
					"";

	/** 原材料原産地のWhere文(検索ｷｰﾜｰﾄﾞ) */
	private static final String SQL_WHERE_SOURCE_COUNTRY_WORD =
			" OR CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"    	M_FDB商品情報_表示2.産地表示対象原材料の産地 " +
					"    ELSE " +
					"    	M_FDB商品情報_表示2_企業.産地表示対象原材料の産地 " +
					"    END " +
					"    LIKE ? " +
					"";

	/** 主原料の遺伝子組み換え区分のWhere文 */
	private static final String SQL_WHERE_GENE_KBN =
			"  CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 THEN " +
					"  M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.主原料の遺伝子組み換え区分 " +
					"  ELSE " +
					"  M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.主原料の遺伝子組み換え区分 " +
					"  END " +
					"  = ? " +
					"";

	/** 主原料の遺伝子組み換え区分のWhere文(未入力) */
	private static final String SQL_WHERE_GENE_KBN_NOINPUT =
			" (   M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.主原料の遺伝子組み換え区分 = '' " +
					"  OR M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.主原料の遺伝子組み換え区分 IS NULL) ";

	/** 検索キーワードリストを取得するSQL */
	private static final String SQL_SELECT_WHERE_SEARCH_WORD_LIST =
			"SELECT 検索ｷｰﾜｰﾄﾞ" +
					"  FROM M_FDB原材料産地検索" +
					" WHERE 国ｺｰﾄﾞ IN (SELECT 国ｺｰﾄﾞ" +
					"                    FROM M_FDB原材料産地検索" +
					"                   WHERE 検索ｷｰﾜｰﾄﾞ LIKE ?)" +
					"";

	/** [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]の登録件数を取得するSQL */
	private static final String SQL_SELECT_FOOD_DATA_COUNT =
			"SELECT WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD" +
					"     , M_企業.企業名称" +
					"     , WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD" +
					"     , M_店舗.店舗名称" +
					"     , COUNT(*) AS 件数" +
					"  FROM WM_FDBﾒﾆｭｰ別商品情報対象食材CSV " +
					"  LEFT JOIN" +
					"       M_企業" +
					"    ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_企業.企業CD" +
					"  LEFT JOIN" +
					"       M_店舗" +
					"    ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_店舗.企業CD" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD = M_店舗.店舗CD" +
					" WHERE SESSIONID = ? " +
					"   AND 作成日時  = ? " +
					" GROUP BY " +
					"       WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD" +
					"     , M_企業.企業名称" +
					"     , WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD" +
					"     , M_店舗.店舗名称" +
					"";

	/** FDB食材情報を取得するSQL */
	private static final String SQL_SELECT_FDB_FOOD_INFO =
			"(SELECT WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.*"
					+
					"     , M_企業食材.企業食材CD"
					+
					"     , M_企業食材.企業食材名称"
					+
					"     , M_FDB商品情報_商品基本他.*"
					+
					"     , M_FDB商品情報_価格他.*"
					+
					"     , M_FDB商品情報_品質一般.*"
					+
					"     , M_FDB商品情報_品質詳細.*"
					+
					"     , M_FDB商品情報_品質詳細2.*"
					+
					"     , M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.*"
					+
					"     , M_FDB商品情報_計算用栄養成分.*"
					+
					"     , M_FDB商品情報_表示用栄養成分.*"
					+
					"     , M_FDB商品情報_表示1.*"
					+
					"     , M_FDB商品情報_表示2.*"
					+
					"     , CASE WHEN (    ISNULL(M_FDBASPIT使用期間.ASPIT使用開始日, '0000/00/00') <= CONVERT(CHAR,GETDATE(),111)"
					+
					"                         AND ISNULL(M_FDBASPIT使用期間.ASPIT使用終了日, '9999/99/99') >= CONVERT(CHAR,DATEADD(year, -1, GETDATE()),111))"
					+
					"            THEN 1"
					+
					"            ELSE 0"
					+
					"        END ASPIT使用期間フラグ"
					+
					"     , M_企業.企業名称 "
					+
					"     , M_業態.業態名称 "
					+
					"     , M_店舗.店舗名称 "
					+
					"     , M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ.ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ部門.ﾒﾆｭｰ部門名称 is null then M_ﾒﾆｭｰ部門.ﾒﾆｭｰ部門名称 ELSE M_店舗ﾒﾆｭｰ部門.ﾒﾆｭｰ部門名称 END ﾒﾆｭｰ部門名称 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.ﾒﾆｭｰ名称 is null then M_ﾒﾆｭｰ.ﾒﾆｭｰ名称 ELSE M_店舗ﾒﾆｭｰ.ﾒﾆｭｰ名称 END ﾒﾆｭｰ名称 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.予約日 is null then M_ﾒﾆｭｰ.予約日 ELSE M_店舗ﾒﾆｭｰ.予約日 END ﾒﾆｭｰ開始日 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.終了日 is null then M_ﾒﾆｭｰ.終了日 ELSE M_店舗ﾒﾆｭｰ.終了日 END ﾒﾆｭｰ終了日 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.売価 is null then M_ﾒﾆｭｰ.売価 ELSE M_店舗ﾒﾆｭｰ.売価 END 売価 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.原価 is null then M_ﾒﾆｭｰ.原価 ELSE M_店舗ﾒﾆｭｰ.原価 END 原価 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.原価率 is null then M_ﾒﾆｭｰ.原価率 ELSE M_店舗ﾒﾆｭｰ.原価率 END 原価率 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.消費税区分 is null then M_ﾒﾆｭｰ.消費税区分 ELSE M_店舗ﾒﾆｭｰ.消費税区分 END メニュー消費税区分 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新ﾒﾆｭｰ名称 is null then M_ﾒﾆｭｰ.新ﾒﾆｭｰ名称 ELSE M_店舗ﾒﾆｭｰ.新ﾒﾆｭｰ名称 END 新ﾒﾆｭｰ名称 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新予約日 is null then M_ﾒﾆｭｰ.新予約日 ELSE M_店舗ﾒﾆｭｰ.新予約日 END 新ﾒﾆｭｰ開始日 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新売価 is null then M_ﾒﾆｭｰ.新売価 ELSE M_店舗ﾒﾆｭｰ.新売価 END 新売価 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新原価 is null then M_ﾒﾆｭｰ.新原価 ELSE M_店舗ﾒﾆｭｰ.新原価 END 新原価 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新原価率 is null then M_ﾒﾆｭｰ.新原価率 ELSE M_店舗ﾒﾆｭｰ.新原価率 END 新原価率 "
					+
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新消費税区分 is null then M_ﾒﾆｭｰ.新消費税区分 ELSE M_店舗ﾒﾆｭｰ.新消費税区分 END 新消費税区分 "
					+
					"  FROM WM_FDBﾒﾆｭｰ別商品情報対象食材CSV"
					+
					" INNER JOIN"
					+
					"       M_企業食材"
					+
					"    ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_企業食材.企業CD"
					+
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.食材CD = M_企業食材.企業食材CD"
					+
					"  LEFT JOIN"
					+
					"       M_FDB商品情報_商品基本他"
					+
					"    ON CASE WHEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.FDBFLG = 0"
					+
					"            THEN WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.仕入先CD"
					+
					"            ELSE 0"
					+
					"        END = M_FDB商品情報_商品基本他.業者CD"
					+
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカーコード = M_FDB商品情報_商品基本他.メーカーコード"
					+
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカープライベートコード = M_FDB商品情報_商品基本他.メーカープライベートコード"
					+
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.共通商品コード = M_FDB商品情報_商品基本他.共通商品コード"
					+
					"  LEFT JOIN"
					+
					"       M_FDB商品情報_価格他"
					+
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_価格他.業者CD"
					+
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_価格他.メーカーコード"
					+
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_価格他.メーカープライベートコード"
					+
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_価格他.共通商品コード"
					+
					"  LEFT JOIN"
					+
					"       M_FDB商品情報_品質一般"
					+
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_品質一般.業者CD"
					+
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_品質一般.メーカーコード"
					+
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_品質一般.メーカープライベートコード"
					+
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_品質一般.共通商品コード"
					+
					"  LEFT JOIN"
					+
					"       M_FDB商品情報_品質詳細"
					+
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_品質詳細.業者CD"
					+
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_品質詳細.メーカーコード"
					+
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_品質詳細.メーカープライベートコード"
					+
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_品質詳細.共通商品コード"
					+
					"  LEFT JOIN"
					+
					"       M_FDB商品情報_品質詳細2"
					+
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_品質詳細2.業者CD"
					+
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_品質詳細2.メーカーコード"
					+
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_品質詳細2.メーカープライベートコード"
					+
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_品質詳細2.共通商品コード"
					+
					"  LEFT JOIN"
					+
					"       M_FDB商品情報_ｱﾚﾙｹﾞﾝ他"
					+
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.業者CD"
					+
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.メーカーコード"
					+
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.メーカープライベートコード"
					+
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他.共通商品コード"
					+
					"  LEFT JOIN"
					+
					"       M_FDB商品情報_計算用栄養成分"
					+
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_計算用栄養成分.業者CD"
					+
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_計算用栄養成分.メーカーコード"
					+
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_計算用栄養成分.メーカープライベートコード"
					+
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_計算用栄養成分.共通商品コード"
					+
					"  LEFT JOIN"
					+
					"       M_FDB商品情報_表示用栄養成分"
					+
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_表示用栄養成分.業者CD"
					+
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_表示用栄養成分.メーカーコード"
					+
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_表示用栄養成分.メーカープライベートコード"
					+
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_表示用栄養成分.共通商品コード"
					+
					"  LEFT JOIN"
					+
					"       M_FDB商品情報_表示1"
					+
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_表示1.業者CD"
					+
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_表示1.メーカーコード"
					+
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_表示1.メーカープライベートコード"
					+
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_表示1.共通商品コード"
					+
					"  LEFT JOIN"
					+
					"       M_FDB商品情報_表示2"
					+
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDB商品情報_表示2.業者CD"
					+
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDB商品情報_表示2.メーカーコード"
					+
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDB商品情報_表示2.メーカープライベートコード"
					+
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDB商品情報_表示2.共通商品コード"
					+
					"  LEFT JOIN"
					+
					"       M_FDBASPIT使用期間"
					+
					"    ON M_FDB商品情報_商品基本他.業者CD = M_FDBASPIT使用期間.業者CD"
					+
					"   AND M_FDB商品情報_商品基本他.メーカーコード = M_FDBASPIT使用期間.メーカーコード"
					+
					"   AND M_FDB商品情報_商品基本他.メーカープライベートコード = M_FDBASPIT使用期間.メーカープライベートコード"
					+
					"   AND M_FDB商品情報_商品基本他.共通商品コード = M_FDBASPIT使用期間.共通商品コード"
					+
					" LEFT JOIN"
					+
					"		(SELECT 企業CD, 企業名称 FROM M_企業) M_企業 "
					+
					"	ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_企業.企業CD "
					+
					" LEFT JOIN "
					+
					"		(SELECT 企業CD, 店舗CD, 店舗名称 FROM M_店舗) M_店舗  "
					+
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_店舗.企業CD "
					+
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD = M_店舗.店舗CD "
					+
					"LEFT JOIN "
					+
					"		(SELECT 企業CD, 業態CD, 業態名称 FROM M_業態) M_業態 "
					+
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_業態.企業CD "
					+
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業態CD = M_業態.業態CD "
					+
					"LEFT JOIN "
					+
					"		M_ﾒﾆｭｰ  "
					+
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_ﾒﾆｭｰ.企業CD "
					+
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業態CD = M_ﾒﾆｭｰ.業態CD "
					+
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD = M_ﾒﾆｭｰ.ﾒﾆｭｰCD "
					+
					" LEFT JOIN "
					+
					"		M_店舗ﾒﾆｭｰ  "
					+
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_店舗ﾒﾆｭｰ.企業CD "
					+
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD = M_店舗ﾒﾆｭｰ.店舗CD "
					+
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD = M_店舗ﾒﾆｭｰ.ﾒﾆｭｰCD "
					+
					"LEFT JOIN "
					+
					"		(SELECT 企業CD,ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称,ﾒﾆｭｰｸﾞﾙｰﾌﾟCD, 業態CD FROM M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ) M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ "
					+
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ.企業CD "
					+
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業態CD = M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ.業態CD "
					+
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰｸﾞﾙｰﾌﾟCD = M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ.ﾒﾆｭｰｸﾞﾙｰﾌﾟCD "
					+
					" LEFT JOIN "
					+
					"		(SELECT 企業CD, 業態CD,ﾒﾆｭｰ部門名称,ﾒﾆｭｰ部門CD FROM M_ﾒﾆｭｰ部門) M_ﾒﾆｭｰ部門 "
					+
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_ﾒﾆｭｰ部門.企業CD "
					+
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業態CD = M_ﾒﾆｭｰ部門.業態CD "
					+
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰ部門CD = M_ﾒﾆｭｰ部門.ﾒﾆｭｰ部門CD "
					+
					"LEFT JOIN "
					+
					"		(SELECT 企業CD, 店舗CD,ﾒﾆｭｰ部門名称,ﾒﾆｭｰ部門CD FROM M_店舗ﾒﾆｭｰ部門) M_店舗ﾒﾆｭｰ部門 "
					+
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_店舗ﾒﾆｭｰ部門.企業CD "
					+
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD = M_店舗ﾒﾆｭｰ部門.店舗CD "
					+
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰ部門CD = M_店舗ﾒﾆｭｰ部門.ﾒﾆｭｰ部門CD "
					+
					" WHERE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.SESSIONID = ? "
					+
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.作成日時 = ? "
					+
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 0 "
					+
					// --- UNION ---
					" )UNION "
					+
					"(SELECT WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.*"
					+
					"     , M_企業食材.企業食材CD"
					+
					"     , M_企業食材.企業食材名称"
					+
					"     , M_FDB商品情報_商品基本他_企業.*"
					+
					"     , M_FDB商品情報_価格他_企業.*"
					+
					"     , M_FDB商品情報_品質一般_企業.*"
					+
					"     , M_FDB商品情報_品質詳細_企業.*"
					+
					"     , M_FDB商品情報_品質詳細2_企業.*"
					+
					"     , M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.*"
					+
					"     , M_FDB商品情報_計算用栄養成分_企業.*"
					+
					"     , M_FDB商品情報_表示用栄養成分_企業.*"
					+
					"     , M_FDB商品情報_表示1_企業.*"
					+
					"     , M_FDB商品情報_表示2_企業.*"
					+
					"     , CASE WHEN (    ISNULL(M_FDBASPIT使用期間_企業.ASPIT使用開始日, '0000/00/00') <= CONVERT(CHAR,GETDATE(),111)"
					+
					"                         AND ISNULL(M_FDBASPIT使用期間_企業.ASPIT使用終了日, '9999/99/99') >= CONVERT(CHAR,DATEADD(year, -1, GETDATE()),111))"
					+
					"            THEN 1" +
					"            ELSE 0" +
					"        END ASPIT使用期間フラグ" +
					"     , M_企業.企業名称 " +
					"     , M_業態.業態名称 " +
					"     , M_店舗.店舗名称 " +
					"     , M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ.ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ部門.ﾒﾆｭｰ部門名称 is null then M_ﾒﾆｭｰ部門.ﾒﾆｭｰ部門名称 ELSE M_店舗ﾒﾆｭｰ部門.ﾒﾆｭｰ部門名称 END ﾒﾆｭｰ部門名称 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.ﾒﾆｭｰ名称 is null then M_ﾒﾆｭｰ.ﾒﾆｭｰ名称 ELSE M_店舗ﾒﾆｭｰ.ﾒﾆｭｰ名称 END ﾒﾆｭｰ名称 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.予約日 is null then M_ﾒﾆｭｰ.予約日 ELSE M_店舗ﾒﾆｭｰ.予約日 END ﾒﾆｭｰ開始日 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.終了日 is null then M_ﾒﾆｭｰ.終了日 ELSE M_店舗ﾒﾆｭｰ.終了日 END ﾒﾆｭｰ終了日 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.売価 is null then M_ﾒﾆｭｰ.売価 ELSE M_店舗ﾒﾆｭｰ.売価 END 売価 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.原価 is null then M_ﾒﾆｭｰ.原価 ELSE M_店舗ﾒﾆｭｰ.原価 END 原価 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.原価率 is null then M_ﾒﾆｭｰ.原価率 ELSE M_店舗ﾒﾆｭｰ.原価率 END 原価率 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.消費税区分 is null then M_ﾒﾆｭｰ.消費税区分 ELSE M_店舗ﾒﾆｭｰ.消費税区分 END 消費税区分 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新ﾒﾆｭｰ名称 is null then M_ﾒﾆｭｰ.新ﾒﾆｭｰ名称 ELSE M_店舗ﾒﾆｭｰ.新ﾒﾆｭｰ名称 END 新ﾒﾆｭｰ名称 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新予約日 is null then M_ﾒﾆｭｰ.新予約日 ELSE M_店舗ﾒﾆｭｰ.新予約日 END 新ﾒﾆｭｰ開始日 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新売価 is null then M_ﾒﾆｭｰ.新売価 ELSE M_店舗ﾒﾆｭｰ.新売価 END 新売価 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新原価 is null then M_ﾒﾆｭｰ.新原価 ELSE M_店舗ﾒﾆｭｰ.新原価 END 新原価 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新原価率 is null then M_ﾒﾆｭｰ.新原価率 ELSE M_店舗ﾒﾆｭｰ.新原価率 END 新原価率 " +
					"     , CASE WHEN M_店舗ﾒﾆｭｰ.新消費税区分 is null then M_ﾒﾆｭｰ.新消費税区分 ELSE M_店舗ﾒﾆｭｰ.新消費税区分 END 新消費税区分 " +
					"  FROM WM_FDBﾒﾆｭｰ別商品情報対象食材CSV" +
					" INNER JOIN" +
					"       M_企業食材" +
					"    ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_企業食材.企業CD" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.食材CD = M_企業食材.企業食材CD" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_商品基本他_企業" +
					"    ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD= M_FDB商品情報_商品基本他_企業.企業CD" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカーコード = M_FDB商品情報_商品基本他_企業.メーカーコード" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.メーカープライベートコード = M_FDB商品情報_商品基本他_企業.メーカープライベートコード" +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.共通商品コード = M_FDB商品情報_商品基本他_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_価格他_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_価格他_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_価格他_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_価格他_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_価格他_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_品質一般_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_品質一般_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_品質一般_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_品質一般_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_品質一般_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_品質詳細_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_品質詳細_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_品質詳細_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_品質詳細_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_品質詳細_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_品質詳細2_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_品質詳細2_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_品質詳細2_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_品質詳細2_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_品質詳細2_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_ｱﾚﾙｹﾞﾝ他_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_計算用栄養成分_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_計算用栄養成分_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_計算用栄養成分_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_計算用栄養成分_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_計算用栄養成分_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_表示用栄養成分_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_表示用栄養成分_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_表示用栄養成分_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_表示用栄養成分_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_表示用栄養成分_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_表示1_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_表示1_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_表示1_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_表示1_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_表示1_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDB商品情報_表示2_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDB商品情報_表示2_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDB商品情報_表示2_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDB商品情報_表示2_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDB商品情報_表示2_企業.共通商品コード" +
					"  LEFT JOIN" +
					"       M_FDBASPIT使用期間_企業" +
					"    ON M_FDB商品情報_商品基本他_企業.企業CD = M_FDBASPIT使用期間_企業.企業CD" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカーコード = M_FDBASPIT使用期間_企業.メーカーコード" +
					"   AND M_FDB商品情報_商品基本他_企業.メーカープライベートコード = M_FDBASPIT使用期間_企業.メーカープライベートコード" +
					"   AND M_FDB商品情報_商品基本他_企業.共通商品コード = M_FDBASPIT使用期間_企業.共通商品コード" +
					" LEFT JOIN" +
					"		(SELECT 企業CD, 企業名称 FROM M_企業) M_企業 " +
					"	ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_企業.企業CD " +
					" LEFT JOIN " +
					"		(SELECT 企業CD, 店舗CD, 店舗名称 FROM M_店舗) M_店舗  " +
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_店舗.企業CD " +
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD = M_店舗.店舗CD " +
					"LEFT JOIN " +
					"		(SELECT 企業CD, 業態CD, 業態名称 FROM M_業態) M_業態 " +
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_業態.企業CD " +
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業態CD = M_業態.業態CD " +
					"LEFT JOIN " +
					"		M_ﾒﾆｭｰ  " +
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_ﾒﾆｭｰ.企業CD " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業態CD = M_ﾒﾆｭｰ.業態CD " +
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD = M_ﾒﾆｭｰ.ﾒﾆｭｰCD " +
					" LEFT JOIN " +
					"		M_店舗ﾒﾆｭｰ  " +
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_店舗ﾒﾆｭｰ.企業CD " +
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD = M_店舗ﾒﾆｭｰ.店舗CD " +
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD = M_店舗ﾒﾆｭｰ.ﾒﾆｭｰCD " +
					"LEFT JOIN " +
					"		(SELECT 企業CD,ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称,ﾒﾆｭｰｸﾞﾙｰﾌﾟCD, 業態CD FROM M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ) M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ " +
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ.企業CD " +
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業態CD = M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ.業態CD " +
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰｸﾞﾙｰﾌﾟCD = M_ﾒﾆｭｰｸﾞﾙｰﾌﾟ.ﾒﾆｭｰｸﾞﾙｰﾌﾟCD " +
					" LEFT JOIN " +
					"		(SELECT 企業CD, 業態CD,ﾒﾆｭｰ部門名称,ﾒﾆｭｰ部門CD FROM M_ﾒﾆｭｰ部門) M_ﾒﾆｭｰ部門 " +
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_ﾒﾆｭｰ部門.企業CD " +
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.業態CD = M_ﾒﾆｭｰ部門.業態CD " +
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰ部門CD = M_ﾒﾆｭｰ部門.ﾒﾆｭｰ部門CD " +
					"LEFT JOIN " +
					"		(SELECT 企業CD, 店舗CD,ﾒﾆｭｰ部門名称,ﾒﾆｭｰ部門CD FROM M_店舗ﾒﾆｭｰ部門) M_店舗ﾒﾆｭｰ部門 " +
					"	 ON WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD = M_店舗ﾒﾆｭｰ部門.企業CD " +
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD = M_店舗ﾒﾆｭｰ部門.店舗CD " +
					"	AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰ部門CD = M_店舗ﾒﾆｭｰ部門.ﾒﾆｭｰ部門CD " +
					" WHERE WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.SESSIONID = ? " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.作成日時 = ? " +
					"   AND WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業登録フラグ = 1 )" +
					" ORDER BY" +
					"       WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.企業CD" +
					"     , WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.店舗CD" +
					"     , WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.ﾒﾆｭｰCD" +
					"     , WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.階層1CD" +
					"     , WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.階層2CD" +
					"     , WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.展開数" +
					"     , WM_FDBﾒﾆｭｰ別商品情報対象食材CSV.食材CD" +
					"";

	/** M_ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄより情報を取得するSQL */
	private static final String SQL_SELECT_FILE_TEMPLATE =
			"SELECT " +
					" ﾌｧｲﾙ名称  " +
					"FROM " +
					" M_FDBﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄ " +
					"WHERE" +
					" ﾌｧｲﾙ区分 = 1 " +
					"AND" +
					" ﾃﾝﾌﾟﾚｰﾄID = ? ";

	/**
	 * メニュー別商品情報検索条件を取得する
	 *
	 * @param menuArg
	 * @return MenuCommodityProductInfoSearchParameter
	 */
	public MenuCommodityCSVProductInfoSearchParameter selectProductInfoSearchParameter(MenuCommodityCSVArguments menuArg) {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		MenuCommodityCSVProductInfoSearchParameter menuSearchParam = new MenuCommodityCSVProductInfoSearchParameter();
		PreparedStatement stmt = null;
		ResultSet rs = null;
		int parameterIndex = 1;
		try {
			WrapedPreparedStatement wrapedStmt;
			// 商品名称の検索条件入力値を取得
			stmt = this.conn.prepareStatement(SQL_SELECT_FOOD_DATA_SEARCH_PARAM);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_FOOD_DATA_SEARCH_PARAM);
			wrapedStmt.setString(parameterIndex++, menuArg.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuArg.getCreateDate()); // 作成日時
			// イベントログ
			BaseLogging.debuglog("メニュー別商品情報検索条件を取得【SQL】%s", wrapedStmt.getSqlString());
			// SQL発行
			rs = stmt.executeQuery();
			// 取得データを検索情報保持オブジェクトにセット
			while (rs.next()) {
				menuSearchParam.setData(rs);
			}
			// 検索情報を返却
			return menuSearchParam;

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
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
	 * 検索キーワードリストを取得する。
	 *
	 * @param menuCommodityArguments
	 * @param inputString
	 * @return 検索結果
	 */
	public List<String> selectSearchKeywordList(MenuCommodityCSVArguments menuCommodityArguments, String inputString) {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		List<String> searchWordList = new ArrayList<String>();
		PreparedStatement stmt = null;
		ResultSet rs = null;
		int parameterIndex = 1;
		try {
			// SQL作成
			WrapedPreparedStatement wrapedStmt;
			stmt = this.conn.prepareStatement(SQL_SELECT_WHERE_SEARCH_WORD_LIST);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_WHERE_SEARCH_WORD_LIST);
			wrapedStmt.setString(parameterIndex++, "%" + inputString + "%");
			// イベントログ出力
			BaseLogging.debuglog("検索キーワードリストを取得【SQL】%s", wrapedStmt.getSqlString());
			// SQL発行
			rs = stmt.executeQuery();
			while (rs.next()) {
				searchWordList.add(rs.getString("検索ｷｰﾜｰﾄﾞ"));
			}
			// リストを返却
			return searchWordList;

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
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
	 * 表示対象のメニューコードリストを取得する。
	 *
	 * @param menuArg
	 * @param menuInfoSearchParam
	 * @return 検索結果
	 */
	public Map<String, String> selectDisplayMenuMap(MenuCommodityCSVArguments menuArg, MenuCommodityCSVProductInfoSearchParameter menuInfoSearchParam) {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		ResultSet rs = null;
		String strSql = "";
		int parameterIndex = 1;
		try {
			WrapedPreparedStatement wrapedStmt;
			// ◆◆◆SQL作成（商品情報検索条件が設定されている項目はWhere文を追加）
			strSql = SQL_SELECT_DISPLAY_MENU_LIST;
			// ●商品名称
			if (UtilityCompare.isEmpty(menuInfoSearchParam.getProductName()) == false) {
				strSql = strSql.replace(SQL_REPLACE_WHERE_PRODUT_NAME, " AND " + SQL_WHERE_PRODUCT_NAME);
			} else {
				strSql = strSql.replace(SQL_REPLACE_WHERE_PRODUT_NAME, "");
			}
			// ●メーカー名称
			final List<String> makerNameList = menuInfoSearchParam.getMakerNameList();
			if (UtilityCompare.isEmpty(makerNameList) == false) {
				StringBuilder sb = new StringBuilder();
				sb.append(" AND (");
				for (int i = 0; i < makerNameList.size(); i++) {
					// 複数指定時、条件をORで連結する
					if (i != 0) {
						sb.append(" OR ");
					}
					sb.append(SQL_WHERE_MAKER_NAME);
				}
				sb.append(")");
				strSql = strSql.replace(SQL_REPLACE_WHERE_MAKER_NAME, sb.toString());
			} else {
				strSql = strSql.replace(SQL_REPLACE_WHERE_MAKER_NAME, "");
			}
			// ●JICFSカテゴリ
			final List<String> jicfsCategoryList = menuInfoSearchParam.getJicfsCategoryList();
			if (UtilityCompare.isEmpty(jicfsCategoryList) == false) {
				StringBuilder sb = new StringBuilder();
				sb.append(" AND (");
				for (int i = 0; i < jicfsCategoryList.size(); i++) {
					// 複数指定時、条件をORで連結する
					if (i != 0) {
						sb.append(" OR ");
					}
					sb.append(SQL_WHERE_JICFS_CATEGORY);
				}
				sb.append(")");
				strSql = strSql.replace(SQL_REPLACE_WHERE_JICFS_CATEGORY, sb.toString());
			} else {
				strSql = strSql.replace(SQL_REPLACE_WHERE_JICFS_CATEGORY, "");
			}
			// ●アレルゲン
			final String allergenSearch = menuInfoSearchParam.getAllergenSearch();
			final List<String> allergenCheckList = menuInfoSearchParam.getAllergenCheckList();
			if ((allergenSearch.equals(MenuCommodityProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_ALL) == false)
					&& (UtilityCompare.isEmpty(allergenCheckList) == false)) {
				// 『全て』選択ではないかつ、アレルゲン項目のチェックが1つ以上ある場合
				StringBuilder sb = new StringBuilder();
				if (menuInfoSearchParam.isChkAllergenContami() == true) {
					sb.append(" AND ((");
				} else {
					sb.append(" AND (");
				}
				for (int i = 0; i < allergenCheckList.size(); i++) {
					// 複数指定時、条件を連結する
					if (i != 0) {
						if (allergenSearch.equals(MenuCommodityProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_NOT_CONTAIN) == false) {
							sb.append(" OR ");
						}else {
							//含まないの場合
							sb.append(" AND ");
						}
					}

					// 条件対象の列名を設定する
					switch (allergenSearch) {
					case MenuCommodityProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_CONTAIN:
						//『含む』選択の場合
						sb.append(SQL_WHERE_ALLERGEN.replace(SQL_REPLACE_COLUMN_NAME_ALLERGEN, allergenCheckList.get(i).trim()));
						break;
					case MenuCommodityProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_NOINPUT:
						// 『未入力』選択の場合
						sb.append(SQL_WHERE_ALLERGEN_NOINPUT.replace(SQL_REPLACE_COLUMN_NAME_ALLERGEN, allergenCheckList.get(i).trim()));
						break;
					case MenuCommodityProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_NOT_CONTAIN:
						// 『含まない』選択の場合
						sb.append(SQL_WHERE_ALLERGEN.replace(SQL_REPLACE_COLUMN_NAME_ALLERGEN, allergenCheckList.get(i).trim()));
						break;
					}
				}
				sb.append(")");
				strSql = strSql.replace(SQL_REPLACE_WHERE_ALLERGEN, sb.toString());
			} else {
				strSql = strSql.replace(SQL_REPLACE_WHERE_ALLERGEN, "");
			}

			// ●ｱﾚﾙｹﾞﾝｺﾝﾀﾐ
			// チェックﾘｽﾄがあり、かつｱﾚﾙｹﾞﾝｺﾝﾀﾐﾁｪｯｸが付いている場合に実施
			if (UtilityCompare.isEmpty(allergenCheckList) == false && menuInfoSearchParam.isChkAllergenContami() == true) {
				// ｱﾚﾙｹﾞﾝｺﾝﾀﾐ～にﾁｪｯｸがある場合、ｱﾚﾙｹﾞﾝｺﾝﾀﾐを検索条件に追加
				StringBuilder sb = new StringBuilder();
				if ((allergenSearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_CONTAIN) == true)||
				    (allergenSearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_NOT_CONTAIN) == true)){
					sb.append(" OR (");
				} else {
					sb.append(" AND (");
				}
				for (int i = 0; i < allergenCheckList.size(); i++) {
					if (i != 0) {
						sb.append(" OR ");
					}
					sb.append(SQL_WHERE_ALLERGENCONTAMI.replace(SQL_REPLACE_COLUMN_NAME_ALLERGEN, allergenCheckList.get(i).trim()));
				}

				if ((allergenSearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_ALL) == false)
						&& (UtilityCompare.isEmpty(allergenCheckList) == false)) {
					sb.append("))");
				} else {
					sb.append(")");
				}
				strSql = strSql.replace(SQL_REPLACE_WHERE_ALLERGENCONTAMI, sb.toString());
			} else {
				strSql = strSql.replace(SQL_REPLACE_WHERE_ALLERGENCONTAMI, "");
			}

			// ●原産国検索
			final String countrySearch = menuInfoSearchParam.getCountrySearch();
			final String countryInput = menuInfoSearchParam.getCountryInput();
			List<String> countrySearchWordList = null; // 検索キーワードリスト(原産国)
			if (menuInfoSearchParam.isCountryIsContain() == true) {
				// 検索条件が『含む』の場合
				if ((countrySearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_ALL) == true)
						&& (UtilityCompare.isEmpty(countryInput) == true)) {
					// ○原産国検索が未選択かつ、未入力の場合
					strSql = strSql.replace(SQL_REPLACE_WHERE_COUNTRY, "");

				} else if ((countrySearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_ALL) == true)
						&& (UtilityCompare.isEmpty(countryInput) == false)) {
					// ○原産国検索が未選択かつ、入力がある場合
					StringBuilder sb = new StringBuilder();
					sb.append(" AND (");
					sb.append(SQL_WHERE_COUNTRY_INPUT);
					// 検索キーワードリストを取得し、ある場合取得分検索条件に追加
					countrySearchWordList = selectSearchKeywordList(menuArg, countryInput);
					for (int i = 0; i < countrySearchWordList.size(); i++) {
						sb.append(SQL_WHERE_COUNTRY_INPUT_WORD);
					}
					sb.append(" ) ");
					strSql = strSql.replace(SQL_REPLACE_WHERE_COUNTRY, sb.toString());

				} else if ((countrySearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_ALL) == false)
						&& (UtilityCompare.isEmpty(countryInput) == true)) {
					// ○原産国検索が選択されているかつ、未入力の場合
					if (countrySearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_NOINPUT) == false) {
						// 国指定
						strSql = strSql.replace(SQL_REPLACE_WHERE_COUNTRY, " AND " + SQL_WHERE_COUNTRY_SEARCH);
					} else {
						// 未入力
						strSql = strSql.replace(SQL_REPLACE_WHERE_COUNTRY, " AND " + SQL_WHERE_COUNTRY_SEARCH_NOINPUT);
					}

				} else if ((countrySearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_ALL) == false)
						&& (UtilityCompare.isEmpty(countryInput) == false)) {
					// ○原産国検索が選択されているかつ、入力がある場合
					StringBuilder sb = new StringBuilder();
					sb.append(" AND ((");
					// 含む条件の場合
					sb.append(SQL_WHERE_COUNTRY_INPUT);
					// 検索キーワードリストを取得し、ある場合取得分検索条件に追加
					countrySearchWordList = selectSearchKeywordList(menuArg, countryInput);
					for (int i = 0; i < countrySearchWordList.size(); i++) {
						sb.append(SQL_WHERE_COUNTRY_INPUT_WORD);
					}
					sb.append(" ) OR (");
					if (countrySearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_NOINPUT) == false) {
						// 国指定
						sb.append(SQL_WHERE_COUNTRY_SEARCH);
					} else {
						// 未入力
						sb.append(SQL_WHERE_COUNTRY_SEARCH_NOINPUT);
					}
					sb.append("))");
					strSql = strSql.replace(SQL_REPLACE_WHERE_COUNTRY, sb.toString());
				}
			} else {
				strSql = strSql.replace(SQL_REPLACE_WHERE_COUNTRY, "");
			}
			// ●原材料
			final List<String> sourceList = menuInfoSearchParam.getSourceList();
			final String sourceConnect = menuInfoSearchParam.getSourceConnect();
			if (UtilityCompare.isEmpty(sourceList) == false) {
				StringBuilder sb = new StringBuilder();
				sb.append(" AND (");
				for (int i = 0; i < sourceList.size(); i++) {
					// 複数指定時、指定条件で連結する
					if (i != 0) {
						if (sourceConnect.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_CON_TYPE_AND)) {
							sb.append(" AND ");
						} else {
							sb.append(" OR ");
						}
					}
					sb.append(SQL_WHERE_SOURCE);
				}
				sb.append(")");
				strSql = strSql.replace(SQL_REPLACE_WHERE_SOURCE, sb.toString());
			} else {
				strSql = strSql.replace(SQL_REPLACE_WHERE_SOURCE, "");
			}
			// ●原材料原産地
			final List<String> sourceCountryList = menuInfoSearchParam.getSourceCountryList();
			final String sourceCountryConnect = menuInfoSearchParam.getSourceCountryConnect();
			Map<String, List<String>> sourceCountrySearchWordMap = new HashMap<String, List<String>>(); // 検索キーワードマップ(原材料原産地)
			if ((UtilityCompare.isEmpty(sourceCountryList) == false)
					&& (sourceCountryConnect.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_SOURCE_COUNTRY_SEARCH_KBN_NOT_IN) == false)) {

				StringBuilder sb = new StringBuilder();
				sb.append(" AND (");
				for (int i = 0; i < sourceCountryList.size(); i++) {
					String param = sourceCountryList.get(i);
					// 複数指定時、指定条件で連結する
					if (i != 0) {
						if (sourceCountryConnect.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_CON_TYPE_AND)) {
							sb.append(" AND ");
						} else {
							sb.append(" OR ");
						}
					}
					sb.append(" ( ");
					sb.append(SQL_WHERE_SOURCE_COUNTRY);
					// 原材料原産地の検索キーワードリストを取得し、取得件数分の条件文を追加
					sourceCountrySearchWordMap.put(param, selectSearchKeywordList(menuArg, param));
					for (int j = 0; j < sourceCountrySearchWordMap.get(param).size(); j++) {
						sb.append(SQL_WHERE_SOURCE_COUNTRY_WORD);
					}
					sb.append(")");
				}
				sb.append(")");
				strSql = strSql.replace(SQL_REPLACE_WHERE_SOURCE_COUNTRY, sb.toString());
			} else {
				strSql = strSql.replace(SQL_REPLACE_WHERE_SOURCE_COUNTRY, "");
			}
			// ●主原料の遺伝子組替区分
			final String geneKbn = menuInfoSearchParam.getGeneKbn();
			if (geneKbn.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_GENE_KBN_ALL) == false) {
				if (geneKbn.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_GENE_KBN_NOINPUT) == false) {
					// 指定
					strSql = strSql.replace(SQL_REPLACE_WHERE_GENE_KBN, " AND " + SQL_WHERE_GENE_KBN);
				} else {
					// 未入力
					strSql = strSql.replace(SQL_REPLACE_WHERE_GENE_KBN, " AND " + SQL_WHERE_GENE_KBN_NOINPUT);
				}
			} else {
				// 全て
				strSql = strSql.replace(SQL_REPLACE_WHERE_GENE_KBN, "");
			}

			stmt = this.conn.prepareStatement(strSql);
			wrapedStmt = new WrapedPreparedStatement(stmt, strSql);
			// ◆◆◆SQLにパラメータセット
			wrapedStmt.setString(parameterIndex++, menuArg.getBaseDate()); // 基準日
			wrapedStmt.setString(parameterIndex++, menuArg.getBaseDate()); // 基準日
			wrapedStmt.setString(parameterIndex++, menuArg.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuArg.getCreateDate()); // 作成日時
			// ●商品名称検索条件
			if (UtilityCompare.isEmpty(menuInfoSearchParam.getProductName()) == false) {
				wrapedStmt.setString(parameterIndex++, "%" + menuInfoSearchParam.getProductName().trim() + "%");
				wrapedStmt.setString(parameterIndex++, "%" + menuInfoSearchParam.getProductName().trim() + "%");
				wrapedStmt.setString(parameterIndex++, "%" + menuInfoSearchParam.getProductName().trim() + "%");
				wrapedStmt.setString(parameterIndex++, "%" + menuInfoSearchParam.getProductName().trim() + "%");
			}
			// ●メーカー名称
			if (UtilityCompare.isEmpty(makerNameList) == false) {
				for (String makerName : makerNameList) {
					wrapedStmt.setString(parameterIndex++, "%" + makerName.trim() + "%");
				}
			}
			// ●JICFSカテゴリ
			if (UtilityCompare.isEmpty(jicfsCategoryList) == false) {
				for (String jifsCtgry : jicfsCategoryList) {
					wrapedStmt.setString(parameterIndex++, jifsCtgry + "%");
				}
			}
			// ●アレルゲン
			if ((allergenSearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_ALL) == false)
			 && (allergenSearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_NOINPUT) == false)
			 && (UtilityCompare.isEmpty(allergenCheckList) == false)) {
				// 『全て』、『未入力』選択ではないかつ、一つ以上チェック有の場合パラメータをセット
				for (int i = 0; i < allergenCheckList.size(); i++) {
					wrapedStmt.setString(parameterIndex++, allergenSearch);
				}
			}
			// ●原産国検索
			if (menuInfoSearchParam.isCountryIsContain() == true) {
				// ○検索
				if ((countrySearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_ALL) == false)
						&& (countrySearch.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_NOINPUT) == false)) {
					// 全て、未入力以外の場合パラメータをセット
					wrapedStmt.setString(parameterIndex++, countrySearch);
				}
				// ○入力
				if (UtilityCompare.isEmpty(countryInput) == false) {
					wrapedStmt.setString(parameterIndex++, "%" + countryInput.trim() + "%");
					wrapedStmt.setString(parameterIndex++, "%" + countryInput.trim() + "%");
					wrapedStmt.setString(parameterIndex++, "%" + countryInput.trim() + "%");
					for (String param : countrySearchWordList) {
						wrapedStmt.setString(parameterIndex++, "%" + param + "%");
					}
				}
			}
			// ●原材料
			if (UtilityCompare.isEmpty(sourceList) == false) {
				for (String param : sourceList) {
					wrapedStmt.setString(parameterIndex++, "%" + param.trim() + "%");
				}
			}
			// ●原材料原産地
			if ((UtilityCompare.isEmpty(sourceCountryList) == false)
					&& (sourceCountryConnect.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_SOURCE_COUNTRY_SEARCH_KBN_NOT_IN) == false)) {
				for (String param : sourceCountryList) {
					wrapedStmt.setString(parameterIndex++, "%" + param.trim() + "%");
					for (String param2 : sourceCountrySearchWordMap.get(param)) {
						wrapedStmt.setString(parameterIndex++, "%" + param2.trim() + "%");
					}
				}
			}
			// ●主原料の遺伝子組替区分
			if ((geneKbn.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_GENE_KBN_ALL) == false)
					&& (geneKbn.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_GENE_KBN_NOINPUT) == false)) {
				// 全て、未入力以外の場合パラメータをセット
				wrapedStmt.setString(parameterIndex++, geneKbn);
			}

			// イベントログ出力
			BaseLogging.debuglog("表示対象メニューリスト取得【SQL】%s", wrapedStmt.getSqlString());
			// SQL発行
			rs = stmt.executeQuery();
			Map<String, String> menuMap = new HashMap<String, String>();
			while (rs.next()) {
				menuMap.put(rs.getString("ﾒﾆｭｰCD"), rs.getString("ﾒﾆｭｰ名称"));
			}
			// リストを返却
			return menuMap;

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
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
	 * 表示対象ではないメニューコードリストを取得する。
	 *
	 * @param menuArg
	 * @param menuInfoSearchParam
	 * @return 検索結果
	 */
	public Map<String, String> selectNotDisplayMenuMap(MenuCommodityCSVArguments menuArg,
			MenuCommodityCSVProductInfoSearchParameter menuInfoSearchParam) {
		boolean autoConnect = false;
		boolean isNarrowed = false;

		Map<String, List<String>> sourceCountrySearchWordMap = new HashMap<String, List<String>>();

		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		ResultSet rs = null;
		// 検索キーワードリスト(原産国)
		List<String> countrySearchWordList = null;

		String strSql = "";
		int parameterIndex = 1;
		try {
			WrapedPreparedStatement wrapedStmt;
			// ◆◆◆SQL作成（商品情報検索条件が設定されている項目はWhere文を追加）
			strSql = SQL_SELECT_NOT_DISPLAY_MENU_LIST;
			// ●アレルゲン
			if ((menuInfoSearchParam.getAllergenSearch().equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_NOT_CONTAIN) == true)
					&& (UtilityCompare.isEmpty(menuInfoSearchParam.getAllergenCheckList()) == false)) {

				StringBuilder sb = new StringBuilder();
				sb.append(" (");
				isNarrowed = true;
				for (int i = 0; i < menuInfoSearchParam.getAllergenCheckList().size(); i++) {
					// 複数指定時、条件を連結する
					if (i != 0) {
						sb.append(" AND ");
					}
					// 条件対象の列名を設定する
					sb.append(SQL_WHERE_ALLERGEN_NON.replace(SQL_REPLACE_COLUMN_NAME_ALLERGEN, menuInfoSearchParam
							.getAllergenCheckList().get(i).trim()));
				}
				sb.append(" ) ");

				//アレルゲンコンタミ注意喚起のチェックボックスが付いている場合
				if (menuInfoSearchParam.isChkAllergenContami() ==true) {
					// ●アレルゲンコンタミの検索条件作成
					if (isNarrowed == true) {
						sb.append(" OR ( ");
					} else {
						sb.append(" ( ");
					}
					for (int i = 0; i < menuInfoSearchParam.getAllergenCheckList().size(); i++) {
						// 複数指定時、条件を連結する
						if (i != 0) {
							sb.append(" AND ");
						}
						// 条件対象の列名を設定する
						sb.append(SQL_WHERE_ALLERGENCONTAMI_NON.replace(SQL_REPLACE_COLUMN_NAME_ALLERGEN, menuInfoSearchParam
								.getAllergenCheckList().get(i).trim()));
					}
					sb.append(" ) ");
					strSql = strSql.replace(SQL_REPLACE_WHERE_ALLERGEN, "");
					strSql = strSql.replace(SQL_REPLACE_WHERE_ALLERGENCONTAMI, sb.toString());
				}else {
					strSql = strSql.replace(SQL_REPLACE_WHERE_ALLERGEN, sb.toString());
					strSql = strSql.replace(SQL_REPLACE_WHERE_ALLERGENCONTAMI, "");
				}
			} else {
				//『含まない』以外の場合
				strSql = strSql.replace(SQL_REPLACE_WHERE_ALLERGEN, "");
				strSql = strSql.replace(SQL_REPLACE_WHERE_ALLERGENCONTAMI, "");
			}
			// ●原産国検索
			if (menuInfoSearchParam.isCountryIsContain() == false) {
				// 含まない条件の場合のみ実行
				if ((menuInfoSearchParam.getCountrySearch().equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_ALL) == true)
						&& (UtilityCompare.isEmpty(menuInfoSearchParam.getCountryInput()) == true)) {
					// ○原産国検索が未選択かつ、未入力の場合
					strSql = strSql.replace(SQL_REPLACE_WHERE_COUNTRY, "");

				} else if ((menuInfoSearchParam.getCountrySearch().equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_ALL) == true)
						&& (UtilityCompare.isEmpty(menuInfoSearchParam.getCountryInput()) == false)) {
					// ○原産国検索が未選択かつ、入力がある場合
					StringBuilder sb = new StringBuilder();
					;
					if (isNarrowed == true) {
						sb.append(" OR ( ");
					} else {
						sb.append(" ( ");
					}
					isNarrowed = true;
					sb.append(SQL_WHERE_COUNTRY_INPUT);
					// 検索キーワードリストを取得し、ある場合取得分検索条件に追加
					countrySearchWordList = selectSearchKeywordList(menuArg, menuInfoSearchParam.getCountryInput());
					for (int i = 0; i < countrySearchWordList.size(); i++) {
						sb.append(SQL_WHERE_COUNTRY_INPUT_WORD);
					}
					sb.append(" ) ");
					strSql = strSql.replace(SQL_REPLACE_WHERE_COUNTRY, sb.toString());

				} else if ((menuInfoSearchParam.getCountrySearch().equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_ALL) == false)
						&& (UtilityCompare.isEmpty(menuInfoSearchParam.getCountryInput()) == true)) {
					// ○原産国検索が選択されているかつ、未入力の場合
					StringBuilder sb = new StringBuilder();
					;
					if (isNarrowed == true) {
						sb.append(" OR ( ");
					} else {
						sb.append(" ( ");
					}
					isNarrowed = true;
					if (menuInfoSearchParam.getCountrySearch().equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_NOINPUT) == false) {
						// 国指定
						sb.append(SQL_WHERE_COUNTRY_SEARCH_NON);
					} else {
						// 未入力
						sb.append(SQL_WHERE_COUNTRY_SEARCH_NOINPUT);
					}
					sb.append(" ) ");
					strSql = strSql.replace(SQL_REPLACE_WHERE_COUNTRY, sb.toString());

				} else if ((menuInfoSearchParam.getCountrySearch().equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_ALL) == false)
						&& (UtilityCompare.isEmpty(menuInfoSearchParam.getCountryInput()) == false)) {
					// ○原産国検索が選択されているかつ、入力がある場合
					StringBuilder sb = new StringBuilder();
					;
					if (isNarrowed == true) {
						sb.append(" OR (( ");
					} else {
						sb.append(" (( ");
					}
					isNarrowed = true;
					sb.append(SQL_WHERE_COUNTRY_INPUT);
					// 検索キーワードリストを取得し、ある場合取得分検索条件に追加
					countrySearchWordList = selectSearchKeywordList(menuArg, menuInfoSearchParam.getCountryInput());
					for (int i = 0; i < countrySearchWordList.size(); i++) {
						sb.append(SQL_WHERE_COUNTRY_INPUT_WORD);
					}
					sb.append(" ) OR (");
					if (menuInfoSearchParam.getCountrySearch().equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_NOINPUT) == false) {
						// 国指定
						sb.append(SQL_WHERE_COUNTRY_SEARCH_NON);
					} else {
						// 未入力
						sb.append(SQL_WHERE_COUNTRY_SEARCH_NOINPUT);
					}
					sb.append("))");
					strSql = strSql.replace(SQL_REPLACE_WHERE_COUNTRY, sb.toString());
				}
			} else {
				strSql = strSql.replace(SQL_REPLACE_WHERE_COUNTRY, "");
			}

			// ●原材料原産地 ("含まない"選択時のみ実行)
			if (menuInfoSearchParam.getSourceCountryConnect().equals(
					MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_SOURCE_COUNTRY_SEARCH_KBN_NOT_IN) == true) {
				if (UtilityCompare.isEmpty(menuInfoSearchParam.getSourceCountryList()) == true) {
					// 入力なし
					strSql = strSql.replace(SQL_REPLACE_WHERE_SOURCE_COUNTRY, "");
				} else {
					// 　入力あり
					StringBuilder sb = new StringBuilder();
					;
					if (isNarrowed == true) {
						sb.append(" OR ( ");
					} else {
						sb.append(" ( ");
					}
					isNarrowed = true;
					// 入力値を条件で連結
					for (int i = 0; i < menuInfoSearchParam.getSourceCountryList().size(); i++) {
						String param = menuInfoSearchParam.getSourceCountryList().get(i);
						// 複数指定時、指定条件で連結する
						if (i != 0) {
							sb.append(" OR ");
						}
						sb.append(" ( ");
						sb.append(SQL_WHERE_SOURCE_COUNTRY);
						// 原材料原産地の検索キーワードリストを取得し、取得件数分の条件文を追加
						sourceCountrySearchWordMap.put(param, selectSearchKeywordList(menuArg, param));
						for (int j = 0; j < sourceCountrySearchWordMap.get(param).size(); j++) {
							sb.append(SQL_WHERE_SOURCE_COUNTRY_WORD);
						}
						sb.append(")");
					}
					sb.append(")");
					strSql = strSql.replace(SQL_REPLACE_WHERE_SOURCE_COUNTRY, sb.toString());
				}
			} else {
				strSql = strSql.replace(SQL_REPLACE_WHERE_SOURCE_COUNTRY, "");
			}

			if (isNarrowed == false) {
				// 絞込みが行われない場合、空のマップを返す
				return new HashMap<String, String>();
			}

			stmt = this.conn.prepareStatement(strSql);
			wrapedStmt = new WrapedPreparedStatement(stmt, strSql);
			// ◆◆◆SQLにパラメータセット
			wrapedStmt.setString(parameterIndex++, menuArg.getBaseDate()); // 基準日
			wrapedStmt.setString(parameterIndex++, menuArg.getBaseDate()); // 基準日
			wrapedStmt.setString(parameterIndex++, menuArg.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuArg.getCreateDate()); // 作成日時
			// ●アレルゲン
			if ((menuInfoSearchParam.getAllergenSearch().equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_ALLERGEN_NOT_CONTAIN) == true)
					&& (UtilityCompare.isEmpty(menuInfoSearchParam.getAllergenCheckList()) == false)) {
				for (int i = 0; i < menuInfoSearchParam.getAllergenCheckList().size(); i++) {
					wrapedStmt.setString(parameterIndex++, menuInfoSearchParam.getAllergenSearch());
				}
			}
			// ●原産国検索
			if (menuInfoSearchParam.isCountryIsContain() == false) {
				// ●原産国(検索)
				if ((menuInfoSearchParam.getCountrySearch().equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_ALL) == false)
						&& (menuInfoSearchParam.getCountrySearch().equals(
								MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_COUNTRY_SEARCH_NOINPUT) == false)) {
					// 全て、未入力以外の場合パラメータをセット
					wrapedStmt.setString(parameterIndex++, menuInfoSearchParam.getCountrySearch());
				}
				// ●原産国(入力)
				if (UtilityCompare.isEmpty(menuInfoSearchParam.getCountryInput()) == false) {
					wrapedStmt.setString(parameterIndex++, "%" + menuInfoSearchParam.getCountryInput().trim() + "%");
					wrapedStmt.setString(parameterIndex++, "%" + menuInfoSearchParam.getCountryInput().trim() + "%");
					wrapedStmt.setString(parameterIndex++, "%" + menuInfoSearchParam.getCountryInput().trim() + "%");
					for (String param : countrySearchWordList) {
						wrapedStmt.setString(parameterIndex++, "%" + param + "%");
					}
				}
			}
			// ●原材料原産地
			if ((UtilityCompare.isEmpty(menuInfoSearchParam.getSourceCountryList()) == false)
					&&
					(menuInfoSearchParam.getSourceCountryConnect()
							.equals(MenuCommodityCSVProductInfoSearchParameter.INPUT_VALUE_SOURCE_COUNTRY_SEARCH_KBN_NOT_IN)) == true) {
				for (String param : menuInfoSearchParam.getSourceCountryList()) {
					wrapedStmt.setString(parameterIndex++, "%" + param.trim() + "%");
					for (String param2 : sourceCountrySearchWordMap.get(param)) {
						wrapedStmt.setString(parameterIndex++, "%" + param2.trim() + "%");
					}
				}
			}
			// イベントログ出力
			BaseLogging.debuglog("表示対象外メニューリスト取得【SQL】%s", wrapedStmt.getSqlString());
			// SQL発行
			rs = stmt.executeQuery();
			Map<String, String> menuMap = new HashMap<String, String>();
			while (rs.next()) {
				menuMap.put(rs.getString("ﾒﾆｭｰCD"), rs.getString("ﾒﾆｭｰ名称"));
			}
			// リストを返却
			return menuMap;

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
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
	 * [WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]の登録件数を取得
	 *
	 * @param menuCommodityArguments
	 * @return 検索結果
	 * @throws DataAccessException
	 */
	public long selectRecipeDataCount(MenuCommodityCSVArguments menuCommodityArguments) throws DataAccessException {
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
			stmt = this.conn.prepareStatement(SQL_SELECT_FOOD_DATA_COUNT);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_FOOD_DATA_COUNT);
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
			// イベントログ
			BaseLogging.debuglog("ﾒﾆｭｰ別商品情報対象食材件数取得【SQL】%s", wrapedStmt.getSqlString());

			// SQL発行
			rs = stmt.executeQuery();
			Long returnNum = 0L;
			while (rs.next()) {
				menuCommodityArguments.setCompanyCD(rs.getLong("企業CD"));
				menuCommodityArguments.setCompanyNM(rs.getString("企業名称"));
				menuCommodityArguments.setStoreCD(rs.getLong("店舗CD"));
				menuCommodityArguments.setStoreNM(rs.getString("店舗名称"));
				returnNum = rs.getLong("件数");
			}
			return returnNum;

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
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
	 * FDB食材データ情報のリストを取得
	 *
	 * @param menuCommodityArguments
	 * @return 検索結果
	 * @throws DataAccessException
	 */
	public List<MenuCommodityCSVFDBData> selectFDBFoodDataList(MenuCommodityCSVArguments menuCommodityArguments) throws DataAccessException {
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
			// SQL文作成
			stmt = this.conn.prepareStatement(SQL_SELECT_FDB_FOOD_INFO);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_FDB_FOOD_INFO);
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時

			// イベントログ
			BaseLogging.debuglog("FDB食材情報取得【SQL】%s", wrapedStmt.getSqlString());
			// SQL発行
			rs = stmt.executeQuery();
			// 返却データ作成
			List<MenuCommodityCSVFDBData> menuCommodityFDBDataList = new ArrayList<MenuCommodityCSVFDBData>();
			while (rs.next()) {
				MenuCommodityCSVFDBData menuCommodityFDBData = new MenuCommodityCSVFDBData(rs);
				menuCommodityFDBData.setFDBInfo(rs);
				menuCommodityFDBDataList.add(menuCommodityFDBData);
			}
			// データを返却
			return menuCommodityFDBDataList;

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
			throw new DataAccessException(e.getMessage(), e);
		} catch (Error e) {
			BaseLogging.errorlog(new Exception("Unknown", e));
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
	 * @param menuArg
	 * @return 検索結果
	 * @throws DataAccessException
	 */
	public String selectFileTemplate(MenuCommodityCSVArguments menuArg) throws DataAccessException {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			WrapedPreparedStatement wrapedStmt;
			// 通常ログイン
			stmt = this.conn.prepareStatement(SQL_SELECT_FILE_TEMPLATE);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_FILE_TEMPLATE);
			wrapedStmt.setString(1, menuArg.getFileTemplateId()); // ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄID
			// イベントログ
			BaseLogging.debuglog("ファイルテンプレート情報取得【SQL】%s", wrapedStmt.getSqlString());
			// SQL発行
			rs = stmt.executeQuery();

			while (rs.next()) {
				return rs.getString(1); // ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄ名称
			}

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
			throw new DataAccessException(e.getMessage(), e);
		} finally {
			close(rs);
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}
		return "なし";
	}

	/**
	 * 展開数最上位のﾚｼﾋﾟ展開食材の登録
	 *
	 * @param menuCommodityArguments 引数情報
	 * @deprecated [TMP_レシピ展開_メニュー]を利用する方向に変更するため廃止
	 */
	@Deprecated
	public void insertRecipeDataDeployTopRank(MenuCommodityCSVArguments menuCommodityArguments) {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		try {
			WrapedPreparedStatement wrapedStmt;
			stmt = this.conn.prepareStatement(SQL_INSERT_FOOD_RECIPE_DATA_DEPLOY_TOP_RANK);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_INSERT_FOOD_RECIPE_DATA_DEPLOY_TOP_RANK);
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
			// イベントログ
			BaseLogging.debuglog("ﾚｼﾋﾟ展開食材の登録(展開数：1)【SQL】%s", wrapedStmt.getSqlString());

			// SQL発行
			stmt.executeUpdate();

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
			throw new DataAccessException(e.getMessage(), e);
		} finally {
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}

	}

	/**
	 * 展開数が2階層目以降のﾚｼﾋﾟ展開食材の登録
	 *
	 * @param menuCommodityArguments 引数情報
	 * @param count ： 展開数
	 * @Deprecated [TMP_レシピ展開_メニュー]を利用する方向に変更するため廃止
	 */
	@Deprecated
	public void insertRecipeDataDeployLowRank(MenuCommodityCSVArguments menuCommodityArguments, int count) {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		try {
			WrapedPreparedStatement wrapedStmt;
			stmt = this.conn.prepareStatement(SQL_INSERT_FOOD_RECIPE_DATA_DEPLOY_LOW_RANK);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_INSERT_FOOD_RECIPE_DATA_DEPLOY_LOW_RANK);
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
			wrapedStmt.setString(parameterIndex++, String.valueOf(count));                  // 展開数
			wrapedStmt.setString(parameterIndex++, String.valueOf(count));                  // 展開数
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
			wrapedStmt.setString(parameterIndex++, String.valueOf(count - 1));                // 前回展開数
			// イベントログ
			BaseLogging.debuglog("ﾚｼﾋﾟ展開食材の登録(展開数：%d)【SQL】%s", count, wrapedStmt.getSqlString());
			// SQL発行
			stmt.executeUpdate();

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
			throw new DataAccessException(e.getMessage(), e);
		} finally {
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}

	}

	/**
	 * [TMP_レシピ展開_メニュー]⇒[WM_FDBﾒﾆｭｰ別商品情報対象食材CSV]の登録処理
	 *
	 * @param menuCommodityArguments 引数情報
	 */
	public void insertWorkTableFromTmpRecipeExpand(MenuCommodityCSVArguments menuCommodityArguments) {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		try {
			WrapedPreparedStatement wrapedStmt;
			stmt = this.conn.prepareStatement(SQL_INSERT_WORK_TABLE_FROM_TMP_RECIPE_EXPAND);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_INSERT_WORK_TABLE_FROM_TMP_RECIPE_EXPAND);
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getBaseDate()); // 基準日
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getBaseDate()); // 基準日
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid()); // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getBaseDate()); // 基準日
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getBaseDate()); // 基準日

			// イベントログ
			BaseLogging.debuglog("ﾚｼﾋﾟ展開食材の登録【SQL】%s", wrapedStmt.getSqlString());
			// SQL発行
			stmt.executeUpdate();

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
			throw new DataAccessException(e.getMessage(), e);
		} finally {
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}

	}

	/**
	 * 取得した企業食材への非公開商品フラグの設定
	 *
	 * @param menuCommodityArguments
	 * @author y.ikematsu
	 */
	public void updateFoodNoOpenFlg(MenuCommodityCSVArguments menuCommodityArguments) {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		try {
			WrapedPreparedStatement wrapedStmt;
			stmt = this.conn.prepareStatement(SQL_UPDATE_FDB_NO_OPEN_FLG);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_UPDATE_FDB_NO_OPEN_FLG);
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時

			// イベントログ
			BaseLogging.debuglog("食材非公開フラグ設定【SQL】%s", wrapedStmt.getSqlString());
			// SQL発行
			stmt.executeUpdate();

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
			throw new DataAccessException(e.getMessage(), e);
		} finally {
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}

	}

	/**
	 * ﾚｼﾋﾟ展開食材を業者食材、FDB食材情報と結びつけて更新の更新
	 *
	 * @param menuCommodityArguments 引数情報
	 * @Deprecated insertWorkTableFromTmpRecipeExpandに統合
	 */
	@Deprecated
	public void updateRecipeDataAssociateFDBData(MenuCommodityCSVArguments menuCommodityArguments) {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		try {
			WrapedPreparedStatement wrapedStmt;
			stmt = this.conn.prepareStatement(SQL_UPDATE_FDB_ITEM_WORK);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_UPDATE_FDB_ITEM_WORK);
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getBaseDate());	// 基準日
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getBaseDate());	// 基準日
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
			// イベントログ
			BaseLogging.debuglog("ﾚｼﾋﾟ展開食材の更新【SQL】%s", wrapedStmt.getSqlString());
			// SQL発行
			stmt.executeUpdate();

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
			throw new DataAccessException(e.getMessage(), e);
		} finally {
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}

	}

	/**
	 * 食材ごとの使用カロリーを登録
	 *
	 * @param menuCommodityArguments
	 */
	public void updateRecipeDataCalorie(MenuCommodityCSVArguments menuCommodityArguments) {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		try {
			try {
				WrapedPreparedStatement wrapedStmt;
				stmt = this.conn.prepareStatement(SQL_UPDATE_WORK_CALORIE);
				wrapedStmt = new WrapedPreparedStatement(stmt, SQL_UPDATE_WORK_CALORIE);
				wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
				wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
				// イベントログ
				BaseLogging.debuglog("使用カロリーの更新【SQL】%s", wrapedStmt.getSqlString());
				// SQL発行
				stmt.executeUpdate();

			} catch (SQLException e) {
				// エラーログ
				BaseLogging.errorlog(e);
				throw new DataAccessException(e.getMessage(), e);
			} finally {
				close(stmt);
			}
			parameterIndex = 1;
			try {
				WrapedPreparedStatement wrapedStmt;
				stmt = this.conn.prepareStatement(SQL_UPDATE_WORK_CALORIE_NO_REGIST_FLAG_2);
				wrapedStmt = new WrapedPreparedStatement(stmt, SQL_UPDATE_WORK_CALORIE_NO_REGIST_FLAG_2);
				wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid()); // SESSIONID
				wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
				// イベントログ
				BaseLogging.debuglog("ｶﾛﾘｰ未登録ﾌﾗｸﾞの更新（展開数2）【SQL】%s", wrapedStmt.getSqlString());
				// SQL発行
				stmt.executeUpdate();

			} catch (SQLException e) {
				// エラーログ
				BaseLogging.errorlog(e);
				throw new DataAccessException(e.getMessage(), e);
			} finally {
				close(stmt);
			}
			parameterIndex = 1;
			try {
				WrapedPreparedStatement wrapedStmt;
				stmt = this.conn.prepareStatement(SQL_UPDATE_WORK_CALORIE_NO_REGIST_FLAG_1);
				wrapedStmt = new WrapedPreparedStatement(stmt, SQL_UPDATE_WORK_CALORIE_NO_REGIST_FLAG_1);
				wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid()); // SESSIONID
				wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
				// イベントログ
				BaseLogging.debuglog("ｶﾛﾘｰ未登録ﾌﾗｸﾞの更新（展開数1）【SQL】%s", wrapedStmt.getSqlString());
				// SQL発行
				stmt.executeUpdate();

			} catch (SQLException e) {
				// エラーログ
				BaseLogging.errorlog(e);
				throw new DataAccessException(e.getMessage(), e);
			} finally {
				close(stmt);
			}
		} finally {
			if (autoConnect) {
				this.close();
			}
		}

	}

	/**
	 * ワークテーブル上の食材データを削除する
	 *
	 * @param menuCommodityArguments
	 */
	public void deleteWorkFoodData(MenuCommodityCSVArguments menuCommodityArguments) {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		try {
			// SQL文の作成
			WrapedPreparedStatement wrapedStmt;
			stmt = this.conn.prepareStatement(SQL_DELETE_WORK_FOOD_DATA);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_DELETE_WORK_FOOD_DATA);
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
			// イベントログ
			BaseLogging.debuglog("ワークテーブル上の食材データを削除【SQL】%s", wrapedStmt.getSqlString());
			// SQL発行
			stmt.executeUpdate();

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
			throw new DataAccessException(e.getMessage(), e);
		} finally {
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}

	}

	/**
	 * 表示対象メニューCDリストに含まれない食材データを削除
	 *
	 * @param menuCommodityArguments
	 * @param menuMap
	 */
	public void deleteNotDisplayFoodData(MenuCommodityCSVArguments menuCommodityArguments, Map<String, String> menuMap) {
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		PreparedStatement stmt = null;
		int parameterIndex = 1;
		try {
			// SQL文の作成
			StringBuffer sb = new StringBuffer();
			sb.append(SQL_DELETE_NOT_DISPLAY_FOOD_DATA);
			sb.append("(");
			for (int i = 0; i < menuMap.size(); i++) {
				if (i != 0) {
					sb.append(",");
				}
				sb.append("?");
			}
			sb.append(")");
			String sql = sb.toString();
			WrapedPreparedStatement wrapedStmt;
			stmt = this.conn.prepareStatement(sql);
			wrapedStmt = new WrapedPreparedStatement(stmt, sql);
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getSessionid());  // SESSIONID
			wrapedStmt.setString(parameterIndex++, menuCommodityArguments.getCreateDate()); // 作成日時
			for (String menuCode : menuMap.keySet()) {
				wrapedStmt.setString(parameterIndex++, menuCode);
			}
			// イベントログ
			BaseLogging.debuglog("表示対象外の食材データを削除【SQL】%s", wrapedStmt.getSqlString());
			// SQL発行
			stmt.executeUpdate();

		} catch (SQLException e) {
			// エラーログ
			BaseLogging.errorlog(e);
			throw new DataAccessException(e.getMessage(), e);
		} finally {
			close(stmt);
			if (autoConnect) {
				this.close();
			}
		}

	}
}
