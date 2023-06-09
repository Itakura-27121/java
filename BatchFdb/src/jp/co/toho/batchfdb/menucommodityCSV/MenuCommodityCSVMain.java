package jp.co.toho.batchfdb.menucommodityCSV;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;
import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;
import jp.co.toho.util.UtilityCompare;

/**
 * バッチ処理のメイン処理クラス。
 * 
 * @author ？？,吉村
 * @version Rev ??.??.?? 新規作成 by ？？
 * @version Rev 14.7.18 No.14_004 食の安心情報 アレルゲンにカシューナッツとごまを追加・カロリー表記を修正・登録情報を追加 by 吉村
 * @varsion Rev 23.6.9 警告対応 by 吉村
 */
public class MenuCommodityCSVMain {

	/** 引数格納 */
	private MenuCommodityCSVArguments m_Argument;
	/** データアクセスオブジェクト */
	private MenuCommodityCSVDao m_Dao;
	/** メニュー名称のマップ */
	private Map<String, String> menuMap;
	/** 商品情報検索条件 */
	private MenuCommodityCSVProductInfoSearchParameter menuCommodityProductInfoSearchParameter;
	/** FDB商品情報 */
	private List<MenuCommodityCSVFDBData> menuCommodityCSVFDBDataList;

	/**
	 * メニュー別商品情報CSV出力のメイン処理。
	 *
	 * @param args コマンドライン引数
	 */
	public void main(String[] args) {

		// -----------------------------------------
		// 初期化処理実行
		// -----------------------------------------
		try {
			// コマンドライン引数をセット
			m_Argument = new MenuCommodityCSVArguments();
			m_Argument.ReadArgument(args);

			// 設定ファイルの読込み
			BatchFdbPropertiesLoader.initialize();

			// ログ機能初期化
			BaseLogging.inisitalize(m_Argument.getOutputFlg(), BatchFdbPropertiesLoader.getLogFolder(), "menuCommodityCSV");
			BaseLogging.debuglog("引数：%s%n" +
					"----------------------------------------------------------------------%n" +
					"SESSIONID             ：%s%n" +
					"作成日時              ：%s%n" +
					"出力先                ：%s%n" +
					"基準日                ：%s%n" +
					"食材情報表示フラグ    ：%s%n" +
					"ファイルテンプレートID：%s%n" +
					"企業区分              ：%s%n" +
					"----------------------------------------------------------------------"
					, Arrays.toString(args)
					, this.m_Argument.getSessionid()
					, this.m_Argument.getCreateDate()
					, this.m_Argument.getOutputPath()
					, this.m_Argument.getBaseDate()
					, this.m_Argument.getItemDispFlg()
					, this.m_Argument.getFileTemplateId()
					, this.m_Argument.getKigyoKbn());
		} catch (Exception e) {
			e.printStackTrace();
			return;
		}

		// -----------------------------------------
		// メイン処理実行
		// -----------------------------------------
		try {
			BaseLogging.eventlog("◆◆◆処理開始◆◆◆");

			// DB接続
			m_Dao = MenuCommodityCSVDaoFactory.createMenuCommodityDao();
			this.setProcessStatus(10);

			BaseLogging.eventlog("データ取得開始");
			// メニュー展開
			this.deployMenu();
			this.setProcessStatus(80);

			// FDB商品情報取得
			this.getFdbFoodInfo();
			this.setProcessStatus(90);

			// ファイルテンプレート名称取得
			String fileTemplate = this.getFileTemplate();
			BaseLogging.eventlog("データ取得終了");

			// 帳票出力処理
			this.outputReport(fileTemplate);

			BaseLogging.eventlog("◆◆◆処理終了◆◆◆");
			this.setProcessStatus(100);

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			m_Dao.close();
		}

	}

