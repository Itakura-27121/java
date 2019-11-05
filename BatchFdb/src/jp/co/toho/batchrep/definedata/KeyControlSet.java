package jp.co.toho.batchrep.definedata;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CatalogWriteFacade.writeDataでのキーブレーク管理・判定用クラス
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
class KeyControlSet {
	/** シートKey */
	private String sheetKey;
	/** シート繰り返し上限 */
	private int sheetRepeatMax;
	/** 現在のシートキー値 */
	private String currentSheetKeyValue;
	/** 現在のシートINDEX */
	private int currentSheetIndex;
	/** ページKey */
	private String pageKey;
	/** ページ繰り返し上限 */
	private int pageRepeatMax;
	/** 現在のページキー値 */
	private String currentPageKeyValue;
	/** 現在のページINDEX */
	private int currentPageIndex;
	/** ブロックIdリスト */
	private List<String> blockIdList = new ArrayList<String>();
	/** ブロックKeyMap */
	private Map<String, String> blockKeyMap = new HashMap<String, String>();
	/** ブロック繰り返し上限Map */
	private HashMap<String, Integer> blockRepeatMaxMap = new HashMap<String, Integer>();
	/** 現在のブロックキー値Map */
	private Map<String, String> currentBlockKeyValueMap = new HashMap<String, String>();
	/** 現在のブロックINDEXMap */
	private Map<String, Integer> currentBlockIndexMap = new HashMap<String, Integer>();

	/**
	 * 初期リセット処理。
	 * 
	 * @param map 帳票データMap
	 */
	public void initialize(Map<String, String> map) {
		this.currentSheetIndex = 0;
		this.currentSheetKeyValue = map.get(this.sheetKey);
		this.currentPageIndex = 0;
		this.currentPageKeyValue = map.get(this.pageKey);
		for (String blockId : this.blockIdList) {
			String blockKey = this.blockKeyMap.get(blockId);
			this.currentBlockIndexMap.put(blockId, 0);
			this.currentBlockKeyValueMap.put(blockId, map.get(blockKey));
		}
	}

	/**
	 * シート上限オーバー判定。後処理は出来ない。
	 * 
	 * @return シートブレークする場合true
	 */
	public boolean isSheetLimitOver() {
		return (this.currentSheetIndex >= this.sheetRepeatMax);
	}

	/**
	 * ページ上限オーバー判定。シートブレークとなる。コントロールパラメタの後処理も実施。
	 * 
	 * @param map 帳票データMap
	 * @return シートブレークする場合true
	 */
	public boolean isPageLimitOver(Map<String, String> map) {
		if (this.currentPageIndex >= this.pageRepeatMax) {
			this.currentSheetIndex++;
			this.currentSheetKeyValue = map.get(this.sheetKey);
			this.currentPageIndex = 0;
			for (String blockId : this.blockIdList) {
				String blockKey = this.blockKeyMap.get(blockId);
				this.currentBlockIndexMap.put(blockId, 0);
				this.currentBlockKeyValueMap.put(blockId, map.get(blockKey));
			}
			return true;
		} else {
			return false;
		}
	}

	/**
	 * ブロック上限オーバー判定。ページブレークとなる。コントロールパラメタの後処理も実施。
	 * 
	 * @param map 帳票データMap
	 * @param index INDEX
	 * @return ページブレークの場合true
	 */
	public boolean isBlockLimitOver(Map<String, String> map, int index) {
		String blockId = this.blockIdList.get(index);
		if (this.currentBlockIndexMap.get(blockId) >= this.blockRepeatMaxMap.get(blockId)) {
			this.currentPageIndex++;
			this.currentPageKeyValue = map.get(this.pageKey);
			for (String blockId2 : this.blockIdList) {
				String blockKey = this.blockKeyMap.get(blockId2);
				this.currentBlockIndexMap.put(blockId2, 0);
				this.currentBlockKeyValueMap.put(blockId2, map.get(blockKey));
			}
			return true;
		} else {
			return false;
		}
	}

	/**
	 * シートキーブレーク判定。コントロールパラメタの後処理も実施。
	 * 
	 * @param map 帳票データMap
	 * @return シートキーブレークする場合true
	 */
	public boolean isSheetKeyBreak(Map<String, String> map) {
		String keyValue = map.get(this.sheetKey);
		if (keyValue != null && !keyValue.equals(this.currentSheetKeyValue)) {
			this.currentSheetIndex++;
			this.currentSheetKeyValue = keyValue;
			this.currentPageIndex = 0;
			this.currentPageKeyValue = map.get(this.pageKey);
			for (String blockId : this.blockIdList) {
				String blockKey = this.blockKeyMap.get(blockId);
				this.currentBlockIndexMap.put(blockId, 0);
				this.currentBlockKeyValueMap.put(blockId, map.get(blockKey));
			}
			return true;
		} else {
			return false;
		}

	}

	/**
	 * ページキーブレーク判定。コントロールパラメタの後処理も実施。
	 * 
	 * @param map 帳票データMap
	 * @return ページキーブレークする場合true
	 */
	public boolean isPageKeyBreak(Map<String, String> map) {
		String keyValue = map.get(this.pageKey);
		if (keyValue != null && !keyValue.equals(this.currentPageKeyValue)) {
			this.currentPageIndex++;
			this.currentPageKeyValue = keyValue;
			for (String blockId : this.blockIdList) {
				String blockKey = this.blockKeyMap.get(blockId);
				this.currentBlockIndexMap.put(blockId, 0);
				this.currentBlockKeyValueMap.put(blockId, map.get(blockKey));
			}
			return true;
		} else {
			if (this.blockIdList.isEmpty()) {
				// 固定項目しかない場合毎回ページブレーク
				this.currentPageIndex++;
				this.currentPageKeyValue = keyValue;
				return true;
			} else {
				return false;
			}
		}
	}

