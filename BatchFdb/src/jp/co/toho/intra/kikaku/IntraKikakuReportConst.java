package jp.co.toho.intra.kikaku;

import java.util.Map;

import jp.co.toho.fdbFoodInfo.FdbItfData;
import jp.co.toho.fdbFoodInfo.FdbShohinData;

/**
 * 規格書作成用定数クラス(イントラ専用)
 *
 * @version 10.9.9 新規作成 By 鈴木
 * @version 14.7.8 アレルゲン項目追加 By 鈴木
 * @version 15.7.13 商品特徴(フル)項目追加 By 森川
 * @version 21.5.10 No.244 食の安心で規格書のDLができない by tamura
 */
public class IntraKikakuReportConst {
	/**********************************************************************
	 規格書のデータ番号
	***********************************************************************/
	// 商品情報
	public static final int cSHN_SEQ_MKCD_KBN                 = 3;	// メーカーコード区分
	public static final int cSHN_SEQ_SHNCD_SHBT               = 15;	// 商品コード種別
	public static final int cSHN_SEQ_SRC_FLG                  = 16;	// ソースマーキングの有無
	public static final int cSHN_SEQ_HTSKBT_KBN               = 17;	// 標準・短縮識別区分
	public static final int cSHN_SEQ_HSSKBT_KBN               = 18;	// 単品（個装）・集合包装識別区分
	public static final int cSHN_SEQ_UCWKRC_KBN               = 19;	// 内訳レコードの有無区分
	public static final int cSHN_SEQ_UCWKRC_FLG               = 20;	// 内訳レコード登録完了フラグ
	public static final int cSHN_SEQ_SHBTSKBT_KBN             = 21;	// 商品種別識別区分
	public static final int cSHN_SEQ_HZNONDKBN                = 27;	// 保存時温度帯区分
	public static final int cSHN_SEQ_SHMSHH_KBN               = 30;	// 賞味・消費区分
	public static final int cSHN_SEQ_HSHSHKKNTNI              = 32;	// 品質保証期間単位
	public static final int cSHN_SEQ_SHNTKCHFULL = 42;	// 商品特徴(フル)
	public static final int cSHN_SEQ_YNY_KBN                  = 45;	// 輸入国産区分
	public static final int cSHN_SEQ_TRKNIY_KBN               = 46;	// 登録内容区分
	public static final int cSHN_SEQ_KNRN_KBN                 = 47;	// 関連商品区分
	public static final int cSHN_SEQ_PBNB_BNRI                = 50;	// PB/NB 分類コード
	public static final int cSHN_SEQ_HNBICHNL                 = 52;	// 販売チャンネル
	public static final int cSHN_SEQ_MKSHKTNI                 = 56;	// メーカー出荷単位
	public static final int cSHN_SEQ_TNTHBTNI_FLG             = 57;	// 店頭販売単位フラグ
	public static final int cSHN_SEQ_BTRYTNI_FLG              = 58;	// 物流単位フラグ
	public static final int cSHN_SEQ_KSITNI_FLG               = 59;	// 決済単位フラグ
	public static final int cSHN_SEQ_FTIKN_KBN                = 60;	// 定貫/不定貫フラグ
	public static final int cSHN_SEQ_TRATKCHI_KBN             = 62;	// 取り扱い注意（危険物等）区分
	public static final int cSHN_SEQ_SHN_KNJ_L                = 79;  // 商品名・長
	public static final int cSHN_SEQ_UPDNIY                   = 88;	// 変更内容
	public static final int cSHN_SEQ_IFDBKYK_KBN              = 89;	// 登録許可区分
	public static final int cSHN_SEQ_SHHZKBN                  = 94;	// 消費税区分
	public static final int cSHN_SEQ_KBOKURPRC_KBN            = 97;	// メーカー希望小売価格区分
	public static final int cSHN_SEQ_KBOKURPRCTTL_KBN         = 98;	// メーカー希望小売価格本体総額区分
	public static final int cSHN_SEQ_JKNTNI                   = 112;	// 条件単位
	public static final int cSHN_SEQ_SHRISKBT_KBN             = 114;	// 酒類識別区分
	public static final int cSHN_SEQ_WINECOL                  = 118;	// ワインカラー
	public static final int cSHN_SEQ_WINEBRI                  = 120;	// ワイン分類
	public static final int cSHN_SEQ_SHRIAJBRI                = 127;	// 酒類味分類
	public static final int cSHN_SEQ_SSHNTNDKBN               = 132;	// 清酒濃淡度区分
	public static final int cSHN_SEQ_YSHBRI                   = 133;	// 洋酒分類
	public static final int cSHN_SEQ_CHRHH_KBN                = 134;	// 調理方法有無区分
	public static final int cSHN_SEQ_CHR_FRY                  = 135;	// 揚げる
	public static final int cSHN_SEQ_CHR_MICROWAVE            = 136;	// 電子レンジ
	public static final int cSHN_SEQ_CHR_FRYPAN               = 137;	// フライパン
	public static final int cSHN_SEQ_CHR_CNV_OVEN             = 138;	// コンベクションオーブン
	public static final int cSHN_SEQ_CHR_YSN                  = 139;	// 湯煎
	public static final int cSHN_SEQ_CHR_MS                   = 140;	// 蒸す
	public static final int cSHN_SEQ_CHR_NR                   = 141;	// 煮る
	public static final int cSHN_SEQ_CHR_OVEN_TST             = 142;	// オーブントースター
	public static final int cSHN_SEQ_CHR_SZN_THAW             = 143;	// 自然解凍
	public static final int cSHN_SEQ_CHR_RYSI_THAW            = 144;	// 流水解凍
	public static final int cSHN_SEQ_CHR_RIZK_THAW            = 145;	// 冷蔵庫解凍
	public static final int cSHN_SEQ_CHR_KSHK                 = 146;	// 希釈
	public static final int cSHN_SEQ_BRJRY_KTI                = 148;	// 原形バラ単位の重量規定
	public static final int cSHN_SEQ_HNST_HJZI_FLG            = 168;	// 品質保持剤の有無
	public static final int cSHN_SEQ_YK_TKTI_SIBI_HYJ         = 169;	// 有機・特定栽培表示
	public static final int cSHN_SEQ_BYSH_FOOD                = 171;	// 病者用食品
	public static final int cSHN_SEQ_JNYP_MILK                = 172;	// 妊産婦、授乳婦用調製粉乳
	public static final int cSHN_SEQ_NYYJ_MILK                = 173;	// 乳幼児用調製粉乳
	public static final int cSHN_SEQ_KRSH_FOOD                = 174;	// 高齢者用食品
	public static final int cSHN_SEQ_TKTI_HKN_FOOD            = 175;	// 特定保健用食品
	public static final int cSHN_SEQ_EIY_KN_FOOD = 176;	// 栄養機能食品
	public static final int cSHN_SEQ_JSH_KNSST_FLG            = 185;	// 自社検査室の有無
	public static final int cSHN_SEQ_ALRGN_01_WHEAT           = 187;	// アレルギー物質：小麦
	public static final int cSHN_SEQ_ALRGN_02_BUCKWHEAT       = 188;	// アレルギー物質：そば
	public static final int cSHN_SEQ_ALRGN_03_EGG             = 189;	// アレルギー物質：卵
	public static final int cSHN_SEQ_ALRGN_04_MILK            = 190;	// アレルギー物質：乳
	public static final int cSHN_SEQ_ALRGN_05_PEANUT          = 191;	// アレルギー物質：落花生
	public static final int cSHN_SEQ_SISHIK_ALRGN_KKN         = 192;	// 推奨以下のアレルギー物質確認実施
	public static final int cSHN_SEQ_ALRGN_06_ABALONE         = 193;	// アレルギー物質：あわび
	public static final int cSHN_SEQ_ALRGN_07_SQUID           = 194;	// アレルギー物質：いか
	public static final int cSHN_SEQ_ALRGN_08_SALMONROE       = 195;	// アレルギー物質：いくら
	public static final int cSHN_SEQ_ALRGN_09_SHRIMP          = 196;	// アレルギー物質：えび
	public static final int cSHN_SEQ_ALRGN_10_ORANGE          = 197;	// アレルギー物質：オレンジ
	public static final int cSHN_SEQ_ALRGN_11_CRAB            = 198;	// アレルギー物質：かに
	public static final int cSHN_SEQ_ALRGN_12_KIWI            = 199;	// アレルギー物質：キウイフルーツ
	public static final int cSHN_SEQ_ALRGN_13_BEEF            = 200;	// アレルギー物質：牛肉
	public static final int cSHN_SEQ_ALRGN_14_WALNUT          = 201;	// アレルギー物質：くるみ
	public static final int cSHN_SEQ_ALRGN_15_SALMON          = 202;	// アレルギー物質：さけ
	public static final int cSHN_SEQ_ALRGN_16_MACKEREL        = 203;	// アレルギー物質：さば
	public static final int cSHN_SEQ_ALRGN_17_SOYBEAN         = 204;	// アレルギー物質：大豆
	public static final int cSHN_SEQ_ALRGN_18_CHICKEN         = 205;	// アレルギー物質：鶏肉
	public static final int cSHN_SEQ_ALRGN_19_PORK            = 206;	// アレルギー物質：豚肉
	public static final int cSHN_SEQ_ALRGN_20_MATSUTAKE       = 207;	// アレルギー物質：まつたけ
	public static final int cSHN_SEQ_ALRGN_21_PEACH           = 208;	// アレルギー物質：もも
	public static final int cSHN_SEQ_ALRGN_22_YAM             = 209;	// アレルギー物質：やまいも
	public static final int cSHN_SEQ_ALRGN_23_APPLE           = 210;	// アレルギー物質：りんご
	public static final int cSHN_SEQ_ALRGN_24_GELATIN         = 211;	// アレルギー物質：ゼラチン
	public static final int cSHN_SEQ_ALRGN_25_BANANA          = 212;	// アレルギー物質：バナナ
	public static final int cSHN_SEQ_ALRGN_26_SEAFOOD         = 213;	// アレルギー物質：魚介類
	public static final int cSHN_SEQ_GMO_KBN                  = 214;	// 主原料の遺伝子組み換え区分
	public static final int cSHN_SEQ_GMO_HYJ_FLG              = 215;	// 主原料の遺伝子組み換え表示の有無
	public static final int cSHN_SEQ_EIYSBN_BNSK_CAL_KBN_MAIN = 218;	// 分析・計算区分（栄養表示基準５項目）
	public static final int cSHN_SEQ_EIYSBN_BNSK_CAL_KBN_SUB  = 224;	// 分析・計算区分（栄養表示基準５項目以外）
	public static final int cSHN_SEQ_EIYSBN_HYJ_FLG           = 271;    // 栄養成分表示の有無
	public static final int cSHN_SEQ_HYJ_EIYSBN_BNSK_CAL_KBN  = 274;    // 分析・計算区分
	public static final int cSHN_SEQ_YK_ZIST_HYJ_FLG	      = 326;	// 容器材質表示の有無
	public static final int cSHN_SEQ_USE_MATERIAL             = 327;	// 使用部材名
	public static final int cSHN_SEQ_USE_MATERIAL_PART_NAME   = 328;	// 使用資材（部位名）
	public static final int cSHN_SEQ_USE_MATERIAL_MULTI       = 329;	// 使用資材（複合）
	public static final int cSHN_SEQ_SZ_YMD_HYJ_FLG           = 330;    // 製造年月日の表示有無
	public static final int cSHN_SEQ_SHM_SHH_HYJ_FLG          = 331;    // 賞味期限・消費期限の表示有無
	public static final int cSHN_SEQ_IKTHYJ_FLG               = 334;    // 一括表示の有無
	public static final int cSHN_SEQ_SNC_HYJ_GNZR_FLG         = 354;    // 産地表示対象原材料の有無
	public static final int cSHN_SEQ_RICE_TRACE_KBN           = 373;    // 米トレーサビリティ対象区分
	public static final int cSHN_SEQ_ALRGN_27_GOMA            = 377;    // アレルギー物質：ごま
	public static final int cSHN_SEQ_ALRGN_28_CASHEWNUT       = 378;    // アレルギー物質：カシューナッツ
	// ITF情報
	public static final int cITF_SEQ_MKCD_KBN                 = 1;	// メーカーコード区分
	public static final int cITF_SEQ_ITFCDSKBT_KBN            = 7;	// ＩＴＦコード識別区分
	public static final int cITF_SEQ_SRC_FLG                  = 8;	// ソースマーキングの有無
	public static final int cITF_SEQ_SHRISKBT_KBN             = 9;	// 酒類識別区分
	public static final int cITF_SEQ_PKCHS_KBN                = 28;	// パック（中装）包装区分
	public static final int cITF_SEQ_PKCHS_MKSHKTNI           = 35;	// パック（中装）メーカー出荷単位
	public static final int cITF_SEQ_PKCHS_INJFLG             = 36;	// パック（中装）印字フラグ
	public static final int cITF_SEQ_CSGS_MKSHKTNI            = 49;	// ケース（外装）メーカー出荷単位
	public static final int cITF_SEQ_CSGS_INJFLG              = 50;	// ケース（外装）印字フラグ
	public static final int cITF_SEQ_KRBH_MKSHKTNI            = 63;	// 梱（バンド掛・半裁品）メーカー出荷単位
	public static final int cITF_SEQ_KRBH_INJFLG              = 64;	// 梱（バンド掛・半裁品）印字フラグ
	public static final int cITF_SEQ_KRBH_KBN                 = 65;	// バンド掛・半裁品区分
	public static final int cITF_SEQ_PLTUSESRI                = 78;	// 使用パレット種類
	public static final int cITF_SEQ_PLT_MKSHKTNI             = 83;	// パレットメーカー出荷単位
	public static final int cITF_SEQ_PLT_INJFLG               = 84;	// パレット印字フラグ

