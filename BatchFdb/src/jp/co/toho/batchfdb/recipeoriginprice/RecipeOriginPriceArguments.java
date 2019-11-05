package jp.co.toho.batchfdb.recipeoriginprice;

import jp.co.toho.IArgument;

public class RecipeOriginPriceArguments implements IArgument {
	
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
	
	/**
	 * コマンドライン引数の読込み
	 * 
	 */
	public void ReadArgument(String[] args) {
		if (args.length < 4) {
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
		//ファイルテンプレートID
		this.fileTemplateId = args[4];	
	}

	/**
	 * @return the outputFlg
	 */
	public String getOutputFlg() {
		return outputFlg;
	}
	/**
	 * @param outputFlg the outputFlg to set
	 */
	public void setOutputFlg(String outputFlg) {
		this.outputFlg = outputFlg;
	}
	/**
	 * @return the sessionid
	 */
	public String getSessionid() {
		return sessionid;
	}
	/**
	 * @param sessionid the sessionid to set
	 */
	public void setSessionid(String sessionid) {
		this.sessionid = sessionid;
	}
	/**
	 * @return the createDate
	 */
	public String getCreateDate() {
		return createDate;
	}
	/**
	 * @param createDate the createDate to set
	 */
	public void setCreateDate(String createDate) {
		this.createDate = createDate;
	}
	/**
	 * Excel出力先ファイルパスを取得する。
	 *
	 * @return 設定されているExcel出力先ファイルパス
	 */
	public String getOutputPath() {
		return this.outputPath;
	}
	/**
	 * Excel出力先ファイルパスを設定する。
	 *
	 * @param outputPath 設定するExcel出力先ファイルパス
	 */
	public void setOutputPath(String outputPath) {
		this.outputPath = outputPath;
	}
	/**
	 * @return the fileTemplateId
	 */
	public String getFileTemplateId() {
		return fileTemplateId;
	}
	/**
	 * @param fileTemplateId the fileTemplateId to set
	 */
	public void setFileTemplateId(String fileTemplateId) {
		this.fileTemplateId = fileTemplateId;
	}

}
