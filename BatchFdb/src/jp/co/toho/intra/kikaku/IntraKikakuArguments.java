package jp.co.toho.intra.kikaku;

import java.util.ArrayList;

import jp.co.toho.IArgument;

/**
 * 規格書作成処理の引数
 *
 * @version 10.8.26 新規作成 By 鈴木 
 */
public class IntraKikakuArguments implements IArgument {

	public enum TemplateKbn {Excel, OpenOffice};
	
	/** TOHO商品コードの区切り文字列 */
	private final String P_CON_TOHOSHNCD_SPLITTER = "\\$";
	
	/** イベントログ出力フラグ */
	private String outputFlg;
	/** SESSIONID */
	private String sessionid;
	/** 作成日時 */
	private String createDate;
	/** テンプレート区分 */
	private String templateKbn;
	/** テンプレート番号 */
	private String templateCd;
	/** TOHO商品コードリスト */
	private ArrayList<String> tohoShohinCdList;
	/** 画像フォルダパス */
	private String imageFolderPath;
	/** 作業フォルダパス */
	private String workFolderPath;
	/** テンプレートファイルパス */
	private String templateFilePath;
	
	/**
	 * コマンドライン引数の読込み
	 * 
	 */
	public void ReadArgument(String[] args) {
		if (args.length < 9) {
			throw new IllegalArgumentException("Arguments are short.");
		}
		// イベントログ出力フラグ
		this.outputFlg =  args[0];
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
		// テンプレート区分
		this.templateKbn = args[3];
		// テンプレート番号
		this.templateCd = args[4];
		// TOHO商品コードリスト
		this.tohoShohinCdList = new ArrayList<String>(java.util.Arrays.asList(args[5].split(this.P_CON_TOHOSHNCD_SPLITTER)));
		// 画像フォルダパス
		this.imageFolderPath = args[6];
		// 作業フォルダパス
		this.workFolderPath = args[7];
		// テンプレートファイルパス
		this.templateFilePath =  args[8];
	}
	
	/**
	 * @return イベントログ出力フラグ
	 */
	public String getOutputFlg() {
		return outputFlg;
	}
	/**
	 * @return SESSIONID
	 */
	public String getSessionid() {
		return sessionid;
	}
	/**
	 * @return 作成日時
	 */
	public String getCreateDate() {
		return createDate;
	}
	/**
	 * @return テンプレート区分
	 */
	public String getTemplateKbn() {
		return templateKbn;
	}
	/**
	 * @return テンプレート区分
	 */
	public TemplateKbn getTemplateKbnEnum() {
		if (templateKbn.equals("1") == true) {
			return TemplateKbn.Excel;
		} else {
			return TemplateKbn.OpenOffice;
		}
	}
	/**
	 * @return テンプレート番号
	 */
	public String getTemplateCd() {
		return templateCd;
	}
	/**
	 * @return TOHO商品コードリスト
	 */
	public ArrayList<String> getTohoShohinCd() {
		return tohoShohinCdList;
	}
	/**
	 * @return 画像フォルダパス
	 */
	public String getImageFolderPath() {
		return imageFolderPath;
	}
	/**
	 * @return 作業フォルダパス
	 */
	public String getWorkFolderPath() {
		return workFolderPath;
	}
	/**
	 * @return 作業フォルダパス
	 */
	public String getTemplateFilePath() {
		return templateFilePath;
	}
	
}

