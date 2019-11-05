package jp.co.toho.intra.kikaku;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import jp.co.toho.BaseDao;
import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;
import jp.co.toho.fdbFoodInfo.FdbItfData;
import jp.co.toho.fdbFoodInfo.FdbShohinData;
import jp.co.toho.util.WrapedPreparedStatement;

/**
 * イントラ規格書作成処理のDB操作実装クラス
 * 
 * @version 10.8.26 新規作成 By 鈴木
 * @version 14.7.8 アレルゲン項目追加 By 鈴木
 */
public class IntraKikakuDao extends BaseDao {
	
	/**
	 * コンストラクタ
	 * 
	 * @param url
	 * @param user
	 * @param password
	 */
	protected IntraKikakuDao(String url, String user, String password) {
		super(url, user, password);
	}
	
	
	/** FDB商品情報マスタより情報を取得するSQL	 */
	private static final String SQL_SELECT_FDB_ITEM =
		"SELECT"
		+ "  SHN.MK_CD"
		+ ", SHN.MK_PB_CD"
		+ ", SHN.KT_SHN_CD"
		+ ", SHN.MK_CD_KBN"
		+ ", SHN.INFO_TIKY_GLN"
		+ ", SHN.INFO_JURY_GLN"
		+ ", SHN.DHY_MK_CD"
		+ ", SHN.GTIN_CD"
		+ ", SHN.JKI_SU_GTIN_CD"
		+ ", SHN.JKI_SU_ITEM_SU"
		+ ", SHN.SIKI_SU_GTIN_CD"
		+ ", SHN.OLD_GTIN_CD"
		+ ", FDBNM_JICFS_CD.NM"
		+ ", SHN.GPC_CD"
		+ ", SHN.JAN_SU"
		+ ", SHN.SHN_CD_SHBT"
		+ ", SHN.SRC_FLG"
		+ ", SHN.HT_SKBT_KBN"
		+ ", SHN.HS_SKBT_KBN"
		+ ", SHN.UCWK_RC_KBN"
		+ ", SHN.UCWK_RC_FLG"
		+ ", SHN.SHBT_SKBT_KBN"
		+ ", SHN.TNPN_IRI"
		+ ", SHN.NIYRY"
		+ ", FDBNM_NIYRY_TNI_CD.NM"
		+ ", FDBNM_N_YK_KTI_CD.NM"
		+ ", FDBNM_G_YK_KTI_CD.NM"
		+ ", SHN.HZN_OND_KBN"
		+ ", SHN.HZN_OND_H"
		+ ", SHN.HZN_OND_L"
		+ ", SHN.SHM_SHH_KBN"
		+ ", SHN.HS_HSH_KKN"
		+ ", SHN.HS_HSH_KKN_TNI_CD"
		+ ", SHN.SIZE_W"
		+ ", SHN.SIZE_H"
		+ ", SHN.SIZE_D"
		+ ", FDBNM_SIZE_TNI.NM"
		+ ", SHN.TTL_JRY"
		+ ", FDBNM_TTL_JRY_TNI_CD.NM"
		+ ", SHN.KKI_RY"
		+ ", FDBNM_KKI_RY_TNI_CD.NM"
		+ ", SHN.YSK"
		+ ", SHN.SHN_TKCH_FULL"
		+ ", SHN.SHN_TKCH_GIY"
		+ ", SHN.SHN_TKCH_TN"
		+ ", SHN.YNY_KBN"
		+ ", SHN.TRK_NIY_KBN"
		+ ", SHN.KNRN_KBN"
		+ ", SHN.KNRN_KT_SHN_CD"
		+ ", SHN.KNRN_PB_CD"
		+ ", SHN.PB_NB_BRI_CD"
		+ ", SHN.HNBI_AREA"
		+ ", SHN.HNBI_CHNL"
		+ ", SHN.UCWK_SU"
		+ ", SHN.NIH_PB_CD"
		+ ", SHN.NIH_KT_SHN_CD"
		+ ", SHN.MK_SHK_TNI"
		+ ", SHN.TNT_HB_TNI_FLG"
		+ ", SHN.BTRY_TNI_FLG"
		+ ", SHN.KSI_TNI_FLG"
		+ ", SHN.HNBI_KN_CD"
		+ ", SHN.HNBI_CIK_CD"
		+ ", SHN.FTIKN_KBN"
		+ ", SHN.CF_TNYRY"
		+ ", SHN.TRATK_CHI_KBN"
		+ ", SHN.KHN_UPD_YMD"
		+ ", SHN.MK_HTB_YMD"
		+ ", SHN.MK_SHB_YMD"
		+ ", SHN.INS_YMD"
		+ ", SHN.UPD_YMD"
		+ ", SHN.DEL_YMD"
		+ ", SHN.INFO_OPN_YMD"
		//+ ", SHN.MK_NM_KNJ"
		//+ ", SHN.MK_NM_KNA"
		+ ", CASE WHEN IsNull(SHNTRTK.PB_KBN, 0) <> 0"
		+ "       THEN '株式会社トーホーフードサービス'"
		+ "       ELSE SHN.MK_NM_KNJ"
		+ "   END "
		+ ", CASE WHEN IsNull(SHNTRTK.PB_KBN, 0) <> 0"
		+ "       THEN '(ｶﾌﾞ)ﾄｰﾎｰﾌｰﾄﾞｻｰﾋﾞｽ'"
		+ "       ELSE SHN.MK_NM_KNA"
		+ "   END "
		+ ", SHN.MK_NM_TN_KNJ"
		+ ", SHN.MK_NM_TN_KNA"
		+ ", SHN.SHN_SSK_KNJ"
		+ ", SHN.SHN_SSK_KNA"
		+ ", SHN.SHN_KNJ"
		+ ", SHN.SHN_KNJ_L"
		+ ", SHN.SHN_KNJ_S"
		+ ", SHN.SHN_KNA_L"
		+ ", SHN.SHN_KNA_S"
		+ ", SHN.RCT_NM"
		+ ", SHN.BRND_NM_KNJ"
		+ ", SHN.BRND_NM_KNA"
		+ ", SHN.SB_BRND_NM_KNJ"
		+ ", SHN.SHN_GRP"
		+ ", SHN.UPD_NIY"
		+ ", SHN.IF_DB_KYK_KBN"
		+ ", SHN.RC_SEQ"
		+ ", ''"
		+ ", SHN.UNIT_YRY"
		+ ", FDBNM_UNIT_TNI_CD.NM"
		+ ", SHN.SHHZ_KBN"
		+ ", SHN.SHHZ_RT"
		+ ", SHN.TAX_CD"
		+ ", SHN.KBO_KUR_PRC_KBN"
		+ ", SHN.KBO_KUR_PRC_TTL_KBN"
		+ ", SHN.KBO_KUR_PRC"
		+ ", SHN.NEW_PRC"
		+ ", SHN.KBO_KUR_PRC_YMD"
		+ ", SHN.NEW_PRC_YMD"
		+ ", SHN.K_YK_HSHK_TNK"
		+ ", SHN.K_YK_HSHK_TNK_YMD"
		+ ", SHN.SKR_PRC"
		+ ", SHN.NJ_ORS_PRC"
		+ ", SHN.SNJ_ORS_PRC"
		+ ", SHN.KRIR_JKN"
		+ ", SHN.NJ_CHKS_JKN"
		+ ", SHN.SNJ_CHKS_JKN"
		+ ", SHN.KUR_CHKS_JKN"
		+ ", SHN.JKN_TNI"
		+ ", SHN.NK_JKN_UPD_YMD"
		+ ", SHN.SHRI_SKBT_KBN"
		+ ", FDBNM_SHRI_BRI.NM"
		+ ", SHN.TNPN_YRY"
		+ ", SHN.ALCHOL_BN"
		+ ", SHN.WINE_COL"
		+ ", SHN.WINE_GNSN"
		+ ", SHN.WINE_BRI"
		+ ", SHN.EKS_BN"
		+ ", FDBNM_SH_HNST_HYJ_CD.NM"
		+ ", FDBNM_SH_HNST_UCWK_CD.NM"
		+ ", SHN.NHNSHD"
		+ ", SHN.SND"
		+ ", FDBNM_TDFKN_CD.NM"
		+ ", SHN.SHRI_AJ_BRI"
		+ ", SHN.SSH_KJMI_NM"
		+ ", SHN.SSH_KJMI_BAI"
		+ ", SHN.SSH_KKMI_NM"
		+ ", SHN.SSH_KKMI_BAI"
		+ ", SHN.SSH_NTND_KBN"
		+ ", SHN.YSH_BRI"
		+ ", SHN.CHR_HH_KBN"
		+ ", SHN.CHR_FRY"
		+ ", SHN.CHR_MICROWAVE"
		+ ", SHN.CHR_FRYPAN"
		+ ", SHN.CHR_CNV_OVEN"
		+ ", SHN.CHR_YSN"
		+ ", SHN.CHR_MS"
		+ ", SHN.CHR_NR"
		+ ", SHN.CHR_OVEN_TST"
		+ ", SHN.CHR_SZN_THAW"
		+ ", SHN.CHR_RYSI_THAW"
		+ ", SHN.CHR_RIZK_THAW"
		+ ", SHN.CHR_KSHK"
		+ ", FDBNM_GYKI_CTGRY_BRI.NM"
		+ ", SHN.BR_JRY_KTI"
		+ ", SHN.BR_JRY"
		+ ", SHN.BR_SIZE_W"
		+ ", SHN.BR_SIZE_H"
		+ ", SHN.BR_SIZE_D"
		+ ", SHN.BR_IRI"
		+ ", SHN.MSAGR_RY_HH"
		+ ", SHN.SZ_NM"
		+ ", SHN.SZ_ADR"
		+ ", SHN.SZ_TEL"
		+ ", SHN.HNBI_NM"
		+ ", SHN.HNBI_ADR"
		+ ", SHN.HNBI_TEL"
		+ ", SHN.YNY_NM"
		+ ", SHN.YNY_ADR"
		+ ", SHN.YNY_TEL"
		+ ", SHN.KK_NM"
		+ ", SHN.KK_ADR"
		+ ", SHN.SHHSH_TIAWS"
		+ ", SHN.HNST_NEW_APP_YMD"
		+ ", SHN.HNST_HJZI_FLG"
		+ ", SHN.YK_TKTI_SIBI_HYJ"
		+ ", SHN.KIKK_PL_TIOU_HYJ"
		+ ", SHN.BYSH_FOOD"
		+ ", SHN.JNYP_MILK"
		+ ", SHN.NYYJ_MILK"
		+ ", SHN.KRSH_FOOD"
		+ ", SHN.TKTI_HKN_FOOD"
		+ ", SHN.EIY_KN_FOOD"
		+ ", SHN.TKBT_FOOD_CMNT"
		+ ", SHN.SZ_PL_INSURANCE"
		+ ", SHN.SZ_KJ_ALRGN_CNTM"
		+ ", SHN.HNBI_PL_INSURANCE"
		+ ", SHN.HNST_EIY_UPD_YMD"
		+ ", SHN.GNZR_KBT"
		+ ", SHN.GNZR_KBT_HIG_HRT"
		+ ", ''"
		+ ", SHN.JSH_KNSST_FLG"
		+ ", ''"
		+ ", SHN.ALRGN_01_WHEAT"
		+ ", SHN.ALRGN_02_BUCKWHEAT"
		+ ", SHN.ALRGN_03_EGG"
		+ ", SHN.ALRGN_04_MILK"
		+ ", SHN.ALRGN_05_PEANUT"
		+ ", SHN.SISHIK_ALRGN_KKN"
		+ ", SHN.ALRGN_06_ABALONE"
		+ ", SHN.ALRGN_07_SQUID"
		+ ", SHN.ALRGN_08_SALMONROE"
		+ ", SHN.ALRGN_09_SHRIMP"
		+ ", SHN.ALRGN_10_ORANGE"
		+ ", SHN.ALRGN_11_CRAB"
		+ ", SHN.ALRGN_12_KIWI"
		+ ", SHN.ALRGN_13_BEEF"
		+ ", SHN.ALRGN_14_WALNUT"
		+ ", SHN.ALRGN_15_SALMON"
		+ ", SHN.ALRGN_16_MACKEREL"
		+ ", SHN.ALRGN_17_SOYBEAN"
		+ ", SHN.ALRGN_18_CHICKEN"
		+ ", SHN.ALRGN_19_PORK"
		+ ", SHN.ALRGN_20_MATSUTAKE"
		+ ", SHN.ALRGN_21_PEACH"
		+ ", SHN.ALRGN_22_YAM"
		+ ", SHN.ALRGN_23_APPLE"
		+ ", SHN.ALRGN_24_GELATIN"
		+ ", SHN.ALRGN_25_BANANA"
		+ ", SHN.ALRGN_26_SEAFOOD"
		+ ", SHN.GMO_KBN"
		+ ", SHN.GMO_HYJ_FLG"
		+ ", SHN.GMO_HYJ"
		+ ", SHN.EIYSBN_BNSK_CAL_TNI"
		+ ", SHN.EIYSBN_BNSK_CAL_KBN_MAIN"
		+ ", SHN.EIYSBN_ENG"
		+ ", SHN.EIYSBN_TNPK"
		+ ", SHN.EIYSBN_SST"
		+ ", SHN.EIYSBN_TNSIKBT"
		+ ", SHN.EIYSBN_NA"
		+ ", SHN.EIYSBN_BNSK_CAL_KBN_SUB"
		+ ", SHN.EIYSBN_01_KIBN"
		+ ", SHN.EIYSBN_02_K"
		+ ", SHN.EIYSBN_03_CA"
		+ ", SHN.EIYSBN_04_MG"
		+ ", SHN.EIYSBN_05_P"
		+ ", SHN.EIYSBN_06_FE"
		+ ", SHN.EIYSBN_07_ZN"
		+ ", SHN.EIYSBN_08_CU"
		+ ", SHN.EIYSBN_09_MN"
		+ ", SHN.EIYSBN_10_VTMN_A"
		+ ", SHN.EIYSBN_11_RTNL"
		+ ", SHN.EIYSBN_12_A_CRTN"
		+ ", SHN.EIYSBN_13_B_CRTN"
		+ ", SHN.EIYSBN_14_CRPTKSNCN"
		+ ", SHN.EIYSBN_15_B_CRTN_TRY"
		+ ", SHN.EIYSBN_16_RTNL_TRY"
		+ ", SHN.EIYSBN_17_VTMN_D"
		+ ", SHN.EIYSBN_18_VTMN_E"
		+ ", SHN.EIYSBN_19_A_TCPHRL"
		+ ", SHN.EIYSBN_20_B_TCPHRL"
		+ ", SHN.EIYSBN_21_G_TCPHRL"
		+ ", SHN.EIYSBN_22_D_TCPHRL"
		+ ", SHN.EIYSBN_23_VTMN_K"
		+ ", SHN.EIYSBN_24_VTMN_B1"
		+ ", SHN.EIYSBN_25_VTMN_B2"
		+ ", SHN.EIYSBN_26_NIASN"
		+ ", SHN.EIYSBN_27_VTMN_B6"
		+ ", SHN.EIYSBN_28_VTMN_B12"
		+ ", SHN.EIYSBN_29_YSN"
		+ ", SHN.EIYSBN_30_PNTTNSN"
		+ ", SHN.EIYSBN_31_VTMN_C"
		+ ", SHN.EIYSBN_32_HW_SBSN"
		+ ", SHN.EIYSBN_33_IK_FHW_SBSN"
		+ ", SHN.EIYSBN_34_TK_FHW_SBSN"
		+ ", SHN.EIYSBN_35_CLSTRL"
		+ ", SHN.EIYSBN_36_SIYS_FIBER"
		+ ", SHN.EIYSBN_37_FSIYS_FIBER"
		+ ", SHN.EIYSBN_38_FIBER_TTL"
		+ ", SHN.EIYSBN_39_TST"
		+ ", SHN.EIYSBN_40_SALT"
		+ ", SHN.EIYSBN_41_SHT"
		+ ", SHN.EIYSBN_42_CR"
		+ ", SHN.EIYSBN_43_SE"
		+ ", SHN.EIYSBN_44_I"
		+ ", SHN.EIYSBN_45_BOTN"
		+ ", SHN.EIYSBN_46_TRI"
		+ ", SHN.EIYSBN_HYJ_FLG"
		+ ", SHN.EIYSBN_KYCH_HYJ"
		+ ", SHN.HYJ_EIYSBN_BNSK_CAL_TNI"
		+ ", SHN.HYJ_EIYSBN_BNSK_CAL_KBN"
		+ ", SHN.HYJ_EIYSBN_ENG"
		+ ", SHN.HYJ_EIYSBN_TNPK"
		+ ", SHN.HYJ_EIYSBN_SST"
		+ ", SHN.HYJ_EIYSBN_TNSIKBT"
		+ ", SHN.HYJ_EIYSBN_NA"
		+ ", SHN.HYJ_EIYSBN_01_KIBN"
		+ ", SHN.HYJ_EIYSBN_02_K"
		+ ", SHN.HYJ_EIYSBN_03_CA"
		+ ", SHN.HYJ_EIYSBN_04_MG"
		+ ", SHN.HYJ_EIYSBN_05_P"
		+ ", SHN.HYJ_EIYSBN_06_FE"
		+ ", SHN.HYJ_EIYSBN_07_ZN"
		+ ", SHN.HYJ_EIYSBN_08_CU"
		+ ", SHN.HYJ_EIYSBN_09_MN"
		+ ", SHN.HYJ_EIYSBN_10_VTMN_A"
		+ ", SHN.HYJ_EIYSBN_11_RTNL"
		+ ", SHN.HYJ_EIYSBN_12_A_CRTN"
		+ ", SHN.HYJ_EIYSBN_13_B_CRTN"
		+ ", SHN.HYJ_EIYSBN_14_CRPTKSNCN"
		+ ", SHN.HYJ_EIYSBN_15_B_CRTN_TRY"
		+ ", SHN.HYJ_EIYSBN_16_RTNL_TRY"
		+ ", SHN.HYJ_EIYSBN_17_VTMN_D"
		+ ", SHN.HYJ_EIYSBN_18_VTMN_E"
		+ ", SHN.HYJ_EIYSBN_19_A_TCPHRL"
		+ ", SHN.HYJ_EIYSBN_20_B_TCPHRL"
		+ ", SHN.HYJ_EIYSBN_21_G_TCPHRL"
		+ ", SHN.HYJ_EIYSBN_22_D_TCPHRL"
		+ ", SHN.HYJ_EIYSBN_23_VTMN_K"
		+ ", SHN.HYJ_EIYSBN_24_VTMN_B1"
		+ ", SHN.HYJ_EIYSBN_25_VTMN_B2"
		+ ", SHN.HYJ_EIYSBN_26_NIASN"
		+ ", SHN.HYJ_EIYSBN_27_VTMN_B6"
		+ ", SHN.HYJ_EIYSBN_28_VTMN_B12"
		+ ", SHN.HYJ_EIYSBN_29_YSN"
		+ ", SHN.HYJ_EIYSBN_30_PNTTNSN"
		+ ", SHN.HYJ_EIYSBN_31_VTMN_C"
		+ ", SHN.HYJ_EIYSBN_32_HW_SBSN"
		+ ", SHN.HYJ_EIYSBN_33_IK_FHW_SBSN"
		+ ", SHN.HYJ_EIYSBN_34_TK_FHW_SBSN"
		+ ", SHN.HYJ_EIYSBN_35_CLSTRL"
		+ ", SHN.HYJ_EIYSBN_36_SIYS_FIBER"
		+ ", SHN.HYJ_EIYSBN_37_FSIYS_FIBER"
		+ ", SHN.HYJ_EIYSBN_38_FIBER_TTL"
		+ ", SHN.HYJ_EIYSBN_39_TST"
		+ ", SHN.HYJ_EIYSBN_40_SALT"
		+ ", SHN.HYJ_EIYSBN_41_SHT"
		+ ", SHN.HYJ_EIYSBN_42_CR"
		+ ", SHN.HYJ_EIYSBN_43_SE"
		+ ", SHN.HYJ_EIYSBN_44_I"
		+ ", SHN.HYJ_EIYSBN_45_BOTN"
		+ ", SHN.HYJ_EIYSBN_46_TRI"
		+ ", SHN.YK_ZIST_HYJ_FLG"
		+ ", SHN.USE_SZI"
		+ ", SHN.USE_SZI_NM"
		+ ", ''"
		+ ", SHN.SZ_YMD_HYJ_FLG"
		+ ", SHN.SHM_SHH_HYJ_FLG"
		+ ", FDBNM_GNSNKK_CD.NM"
		+ ", SHN.GNSNKK_NM"
		+ ", SHN.IKTHYJ_FLG"
		+ ", SHN.IKTHYJ_01_NM_KBN"
		+ ", SHN.IKTHYJ_02_NM"
		+ ", SHN.IKTHYJ_03_GNZR_NM"
		+ ", SHN.IKTHYJ_04_NIYRY"
		+ ", SHN.IKTHYJ_05_NIYRY_KNA"
		+ ", SHN.IKTHYJ_06_KKIRY"
		+ ", SHN.IKTHYJ_07_TTL_NIYRY"
		+ ", SHN.IKTHYJ_08_HZN_HH"
		+ ", SHN.IKTHYJ_09_GNRY_GNSN_NM"
		+ ", SHN.IKTHYJ_10_USE_CHI"
		+ ", SHN.IKTHYJ_11_USE_HH"
		+ ", SHN.IKTHYJ_12_SKN_HH"
		+ ", SHN.IKTHYJ_13_TKT_KNT"
		+ ", SHN.IKTHYJ_14_KNT_CHR"
		+ ", SHN.IKTHYJ_15_DNPN_GNYRY"
		+ ", SHN.IKTHYJ_16_MSNY_KKIBN"
		+ ", SHN.IKTHYJ_17_NYSBBN"
		+ ", SHN.IKTHYJ_18_KGN"
		+ ", SHN.IKTHYJ_19_OTHER"
		+ ", SHN.SNC_HYJ_GNZR_FLG"
		+ ", SHN.SNC_HYJ_GNZR_NM"
		+ ", SHN.SNC_HYJ_GNZR_SNC"
		+ ", SHN.SNC_HYJ_GNZR_WRAI"
		+ ", SHN.KGN_HYJ_REI"
		+ ", SHN.HNBI_PL_KNY_FLG"
		+ ", SHN.SZ_PL_KNY_FLG"
		+ ", SHN.KJ_NM"
		+ ", SHN.KJ_ADR"
		+ ", SHN.KNZK_TNTI_FLG"
		+ ", SHN.KNZK_TNTI_FE"
		+ ", SHN.KNZK_TNTI_SUS"
		+ ", SHN.OTHER_JYKY_HH"
		+ ", SHN.WEIGHT_CHK_FLG"
		+ ", SHN.ALRGN_CNTM_KNS_FLG"
		+ ", SHN.HS_KKK_KNS_KMK"
		+ ", SHN.HS_KKK_KNR_KJN"
		+ ", SHN.HS_KKK_KNS_HND"
		+ ", SHN.SZ_KT_ZU_STR"
		+ ", SHN.RICE_TRACE_KBN"
		+ ", SHN.DEN_GM_GNZR_NM"
		+ ", ''"
		+ ", SHN.RICE_GNSN_INFO"
		+ ", SHN.ALRGN_27_GOMA"
		+ ", SHN.ALRGN_28_CASHEWNUT"
		+ " FROM SHN"
		+ " LEFT JOIN"
		+ "      SHNTRTK"
		+ "   ON SHN.DATA_KBN = SHNTRTK.DATA_KBN"
		+ "  AND SHN.TOHO_SHN_CD = SHNTRTK.TOHO_SHN_CD"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 13"
		+ "      ) FDBNM_JICFS_CD"
		+ "   ON SHN.JICFS_CD = FDBNM_JICFS_CD.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 25"
		+ "      ) FDBNM_NIYRY_TNI_CD"
		+ "   ON SHN.NIYRY_TNI_CD = FDBNM_NIYRY_TNI_CD.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 26"
		+ "      ) FDBNM_N_YK_KTI_CD"
		+ "   ON SHN.N_YK_KTI_CD = FDBNM_N_YK_KTI_CD.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 26"
		+ "      ) FDBNM_G_YK_KTI_CD"
		+ "   ON SHN.G_YK_KTI_CD = FDBNM_G_YK_KTI_CD.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 37"
		+ "      ) FDBNM_SIZE_TNI"
		+ "   ON SHN.SIZE_TNI = FDBNM_SIZE_TNI.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 39"
		+ "      ) FDBNM_TTL_JRY_TNI_CD"
		+ "   ON SHN.TTL_JRY_TNI_CD = FDBNM_TTL_JRY_TNI_CD.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 39"
		+ "      ) FDBNM_KKI_RY_TNI_CD"
		+ "   ON SHN.KKI_RY_TNI_CD = FDBNM_KKI_RY_TNI_CD.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 89"
		+ "      ) FDBNM_UNIT_TNI_CD"
		+ "   ON SHN.UNIT_TNI_CD = FDBNM_UNIT_TNI_CD.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 111"
		+ "      ) FDBNM_SHRI_BRI"
		+ "   ON SHN.SHRI_BRI = FDBNM_SHRI_BRI.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 118"
		+ "      ) FDBNM_SH_HNST_HYJ_CD"
		+ "   ON SHN.SH_HNST_HYJ_CD = FDBNM_SH_HNST_HYJ_CD.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 119"
		+ "      ) FDBNM_SH_HNST_UCWK_CD"
		+ "   ON SHN.SH_HNST_UCWK_CD = FDBNM_SH_HNST_UCWK_CD.CD_FR"		
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 62"
		+ "      ) FDBNM_TDFKN_CD"
		+ "   ON SHN.TDFKN_CD = FDBNM_TDFKN_CD.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 146"
		+ "      ) FDBNM_GYKI_CTGRY_BRI"
		+ "   ON SHN.GYKI_CTGRY_BRI = FDBNM_GYKI_CTGRY_BRI.CD_FR"
		+ " LEFT JOIN"
		+ "      (SELECT CD_FR, NM"
		+ "         FROM FDBNMMST"
		+ "        WHERE ID = 1"
		+ "          AND SEQ = 61"
		+ "      ) FDBNM_GNSNKK_CD"
		+ "   ON SHN.GNSNKK_CD = FDBNM_GNSNKK_CD.CD_FR"
		+ " WHERE SHN.DATA_KBN  = ?"
		+ " AND   SHN.TOHO_SHN_CD = ?";
	
