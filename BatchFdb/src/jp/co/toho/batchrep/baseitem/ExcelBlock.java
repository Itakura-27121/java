package jp.co.toho.batchrep.baseitem;

/**
 * Excel用の矩形領域を表すクラス。<br>
 * 例）"A1:C2"→rowIndex=1,colIndex=1,rowCount=2,colCount=3
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
public abstract class ExcelBlock extends ExcelCoord {
	/** 行数 */
	private int rowCount;
	/** 列数 */
	private int colCount;

	/**
	 * デフォルトコンストラクタ。
	 */
	public ExcelBlock() {
		super();
	}

	/**
	 * コンストラクタ。
	 * 
	 * @param rowIndex 行INDEX
	 * @param colIndex 列INDEX
	 * @param rowCount 行数
	 * @param colCount 列数
	 */
	public ExcelBlock(int rowIndex, int colIndex, int rowCount, int colCount) {
		super(rowIndex, colIndex);
		this.rowCount = rowCount;
		this.colCount = colCount;
	}

	/**
	 * 行数を取得します。
	 * 
	 * @return 行数
	 */
	public int getRowCount() {
		return rowCount;
	}

	/**
	 * 行数を設定します。
	 * 
	 * @param rowCount 行数
	 */
	public void setRowCount(int rowCount) {
		this.rowCount = rowCount;
	}

	/**
	 * 列数を取得します。
	 * 
	 * @return 列数
	 */
	public int getColCount() {
		return colCount;
	}

	/**
	 * 列数を設定します。
	 * 
	 * @param colCount 列数
	 */
	public void setColCount(int colCount) {
		this.colCount = colCount;
	}

	/*
	 * (非 Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("ExcelBlock [colIndex=");
		builder.append(super.getColIndex());
		builder.append(", rowIndex=");
		builder.append(super.getRowIndex());
		builder.append(", colCount=");
		builder.append(colCount);
		builder.append(", rowCount=");
		builder.append(rowCount);
		builder.append("]");
		return builder.toString();
	}

}
