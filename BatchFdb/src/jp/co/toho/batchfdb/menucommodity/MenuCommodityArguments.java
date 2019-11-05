package jp.co.toho.batchfdb.menucommodity;

import jp.co.toho.IArgument;

/**
 * バッチ処理の引数オブジェクト。
 * 
 * @author ？？,吉村
 * @version Rev ??.??.?? 新規作成 by ？？
 * @version Rev 14.7.18 No.14_004 食の安心情報 アレルゲンにカシューナッツとごまを追加 by 吉村
 * @version Rev 15.8.3 業態検索追加 by 末永
 */
public class MenuCommodityArguments implements IArgument {

	/** 食材情報表示フラグ：無 */
	public static final int FOOD_INFO_DISPLAY_FLAG_NON = 0;
	/** 食材情報表示フラグ：有 */
	public static final int FOOD_INFO_DISPLAY_FLAG_DISPLAY= 1;
	/** レシピ展開：1階層まで */
	public static final int RECIPE_DEPLOY_1RANK = 0;
	/** レシピ展開：2階層まで */
	public static final int RECIPE_DEPLOY_2RANK= 1;
	/** レシピ展開：全て */
	public static final int RECIPE_DEPLOY_ALL = 2;
	/** レシピ展開：レシピのみ */
	public static final int RECIPE_DEPLOY_NONE = 3;

	/** イベントログ出力フラグ */
	private String outputFlg;
	/** SESSIONID */
	private String sessionid;
	/** 作成日時 */
	private String createDate;
	/** Excel出力先ファイルパス */
	private String outputPath;
	/** ファイルテンプレートID */
	private String fileTemplateId;
	/** 基準日 */
	private String baseDate;
	/** 食材情報表示フラグ */
	private String itemDispFlg;
	/** レシピ展開 */
	private int recipeDeploy;
	/** 企業CD */
	private long companyCD;
	/** 企業名称 */
	private String companyNM;
	/** 店舗CD */
	private long storeCD;
	/** 店舗名称 */
	private String storeNM;
	/** 業態CD */
	private int gyotaiCD;
	/** 業態名称 */
	private String gyotaiNM;
	/** 企業区分 */
	private String kigyoKbn;
	/** 表示単位 */
	private String hyojitani;

	/**
	 * コマンドライン引数の読込み
	 * 
	 * @param args 引数
	 */
	public void ReadArgument(String[] args) {
		if (args.length < 8) {
			throw new IllegalArgumentException("Arguments are short.");
		}
		//イベントログ出力フラグ
		this.outputFlg = args[0];
		//SESSIONID
		this.sessionid = args[1];
		//作成日時
		try {
			String str = args[2];
		    str = str.replace("-", " ");
			this.createDate = str;
		} catch (Exception e) {
			throw new IllegalArgumentException("Wrong createDate", e);
		}
		//出力先（出力ファイル名）
		this.outputPath = args[3];
		//基準日
		this.baseDate = args[4];
		//食材情報表示フラグ
		this.itemDispFlg = args[5];
		// 表示単位
		this.hyojitani = args[6];
		//ファイルテンプレートID
		this.fileTemplateId = args[7];
		//企業区分
		this.kigyoKbn = args[8];

	}

	/**
	 * イベントログ出力フラグを取得します。
	 * @return イベントログ出力フラグ
	 */
	public String getOutputFlg() {
	    return outputFlg;
	}

	/**
	 * イベントログ出力フラグを設定します。
	 * @param outputFlg イベントログ出力フラグ
	 */
	public void setOutputFlg(String outputFlg) {
	    this.outputFlg = outputFlg;
	}

	/**
	 * SESSIONIDを取得します。
	 * @return SESSIONID
	 */
	public String getSessionid() {
	    return sessionid;
	}

	/**
	 * SESSIONIDを設定します。
	 * @param sessionid SESSIONID
	 */
	public void setSessionid(String sessionid) {
	    this.sessionid = sessionid;
	}

	/**
	 * 作成日時を取得します。
	 * @return 作成日時
	 */
	public String getCreateDate() {
	    return createDate;
	}

	/**
	 * 作成日時を設定します。
	 * @param createDate 作成日時
	 */
	public void setCreateDate(String createDate) {
	    this.createDate = createDate;
	}

	/**
	 * Excel出力先ファイルパスを取得します。
	 * @return Excel出力先ファイルパス
	 */
	public String getOutputPath() {
	    return outputPath;
	}

	/**
	 * Excel出力先ファイルパスを設定します。
	 * @param outputPath Excel出力先ファイルパス
	 */
	public void setOutputPath(String outputPath) {
	    this.outputPath = outputPath;
	}

