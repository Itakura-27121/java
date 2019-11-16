package jp.co.toho.batchfdb.menucommodity;

import java.awt.Point;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.co.toho.BaseLogging;
import jp.co.toho.batchfdb.BaseOutputExcel;
import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;
import jp.co.toho.util.UtilityCompare;
import jp.co.toho.util.UtilityDataTime;

import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

/**
 * エクセルのセル位置情報を保持するクラス
 * 
 * @author suzuki,吉村
 * @version Rev ??.??.?? 新規作成 by suzuki
 * @version Rev 14.7.18 No.14_004 食の安心情報 by 吉村
 * @version Rev 15.4.20 罫線の太さ修正by 末永
 */
class ExcelCellPoint extends Point {
	private static final long serialVersionUID = 1L;

	ExcelCellPoint(String colName, int rowIndex) {
		for (int i = 0; i < BaseOutputExcel.colNameList.length; i++) {
			if (colName.equals(BaseOutputExcel.colNameList[i])) {
				this.setLocation(i, rowIndex);
			}
		}
	}

	String getColName() {
		return BaseOutputExcel.colNameList[(int) this.getX()];
	}

	int getRowIndex() {
		return (int) this.getY();
	}
}

/**
 * ﾒﾆｭｰ別商品情報のエクセルを出力するクラス。
 * 
 * @author suzuki, 吉村
 * @version Rev 14.7.18 No.14_004 食の安心情報 アレルゲンにカシューナッツとごまを追加・カロリー表記を修正・登録情報を追加 by 吉村
 * @version Rev 19.3.8  No.18_058 食の安心の改善要件（FDB関連）(s-902) ヘッダコメント文字列の修正("＊：後日登録"を追加) by 藤本
 */
public class MenuCommodityOutputExcel extends BaseOutputExcel {

	/** 項目設定記述箇所(列)：ヘッダデータ出力列 */
	private final String COL_SETTING_HEADER_DATE_OUTPUT_COL = "B";
	/** 項目設定記述箇所(列)：ヘッダデータ出力行 */
	private final String COL_SETTING_HEADER_DATE_OUTPUT_ROW = "C";
	/** 項目設定記述箇所(列)：明細データ項目名 */
	private final String COL_SETTING_MEISAI_DATE_ITEM_NAME = "E";
	/** 項目設定記述箇所(列)：明細データ出力列 */
	private final String COL_SETTING_MEISAI_DATE_OUTPUT_COL = "F";
	/** 項目設定記述箇所(列)：スタート情報記入列 */
	private final String COL_SETTING_START_INFO = "H";
	/** 項目設定記述箇所(行)：食材情報開始行 */
	private final int ROW_SETTING_FOOD_INFO_START = 12;
	/** 項目設定記述箇所(行)：食材情報終了行 */
	private final int ROW_SETTING_FOOD_INFO_END = 374;

	/** ヘッダコメント：アレルゲンコンタミチェック時 */
	private final String SETTING_HEADER_COMMENT_CONTAMI_IN =
			"○：含む、△：コンタミ注意喚起、空白：含まない、非：非公開、-：未入力、＊：後日登録";

	/** ヘッダコメント：アレルゲンコンタミ非チェック時 */
	private final String SETTING_HEADER_COMMENT_NOT_CONTAMI_IN =
			"○：含む、空白：含まない、非：非公開、-：未入力、＊：後日登録";

	/** 表示単位:業態 */
	static final String HYOJITANI_GYOTAI = "1";
	/** 表示単位:店舗 */
	static final String HYOJITANI_TENPO = "2";

	/** チェック可否文字列 */
	private final int INT_CHECKED_IN = 1;
	private final String STRING_CHECKED_IN = "1";

	/** Excel出力文字列 - 非公開 */
	private final String OUTPUT_EXCEL_STRING_NO_OPEN = "3";
	/** Excel出力文字列 - アレルゲンコンタミ注意喚起を含む */
	private final String OUTPUT_EXCEL_STRING_ALLERGEN_CONTAMI = "4";