	/** FDB商品情報(ITF)マスタより情報を取得するSQL */
	private static final String SQL_SELECT_FDB_ITF =
		"SELECT"
		+ "  ITF.ITF_CD"
		+ ", ITF.MK_CD_KBN"
		+ ", ITF.MK_CD"
		+ ", ITF.MK_PB_CD"
		+ ", ITF.KT_SHN_CD"
		+ ", ITF.SDP_CD"
		+ ", ITF.JAN_NSGT_CD"
		+ ", ITF.ITF_CD_SKBT_KBN"
		+ ", ITF.SRC_FLG"
		+ ", ITF.SHRI_SKBT_KBN"
		+ ", ITF.SHN_SSK_KNA"
		+ ", ITF.SHN_KNJ_L"
		+ ", ITF.SHN_KNA_L"
		+ ", ITF.SHN_KNJ_S"
		+ ", ITF.KBO_KUR_PRC"
		+ ", ITF.NEW_PRC"
		+ ", ITF.KBO_KUR_PRC_YMD"
		+ ", ITF.NEW_PRC_YMD"
		+ ", ITF.K_YK_HSHK_TNK"
		+ ", ITF.K_BN_HSHK_TNK"
		+ ", ITF.K_YK_HSHK_TNK_YMD"
		+ ", ITF.SKYSH_HYJ_IRI"
		+ ", ITF.PK_C_GTIN_CD"
		+ ", ITF.PK_C_JKI_SU_GTIN_CD"
		+ ", ITF.PK_C_TNPN_IRI"
		+ ", ITF.PK_C_SIZE_D"
		+ ", ITF.PK_C_SIZE_W"
		+ ", ITF.PK_C_SIZE_H"
		+ ", ITF.PK_C_HS_KBN"
		+ ", ITF.PK_C_JRY"
		+ ", ITF.PK_C_YSK"
		+ ", ITF.PK_C_PB_CD"
		+ ", ITF.PK_C_KT_SHN_CD"
		+ ", ITF.PK_C_OLD_GTIN_CD"
		+ ", ITF.PK_C_OLD_KT_SHN_CD"
		+ ", ITF.PK_C_MK_SHK_TNI"
		+ ", ITF.PK_C_INJ_FLG"
		+ ", ITF.CS_G_GTIN_CD"
		+ ", ITF.CS_G_JKI_SU_GTIN_CD"
		+ ", ITF.CS_G_TNPN_IRI"
		+ ", ITF.CS_G_SIZE_D"
		+ ", ITF.CS_G_SIZE_W"
		+ ", ITF.CS_G_SIZE_H"
		+ ", ITF.CS_G_JRY"
		+ ", ITF.CS_G_YSK"
		+ ", ITF.CS_G_PB_CD"
		+ ", ITF.CS_G_KT_SHN_CD"
		+ ", ITF.CS_G_OLD_GTIN_CD"
		+ ", ITF.CS_G_OLD_KT_SHN_CD"
		+ ", ITF.CS_G_MK_SHK_TNI"
		+ ", ITF.CS_G_INJ_FLG"
		+ ", ITF.KR_BH_GTIN_CD"
		+ ", ITF.KR_BH_JKI_SU_GTIN_CD"
		+ ", ITF.KR_BH_TNPN_IRI"
		+ ", ITF.KR_BH_SIZE_D"
		+ ", ITF.KR_BH_SIZE_W"
		+ ", ITF.KR_BH_SIZE_H"
		+ ", ITF.KR_BH_JRY"
		+ ", ITF.KR_BH_YSK"
		+ ", ITF.KR_BH_PB_CD"
		+ ", ITF.KR_BH_KT_SHN_CD"
		+ ", ITF.KR_BH_OLD_GTIN_CD"
		+ ", ITF.KR_BH_OLD_KT_SHN_CD"
		+ ", ITF.KR_BH_MK_SHK_TNI"
		+ ", ITF.KR_BH_INJ_FLG"
		+ ", ITF.KR_BH_KBN"
		+ ", ITF.PLT_GTIN_CD"
		+ ", ITF.PLT_JKI_SU_GTIN_CD"
		+ ", ITF.PLT_TNPN_IRI"
		+ ", ITF.PLT_SIZE_D"
		+ ", ITF.PLT_SIZE_W"
		+ ", ITF.PLT_SIZE_H"
		+ ", ITF.PLT_JRY"
		+ ", ITF.PLT_YSK"
		+ ", ITF.PLT_PB_CD"
		+ ", ITF.PLT_OLD_GTIN_CD"
		+ ", ITF.PLT_USE_SIZE_D"
		+ ", ITF.PLT_USE_SIZE_W"
		+ ", ITF.PLT_USE_SRI"
		+ ", ITF.PLT_DN_SU"
		+ ", ITF.PLT_HI_KM"
		+ ", ITF.PLT_SI_SU"
		+ ", ITF.PLT_SKSI_SRY"
		+ ", ITF.PLT_MK_SHK_TNI"
		+ ", ITF.PLT_INJ_FLG"
		+ ", ITF.INS_YMD"
		+ ", ITF.UPD_YMD"
		+ ", ITF.DEL_YMD"
		+ ", ITF.INFO_OPN_YMD"
		+ ", ITF.TNPN_PB_CD"
		+ ", ITF.TNPN_KT_SHN_CD"
		+ ", ITF.RC_SEQ"
		+ ", ''"
		+ " FROM ITF"
		+ " WHERE ITF.DATA_KBN  = ?"
		+ " AND   ITF.TOHO_SHN_CD = ?"
		+ " ORDER BY ITF.ITF_CD";
	
