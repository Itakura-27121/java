package jp.co.toho.batchfdb.menucommodity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * WM_FDBﾒﾆｭｰ商品情報のデータ保持クラス
 * 
 * @author Suzuki, 吉村
 * @version Rev ??.??.?? 新規作成 by suzuki
 * @version Rev 14.7.18 No.14_004 食の安心情報 アレルゲンにカシューナッツとごまを追加 by 吉村
 * @version Rev 15.8.27 No.15_039 メモリ不足対策のため、使用していないデータの取得をコメントアウト by 末永
 */
public class MenuCommodityFDBData {

	/** 半製品区分：通常製品 */
	public static final int HALF_PRODUCT_KBN_NORMAL = 0;
	/** 半製品区分：半製品 */
	public static final int HALF_PRODUCT_KBN_HALF = 1;
	/** 展開数：1階層目 */
	public static final int DEPLOY_NUMBER_1RANK = 1;
	/** 展開数：2階層目 */
	public static final int DEPLOY_NUMBER_2RANK = 2;
	/** 展開数：3階層目 */
	public static final int DEPLOY_NUMBER_3RANK = 3;

	/** 非公開フラグ */
	public static final int NOT_OPEN_FLG_NOT_OPEN = 1;
	/** 企業区分(店舗) */
	public static final String CON_TENPO = "4";

	/** 企業食材CD */
	private String companyFoodCD;
	/** 企業食材名称 */
	private String companyFoodNM;
	/** 仕入先CD */
	private long ShiireCD;
	/** メニューCD */
	private String menuCD;
	/** 半製品区分 */
	private int halfProductKbn;
	/** 展開数 */
	private int deployNum;
	/** 階層1CD */
	private String rank1CD;
	/** 階層2CD */
	private String rank2CD;
	/** メーカーCD */
	private String makerCD;
	/** メーカープライベートCD */
	private String makerPrivateCD;
	/** 共通商品CD */
	private String commonProductCD;
	/** カロリー値 */
	private double calorie;
	/** FDB情報 */
	private Map<String, String> fdbInfoMap = new HashMap<String, String>();
	/** 非公開ﾌﾗｸﾞ(食材) */
	private int notOpenFlg;
	/** ｶﾛﾘｰ登録ﾌﾗｸﾞ（DB項目「ｶﾛﾘｰ未登録ﾌﾗｸﾞ」の反転） */
	private boolean registCalorieFlg;
	/** 企業登録フラグ */
	private boolean registeredByKigyoFlg;
	/** 商品標準成分表登録商品ﾌﾗｸﾞ */
	private boolean registeredShohinHyojunSeibunHyoFlg;

	/**
	 * FDB情報を保持するResultSetからオブジェクトを作成するコンストラクタ
	 * 
	 * @param rs FDB情報を保持するResultSet
	 * @throws SQLException
	 */
	public MenuCommodityFDBData(ResultSet rs) throws SQLException {
		this.setCompanyFoodCD(rs.getString("企業食材CD"));
		this.setCompanyFoodNM(rs.getString("企業食材名称"));
		this.setShiireCD(rs.getLong("仕入先CD"));
		this.setMenuCD(rs.getString("ﾒﾆｭｰCD"));
		this.setHalfProductKbn(rs.getInt("半製品区分"));
		this.setDeployNum(rs.getInt("展開数"));
		this.setRank1CD(rs.getString("階層1CD"));
		this.setRank2CD(rs.getString("階層2CD"));
		this.setMakerCD(rs.getString("メーカーコード"));
		this.setMakerPrivateCD(rs.getString("メーカープライベートコード"));
		this.setCommonProductCD(rs.getString("共通商品コード"));
		this.setCalorie(rs.getDouble("ｶﾛﾘｰ"));
		this.setNotOpenFlg(rs.getInt("非表示対象"));
		this.setRegistCalorieFlg(rs.getInt("ｶﾛﾘｰ未登録ﾌﾗｸﾞ") == 0);
		this.setRegisteredByKigyoFlg(rs.getInt("企業登録フラグ") == 1);
		this.setRegisteredShohinHyojunSeibunHyoFlg(rs.getInt("商品標準成分表登録商品ﾌﾗｸﾞ") == 1);
	}

