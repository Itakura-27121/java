package jp.co.toho.batchfdb.recipeoriginprice;

import java.awt.Point;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

import jp.co.toho.BaseLogging;
import jp.co.toho.batchfdb.BaseOutputExcel;
import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;
import jp.co.toho.util.UtilityCompare;


import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.Region;

/**
 * エクセルのセル位置情報を保持するクラス
 * 
 * @author ikematsu
 */
class ExcelCellPoint extends Point {
	private static final long serialVersionUID = 1L;
	public ExcelCellPoint(String colName, int rowIndex) {
		for (int i = 0; i < BaseOutputExcel.colNameList.length; i++) {
			if (colName.equals(BaseOutputExcel.colNameList[i])) {
				this.setLocation(i, rowIndex);
			}
		}
	}
	public String getColName () {
		return BaseOutputExcel.colNameList[(int)this.getX()];
	}
	public int getRowIndex () {
		return (int)this.getY();
	}
}


/**
 * ﾒﾆｭｰ別商品情報のエクセルを出力するクラス。
 * 
 * @author ikematsu
 */
public class RecipeOriginPriceOutputExcel extends BaseOutputExcel {
	
	// ◆◆◆データ取得用列 文字列設定(項目設定シート用)
	/** 項目設定記述箇所(列)：ヘッダデータ出力列 */
	private final String COL_SETTING_HEADER_DATE_OUTPUT_COL = "B";
	/** 項目設定記述箇所(列)：ヘッダデータ出力行 */
	private final String COL_SETTING_HEADER_DATE_OUTPUT_ROW = "C";
	/** 項目設定記述箇所(列):JOIN対象テーブル名称記載START列 **/
	private final String COL_SET_START_JOIN_TBL_NAME = "E";
	/** 項目設定記述箇所(列)：明細データ項目名 */
	private final String COL_SETTING_MEISAI_DATE_ITEM_NAME = "F";
	/** 項目設定記述箇所(行)：取得対象項目START位置 **/
	private final int ROW_SET_START_DETAIL = 19;
	/** 明細出力最終行(非表示部含む) */
	private final String COL_SETTING_LAST_DATA_NOT_DSPLAY_COL = "AX";
	/** 項目設定記述箇所(列)：スタート情報記入列 */
	private final String COL_SETTING_START_INFO = "I";
	/** 項目設定記述箇所(列)：明細データ出力列 */
	private final String COL_SETTING_MEISAI_DATE_OUTPUT_COL = "G";
	/**  項目設定記述箇所(列):原価(タイトル)*/
	private final String COL_SETTING_TITLE_COST_SUM_COL = "Q";
	/**  項目設定記述箇所(列):原価(明細)*/
	private final String COL_SETTING_DATA_COST_PER_COL = "T";
	// ◆◆◆(項目設定シート用)　ここまで
	
	// ◆◆◆データ設定用列 文字列設定(明細シート用)
	/** 明細情報表示開始行 */
	private String posRowDataStart;
	/** 明細出力最終行(表示部) */
	private final String COL_SETTING_LAST_DATA_COL = "Y";
	
	// 結合用のセルスタイル適用列名設定
	/** 明細行 */  
	private final String COL_MEISAI_JOIN_END_1 = "D";
	private final String COL_MEISAI_JOIN_STA_2 = "E"; 
	private final String COL_MEISAI_JOIN_END_2 = "I"; 
	private final String COL_MEISAI_JOIN_STA_3 = "J"; 
	private final String COL_MEISAI_JOIN_END_3 = "M"; 
	private final String COL_MEISAI_JOIN_STA_4 = "N"; 
	private final String COL_MEISAI_JOIN_END_4 = "P"; 
	private final String COL_MEISAI_JOIN_STA_5 = "Q"; 
	private final String COL_MEISAI_JOIN_END_5 = "R"; 
	private final String COL_MEISAI_JOIN_STA_6 = "T";
	private final String COL_MEISAI_JOIN_END_6 = "U"; 
	private final String COL_MEISAI_JOIN_STA_7 = "V";
	private final String COL_MEISAI_JOIN_END_COST = "S"; 
	
	/** ｱﾚﾙｹﾞﾝ行(最終行) */
	private final String COL_ALERGEN_LAST_JOIN_STA = "F";
	
	// ◆◆◆(明細シート用)　ここまで
	
