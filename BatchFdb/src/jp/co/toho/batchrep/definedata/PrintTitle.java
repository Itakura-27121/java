package jp.co.toho.batchrep.definedata;

import java.util.ArrayList;
import java.util.List;

/**
 * 項目定義ファイル（XML）内の印刷タイトル用の定義情報。<br>
 * "printTitle"タグとその配下のデータを保持する。
 * 
 * @version Rev 12.10.26 No.12_008 国分(見積作成支援) 新規作成 by 吉村
 */
public class PrintTitle {
	/** "items"タグ配下の"item"タグ情報 */
	private List<Item> items = new ArrayList<Item>();

	/**
	 * コンストラクタ。
	 */
	public PrintTitle() {
		super();
	}

	/**
	 * "items"タグ配下の"item"タグ情報を取得します。
	 * 
	 * @return "items"タグ配下の"item"タグ情報
	 */
	public List<Item> getItems() {
		return items;
	}

	/**
	 * "items"タグ配下の"item"タグ情報を設定します。
	 * 
	 * @param items "items"タグ配下の"item"タグ情報
	 */
	public void setItems(List<Item> items) {
		this.items = items;
	}

	/*
	 * (非 Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("PrintTitle [items=");
		builder.append(items);
		builder.append("]");
		return builder.toString();
	}

}
