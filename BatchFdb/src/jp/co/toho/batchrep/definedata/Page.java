package jp.co.toho.batchrep.definedata;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jp.co.toho.batchrep.baseitem.ExcelBlock;

/**
 * 項目定義ファイル（XML）内の1ページ分の定義情報。<br>
 * "page"タグとその配下のデータを保持する。
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
class Page extends ExcelBlock {
	/** ブレーク用キー項目名 */
	private String key;
	/** 繰り返し最大回数 */
	private int repeatMax;
	/** 改ページ可否 */
	private boolean rowBreak;
	/** "fixedItems"タグ配下の"item"タグ情報 */
	private List<Item> fixedItems = new ArrayList<Item>();
	/** "blockItems"タグと配下の情報 */
	private Map<String, BlockItems> blockItemsMap = new LinkedHashMap<String, BlockItems>();

	/**
	 * コンストラクタ。
	 * 
	 * @param key ブレーク用キー項目名
	 * @param rowIndex 行INDEX
	 * @param colIndex 列INDEX
	 * @param rowCount 行数
	 * @param colCount 列数
	 * @param repeatMax 繰り返し最大回数
	 * @param rowBreak 改ページ可否
	 */
	public Page(String key, int rowIndex, int colIndex, int rowCount, int colCount, int repeatMax, boolean rowBreak) {
		super(rowIndex, colIndex, rowCount, colCount);
		this.key = key;
		this.repeatMax = repeatMax;
		this.rowBreak = rowBreak;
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
	 * 改ページ可否を取得します。
	 * 
	 * @return 改ページ可否
	 */
	public boolean isRowBreak() {
		return rowBreak;
	}

	/**
	 * 改ページ可否を設定します。
	 * 
	 * @param rowBreak 改ページ可否
	 */
	public void setRowBreak(boolean rowBreak) {
		this.rowBreak = rowBreak;
	}

	/**
	 * "fixedItems"タグ配下の"item"タグ情報を取得します。
	 * 
	 * @return "fixedItems"タグ配下の"item"タグ情報
	 */
	public List<Item> getFixedItems() {
		return fixedItems;
	}

	/**
	 * "fixedItems"タグ配下の"item"タグ情報を設定します。
	 * 
	 * @param fixedItems "fixedItems"タグ配下の"item"タグ情報
	 */
	public void setFixedItems(List<Item> fixedItems) {
		this.fixedItems = fixedItems;
	}

	/**
	 * "blockItems"タグと配下の情報を取得します。
	 * 
	 * @return "blockItems"タグと配下の情報
	 */
	public Map<String, BlockItems> getBlockItemsMap() {
		return blockItemsMap;
	}

	/**
	 * "blockItems"タグと配下の情報を設定します。
	 * 
	 * @param blockItemsMap "blockItems"タグと配下の情報
	 */
	public void setBlockItemsMap(Map<String, BlockItems> blockItemsMap) {
		this.blockItemsMap = blockItemsMap;
	}

	/*
	 * (非 Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Page [rowIndex=");
		builder.append(super.getRowIndex());
		builder.append(", colIndex=");
		builder.append(super.getColIndex());
		builder.append(", rowCount=");
		builder.append(super.getRowCount());
		builder.append(", colCount=");
		builder.append(super.getColCount());
		builder.append(", repeatMax=");
		builder.append(repeatMax);
		builder.append(", rowBreak=");
		builder.append(rowBreak);
		builder.append(", fixedItems=");
		builder.append(fixedItems);
		builder.append(", blockItemsMap=");
		builder.append(blockItemsMap);
		builder.append("]");
		return builder.toString();
	}

}