	/** 項目設定記述箇所(行)：食材情報開始行 */
	private final int ROW_SETTING_FOOD_INFO_START = 14;
	/** 項目設定記述箇所(行)：食材情報終了行 */
	private final int ROW_SETTING_FOOD_INFO_END = 370;
	
	
	/** 項目記載開始位置(ｱﾚﾙｹﾞﾝ情報) */
	// 明細最終行より3行あける
	private final int ROW_SETTING_ALERGEN_INFO = 3;
	
	/** ヘッダ表示位置：メニュー名 */
	private ExcelCellPoint posHeaderMenuName;
	/** ヘッダ表示位置：開始日 */
	private ExcelCellPoint posHeaderStartDay;
	/** ヘッダ表示位置：終売日 */
	private ExcelCellPoint posHeaderEndDay;
	/** ヘッダ表示位置：売価 */
	private ExcelCellPoint posHeaderPrice;
	/** ヘッダ表示位置：原価(ﾏｽﾀ) */
	private ExcelCellPoint posHeaderCost;
	/** ヘッダ表示位置：原価率 */
	private ExcelCellPoint posHeaderCostPer;	

	/** セルスタイル(明細行) */
	private HSSFCellStyle cellStyleDetail;
	
	/** 明細表示位置・商品コード */
	private String posDetailItemCd;
	/** 明細表示位置・商品名 */
	private String posDetailItemName;
	/** 明細表示位置・メーカー */
	private String posDetailMakerName;
	/** 明細表示位置・単価 */
	private String posDetailPrice;
	/** 明細表示位置・使用量 */
	private String posDetailCnt;
	/** ヘッダ表示位置：使用量(単位) */
	private String posDetailCntTani;
	/** 明細表示位置・原価 */
	private String posDetailCost;
	
	/** 食材情報表示列保持マップ */
	private Map<String, String> posColMapFoodData = new HashMap<String, String>();
	
	/** データ出力最終行 */
	private long cellLastRow;
	
	/**
	 * データを元にExcel出力を行う。
	 *
	 * @param fileTemplate テンプレートファイル名
	 * @param recipeArg 引数
	 * @param recipeDataList FDB情報保持リスト 
	 * @throws Exception 
	 * @author y.ikematsu
	 */
	public void outputExcelFileRecipeOriginPrice(String fileTemplate,
				 								 RecipeOriginPriceArguments recipeArg,
				 								 List<RecipeOriginPriceFDBData> recipeDataList
				 								) throws Exception {
		
		// イベントログ
		BaseLogging.eventlog("◆◆◆Excel出力開始");
		
		// テンプレートファイルロード
		HSSFWorkbook workbook = this.loadTemplate(fileTemplate, BatchFdbPropertiesLoader.getTemplateFilePath());
		
		// 書込み位置情報の取得
		getDisplayPositionInfo(workbook.getSheetAt(1));
		
		// セルスタイル情報の取得
		getRowCellStyle(workbook, workbook.getSheetAt(0));
		
		// ヘッダ情報書込み
		writeData(workbook.getSheetAt(0), recipeArg, recipeDataList, workbook.getSheetAt(1));
		
		// 印刷範囲設定
		if(cellLastRow > 58){
			workbook.setPrintArea(0, "$A$1:$Y$" + cellLastRow);
		}
		
		// ファイル出力
		OutputStream outputStream = null;
		try {
			outputStream = new BufferedOutputStream(new FileOutputStream(recipeArg.getOutputPath()));
			workbook.write(outputStream);
		} finally {
			if (outputStream != null) {
				outputStream.close();
			}
		}
		
		//イベントログ
		BaseLogging.eventlog("Excel出力終了");
	}

