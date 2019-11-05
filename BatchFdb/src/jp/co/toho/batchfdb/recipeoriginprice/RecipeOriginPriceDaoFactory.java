package jp.co.toho.batchfdb.recipeoriginprice;

import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;

public class RecipeOriginPriceDaoFactory {

	/**
	 * BatchFdbDaoÇê∂ê¨ÇµÇ‹Ç∑ÅB
	 * 
	 * @return BatchFdbDao
	 */
	public static RecipeOriginPriceDao createMenuCommodityDao() {
		return new RecipeOriginPriceDao (BatchFdbPropertiesLoader.getDbUrl(), BatchFdbPropertiesLoader.getDbUser(), BatchFdbPropertiesLoader.getDbPass());
	}
	
}