	/**
	 * 企業食材CDを取得します。
	 * 
	 * @return 企業食材CD
	 */
	public String getCompanyFoodCD() {
		return companyFoodCD;
	}

	/**
	 * 企業食材CDを設定します。
	 * 
	 * @param companyFoodCD 企業食材CD
	 */
	public void setCompanyFoodCD(String companyFoodCD) {
		this.companyFoodCD = companyFoodCD;
	}

	/**
	 * 企業食材名称を取得します。
	 * 
	 * @return 企業食材名称
	 */
	public String getCompanyFoodNM() {
		return companyFoodNM;
	}

	/**
	 * 企業食材名称を設定します。
	 * 
	 * @param companyFoodNM 企業食材名称
	 */
	public void setCompanyFoodNM(String companyFoodNM) {
		this.companyFoodNM = companyFoodNM;
	}

	/**
	 * 仕入先CDを取得します。
	 * 
	 * @return 仕入先CD
	 */
	public long getShiireCD() {
		return ShiireCD;
	}

	/**
	 * 仕入先CDを設定します。
	 * 
	 * @param ShiireCD 仕入先CD
	 */
	public void setShiireCD(long ShiireCD) {
		this.ShiireCD = ShiireCD;
	}

	/**
	 * メニューCDを取得します。
	 * 
	 * @return メニューCD
	 */
	public String getMenuCD() {
		return menuCD;
	}

	/**
	 * メニューCDを設定します。
	 * 
	 * @param menuCD メニューCD
	 */
	public void setMenuCD(String menuCD) {
		this.menuCD = menuCD;
	}

	/**
	 * 半製品区分を取得します。
	 * 
	 * @return 半製品区分
	 */
	public int getHalfProductKbn() {
		return halfProductKbn;
	}

	/**
	 * 半製品区分を設定します。
	 * 
	 * @param halfProductKbn 半製品区分
	 */
	public void setHalfProductKbn(int halfProductKbn) {
		this.halfProductKbn = halfProductKbn;
	}

	/**
	 * 展開数を取得します。
	 * 
	 * @return 展開数
	 */
	public int getDeployNum() {
		return deployNum;
	}

	/**
	 * 展開数を設定します。
	 * 
	 * @param deployNum 展開数
	 */
	public void setDeployNum(int deployNum) {
		this.deployNum = deployNum;
	}

	/**
	 * 階層1CDを取得します。
	 * 
	 * @return 階層1CD
	 */
	public String getRank1CD() {
		return rank1CD;
	}

	/**
	 * 階層1CDを設定します。
	 * 
	 * @param rank1CD 階層1CD
	 */
	public void setRank1CD(String rank1CD) {
		this.rank1CD = rank1CD;
	}

	/**
	 * 階層2CDを取得します。
	 * 
	 * @return 階層2CD
	 */
	public String getRank2CD() {
		return rank2CD;
	}

	/**
	 * 階層2CDを設定します。
	 * 
	 * @param rank2CD 階層2CD
	 */
	public void setRank2CD(String rank2CD) {
		this.rank2CD = rank2CD;
	}

	/**
	 * メーカーCDを取得します。
	 * 
	 * @return メーカーCD
	 */
	public String getMakerCD() {
		return makerCD;
	}

	/**
	 * メーカーCDを設定します。
	 * 
	 * @param makerCD メーカーCD
	 */
	public void setMakerCD(String makerCD) {
		this.makerCD = makerCD;
	}

	/**
	 * メーカープライベートCDを取得します。
	 * 
	 * @return メーカープライベートCD
	 */
	public String getMakerPrivateCD() {
		return makerPrivateCD;
	}

	/**
	 * メーカープライベートCDを設定します。
	 * 
	 * @param makerPrivateCD メーカープライベートCD
	 */
	public void setMakerPrivateCD(String makerPrivateCD) {
		this.makerPrivateCD = makerPrivateCD;
	}

	/**
	 * 共通商品CDを取得します。
	 * 
	 * @return 共通商品CD
	 */
	public String getCommonProductCD() {
		return commonProductCD;
	}

	/**
	 * 共通商品CDを設定します。
	 * 
	 * @param commonProductCD 共通商品CD
	 */
	public void setCommonProductCD(String commonProductCD) {
		this.commonProductCD = commonProductCD;
	}

