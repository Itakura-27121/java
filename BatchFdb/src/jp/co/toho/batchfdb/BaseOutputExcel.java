package jp.co.toho.batchfdb;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;


import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.Region;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;

/**
 * バッチ処理のExcel出力処理を行うクラス。
 *
 * @author m.iiduka
 */
public class BaseOutputExcel {

	/** Excelの列名リスト */
	public static final String[] colNameList = {	"A", "B", "C", "D", "E", "F", "G", "H", "I", "J",
		"K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z",
		"AA", "AB", "AC", "AD", "AE", "AF", "AG", "AH", "AI", "AJ", "AK", "AL", "AM",
		"AN", "AO", "AP", "AQ", "AR", "AS", "AT", "AU", "AV", "AW", "AX", "AY", "AZ",
		"BA", "BB", "BC", "BD", "BE", "BF", "BG", "BH", "BI", "BJ", "BK", "BL", "BM",
		"BN", "BO", "BP", "BQ", "BR", "BS", "BT", "BU", "BV", "BW", "BX", "BY", "BZ",
		"CA", "CB", "CC", "CD", "CE", "CF", "CG", "CH", "CI", "CJ", "CK", "CL", "CM",
		"CN", "CO", "CP", "CQ", "CR", "CS", "CT", "CU", "CV", "CW", "CX", "CY", "CZ",
		"DA", "DB", "DC", "DD", "DE", "DF", "DG", "DH", "DI", "DJ", "DK", "DL", "DM",
		"DN", "DO", "DP", "DQ", "DR", "DS", "DT", "DU", "DV", "DW", "DX", "DY", "DZ",
		"EA", "EB", "EC", "ED", "EE", "EF", "EG", "EH", "EI", "EJ", "EK", "EL", "EM",
		"EN", "EO", "EP", "EQ", "ER", "ES", "ET", "EU", "EV", "EW", "EX", "EY", "EZ",
		"FA", "FB", "FC", "FD", "FE", "FF", "FG", "FH", "FI", "FJ", "FK", "FL", "FM",
		"FN", "FO", "FP", "FQ", "FR", "FS", "FT", "FU", "FV", "FW", "FX", "FY", "FZ",
		"GA", "GB", "GC", "GD", "GE", "GF", "GG", "GH", "GI", "GJ", "GK", "GL", "GM",
		"GN", "GO", "GP", "GQ", "GR", "GS", "GT", "GU", "GV", "GW", "GX", "GY", "GZ",
		"HA", "HB", "HC", "HD", "HE", "HF", "HG", "HH", "HI", "HJ", "HK", "HL", "HM",
		"HN", "HO", "HP", "HQ", "HR", "HS", "HT", "HU", "HV", "HW", "HX", "HY", "HZ",
		"IA", "IB", "IC", "ID", "IE", "IF", "IG", "IH", "II", "IJ", "IK", "IL", "IM",
		"IN", "IO", "IP", "IQ", "IR", "IS", "IT", "IU", "IV" };

	/**
	 * テンプレートファイルをロードする。
	 *
	 * @return Excelのワークブックオブジェクト
	 * @throws IOException 
	 */
	protected HSSFWorkbook loadTemplate(String fileTemplate,String templateFilePath) throws IOException {
		InputStream inputStream = null;
		try {
			inputStream = new BufferedInputStream(new FileInputStream(templateFilePath + fileTemplate));
			POIFSFileSystem fs = new POIFSFileSystem(inputStream);
			return new HSSFWorkbook(fs);
		} finally {
			try {
				if (inputStream != null) {
					inputStream.close();
				}
			} catch (Exception e) {
				throw new IOException(e);
			}
		}
	}
	/**
	 * Excelシートオブジェクトから指定行、指定列のセルオブジェクトを返す。
	 *
	 * @param sheet ExcelシートのHSSFSheetオブジェクト
	 * @param colName 列名
	 * @param rowName 行名
	 * @return 指定行指定列のHSSCellオブジェクト
	 */
	protected HSSFCell getCell(HSSFSheet sheet, String colName, int rowName) {
		int rowNum = rowName - 1;
		short colNum = 0;
		for (String tmpColName : colNameList) {
			if (tmpColName.equals(colName)) {
				break;
			}
			colNum++;
		}
		return this.getCell(sheet, rowNum, colNum);
	}
	
