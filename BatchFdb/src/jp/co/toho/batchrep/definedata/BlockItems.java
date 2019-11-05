package jp.co.toho.batchrep.definedata;

import java.util.ArrayList;
import java.util.List;

import jp.co.toho.batchrep.baseitem.ExcelBlock;

/**
 * 項目定義ファイル（XML）内の繰り返し領域の定義情報。<br>
 * "blockItems"タグとその配下のデータを保持する。<br>
 * 2013/09/10 現在は、ブロックは１つのみ(複数存在しない)
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 * @version Rev 13.9.10 ブロック横ループ対応(国分見積作成支援対応） by tamura
 */
class BlockItems extends ExcelBlock {
	/** 識別子 */
	private String id;
	/** ブレーク用キー項目名 */
	private String key;
	/** 繰り返し最大回数 */
	private int repeatMax;
	/** "blockItems"タグ配下の"item"タグ情報 */
	private List<Item> itemList = new ArrayList<Item>();
	/** 横ループ繰り返し最大回数 */
	private int repeatHorizonMax;

	/**
	 * コンストラクタ。
	 * 
	 * @param id 識別子
	 * @param key ブレーク用キー項目名
	 * @param rowIndex 行INDEX
	 * @param colIndex 列INDEX
	 * @param rowCount 行数
	 * @param colCount 列数
	 * @param repeatMax 繰り返し最大回数
	 */
	public BlockItems(String id, String key, int rowIndex, int colIndex, int rowCount, int colCount, int repeatMax) {
		super(rowIndex, colIndex, rowCount, colCount);
		this.id = id;
		this.key = key;
		this.repeatMax = repeatMax;
		this.repeatHorizonMax = 1;
	}

	/**
	 * コンストラクタ。
	 * 
	 * @param id 識別子
	 * @param key ブレーク用キー項目名
	 * @param rowIndex 行INDEX
	 * @param colIndex 列INDEX
	 * @param rowCount 行数
	 * @param colCount 列数
	 * @param repeatMax 繰り返し最大回数
	 * @param repeatHorizonMax 横ループ繰り返し最大回数
	 */
	public BlockItems(String id, String key, int rowIndex, int colIndex, int rowCount, int colCount, int repeatMax, int repeatHorizonMax) {
		this(id, key, rowIndex, colIndex, rowCount, colCount, repeatMax);
		this.repeatHorizonMax = repeatHorizonMax;
	}

	/**
	 * 識別子を取得します。
	 * 
	 * @return 識別子
	 */
	public String getId() {
		return id;
	}

	/**
	 * 識別子を設定します。
	 * 
	 * @param id 識別子
	 */
	public void setId(String id) {
		this.id = id;
	}

	/**
	 * ブレーク用キー項目名を取得します。
	 * @return ブレーク用キー項目名
	 */
	public String getKey() {
	    return key;
	}

	/**
	 * ブレーク用キー項目名を設定します。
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
	 * 横ループ繰り返し最大回数を取得します。
	 * 
	 * @return 横ループ繰り返し最大回数
	 */
	public int getRepeatHorizonMax() {
		return repeatHorizonMax;
	}

	/**
	 * 横ループ繰り返し最大回数を設定します。
	 * 
	 * @param repeatHorizonMax 横ループ繰り返し最大回数
	 */
	public void setRepeatHorizonMax(int repeatHorizonMax) {
		this.repeatHorizonMax = repeatHorizonMax;
	}

	/**
	 * "blockItems"タグ配下の"item"タグ情報を取得します。
	 * 
	 * @return "blockItems"タグ配下の"item"タグ情報
	 */
	public List<Item> getItemList() {
		return itemList;
	}

	/**
	 * "blockItems"タグ配下の"item"タグ情報を設定します。
	 * 
	 * @param itemList "blockItems"タグ配下の"item"タグ情報
	 */
	public void setItemList(List<Item> itemList) {
		this.itemList = itemList;
	}

	/*
	 * (非 Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("BlockItems [id=");
		builder.append(id);
		builder.append(", rowIndex=");
		builder.append(super.getRowIndex());
		builder.append(", colIndex=");
		builder.append(super.getColIndex());
		builder.append(", rowCount=");
		builder.append(super.getRowCount());
		builder.append(", colCount=");
		builder.append(super.getColCount());
		builder.append(", repeatMax=");
		builder.append(repeatMax);
		builder.append(", repeatHorizonMax=");
		builder.append(repeatHorizonMax);
		builder.append(", itemList=");
		builder.append(itemList);
		builder.append("]");
		return builder.toString();
	}

}
