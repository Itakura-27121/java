package jp.co.toho.batchrep.eigyodr;

import java.util.ArrayList;
import java.util.List;

/**
 * 項目定義ファイル（XML）内の1項目分の定義情報。<br>
 * "item"タグまたは"group"タグとその子要素のデータを保持する。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
public class EigyoDRDefineItem {
	/** 項目名 */
	private String name;
	/** 数値型かどうか */
	private boolean isNumeric;
	/** レイアウト縦位置 */
	private int rowIndex;
	/** レイアウト横位置 */
	private int colIndex;
	/** 繰り返しキー */
	private String key;
	/** 繰り返し回数（正:有限、0以下:全項目） */
	private int repeatCount;
	/** 繰り返し方向判定・縦 */
	private boolean isVertical;
	/** あふれ件数縦位置 */
	private int overCountRow;
	/** あふれ件数横位置 */
	private int overCountCol;
	/** 子要素リスト(子要素リストがある場合のみ繰り返しが有効) */
	private List<EigyoDRDefineItem> childList = new ArrayList<EigyoDRDefineItem>();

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
	 * 数値型かどうかを取得します。
	 * 
	 * @return 数値型かどうか
	 */
	public boolean isNumeric() {
		return isNumeric;
	}

	/**
	 * 数値型かどうかを設定します。
	 * 
	 * @param isNumeric 数値型かどうか
	 */
	public void setNumeric(boolean isNumeric) {
		this.isNumeric = isNumeric;
	}

	/**
	 * レイアウト縦位置を取得します。
	 * 
	 * @return レイアウト縦位置
	 */
	public int getRowIndex() {
		return rowIndex;
	}

	/**
	 * レイアウト縦位置を設定します。
	 * 
	 * @param rowIndex レイアウト縦位置
	 */
	public void setRowIndex(int rowIndex) {
		this.rowIndex = rowIndex;
	}

	/**
	 * レイアウト横位置を取得します。
	 * 
	 * @return レイアウト横位置
	 */
	public int getColIndex() {
		return colIndex;
	}

	/**
	 * レイアウト横位置を設定します。
	 * 
	 * @param colIndex レイアウト横位置
	 */
	public void setColIndex(int colIndex) {
		this.colIndex = colIndex;
	}

	/**
	 * 繰り返しキーを取得します。
	 * 
	 * @return 繰り返しキー
	 */
	public String getKey() {
		return key;
	}

	/**
	 * 繰り返しキーを設定します。
	 * 
	 * @param key 繰り返しキー
	 */
	public void setKey(String key) {
		this.key = key;
	}

	/**
	 * 繰り返し回数（正:有限、0以下:全項目）を取得します。
	 * 
	 * @return 繰り返し回数（正:有限、0以下:全項目）
	 */
	public int getRepeatCount() {
		return repeatCount;
	}

	/**
	 * 繰り返し回数（正:有限、0以下:全項目）を設定します。
	 * 
	 * @param repeatCount 繰り返し回数（正:有限、0以下:全項目）
	 */
	public void setRepeatCount(int repeatCount) {
		this.repeatCount = repeatCount;
	}

	/**
	 * 繰り返し方向判定・縦を取得します。
	 * 
	 * @return 繰り返し方向判定・縦
	 */
	public boolean isVertical() {
		return isVertical;
	}

	/**
	 * 繰り返し方向判定・縦を設定します。
	 * 
	 * @param isVertical 繰り返し方向判定・縦
	 */
	public void setVertical(boolean isVertical) {
		this.isVertical = isVertical;
	}

	/**
	 * あふれ件数縦位置を取得します。
	 * 
	 * @return あふれ件数縦位置
	 */
	public int getOverCountRow() {
		return overCountRow;
	}

	/**
	 * あふれ件数縦位置を設定します。
	 * 
	 * @param overCountRow あふれ件数縦位置
	 */
	public void setOverCountRow(int overCountRow) {
		this.overCountRow = overCountRow;
	}

	/**
	 * あふれ件数横位置を取得します。
	 * 
	 * @return あふれ件数横位置
	 */
	public int getOverCountCol() {
		return overCountCol;
	}

	/**
	 * あふれ件数横位置を設定します。
	 * 
	 * @param overCountCol あふれ件数横位置
	 */
	public void setOverCountCol(int overCountCol) {
		this.overCountCol = overCountCol;
	}

	/**
	 * 子要素リスト(子要素リストがある場合のみ繰り返しが有効)を取得します。
	 * 
	 * @return 子要素リスト(子要素リストがある場合のみ繰り返しが有効)
	 */
	public List<EigyoDRDefineItem> getChildList() {
		return childList;
	}

	/**
	 * 子要素リスト(子要素リストがある場合のみ繰り返しが有効)を設定します。
	 * 
	 * @param childList 子要素リスト(子要素リストがある場合のみ繰り返しが有効)
	 */
	public void setChildList(List<EigyoDRDefineItem> childList) {
		this.childList = childList;
	}

	/*
	 * (非 Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("EigyoDRDefineItem [childList=");
		builder.append(childList);
		builder.append(", colIndex=");
		builder.append(colIndex);
		builder.append(", isNumeric=");
		builder.append(isNumeric);
		builder.append(", isVertical=");
		builder.append(isVertical);
		builder.append(", key=");
		builder.append(key);
		builder.append(", name=");
		builder.append(name);
		builder.append(", overCountCol=");
		builder.append(overCountCol);
		builder.append(", overCountRow=");
		builder.append(overCountRow);
		builder.append(", repeatCount=");
		builder.append(repeatCount);
		builder.append(", rowIndex=");
		builder.append(rowIndex);
		builder.append("]");
		return builder.toString();
	}
}
