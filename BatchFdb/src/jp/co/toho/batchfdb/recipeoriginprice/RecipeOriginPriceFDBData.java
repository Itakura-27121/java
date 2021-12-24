/**
 *
 */
package jp.co.toho.batchfdb.recipeoriginprice;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * WM_FDBﾒﾆｭｰ商品情報のデータ保持クラス
 *
 * @author Suzuki
 * @version Rev 21.5.10 No.244 食の安心で規格書のDLができない by tamura
 */
public class RecipeOriginPriceFDBData {

	/** FDB情報 */
	private Map<String, String> fdbInfoMap = new HashMap<String, String>();
	/** 数量フォーマット */
	private static DecimalFormat formatCount = new DecimalFormat("#.###");

	/** 特定食材CD */
	private String displayFoodCd;
	/** 特定食材名 */
	private String displayFoodName;
	/** 数量 */
	private double count;
	/** 単価 */
	private double price;
	/** 商品原価 */
	private double itemCost;
	/** ﾒﾆｭｰ名称 */
	private String menuName;
	/** 開始日 */
	private String startDate;
	/** 終了日 */
	private String endDate;
	/** 売価 */
	private double sellPrice;
	/** 原価 */
	private double cost;
	/** 原価率 */
	private double costPercent;
	/** メーカーCD */
	private String makerCD;
	/** メーカープライベートCD */
	private String makerPrivateCD;
	/** 共通商品CD */
	private String commonProductCD;
	/** 大分類 */
	private int bunrui;
	/** 基本食材CD */
	private String basicFoodCd;
	/** 食材CD */
	private String foodCd;
	/** 半製品ﾌﾗｸﾞ */
	private int halfFlg;
	/** メーカー名 */
	private String makerName;
	/** 単位 */
	private String tani;

	/**
	 * @return the halfFlg
	 */
	public int getHalfFlg() {
		return halfFlg;
	}

	/**
	 * @param halfFlg the halfFlg to set
	 */
	public void setHalfFlg(int halfFlg) {
		this.halfFlg = halfFlg;
	}

	/**
	 * コンストラクタ
	 */
	public RecipeOriginPriceFDBData() {

	}

	/**
	 * FDB情報を保持するResultSetからオブジェクトを作成するコンストラクタ
	 *
	 * @param rs FDB情報を保持するResultSet
	 * @throws SQLException
	 */
	public RecipeOriginPriceFDBData(ResultSet rs) throws SQLException {

		setDisplayFoodCd  (rs.getString("特定食材CD"));
		setDisplayFoodName(rs.getString("特定食材名"));
		setCount          (rs.getDouble("数量"));
		setPrice          (rs.getDouble("単価"));
		setMenuName       (rs.getString("ﾒﾆｭｰ名称"));
		setStartDate      (rs.getString("開始日"));
		setEndDate        (rs.getString("終了日"));
		setSellPrice      (rs.getDouble("売価"));
		setCost           (rs.getDouble("原価"));
		setCostPercent    (rs.getDouble("原価率"));
		setMakerCD        (rs.getString("メーカーコード"));
		setMakerPrivateCD (rs.getString("メーカープライベートコード"));
		setCommonProductCD(rs.getString("共通商品コード"));
		setBunrui		  (rs.getInt("大分類CD"));
		setBasicFoodCd    (rs.getString("基本食材CD"));
		setFoodCd         (rs.getString("食材CD"));
		setHalfFlg        (rs.getInt("半製品ﾌﾗｸﾞ"));
		setMakerName      (rs.getString("メーカー名（正式メーカー名）"));
		setItemCost       (rs.getDouble("商品原価"));
		setTani           (rs.getString("単位"));
	}


	/**
	 * @return FDB情報
	 */
	public Map<String, String> getFdbInfoMap() {
		return fdbInfoMap;
	}

	/**
	 * @param fdbInfoMap セットするFDB情報
	 */
	public void setFdbInfoMap(Map<String, String> fdbInfoMap) {
		this.fdbInfoMap = fdbInfoMap;
	}