	/**
	 * ブロックキーブレーク判定。コントロールパラメタの後処理も実施。
	 * 
	 * @param map 帳票データMap
	 * @param index INDEX
	 * @return ブロックキーブレークする場合true
	 */
	public boolean isBlockKeyBreak(Map<String, String> map, int index) {
		String blockId = this.blockIdList.get(index);
		String blockKey = this.blockKeyMap.get(blockId);
		String keyValue = map.get(blockKey);
		if (keyValue == null || !keyValue.equals(this.currentBlockKeyValueMap.get(blockId))) {
			// ブロックキーBreak（※ブロックが1つの場合keyValue == nullで毎回Break）
			this.currentBlockIndexMap.put(blockId, this.currentBlockIndexMap.get(blockId) + 1);
			this.currentBlockKeyValueMap.put(blockId, keyValue);
			for (int otherIndex = index + 1; otherIndex < blockIdList.size(); otherIndex++) {
				String otherBlockId = this.blockIdList.get(otherIndex);
				String otherBlockKey = this.blockKeyMap.get(otherBlockId);
				this.currentBlockIndexMap.put(otherBlockId, 0);
				this.currentBlockKeyValueMap.put(otherBlockId, map.get(otherBlockKey));
			}
			return true;
		} else {
			return false;
		}
	}

	/**
	 * シートKeyを取得します。
	 * 
	 * @return シートKey
	 */
	public String getSheetKey() {
		return sheetKey;
	}

	/**
	 * シートKeyを設定します。
	 * 
	 * @param sheetKey シートKey
	 */
	public void setSheetKey(String sheetKey) {
		this.sheetKey = sheetKey;
	}

	/**
	 * シート繰り返し上限を取得します。
	 * 
	 * @return シート繰り返し上限
	 */
	public int getSheetRepeatMax() {
		return sheetRepeatMax;
	}

	/**
	 * シート繰り返し上限を設定します。
	 * 
	 * @param sheetRepeatMax シート繰り返し上限
	 */
	public void setSheetRepeatMax(int sheetRepeatMax) {
		this.sheetRepeatMax = sheetRepeatMax;
	}

	/**
	 * 現在のシートINDEXを取得します。
	 * 
	 * @return 現在のシートINDEX
	 */
	public int getCurrentSheetIndex() {
		return currentSheetIndex;
	}

	/**
	 * 現在のシートINDEXを設定します。
	 * 
	 * @param currentSheetIndex 現在のシートINDEX
	 */
	public void setCurrentSheetIndex(int currentSheetIndex) {
		this.currentSheetIndex = currentSheetIndex;
	}

	/**
	 * ページKeyを取得します。
	 * 
	 * @return ページKey
	 */
	public String getPageKey() {
		return pageKey;
	}

	/**
	 * ページKeyを設定します。
	 * 
	 * @param pageKey ページKey
	 */
	public void setPageKey(String pageKey) {
		this.pageKey = pageKey;
	}

	/**
	 * ページ繰り返し上限を取得します。
	 * 
	 * @return ページ繰り返し上限
	 */
	public int getPageRepeatMax() {
		return pageRepeatMax;
	}

	/**
	 * ページ繰り返し上限を設定します。
	 * 
	 * @param pageRepeatMax ページ繰り返し上限
	 */
	public void setPageRepeatMax(int pageRepeatMax) {
		this.pageRepeatMax = pageRepeatMax;
	}

	/**
	 * 現在のページキー値を取得します。
	 * 
	 * @return 現在のページキー値
	 */
	public String getCurrentPageKeyValue() {
		return currentPageKeyValue;
	}

	/**
	 * 現在のページキー値を設定します。
	 * 
	 * @param currentPageKeyValue 現在のページキー値
	 */
	public void setCurrentPageKeyValue(String currentPageKeyValue) {
		this.currentPageKeyValue = currentPageKeyValue;
	}

	/**
	 * 現在のページINDEXを取得します。
	 * 
	 * @return 現在のページINDEX
	 */
	public int getCurrentPageIndex() {
		return currentPageIndex;
	}

	/**
	 * 現在のページINDEXを設定します。
	 * 
	 * @param currentPageIndex 現在のページINDEX
	 */
	public void setCurrentPageIndex(int currentPageIndex) {
		this.currentPageIndex = currentPageIndex;
	}

	/**
	 * ブロックIdリストを取得します。
	 * 
	 * @return ブロックIdリスト
	 */
	public List<String> getBlockIdList() {
		return blockIdList;
	}

	/**
	 * ブロックKeyMapを取得します。
	 * 
	 * @return ブロックKeyMap
	 */
	public Map<String, String> getBlockKeyMap() {
		return blockKeyMap;
	}

	/**
	 * ブロック繰り返し上限Mapを取得します。
	 * 
	 * @return ブロック繰り返し上限Map
	 */
	public HashMap<String, Integer> getBlockRepeatMaxMap() {
		return blockRepeatMaxMap;
	}

	/**
	 * 現在のブロックキー値Mapを取得します。
	 * 
	 * @return 現在のブロックキー値Map
	 */
	public Map<String, String> getCurrentBlockKeyValueMap() {
		return currentBlockKeyValueMap;
	}

	/**
	 * 現在のブロックINDEXMapを取得します。
	 * 
	 * @return 現在のブロックINDEXMap
	 */
	public Map<String, Integer> getCurrentBlockIndexMap() {
		return currentBlockIndexMap;
	}
}