    /**********************************************************************
	 商品情報
	***********************************************************************/
	// 定数定義・メーカーコード区分
	public static final String cMKCD_KBN_7  = "1";					// メーカーコード区分.7桁ＪＡＮメーカーコード
	public static final String cMKCD_KBN_9  = "2";					// メーカーコード区分.9桁ＪＡＮメーカーコード
	public static final String cMKCD_KBN_JAN  = "3";					// メーカーコード区分.JANメーカーコードなし
	public static String[] cMKCD_KBN_TXT = {"値が不正です", "7桁ＪＡＮメーカーコード", "9桁ＪＡＮメーカーコード", "JANメーカーコードなし"};
	public static String[] cMKCD_KBN_VAL = {"", cMKCD_KBN_7, cMKCD_KBN_9, cMKCD_KBN_JAN};

	// 定数定義・商品コード種別
	public static final String cSHNCD_SHBT_NONE = "0";					// 商品コード種別.共通商品コードなし
	public static final String cSHNCD_SHBT_JAN  = "1";					// 商品コード種別.ＪＡＮ
	public static final String cSHNCD_SHBT_EAN  = "2";					// 商品コード種別.ＥＡＮ
	public static final String cSHNCD_SHBT_UPC  = "3";					// 商品コード種別.ＵＰＣ
	public static String[] cSHNCD_SHBT_TXT = {"共通商品コードなし", "JAN", "EAN", "UPC"};
	public static String[] cSHNCD_SHBT_VAL = {cSHNCD_SHBT_NONE, cSHNCD_SHBT_JAN, cSHNCD_SHBT_EAN, cSHNCD_SHBT_UPC};