	/**
	 * ファイルテンプレートIDを取得します。
	 * @return ファイルテンプレートID
	 */
	public String getFileTemplateId() {
	    return fileTemplateId;
	}

	/**
	 * ファイルテンプレートIDを設定します。
	 * @param fileTemplateId ファイルテンプレートID
	 */
	public void setFileTemplateId(String fileTemplateId) {
	    this.fileTemplateId = fileTemplateId;
	}

	/**
	 * 基準日を取得します。
	 * @return 基準日
	 */
	public String getBaseDate() {
	    return baseDate;
	}

	/**
	 * 基準日を設定します。
	 * @param baseDate 基準日
	 */
	public void setBaseDate(String baseDate) {
	    this.baseDate = baseDate;
	}

	/**
	 * 食材情報表示フラグを取得します。
	 * @return 食材情報表示フラグ
	 */
	public String getItemDispFlg() {
	    return itemDispFlg;
	}

	/**
	 * 食材情報表示フラグを設定します。
	 * @param itemDispFlg 食材情報表示フラグ
	 */
	public void setItemDispFlg(String itemDispFlg) {
	    this.itemDispFlg = itemDispFlg;
	}

	/**
	 * レシピ展開を取得します。
	 * @return レシピ展開
	 */
	public int getRecipeDeploy() {
	    return recipeDeploy;
	}

	/**
	 * レシピ展開を設定します。
	 * @param recipeDeploy レシピ展開
	 */
	public void setRecipeDeploy(int recipeDeploy) {
	    this.recipeDeploy = recipeDeploy;
	}

	/**
	 * 企業CDを取得します。
	 * @return 企業CD
	 */
	public long getCompanyCD() {
	    return companyCD;
	}

	/**
	 * 企業CDを設定します。
	 * @param companyCD 企業CD
	 */
	public void setCompanyCD(long companyCD) {
	    this.companyCD = companyCD;
	}

	/**
	 * 企業名称を取得します。
	 * @return 企業名称
	 */
	public String getCompanyNM() {
	    return companyNM;
	}

	/**
	 * 企業名称を設定します。
	 * @param companyNM 企業名称
	 */
	public void setCompanyNM(String companyNM) {
	    this.companyNM = companyNM;
	}

	/**
	 * 店舗CDを取得します。
	 * @return 店舗CD
	 */
	public long getStoreCD() {
	    return storeCD;
	}

	/**
	 * 店舗CDを設定します。
	 * @param storeCD 店舗CD
	 */
	public void setStoreCD(long storeCD) {
	    this.storeCD = storeCD;
	}

	/**
	 * 店舗名称を取得します。
	 * @return 店舗名称
	 */
	public String getStoreNM() {
	    return storeNM;
	}

	/**
	 * 店舗名称を設定します。
	 * @param storeNM 店舗名称
	 */
	public void setStoreNM(String storeNM) {
	    this.storeNM = storeNM;
	}
	
	/**
	 * 業務CDを取得します。
	 * 
	 * @return 業務CD
	 */
	public int getGyotaiCD() {
		return gyotaiCD;
	}
	
	/**
	 * 業態CDを設定します。
	 * 
	 * @param gyotaiCD 業態CD
	 */
	public void setGyotaiCD(int gyotaiCD) {
		this.gyotaiCD = gyotaiCD;
	}

	/**
	 * 業態名称を取得します。
	 * 
	 * @return 業態名称
	 */
	public String getGyotaiNM() {
		return gyotaiNM;
	}

	/**
	 * 業態名称を設定します。
	 * 
	 * @param storeNM 業態名称
	 */
	public void setGyotaiNM(String gyotaiNM) {
		this.gyotaiNM = gyotaiNM;
	}

	/**
	 * 企業区分を取得します。
	 * 
	 * @return 企業区分
	 */
	public String getKigyoKbn() {
	    return kigyoKbn;
	}

	/**
	 * 企業区分を設定します。
	 * @param kigyoKbn 企業区分
	 */
	public void setKigyoKbn(String kigyoKbn) {
	    this.kigyoKbn = kigyoKbn;
	}

	/**
	 * 表示単位を取得します。
	 * 
	 * @return 表示単位
	 */
	public String getHyojiTani() {
		return hyojitani;
	}

	/**
	 * 表示単位を設定します。
	 * 
	 * @param hyojitani 表示単位
	 */
	public void setHyojiTani(String hyojitani) {
		this.hyojitani = hyojitani;
	}

}
