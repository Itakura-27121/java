package jp.co.toho.fdbFoodInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import jp.co.toho.intra.kikaku.IntraKikakuReportConst;

/**
 * FDB商品情報のデータ
 * 
 * @version 10.8.26 新規作成 By 鈴木
 */
public class FdbShohinData {

	/** 商品情報(全て文字列表現) */
	private List<String> dataShohin = new ArrayList<String>();

	/**
	 * @return 商品情報
	 */
	public List<String> getDataShohin() {
		return dataShohin;
	}
	/**
	 * @param dataShohin 商品情報
	 */
	public void setDataShohin(List<String> dataShohin) {
		this.dataShohin = dataShohin;
	}

	/**
	 * @return 使用資材のマップ
	 */
	public Map<String, String> getUseMaterialMap() {

		Map<String, String> useMaterialMap = new TreeMap<String, String>();

		// 入力が無い場合空のマップを返却する
		if ((dataShohin.get(IntraKikakuReportConst.cSHN_SEQ_USE_MATERIAL) == null)
				|| (dataShohin.get(IntraKikakuReportConst.cSHN_SEQ_USE_MATERIAL_PART_NAME) == null)
				|| ("".equals(dataShohin.get(IntraKikakuReportConst.cSHN_SEQ_USE_MATERIAL).trim()) == true)
				|| ("".equals(dataShohin.get(IntraKikakuReportConst.cSHN_SEQ_USE_MATERIAL_PART_NAME).trim()) == true)) {
			return useMaterialMap;
		}

		// 使用資材データをマップに格納して返却
		String[] codeMaterialList         = dataShohin.get(IntraKikakuReportConst.cSHN_SEQ_USE_MATERIAL).split("[$]", -1);
		String[] codeMaterialPartNameList = dataShohin.get(IntraKikakuReportConst.cSHN_SEQ_USE_MATERIAL_PART_NAME).split("[$]", -1);
		int size = (codeMaterialList.length > codeMaterialPartNameList.length ? codeMaterialPartNameList.length : codeMaterialList.length);
		for (int i = 0; i < size; i++) {
			if ("".equals(codeMaterialList[i]) == false) {
				useMaterialMap.put(codeMaterialList[i], codeMaterialPartNameList[i]);
			}
		}
		return useMaterialMap;
	}
}
