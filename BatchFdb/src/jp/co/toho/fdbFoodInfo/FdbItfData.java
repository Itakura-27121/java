package jp.co.toho.fdbFoodInfo;

import java.util.ArrayList;

/**
* FDBITF情報のデータ
*
* @version 10.8.26 新規作成 By 鈴木 
*/
public class FdbItfData {
	
	/** ITF情報（全て文字列表現） */
	private ArrayList<String> dataItf = new ArrayList<String>();
	
	/**
	 * @return ITF情報
	 */
	public ArrayList<String> getDataItf() {
		return dataItf;
	}
	/**
	 * @param dataItf ITF情報
	 */
	public void setDataItf(ArrayList<String> dataItf) {
		this.dataItf = dataItf;
	}
	
}