	/**
	 * メニュー展開処理
	 */
	private void deployMenu() {

		try {

			// ○ワークテーブルの削除
			m_Dao.deleteWorkFoodData(m_Argument);
			this.setProcessStatus(15);

			// ○[TMP_レシピ展開_メニュー]⇒[WM_FDBﾒﾆｭｰ別商品情報対象食材]
			this.m_Dao.insertWorkTableFromTmpRecipeExpand(this.m_Argument);
			this.setProcessStatus(30);

			// ○非公開商品フラグ設定(企業区分=4 (店舗ログイン時)のみ実施する)
			// M_FDB商品情報条件設定_非公開商品T にﾃﾞｰﾀがある場合、「0」を、それ以外の場合は1を非公開対象ｶﾗﾑに設定。
			if (m_Argument.getKigyoKbn().equals(MenuCommodityCSVFDBData.CON_TENPO) == true) {
				m_Dao.updateFoodNoOpenFlg(m_Argument);
			}
			this.setProcessStatus(35);

			// ○食材ごとのカロリーの登録
			m_Dao.updateRecipeDataCalorie(m_Argument);
			this.setProcessStatus(40);

			// ○商品情報検索条件を取得
			menuCommodityProductInfoSearchParameter = m_Dao.selectProductInfoSearchParameter(m_Argument);
			m_Argument.setRecipeDeploy(menuCommodityProductInfoSearchParameter.getRecipeDeploy());
			this.setProcessStatus(50);

			// ○商品情報検索条件を元に、表示対象メニューCDの一覧を取得
			menuMap = m_Dao.selectDisplayMenuMap(m_Argument, menuCommodityProductInfoSearchParameter);
			this.setProcessStatus(55);

			// ○商品情報検索条件を元に、ワークから表示対象メニューCDを削除(含まない系の条件に使用)
			Map<String, String> menuMapNoDisp = m_Dao.selectNotDisplayMenuMap(m_Argument, menuCommodityProductInfoSearchParameter);
			for (String removeKey : menuMapNoDisp.keySet()) {
				menuMap.remove(removeKey);
			}
			this.setProcessStatus(60);

			// ○表示対象メニューCDの存在チェック
			if (UtilityCompare.isEmpty(menuMap)) {
				// ***ERROR***(表示ﾒﾆｭｰCDが0件)
				this.setProcessStatus(MenuCommodityCSVDao.STATUS_NUM_ERR_NONEXIST_FOOD);
				System.exit(1);
				return;
			}
			this.setProcessStatus(65);

			// ○一覧にないメニューCDの食材データを削除
			m_Dao.deleteNotDisplayFoodData(m_Argument, menuMap);
			this.setProcessStatus(75);

			// ○表示データ抽出後の件数チェック、企業・店舗名称の取得
			if (0 == m_Dao.selectRecipeDataCount(m_Argument)) {
				// ***ERROR***(食材データが0件)
				this.setProcessStatus(MenuCommodityCSVDao.STATUS_NUM_ERR_NONEXIST_FOOD);
				System.exit(1);
				return;
			}

		} catch (Exception e) {
			setProcessStatus(MenuCommodityCSVDao.STATUS_NUM_ERR_DEPLOY_MENU);
			// エラーログ
			BaseLogging.errorlog("メニュー展開処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new DataAccessException(e);
		}

	}

	/**
	 * FDB商品情報取得
	 */
	private void getFdbFoodInfo() {

		try {

			// ○FDB食材データ取得
			menuCommodityCSVFDBDataList = m_Dao.selectFDBFoodDataList(m_Argument);

		} catch (Exception e) {
			setProcessStatus(MenuCommodityCSVDao.STATUS_NUM_ERR_GET_FDB_INFO);
			// エラーログ
			BaseLogging.errorlog("FDB商品情報取得処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new DataAccessException(e);
		}

	}

	/**
	 * ファイルテンプレート名称取得
	 *
	 * @return ファイルテンプレート名称
	 */
	private String getFileTemplate() {
		try {
			// ○ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄ名称取得
			return m_Dao.selectFileTemplate(m_Argument);
		} catch (Exception e) {
			setProcessStatus(MenuCommodityCSVDao.STATUS_NUM_ERR_OUTPUT_EXCEL);
			// エラーログ
			BaseLogging.errorlog("ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄ名称取得処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new DataAccessException(e);
		}
	}

	/**
	 * 帳票出力
	 *
	 * @param fileTemplate ファイルテンプレート名称
	 */
	private void outputReport(String fileTemplate) {

		try {
			// ○CSVに出力
			MenuCommodityCSVOutputCSV outputCSV = new MenuCommodityCSVOutputCSV();
			outputCSV.outputCSVFile(
					fileTemplate,
					m_Argument,
					menuMap,
					menuCommodityCSVFDBDataList,
					menuCommodityProductInfoSearchParameter.getNotOpenDataList());

		} catch (Exception e) {
			setProcessStatus(MenuCommodityCSVDao.STATUS_NUM_ERR_OUTPUT_EXCEL);
			// エラーログ
			BaseLogging.errorlog("帳票出力処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new DataAccessException(e);
		}

	}

	/**
	 * 処理状況設定
	 *
	 * @param percent 処理パーセント
	 */
	public void setProcessStatus(int percent) {
		try {
			if (m_Dao.selectProgressPercent(m_Argument.getSessionid(), m_Argument.getCreateDate()) == true) {
				m_Dao.updateProgressPercent(m_Argument.getSessionid(), m_Argument.getCreateDate(), percent);
			} else {
				m_Dao.insertProgressPercent(m_Argument.getSessionid(), m_Argument.getCreateDate(), percent);
			}
		} catch (Exception e) {
			BaseLogging.errorlog("処理状況更新中にエラーが発生しました");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
	}

}
