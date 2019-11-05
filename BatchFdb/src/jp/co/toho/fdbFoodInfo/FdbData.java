package jp.co.toho.fdbFoodInfo;

import java.util.List;

/**
 * FDB商品情報のデータ
 * 
 * @version Rev 10.8.26 新規作成 By 鈴木
 * @version Rev 14.7.23 No.14_004 食の安心情報 商品登録元情報を追加 by 吉村
 */
public class FdbData {

	/** FDB商品情報（全て文字列表現） */
	private FdbShohinData shohinData;
	/** ITF情報配列 */
	private List<FdbItfData> itfDataList;
	/** 画像情報配列 */
	private List<FdbImageData> imageDataList;
	/** 商品登録元情報 */
	private String shohinTourokuMoto;

	/**
	 * @return FDB商品情報
	 */
	public FdbShohinData getShohinData() {
		return shohinData;
	}
	/**
	 * @param shohinData FDB商品情報
	 */
	public void setShohinDataList(FdbShohinData shohinData) {
		this.shohinData = shohinData;
	}

	/**
	 * @return ITF情報配列
	 */
	public List<FdbItfData> getItfDataList() {
		return itfDataList;
	}
	/**
	 * @param itfDataList ITF情報配列
	 */
	public void setItfDataList(List<FdbItfData> itfDataList) {
		this.itfDataList = itfDataList;
	}

	/**
	 * @return 画像情報配列
	 */
	public List<FdbImageData> getImageDataList() {
		return imageDataList;
	}
	/**
	 * @param imageDataList 画像情報配列
	 */
	public void setImageDataList(List<FdbImageData> imageDataList) {
		this.imageDataList = imageDataList;
	}
	/**
	 * 商品登録元情報を取得します。
	 * @return 商品登録元情報
	 */
	public String getShohinTourokuMoto() {
	    return shohinTourokuMoto;
	}
	/**
	 * 商品登録元情報を設定します。
	 * @param shohinTourokuMoto 商品登録元情報
	 */
	public void setShohinTourokuMoto(String shohinTourokuMoto) {
	    this.shohinTourokuMoto = shohinTourokuMoto;
	}

}