	/** 明細表示フラグ */
	private int displayFlagMeisai;
	/** レシピ展開 */
	private int recipeDeploy;

	/** ヘッダ表示位置：作成日時 */
	private ExcelCellPoint posHeaderMakeDate;
	/** ヘッダ表示位置：企業CD */
	private ExcelCellPoint posHeaderCompanyCD;
	/** ヘッダ表示位置：企業名称 */
	private ExcelCellPoint posHeaderCompanyNM;
	/** ヘッダ表示位置：店舗CD */
	private ExcelCellPoint posHeaderStoreCD;
	/** ヘッダ表示位置：店舗名称 */
	private ExcelCellPoint posHeaderStoreNM;
	/** ヘッダ表示位置：業態CD */
	private ExcelCellPoint posHeaderGyotaiCD;
	/** ヘッダ表示位置：業態名称 */
	private ExcelCellPoint posHeaderGyotaiNM;
	
	/** ヘッダ表示位置：基準日 */
	private ExcelCellPoint posHeaderBaseDate;

	private ExcelCellPoint posHeaderComment;

	/** 明細情報表示開始行 */
	private String posRowDataStart;
	/** メニューCDの表示列 */
	private String posColMenuCD;
	/** メニュー名称の表示列 */
	private String posColMenuNM;
	/** 登録情報の表示列 */
	private String posColRegistInfo;
	/** カロリー情報の表示列 */
	private String posColCalorie;

	/** 食材情報表示列保持マップ */
	private Map<String, String> posColMapFoodData = new HashMap<String, String>();

	/** セルスタイル設定開始列番号 */
	private final String CELL_STYLE_START_COL_NM = "B";
	/** セルスタイル設定終了列番号 */
	private String cellColStyleEnd;
	/** セルスタイル(メニュー) */
	private HSSFCellStyle cellStyleMenu;
	/** セルスタイル(１階層目半製品) */
	private HSSFCellStyle cellStyleHalfProduct1Rank;
	/** セルスタイル(２階層目半製品) */
	private HSSFCellStyle cellStyleHalfProduct2Rank;
	/** セルスタイル(通常食材) */
	private HSSFCellStyle cellStyleNormalFood;
	/** セルスタイル(メニュー:罫線太字) */
	private HSSFCellStyle cellStyleMenu_BorderMedium;
	/** セルスタイル(１階層目半製品:罫線太字) */
	private HSSFCellStyle cellStyleHalfProduct1Rank_BorderMedium;
	/** セルスタイル(２階層目半製品:罫線太字) */
	private HSSFCellStyle cellStyleHalfProduct2Rank_BorderMedium;
	/** セルスタイル(通常食材:罫線太字) */
	private HSSFCellStyle cellStyleNormalFood_BorderMedium;


	private long cellLastRow;

