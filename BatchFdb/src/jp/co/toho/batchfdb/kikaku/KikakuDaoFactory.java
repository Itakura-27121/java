package jp.co.toho.batchfdb.kikaku;

import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;

public class KikakuDaoFactory {

	/**
	 * KikakuDaoÇê∂ê¨ÇµÇ‹Ç∑ÅB
	 * 
	 * @return BatchFdbDao
	 */
	public static KikakuDao createKikakuDao() {
		
		return new KikakuDao(BatchFdbPropertiesLoader.getDbUrl(), BatchFdbPropertiesLoader.getDbUser(), BatchFdbPropertiesLoader.getDbPass());
	}
	
}
