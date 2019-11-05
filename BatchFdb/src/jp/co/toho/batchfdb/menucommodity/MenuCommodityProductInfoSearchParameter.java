/**
 * 
 */
package jp.co.toho.batchfdb.menucommodity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * WM_FDBﾒﾆｭｰ別商品情報検索条件のデータ保持クラス
 * 
 * @author Suzuki
 *
 */
public class MenuCommodityProductInfoSearchParameter {
	
	/** 検索条件区分：商品名称 */
	public static final int SEARCHTTYPE_PRODUCT_NAME = 1;
	/** 検索条件区分：メーカー名称 */
	public static final int SEARCHTTYPE_MAKER_NAME = 2;
	/** 検索条件区分：JICFSカテゴリー */
	public static final int SEARCHTTYPE_JICFS_CATEGORY = 3;
	/** 検索条件区分：アレルゲン検索条件 */
	public static final int SEARCHTTYPE_ALLERGEN_PARAM = 4;
	/** 検索条件区分：アレルゲンチェック */
	public static final int SEARCHTTYPE_ALLERGEN_CHECK = 5;
	/** 検索条件区分：原産国（検索） */
	public static final int SEARCHTTYPE_COUNTRY_SEARCH = 6;
	/** 検索条件区分：原産国（入力） */
	public static final int SEARCHTTYPE_COUNTRY_INPUT = 7;
	/** 検索条件区分：原産国（区分） */
	public static final int SEARCHTTYPE_COUNTRY_KBN = 8;
	/** 検索条件区分：原材料 */
	public static final int SEARCHTTYPE_SOURCE = 9;
	/** 検索条件区分：原材料(複数入力時の検索条件) */
	public static final int SEARCHTTYPE_SOURCE_CON = 10;
	/** 検索条件区分：原材料原産地 */
	public static final int SEARCHTTYPE_SOURCE_COUNTRY = 11;
	/** 検索条件区分：原材料原産地(複数入力時の検索条件) */
	public static final int SEARCHTTYPE_SOURCE_COUNTRY_CON = 12;
	/** 検索条件区分：主原料の遺伝子組み換え区分 */
	public static final int SEARCHTTYPE_GENE_KBN = 13;
	/** 検索条件区分：レシピ展開 */
	public static final int SEARCHTTYPE_RECIPE_DEPLOY = 14;
	/** 検索条件区分：ｱﾚﾙｹﾞﾝｺﾝﾀﾐ喚起 */
	public static final int SEARCHTTYPE_ALLRGEN_CONTAMI = 15;
	/** 検索条件区分：非表示対象 */
	public static final int SEARCHTTYPE_NOT_OPEN_DATA = 16;

	/** 入力値：原産国（検索）：全て */
	public static final String INPUT_VALUE_COUNTRY_SEARCH_ALL = "";
	/** 入力値：原産国（検索）：未入力 */
	public static final String INPUT_VALUE_COUNTRY_SEARCH_NOINPUT = "null";
	/** 入力値：原産国（区分）：含む */
	public static final String INPUT_VALUE_COUNTRY_SEARCH_KBN_IN = "0";
	/** 入力値：原産国（区分）：含まない */
	public static final String INPUT_VALUE_COUNTRY_SEARCH_KBN_NOT_IN = "1";
	/** 入力値：複数入力時検索条件：AND */
	public static final String INPUT_VALUE_CON_TYPE_AND = "0";
	/** 入力値：複数入力時検索条件：OR */
	public static final String INPUT_VALUE_CON_TYPE_OR = "1";
	/** 入力値：アレルゲン検索条件：全て */
	public static final String INPUT_VALUE_ALLERGEN_ALL = "";
	/** 入力値：アレルゲン検索条件：未入力 */
	public static final String INPUT_VALUE_ALLERGEN_NOINPUT = "0";
	/** 入力値：アレルゲン検索条件：含む */
	public static final String INPUT_VALUE_ALLERGEN_CONTAIN = "1";
	/** 入力値：アレルゲン検索条件：含まない */
	public static final String INPUT_VALUE_ALLERGEN_NOT_CONTAIN = "2";
	/** 入力値：主原料の遺伝子組み換え区分：全て */
	public static final String INPUT_VALUE_GENE_KBN_ALL = "";
	/** 入力値：主原料の遺伝子組み換え区分：未入力 */
	public static final String INPUT_VALUE_GENE_KBN_NOINPUT = "null";
	/** 入力値：ｱﾚﾙｹﾞﾝｺﾝﾀﾐ喚起：含む */
	public static final String INPUT_VALUE_ALLERGEN_CONTAMI_IN = "1";
	/** 入力値：原材料原産地（区分）：含まない */
	public static final String INPUT_VALUE_SOURCE_COUNTRY_SEARCH_KBN_NOT_IN = "2";
	
