package jp.co.toho.batchfdb.kikaku;

import jp.co.toho.IArgument;

/**
 * バッチ処理の引数オブジェクト。
 * 
 * @version Rev 9.11.5 引数複数追加 By 鈴木
 * @version Rev 10.8.24 食の安心改善対応（利用者区分引数追加） By 土井
 * @version Rev 10.8.27 引数の一部を外部設定ファイル化 By 鈴木
 * @version Rev 14.7.23 No.14_004 食の安心情報 コメントを修正 by 吉村
 */
public class KikakuArguments implements IArgument {

	/** イベントログ出力フラグ */
	private String outputFlg;
	/** SESSIONID */
	private String sessionid;
	/** 作成日時 */
	private String createDate;
	/** Excel出力先ファイルパス */
	private String outputPath;
	/** 業者CD/企業CD */
	private String traderCd;
	/** メーカーコード */
	private String makerCd;
	/** メーカープライベートコード */
	private String makerPrivateCd;
	/** 共通商品コード */
	private String commonItemCd;
	/** 紐付きITFコード */
	private String itfCd;
	/** 企業登録フラグ */
	private boolean kigyouRegistFlg;
	/** 非公開フラグ */
	private boolean secretFlg;
	/** 品質非公開フラグ */
	private boolean secretQualityFlg;
	/** 価格非公開フラグ */
	private boolean secretValueFlg;
	/** ログイン企業CD */
	private String kigyouCd;
	/** ログイン店舗CD */
	private String tenpoCd;
	/** ファイルテンプレートID */
	private String fileTemplateId;
	/** ログイン企業区分 */
	private String riyoshaKubun;

	/**
	 * コマンドライン引数の読込み
	 * 
	 */
	public void ReadArgument(String[] args) {
		if (args.length < 16) {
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
		// 業者CD/企業CD
		this.traderCd = args[4];
		//メーカーコード
		this.makerCd = args[5];
		//メーカープライベートコード
		this.makerPrivateCd = args[6];
		//共通商品コード
		this.commonItemCd = args[7];
		//紐付きITFコード
		try {
			String str2 = args[8];
		    str2 = str2.replace("*****", ",");
			this.itfCd = str2;
		} catch (Exception e) {
			throw new IllegalArgumentException("Wrong itfCd", e);
		}
		//企業登録フラグ
		this.kigyouRegistFlg = args[9].trim().equals("1");
		//非公開フラグ
		this.secretFlg = args[10].trim().equals("1");
		//品質非公開フラグ
		this.secretQualityFlg = args[11].trim().equals("1");
		//価格非公開フラグ
		this.secretValueFlg = args[12].trim().equals("1");
		//企業CD
		this.kigyouCd = args[13].trim();
		//店舗CD
		this.tenpoCd = args[14].trim();
		//ファイルテンプレートID
		this.fileTemplateId = args[15];
		//利用者区分
		this.riyoshaKubun = args[16];
	}

	/**
	 * イベントログ出力フラグを取得します。
	 * @return イベントログ出力フラグ
	 */
	public String getOutputFlg() {
	    return outputFlg;
	}

	/**
	 * SESSIONIDを取得します。
	 * @return SESSIONID
	 */
	public String getSessionid() {
	    return sessionid;
	}

	/**
	 * 作成日時を取得します。
	 * @return 作成日時
	 */
	public String getCreateDate() {
	    return createDate;
	}

	/**
	 * Excel出力先ファイルパスを取得します。
	 * @return Excel出力先ファイルパス
	 */
	public String getOutputPath() {
	    return outputPath;
	}

	/**
	 * 業者CD/企業CDを取得します。
	 * @return 業者CD/企業CD
	 */
	public String getTraderCd() {
	    return traderCd;
	}

	/**
	 * メーカーコードを取得します。
	 * @return メーカーコード
	 */
	public String getMakerCd() {
	    return makerCd;
	}

	/**
	 * メーカープライベートコードを取得します。
	 * @return メーカープライベートコード
	 */
	public String getMakerPrivateCd() {
	    return makerPrivateCd;
	}

	/**
	 * 共通商品コードを取得します。
	 * @return 共通商品コード
	 */
	public String getCommonItemCd() {
	    return commonItemCd;
	}

	/**
	 * 紐付きITFコードを取得します。
	 * @return 紐付きITFコード
	 */
	public String getItfCd() {
	    return itfCd;
	}

	/**
	 * 企業登録フラグを取得します。
	 * @return 企業登録フラグ
	 */
	public boolean isKigyouRegistFlg() {
	    return kigyouRegistFlg;
	}

	/**
	 * 非公開フラグを取得します。
	 * @return 非公開フラグ
	 */
	public boolean isSecretFlg() {
	    return secretFlg;
	}

	/**
	 * 品質非公開フラグを取得します。
	 * @return 品質非公開フラグ
	 */
	public boolean isSecretQualityFlg() {
	    return secretQualityFlg;
	}

	/**
	 * 価格非公開フラグを取得します。
	 * @return 価格非公開フラグ
	 */
	public boolean isSecretValueFlg() {
	    return secretValueFlg;
	}

	/**
	 * ログイン企業CDを取得します。
	 * @return ログイン企業CD
	 */
	public String getKigyouCd() {
	    return kigyouCd;
	}

	/**
	 * ログイン店舗CDを取得します。
	 * @return ログイン店舗CD
	 */
	public String getTenpoCd() {
	    return tenpoCd;
	}

	/**
	 * ファイルテンプレートIDを取得します。
	 * @return ファイルテンプレートID
	 */
	public String getFileTemplateId() {
	    return fileTemplateId;
	}

	/**
	 * ログイン企業区分を取得します。
	 * @return ログイン企業区分
	 */
	public String getRiyoshaKubun() {
	    return riyoshaKubun;
	}
}