	/**
	 * ResultSetからFDB情報をセットする
	 *
	 * @param rs
	 * @param listTblName
	 * @throws SQLException
	 */
	public void setFDBInfo(ResultSet rs, List<String> listTblName) throws SQLException{

//		if (rs.getInt("ASPIT使用期間フラグ") != 1) {
//			// ASPIT使用期間外の場合、FDBデータを取得しない
//			return;
//		}


		// JOIN対象テーブルに項目のあるものだけを取得する
		for (String tblName : listTblName) {
			if(tblName.equals("M_FDB商品情報_商品基本他")){
				/*******************************
				 *         商品基本他
				 *******************************/
				this.fdbInfoMap.put("メーカーコード区分"                                      , rs.getString("メーカーコード区分"));
				this.fdbInfoMap.put("情報提供者ＧＬＮ"                                        , rs.getString("情報提供者ＧＬＮ"));
				this.fdbInfoMap.put("情報受領者ＧＬＮ"                                        , rs.getString("情報受領者ＧＬＮ"));
				this.fdbInfoMap.put("メーカーコード（代表メーカーコード）"                    , rs.getString("メーカーコード（代表メーカーコード）"));
				this.fdbInfoMap.put("ＧＴＩＮ"                                                , rs.getString("ＧＴＩＮ"));
				this.fdbInfoMap.put("次下位層ＧＴＩＮ"                                        , rs.getString("次下位層ＧＴＩＮ"));
				this.fdbInfoMap.put("次下位層アイテム数"                                      , rs.getString("次下位層アイテム数"));
				this.fdbInfoMap.put("最下位層ＧＴＩＮ"                                        , rs.getString("最下位層ＧＴＩＮ"));
				this.fdbInfoMap.put("以前のＧＴＩＮ"                                          , rs.getString("以前のＧＴＩＮ"));
				this.fdbInfoMap.put("ＪＩＣＦＳコード（標準分類）"                            , rs.getString("ＪＩＣＦＳコード（標準分類）"));
				this.fdbInfoMap.put("GPC（グローバル商品分類コード）"                         , rs.getString("GPC（グローバル商品分類コード）"));
				this.fdbInfoMap.put("同一JAN存在数"                                           , rs.getString("同一JAN存在数"));
				this.fdbInfoMap.put("商品コード種別"                                          , rs.getString("商品コード種別"));
				this.fdbInfoMap.put("ソースマーキングの有無"                                  , rs.getString("ソースマーキングの有無"));
				this.fdbInfoMap.put("標準・短縮識別区分"                                      , rs.getString("標準・短縮識別区分"));
				this.fdbInfoMap.put("単品（個装）・集合包装識別区分"                          , rs.getString("単品（個装）・集合包装識別区分"));
				this.fdbInfoMap.put("内訳レコードの有無区分"                                  , rs.getString("内訳レコードの有無区分"));
				this.fdbInfoMap.put("内訳レコード登録完了フラグ"                              , rs.getString("内訳レコード登録完了フラグ"));
				this.fdbInfoMap.put("商品種別識別区分"                                        , rs.getString("商品種別識別区分"));
				this.fdbInfoMap.put("単品（個装）入数"                                        , rs.getString("単品（個装）入数"));
				this.fdbInfoMap.put("内容量"                                                  , rs.getString("内容量"));
				this.fdbInfoMap.put("内容量単位コード"                                        , rs.getString("内容量単位コード"));
				this.fdbInfoMap.put("容器形態コード（内容物容器形態）"                        , rs.getString("容器形態コード（内容物容器形態）"));
				this.fdbInfoMap.put("容器形態コード（外装容器形態）"                          , rs.getString("容器形態コード（外装容器形態）"));
				this.fdbInfoMap.put("保存時温度帯区分"                                        , rs.getString("保存時温度帯区分"));
				this.fdbInfoMap.put("保存時最高温度（℃）（メーカー）"                        , rs.getString("保存時最高温度（℃）（メーカー）"));
				this.fdbInfoMap.put("保存時最低温度（℃）（メーカー）"                        , rs.getString("保存時最低温度（℃）（メーカー）"));
				this.fdbInfoMap.put("賞味・消費区分"                                          , rs.getString("賞味・消費区分"));
				this.fdbInfoMap.put("品質保証期間値"                                          , rs.getString("品質保証期間値"));
				this.fdbInfoMap.put("品質保証期間単位コード"                                  , rs.getString("品質保証期間単位コード"));
				this.fdbInfoMap.put("商品サイズ＜幅＞"                                        , rs.getString("商品サイズ＜幅＞"));
				this.fdbInfoMap.put("商品サイズ＜高さ＞"                                      , rs.getString("商品サイズ＜高さ＞"));
				this.fdbInfoMap.put("商品サイズ＜奥行＞"                                      , rs.getString("商品サイズ＜奥行＞"));
				this.fdbInfoMap.put("商品サイズ単位"                                          , rs.getString("商品サイズ単位"));
				this.fdbInfoMap.put("総重量"                                                  , rs.getString("総重量"));
				this.fdbInfoMap.put("総重量単位コード"                                        , rs.getString("総重量単位コード"));
				this.fdbInfoMap.put("固形量"                                                  , rs.getString("固形量"));
				this.fdbInfoMap.put("固形量単位コード"                                        , rs.getString("固形量単位コード"));
				this.fdbInfoMap.put("容積"                                                    , rs.getString("容積"));
				this.fdbInfoMap.put("商品特徴（フル）"                                        , rs.getString("商品特徴（フル）"));
				this.fdbInfoMap.put("商品特徴（概要）"                                        , rs.getString("商品特徴（概要）"));
				this.fdbInfoMap.put("商品特徴（短）"                                          , rs.getString("商品特徴（短）"));
				this.fdbInfoMap.put("輸入国産区分"                                            , rs.getString("輸入国産区分"));
				this.fdbInfoMap.put("登録内容区分"                                            , rs.getString("登録内容区分"));
				this.fdbInfoMap.put("関連商品区分"                                            , rs.getString("関連商品区分"));
				this.fdbInfoMap.put("関連商品共通商品コード"                                  , rs.getString("関連商品共通商品コード"));
				this.fdbInfoMap.put("関連商品プライベートコード"                              , rs.getString("関連商品プライベートコード"));
				this.fdbInfoMap.put("PB/NB分類コード"                                         , rs.getString("PB/NB分類コード"));
				this.fdbInfoMap.put("販売エリア"                                              , rs.getString("販売エリア"));
				this.fdbInfoMap.put("販売チャンネル"                                          , rs.getString("販売チャンネル"));
				this.fdbInfoMap.put("内訳商品数"                                              , rs.getString("内訳商品数"));
				this.fdbInfoMap.put("内包商品コード（プライベートコード）"                    , rs.getString("内包商品コード（プライベートコード）"));
				this.fdbInfoMap.put("内包商品コード（共通商品コード）"                        , rs.getString("内包商品コード（共通商品コード）"));
				this.fdbInfoMap.put("メーカー出荷単位（商品情報）"                            , rs.getString("メーカー出荷単位（商品情報）"));
				this.fdbInfoMap.put("店頭販売単位フラグ"                                      , rs.getString("店頭販売単位フラグ"));
				this.fdbInfoMap.put("物流単位フラグ"                                          , rs.getString("物流単位フラグ"));
				this.fdbInfoMap.put("決済単位フラグ"                                          , rs.getString("決済単位フラグ"));
				this.fdbInfoMap.put("販売対象国コード"                                        , rs.getString("販売対象国コード"));
				this.fdbInfoMap.put("販売対象地域コード"                                      , rs.getString("販売対象地域コード"));
				this.fdbInfoMap.put("定貫/不定貫フラグ"                                       , rs.getString("定貫/不定貫フラグ"));
				this.fdbInfoMap.put("ＣＦ投入量"                                              , rs.getString("ＣＦ投入量"));
				this.fdbInfoMap.put("取り扱い注意（危険物等）区分"                            , rs.getString("取り扱い注意（危険物等）区分"));
				this.fdbInfoMap.put("基本情報の更新日"                                        , rs.getString("基本情報の更新日"));
				this.fdbInfoMap.put("メーカー発売日"                                          , rs.getString("メーカー発売日"));
				this.fdbInfoMap.put("メーカー終売日"                                          , rs.getString("メーカー終売日"));
				this.fdbInfoMap.put("新規登録日付"                                            , rs.getString("新規登録日付"));
				this.fdbInfoMap.put("最新変更日付"                                            , rs.getString("最新変更日付"));
				this.fdbInfoMap.put("削除日付"                                                , rs.getString("削除日付"));
				this.fdbInfoMap.put("情報公開可能年月日"                                      , rs.getString("情報公開可能年月日"));
				this.fdbInfoMap.put("メーカー名（正式メーカー名）"                            , rs.getString("メーカー名（正式メーカー名）"));
				this.fdbInfoMap.put("メーカー名（正式メーカーカナ名）"                        , rs.getString("メーカー名（正式メーカーカナ名）"));
				this.fdbInfoMap.put("商品名－短縮メーカー名"                                  , rs.getString("商品名－短縮メーカー名"));
				this.fdbInfoMap.put("商品カナ名－短縮メーカー名"                              , rs.getString("商品カナ名－短縮メーカー名"));
				this.fdbInfoMap.put("メーカー正式商品名"                                      , rs.getString("メーカー正式商品名"));
				this.fdbInfoMap.put("メーカー正式商品名（カナ）"                              , rs.getString("メーカー正式商品名（カナ）"));
				this.fdbInfoMap.put("商品名（漢字）"                                          , rs.getString("商品名（漢字）"));
				this.fdbInfoMap.put("商品名・長"                                              , rs.getString("商品名・長"));
				this.fdbInfoMap.put("商品名・短"                                              , rs.getString("商品名・短"));
				this.fdbInfoMap.put("商品カナ名・長"                                          , rs.getString("商品カナ名・長"));
				this.fdbInfoMap.put("商品カナ名・短"                                          , rs.getString("商品カナ名・短"));
				this.fdbInfoMap.put("レシート名"                                              , rs.getString("レシート名"));
				this.fdbInfoMap.put("ブランド名（漢字）"                                      , rs.getString("ブランド名（漢字）"));
				this.fdbInfoMap.put("ブランド名（カナ）"                                      , rs.getString("ブランド名（カナ）"));
				this.fdbInfoMap.put("サブブランド名（漢字）"                                  , rs.getString("サブブランド名（漢字）"));
				this.fdbInfoMap.put("商品グループ"                                            , rs.getString("商品グループ"));
				this.fdbInfoMap.put("変更内容"                                                , rs.getString("変更内容"));
				this.fdbInfoMap.put("IF/DB登録許可区分"                                       , rs.getString("IF/DB登録許可区分"));
				this.fdbInfoMap.put("ﾚｺｰﾄﾞ連番"                                               , rs.getString("ﾚｺｰﾄﾞ連番"));
				this.fdbInfoMap.put("登録・更新・削除区分"                                    , rs.getString("登録・更新・削除区分"));
			}
			else if(tblName.equals("M_FDB商品情報_価格他")){
				/*******************************
				 *         価格他
				 *******************************/
				this.fdbInfoMap.put("ユニット容量"                                            , rs.getString("ユニット容量"));
				this.fdbInfoMap.put("ユニット単位コード"                                      , rs.getString("ユニット単位コード"));
				this.fdbInfoMap.put("消費税区分"                                              , rs.getString("消費税区分"));
				this.fdbInfoMap.put("消費税率"                                                , rs.getString("消費税率"));
				this.fdbInfoMap.put("tax agency code"                                         , rs.getString("tax agency code"));
				this.fdbInfoMap.put("メーカー希望小売価格区分"                                , rs.getString("メーカー希望小売価格区分"));
				this.fdbInfoMap.put("メーカー希望小売価格本体総額区分"                        , rs.getString("メーカー希望小売価格本体総額区分"));
				this.fdbInfoMap.put("メーカー希望小売価格"                                    , rs.getString("メーカー希望小売価格"));
				this.fdbInfoMap.put("新価格"                                                  , rs.getString("新価格"));
				this.fdbInfoMap.put("希望小売価格切替日付"                                    , rs.getString("希望小売価格切替日付"));
				this.fdbInfoMap.put("新価格適用日"                                            , rs.getString("新価格適用日"));
				this.fdbInfoMap.put("空容器保証金単価"                                        , rs.getString("空容器保証金単価"));
				this.fdbInfoMap.put("空容器保証金単価切替日"                                  , rs.getString("空容器保証金単価切替日"));
				this.fdbInfoMap.put("仕切価格"                                                , rs.getString("仕切価格"));
				this.fdbInfoMap.put("二次卸価格"                                              , rs.getString("二次卸価格"));
				this.fdbInfoMap.put("三次卸価格"                                              , rs.getString("三次卸価格"));
				this.fdbInfoMap.put("倉入れ条件"                                              , rs.getString("倉入れ条件"));
				this.fdbInfoMap.put("二次直送条件"                                            , rs.getString("二次直送条件"));
				this.fdbInfoMap.put("三次直送条件"                                            , rs.getString("三次直送条件"));
				this.fdbInfoMap.put("小売直送条件"                                            , rs.getString("小売直送条件"));
				this.fdbInfoMap.put("条件単位"                                                , rs.getString("条件単位"));
				this.fdbInfoMap.put("納価・条件情報の更新日"                                  , rs.getString("納価・条件情報の更新日"));
				this.fdbInfoMap.put("酒類識別区分"                                            , rs.getString("酒類識別区分"));
				this.fdbInfoMap.put("酒類分類"                                                , rs.getString("酒類分類"));
				this.fdbInfoMap.put("単品容量"                                                , rs.getString("単品容量"));
				this.fdbInfoMap.put("アルコール分"                                            , rs.getString("アルコール分"));
				this.fdbInfoMap.put("ワインカラー"                                            , rs.getString("ワインカラー"));
				this.fdbInfoMap.put("ワイン原産地"                                            , rs.getString("ワイン原産地"));
				this.fdbInfoMap.put("ワイン分類"                                              , rs.getString("ワイン分類"));
				this.fdbInfoMap.put("エキス分"                                                , rs.getString("エキス分"));
				this.fdbInfoMap.put("製法品質表示コード"                                      , rs.getString("製法品質表示コード"));
				this.fdbInfoMap.put("製法品質内訳コード"                                      , rs.getString("製法品質内訳コード"));
				this.fdbInfoMap.put("日本酒度"                                                , rs.getString("日本酒度"));
				this.fdbInfoMap.put("酸度"                                                    , rs.getString("酸度"));
				this.fdbInfoMap.put("都道府県コード"                                          , rs.getString("都道府県コード"));
				this.fdbInfoMap.put("酒類味分類"                                              , rs.getString("酒類味分類"));
				this.fdbInfoMap.put("清酒麹米名"                                              , rs.getString("清酒麹米名"));
				this.fdbInfoMap.put("清酒麹米歩合"                                            , rs.getString("清酒麹米歩合"));
				this.fdbInfoMap.put("清酒掛米名"                                              , rs.getString("清酒掛米名"));
				this.fdbInfoMap.put("清酒掛米歩合"                                            , rs.getString("清酒掛米歩合"));
				this.fdbInfoMap.put("清酒濃淡度区分"                                          , rs.getString("清酒濃淡度区分"));
				this.fdbInfoMap.put("洋酒分類"                                                , rs.getString("洋酒分類"));
				this.fdbInfoMap.put("調理方法有無区分"                                        , rs.getString("調理方法有無区分"));
				this.fdbInfoMap.put("揚げる"                                                  , rs.getString("揚げる"));
				this.fdbInfoMap.put("電子レンジ"                                              , rs.getString("電子レンジ"));
				this.fdbInfoMap.put("フライパン"                                              , rs.getString("フライパン"));
				this.fdbInfoMap.put("コンベクションオーブン"                                  , rs.getString("コンベクションオーブン"));
				this.fdbInfoMap.put("湯煎"                                                    , rs.getString("湯煎"));
				this.fdbInfoMap.put("蒸す"                                                    , rs.getString("蒸す"));
				this.fdbInfoMap.put("煮る"                                                    , rs.getString("煮る"));
				this.fdbInfoMap.put("オーブントースター"                                      , rs.getString("オーブントースター"));
				this.fdbInfoMap.put("自然解凍"                                                , rs.getString("自然解凍"));
				this.fdbInfoMap.put("流水解凍"                                                , rs.getString("流水解凍"));
				this.fdbInfoMap.put("冷蔵庫解凍"                                              , rs.getString("冷蔵庫解凍"));
				this.fdbInfoMap.put("希釈"                                                    , rs.getString("希釈"));
			}
			else if(tblName.equals("M_FDB商品情報_品質一般")){
				/*******************************
				 *         品質一般
				 *******************************/
				this.fdbInfoMap.put("業界カテゴリ分類"                                        , rs.getString("業界カテゴリ分類"));
				this.fdbInfoMap.put("原型バラ単位の重量規定"                                  , rs.getString("原型バラ単位の重量規定"));
				this.fdbInfoMap.put("原型バラ重量"                                            , rs.getString("原型バラ重量"));
				this.fdbInfoMap.put("原型バラサイズ＜幅＞"                                    , rs.getString("原型バラサイズ＜幅＞"));
				this.fdbInfoMap.put("原型バラサイズ＜高さ＞"                                  , rs.getString("原型バラサイズ＜高さ＞"));
				this.fdbInfoMap.put("原型バラサイズ＜奥行＞"                                  , rs.getString("原型バラサイズ＜奥行＞"));
				this.fdbInfoMap.put("原型バラの単品当たり入数目安"                            , rs.getString("原型バラの単品当たり入数目安"));
				this.fdbInfoMap.put("召し上がり方・利用方法"                                  , rs.getString("召し上がり方・利用方法"));
				this.fdbInfoMap.put("製造者名"                                                , rs.getString("製造者名"));
				this.fdbInfoMap.put("製造者住所"                                              , rs.getString("製造者住所"));
				this.fdbInfoMap.put("製造者電話番号"                                          , rs.getString("製造者電話番号"));
				this.fdbInfoMap.put("販売者名"                                                , rs.getString("販売者名"));
				this.fdbInfoMap.put("販売者住所"                                              , rs.getString("販売者住所"));
				this.fdbInfoMap.put("販売者電話番号"                                          , rs.getString("販売者電話番号"));
				this.fdbInfoMap.put("輸入者名"                                                , rs.getString("輸入者名"));
				this.fdbInfoMap.put("輸入者住所"                                              , rs.getString("輸入者住所"));
				this.fdbInfoMap.put("輸入者電話番号"                                          , rs.getString("輸入者電話番号"));
				this.fdbInfoMap.put("加工者名"                                                , rs.getString("加工者名"));
				this.fdbInfoMap.put("加工者住所"                                              , rs.getString("加工者住所"));
				this.fdbInfoMap.put("消費者問い合わせ先"                                      , rs.getString("消費者問い合わせ先"));
				this.fdbInfoMap.put("品質情報作成承認日"                                      , rs.getString("品質情報作成承認日"));
				this.fdbInfoMap.put("品質保持剤の有無"                                        , rs.getString("品質保持剤の有無"));
				this.fdbInfoMap.put("有機・特定栽培表示"                                      , rs.getString("有機・特定栽培表示"));
				this.fdbInfoMap.put("警告・ＰＬ対応表示"                                      , rs.getString("警告・ＰＬ対応表示"));
				this.fdbInfoMap.put("病者用食品"                                              , rs.getString("病者用食品"));
				this.fdbInfoMap.put("妊産婦、授乳婦用調製粉乳"                                , rs.getString("妊産婦、授乳婦用調製粉乳"));
				this.fdbInfoMap.put("乳幼児用調製粉乳"                                        , rs.getString("乳幼児用調製粉乳"));
				this.fdbInfoMap.put("えん下困難者用食品（高齢者用食品）"                      , rs.getString("えん下困難者用食品（高齢者用食品）"));
				this.fdbInfoMap.put("特定保健用食品"                                          , rs.getString("特定保健用食品"));
				this.fdbInfoMap.put("栄養機能食品"                                            , rs.getString("栄養機能食品"));
				this.fdbInfoMap.put("特別用途食品等の商品コメント"                            , rs.getString("特別用途食品等の商品コメント"));
			}
			else if(tblName.equals("M_FDB商品情報_品質詳細")){
				/*******************************
				 *         品質詳細
				 *******************************/
				this.fdbInfoMap.put("製造者のＰＬ保険加入内容"                                , rs.getString("製造者のＰＬ保険加入内容"));
				this.fdbInfoMap.put("製造工場のアレルゲンコンタミ注意喚起"                    , rs.getString("製造工場のアレルゲンコンタミ注意喚起"));
				this.fdbInfoMap.put("販売者のＰＬ保険加入内容"                                , rs.getString("販売者のＰＬ保険加入内容"));
				this.fdbInfoMap.put("品質系・栄養情報の更新日"                                , rs.getString("品質系・栄養情報の更新日"));
				this.fdbInfoMap.put("原材料（個別）"                                          , rs.getString("原材料（個別）"));
				this.fdbInfoMap.put("原材料（個別）の配合比率"                                , rs.getString("原材料（個別）の配合比率"));
				this.fdbInfoMap.put("製造工程図"                                              , rs.getString("製造工程図"));
				this.fdbInfoMap.put("製造工程図_拡張子"                                       , rs.getString("製造工程図_拡張子"));
				this.fdbInfoMap.put("自社検査室の有無"                                        , rs.getString("自社検査室の有無"));
				this.fdbInfoMap.put("品質規格と管理基準"                                      , rs.getString("品質規格と管理基準"));
				this.fdbInfoMap.put("品質規格と管理基準_拡張子"                               , rs.getString("品質規格と管理基準_拡張子"));
			}
			else if(tblName.equals("M_FDB商品情報_ｱﾚﾙｹﾞﾝ他")){
				/*******************************
				 *         ｱﾚﾙｹﾞﾝ他
				 *******************************/
				this.fdbInfoMap.put("アレルギー物質：小麦"                                    , rs.getString("アレルギー物質：小麦"));
				this.fdbInfoMap.put("アレルギー物質：そば"                                    , rs.getString("アレルギー物質：そば"));
				this.fdbInfoMap.put("アレルギー物質：卵"                                      , rs.getString("アレルギー物質：卵"));
				this.fdbInfoMap.put("アレルギー物質：乳"                                      , rs.getString("アレルギー物質：乳"));
				this.fdbInfoMap.put("アレルギー物質：落花生"                                  , rs.getString("アレルギー物質：落花生"));
				this.fdbInfoMap.put("推奨以下のアレルギー物質確認実施"                        , rs.getString("推奨以下のアレルギー物質確認実施"));
				this.fdbInfoMap.put("アレルギー物質：あわび"                                  , rs.getString("アレルギー物質：あわび"));
				this.fdbInfoMap.put("アレルギー物質：いか"                                    , rs.getString("アレルギー物質：いか"));
				this.fdbInfoMap.put("アレルギー物質：いくら"                                  , rs.getString("アレルギー物質：いくら"));
				this.fdbInfoMap.put("アレルギー物質：えび"                                    , rs.getString("アレルギー物質：えび"));
				this.fdbInfoMap.put("アレルギー物質：オレンジ"                                , rs.getString("アレルギー物質：オレンジ"));
				this.fdbInfoMap.put("アレルギー物質：かに"                                    , rs.getString("アレルギー物質：かに"));
				this.fdbInfoMap.put("アレルギー物質：キウイフルーツ"                          , rs.getString("アレルギー物質：キウイフルーツ"));
				this.fdbInfoMap.put("アレルギー物質：牛肉"                                    , rs.getString("アレルギー物質：牛肉"));
				this.fdbInfoMap.put("アレルギー物質：くるみ"                                  , rs.getString("アレルギー物質：くるみ"));
				this.fdbInfoMap.put("アレルギー物質：さけ"                                    , rs.getString("アレルギー物質：さけ"));
				this.fdbInfoMap.put("アレルギー物質：さば"                                    , rs.getString("アレルギー物質：さば"));
				this.fdbInfoMap.put("アレルギー物質：大豆"                                    , rs.getString("アレルギー物質：大豆"));
				this.fdbInfoMap.put("アレルギー物質：鶏肉"                                    , rs.getString("アレルギー物質：鶏肉"));
				this.fdbInfoMap.put("アレルギー物質：豚肉"                                    , rs.getString("アレルギー物質：豚肉"));
				this.fdbInfoMap.put("アレルギー物質：まつたけ"                                , rs.getString("アレルギー物質：まつたけ"));
				this.fdbInfoMap.put("アレルギー物質：もも"                                    , rs.getString("アレルギー物質：もも"));
				this.fdbInfoMap.put("アレルギー物質：やまいも"                                , rs.getString("アレルギー物質：やまいも"));
				this.fdbInfoMap.put("アレルギー物質：りんご"                                  , rs.getString("アレルギー物質：りんご"));
				this.fdbInfoMap.put("アレルギー物質：ゼラチン"                                , rs.getString("アレルギー物質：ゼラチン"));
				this.fdbInfoMap.put("アレルギー物質：バナナ"                                  , rs.getString("アレルギー物質：バナナ"));
				this.fdbInfoMap.put("アレルギー物質：魚介類"                                  , rs.getString("アレルギー物質：魚介類"));
				this.fdbInfoMap.put("主原料の遺伝子組み換え区分"                              , rs.getString("主原料の遺伝子組み換え区分"));
				this.fdbInfoMap.put("主原料の遺伝子組み換え表示の有無"                        , rs.getString("主原料の遺伝子組み換え表示の有無"));
				this.fdbInfoMap.put("主原料の遺伝子組み換え義務表示"                          , rs.getString("主原料の遺伝子組み換え義務表示"));
			}
			else if(tblName.equals("M_FDB商品情報_計算用栄養成分")){
				/*******************************
				 *        計算用栄養成分
				 *******************************/
				this.fdbInfoMap.put("計算用栄養成分：分析・計算単位"                          , rs.getString("計算用栄養成分：分析・計算単位"));
				this.fdbInfoMap.put("計算用栄養成分：分析・計算区分（栄養表示基準５項目）"    , rs.getString("計算用栄養成分：分析・計算区分（栄養表示基準５項目）"));
				this.fdbInfoMap.put("計算用栄養成分：エネルギー（ｋｃａｌ）"                  , rs.getString("計算用栄養成分：エネルギー（ｋｃａｌ）"));
				this.fdbInfoMap.put("計算用栄養成分：たんぱく質（ｇ）"                        , rs.getString("計算用栄養成分：たんぱく質（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：脂質（ｇ）"                              , rs.getString("計算用栄養成分：脂質（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：炭水化物（ｇ）"                          , rs.getString("計算用栄養成分：炭水化物（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ナトリウム（ｍｇ）"                      , rs.getString("計算用栄養成分：ナトリウム（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：分析・計算区分（栄養表示基準５項目以外）", rs.getString("計算用栄養成分：分析・計算区分（栄養表示基準５項目以外）"));
				this.fdbInfoMap.put("計算用栄養成分：灰分（ｇ）"                              , rs.getString("計算用栄養成分：灰分（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：カリウム（ｍｇ）"                        , rs.getString("計算用栄養成分：カリウム（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：カルシウム（ｍｇ）"                      , rs.getString("計算用栄養成分：カルシウム（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：マグネシウム（ｍｇ）"                    , rs.getString("計算用栄養成分：マグネシウム（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：リン（ｍｇ）"                            , rs.getString("計算用栄養成分：リン（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：鉄（ｍｇ）"                              , rs.getString("計算用栄養成分：鉄（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：亜鉛（ｍｇ）"                            , rs.getString("計算用栄養成分：亜鉛（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：銅（ｍｇ）"                              , rs.getString("計算用栄養成分：銅（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：マンガン（ｍｇ）"                        , rs.getString("計算用栄養成分：マンガン（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ビタミンＡ（μｇ）"                      , rs.getString("計算用栄養成分：ビタミンＡ（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：レチノール（μｇ）"                      , rs.getString("計算用栄養成分：レチノール（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：α－カロテン（μｇ）"                    , rs.getString("計算用栄養成分：α－カロテン（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：β－カロテン（μｇ）"                    , rs.getString("計算用栄養成分：β－カロテン（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：クリプトキサンチン（μｇ）"              , rs.getString("計算用栄養成分：クリプトキサンチン（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：β－カロテン当量（μｇ）"                , rs.getString("計算用栄養成分：β－カロテン当量（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：レチノール当量（μｇ）"                  , rs.getString("計算用栄養成分：レチノール当量（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ビタミンＤ（μｇ）"                      , rs.getString("計算用栄養成分：ビタミンＤ（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ビタミンＥ（ｍｇ）"                      , rs.getString("計算用栄養成分：ビタミンＥ（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：α－トコフェロール（ｍｇ）"              , rs.getString("計算用栄養成分：α－トコフェロール（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：β－トコフェロール（ｍｇ）"              , rs.getString("計算用栄養成分：β－トコフェロール（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：γ－トコフェロール（ｍｇ）"              , rs.getString("計算用栄養成分：γ－トコフェロール（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：δ－トコフェロール（ｍｇ）"              , rs.getString("計算用栄養成分：δ－トコフェロール（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ビタミンＫ（μｇ）"                      , rs.getString("計算用栄養成分：ビタミンＫ（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ビタミンＢ１（ｍｇ）"                    , rs.getString("計算用栄養成分：ビタミンＢ１（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ビタミンＢ２（ｍｇ）"                    , rs.getString("計算用栄養成分：ビタミンＢ２（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ナイアシン（ｍｇ）"                      , rs.getString("計算用栄養成分：ナイアシン（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ビタミンＢ６（ｍｇ）"                    , rs.getString("計算用栄養成分：ビタミンＢ６（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ビタミンＢ１２（μｇ）"                  , rs.getString("計算用栄養成分：ビタミンＢ１２（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：葉酸（μｇ）"                            , rs.getString("計算用栄養成分：葉酸（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：パントテン酸（ｍｇ）"                    , rs.getString("計算用栄養成分：パントテン酸（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ビタミンＣ（ｍｇ）"                      , rs.getString("計算用栄養成分：ビタミンＣ（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：飽和脂肪酸（ｇ）"                        , rs.getString("計算用栄養成分：飽和脂肪酸（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：一価不飽和脂肪酸（ｇ）"                  , rs.getString("計算用栄養成分：一価不飽和脂肪酸（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：多価不飽和脂肪酸（ｇ）"                  , rs.getString("計算用栄養成分：多価不飽和脂肪酸（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：コレステロール（ｍｇ）"                  , rs.getString("計算用栄養成分：コレステロール（ｍｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：水溶性食物繊維（ｇ）"                    , rs.getString("計算用栄養成分：水溶性食物繊維（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：不水溶性食物繊維（ｇ）"                  , rs.getString("計算用栄養成分：不水溶性食物繊維（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：食物繊維総量（ｇ）"                      , rs.getString("計算用栄養成分：食物繊維総量（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：糖質（ｇ）"                              , rs.getString("計算用栄養成分：糖質（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：食塩相当量（ｇ）"                        , rs.getString("計算用栄養成分：食塩相当量（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ショ糖（ｇ）"                            , rs.getString("計算用栄養成分：ショ糖（ｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：クロム（μｇ）"                          , rs.getString("計算用栄養成分：クロム（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：セレン（μｇ）"                          , rs.getString("計算用栄養成分：セレン（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ヨウ素（μｇ）"                          , rs.getString("計算用栄養成分：ヨウ素（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：ビオチン（μｇ）"                        , rs.getString("計算用栄養成分：ビオチン（μｇ）"));
				this.fdbInfoMap.put("計算用栄養成分：糖類（ｇ）"                              , rs.getString("計算用栄養成分：糖類（ｇ）"));
			}
			else if(tblName.equals("M_FDB商品情報_表示用栄養成分")){
				/*******************************
				 *        表示用栄養成分
				 *******************************/
				this.fdbInfoMap.put("栄養成分表示の有無"                                      , rs.getString("栄養成分表示の有無"));
				this.fdbInfoMap.put("栄養成分強調表示"                                        , rs.getString("栄養成分強調表示"));
				this.fdbInfoMap.put("表示栄養成分：分析・計算単位"                            , rs.getString("表示栄養成分：分析・計算単位"));
				this.fdbInfoMap.put("表示栄養成分：分析・計算区分"                            , rs.getString("表示栄養成分：分析・計算区分"));
				this.fdbInfoMap.put("表示栄養成分：エネルギー"                                , rs.getString("表示栄養成分：エネルギー"));
				this.fdbInfoMap.put("表示栄養成分：たんぱく質"                                , rs.getString("表示栄養成分：たんぱく質"));
				this.fdbInfoMap.put("表示栄養成分：脂質"                                      , rs.getString("表示栄養成分：脂質"));
				this.fdbInfoMap.put("表示栄養成分：炭水化物"                                  , rs.getString("表示栄養成分：炭水化物"));
				this.fdbInfoMap.put("表示栄養成分：ナトリウム"                                , rs.getString("表示栄養成分：ナトリウム"));
				this.fdbInfoMap.put("表示栄養成分：灰分"                                      , rs.getString("表示栄養成分：灰分"));
				this.fdbInfoMap.put("表示栄養成分：カリウム"                                  , rs.getString("表示栄養成分：カリウム"));
				this.fdbInfoMap.put("表示栄養成分：カルシウム"                                , rs.getString("表示栄養成分：カルシウム"));
				this.fdbInfoMap.put("表示栄養成分：マグネシウム"                              , rs.getString("表示栄養成分：マグネシウム"));
				this.fdbInfoMap.put("表示栄養成分：リン"                                      , rs.getString("表示栄養成分：リン"));
				this.fdbInfoMap.put("表示栄養成分：鉄"                                        , rs.getString("表示栄養成分：鉄"));
				this.fdbInfoMap.put("表示栄養成分：亜鉛"                                      , rs.getString("表示栄養成分：亜鉛"));
				this.fdbInfoMap.put("表示栄養成分：銅"                                        , rs.getString("表示栄養成分：銅"));
				this.fdbInfoMap.put("表示栄養成分：マンガン"                                  , rs.getString("表示栄養成分：マンガン"));
				this.fdbInfoMap.put("表示栄養成分：ビタミンＡ"                                , rs.getString("表示栄養成分：ビタミンＡ"));
				this.fdbInfoMap.put("表示栄養成分：レチノール"                                , rs.getString("表示栄養成分：レチノール"));
				this.fdbInfoMap.put("表示栄養成分：α－カロテン"                              , rs.getString("表示栄養成分：α－カロテン"));
				this.fdbInfoMap.put("表示栄養成分：β－カロテン"                              , rs.getString("表示栄養成分：β－カロテン"));
				this.fdbInfoMap.put("表示栄養成分：クリプトキサンチン"                        , rs.getString("表示栄養成分：クリプトキサンチン"));
				this.fdbInfoMap.put("表示栄養成分：β－カロテン当量"                          , rs.getString("表示栄養成分：β－カロテン当量"));
				this.fdbInfoMap.put("表示栄養成分：レチノール当量"                            , rs.getString("表示栄養成分：レチノール当量"));
				this.fdbInfoMap.put("表示栄養成分：ビタミンＤ"                                , rs.getString("表示栄養成分：ビタミンＤ"));
				this.fdbInfoMap.put("表示栄養成分：ビタミンＥ"                                , rs.getString("表示栄養成分：ビタミンＥ"));
				this.fdbInfoMap.put("表示栄養成分：α－トコフェロール"                        , rs.getString("表示栄養成分：α－トコフェロール"));
				this.fdbInfoMap.put("表示栄養成分：β－トコフェロール"                        , rs.getString("表示栄養成分：β－トコフェロール"));
				this.fdbInfoMap.put("表示栄養成分：γ－トコフェロール"                        , rs.getString("表示栄養成分：γ－トコフェロール"));
				this.fdbInfoMap.put("表示栄養成分：δ－トコフェロール"                        , rs.getString("表示栄養成分：δ－トコフェロール"));
				this.fdbInfoMap.put("表示栄養成分：ビタミンＫ"                                , rs.getString("表示栄養成分：ビタミンＫ"));
				this.fdbInfoMap.put("表示栄養成分：ビタミンＢ１"                              , rs.getString("表示栄養成分：ビタミンＢ１"));
				this.fdbInfoMap.put("表示栄養成分：ビタミンＢ２"                              , rs.getString("表示栄養成分：ビタミンＢ２"));
				this.fdbInfoMap.put("表示栄養成分：ナイアシン"                                , rs.getString("表示栄養成分：ナイアシン"));
				this.fdbInfoMap.put("表示栄養成分：ビタミンＢ６"                              , rs.getString("表示栄養成分：ビタミンＢ６"));
				this.fdbInfoMap.put("表示栄養成分：ビタミンＢ１２"                            , rs.getString("表示栄養成分：ビタミンＢ１２"));
				this.fdbInfoMap.put("表示栄養成分：葉酸"                                      , rs.getString("表示栄養成分：葉酸"));
				this.fdbInfoMap.put("表示栄養成分：パントテン酸"                              , rs.getString("表示栄養成分：パントテン酸"));
				this.fdbInfoMap.put("表示栄養成分：ビタミンＣ"                                , rs.getString("表示栄養成分：ビタミンＣ"));
				this.fdbInfoMap.put("表示栄養成分：飽和脂肪酸"                                , rs.getString("表示栄養成分：飽和脂肪酸"));
				this.fdbInfoMap.put("表示栄養成分：一価不飽和脂肪酸"                          , rs.getString("表示栄養成分：一価不飽和脂肪酸"));
				this.fdbInfoMap.put("表示栄養成分：多価不飽和脂肪酸"                          , rs.getString("表示栄養成分：多価不飽和脂肪酸"));
				this.fdbInfoMap.put("表示栄養成分：コレステロール"                            , rs.getString("表示栄養成分：コレステロール"));
				this.fdbInfoMap.put("表示栄養成分：水溶性食物繊維"                            , rs.getString("表示栄養成分：水溶性食物繊維"));
				this.fdbInfoMap.put("表示栄養成分：不溶性食物繊維"                            , rs.getString("表示栄養成分：不溶性食物繊維"));
				this.fdbInfoMap.put("表示栄養成分：食物繊維総量"                              , rs.getString("表示栄養成分：食物繊維総量"));
				this.fdbInfoMap.put("表示栄養成分：糖質"                                      , rs.getString("表示栄養成分：糖質"));
				this.fdbInfoMap.put("表示栄養成分：食塩相当量"                                , rs.getString("表示栄養成分：食塩相当量"));
				this.fdbInfoMap.put("表示栄養成分：ショ糖"                                    , rs.getString("表示栄養成分：ショ糖"));
				this.fdbInfoMap.put("表示栄養成分：クロム"                                    , rs.getString("表示栄養成分：クロム"));
				this.fdbInfoMap.put("表示栄養成分：セレン"                                    , rs.getString("表示栄養成分：セレン"));
				this.fdbInfoMap.put("表示栄養成分：ヨウ素"                                    , rs.getString("表示栄養成分：ヨウ素"));
				this.fdbInfoMap.put("表示栄養成分：ビオチン"                                  , rs.getString("表示栄養成分：ビオチン"));
				this.fdbInfoMap.put("表示栄養成分：糖類"                                      , rs.getString("表示栄養成分：糖類"));
			}
			else if(tblName.equals("M_FDB商品情報_表示1")){
				/*******************************
				 *        表示１
				 *******************************/
				this.fdbInfoMap.put("容器材質表示の有無"                                      , rs.getString("容器材質表示の有無"));
				this.fdbInfoMap.put("使用資材"                                                , rs.getString("使用資材"));
				this.fdbInfoMap.put("使用資材（部位名）"                                      , rs.getString("使用資材（部位名）"));
				this.fdbInfoMap.put("製造年月日の表示有無"                                    , rs.getString("製造年月日の表示有無"));
				this.fdbInfoMap.put("賞味期限・消費期限の表示有無"                            , rs.getString("賞味期限・消費期限の表示有無"));
				this.fdbInfoMap.put("原産国コード"                                            , rs.getString("原産国コード"));
				this.fdbInfoMap.put("原産国"                                                  , rs.getString("原産国"));
				this.fdbInfoMap.put("一括表示の有無"                                          , rs.getString("一括表示の有無"));
				this.fdbInfoMap.put("一括表示：名称区分"                                      , rs.getString("一括表示：名称区分"));
				this.fdbInfoMap.put("一括表示：名称"                                          , rs.getString("一括表示：名称"));
				this.fdbInfoMap.put("一括表示：原材料名"                                      , rs.getString("一括表示：原材料名"));
				this.fdbInfoMap.put("一括表示：内容量"                                        , rs.getString("一括表示：内容量"));
				this.fdbInfoMap.put("内容量表示（カナ）"                                      , rs.getString("内容量表示（カナ）"));
				this.fdbInfoMap.put("一括表示：固形量"                                        , rs.getString("一括表示：固形量"));
				this.fdbInfoMap.put("一括表示：内容総量"                                      , rs.getString("一括表示：内容総量"));
				this.fdbInfoMap.put("一括表示：保存方法"                                      , rs.getString("一括表示：保存方法"));
				this.fdbInfoMap.put("一括表示：原料原産地名"                                  , rs.getString("一括表示：原料原産地名"));
			}
			else if(tblName.equals("M_FDB商品情報_表示2")){
				/*******************************
				 *        表示２
				 *******************************/
				this.fdbInfoMap.put("一括表示：使用上の注意"                                  , rs.getString("一括表示：使用上の注意"));
				this.fdbInfoMap.put("一括表示：使用方法"                                      , rs.getString("一括表示：使用方法"));
				this.fdbInfoMap.put("一括表示：殺菌方法"                                      , rs.getString("一括表示：殺菌方法"));
				this.fdbInfoMap.put("一括表示：凍結前加熱の有無"                              , rs.getString("一括表示：凍結前加熱の有無"));
				this.fdbInfoMap.put("一括表示：加熱調理の必要性"                              , rs.getString("一括表示：加熱調理の必要性"));
				this.fdbInfoMap.put("一括表示：でん粉含有量"                                  , rs.getString("一括表示：でん粉含有量"));
				this.fdbInfoMap.put("一括表示：無脂乳固形分"                                  , rs.getString("一括表示：無脂乳固形分"));
				this.fdbInfoMap.put("一括表示：乳脂肪分"                                      , rs.getString("一括表示：乳脂肪分"));
				this.fdbInfoMap.put("一括表示：期限"                                          , rs.getString("一括表示：期限"));
				this.fdbInfoMap.put("一括表示：その他表示"                                    , rs.getString("一括表示：その他表示"));
				this.fdbInfoMap.put("産地表示対象原材料の有無"                                , rs.getString("産地表示対象原材料の有無"));
				this.fdbInfoMap.put("産地表示対象原材料の名称"                                , rs.getString("産地表示対象原材料の名称"));
				this.fdbInfoMap.put("産地表示対象原材料の産地"                                , rs.getString("産地表示対象原材料の産地"));
				this.fdbInfoMap.put("対象原材料に占める表示産地原材料の割合"                  , rs.getString("対象原材料に占める表示産地原材料の割合"));
			}
		}
	}

	/**
	 * @return the displayFoodCd
	 */
	public String getDisplayFoodCd() {
		return displayFoodCd;
	}

	/**
	 * @param displayFoodCd the displayFoodCd to set
	 */
	public void setDisplayFoodCd(String displayFoodCd) {
		this.displayFoodCd = displayFoodCd;
	}

	/**
	 * @return the displayFoodName
	 */
	public String getDisplayFoodName() {
		return displayFoodName;
	}

	/**
	 * @param displayFoodName the displayFoodName to set
	 */
	public void setDisplayFoodName(String displayFoodName) {
		this.displayFoodName = displayFoodName;
	}

	/**
	 * @return the count
	 */
	public double getCount() {
		return count;
	}

	/**
	 * @return the count
	 */
	public String getCountString() {
		return formatCount.format(count);
	}

	/**
	 * @param count the count to set
	 */
	public void setCount(double count) {
		this.count = count;
	}

	/**
	 * @return the price
	 */
	public double getPrice() {
		return price;
	}

	/**
	 * @param price the price to set
	 */
	public void setPrice(double price) {
		this.price = price;
	}

	/**
	 * @return the menuName
	 */
	public String getMenuName() {
		return menuName;
	}

	/**
	 * @param menuName the menuName to set
	 */
	public void setMenuName(String menuName) {
		this.menuName = menuName;
	}

	/**
	 * @return the startDate
	 */
	public String getStartDate() {
		return startDate;
	}

	/**
	 * @param startDate the startDate to set
	 */
	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	/**
	 * @return the endDate
	 */
	public String getEndDate() {
		return endDate;
	}

	/**
	 * @param endDate the endDate to set
	 */
	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}

	/**
	 * @return the sellPrice
	 */
	public double getSellPrice() {
		return sellPrice;
	}

	/**
	 * @param sellPrice the sellPrice to set
	 */
	public void setSellPrice(double sellPrice) {
		this.sellPrice = sellPrice;
	}

	/**
	 * @return the cost
	 */
	public double getCost() {
		return cost;
	}

	/**
	 * @param cost the cost to set
	 */
	public void setCost(double cost) {
		this.cost = cost;
	}

	/**
	 * @return the costPercent
	 */
	public double getCostPercent() {
		return costPercent;
	}

	/**
	 * @param costPercent the costPercent to set
	 */
	public void setCostPercent(double costPercent) {
		this.costPercent = costPercent;
	}

	/**
	 * @return the makerCD
	 */
	public String getMakerCD() {
		return makerCD;
	}

	/**
	 * @param makerCD the makerCD to set
	 */
	public void setMakerCD(String makerCD) {
		this.makerCD = makerCD;
	}

	/**
	 * @return the makerPrivateCD
	 */
	public String getMakerPrivateCD() {
		return makerPrivateCD;
	}

	/**
	 * @param makerPrivateCD the makerPrivateCD to set
	 */
	public void setMakerPrivateCD(String makerPrivateCD) {
		this.makerPrivateCD = makerPrivateCD;
	}

	/**
	 * @return the commonProductCD
	 */
	public String getCommonProductCD() {
		return commonProductCD;
	}

	/**
	 * @param commonProductCD the commonProductCD to set
	 */
	public void setCommonProductCD(String commonProductCD) {
		this.commonProductCD = commonProductCD;
	}

	/**
	 * @return the bunrui
	 */
	public int getBunrui() {
		return bunrui;
	}

	/**
	 * @param bunrui the bunrui to set
	 */
	public void setBunrui(int bunrui) {
		this.bunrui = bunrui;
	}

	/**
	 * @return the basicFoodCd
	 */
	public String getBasicFoodCd() {
		return basicFoodCd;
	}

	/**
	 * @param basicFoodCd the basicFoodCd to set
	 */
	public void setBasicFoodCd(String basicFoodCd) {
		this.basicFoodCd = basicFoodCd;
	}

	/**
	 * @return the foodCd
	 */
	public String getFoodCd() {
		return foodCd;
	}

	/**
	 * @param foodCd the foodCd to set
	 */
	public void setFoodCd(String foodCd) {
		this.foodCd = foodCd;
	}

	/**
	 * @return the makerName
	 */
	public String getMakerName() {
		return makerName;
	}

	/**
	 * @param makerName the makerName to set
	 */
	public void setMakerName(String makerName) {
		this.makerName = makerName;
	}

	/**
	 * @return the itemCost
	 */
	public double getItemCost() {
		return itemCost;
	}

	/**
	 * @param itemCost the itemCost to set
	 */
	public void setItemCost(double itemCost) {
		this.itemCost = itemCost;
	}

	/**
	 * @return the tani
	 */
	public String getTani() {
		return tani;
	}

	/**
	 * @param tani the tani to set
	 */
	public void setTani(String tani) {
		this.tani = tani;
	}
}