	// 定数定義・標準・短縮識別区分
	public static final String cHTSKBT_KBN_HJ = "1";					// 標準・短縮識別区分・標準コード
	public static final String cHTSKBT_KBN_TS = "2";					// 標準・短縮識別区分・短縮コード
	public static String[] cHTSKBT_KBN_TXT = {"値が不正です", "標準コード", "短縮コード"};
	public static String[] cHTSKBT_KBN_VAL = {"", cHTSKBT_KBN_HJ, cHTSKBT_KBN_TS};

	// 定数定義・単品（個装）・集合包装識別区分
	public static final String cHSSKBT_KBN_TP = "1";					// 単品（個装）・集合包装識別区分.単品（個装）
	public static final String cHSSKBT_KBN_PK = "2";					// 単品（個装）・集合包装識別区分.パック（中装）
	public static final String cHSSKBT_KBN_CS = "3";					// 単品（個装）・集合包装識別区分.ケース（外装）
	public static final String cHSSKBT_KBN_ST = "4";					// 単品（個装）・集合包装識別区分.セット（ギフト商品）
	public static final String cHSSKBT_KBN_KR = "5";					// 単品（個装）・集合包装識別区分.梱（バンド掛・半裁品）
	public static final String cHSSKBT_KBN_PT = "6";					// 単品（個装）・集合包装識別区分.パレット
	public static String[] cHSSKBT_KBN_TXT = {"値が不正です", "単品（個装）", "パック（中装）", "ケース（外装）", "セット（ギフト商品）", "梱（バンド掛・半裁品）", "パレット"};
	public static String[] cHSSKBT_KBN_VAL = {"", cHSSKBT_KBN_TP, cHSSKBT_KBN_PK, cHSSKBT_KBN_CS, cHSSKBT_KBN_ST, cHSSKBT_KBN_KR, cHSSKBT_KBN_PT};

	// 定数定義・内訳レコードの有無区分
	public static final String cUCWKRC_KBN_OFF = "1";					// 内訳レコードの有無区分・無し
	public static final String cUCWKRC_KBN_ON  = "2";					// 内訳レコードの有無区分・有り
	public static String[] cUCWKRC_KBN_TXT = {"値が不正です", "内訳商品無し", "内訳商品有り"};
	public static String[] cUCWKRC_KBN_VAL = {"", cUCWKRC_KBN_OFF, cUCWKRC_KBN_ON};

	// 定数定義・内訳レコード登録完了フラグ
	public static final String cUCWKRC_FLG_ON  = "1";					// 内訳レコード登録完了フラグ・登録完了
	public static final String cUCWKRC_FLG_OFF = "2";					// 内訳レコード登録完了フラグ・登録未完了
	public static String[] cUCWKRC_FLG_TXT = {"値が不正です", "登録完了", "登録未完了"};
	public static String[] cUCWKRC_FLG_VAL = {"", cUCWKRC_FLG_ON, cUCWKRC_FLG_OFF};

	// 定数定義・商品種別識別区分
	public static final String cSHBTSKBT_KBN_TJS = "1";				// 商品種別識別区分.通常商品
	public static final String cSHBTSKBT_KBN_GTS = "2";				// 商品種別識別区分.ギフト商品
	public static final String cSHBTSKBT_KBN_GTK = "3";				// 商品種別識別区分.ギフト券
	public static final String cSHBTSKBT_KBN_GYS = "4";				// 商品種別識別区分.業務用商品
	public static final String cSHBTSKBT_KBN_KRY = "5";				// 商品種別識別区分.空容器
	public static final String cSHBTSKBT_KBN_SNT = "9";				// 商品種別識別区分.その他
	public static String[] cSHBTSKBT_KBN_TXT = {"値が不正です", "通常商品", "ギフト商品", "ギフト券", "業務用商品", "空容器", "値が不正です", "値が不正です", "値が不正です", "その他"};
	public static String[] cSHBTSKBT_KBN_VAL_DDL = {"", cSHBTSKBT_KBN_TJS, cSHBTSKBT_KBN_GTS, cSHBTSKBT_KBN_GTK, cSHBTSKBT_KBN_GYS, cSHBTSKBT_KBN_KRY, cSHBTSKBT_KBN_SNT};
	public static String[] cSHBTSKBT_KBN_TXT_DDL = {"", "通常商品", "ギフト商品", "ギフト券", "業務用商品", "空容器", "その他"};

	// 定数定義・保存時温度帯区分
	public static final String cHZNONDKBN_JO = "1";				// 保存時温度帯区分.常温
	public static final String cHZNONDKBN_RZ = "2";				// 保存時温度帯区分.冷蔵
	public static final String cHZNONDKBN_RT = "3";				// 保存時温度帯区分.冷凍
	public static final String cHZNONDKBN_CH = "4";				// 保存時温度帯区分.チルド
	public static final String cHZNONDKBN_CR = "5";				// 保存時温度帯区分.超冷凍
	public static final String cHZNONDKBN_RA = "6";				// 保存時温度帯区分.冷暗所
	public static final String cHZNONDKBN_ST = "9";				// 保存時温度帯区分.その他
	public static String[] cHZNONDKBN_TXT     = {"値が不正です", "常温", "冷蔵", "冷凍", "チルド", "超冷凍", "冷暗所", "値が不正です", "値が不正です", "その他"};
	public static String[] cHZNONDKBN_VAL_DDL = {"", cHZNONDKBN_JO, cHZNONDKBN_RZ, cHZNONDKBN_RT, cHZNONDKBN_CH, cHZNONDKBN_CR, cHZNONDKBN_RA, cHZNONDKBN_ST};
	public static String[] cHZNONDKBN_TXT_DDL = {"", "常温", "冷蔵", "冷凍", "チルド", "超冷凍", "冷暗所", "その他"};

	// 定数定義・賞味・消費区分
	public static final String cSHMSHH_KBN_SHM = "1"; // 賞味・消費区分.賞味期限対象
	public static final String cSHMSHH_KBN_SHH = "2"; // 賞味・消費区分.消費期限対象
	public static final String cSHMSHH_KBN_SIY = "3"; // 賞味・消費区分.使用期限・品質保証期限対象
	public static String[] cSHMSHH_KBN_TXT = { "値が不正です", "賞味期限対象", "消費期限対象", "使用期限・品質保証期限対象" };
	public static String[] cSHMSHH_KBN_VAL = { "", cSHMSHH_KBN_SHM, cSHMSHH_KBN_SHH, cSHMSHH_KBN_SIY };

	// 定数定義・品質保証期間単位
	public static final String cHSHSHKKNTNI_YE = "YE";				// 品質保証期間単位.年
	public static final String cHSHSHKKNTNI_MT = "MT";				// 品質保証期間単位.月
	public static final String cHSHSHKKNTNI_DA = "DA";				// 品質保証期間単位.日
	public static final String cHSHSHKKNTNI_HR = "HR";				// 品質保証期間単位.時
	public static String[] cHSHSHKKNTNI_VAL_DDL = {"", cHSHSHKKNTNI_YE, cHSHSHKKNTNI_MT, cHSHSHKKNTNI_DA, cHSHSHKKNTNI_HR};
	public static String[] cHSHSHKKNTNI_TXT_DDL = {"", "年", "月", "日", "時"};

	// 定数定義・輸入国産区分
	public static final String cYNY_KBN_YNY = "1";				// 輸入国産区分・輸入
	public static final String cYNY_KBN_KKS = "2";				// 輸入国産区分・国産
	public static String[] cYNY_KBN_TXT = {"値が不正です", "輸入", "国産"};
	public static String[] cYNY_KBN_VAL = {"", cYNY_KBN_YNY, cYNY_KBN_KKS};