	/** 商品名称 */
	private String productName;
	/** メーカー名称 */
	private List<String> makerNameList = new ArrayList<String>();
	/** JICFSカテゴリー */
	private List<String> jicfsCategoryList = new ArrayList<String>();
	/** アレルゲン検索条件 */
	private String allergenSearch;
	/** アレルゲンチェック */
	private List<String> allergenCheckList = new ArrayList<String>();
	/** 原産国（検索） */
	private String countrySearch;
	/** 原産国（入力） */
	private String countryInput;
	/** 原産国（区分） */
	private boolean countryIsContain;
	/** 原材料 */
	private List<String> sourceList = new ArrayList<String>();
	/** 原材料(複数入力時の検索条件) */
	private String sourceConnect;
	/** 原材料原産地 */
	private List<String> sourceCountryList = new ArrayList<String>();
	/** 原材料原産地(複数入力時の検索条件) */
	private String sourceCountryConnect;
	/** 主原料の遺伝子組替区分 */
	private String geneKbn;
	/** レシピ展開 */
	private int recipeDeploy;
	/** アレルゲンコンタミ注意喚起 */
	private boolean chkAllergenContami;
	/** 非表示項目 */
	private List<String> notOpenDataList = new ArrayList<String>();

	/**
	 * @return 商品名称
	 */
	public String getProductName() {
		return productName;
	}
	/**
	 * @param productName セットする商品名称
	 */
	public void setProductName(String productName) {
		this.productName = productName;
	}
	/**
	 * @return メーカー名称
	 */
	public List<String> getMakerNameList() {
		return makerNameList;
	}
	/**
	 * @param makerNameList セットするメーカー名称
	 */
	public void setMakerNameList(List<String> makerNameList) {
		this.makerNameList = makerNameList;
	}
	/**
	 * @return JICFSカテゴリー
	 */
	public List<String> getJicfsCategoryList() {
		return jicfsCategoryList;
	}
	/**
	 * @param jicfsCategoryList セットするJICFSカテゴリー
	 */
	public void setJicfsCategoryList(List<String> jicfsCategoryList) {
		this.jicfsCategoryList = jicfsCategoryList;
	}
	/**
	 * @return アレルゲン検索条件
	 */
	public String getAllergenSearch() {
		return allergenSearch;
	}
	/**
	 * @param allergenSearch セットするアレルゲン検索条件
	 */
	public void setAllergenSearch(String allergenSearch) {
		this.allergenSearch = allergenSearch;
	}
	/**
	 * @return アレルゲンチェック
	 */
	public List<String> getAllergenCheckList() {
		return allergenCheckList;
	}
	/**
	 * @param allergenCheckList セットするアレルゲンチェック
	 */
	public void setAllergenCheckList(List<String> allergenCheckList) {
		this.allergenCheckList = allergenCheckList;
	}
	/**
	 * @return 原産国（検索）
	 */
	public String getCountrySearch() {
		return countrySearch;
	}
	/**
	 * @param countrySearch セットする原産国（検索）
	 */
	public void setCountrySearch(String countrySearch) {
		this.countrySearch = countrySearch;
	}
	/**
	 * @return 原産国（入力）
	 */
	public String getCountryInput() {
		return countryInput;
	}
	/**
	 * @param countryInput セットする原産国（入力）
	 */
	public void setCountryInput(String countryInput) {
		this.countryInput = countryInput;
	}
	/**
	 * @return 原産国（区分）
	 */
	public boolean isCountryIsContain() {
		return countryIsContain;
	}
	/**
	 * @param countryIsContain セットする原産国（区分）
	 */
	public void setCountryIsContain(boolean countryIsContain) {
		this.countryIsContain = countryIsContain;
	}
	/**
	 * @param countryContainKbn セットする原産国（区分）
	 */
	public void setCountryIsContain(String countryContainKbn) {
		if (countryContainKbn.equals(INPUT_VALUE_COUNTRY_SEARCH_KBN_IN) == true) {
			this.countryIsContain = true;
		} else {
			this.countryIsContain = false;
		}
	}
	/**
	 * @return 原材料
	 */
	public List<String> getSourceList() {
		return sourceList;
	}
	/**
	 * @param sourceList セットする原材料
	 */
	public void setSourceList(List<String> sourceList) {
		this.sourceList = sourceList;
	}
	/**
	 * @return 原材料(複数入力時の検索条件)
	 */
	public String getSourceConnect() {
		return sourceConnect;
	}
	/**
	 * @param sourceConnect セットする原材料(複数入力時の検索条件)
	 */
	public void setSourceConnect(String sourceConnect) {
		this.sourceConnect = sourceConnect;
	}
	/**
	 * @return 原材料原産地
	 */
	public List<String> getSourceCountryList() {
		return sourceCountryList;
	}
	/**
	 * @param sourceCountryList セットする原材料原産地
	 */
	public void setSourceCountryList(List<String> sourceCountryList) {
		this.sourceCountryList = sourceCountryList;
	}
	/**
	 * @return 原材料原産地(複数入力時の検索条件)
	 */
	public String getSourceCountryConnect() {
		return sourceCountryConnect;
	}
	/**
	 * @param sourceCountryConnect セットする原材料原産地(複数入力時の検索条件)
	 */
	public void setSourceCountryConnect(String sourceCountryConnect) {
		this.sourceCountryConnect = sourceCountryConnect;
	}
	/**
	 * @return 主原料の遺伝子組替区分
	 */
	public String getGeneKbn() {
		return geneKbn;
	}
	/**
	 * @param geneKbn セットする主原料の遺伝子組替区分
	 */
	public void setGeneKbn(String geneKbn) {
		this.geneKbn = geneKbn;
	}
	/**
	 * @return レシピ展開
	 */
	public int getRecipeDeploy() {
		return recipeDeploy;
	}
	/**
	 * @param recipeDeploy セットするレシピ展開
	 */
	public void setRecipeDeploy(int recipeDeploy) {
		this.recipeDeploy = recipeDeploy;
	}
	
