package jp.co.toho.batchrep.definedata;

import java.io.IOException;

import jp.co.toho.reportStrategy.IReportStrategy;

/**
 * 項目定義ファイル（XML）内の1項目分の定義情報。<br>
 * "item"タグのデータを保持する。 type="string"用(分割あり)
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
class SplitStringItem extends StringItem {

	/** 分割文字 */
	private String splitchar;
	/** 分割出力最大数 */
	private int splitmax;

	/**
	 * コンストラクタ。
	 * 
	 * @param name 項目名
	 * @param rowIndex 行INDEX
	 * @param colIndex 列INDEX
	 * @param splitchar 分割文字
	 * @param splitmax 分割出力最大数
	 */
	public SplitStringItem(String name, int rowIndex, int colIndex, String splitchar, int splitmax) {
		super(name, rowIndex, colIndex);
		this.splitchar = splitchar;
		this.splitmax = splitmax;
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
			String[] split = value.split(this.splitchar);
			int idx = 0;
			while (idx < split.length && idx < this.splitmax - 1) {
				delegateReportStrategy.setCellValue(sheetIndex, rowIndex + idx, colIndex, split[idx]);
				idx++;
			}
			if (split.length - idx > 0) {
				String message = String.format("残り%1$s項目", Integer.toString(split.length - idx));
				delegateReportStrategy.setCellValue(sheetIndex, rowIndex + idx, colIndex, message);
			}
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
		builder.append("SplitStringItem [name=");
		builder.append(getName());
		builder.append(", rowIndex=");
		builder.append(getRowIndex());
		builder.append(", colIndex=");
		builder.append(getColIndex());
		builder.append(", splitchar=");
		builder.append(splitchar);
		builder.append(", splitmax=");
		builder.append(splitmax);
		builder.append("]");
		return builder.toString();
	}

}