	/**
	 * カロリー値を取得します。
	 * 
	 * @return カロリー値
	 */
	public double getCalorie() {
		return calorie;
	}

	/**
	 * カロリー値を設定します。
	 * 
	 * @param calorie カロリー値
	 */
	public void setCalorie(double calorie) {
		this.calorie = calorie;
	}

	/**
	 * FDB情報を取得します。
	 * 
	 * @return FDB情報
	 */
	public Map<String, String> getFdbInfoMap() {
		return fdbInfoMap;
	}

	/**
	 * FDB情報を設定します。
	 * 
	 * @param fdbInfoMap FDB情報
	 */
	public void setFdbInfoMap(Map<String, String> fdbInfoMap) {
		this.fdbInfoMap = fdbInfoMap;
	}

	/**
	 * 非公開ﾌﾗｸﾞ(食材)を取得します。
	 * 
	 * @return 非公開ﾌﾗｸﾞ(食材)
	 */
	public int getNotOpenFlg() {
		return notOpenFlg;
	}

	/**
	 * 非公開ﾌﾗｸﾞ(食材)を設定します。
	 * 
	 * @param notOpenFlg 非公開ﾌﾗｸﾞ(食材)
	 */
	public void setNotOpenFlg(int notOpenFlg) {
		this.notOpenFlg = notOpenFlg;
	}

	/**
	 * ｶﾛﾘｰ登録ﾌﾗｸﾞを取得します。
	 * 
	 * @return ｶﾛﾘｰ登録ﾌﾗｸﾞ
	 */
	public boolean isRegistCalorieFlg() {
		return registCalorieFlg;
	}

	/**
	 * ｶﾛﾘｰ登録ﾌﾗｸﾞ（DB項目「ｶﾛﾘｰ未登録ﾌﾗｸﾞ」の反転）を設定します。
	 * 
	 * @param registCalorieFlg ｶﾛﾘｰ登録ﾌﾗｸﾞ（DB項目「ｶﾛﾘｰ未登録ﾌﾗｸﾞ」の反転）
	 */
	public void setRegistCalorieFlg(boolean registCalorieFlg) {
		this.registCalorieFlg = registCalorieFlg;
	}

	/**
	 * 企業登録フラグを取得します。
	 * 
	 * @return 企業登録フラグ
	 */
	public boolean isRegisteredByKigyoFlg() {
		return registeredByKigyoFlg;
	}

	/**
	 * 企業登録フラグを設定します。
	 * 
	 * @param registeredByKigyoFlg 企業登録フラグ
	 */
	public void setRegisteredByKigyoFlg(boolean registeredByKigyoFlg) {
		this.registeredByKigyoFlg = registeredByKigyoFlg;
	}

	/**
	 * 商品標準成分表登録商品ﾌﾗｸﾞを取得します。
	 * 
	 * @return 商品標準成分表登録商品ﾌﾗｸﾞ
	 */
	public boolean isRegisteredShohinHyojunSeibunHyoFlg() {
		return registeredShohinHyojunSeibunHyoFlg;
	}

	/**
	 * 商品標準成分表登録商品ﾌﾗｸﾞを設定します。
	 * 
	 * @param registeredShohinHyojunSeibunHyoFlg 商品標準成分表登録商品ﾌﾗｸﾞ
	 */
	public void setRegisteredShohinHyojunSeibunHyoFlg(boolean registeredShohinHyojunSeibunHyoFlg) {
		this.registeredShohinHyojunSeibunHyoFlg = registeredShohinHyojunSeibunHyoFlg;
	}