	/**
	 * @return アレルゲンコンタミ注意喚起
	 */
	public boolean isChkAllergenContami() {
		return chkAllergenContami;
	}
	/**
	 * @param allergenContamiKbn アレルゲンコンタミ注意喚起
	 */
	public void setChkAllergenContami(String allergenContamiKbn) {
		if (allergenContamiKbn.equals(INPUT_VALUE_ALLERGEN_CONTAMI_IN) == true) {
			this.chkAllergenContami = true;
		} else {
			this.chkAllergenContami = false;
		}
	}
	
	/**
	 * @return the notOpenDataList
	 */
	public List<String> getNotOpenDataList() {
		return notOpenDataList;
	}
	/**
	 * @param notOpenDataList the notOpenDataList to set
	 */
	public void setNotOpenDataList(List<String> notOpenDataList) {
		this.notOpenDataList = notOpenDataList;
	}
	
	/**
	 * ResultSetからメンバ値をセットする
	 * 
	 * @param rs 
	 * @throws SQLException 
	 */
	public void setData(ResultSet rs) throws SQLException{
		
		switch (rs.getInt("検索条件区分")) {
		case SEARCHTTYPE_PRODUCT_NAME:
			this.setProductName(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_MAKER_NAME:
			this.getMakerNameList().add(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_JICFS_CATEGORY:
			this.getJicfsCategoryList().add(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_ALLERGEN_PARAM:
			this.setAllergenSearch(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_ALLERGEN_CHECK:
			this.getAllergenCheckList().add(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_COUNTRY_SEARCH:
			this.setCountrySearch(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_COUNTRY_INPUT:
			this.setCountryInput(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_COUNTRY_KBN:
			this.setCountryIsContain(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_SOURCE:
			this.getSourceList().add(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_SOURCE_CON:
			this.setSourceConnect(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_SOURCE_COUNTRY:
			this.getSourceCountryList().add(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_SOURCE_COUNTRY_CON:
			this.setSourceCountryConnect(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_GENE_KBN:
			this.setGeneKbn(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_RECIPE_DEPLOY:
			this.setRecipeDeploy(rs.getInt("入力値"));
			break;
		case SEARCHTTYPE_ALLRGEN_CONTAMI:
			this.setChkAllergenContami(rs.getString("入力値"));
			break;
		case SEARCHTTYPE_NOT_OPEN_DATA:
			this.getNotOpenDataList().add(rs.getString("入力値"));
			break;
		}

	}
}
