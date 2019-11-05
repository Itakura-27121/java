package jp.co.toho.batchfdb.recipeoriginprice;

import java.util.List;

import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;
import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;

public class RecipeOriginPriceMain {
	
	/** 引数格納 */
	private RecipeOriginPriceArguments m_Argument;
	/** データアクセスオブジェクト */
	private RecipeOriginPriceDao m_Dao;
	/** レシピデータ配列 */
	List<RecipeOriginPriceFDBData> recipeDataList;
	/** テンプレートファイル名 */
	String fileTemplate;
	/** 帳票ファイル操作オブジェクト */
	RecipeOriginPriceOutputExcel outputExcel = new RecipeOriginPriceOutputExcel();
	
	/**
	 * レシピ原価表出力のメイン処理。
	 *
	 * @param args コマンドライン引数
	 * @author y.ikematsu
	 */
	public void main(String[] args) {
		
		//-----------------------------------------
		// 初期化処理実行
		//-----------------------------------------
		try {
			// コマンドライン引数をセット
			m_Argument = new RecipeOriginPriceArguments();
			m_Argument.ReadArgument(args);
			
			// 設定ファイルの読込み
			BatchFdbPropertiesLoader.initialize();
			
			// ログ機能初期化
			BaseLogging.inisitalize(m_Argument.getOutputFlg(), BatchFdbPropertiesLoader.getLogFolder(), "RecipeOriginPrice");
			
		} catch (Exception e) {
			e.printStackTrace();
			return;
		}
		
		
		//-----------------------------------------
		// メイン処理実行
		//-----------------------------------------
		try {
			BaseLogging.eventlog("◆◆◆処理開始◆◆◆");
			
			// DB接続
			m_Dao = RecipeOriginPriceDaoFactory.createMenuCommodityDao();
			this.setProcessStatus(10);
			
			// FDB商品情報取得
			this.getFdbFoodInfo();
			this.setProcessStatus(90);

			// 帳票出力処理
			this.outputReport();
			
			BaseLogging.eventlog("◆◆◆処理終了◆◆◆");
			this.setProcessStatus(100);
			
		} catch (Exception e) {	
			e.printStackTrace();
		} finally {
			m_Dao.close();
		}
		
	}
	
	/**
	 * FDB商品情報取得
	 */
	private void getFdbFoodInfo() {
		List<String> listJoinTbl = null;
		
		try {
			
			// 表示データの件数チェック
			long cntKensu = m_Dao.selectRecipeDataCount(m_Argument);
			if (cntKensu == 0) {
				setProcessStatus(RecipeOriginPriceDao.STATUS_NUM_ERR_NONEXIST_FOOD);
				BaseLogging.eventlog("表示データが存在しないため処理終了");				
				System.exit(1);
				return;
			}
			setProcessStatus(50);
			
			// テンプレートファイル読込
			fileTemplate = m_Dao.selectFileTemplate(m_Argument);
			
			// テーブルの取得(Excelテンプレートファイルより)
			listJoinTbl = outputExcel.getJoinTableNameFromTemplateFile(fileTemplate, m_Argument);
			
			// 出力対象データの取得
			recipeDataList = m_Dao.selectDataList(m_Argument, listJoinTbl);
			
			
		} catch (Exception e) {
			setProcessStatus(RecipeOriginPriceDao.STATUS_NUM_ERR_GET_FDB_INFO);
			// エラーログ
			BaseLogging.errorlog("FDB商品情報取得処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new DataAccessException(e);
		}
		
	}
	
	/**
	 * 帳票出力
	 */
	private void outputReport() {
		
		try {
			
			// Excelに出力
			outputExcel.outputExcelFileRecipeOriginPrice(fileTemplate, m_Argument, recipeDataList);
			
		} catch (Exception e) {
			setProcessStatus(RecipeOriginPriceDao.STATUS_NUM_ERR_OUTPUT_EXCEL);
			// エラーログ
			BaseLogging.errorlog("帳票出力処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new DataAccessException(e);
		}
		
	}

	/**
	 * 処理状況設定
	 * @param percent 処理パーセント
	 */
	public void setProcessStatus(int percent) {
		try {
			if (m_Dao.selectProgressPercent(m_Argument.getSessionid(), m_Argument.getCreateDate()) == true) {
				m_Dao.updateProgressPercent(m_Argument.getSessionid(), m_Argument.getCreateDate(), percent);
			}else{
				m_Dao.insertProgressPercent(m_Argument.getSessionid(), m_Argument.getCreateDate(), percent);
			}
		} catch (Exception e) {
			BaseLogging.errorlog("処理状況更新中にエラーが発生しました");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
	}
	
}