	/**
	 * データを元にExcel出力を行う。
	 *
	 * @param fileTemplate テンプレートファイル名
	 * @param menuCommodityArguments 引数
	 * @param menuMap メニュー名称Map
	 * @param menuCommodityFDBDataList FDB情報保持リスト
	 * @param menuCommodityProductInfoSearchParameter 商品情報検索条件
	 * @throws Exception
	 */
	public void outputExcelFileMenuCommodity(String fileTemplate,
			MenuCommodityArguments menuCommodityArguments,
			Map<String, String> menuMap,
			List<MenuCommodityFDBData> menuCommodityFDBDataList,
			MenuCommodityProductInfoSearchParameter menuCommodityProductInfoSearchParameter)
			throws Exception {

		// イベントログ
		BaseLogging.eventlog("Excel出力開始");

		// 表示情報を設定
		this.displayFlagMeisai = Integer.parseInt(menuCommodityArguments.getItemDispFlg());
		this.recipeDeploy = menuCommodityArguments.getRecipeDeploy();

		// テンプレートファイルロード
		BaseLogging.debuglog("テンプレートファイルのロード【PATH】%s%s", BatchFdbPropertiesLoader.getTemplateFilePath(), fileTemplate);
		HSSFWorkbook workbook = this.loadTemplate(fileTemplate, BatchFdbPropertiesLoader.getTemplateFilePath());

		// 書込み位置情報の取得
		this.getDisplayPositionInfo(workbook.getSheetAt(1));

		// セルスタイル情報の取得
		this.getRowCellStyle(workbook, workbook.getSheetAt(0));

		// ヘッダ情報書込み
		this.writeHeaderData(workbook.getSheetAt(0), menuCommodityArguments, menuCommodityProductInfoSearchParameter.isChkAllergenContami());

		// データ書き込み
		this.writeFDBData(workbook.getSheetAt(0), menuMap, menuCommodityFDBDataList, menuCommodityProductInfoSearchParameter);

		// 設定用シートを削除(Excel2000でのエラーを回避するため、マクロ側で実行)
		// workbook.removeSheetAt(1);

		// 印刷範囲設定
		if (cellLastRow > 58) {
			workbook.setPrintArea(0, "$A$1:$AF$" + cellLastRow);
		}

		// ファイル出力
		BaseLogging.debuglog("ファイル出力");
		OutputStream outputStream = null;
		try {
			outputStream = new BufferedOutputStream(new FileOutputStream(menuCommodityArguments.getOutputPath()));
			workbook.write(outputStream);
		} finally {
			if (outputStream != null) {
				outputStream.close();
			}
		}

		// イベントログ
		BaseLogging.eventlog("Excel出力終了");
	}

