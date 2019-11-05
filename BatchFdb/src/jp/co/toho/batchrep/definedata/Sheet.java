package jp.co.toho.batchrep.definedata;

/**
 * 項目定義ファイル（XML）内の1シート分の定義情報。<br>
 * "sheet"タグとその配下のデータを保持する。
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
class Sheet {
	/** ブレーク用キー項目名 */
	private String key;
	/** シート名に設定する項目名 */
	private String sheetName;
	/** 繰り返し最大回数 */
	private int repeatMax;
	/** "page"タグと配下の情報 */
	private Page page;
	/** "printTitle"タグと配下の情報 */
	private PrintTitle printTitle;
	/** タイトル行の開始行INDEX(1～) */
	private int printRepeatingRowIndex;
	/** タイトル行の行数 */
	private int printRepeatingRowCount;

	/**
	 * コンストラクタ。
	 * 
	 * @param key ブレーク用キー項目名
	 * @param sheetName シート名に設定する項目名
	 * @param repeatMax 繰り返し最大回数
	 * @param page "page"タグと配下の情報
	 * @param printTitle "printTitle"タグと配下の情報
	 */
	public Sheet(String key, String sheetName, int repeatMax, Page page, PrintTitle printTitle) {
		super();
		this.key = key;
		this.sheetName = sheetName;
		this.repeatMax = repeatMax;
		this.page = page;
		this.printTitle = printTitle;
	}

	/**
	 * コンストラクタ。
	 * 
	 * @param key ブレーク用キー項目名
	 * @param sheetName シート名に設定する項目名
	 * @param repeatMax 繰り返し最大回数
	 * @param page "page"タグと配下の情報
	 * @param printTitle "printTitle"タグと配下の情報
	 */
	public Sheet(String key, String sheetName, int repeatMax, Page page, PrintTitle printTitle, int printRepeatingRowIndex, int printRepeatingRowCount) {
		this(key, sheetName, repeatMax, page, printTitle);
		this.printRepeatingRowIndex = printRepeatingRowIndex;
		this.printRepeatingRowCount = printRepeatingRowCount;
	}

	/**
	 * ブレーク用キー項目名を取得します。
	 * 
	 * @return ブレーク用キー項目名
	 */
	public String getKey() {
		return key;
	}

	/**
	 * ブレーク用キー項目名を設定します。
	 * 
	 * @param key ブレーク用キー項目名
	 */
	public void setKey(String key) {
		this.key = key;
	}

	/**
	 * シート名に設定する項目名を取得します。
	 * 
	 * @return シート名に設定する項目名
	 */
	public String getSheetName() {
		return sheetName;
	}

	/**
	 * シート名に設定する項目名を設定します。
	 * 
	 * @param sheetName シート名に設定する項目名
	 */
	public void setSheetName(String sheetName) {
		this.sheetName = sheetName;
	}

	/**
	 * 繰り返し最大回数を取得します。
	 * 
	 * @return 繰り返し最大回数
	 */
	public int getRepeatMax() {
		return repeatMax;
	}

	/**
	 * 繰り返し最大回数を設定します。
	 * 
	 * @param repeatMax 繰り返し最大回数
	 */
	public void setRepeatMax(int repeatMax) {
		this.repeatMax = repeatMax;
	}

	/**
	 * "page"タグと配下の情報を取得します。
	 * 
	 * @return "page"タグと配下の情報
	 */
	public Page getPage() {
		return page;
	}

	/**
	 * "page"タグと配下の情報を設定します。
	 * 
	 * @param page "page"タグと配下の情報
	 */
	public void setPage(Page page) {
		this.page = page;
	}

	/**
	 * "printTitle"タグと配下の情報を取得します。
	 * 
	 * @return "printTitle"タグと配下の情報
	 */
	public PrintTitle getPrintTitle() {
		return printTitle;
	}

	/**
	 * "printTitle"タグと配下の情報を設定します。
	 * 
	 * @param printTitle "printTitle"タグと配下の情報
	 */
	public void setPrintTitle(PrintTitle printTitle) {
		this.printTitle = printTitle;
	}

	/**
	 * タイトル行の開始行INDEX(1～)を取得します。
	 * 
	 * @return タイトル行の開始行INDEX(1～)
	 */
	public int getPrintRepeatingRowIndex() {
		return printRepeatingRowIndex;
	}

	/**
	 * タイトル行の行数を取得します。
	 * 
	 * @return タイトル行の行数
	 */
	public int getPrintRepeatingRowCount() {
		return printRepeatingRowCount;
	}

	/*
	 * (非 Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Sheet [key=");
		builder.append(key);
		builder.append(", sheetName=");
		builder.append(sheetName);
		builder.append(", repeatMax=");
		builder.append(repeatMax);
		builder.append(", page=");
		builder.append(page);
		builder.append(", printRepeatingRowIndex=");
		builder.append(printRepeatingRowIndex);
		builder.append(", printRepeatingRowCount=");
		builder.append(printRepeatingRowCount);
		builder.append("]");
		return builder.toString();
	}

}