	// 定数定義・登録内容区分
	public static final String cTRKNIY_KBN_NEW    = "1";				// 登録内容区分.新製品
	public static final String cTRKNIY_KBN_RENEW  = "2";				// 登録内容区分.リニューアル
	public static final String cTRKNIY_KBN_TKTI   = "3";				// 登録内容区分.特定目的商品
	public static final String cTRKNIY_KBN_KSN = "4"; // 登録内容区分.既存製品
	public static String[] cTRKNIY_KBN_TXT = { "値が不正です", "新製品", "リニューアル", "特定目的商品", "既存製品" };
	public static String[] cTRKNIY_KBN_VAL = { "", cTRKNIY_KBN_NEW, cTRKNIY_KBN_RENEW, cTRKNIY_KBN_TKTI, cTRKNIY_KBN_KSN };

	// 定数定義・関連商品区分
	public static final String cKNRN_KBN_NONE = "1";				// 関連商品区分.無し
	public static final String cKNRN_KBN_HEI  = "2";				// 関連商品区分.併売
	public static final String cKNRN_KBN_SHU  = "3";				// 関連商品区分.終売
	public static String[] cKNRN_KBN_TXT = {"値が不正です", "無し", "併売", "終売"};
	public static String[] cKNRN_KBN_VAL = {"", cKNRN_KBN_NONE, cKNRN_KBN_HEI, cKNRN_KBN_SHU};

	// 定数定義・PB/NB 分類コード
	public static final String cPBNB_BNRI_NB = "1";				// PB/NB 分類コード.NB
	public static final String cPBNB_BNRI_PB = "2";				// PB/NB 分類コード.PB
	public static String[] cPBNB_BNRI_TXT = {"値が不正です", "NB", "PB"};
	public static String[] cPBNB_BNRI_VAL = {"", cPBNB_BNRI_NB, cPBNB_BNRI_PB};

	// 定数定義・販売チャンネル
	public static final String cHNBICHNL_A = "01";				// 販売チャンネル.全般
	public static final String cHNBICHNL_C = "02";				// 販売チャンネル.CVS
	public static final String cHNBICHNL_V = "03";				// 販売チャンネル.自販機用
	public static String[] cHNBICHNL_TXT = {"値が不正です", "全般", "CVS", "自販機用"};
	public static String[] cHNBICHNL_VAL = {"", cHNBICHNL_A, cHNBICHNL_C, cHNBICHNL_V};

	// 定数定義・店頭販売単位フラグ
	public static final String cTNTHBTNI_FLG_ON  = "1";				// 店頭販売単位フラグ.店頭販売単位である
	public static final String cTNTHBTNI_FLG_OFF = "2";				// 店頭販売単位フラグ.店頭販売単位ではない
	public static String[] cTNTHBTNI_FLG_TXT = {"値が不正です", "店頭販売単位である", "店頭販売単位ではない"};
	public static String[] cTNTHBTNI_FLG_VAL = {"", cTNTHBTNI_FLG_ON, cTNTHBTNI_FLG_OFF};

	// 定数定義・物流単位フラグ
	public static final String cBTRYTNI_FLG_ON  = "1";				// 物流単位フラグ.物流単位である
	public static final String cBTRYTNI_FLG_OFF = "2";				// 物流単位フラグ.物流単位ではない
	public static String[] cBTRYTNI_FLG_TXT = {"値が不正です", "物流単位である", "物流単位ではない"};
	public static String[] cBTRYTNI_FLG_VAL = {"", cBTRYTNI_FLG_ON, cBTRYTNI_FLG_OFF};

	// 定数定義・決済単位フラグ
	public static final String cKSITNI_FLG_ON  = "1";				// 決済単位フラグ.決済単位である
	public static final String cKSITNI_FLG_OFF = "2";				// 決済単位フラグ.決済単位ではない
	public static String[] cKSITNI_FLG_TXT = {"値が不正です", "決済単位である", "決済単位ではない"};
	public static String[] cKSITNI_FLG_VAL = {"", cKSITNI_FLG_ON, cKSITNI_FLG_OFF};

	// 定数定義・定貫/不定貫フラグ
	public static final String cFTIKN_KBN_ON  = "1";				// 定貫/不定貫フラグ.定貫
	public static final String cFTIKN_KBN_OFF = "2";				// 定貫/不定貫フラグ.不定貫
	public static String[] cFTIKN_KBN_TXT = {"値が不正です", "定貫", "不定貫"};
	public static String[] cFTIKN_KBN_VAL = {"", cFTIKN_KBN_ON, cFTIKN_KBN_OFF};

	// 定数定義・取り扱い注意（危険物等）区分
	public static final String cTRATKCHI_KBN_ON  = "Y";				// 取り扱い注意（危険物等）区分.取り扱いに注意要
	public static final String cTRATKCHI_KBN_OFF = "N";				// 取り扱い注意（危険物等）区分.取り扱いに注意不要
	public static String[] cTRATKCHI_KBN_VAL_DDL = {"", cTRATKCHI_KBN_OFF, cTRATKCHI_KBN_ON};
	public static String[] cTRATKCHI_KBN_TXT_DDL = {"", "取り扱いに注意不要", "取り扱いに注意要"};

	// 定数定義・消費税区分
	public static final String cSHHZKBN_TS = "1";				// 消費税区分.課税対象
	public static final String cSHHZKBN_MN = "2";				// 消費税区分.免税
	public static final String cSHHZKBN_HK = "8";				// 消費税区分.非課税
	public static final String cSHHZKBN_FK = "9";				// 消費税区分.不課税
	public static String[] cSHHZKBN_TXT     = {"値が不正です", "課税対象", "免税", "値が不正です", "値が不正です", "値が不正です", "値が不正です", "値が不正です", "非課税", "不課税"};
	public static String[] cSHHZKBN_VAL_DDL = {"", cSHHZKBN_TS, cSHHZKBN_MN, cSHHZKBN_HK, cSHHZKBN_FK};
	public static String[] cSHHZKBN_TXT_DDL = {"", "課税対象", "免税", "非課税", "不課税"};

	// 定数定義・消費税率
	//public static final decimal cSHHZRT_VAL = (decimal)5.0;	// 消費税率

	// 定数定義・tax agency code
	public static final String cTAX_CD = "J01";				// tax agency code

	// 定数定義・メーカー希望小売価格区分
	public static final String cKBOKURPRC_KBN_OP = "00";				// メーカー希望小売価格区分.オープン
	public static final String cKBOKURPRC_KBN_KB = "01";				// メーカー希望小売価格区分.メーカー希望小売価格
	public static String[] cKBOKURPRC_KBN_TXT     = {"オープン", "メーカー希望小売価格"};
	public static String[] cKBOKURPRC_KBN_VAL     = {cKBOKURPRC_KBN_OP, cKBOKURPRC_KBN_KB};
	public static String[] cKBOKURPRC_KBN_TXT_DDL = {"", "オープン", "メーカー希望小売価格"};
	public static String[] cKBOKURPRC_KBN_VAL_DDL = {"", cKBOKURPRC_KBN_OP, cKBOKURPRC_KBN_KB};

	// 定数定義・メーカー希望小売価格本体総額区分
	public static final String cKBOKURPRCTTL_KBN_SG = "1";				// メーカー希望小売価格本体総額区分.総額
	public static final String cKBOKURPRCTTL_KBN_HT = "2";				// メーカー希望小売価格本体総額区分.本体
	public static String[] cKBOKURPRCTTL_KBN_TXT = {"値が不正です", "総額", "本体"};
	public static String[] cKBOKURPRCTTL_KBN_VAL = {"", cKBOKURPRCTTL_KBN_SG, cKBOKURPRCTTL_KBN_HT};

	// 定数定義・ワインカラー
	public static final String cWINECOL_RED   = "1";				// ワインカラー.赤
	public static final String cWINECOL_WHITE = "2";				// ワインカラー.白
	public static final String cWINECOL_ROSE  = "3";				// ワインカラー.ロゼ
	public static String[] cWINECOL_TXT = {"値が不正です", "赤", "白", "ロゼ"};
	public static String[] cWINECOL_VAL = {"", cWINECOL_RED, cWINECOL_WHITE, cWINECOL_ROSE};