	/**
	 * 指定シートから表示位置情報を取得する。
	 *
	 * @param sheet 項目設定シート
	 */
	protected void getDisplayPositionInfo(HSSFSheet sheet) {
		BaseLogging.debuglog("書込み位置情報の取得");
		// ヘッダ書込位置情報取得
		this.posHeaderMakeDate = getHeaderPositionInfomation(sheet, 2);
		this.posHeaderCompanyCD = getHeaderPositionInfomation(sheet, 3);
		this.posHeaderCompanyNM = getHeaderPositionInfomation(sheet, 4);
		this.posHeaderStoreCD = getHeaderPositionInfomation(sheet, 5);
		this.posHeaderStoreNM = getHeaderPositionInfomation(sheet, 6);
		this.posHeaderGyotaiCD = getHeaderPositionInfomation(sheet, 5);
		this.posHeaderGyotaiNM = getHeaderPositionInfomation(sheet, 6);
		this.posHeaderBaseDate = getHeaderPositionInfomation(sheet, 7);
		// ヘッダコメント用
		this.posHeaderComment = getHeaderPositionInfomation(sheet, 8);

		// 書込み開始位置取得
		this.posRowDataStart = Integer.toString((int) this.getCell(sheet, COL_SETTING_START_INFO, 2).getNumericCellValue());

		// セルスタイル設定終了位置取得(作成日時の列を流用)
		cellColStyleEnd = posHeaderMakeDate.getColName();

		// メニュー情報表示位置取得
		this.posColMenuCD = this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, 2).toString();
		this.posColMenuNM = this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, 3).toString();

		// 登録情報表示位置取得
		this.posColRegistInfo = this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, 6).toString();

		// カロリー情報表示位置取得
		this.posColCalorie = this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, 8).toString();

		// FDB情報表示位置取得
		String tempStr = "";
		for (int i = ROW_SETTING_FOOD_INFO_START; i <= ROW_SETTING_FOOD_INFO_END; i++) {
			tempStr = this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, i).toString();
			if (UtilityCompare.isEmpty(tempStr) == false) {
				// 表示位置の入力がある項目の場合、項目名をキー値としてマップに追加保存
				posColMapFoodData.put(this.getCell(sheet, COL_SETTING_MEISAI_DATE_ITEM_NAME, i).toString(), tempStr);
			}
		}
	}

	/**
	 * ヘッダ書込位置情報取得
	 * 
	 * @param sheet 項目設定シート
	 * @param rowName 行
	 * @return ヘッダ書込位置情報
	 */
	private ExcelCellPoint getHeaderPositionInfomation(HSSFSheet sheet, int rowName) {
		return new ExcelCellPoint(
				this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL, rowName).toString()
				, (int) this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_ROW, rowName).getNumericCellValue());
	}

	/**
	 * セルスタイル情報を取得する。
	 * 
	 * @param workbook ワークブックオブジェクト
	 * @param sheet データ出力用シート
	 */
	protected void getRowCellStyle(HSSFWorkbook workbook, HSSFSheet sheet) {
		String borderCell = "L";
		BaseLogging.debuglog("セルスタイル情報の取得");
		// 指定セルのスタイルを元にセルスタイルのインスタンスを生成
		// ※コピーのみでは、コピー元セルのスタイル変更がコピー先にも影響するため
		this.cellStyleMenu = this.cloneCellStyle(workbook, this.getCell(sheet, this.posColMenuCD, Integer.parseInt(this.posRowDataStart))
				.getCellStyle());
		this.cellStyleHalfProduct1Rank = this.cloneCellStyle(workbook,
				this.getCell(sheet, this.posColMenuCD, Integer.parseInt(this.posRowDataStart) + 1).getCellStyle());
		this.cellStyleHalfProduct2Rank = this.cloneCellStyle(workbook,
				this.getCell(sheet, this.posColMenuCD, Integer.parseInt(this.posRowDataStart) + 2).getCellStyle());
		this.cellStyleNormalFood = this.cloneCellStyle(workbook, this.getCell(sheet, this.posColMenuCD, Integer.parseInt(this.posRowDataStart) + 3)
				.getCellStyle());
		this.cellStyleMenu_BorderMedium = this.cloneCellStyle(workbook, this
				.getCell(sheet, borderCell, Integer.parseInt(this.posRowDataStart))
				.getCellStyle());
		this.cellStyleHalfProduct1Rank_BorderMedium = this.cloneCellStyle(workbook,
				this.getCell(sheet, borderCell, Integer.parseInt(this.posRowDataStart) + 1).getCellStyle());
		this.cellStyleHalfProduct2Rank_BorderMedium = this.cloneCellStyle(workbook,
				this.getCell(sheet, borderCell, Integer.parseInt(this.posRowDataStart) + 2).getCellStyle());
		this.cellStyleNormalFood_BorderMedium = this.cloneCellStyle(workbook,
				this.getCell(sheet, borderCell, Integer.parseInt(this.posRowDataStart) + 3)
						.getCellStyle());
	}

	/**
	 * 指定シートにヘッダ情報を書き込む。
	 *
	 * @param sheet データ出力用シート
	 * @param menuCommodityArguments 引数
	 * @param chkAllergenContami アレルゲンコンタミ注意喚起
	 * @throws Exception
	 */
	protected void writeHeaderData(HSSFSheet sheet,
			MenuCommodityArguments menuCommodityArguments,
			boolean chkAllergenContami) throws Exception {

		BaseLogging.debuglog("ヘッダ情報書込み");
		try {

			// 日付型変数の作成
			Date nowDate = new Date();
			Date baseDate = UtilityDataTime.convertStringToDate(menuCommodityArguments.getBaseDate(), UtilityDataTime.FORMAT_DATE_YYYY_MM_DD);

			// ヘッダに書出し
			this.getCell(sheet, this.posHeaderMakeDate.getColName(), this.posHeaderMakeDate.getRowIndex()).setCellValue(
					new HSSFRichTextString(UtilityDataTime.convertDateToString(nowDate, UtilityDataTime.FORMAT_DATE_YYYY__MM__DD_HH_MM)));
			this.getCell(sheet, this.posHeaderCompanyCD.getColName(), this.posHeaderCompanyCD.getRowIndex()).setCellValue(
					new HSSFRichTextString(String.valueOf(menuCommodityArguments.getCompanyCD())));
			this.getCell(sheet, this.posHeaderCompanyNM.getColName(), this.posHeaderCompanyNM.getRowIndex()).setCellValue(
					new HSSFRichTextString(menuCommodityArguments.getCompanyNM()));
			if (HYOJITANI_GYOTAI.equals(menuCommodityArguments.getHyojiTani())) {
				this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL, this.posHeaderGyotaiCD.getRowIndex()).setCellValue("業態名　：");
				this.getCell(sheet, this.posHeaderGyotaiCD.getColName(), this.posHeaderGyotaiCD.getRowIndex()).setCellValue(
						new HSSFRichTextString(String.valueOf(menuCommodityArguments.getGyotaiCD())));
				this.getCell(sheet, this.posHeaderGyotaiNM.getColName(), this.posHeaderGyotaiNM.getRowIndex()).setCellValue(
						new HSSFRichTextString(menuCommodityArguments.getGyotaiNM()));
			} else {
				this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL, this.posHeaderStoreCD.getRowIndex()).setCellValue("店舗名　：");
				this.getCell(sheet, this.posHeaderStoreCD.getColName(), this.posHeaderStoreCD.getRowIndex()).setCellValue(
						new HSSFRichTextString(String.valueOf(menuCommodityArguments.getStoreCD())));
				this.getCell(sheet, this.posHeaderStoreNM.getColName(), this.posHeaderStoreNM.getRowIndex()).setCellValue(
						new HSSFRichTextString(menuCommodityArguments.getStoreNM()));
			}
			this.getCell(sheet, this.posHeaderBaseDate.getColName(), this.posHeaderBaseDate.getRowIndex()).setCellValue(
					new HSSFRichTextString(UtilityDataTime.convertDateToString(baseDate, UtilityDataTime.FORMAT_DATE_YYYY__MM__DD)));

			// アレルゲンコンタミ喚起のチェック有無により、ヘッダコメントの文言を切替える
			if (chkAllergenContami == true) {
				this.getCell(sheet, this.posHeaderComment.getColName(), this.posHeaderComment.getRowIndex()).setCellValue(
						new HSSFRichTextString(SETTING_HEADER_COMMENT_CONTAMI_IN));
			} else {
				this.getCell(sheet, this.posHeaderComment.getColName(), this.posHeaderComment.getRowIndex()).setCellValue(
						new HSSFRichTextString(SETTING_HEADER_COMMENT_NOT_CONTAMI_IN));
			}

		} catch (NumberFormatException e) {
			e.printStackTrace();
			// エラーログ
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new Exception(e.getMessage(), e);
		} catch (ParseException e) {
			e.printStackTrace();
			// エラーログ
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new Exception(e.getMessage(), e);
		}

	}

	/**
	 * 指定シートにFDB情報を書き込む。
	 *
	 * @param sheet データ出力用シート
	 * @param menuMap メニュー名称Map
	 * @param menuCommodityFDBDataList FDB情報保持リスト
	 * @param menuCommodityProductInfoSearchParameter 商品情報検索条件
	 */
	protected void writeFDBData(
			HSSFSheet sheet,
			Map<String, String> menuMap,
			List<MenuCommodityFDBData> menuCommodityFDBDataList,
			MenuCommodityProductInfoSearchParameter menuCommodityProductInfoSearchParameter) {
		BaseLogging.debuglog("データ書き込み");
		int curRow = Integer.parseInt(this.posRowDataStart);
		long prevDeployNum = 1;
		String keyMenuCD = "";
		// メニューグループ設定用変数
		int rowMenuGroupFrom = 0;
		boolean isOpenMenuGroup = (this.displayFlagMeisai == MenuCommodityArguments.FOOD_INFO_DISPLAY_FLAG_DISPLAY);
		// 半製品グループ設定用変数
		int row1stHalfGroupFrom = 0;
		int row2ndHalfGroupFrom = 0;
		boolean isOpen1stHalfGroup = false;
		boolean isOpen2ndHalfGroup = false;
		boolean setALGFlg;

		switch (this.recipeDeploy) {
		case MenuCommodityArguments.RECIPE_DEPLOY_ALL:
			isOpen1stHalfGroup = true;
			isOpen2ndHalfGroup = true;
			break;
		case MenuCommodityArguments.RECIPE_DEPLOY_2RANK:
			isOpen1stHalfGroup = true;
			break;
		case MenuCommodityArguments.RECIPE_DEPLOY_1RANK:
			break;
		case MenuCommodityArguments.RECIPE_DEPLOY_NONE:
			isOpenMenuGroup = false;
			isOpen1stHalfGroup = true;
			isOpen2ndHalfGroup = true;
			break;
		}

		// 食材順に書出し処理を行う
		BaseLogging.debuglog("食材の出力【件数】%d", menuCommodityFDBDataList.size());
		for (MenuCommodityFDBData menuCommodityFDBData : menuCommodityFDBDataList) {

			// ◆◆◆展開数の変化に応じてグループ化処理
			if (menuCommodityFDBData.getDeployNum() > prevDeployNum) {
				// ●階層が下がった場合
				switch (menuCommodityFDBData.getDeployNum()) {
				case MenuCommodityFDBData.DEPLOY_NUMBER_2RANK:
					row1stHalfGroupFrom = curRow;
					break;
				case MenuCommodityFDBData.DEPLOY_NUMBER_3RANK:
					row2ndHalfGroupFrom = curRow;
					break;
				}
			} else if (menuCommodityFDBData.getDeployNum() < prevDeployNum) {
				// ●階層が上がった場合
				if ((row2ndHalfGroupFrom != 0) && (menuCommodityFDBData.getDeployNum() < MenuCommodityFDBData.DEPLOY_NUMBER_3RANK)) {
					// 2階層目半製品のグループ化
					this.groupRow(sheet, row2ndHalfGroupFrom, curRow - 1, isOpen2ndHalfGroup);
					row2ndHalfGroupFrom = 0;
				}
				if ((row1stHalfGroupFrom != 0) && (menuCommodityFDBData.getDeployNum() < MenuCommodityFDBData.DEPLOY_NUMBER_2RANK)) {
					// 1階層目半製品のグループ化
					this.groupRow(sheet, row1stHalfGroupFrom, curRow - 1, isOpen1stHalfGroup);
					row1stHalfGroupFrom = 0;
				}
			}
			// 直前展開数を更新
			prevDeployNum = menuCommodityFDBData.getDeployNum();

			// ◆◆◆メニューヘッダ書出し
			// メニューコードブレイク時、メニュー情報を書き出す
			if (!menuCommodityFDBData.getMenuCD().equals(keyMenuCD)) {
				// キー値設定
				keyMenuCD = menuCommodityFDBData.getMenuCD();
				// メニュー表示用の行を作成
				this.createRow(sheet, curRow, this.cellStyleMenu, this.cellStyleMenu_BorderMedium);
				// メニューCD、名称を書出し
				this.getCell(sheet, posColMenuCD, curRow).setCellValue(new HSSFRichTextString(keyMenuCD));
				this.getCell(sheet, posColMenuNM, curRow).setCellValue(new HSSFRichTextString(menuMap.get(keyMenuCD)));
				// メニューのグループ化
				if (rowMenuGroupFrom != 0) {
					this.groupRow(sheet, rowMenuGroupFrom, curRow - 1, isOpenMenuGroup);
				}
				// 行を進める
				curRow++;
				rowMenuGroupFrom = curRow;
			}

			// ◆◆◆次データの製品区分に応じて、セルスタイルを設定
			if ((menuCommodityFDBData.getHalfProductKbn() == MenuCommodityFDBData.HALF_PRODUCT_KBN_HALF)
					&& (menuCommodityFDBData.getDeployNum() == MenuCommodityFDBData.DEPLOY_NUMBER_1RANK)) {
				// 1階層目半製品の場合
				this.createRow(sheet, curRow, this.cellStyleHalfProduct1Rank, this.cellStyleHalfProduct1Rank_BorderMedium);
			} else if ((menuCommodityFDBData.getHalfProductKbn() == MenuCommodityFDBData.HALF_PRODUCT_KBN_HALF)
					&& (menuCommodityFDBData.getDeployNum() == MenuCommodityFDBData.DEPLOY_NUMBER_2RANK)) {
				// 2階層目半製品の場合
				this.createRow(sheet, curRow, this.cellStyleHalfProduct2Rank, this.cellStyleHalfProduct2Rank_BorderMedium);
			} else {
				// 上記以外の場合
				this.createRow(sheet, curRow, this.cellStyleNormalFood, this.cellStyleNormalFood_BorderMedium);
			}

			// ◆◆◆食材情報書出し
			// 企業食材CD、名称を書出し
			this.getCell(sheet, posColMapFoodData.get("企業食材CD"), curRow)
					.setCellValue(new HSSFRichTextString(menuCommodityFDBData.getCompanyFoodCD()));
			this.getCell(sheet, posColMapFoodData.get("企業食材名称"), curRow)
					.setCellValue(new HSSFRichTextString(menuCommodityFDBData.getCompanyFoodNM()));
			// 登録情報書出し
			if (menuCommodityFDBData.isRegisteredByKigyoFlg()) {
				this.getCell(sheet, posColRegistInfo, curRow).setCellValue("★");
			}
			if (menuCommodityFDBData.isRegisteredShohinHyojunSeibunHyoFlg()) {
				this.getCell(sheet, posColRegistInfo, curRow).setCellValue("◇");
			}
			// カロリー書出し
			if (menuCommodityFDBData.isRegistCalorieFlg()) {
				this.getCell(sheet, posColCalorie, curRow).setCellValue(menuCommodityFDBData.getCalorie());
			}
			// FDB食材情報の書出し
			for (String posColMapFoodDataKey : posColMapFoodData.keySet()) {
				// 書出し位置MapとFDB情報Mapのキー文字列は等しいので、一致するデータ存在する場合のみ書出し処理を実行
				if (menuCommodityFDBData.getFdbInfoMap().containsKey(posColMapFoodDataKey) == true) {

					// 非表示フラグが設定されている場合、非表示用の文字列を設定(食材に対して))
					if (menuCommodityFDBData.getNotOpenFlg() == INT_CHECKED_IN) {
						this.getCell(sheet, posColMapFoodData.get(posColMapFoodDataKey), curRow).setCellValue(
								new HSSFRichTextString(OUTPUT_EXCEL_STRING_NO_OPEN));
					} else {
						// 項目が非表示対象でなければ、文字列を設定する。(いったんセット)
						this.getCell(sheet, posColMapFoodData.get(posColMapFoodDataKey), curRow).setCellValue(
								new HSSFRichTextString(menuCommodityFDBData.getFdbInfoMap().get(posColMapFoodDataKey)));

						// アレルゲンコンタミ喚起表示用文字列の設定
						// "含む" 以外の場合のみ判断。"含む"が表示設定されている場合、そちらが優先。
						// ｱﾚﾙｹﾞﾝｺﾝﾀﾐ喚起が非公開項目の場合、ｱﾚﾙｹﾞﾝｺﾝﾀﾐのチェックを行わない
						if (menuCommodityProductInfoSearchParameter.getNotOpenDataList().indexOf("製造工場のアレルゲンコンタミ注意喚起") == -1) {

							setALGFlg = false;
							if ((menuCommodityProductInfoSearchParameter.isChkAllergenContami() == true) &&
									(UtilityCompare.isEmpty(menuCommodityProductInfoSearchParameter.getAllergenCheckList()) == false)) {
								// ｱﾚﾙｹﾞﾝ設定が"1"(含む)以外の場合、ｺﾝﾀﾐ喚起の判定を行う
								if (UtilityCompare.isEmpty(menuCommodityFDBData.getFdbInfoMap().get(posColMapFoodDataKey)) == true) {
									setALGFlg = true;
								} else if (menuCommodityFDBData.getFdbInfoMap().get(posColMapFoodDataKey).equals(STRING_CHECKED_IN) == false) {
									setALGFlg = true;
								}

								if (setALGFlg == true) {
									if (posColMapFoodDataKey.indexOf("アレルギー物質") != -1) {
										// 現在の列名
										String[] tempKeyName = posColMapFoodDataKey.split("：", 0);
										String tempAllergenContami = menuCommodityFDBData.getFdbInfoMap().get("製造工場のアレルゲンコンタミ注意喚起");
										// ｱﾚﾙｹﾞﾝｺﾝﾀﾐ喚起がNULLでない場合に比較
										if (UtilityCompare.isEmpty(tempAllergenContami) == false) {
											// チェックのあるアレルゲン情報と同じ項目名の際に出力文字列を設定。
											for (String param : menuCommodityProductInfoSearchParameter.getAllergenCheckList()) {
												// 　現在列名とチェックのあるアレルゲン項目が等しければ処理実行
												if (param.trim().equals(tempKeyName[1])) {
													if (tempAllergenContami.indexOf(param.trim()) != -1) {
														// 文字列中に含む場合、アレルゲンコンタミ情報を出力
														this.getCell(sheet, posColMapFoodData.get(posColMapFoodDataKey), curRow).setCellValue(
																new HSSFRichTextString(OUTPUT_EXCEL_STRING_ALLERGEN_CONTAMI));
													}
												}
											}
										}
									}
								}
							}
						}

						// 非表示対象項目チェック(項目に対して)
						for (String paramNoOpen : menuCommodityProductInfoSearchParameter.getNotOpenDataList()) {
							// 項目が非表示対象である場合(検索条件区分=16でﾃﾞｰﾀ登録がある)、"非"を表示
							if (paramNoOpen.trim().equals(posColMapFoodDataKey) == true) {
								this.getCell(sheet, posColMapFoodData.get(posColMapFoodDataKey), curRow).setCellValue(
										new HSSFRichTextString(OUTPUT_EXCEL_STRING_NO_OPEN));
								break;
							}
						}
					}
				}
			}
			// 行を進める
			curRow++;
		}

		BaseLogging.debuglog("グループ化処理");
		// 最終2階層目半製品のグループ化
		if (row2ndHalfGroupFrom != 0) {
			this.groupRow(sheet, row2ndHalfGroupFrom, curRow - 1, isOpen2ndHalfGroup);
		}
		// 最終1階層目半製品のグループ化
		if (row1stHalfGroupFrom != 0) {
			this.groupRow(sheet, row1stHalfGroupFrom, curRow - 1, isOpen1stHalfGroup);
		}
		// 最終メニューのグループ化
		this.groupRow(sheet, rowMenuGroupFrom, curRow - 1, isOpenMenuGroup);

		cellLastRow = curRow;
	}

	/**
	 * セルスタイルを指定して行を生成する
	 * 
	 * @param sheet データ出力用シート
	 * @param rowNumber
	 * @param style
	 * @param style2
	 */
	private void createRow(HSSFSheet sheet, int rowNumber, HSSFCellStyle style, HSSFCellStyle style2) {
		sheet.createRow(rowNumber);
		// 開始列と終了列名をインデックスに変換
		int colNumStart = 0;
		int colNumEnd = 0;
		for (int i = 0; i < BaseOutputExcel.colNameList.length; i++) {
			if (BaseOutputExcel.colNameList[i].equals(CELL_STYLE_START_COL_NM)) {
				colNumStart = i;
			}
			if (BaseOutputExcel.colNameList[i].equals(cellColStyleEnd)) {
				colNumEnd = i;
			}
		}
		// 開始列から終了列までセルスタイルを適用
		for (int i = colNumStart; i <= colNumEnd; i++) {
			if (i == 11) {
				this.getCell(sheet, BaseOutputExcel.colNameList[i], rowNumber).setCellStyle(style2);
			} else {
				this.getCell(sheet, BaseOutputExcel.colNameList[i], rowNumber).setCellStyle(style);
			}
		}
		// セルを結合する
		this.joinCell(sheet, this.posHeaderCompanyCD.getColName(), rowNumber, this.posHeaderCompanyNM.getColName(), rowNumber);
	}

}