	/**
	 * 指定シートから表示位置情報を取得する。
	 * 
	 * @param sheet 
	 * @author y.ikematsu
	 */
	public void getDisplayPositionInfo(HSSFSheet sheet) {
		// ヘッダ書込位置情報取得
		this.posHeaderMenuName = new ExcelCellPoint(this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL, 2).toString(), (int)this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_ROW, 2).getNumericCellValue());
		this.posHeaderStartDay = new ExcelCellPoint(this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL, 3).toString(), (int)this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_ROW, 3).getNumericCellValue());
		this.posHeaderEndDay   = new ExcelCellPoint(this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL, 4).toString(), (int)this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_ROW, 4).getNumericCellValue());
		this.posHeaderPrice    = new ExcelCellPoint(this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL, 5).toString(), (int)this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_ROW, 5).getNumericCellValue());
		this.posHeaderCost     = new ExcelCellPoint(this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL, 6).toString(), (int)this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_ROW, 6).getNumericCellValue());
		this.posHeaderCostPer  = new ExcelCellPoint(this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL, 7).toString(), (int)this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_ROW, 7).getNumericCellValue());

		// 明細書込み開始位置取得
		this.posRowDataStart = Integer.toString((int)this.getCell(sheet, COL_SETTING_START_INFO, 2).getNumericCellValue());
		
		// 各データの明細書込み位置取得
		this.posDetailItemCd   	= this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, 2).toString();
		this.posDetailItemName 	= this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, 3).toString();
		this.posDetailMakerName = this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, 4).toString();
		this.posDetailPrice 	= this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, 5).toString();
		this.posDetailCnt 		= this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, 6).toString();
		this.posDetailCost 		= this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, 7).toString();
		this.posDetailCntTani 	= this.getCell(sheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, 8).toString();
			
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
	 * セルスタイル情報を取得する。
	 * 
	 * @param workbook 
	 * @param sheet 
	 * @author y.ikematsu
	 */
	public void getRowCellStyle(HSSFWorkbook workbook, HSSFSheet sheet) {
		// 指定セルのスタイルを元にセルスタイルのインスタンスを生成
		//   ※コピーのみでは、コピー元セルのスタイル変更がコピー先にも影響するため
		// 数量列のセルをｺﾋﾟｰ元として使用する
		this.cellStyleDetail = this.cloneCellStyle(workbook, this.getCell(sheet, COL_MEISAI_JOIN_END_COST, Integer.parseInt(this.posRowDataStart)).getCellStyle());
	}
	
	/**
	 * セルスタイルを指定して行を生成する
	 * 
	 * @param sheet 
	 * @param rowNumber 
	 * @param style
	 * @param startRow 
	 * @param endRow 
	 * @param columnType 
	 * @author y.ikematsu
	 */
	@SuppressWarnings("deprecation")
	public void createRow(HSSFSheet sheet, int rowNumber, HSSFCellStyle style, String startRow, String endRow, String columnType) {
		sheet.createRow(rowNumber);
		// 開始列と終了列名をインデックスに変換
		int colNumStart = 0;
		int colNumEnd = 0;
		int jCol;
		int jRow;
		
		for (int i = 0; i < BaseOutputExcel.colNameList.length; i++) {
			if (BaseOutputExcel.colNameList[i].equals(startRow)) {
				colNumStart = i;
			}
			if (BaseOutputExcel.colNameList[i].equals(endRow)) {
				colNumEnd = i;
			}
		}
		// 開始列から終了列までセルスタイルを適用
		for (int i = colNumStart; i <= colNumEnd; i++) {
			this.getCell(sheet, BaseOutputExcel.colNameList[i], rowNumber).setCellStyle(style);
		}
		if(columnType.equals("Detail")){
			// セルを結合する(明細行)
			this.joinCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL, rowNumber, COL_MEISAI_JOIN_END_1, rowNumber);
			this.joinCell(sheet, COL_MEISAI_JOIN_STA_2, rowNumber, COL_MEISAI_JOIN_END_2, rowNumber);
			this.joinCell(sheet, COL_MEISAI_JOIN_STA_3, rowNumber, COL_MEISAI_JOIN_END_3, rowNumber);
			this.joinCell(sheet, COL_MEISAI_JOIN_STA_4, rowNumber, COL_MEISAI_JOIN_END_4, rowNumber);
			this.joinCell(sheet, COL_MEISAI_JOIN_STA_5, rowNumber, COL_MEISAI_JOIN_END_5, rowNumber);
			this.joinCell(sheet, COL_MEISAI_JOIN_STA_6, rowNumber, COL_MEISAI_JOIN_END_6, rowNumber);
			this.joinCell(sheet, COL_MEISAI_JOIN_STA_7, rowNumber, COL_SETTING_LAST_DATA_COL, rowNumber);
		}else if(columnType.equals("Sum")){
			// 原価率合計行
			this.joinCell(sheet, COL_MEISAI_JOIN_STA_5, rowNumber, COL_MEISAI_JOIN_END_COST, rowNumber);
			this.joinCell(sheet, COL_MEISAI_JOIN_STA_6, rowNumber, COL_MEISAI_JOIN_END_6, rowNumber);
		}else if(columnType.equals("Alergen")){
			// ｱﾚﾙｹﾞﾝ行
			for(int i=1; i<24; i++){
				jRow = i;
				jCol = jRow + 1;
				//↓poi-3.6
				//sheet.addMergedRegion(new CellRangeAddress(rowNumber-1, rowNumber-1, jRow, jCol));
				//↓poi-3.0.2
				sheet.addMergedRegion(new Region(rowNumber-1, (short)jRow, rowNumber-1, (short)jCol));
				i++;
			}

		}else if(columnType.equals("Alergen_Last")){
			// ｱﾚﾙｹﾞﾝ最終行 セル結合
			for(int i=1; i<5; i++){
				jRow = i;
				jCol = jRow + 1;
				//↓poi-3.6
				//sheet.addMergedRegion(new CellRangeAddress(rowNumber-1, rowNumber-1, jRow, jCol));
				//↓poi-3.0.2
				sheet.addMergedRegion(new Region(rowNumber-1, (short)jRow, rowNumber-1, (short)jCol));
				i++;
			}
			this.joinCell(sheet, COL_ALERGEN_LAST_JOIN_STA, rowNumber, COL_SETTING_LAST_DATA_COL, rowNumber);
		}else if(columnType.equals("comment")){
			// ｱﾚﾙｹﾞﾝ最終行 空白行の結合
			this.joinCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL, rowNumber, COL_SETTING_LAST_DATA_COL, rowNumber);
		}
	}
	
	
	/**
	 * 指定シートに情報を書き込む。
	 * 
	 * @param sheet 
	 * @param recipeArg
	 * @param recipeDataList 
	 * @param sheet_setting 
	 * @throws Exception
	 * @author y.ikematsu 
	 */
	public void writeData(HSSFSheet sheet, 
						  RecipeOriginPriceArguments recipeArg,
						  List<RecipeOriginPriceFDBData> recipeDataList,
						  HSSFSheet sheet_setting) throws Exception {
		try {
			// ヘッダに書出し
			// 商品名、売価、原価、開始日、終了日、原価率 を書き出す。半製品の場合、ﾒﾆｭｰ名称・売価のみ
			int xIdx = 0;
			int xCurRow = 0;
			double xSumCost = 0;
			double Mst_price = 0;
			int halfFlg = 0;
			for (RecipeOriginPriceFDBData recipeData : recipeDataList) {
				if(xIdx == 0){
					//　ﾒﾆｭｰ名称
					this.getCell(sheet, this.posHeaderMenuName.getColName(), this.posHeaderMenuName.getRowIndex()).setCellValue(new HSSFRichTextString(recipeData.getMenuName()));
					if(recipeData.getHalfFlg() == 0){
						// ヘッダデータの書出し
						this.getCell(sheet, this.posHeaderStartDay.getColName(), this.posHeaderStartDay.getRowIndex()).setCellValue(new HSSFRichTextString(recipeData.getStartDate()));
						this.getCell(sheet, this.posHeaderEndDay.getColName(), this.posHeaderEndDay.getRowIndex()).setCellValue(new HSSFRichTextString(recipeData.getEndDate()));
						this.getCell(sheet, this.posHeaderPrice.getColName(), this.posHeaderPrice.getRowIndex()).setCellValue(new HSSFRichTextString(String.valueOf(recipeData.getSellPrice())));
						this.getCell(sheet, this.posHeaderCost.getColName(), this.posHeaderCost.getRowIndex()).setCellValue(new HSSFRichTextString(String.valueOf(recipeData.getCost())));
						this.getCell(sheet, this.posHeaderCostPer.getColName(), this.posHeaderCostPer.getRowIndex()).setCellValue(new HSSFRichTextString(String.valueOf(recipeData.getCostPercent()) + "%"));
					}else{
						// 半製品の場合は、売価のみ出力
						this.getCell(sheet, this.posHeaderStartDay.getColName(), this.posHeaderStartDay.getRowIndex()).setCellValue(new HSSFRichTextString("―"));
						this.getCell(sheet, this.posHeaderEndDay.getColName(), this.posHeaderEndDay.getRowIndex()).setCellValue(new HSSFRichTextString("―"));
						this.getCell(sheet, this.posHeaderPrice.getColName(), this.posHeaderPrice.getRowIndex()).setCellValue(new HSSFRichTextString(String.valueOf(recipeData.getCost())));
						this.getCell(sheet, this.posHeaderCost.getColName(), this.posHeaderCost.getRowIndex()).setCellValue(new HSSFRichTextString("―"));
						this.getCell(sheet, this.posHeaderCostPer.getColName(), this.posHeaderCostPer.getRowIndex()).setCellValue(new HSSFRichTextString("―"));
					}
					
					// 売価の保存(最終行で使用)
					Mst_price = recipeData.getSellPrice();
					halfFlg = recipeData.getHalfFlg();
				}
				
				// 明細行書出し
				int writeDataRow = Integer.parseInt(this.posRowDataStart) + xIdx;
				
				// セルスタイル設定
				this.createRow(sheet, writeDataRow, this.cellStyleDetail, COL_SETTING_HEADER_DATE_OUTPUT_COL, COL_SETTING_LAST_DATA_NOT_DSPLAY_COL, "Detail");
				
				// 明細行出力
				this.getCell(sheet, this.posDetailItemCd, writeDataRow).setCellValue(new HSSFRichTextString(recipeData.getDisplayFoodCd()));
				this.getCell(sheet, this.posDetailItemName, writeDataRow).setCellValue(new HSSFRichTextString(recipeData.getDisplayFoodName()));
				this.getCell(sheet, this.posDetailMakerName, writeDataRow).setCellValue(new HSSFRichTextString(recipeData.getMakerName()));
				this.getCell(sheet, this.posDetailPrice, writeDataRow).setCellValue(new HSSFRichTextString(String.valueOf(recipeData.getPrice())));
				this.getCell(sheet, this.posDetailCnt, writeDataRow).setCellValue(new HSSFRichTextString(String.valueOf(recipeData.getCountString())));
				this.getCell(sheet, this.posDetailCntTani, writeDataRow).setCellValue(new HSSFRichTextString(String.valueOf(recipeData.getTani())));
				
				// 原価の計算(単価×使用量)
				long cost = Math.round(recipeData.getItemCost());
				this.getCell(sheet, this.posDetailCost, writeDataRow).setCellValue(new HSSFRichTextString (String.format("%1$, 3d", cost)));
				
				// ｱﾚﾙｹﾞﾝ情報書き出し
				for (String posColMapFoodDataKey : posColMapFoodData.keySet()) {
					// 書出し位置MapとFDB情報Mapのキー文字列は等しいので、一致するデータ存在する場合のみ書出し処理を実行
					if (recipeData.getFdbInfoMap().containsKey(posColMapFoodDataKey) == true) {
						this.getCell(sheet, posColMapFoodData.get(posColMapFoodDataKey), writeDataRow).setCellValue(new HSSFRichTextString(recipeData.getFdbInfoMap().get(posColMapFoodDataKey)));
					}
				}
				// 原価計の計算
				xSumCost = xSumCost + cost;
				// カウントアップ
				xIdx++;
			}

			// 現在行を取得
			xCurRow = Integer.parseInt(this.posRowDataStart) + xIdx;
			
			// データ出力最終行を設定項目シートに記載(現在行-1)
			this.getCell(sheet_setting, COL_SETTING_START_INFO, 9).setCellValue(new HSSFRichTextString(String.valueOf(xCurRow-1)));

			// セルスタイル設定
			this.createRow(sheet, xCurRow, this.cellStyleDetail, COL_SETTING_TITLE_COST_SUM_COL, COL_MEISAI_JOIN_END_6, "Sum");
			this.getCell(sheet, COL_SETTING_TITLE_COST_SUM_COL , xCurRow).setCellValue(new HSSFRichTextString("原価計"));
			this.getCell(sheet, COL_SETTING_DATA_COST_PER_COL, xCurRow).setCellValue(new HSSFRichTextString(String.valueOf(xSumCost)));
			
			// 1行進める
			xCurRow++;
			this.createRow(sheet, xCurRow, this.cellStyleDetail, COL_SETTING_TITLE_COST_SUM_COL, COL_MEISAI_JOIN_END_6, "Sum");
			this.getCell(sheet, COL_SETTING_TITLE_COST_SUM_COL , xCurRow).setCellValue(new HSSFRichTextString("原価率"));
			
			// 原価率の算出
			if(halfFlg == 0){
				double costPer = (xSumCost / Mst_price) * 100;
				costPer = Math.ceil(costPer);
				this.getCell(sheet, COL_SETTING_DATA_COST_PER_COL, xCurRow).setCellValue(new HSSFRichTextString(String.valueOf(costPer)));
			}else{
				this.getCell(sheet, COL_SETTING_DATA_COST_PER_COL, xCurRow).setCellValue(new HSSFRichTextString("―"));
			}
			
			
			// アレルギー情報の記載
			// 最終行よりスペース3行あける
			// コメント部
			xCurRow = xCurRow + ROW_SETTING_ALERGEN_INFO;
			
			// アレルギー情報記載位置を設定シートに記載
			this.getCell(sheet_setting, COL_SETTING_START_INFO, 7).setCellValue(new HSSFRichTextString(String.valueOf(xCurRow)));
			
			this.createRow(sheet, xCurRow, this.cellStyleDetail, COL_SETTING_HEADER_DATE_OUTPUT_COL, COL_SETTING_LAST_DATA_COL, "comment");
			this.getCell(sheet, COL_SETTING_HEADER_DATE_OUTPUT_COL , xCurRow).setCellValue(new HSSFRichTextString("comment"));
			
			// 1行進める
			for(int i=0; i<4; i++){
				// ｱﾚﾙｹﾞﾝ情報行セルスタイル設定
				// 一行進める
				xCurRow++;
				this.createRow(sheet, xCurRow, this.cellStyleDetail, COL_SETTING_HEADER_DATE_OUTPUT_COL, COL_SETTING_LAST_DATA_COL, "Alergen");
			}
			
			// ｱﾚﾙｹﾞﾝ最終行セルスタイル設定
			this.createRow(sheet, xCurRow+1, this.cellStyleDetail, COL_SETTING_HEADER_DATE_OUTPUT_COL, COL_SETTING_LAST_DATA_COL, "Alergen_Last");
			
			cellLastRow = xCurRow + 2;
			
		} catch (NumberFormatException e) {
			e.printStackTrace();
			// エラーログ
			BaseLogging.errorlog(BaseLogging.getErrorString(e, new Exception()));
			throw new Exception(e.getMessage(), e);
		}
	}
	
	
	/**
	 * ExcelテンプレートよりJOIN対象テーブルを取得する
	 * 
	 * @param fileTemplate テンプレートファイル名
	 * @param recipeArg 引数
	 * @author y.ikematsu
	 * @return JOIN対象テーブルリスト
	 * @throws Exception 
	 */
	public List<String> getJoinTableNameFromTemplateFile(String fileTemplate, RecipeOriginPriceArguments recipeArg)throws Exception {
		// 返り値初期化
		List<String> joinTblName = new ArrayList<String>();

		// テンプレートファイルロード
		HSSFWorkbook workbook = this.loadTemplate(fileTemplate, BatchFdbPropertiesLoader.getTemplateFilePath());
		
		// テンプレート記載シートの設定
		HSSFSheet templateSheet = workbook.getSheetAt(1);
		
		// 文字列の読み込み
		String getTblName = null;
		String dataOutCell = null;
		String tempTblName = null;
		int xIdx = ROW_SET_START_DETAIL;
		
		do {
			// スタート地点より、テーブル名称カラムにデータがなくなるまで続ける
			getTblName = this.getCell(templateSheet, COL_SET_START_JOIN_TBL_NAME, xIdx).toString();
			
			// 出力有無のチェック
			dataOutCell = this.getCell(templateSheet, COL_SETTING_MEISAI_DATE_OUTPUT_COL, xIdx).toString();
			
			// 明細出力対象項目カラムに入力がある場合のみ、テーブル名称を取得する
			if(!UtilityCompare.isEmpty(dataOutCell)){
				// リストにないテーブル名が取得できたら追加する
				if(UtilityCompare.isEmpty(tempTblName) || getTblName != tempTblName ){
					// テーブル名の追加
					joinTblName.add(getTblName);
					
					// 前回取得のテーブル名を保存
					tempTblName = getTblName;
				}
			}
			
			// カウントアップ(次の行のチェックへ)
			xIdx++;
			
		}while(!UtilityCompare.isEmpty(getTblName));
		
		return joinTblName;
	}
	
}