	/**
	 * Excelシートオブジェクトから指定行、指定列のセルオブジェクトを返す。
	 *
	 * @param sheet ExcelシートのHSSFSheetオブジェクト
	 * @param rowNum 行INDEX
	 * @param colNum 列INDEX
	 * @return 指定行指定列のHSSCellオブジェクト
	 */
	private HSSFCell getCell(HSSFSheet sheet, int rowNum, int colNum) {
		HSSFRow row = sheet.getRow(rowNum);
		if (row == null) {
			row = sheet.createRow(rowNum);
		}
		HSSFCell cell = row.getCell(colNum);
		if (cell == null) {
			cell = row.createCell(colNum);
		}
		return cell;
	}
	
	/**
	 * セルを結合する
	 *
	 * @param sheet ExcelシートのHSSFSheetオブジェクト
	 * @param colFrom 結合開始列名
	 * @param rowFrom 結合開始行番号
	 * @param colTo   結合終了列名
	 * @param rowTo   結合終了行番号
	 */
	@SuppressWarnings("deprecation")
	protected void joinCell(HSSFSheet sheet, String colFrom, int rowFrom, String colTo, int rowTo) {
		int intColFrom = 0;
		int intRowFrom = rowFrom -1;
		int intColTo   = 0;
		int intRowTo   = rowTo - 1;
		for (int i = 0; i < colNameList.length; i++) {
			if (colNameList[i].equals(colFrom)) {
				intColFrom = i;
			}
			if (colNameList[i].equals(colTo)) {
				intColTo = i;
			}
		}
		//↓poi-3.6
		//sheet.addMergedRegion(new CellRangeAddress(intRowFrom, intRowTo, intColFrom, intColTo));
		//↓poi-3.0.2
		sheet.addMergedRegion(new Region(intRowFrom, (short)intColFrom, intRowTo, (short)intColTo));
	}
	
	/**
	 * 行をグループ化する
	 *
	 * @param sheet ExcelシートのHSSFSheetオブジェクト
	 * @param rowFrom グループ化開始行番号
	 * @param rowTo グループ化終了行番号
	 * @param isOpen グループ化した項目を展開表示するかどうか
	 */
	protected void groupRow(HSSFSheet sheet, int rowFrom, int rowTo, boolean isOpen) {
		sheet.groupRow(rowFrom - 1, rowTo - 1);
		sheet.setRowGroupCollapsed(rowFrom - 1, !(isOpen));
	}
	
	/**
	 * セルの書式設定を複製する。
	 * 
	 * @param workbook 複製元となるPOIのワークブックオブジェクト
	 * @param originalStyle 複製元となるPOIのセルスタイルオブジェクト
	 * @return 複製されたPOIのセルスタイルオブジェクト
	 */
	protected HSSFCellStyle cloneCellStyle(HSSFWorkbook workbook, HSSFCellStyle originalStyle) {
	    HSSFCellStyle newStyle = workbook.createCellStyle();
	    newStyle.setAlignment(originalStyle.getAlignment());
	    newStyle.setBorderBottom(originalStyle.getBorderBottom());
	    newStyle.setBorderLeft(originalStyle.getBorderLeft());
	    newStyle.setBorderRight(originalStyle.getBorderRight());
	    newStyle.setBorderTop(originalStyle.getBorderTop());
	    newStyle.setBottomBorderColor(originalStyle.getBottomBorderColor());
	    newStyle.setDataFormat(originalStyle.getDataFormat());
	    newStyle.setFillBackgroundColor(originalStyle.getFillBackgroundColor());
	    newStyle.setFillForegroundColor(originalStyle.getFillForegroundColor());
	    newStyle.setFillPattern(originalStyle.getFillPattern());
	    newStyle.setFont(workbook.getFontAt(originalStyle.getFontIndex()));
	    newStyle.setHidden(originalStyle.getHidden());
	    newStyle.setIndention(originalStyle.getIndention());
	    newStyle.setLeftBorderColor(originalStyle.getLeftBorderColor());
	    newStyle.setLocked(originalStyle.getLocked());
	    newStyle.setRightBorderColor(originalStyle.getRightBorderColor());
	    newStyle.setRotation(originalStyle.getRotation());
	    newStyle.setTopBorderColor(originalStyle.getTopBorderColor());
	    newStyle.setVerticalAlignment(originalStyle.getVerticalAlignment());
	    newStyle.setWrapText(originalStyle.getWrapText());
	    return newStyle;
	}
}