	// 定数定義・ワイン分類
	public static final String cWINEBRI_F = "01";				// ワイン分類.フルボディ
	public static final String cWINEBRI_M = "02";				// ワイン分類.ミディアムボディ
	public static final String cWINEBRI_L = "03";				// ワイン分類.ライトボディ
	public static String[] cWINEBRI_TXT = {"値が不正です", "フルボディ", "ミディアムボディ", "ライトボディ"};
	public static String[] cWINEBRI_VAL = {"", cWINEBRI_F, cWINEBRI_M, cWINEBRI_L};

	// 定数定義・酒類味分類
	public static final String cSHRIAJBRI_A  = "01";				// 酒類味分類.甘口
	public static final String cSHRIAJBRI_YA = "02";				// 酒類味分類.やや甘口
	public static final String cSHRIAJBRI_C  = "03";				// 酒類味分類.中口
	public static final String cSHRIAJBRI_YK = "04";				// 酒類味分類.やや辛口
	public static final String cSHRIAJBRI_K  = "05";				// 酒類味分類.辛口
	public static String[] cSHRIAJBRI_TXT = {"値が不正です", "甘口", "やや甘口", "中口", "やや辛口", "辛口"};
	public static String[] cSHRIAJBRI_VAL = {"", cSHRIAJBRI_A, cSHRIAJBRI_YA, cSHRIAJBRI_C, cSHRIAJBRI_YK, cSHRIAJBRI_K};

	// 定数定義・清酒濃淡度区分
	public static final String cSSHNTNDKBN_T  = "01";				// 清酒濃淡度区分.淡麗
	public static final String cSSHNTNDKBN_YT = "02";				// 清酒濃淡度区分.やや淡麗
	public static final String cSSHNTNDKBN_F  = "03";				// 清酒濃淡度区分.普通
	public static final String cSSHNTNDKBN_YN = "04";				// 清酒濃淡度区分.やや濃醇
	public static final String cSSHNTNDKBN_N  = "05";				// 清酒濃淡度区分.濃醇
	public static String[] cSSHNTNDKBN_TXT = {"値が不正です", "淡麗", "やや淡麗", "普通", "やや濃醇", "濃醇"};
	public static String[] cSSHNTNDKBN_VAL = {"", cSSHNTNDKBN_T, cSSHNTNDKBN_YT, cSSHNTNDKBN_F, cSSHNTNDKBN_YN, cSSHNTNDKBN_N};

	// 定数定義・洋酒分類
	public static final String cYSHBRI_M = "01";				// 洋酒分類.モルト
	public static final String cYSHBRI_G = "02";				// 洋酒分類.グレーン
	public static final String cYSHBRI_B = "03";				// 洋酒分類.ブレンディッド
	public static String[] cYSHBRI_TXT = {"値が不正です", "モルト", "グレーン", "ブレンディッド"};
	public static String[] cYSHBRI_VAL = {"", cYSHBRI_M, cYSHBRI_G, cYSHBRI_B};

	// 定数定義・変更内容
	public static final String cUPDNIY_SHNNM = "1";				// 変更内容.商品名
	public static final String cUPDNIY_KKK   = "2";				// 変更内容.価格
	public static final String cUPDNIY_RYO   = "3";				// 変更内容.容量
	public static final String cUPDNIY_YOKI  = "4";				// 変更内容.容器
	public static final String cUPDNIY_ZORYO = "5";				// 変更内容.増量
	public static final String cUPDNIY_KEIHN = "6";				// 変更内容.景品付き
	public static final String cUPDNIY_CAMP  = "7";				// 変更内容.キャンペーン
	public static final String cUPDNIY_ETC   = "8";				// 変更内容.その他
	public static String[] cUPDNIY_TXT = {"値が不正です", "商品名", "価格", "容量", "容器", "増量", "景品付き", "キャンペーン", "その他"};
	public static String[] cUPDNIY_VAL = {"", cUPDNIY_SHNNM, cUPDNIY_KKK, cUPDNIY_RYO, cUPDNIY_YOKI, cUPDNIY_ZORYO, cUPDNIY_KEIHN, cUPDNIY_CAMP, cUPDNIY_ETC};

	// 定数定義・IF/DB 登録許可区分
	public static final String cIFDBKYK_KBN_ON   = "0";				// IF/DB 登録許可区分.登録を許可する
	public static final String cIFDBKYK_KBN_OFF  = "1";				// IF/DB 登録許可区分.登録を許可しない
	public static String[] cIFDBKYK_KBN_TXT = {"登録を許可する", "登録を許可しない"};
	public static String[] cIFDBKYK_KBN_VAL_DDL = {"", cIFDBKYK_KBN_ON, cIFDBKYK_KBN_OFF};
	public static String[] cIFDBKYK_KBN_TXT_DDL = {"", "登録を許可する", "登録を許可しない"};

	// 定数定義・調理方法有無区分
	public static final String cCHRHH_KBN_OFF    = "0";				// 調理方法有無区分.該当なし
	public static final String cCHRHH_KBN_ON     = "1";				// 調理方法有無区分.調理方法がある
	public static String[] cCHRHH_KBN_TXT = {"該当なし", "調理方法がある"};
	public static String[] cCHRHH_KBN_VAL_DDL = {"", cCHRHH_KBN_OFF, cCHRHH_KBN_ON};
	public static String[] cCHRHH_KBN_TXT_DDL = {"", "該当なし", "調理方法がある"};

	// 定数定義・原形バラ単位の重量規定
	public static final String cBRJRY_KTI_ON     = "1";				// 原形バラ単位の重量規定.規定あり
	public static final String cBRJRY_KTI_OFF    = "2";				// 原形バラ単位の重量規定.規定なし
	public static String[] cBRJRY_KTI_TXT = {"値が不正です", "規定あり", "規定なし"};
	public static String[] cBRJRY_KTI_VAL = {"", cBRJRY_KTI_ON, cBRJRY_KTI_OFF};

	// 定数定義・アレルギー物質
	public static final String cALRGN_DEFAULT    = "0";				// アレルギー物質.未入力（初期値）
	public static final String cALRGN_CONTAIN    = "1";				// アレルギー物質.含む
	public static final String cALRGN_FREE       = "2";				// アレルギー物質.含まない
	public static String[] cALRGN_TXT  = {"未入力", "含む", "含まない"};
	public static String[] cALRGN_MARK = {"－", "○", "×"};
	public static String[] cALRGN_VAL  = {cALRGN_DEFAULT, cALRGN_CONTAIN, cALRGN_FREE};
	public static String[] cALRGN_VAL_DDL = {"", cALRGN_DEFAULT, cALRGN_CONTAIN, cALRGN_FREE};
	public static String[] cALRGN_TXT_DDL = {"", "未入力", "含む", "含まない"};

	// 定数定義・推奨以下のアレルギー物質確認実施
	public static final String cALRGN_CHK_ALL    = "1";				// 推奨以下のアレルギー物質確認実施.全て実施
	public static final String cALRGN_CHK_PART   = "2";				// 推奨以下のアレルギー物質確認実施.一部実施
	public static final String cALRGN_CHK_NONE   = "9";				// 推奨以下のアレルギー物質確認実施.していない
	public static String[] cALRGN_CHK_TXT     = {"値が不正です", "全て実施", "一部実施", "", "", "", "", "", "", "していない"};
	public static String[] cALRGN_CHK_VAL_DDL = {"", cALRGN_CHK_ALL, cALRGN_CHK_PART, cALRGN_CHK_NONE};
	public static String[] cALRGN_CHK_TXT_DDL = {"", "全て実施", "一部実施", "していない"};

