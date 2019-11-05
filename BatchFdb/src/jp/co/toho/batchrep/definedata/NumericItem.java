package jp.co.toho.batchrep.definedata;

import java.io.IOException;

import jp.co.toho.reportStrategy.IReportStrategy;

/**
 * 項目定義ファイル（XML）内の1項目分の定義情報。<br>
 * "item"タグのデータを保持する。 type="numeric"用
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
class NumericItem extends Item {

	/**
	 * コンストラクタ。
	 * 
	 * @param name 項目名
	 * @param rowIndex 行INDEX
	 * @param colIndex 列INDEX
	 */
	public NumericItem(String name, int rowIndex, int colIndex) {
		super(name, rowIndex, colIndex);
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
	 * @see jp.co.toho.batchrep.definedata.Item#setCellValue(jp.co.toho.reportStrategy.IReportStrategy, int, int,
	 *      int, java.lang.String)
	 */
	@Override
	public void setCellValue(IReportStrategy delegateReportStrategy, int sheetIndex, int rowIndex, int colIndex, String value) throws IOException {
		if (value != null) {
			delegateReportStrategy.setCellValue(sheetIndex, rowIndex, colIndex, Double.parseDouble(value));
		}
	}

	/*
	 * (非 Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("NumericItem [name=");
		builder.append(getName());
		builder.append(", rowIndex=");
		builder.append(getRowIndex());
		builder.append(", colIndex=");
		builder.append(getColIndex());
		builder.append("]");
		return builder.toString();
	}

}
