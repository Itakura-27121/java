package jp.co.toho.batchrep.eigyodr;

import java.util.HashMap;
import java.util.Map;

/**
 * Excel/Calcの行挿入状況を管理するクラス。<br>
 * スレッドセーフではない。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
class EigyoDRShiftCountManager {

	/**
	 * 行挿入状況管理用。<br>
	 * キー：起点行、値：複製された行数（初期は1）
	 */
	private Map<Integer, Integer> shiftMap = new HashMap<Integer, Integer>();

	/**
	 * 指定された行番号(1始まり)の、シフト影響を計算した現在の行番号(1始まり)を返却する。
	 * 
	 * @param rowIndexDefault テンプレートファイル上の行番号(1始まり)
	 * @return シフト影響を計算した現在の行番号(1始まり)
	 */
	public int getRowIndexCurrent(int rowIndexDefault) {
		int rowIndex = 1;
		for (int index = 1; index < rowIndexDefault; index++) {
			Integer count = this.shiftMap.get(index);
			if (count == null) {
				count = 1;
				this.shiftMap.put(index, count);
			}
			rowIndex += count;
		}
		return rowIndex;
	}

	/**
	 * シフト情報の取得。
	 * 
	 * @param fromRowIndex 起点行INDEX
	 * @param toRowIndex 目標行INDEX
	 * @return コピー元行INDEX
	 */
	public int getRowIndexShiftFrom(int fromRowIndex, int toRowIndex) {
		int rowIndex = getRowIndexCurrent(fromRowIndex);
		Integer count = this.shiftMap.get(fromRowIndex);
		if (count == null) {
			count = 1;
		}
		if (rowIndex + count - 1 >= toRowIndex) {
			return toRowIndex;
		}
		this.shiftMap.put(fromRowIndex, toRowIndex - rowIndex + 1);
		return rowIndex + count - 1;
	}
}
