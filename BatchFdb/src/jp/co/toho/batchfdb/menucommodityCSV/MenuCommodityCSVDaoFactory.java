package jp.co.toho.batchfdb.menucommodityCSV;

import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;


/**
 * MenuCommodityCSVDao生成用のクラス
 * 
 * @author ？？
 * @version Rev ??.??.?? 新規作成 by ？？
 */
public class MenuCommodityCSVDaoFactory {

	/**
	 * MenuCommodityCSVDaoを生成します。
	 * 
	 * @return MenuCommodityCSVDao
	 */
	public static MenuCommodityCSVDao createMenuCommodityDao() {
		return new MenuCommodityCSVDao(BatchFdbPropertiesLoader.getDbUrl(), BatchFdbPropertiesLoader.getDbUser(),
				BatchFdbPropertiesLoader.getDbPass());
	}

}