	/**
	 * ResultSetからFDB情報をセットする
	 * 
	 * @param rs
	 * @throws SQLException
	 */
	public void setFDBInfo(ResultSet rs) throws SQLException {

		if (rs.getInt("ASPIT使用期間フラグ") != 1) {
			// ASPIT使用期間外の場合、FDBデータを取得しない
			return;
		}
		List<String> colNameList = new ArrayList<String>();

		/*******************************
		 * 商品基本他
		 *******************************/
		// colNameList.add("メーカーコード区分");
		// colNameList.add("情報提供者ＧＬＮ");
		// colNameList.add("情報受領者ＧＬＮ");
		// colNameList.add("メーカーコード（代表メーカーコード）");
		// colNameList.add("ＧＴＩＮ");
		// colNameList.add("次下位層ＧＴＩＮ");
		// colNameList.add("次下位層アイテム数");
		// colNameList.add("最下位層ＧＴＩＮ");
		// colNameList.add("以前のＧＴＩＮ");
		// colNameList.add("ＪＩＣＦＳコード（標準分類）");
		// colNameList.add("GPC（グローバル商品分類コード）");
		// colNameList.add("同一JAN存在数");
		// colNameList.add("商品コード種別");
		// colNameList.add("ソースマーキングの有無");
		// colNameList.add("標準・短縮識別区分");
		// colNameList.add("単品（個装）・集合包装識別区分");
		// colNameList.add("内訳レコードの有無区分");
		// colNameList.add("内訳レコード登録完了フラグ");
		// colNameList.add("商品種別識別区分");
		// colNameList.add("単品（個装）入数");
		// colNameList.add("内容量");
		// colNameList.add("内容量単位コード");
		// colNameList.add("容器形態コード（内容物容器形態）");
		// colNameList.add("容器形態コード（外装容器形態）");
		// colNameList.add("保存時温度帯区分");
		// colNameList.add("保存時最高温度（℃）（メーカー）");
		// colNameList.add("保存時最低温度（℃）（メーカー）");
		// colNameList.add("賞味・消費区分");
		// colNameList.add("品質保証期間値");
		// colNameList.add("品質保証期間単位コード");
		// colNameList.add("商品サイズ＜幅＞");
		// colNameList.add("商品サイズ＜高さ＞");
		// colNameList.add("商品サイズ＜奥行＞");
		// colNameList.add("商品サイズ単位");
		// colNameList.add("総重量");
		// colNameList.add("総重量単位コード");
		// colNameList.add("固形量");
		// colNameList.add("固形量単位コード");
		// colNameList.add("容積");
		// colNameList.add("商品特徴（フル）");
		// colNameList.add("商品特徴（概要）");
		// colNameList.add("商品特徴（短）");
		// colNameList.add("輸入国産区分");
		// colNameList.add("登録内容区分");
		// colNameList.add("関連商品区分");
		// colNameList.add("関連商品共通商品コード");
		// colNameList.add("関連商品プライベートコード");
		// colNameList.add("PB/NB分類コード");
		// colNameList.add("販売エリア");
		// colNameList.add("販売チャンネル");
		// colNameList.add("内訳商品数");
		// colNameList.add("内包商品コード（プライベートコード）");
		// colNameList.add("内包商品コード（共通商品コード）");
		// colNameList.add("メーカー出荷単位（商品情報）");
		// colNameList.add("店頭販売単位フラグ");
		// colNameList.add("物流単位フラグ");
		// colNameList.add("決済単位フラグ");
		// colNameList.add("販売対象国コード");
		// colNameList.add("販売対象地域コード");
		// colNameList.add("定貫/不定貫フラグ");
		// colNameList.add("ＣＦ投入量");
		// colNameList.add("取り扱い注意（危険物等）区分");
		// colNameList.add("基本情報の更新日");
		// colNameList.add("メーカー発売日");
		// colNameList.add("メーカー終売日");
		// colNameList.add("新規登録日付");
		// colNameList.add("最新変更日付");
		// colNameList.add("削除日付");
		// colNameList.add("情報公開可能年月日");
		// colNameList.add("メーカー名（正式メーカー名）");
		// colNameList.add("メーカー名（正式メーカーカナ名）");
		// colNameList.add("商品名－短縮メーカー名");
		// colNameList.add("商品カナ名－短縮メーカー名");
		// colNameList.add("メーカー正式商品名");
		// colNameList.add("メーカー正式商品名（カナ）");
		// colNameList.add("商品名（漢字）");
		// colNameList.add("商品名・長");
		// colNameList.add("商品名・短");
		// colNameList.add("商品カナ名・長");
		// colNameList.add("商品カナ名・短");
		// colNameList.add("レシート名");
		// colNameList.add("ブランド名（漢字）");
		// colNameList.add("ブランド名（カナ）");
		// colNameList.add("サブブランド名（漢字）");
		// colNameList.add("商品グループ");
		// colNameList.add("変更内容");
		// colNameList.add("IF/DB登録許可区分");
		// colNameList.add("ﾚｺｰﾄﾞ連番");
		// colNameList.add("登録・更新・削除区分");

		/*******************************
		 * 価格他
		 *******************************/
		// colNameList.add("ユニット容量");
		// colNameList.add("ユニット単位コード");
		// colNameList.add("消費税区分");
		// colNameList.add("消費税率");
		// colNameList.add("tax agency code");
		// colNameList.add("メーカー希望小売価格区分");
		// colNameList.add("メーカー希望小売価格本体総額区分");
		// colNameList.add("メーカー希望小売価格");
		// colNameList.add("新価格");
		// colNameList.add("希望小売価格切替日付");
		// colNameList.add("新価格適用日");
		// colNameList.add("空容器保証金単価");
		// colNameList.add("空容器保証金単価切替日");
		// colNameList.add("仕切価格");
		// colNameList.add("二次卸価格");
		// colNameList.add("三次卸価格");
		// colNameList.add("倉入れ条件");
		// colNameList.add("二次直送条件");
		// colNameList.add("三次直送条件");
		// colNameList.add("小売直送条件");
		// colNameList.add("条件単位");
		// colNameList.add("納価・条件情報の更新日");
		// colNameList.add("酒類識別区分");
		// colNameList.add("酒類分類");
		// colNameList.add("単品容量");
		// colNameList.add("アルコール分");
		// colNameList.add("ワインカラー");
		// colNameList.add("ワイン原産地");
		// colNameList.add("ワイン分類");
		// colNameList.add("エキス分");
		// colNameList.add("製法品質表示コード");
		// colNameList.add("製法品質内訳コード");
		// colNameList.add("日本酒度");
		// colNameList.add("酸度");
		// colNameList.add("都道府県コード");
		// colNameList.add("酒類味分類");
		// colNameList.add("清酒麹米名");
		// colNameList.add("清酒麹米歩合");
		// colNameList.add("清酒掛米名");
		// colNameList.add("清酒掛米歩合");
		// colNameList.add("清酒濃淡度区分");
		// colNameList.add("洋酒分類");
		// colNameList.add("調理方法有無区分");
		// colNameList.add("揚げる");
		// colNameList.add("電子レンジ");
		// colNameList.add("フライパン");
		// colNameList.add("コンベクションオーブン");
		// colNameList.add("湯煎");
		// colNameList.add("蒸す");
		// colNameList.add("煮る");
		// colNameList.add("オーブントースター");
		// colNameList.add("自然解凍");
		// colNameList.add("流水解凍");
		// colNameList.add("冷蔵庫解凍");
		// colNameList.add("希釈");

		/*******************************
		 * 品質一般
		 *******************************/
		// colNameList.add("業界カテゴリ分類");
		// colNameList.add("原型バラ単位の重量規定");
		// colNameList.add("原型バラ重量");
		// colNameList.add("原型バラサイズ＜幅＞");
		// colNameList.add("原型バラサイズ＜高さ＞");
		// colNameList.add("原型バラサイズ＜奥行＞");
		// colNameList.add("原型バラの単品当たり入数目安");
		// colNameList.add("召し上がり方・利用方法");
		// colNameList.add("製造者名");
		// colNameList.add("製造者住所");
		// colNameList.add("製造者電話番号");
		// colNameList.add("販売者名");
		// colNameList.add("販売者住所");
		// colNameList.add("販売者電話番号");
		// colNameList.add("輸入者名");
		// colNameList.add("輸入者住所");
		// colNameList.add("輸入者電話番号");
		// colNameList.add("加工者名");
		// colNameList.add("加工者住所");
		// colNameList.add("消費者問い合わせ先");
		// colNameList.add("品質情報作成承認日");
		// colNameList.add("品質保持剤の有無");
		// colNameList.add("有機・特定栽培表示");
		// colNameList.add("警告・ＰＬ対応表示");
		// colNameList.add("病者用食品");
		// colNameList.add("妊産婦、授乳婦用調製粉乳");
		// colNameList.add("乳幼児用調製粉乳");
		// colNameList.add("えん下困難者用食品（高齢者用食品）");
		// colNameList.add("特定保健用食品");
		// colNameList.add("栄養機能食品");
		// colNameList.add("特別用途食品等の商品コメント");

		/*******************************
		 * 品質詳細
		 *******************************/
		colNameList.add("製造者のＰＬ保険加入内容");
		colNameList.add("製造工場のアレルゲンコンタミ注意喚起");
		colNameList.add("販売者のＰＬ保険加入内容");
		colNameList.add("品質系・栄養情報の更新日");
		colNameList.add("原材料（個別）");
		colNameList.add("原材料（個別）の配合比率");
		colNameList.add("製造工程図");
		colNameList.add("製造工程図_拡張子");
		colNameList.add("自社検査室の有無");
		colNameList.add("品質規格と管理基準");
		colNameList.add("品質規格と管理基準_拡張子");

		/*******************************
		 * ｱﾚﾙｹﾞﾝ他
		 *******************************/
		colNameList.add("アレルギー物質：小麦");
		colNameList.add("アレルギー物質：そば");
		colNameList.add("アレルギー物質：卵");
		colNameList.add("アレルギー物質：乳");
		colNameList.add("アレルギー物質：落花生");
		colNameList.add("推奨以下のアレルギー物質確認実施");
		colNameList.add("アレルギー物質：あわび");
		colNameList.add("アレルギー物質：いか");
		colNameList.add("アレルギー物質：いくら");
		colNameList.add("アレルギー物質：えび");
		colNameList.add("アレルギー物質：オレンジ");
		colNameList.add("アレルギー物質：かに");
		colNameList.add("アレルギー物質：キウイフルーツ");
		colNameList.add("アレルギー物質：牛肉");
		colNameList.add("アレルギー物質：くるみ");
		colNameList.add("アレルギー物質：さけ");
		colNameList.add("アレルギー物質：さば");
		colNameList.add("アレルギー物質：大豆");
		colNameList.add("アレルギー物質：鶏肉");
		colNameList.add("アレルギー物質：豚肉");
		colNameList.add("アレルギー物質：まつたけ");
		colNameList.add("アレルギー物質：もも");
		colNameList.add("アレルギー物質：やまいも");
		colNameList.add("アレルギー物質：りんご");
		colNameList.add("アレルギー物質：ゼラチン");
		colNameList.add("アレルギー物質：バナナ");
		colNameList.add("アレルギー物質：魚介類");
		colNameList.add("主原料の遺伝子組み換え区分");
		colNameList.add("主原料の遺伝子組み換え表示の有無");
		colNameList.add("主原料の遺伝子組み換え義務表示");
		colNameList.add("アレルギー物質：カシューナッツ");
		colNameList.add("アレルギー物質：ごま");

		/*******************************
		 * 計算用栄養成分
		 *******************************/
		// colNameList.add("計算用栄養成分：分析・計算単位");
		// colNameList.add("計算用栄養成分：分析・計算区分（栄養表示基準５項目）");
		// colNameList.add("計算用栄養成分：エネルギー（ｋｃａｌ）");
		// colNameList.add("計算用栄養成分：たんぱく質（ｇ）");
		// colNameList.add("計算用栄養成分：脂質（ｇ）");
		// colNameList.add("計算用栄養成分：炭水化物（ｇ）");
		// colNameList.add("計算用栄養成分：ナトリウム（ｍｇ）");
		// colNameList.add("計算用栄養成分：分析・計算区分（栄養表示基準５項目以外）");
		// colNameList.add("計算用栄養成分：灰分（ｇ）");
		// colNameList.add("計算用栄養成分：カリウム（ｍｇ）");
		// colNameList.add("計算用栄養成分：カルシウム（ｍｇ）");
		// colNameList.add("計算用栄養成分：マグネシウム（ｍｇ）");
		// colNameList.add("計算用栄養成分：リン（ｍｇ）");
		// colNameList.add("計算用栄養成分：鉄（ｍｇ）");
		// colNameList.add("計算用栄養成分：亜鉛（ｍｇ）");
		// colNameList.add("計算用栄養成分：銅（ｍｇ）");
		// colNameList.add("計算用栄養成分：マンガン（ｍｇ）");
		// colNameList.add("計算用栄養成分：ビタミンＡ（μｇ）");
		// colNameList.add("計算用栄養成分：レチノール（μｇ）");
		// colNameList.add("計算用栄養成分：α－カロテン（μｇ）");
		// colNameList.add("計算用栄養成分：β－カロテン（μｇ）");
		// colNameList.add("計算用栄養成分：クリプトキサンチン（μｇ）");
		// colNameList.add("計算用栄養成分：β－カロテン当量（μｇ）");
		// colNameList.add("計算用栄養成分：レチノール当量（μｇ）");
		// colNameList.add("計算用栄養成分：ビタミンＤ（μｇ）");
		// colNameList.add("計算用栄養成分：ビタミンＥ（ｍｇ）");
		// colNameList.add("計算用栄養成分：α－トコフェロール（ｍｇ）");
		// colNameList.add("計算用栄養成分：β－トコフェロール（ｍｇ）");
		// colNameList.add("計算用栄養成分：γ－トコフェロール（ｍｇ）");
		// colNameList.add("計算用栄養成分：δ－トコフェロール（ｍｇ）");
		// colNameList.add("計算用栄養成分：ビタミンＫ（μｇ）");
		// colNameList.add("計算用栄養成分：ビタミンＢ１（ｍｇ）");
		// colNameList.add("計算用栄養成分：ビタミンＢ２（ｍｇ）");
		// colNameList.add("計算用栄養成分：ナイアシン（ｍｇ）");
		// colNameList.add("計算用栄養成分：ビタミンＢ６（ｍｇ）");
		// colNameList.add("計算用栄養成分：ビタミンＢ１２（μｇ）");
		// colNameList.add("計算用栄養成分：葉酸（μｇ）");
		// colNameList.add("計算用栄養成分：パントテン酸（ｍｇ）");
		// colNameList.add("計算用栄養成分：ビタミンＣ（ｍｇ）");
		// colNameList.add("計算用栄養成分：飽和脂肪酸（ｇ）");
		// colNameList.add("計算用栄養成分：一価不飽和脂肪酸（ｇ）");
		// colNameList.add("計算用栄養成分：多価不飽和脂肪酸（ｇ）");
		// colNameList.add("計算用栄養成分：コレステロール（ｍｇ）");
		// colNameList.add("計算用栄養成分：水溶性食物繊維（ｇ）");
		// colNameList.add("計算用栄養成分：不水溶性食物繊維（ｇ）");
		// colNameList.add("計算用栄養成分：食物繊維総量（ｇ）");
		// colNameList.add("計算用栄養成分：糖質（ｇ）");
		// colNameList.add("計算用栄養成分：食塩相当量（ｇ）");
		// colNameList.add("計算用栄養成分：ショ糖（ｇ）");
		// colNameList.add("計算用栄養成分：クロム（μｇ）");
		// colNameList.add("計算用栄養成分：セレン（μｇ）");
		// colNameList.add("計算用栄養成分：ヨウ素（μｇ）");
		// colNameList.add("計算用栄養成分：ビオチン（μｇ）");
		// colNameList.add("計算用栄養成分：糖類（ｇ）");

		/*******************************
		 * 表示用栄養成分
		 *******************************/
		// colNameList.add("栄養成分表示の有無");
		// colNameList.add("栄養成分強調表示");
		// colNameList.add("表示栄養成分：分析・計算単位");
		// colNameList.add("表示栄養成分：分析・計算区分");
		// colNameList.add("表示栄養成分：エネルギー");
		// colNameList.add("表示栄養成分：たんぱく質");
		// colNameList.add("表示栄養成分：脂質");
		// colNameList.add("表示栄養成分：炭水化物");
		// colNameList.add("表示栄養成分：ナトリウム");
		// colNameList.add("表示栄養成分：灰分");
		// colNameList.add("表示栄養成分：カリウム");
		// colNameList.add("表示栄養成分：カルシウム");
		// colNameList.add("表示栄養成分：マグネシウム");
		// colNameList.add("表示栄養成分：リン");
		// colNameList.add("表示栄養成分：鉄");
		// colNameList.add("表示栄養成分：亜鉛");
		// colNameList.add("表示栄養成分：銅");
		// colNameList.add("表示栄養成分：マンガン");
		// colNameList.add("表示栄養成分：ビタミンＡ");
		// colNameList.add("表示栄養成分：レチノール");
		// colNameList.add("表示栄養成分：α－カロテン");
		// colNameList.add("表示栄養成分：β－カロテン");
		// colNameList.add("表示栄養成分：クリプトキサンチン");
		// colNameList.add("表示栄養成分：β－カロテン当量");
		// colNameList.add("表示栄養成分：レチノール当量");
		// colNameList.add("表示栄養成分：ビタミンＤ");
		// colNameList.add("表示栄養成分：ビタミンＥ");
		// colNameList.add("表示栄養成分：α－トコフェロール");
		// colNameList.add("表示栄養成分：β－トコフェロール");
		// colNameList.add("表示栄養成分：γ－トコフェロール");
		// colNameList.add("表示栄養成分：δ－トコフェロール");
		// colNameList.add("表示栄養成分：ビタミンＫ");
		// colNameList.add("表示栄養成分：ビタミンＢ１");
		// colNameList.add("表示栄養成分：ビタミンＢ２");
		// colNameList.add("表示栄養成分：ナイアシン");
		// colNameList.add("表示栄養成分：ビタミンＢ６");
		// colNameList.add("表示栄養成分：ビタミンＢ１２");
		// colNameList.add("表示栄養成分：葉酸");
		// colNameList.add("表示栄養成分：パントテン酸");
		// colNameList.add("表示栄養成分：ビタミンＣ");
		// colNameList.add("表示栄養成分：飽和脂肪酸");
		// colNameList.add("表示栄養成分：一価不飽和脂肪酸");
		// colNameList.add("表示栄養成分：多価不飽和脂肪酸");
		// colNameList.add("表示栄養成分：コレステロール");
		// colNameList.add("表示栄養成分：水溶性食物繊維");
		// colNameList.add("表示栄養成分：不溶性食物繊維");
		// colNameList.add("表示栄養成分：食物繊維総量");
		// colNameList.add("表示栄養成分：糖質");
		// colNameList.add("表示栄養成分：食塩相当量");
		// colNameList.add("表示栄養成分：ショ糖");
		// colNameList.add("表示栄養成分：クロム");
		// colNameList.add("表示栄養成分：セレン");
		// colNameList.add("表示栄養成分：ヨウ素");
		// colNameList.add("表示栄養成分：ビオチン");
		// colNameList.add("表示栄養成分：糖類");

		/*******************************
		 * 表示１
		 *******************************/
		colNameList.add("容器材質表示の有無");
		colNameList.add("使用資材");
		colNameList.add("使用資材（部位名）");
		colNameList.add("製造年月日の表示有無");
		colNameList.add("賞味期限・消費期限の表示有無");
		colNameList.add("原産国コード");
		colNameList.add("原産国");
		colNameList.add("一括表示の有無");
		colNameList.add("一括表示：名称区分");
		colNameList.add("一括表示：名称");
		colNameList.add("一括表示：原材料名");
		colNameList.add("一括表示：内容量");
		colNameList.add("内容量表示（カナ）");
		colNameList.add("一括表示：固形量");
		colNameList.add("一括表示：内容総量");
		colNameList.add("一括表示：保存方法");
		colNameList.add("一括表示：原料原産地名");

		/*******************************
		 * 表示２
		 *******************************/
		// colNameList.add("一括表示：使用上の注意");
		// colNameList.add("一括表示：使用方法");
		// colNameList.add("一括表示：殺菌方法");
		// colNameList.add("一括表示：凍結前加熱の有無");
		// colNameList.add("一括表示：加熱調理の必要性");
		// colNameList.add("一括表示：でん粉含有量");
		// colNameList.add("一括表示：無脂乳固形分");
		// colNameList.add("一括表示：乳脂肪分");
		// colNameList.add("一括表示：期限");
		// colNameList.add("一括表示：その他表示");
		// colNameList.add("産地表示対象原材料の有無");
		// colNameList.add("産地表示対象原材料の名称");
		// colNameList.add("産地表示対象原材料の産地");
		// colNameList.add("対象原材料に占める表示産地原材料の割合");

		for (String colName : colNameList) {
			this.fdbInfoMap.put(colName, rs.getString(colName));
		}
	}
}