	// 定数定義・主原料の遺伝子組み換え区分
	public static final String cGMO_GMO          = "1";				// 主原料の遺伝子組み換え区分.ＧＭＯ
	public static final String cGMO_NONGMO       = "2";				// 主原料の遺伝子組み換え区分.ＮＯＮＧＭＯ
	public static final String cGMO_NOSEPARATED  = "3";				// 主原料の遺伝子組み換え区分.不分別
	public static final String cGMO_NOTARGET     = "4";				// 主原料の遺伝子組み換え区分.対象外
	public static String[] cGMO_TXT = {"値が不正です", "ＧＭＯ", "ＮＯＮＧＭＯ", "不分別", "対象外"};
	public static String[] cGMO_RPTTXT = {"値が不正です", "あり", "なし", "不分別", "対象外"};
	public static String[] cGMO_VAL = {"", cGMO_GMO, cGMO_NONGMO, cGMO_NOSEPARATED, cGMO_NOTARGET};

	// 定数定義・分析値区分
	public static final String cANALYZE_KBN_ANA  = "1";				// 分析値区分.分析値
	public static final String cANALYZE_KBN_CAL  = "2";				// 分析値区分.計算値
	public static String[] cANALYZE_KBN_TXT = {"値が不正です", "分析値", "計算値"};
	public static String[] cANALYZE_KBN_VAL = {"", cANALYZE_KBN_ANA, cANALYZE_KBN_CAL};

	// 定数定義・有無
	// ・産地表示対象原材料の有無
	// ・自社検査室の有無
	// ・容器材質表示の有無
	// ・製造年月日の表示有無
	// ・賞味期限・消費期限の表示有無
	// ・一括表示の有無
	// ・産地表示対象原材料の有無
	// ・品質保持剤の有無
	// ・自社検査室の有無
	public static final String cUMU_KBN_ON  = "1";				// あり
	public static final String cUMU_KBN_OFF = "2";				// なし
	public static String[] cUMU_KBN_TXT = {"値が不正です", "あり", "なし"};
	public static String[] cUMU_KBN_VAL = {"", cUMU_KBN_ON, cUMU_KBN_OFF};

	// 定数定義・有機・特定栽培表示
	public static final String cYKTKTISIBI_NONE = "1";				// 有機・特定栽培表示.なし
	public static final String cYKTKTISIBI_YJAS = "2";				// 有機・特定栽培表示.有機ＪＡＳマーク商品
	public static final String cYKTKTISIBI_YGNR = "3";				// 有機・特定栽培表示.有機原材料使用商品
	public static String[] cYKTKTISIBI_TXT = {"値が不正です", "なし", "有機ＪＡＳマーク商品", "有機原材料使用商品"};
	public static String[] cYKTKTISIBI_VAL = {"", cYKTKTISIBI_NONE, cYKTKTISIBI_YJAS, cYKTKTISIBI_YGNR};

	// 定数定義・該当
	// ・病者用食品
	// ・妊産婦、授乳婦用調製粉乳
	// ・乳幼児用調製粉乳
	// ・高齢者用食品
	// ・特定保健用食品
	// ・栄養機能食品
	public static final String cGT_KBN_ON  = "1";				// あり
	public static final String cGT_KBN_OFF = "2";				// なし
	public static String[] cGT_KBN_TXT  = {"値が不正です", "該当する", "該当しない"};
	public static String[] cGT_KBN_VAL  = {"", cGT_KBN_ON, cGT_KBN_OFF};

	// 定数定義・調理方法
	public static final String cCHRHH_ON_VAL = "1";				// 調理方法.該当
	public static final String cCHRHH_ON_TXT = "該当";				// 調理方法.該当
	public static String[] cCHRHH_VAL_DDL = {"", cCHRHH_ON_VAL};
	public static String[] cCHRHH_TXT_DDL = {"", cCHRHH_ON_TXT};

	// 定数定義・条件単位
	public static final String cJKNTNI_P         = "0";				// 条件単位.％
	public static final String cJKNTNI_C         = "1";				// 条件単位.ケース
	public static final String cJKNTNI_B         = "2";				// 条件単位.バラ
	public static String[] cJKNTNI_TXT = {"％", "ケース", "バラ"};
	public static String[] cJKNTNI_VAL_DDL = {"", cJKNTNI_P, cJKNTNI_C, cJKNTNI_B};
	public static String[] cJKNTNI_TXT_DDL = {"", "％", "ケース", "バラ"};

	// 定数定義・共通区分(123)									//  S59           S69   S70
	public static final String cCOM_KBN123_1     = "1";				// 赤、  新製品、      無し
	public static final String cCOM_KBN123_2     = "2";				// 白、  リニューアル、併売
	public static final String cCOM_KBN123_3     = "3";				// ロゼ、特定目的商品、終売

	// 定数定義・米トレーサビリティ対象区分
	public static final String cRICE_TRACE_KBN_DEFAULT       = "0";	// 米トレーサビリティ対象区分.未入力（初期値）
	public static final String cRICE_TRACE_KBN_TAISHOUGAI    = "1";	// 米トレーサビリティ対象区分.対象外
	public static final String cRICE_TRACE_KBN_TAISHOU       = "2";	// 米トレーサビリティ対象区分.対象
	public static final String cRICE_TRACE_KBN_TAISHOU_SET	= "3";	// 米トレーサビリティ対象区分.対象(セット品)
	public static String[] cRICE_TRACE_KBN_TXT = {"未入力", "対象外", "対象", "対象(セット品)"};

	/**********************************************************************
	 ITF情報
	***********************************************************************/

	// 定数定義・ITFコード識別区分
	public static final String cITFCDSKBT_KBN_14 = "1";				// ITFコード識別区分.ＩＴＦコード14桁
	public static final String cITFCDSKBT_KBN_16 = "2";				// ITFコード識別区分.ＩＴＦコード16桁
	public static String[] cITFCDSKBT_KBN_TXT = {"値が不正です", "ＩＴＦコード14桁", "ＩＴＦコード16桁"};
	public static String[] cITFCDSKBT_KBN_VAL = {"", cITFCDSKBT_KBN_14, cITFCDSKBT_KBN_16};

	// 定数定義・パック（中装）包装区分
	public static final String cPKCHSKBN_UB = "01";					// パック（中装）包装区分.内箱
	public static final String cPKCHSKBN_FK = "02";					// パック（中装）包装区分.袋
	public static final String cPKCHSKBN_SP = "03";					// パック（中装）包装区分.ｼｭﾘﾝｸﾊﾟｯｸ
	public static final String cPKCHSKBN_CC = "04";					// パック（中装）包装区分.ｹｰｽｶｯﾄ
	public static final String cPKCHSKBN_ST = "09";					// パック（中装）包装区分.その他
	public static String[] cPKCHS_KBN_TXT = {"値が不正です", "内箱", "袋", "ｼｭﾘﾝｸﾊﾟｯｸ", "ｹｰｽｶｯﾄ", "値が不正です", "値が不正です", "値が不正です", "値が不正です", "その他"};
	public static String[] cPKCHS_KBN_VAL_DDL = {"", cPKCHSKBN_UB, cPKCHSKBN_FK, cPKCHSKBN_SP, cPKCHSKBN_CC, cPKCHSKBN_ST};
	public static String[] cPKCHS_KBN_TXT_DDL = {"", "内箱", "袋", "ｼｭﾘﾝｸﾊﾟｯｸ", "ｹｰｽｶｯﾄ", "その他"};

	// 定数定義・バンド掛・半裁品区分
	public static final String cKRBHK_KBN_BAND = "1";					// バンド掛・半裁品区分・バンド掛
	public static final String cKRBHK_KBN_HNS  = "2";					// バンド掛・半裁品区分・半裁品
	public static String[] cKRBHK_KBN_TXT = {"値が不正です", "バンド掛", "半裁品"};
	public static String[] cKRBHK_KBN_VAL = {"", cKRBHK_KBN_BAND, cKRBHK_KBN_HNS};

