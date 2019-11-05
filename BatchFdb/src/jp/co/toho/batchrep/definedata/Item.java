package jp.co.toho.batchrep.definedata;

import java.io.IOException;

import jp.co.toho.batchrep.baseitem.ExcelCoord;
import jp.co.toho.reportStrategy.IReportStrategy;

/**
 * 項目定義ファイル（XML）内の1項目分の定義情報。<br>
 * "item"タグのデータを保持する。
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
abstract class Item extends ExcelCoord {
	/** 項目名 */
	private String name;

	/**
	 * コンストラクタ。
	 * 
	 * @param name 項目名
	 * @param rowIndex 行INDEX
	 * @param colIndex 列INDEX
	 */
	public Item(String name, int rowIndex, int colIndex) {
		super(rowIndex, colIndex);
		this.name = name;
	}

	/**
	 * 項目名を取得します。
	 * 
	 * @return 項目名
	 */
	public String getName() {
		return name;
	}

	/**
	 * 項目名を設定します。
	 * 
	 * @param name 項目名
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * 指定シート・セルに値をセット。
	 * 
	 * @param delegateReportStrategy IReportStrategyインスタンスの委譲
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colName 列名
	 * @param value 設定値
	 * @throws IOException
	 */
	public abstract void setCellValue(IReportStrategy delegateReportStrategy, int sheetIndex, int rowIndex, int colIndex, String value)
			throws IOException;
}
