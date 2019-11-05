package jp.co.toho.intra.kikaku;

import jp.co.toho.intra.IntraPropertiesLoader;

public class IntraKikakuDaoFactory {

	/**
	 * BatchFdbDaoÇê∂ê¨ÇµÇ‹Ç∑ÅB
	 * 
	 * @return BatchFdbDao
	 */
	public static IntraKikakuDao createIntraKikakuDao() {
		return new IntraKikakuDao(IntraPropertiesLoader.getDbUrl(), IntraPropertiesLoader.getDbUser(), IntraPropertiesLoader.getDbPass());
	}
	
}