	// 定数定義・印字フラグ
	public static final String cINJFLG_JAN  = "1";					// 印字フラグ.JAN
	public static final String cINJFLG_ITF  = "2";					// 印字フラグ.ITF
	public static final String cINJFLG_BOTH = "3";					// 印字フラグ.両方
	public static final String cINJFLG_NONE = "9";					// 印字フラグ.なし
	public static String[] cINJFLG_TXT = {"値が不正です", "JAN", "ITF", "両方", "値が不正です", "値が不正です", "値が不正です", "値が不正です", "値が不正です", "なし"};
	public static String[] cINJFLG_VAL_DDL = {"", cINJFLG_JAN, cINJFLG_ITF, cINJFLG_BOTH, cINJFLG_NONE};
	public static String[] cINJFLG_TXT_DDL = {"", "JAN", "ITF", "両方", "なし"};

	// 定数定義・使用パレット種類
	public static final String cPLTUSESRI_T11 = "1";					// 使用パレット種類.Ｔ－１１
	public static final String cPLTUSESRI_X   = "2";					// 使用パレット種類.１１００×９００
	public static final String cPLTUSESRI_T08 = "3";					// 使用パレット種類.Ｔ－８
	public static final String cPLTUSESRI_ST  = "9";					// 使用パレット種類.その他
	public static String[] cPLTUSESRI_TXT = {"値が不正です", "Ｔ－１１", "１１００×９００", "Ｔ－８", "値が不正です", "値が不正です", "値が不正です", "値が不正です", "値が不正です", "その他"};
	public static String[] cPLTUSESRI_VAL_DDL = {"", cPLTUSESRI_T11, cPLTUSESRI_X, cPLTUSESRI_T08, cPLTUSESRI_ST};
	public static String[] cPLTUSESRI_TXT_DDL = {"", "Ｔ－１１", "１１００×９００", "Ｔ－８", "その他"};

	// 定数定義・入数判定区分
	public static final String cIRIHNTI_KBN_NONE = "1";				// 入数判定区分.バンドなしケース
	public static final String cIRIHNTI_KBN_BAND = "2";				// 入数判定区分.バンド掛けケース
	public static String[] cIRIHNTI_KBN_TXT = {"値が不正です", "バンドなしケース", "バンド掛けケース"};

	/**********************************************************************
	 商品・ITF情報共通
	***********************************************************************/

	// 定数定義・ソースマーキングの有無
	public static final String cSRC_FLG_ON     = "1";					// ソースマーキングの有無・有り
	public static final String cSRC_FLG_OFF    = "2";					// ソースマーキングの有無・無し
	public static String[] cSRC_FLG_TXT = {"値が不正です", "ソースマーキング有り", "ソースマーキング無し"};
	public static String[] cSRC_FLG_RPTTXT = {"値が不正です", "ｿｰｽﾏｰｷﾝｸﾞ有", "ｿｰｽﾏｰｷﾝｸﾞ無"};
	public static String[] cSRC_FLG_VAL = {"", cSRC_FLG_ON, cSRC_FLG_OFF};

	// 定数定義・メーカー出荷単位
	public static final String cMKSHKTNI_ON     = "1";					// メーカー出荷単位（商品情報）.出荷単位である
	public static final String cMKSHKTNI_OFF    = "2";					// メーカー出荷単位（商品情報）.出荷単位ではない
	public static String[] cMKSHKTNI_TXT = {"値が不正です", "出荷単位である", "出荷単位ではない"};
	public static String[] cMKSHKTNI_VAL = {"", cMKSHKTNI_ON, cMKSHKTNI_OFF};

	// 定数定義・酒類識別区分
	public static final String cSHRISKBT_KBN_NONE = "0";				// 酒類識別区分・当該ケースに酒類を含まない
	public static final String cSHRISKBT_KBN_SKE  = "1";				// 酒類識別区分・当該ケースに酒類を含む
	public static String[] cSHRISKBT_KBN_TXT = {"当該ケースに酒類を含まない", "当該ケースに酒類を含む"};
	public static String[] cSHRISKBT_KBN_VAL = {cSHRISKBT_KBN_NONE, cSHRISKBT_KBN_SKE};

	// 定数定義・共通区分(01)									//      S53         S76  S100
	public static final String cCOM_KBN01_0 = "0";						// 酒類以外、許可する、  なし
	public static final String cCOM_KBN01_1 = "1";						// 酒類、    許可しない、ある

	// 定数定義・共通区分(12)									//   S7    S8   S10     S11   S50   S74  S123  S127    S172    S173  S227  S237   I36       I66
	public static final String cCOM_KBN12_1 = "1";						// 有り、標準、無し、完了、  輸入、ＮＢ、あり、あり、分析値、分析値、あり、ある、ある、バンド掛
	public static final String cCOM_KBN12_2 = "2";						// 無し、短縮、有り、未完了、国産、ＰＢ、なし、なし、計算値、計算値、なし、ない、ない、半裁品

	/**********************************************************************
	 画像情報
	***********************************************************************/
	// 定数定義・重なり形式
	public static final String cKSNRKSK_MG  = "1";				// 重なり形式.もぐり
	public static final String cKSNRKSK_KB  = "2";				// 重なり形式.かぶり
	public static final String cKSNRKSK_TJ  = "3";				// 重なり形式.通常
	public static String[] cKSNRKSK_KBN_TXT = {"値が不正です", "もぐり", "かぶり", "通常"};
	public static String[] cKSNRKSK_KBN_VAL = {"", cKSNRKSK_MG, cKSNRKSK_KB, cKSNRKSK_TJ};

