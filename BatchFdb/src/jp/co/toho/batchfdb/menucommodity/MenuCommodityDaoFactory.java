package jp.co.toho.batchfdb.menucommodity;

import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;

/**
 * MenuCommodityDao生成用のクラス
 * 
 * @author ？？
 * @version Rev ??.??.?? 新規作成 by ？？
 */
public class MenuCommodityDaoFactory {

	/**
	 * MenuCommodityDaoを生成します。
	 * 
	 * @return MenuCommodityDao
	 */
	public static MenuCommodityDao createMenuCommodityDao() {
		return new MenuCommodityDao(BatchFdbPropertiesLoader.getDbUrl(), BatchFdbPropertiesLoader.getDbUser(), BatchFdbPropertiesLoader.getDbPass());
	}

}