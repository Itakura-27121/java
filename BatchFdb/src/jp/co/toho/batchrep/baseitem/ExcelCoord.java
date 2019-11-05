package jp.co.toho.batchrep.baseitem;

/**
 * Excel用のセル座標を表すクラス。<br>
 * サブクラスでは相対座標となる。<br>
 * 例）"A1"→rowIndex=1,colIndex=1
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
public abstract class ExcelCoord {
	/** 行INDEX */
	private int rowIndex;
	/** 列INDEX */
	private int colIndex;

	/**
	 * デフォルトコンストラクタ。
	 */
	public ExcelCoord() {
		super();
	}

	/**
	 * コンストラクタ。
	 * 
	 * @param rowIndex 行INDEX
	 * @param colIndex 列INDEX
	 */
	public ExcelCoord(int rowIndex, int colIndex) {
		super();
		this.rowIndex = rowIndex;
		this.colIndex = colIndex;
	}

	/**
	 * 行INDEXを取得します。
	 * 
	 * @return 行INDEX
	 */
	public int getRowIndex() {
		return rowIndex;
	}

	/**
	 * 行INDEXを設定します。
	 * 
	 * @param rowIndex 行INDEX
	 */
	public void setRowIndex(int rowIndex) {
		this.rowIndex = rowIndex;
	}

	/**
	 * 列INDEXを取得します。
	 * 
	 * @return 列INDEX
	 */
	public int getColIndex() {
		return colIndex;
	}

	/**
	 * 列INDEXを設定します。
	 * 
	 * @param colIndex 列INDEX
	 */
	public void setColIndex(int colIndex) {
		this.colIndex = colIndex;
	}

	/*
	 * (非 Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("ExcelCoord [colIndex=");
		builder.append(colIndex);
		builder.append(", rowIndex=");
		builder.append(rowIndex);
		builder.append("]");
		return builder.toString();
	}

}