	/**
	 * 規格書出力用の商品情報の文字列表現を取得する
	 * @param fdbShohinData FDB商品情報
	 * @param index インデックス
	 * @return 出力文字列
	 */
	public static String getShnOutputString(FdbShohinData fdbShohinData, int index) {
		String data = fdbShohinData.getDataShohin().get(index);
		if ((data == null) || (data.trim().equals(""))) {
			return null;
		}

		switch (index) {
		case cSHN_SEQ_MKCD_KBN:
			data = cMKCD_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_SHNCD_SHBT:
			data = cSHNCD_SHBT_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_SRC_FLG:
			data = cSRC_FLG_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_HTSKBT_KBN:
			data = cHTSKBT_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_HSSKBT_KBN:
			data = cHSSKBT_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_UCWKRC_KBN:
			data = cUCWKRC_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_UCWKRC_FLG:
			data = cUCWKRC_FLG_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_SHBTSKBT_KBN:
			data = cSHBTSKBT_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_HZNONDKBN:
			data = cHZNONDKBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_SHMSHH_KBN:
			data = cSHMSHH_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_HSHSHKKNTNI:
			for (int i=0; i<cHSHSHKKNTNI_VAL_DDL.length; i++) {
				if (data.equals(cHSHSHKKNTNI_VAL_DDL[i])) {
					data = cHSHSHKKNTNI_TXT_DDL[i];
					break;
				}
			}
			break;
		case cSHN_SEQ_YNY_KBN:
			data = cYNY_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_TRKNIY_KBN:
			data = cTRKNIY_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_KNRN_KBN:
			data = cKNRN_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_PBNB_BNRI:
			data = cPBNB_BNRI_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_HNBICHNL:
			data = cHNBICHNL_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_MKSHKTNI:
			data = cMKSHKTNI_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_TNTHBTNI_FLG:
			data = cTNTHBTNI_FLG_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_BTRYTNI_FLG:
			data = cBTRYTNI_FLG_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_KSITNI_FLG:
			data = cKSITNI_FLG_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_FTIKN_KBN:
			data = cFTIKN_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_TRATKCHI_KBN:
			for (int i=0; i<cTRATKCHI_KBN_VAL_DDL.length; i++) {
				if (data.equals(cTRATKCHI_KBN_VAL_DDL[i])) {
					data = cTRATKCHI_KBN_TXT_DDL[i];
					break;
				}
			}
			break;
		case cSHN_SEQ_UPDNIY:
			data = cUPDNIY_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_IFDBKYK_KBN:
			data = cIFDBKYK_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_SHHZKBN:
			data = cSHHZKBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_KBOKURPRC_KBN:
			data = cKBOKURPRC_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_KBOKURPRCTTL_KBN:
			data = cKBOKURPRCTTL_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_JKNTNI:
			data = cJKNTNI_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_SHRISKBT_KBN:
			if (data.equals(cSHRISKBT_KBN_NONE)) {
				data = "酒類以外";
			} else if (data.equals(cSHRISKBT_KBN_SKE)) {
				data = "酒類";
			} else {
				data = null;
			}
			break;
		case cSHN_SEQ_WINECOL:
			data = cWINECOL_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_WINEBRI:
			data = cWINEBRI_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_SHRIAJBRI:
			data = cSHRIAJBRI_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_SSHNTNDKBN:
			data = cSSHNTNDKBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_YSHBRI:
			data = cYSHBRI_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_CHRHH_KBN:
			data = cCHRHH_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_CHR_FRY:
		case cSHN_SEQ_CHR_MICROWAVE:
		case cSHN_SEQ_CHR_FRYPAN:
		case cSHN_SEQ_CHR_CNV_OVEN:
		case cSHN_SEQ_CHR_YSN:
		case cSHN_SEQ_CHR_MS:
		case cSHN_SEQ_CHR_NR:
		case cSHN_SEQ_CHR_OVEN_TST:
		case cSHN_SEQ_CHR_SZN_THAW:
		case cSHN_SEQ_CHR_RYSI_THAW:
		case cSHN_SEQ_CHR_RIZK_THAW:
		case cSHN_SEQ_CHR_KSHK:
			data = cCHRHH_TXT_DDL[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_BRJRY_KTI:
			data = cBRJRY_KTI_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_HNST_HJZI_FLG:
		case cSHN_SEQ_JSH_KNSST_FLG:
		case cSHN_SEQ_GMO_HYJ_FLG:
		case cSHN_SEQ_EIYSBN_HYJ_FLG:
		case cSHN_SEQ_YK_ZIST_HYJ_FLG:
		case cSHN_SEQ_SZ_YMD_HYJ_FLG:
		case cSHN_SEQ_SHM_SHH_HYJ_FLG:
		case cSHN_SEQ_IKTHYJ_FLG:
		case cSHN_SEQ_SNC_HYJ_GNZR_FLG:
			data = cUMU_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_YK_TKTI_SIBI_HYJ:
			data = cYKTKTISIBI_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_BYSH_FOOD:
		case cSHN_SEQ_JNYP_MILK:
		case cSHN_SEQ_NYYJ_MILK:
		case cSHN_SEQ_KRSH_FOOD:
		case cSHN_SEQ_TKTI_HKN_FOOD:
		case cSHN_SEQ_EIY_KN_FOOD:
			data = cGT_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_ALRGN_01_WHEAT:
		case cSHN_SEQ_ALRGN_02_BUCKWHEAT:
		case cSHN_SEQ_ALRGN_03_EGG:
		case cSHN_SEQ_ALRGN_04_MILK:
		case cSHN_SEQ_ALRGN_05_PEANUT:
		case cSHN_SEQ_ALRGN_06_ABALONE:
		case cSHN_SEQ_ALRGN_07_SQUID:
		case cSHN_SEQ_ALRGN_08_SALMONROE:
		case cSHN_SEQ_ALRGN_09_SHRIMP:
		case cSHN_SEQ_ALRGN_10_ORANGE:
		case cSHN_SEQ_ALRGN_11_CRAB:
		case cSHN_SEQ_ALRGN_12_KIWI:
		case cSHN_SEQ_ALRGN_13_BEEF:
		case cSHN_SEQ_ALRGN_14_WALNUT:
		case cSHN_SEQ_ALRGN_15_SALMON:
		case cSHN_SEQ_ALRGN_16_MACKEREL:
		case cSHN_SEQ_ALRGN_17_SOYBEAN:
		case cSHN_SEQ_ALRGN_18_CHICKEN:
		case cSHN_SEQ_ALRGN_19_PORK:
		case cSHN_SEQ_ALRGN_20_MATSUTAKE:
		case cSHN_SEQ_ALRGN_21_PEACH:
		case cSHN_SEQ_ALRGN_22_YAM:
		case cSHN_SEQ_ALRGN_23_APPLE:
		case cSHN_SEQ_ALRGN_24_GELATIN:
		case cSHN_SEQ_ALRGN_25_BANANA:
		case cSHN_SEQ_ALRGN_26_SEAFOOD:
		case cSHN_SEQ_ALRGN_27_GOMA:
		case cSHN_SEQ_ALRGN_28_CASHEWNUT:
			data = cALRGN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_SISHIK_ALRGN_KKN:
			data = cALRGN_CHK_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_GMO_KBN:
			data = cGMO_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_EIYSBN_BNSK_CAL_KBN_MAIN:
		case cSHN_SEQ_EIYSBN_BNSK_CAL_KBN_SUB:
		case cSHN_SEQ_HYJ_EIYSBN_BNSK_CAL_KBN:
			data = cANALYZE_KBN_TXT[Integer.parseInt(data)];
			break;
		case cSHN_SEQ_USE_MATERIAL_MULTI:
			StringBuffer sb = new StringBuffer();
			for (Map.Entry<String, String> useMaterial : fdbShohinData.getUseMaterialMap().entrySet()) {
				if (sb.length() != 0) {
					sb.append("、");
				}
				sb.append(useMaterial.getKey());
				sb.append("：");
				sb.append(useMaterial.getValue());
			}
			data = sb.toString();
			break;
		case cSHN_SEQ_RICE_TRACE_KBN:
			data = cRICE_TRACE_KBN_TXT[Integer.parseInt(data)];
			break;
		default:
			break;
		}

		return data;
	}

	/**
	 * 規格書出力用のITF情報の文字列表現を取得する
	 * @param fdbItfData FDBITF報
	 * @param index インデックス
	 * @return 出力文字列
	 */
	public static String getItfOutputString(FdbItfData fdbItfData, int index) {
		String data = fdbItfData.getDataItf().get(index);
		if ((data == null) || (data.trim().equals(""))) {
			return null;
		}

		switch (index) {
		case cITF_SEQ_MKCD_KBN:
			data = cMKCD_KBN_TXT[Integer.parseInt(data)];
			break;
		case cITF_SEQ_ITFCDSKBT_KBN:
			data = cITFCDSKBT_KBN_TXT[Integer.parseInt(data)];
			break;
		case cITF_SEQ_SRC_FLG:
			data = cSRC_FLG_TXT[Integer.parseInt(data)];
			break;
		case cITF_SEQ_SHRISKBT_KBN:
			data = cSHRISKBT_KBN_TXT[Integer.parseInt(data)];
			break;

		case cITF_SEQ_PKCHS_KBN:
			data = cPKCHS_KBN_TXT[Integer.parseInt(data)];
			break;
		case cITF_SEQ_PKCHS_MKSHKTNI:
		case cITF_SEQ_CSGS_MKSHKTNI:
		case cITF_SEQ_KRBH_MKSHKTNI:
		case cITF_SEQ_PLT_MKSHKTNI:
			data = cMKSHKTNI_TXT[Integer.parseInt(data)];
			break;
		case cITF_SEQ_PKCHS_INJFLG:
		case cITF_SEQ_CSGS_INJFLG:
		case cITF_SEQ_KRBH_INJFLG:
		case cITF_SEQ_PLT_INJFLG:
			data = cINJFLG_TXT[Integer.parseInt(data)];
			break;
		case cITF_SEQ_KRBH_KBN:
			data = cKRBHK_KBN_TXT[Integer.parseInt(data)];
			break;
		case cITF_SEQ_PLTUSESRI:
			data = cPLTUSESRI_TXT[Integer.parseInt(data)];
			break;
		default:
			break;
		}

		return data;
	}

}