	private static final String SQL_SELECT_MATERIAL_NAME =
		"SELECT" +
		" M_FDBマスタコードリスト.ｺｰﾄﾞ名称 " +
		"FROM" +
		" M_FDBマスタコードリスト " +
		"LEFT JOIN" +
		" M_FDBマスタ項目名管理" +
		" ON M_FDBマスタコードリスト.マスタ識別CD=M_FDBマスタ項目名管理.マスタ識別CD " +
		" AND M_FDBマスタコードリスト.項目連番=M_FDBマスタ項目名管理.項目連番 " +
		" AND M_FDBマスタ項目名管理.マスタ識別CD=0 " +
		"WHERE" +
		" M_FDBマスタ項目名管理.項目名='使用資材' AND" +
		" M_FDBマスタコードリスト.ｺｰﾄﾞ値 = ?";
	
	/**
	 * DB検索(FDB商品情報)の実行処理。
	 * 
	 * @param tohoShnCd 検索対象のTOHO商品コード
	 * @return FDB商品情報のデータ
	 */
	public FdbShohinData selectKikakuData(String tohoShnCd) {
		final int COLUMN_NUM = 379; // FDB商品情報取得SQLのSELECT項目数
		
		// 変数初期化
		boolean autoConnect = false;
		if (this.conn == null) {
			this.open();
			autoConnect = true;
		}
		
		PreparedStatement stmt = null;
		ResultSet rs = null;
		int parameterIndex = 1;
		
		// 取得商品情報を格納する配列を準備
		ArrayList<String> shohinData = new ArrayList<String>();
		
		try {
			
			WrapedPreparedStatement wrapedStmt;
			
			//----------------------------------------------
			//	SQL作成(FDB商品情報)
			//----------------------------------------------
			stmt = this.conn.prepareStatement(SQL_SELECT_FDB_ITEM);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_FDB_ITEM);
			wrapedStmt.setString(parameterIndex++, "10"); //データ区分
			wrapedStmt.setString(parameterIndex++, tohoShnCd); //TOHO商品CD
			
			//イベントログ
			BaseLogging.eventlog("FDB商品情報取得 【SQL】" + SQL_SELECT_FDB_ITEM);
			
			//----------------------------------------------
			//	SQL発行(FDB商品情報)
			//----------------------------------------------
			rs = stmt.executeQuery();
			// 取得データを変数に保持
			while (rs.next()) {
				for (int i = 0; i < COLUMN_NUM ; i++) {
					shohinData.add(rs.getString(i+1));
				}
			}
			
			//----------------------------------------------
			//	取得データ返却
			//----------------------------------------------
			FdbShohinData fdbShohinData = new FdbShohinData();
			fdbShohinData.setDataShohin(shohinData);
			return fdbShohinData;
			
		} catch (SQLException e) {
			
			BaseLogging.errorlog("FDB商品情報取得処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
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
	 * DB検索(FDBITF情報)の実行処理。
	 * @param tohoShnCd 検索対象のTOHO商品コード
	 * @return ITF情報データの配列
	 */
	public ArrayList<FdbItfData> selectKikakuItfData(String tohoShnCd) {
		final int COLUMN_NUM  = 93;	// FDBITF情報取得SQLのSELECT項目数
		
		// 変数初期化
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
			
			//----------------------------------------------
			//	SQL作成(FDBITF情報取得)
			//----------------------------------------------
			stmt = this.conn.prepareStatement(SQL_SELECT_FDB_ITF);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_FDB_ITF);
			wrapedStmt.setString(parameterIndex++, "10");			// データ区分
			wrapedStmt.setString(parameterIndex++, tohoShnCd);		// TOHO商品コード
			
			//イベントログ
			BaseLogging.eventlog("FDBITF情報取得 【SQL】" + SQL_SELECT_FDB_ITF);
			
			//----------------------------------------------
			//	SQL発行(FDBITF情報取得)
			//----------------------------------------------
			rs = stmt.executeQuery();
			ArrayList<FdbItfData> fdbItfDataList = new ArrayList<FdbItfData>();
			while (rs.next()) {
				FdbItfData fdbItfData = new FdbItfData();
				ArrayList<String> dataItf = new ArrayList<String>();
				for (int i = 0; i < COLUMN_NUM ; i++) {
					dataItf.add(rs.getString(i+1));
				}
				fdbItfData.setDataItf(dataItf);
				fdbItfDataList.add(fdbItfData);
			}
			
			return fdbItfDataList;
			
		} catch (SQLException e) {
			
			BaseLogging.errorlog("FDBITF情報取得処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage()); //エラーログ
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
	 * DB検索(FDB商品情報)の実行処理。
	 * 
	 * @param code 使用資材ｺｰﾄﾞ
	 * @return 取得名称
	 */
	public String selectMaterialName(String code) {
		
		// 変数初期化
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
			
			//----------------------------------------------
			//	SQL作成
			//----------------------------------------------
			stmt = this.conn.prepareStatement(SQL_SELECT_MATERIAL_NAME);
			wrapedStmt = new WrapedPreparedStatement(stmt, SQL_SELECT_MATERIAL_NAME);
			wrapedStmt.setString(parameterIndex++, code);
			
			//イベントログ
			BaseLogging.eventlog("使用資材名称取得 【SQL】" + SQL_SELECT_MATERIAL_NAME);
			
			//----------------------------------------------
			//	SQL発行
			//----------------------------------------------
			rs = stmt.executeQuery();
			
			String list = new String();
			while (rs.next()) {
				list = rs.getString(1);
			}
			return list;
			
		} catch (SQLException e) {
			
			BaseLogging.errorlog("使用資材名称取得処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e.getMessage(), e);
		
		} finally {
			
			close(rs);
			close(stmt);
			if (autoConnect) {
				this.close();
			}
			
		}
	}
	
}
