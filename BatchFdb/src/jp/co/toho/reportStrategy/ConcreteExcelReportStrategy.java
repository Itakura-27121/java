package jp.co.toho.reportStrategy;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFPatriarch;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.util.CellRangeAddress;

/**
 * 帳票操作実装クラス(Excel版)
 * 
 * @version 10.8.4 新規作成 By 鈴木
 * @version Rev 11.7.8 cloneRowsメソッド、setCellValueメソッド(数値型)追加 by 吉村
 */
public class ConcreteExcelReportStrategy extends AbstractConcreteReportStrategy {

	/** Excelのワークブックオブジェクト */
	private HSSFWorkbook m_Workbook;
	/** HSSFCellStyleのキャッシュ（4000個制限対策） */
	private List<HSSFCellStyle> cellStyleList = new ArrayList<HSSFCellStyle>();
	/** Patriarchのハッシュテーブル */
	private Hashtable<Integer, HSSFPatriarch> m_PatriarchHash;

	/**
	 * コンストラクタ
	 */
	public ConcreteExcelReportStrategy() {
		this.m_Workbook = null;
		this.m_PatriarchHash = new Hashtable<Integer, HSSFPatriarch>();
	}

	/**
	 * 初期化処理。<br>
	 * Excel版は処理なし。
	 * 
	 * @see jp.co.toho.reportStrategy.IReportStrategy#start()
	 */
	@Override
	public void start() {
		// 処理無し
	}

	/**
	 * 終了処理。<br>
	 * Excel版は処理なし。
	 * 
	 * @see jp.co.toho.reportStrategy.IReportStrategy#close()
	 */
	@Override
	public void close() {
		// this.m_Workbook = null;
	}

	/**
	 * ファイルの読込み処理
	 * 
	 * @param path 読込みファイルパス
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#loadTemplateFile(java.lang.String)
	 */
	@Override
	public void loadTemplateFile(String path) throws IOException {
		InputStream inputStream = null;
		try {
			inputStream = new BufferedInputStream(new FileInputStream(path));
			POIFSFileSystem fs = new POIFSFileSystem(inputStream);
			this.m_Workbook = new HSSFWorkbook(fs);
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
	 * ファイルの出力処理
	 * 
	 * @param path 出力ファイルパス
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#createReportFile(java.lang.String)
	 */
	@Override
	public void createReportFile(String path) throws IOException {
		OutputStream outputStream = null;
		try {
			outputStream = new BufferedOutputStream(new FileOutputStream(path));
			this.m_Workbook.write(outputStream);
		} finally {
			try {
				if (outputStream != null) {
					outputStream.close();
				}
			} catch (Exception e) {
				throw new IOException(e);
			}
		}
	}

	/**
	 * 指定シートを複製して末尾に追加
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @see jp.co.toho.reportStrategy.IReportStrategy#cloneSheetAndAppendEnd(int)
	 */
	@Override
	public void cloneSheetAndAppendEnd(int sheetIndex) {
		this.cloneSheetAndAppendEnd(sheetIndex, null);
	}

	/**
	 * 指定シートを複製して末尾に追加
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param newSheetName 追加シートの名称
	 * @see jp.co.toho.reportStrategy.IReportStrategy#cloneSheetAndAppendEnd(int, java.lang.String)
	 */
	@Override
	public void cloneSheetAndAppendEnd(int sheetIndex, String newSheetName) {
		this.cloneSheetAndAppendEnd(sheetIndex, newSheetName, 0, 0, 0, 0);
	}

	/**
	 * 指定シートを複製して末尾に追加
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param newSheetName 追加シートの名称
	 * @param rowIndex 行番号(1始まり)
	 * @param rowCount 行数
	 * @param colIndex 列番号(1始まり)
	 * @param colCount 列数
	 * @see jp.co.toho.reportStrategy.IReportStrategy#cloneSheetAndAppendEnd(int, java.lang.String, int, int, int, int)
	 */
	@Override
	public void cloneSheetAndAppendEnd(int sheetIndex, String newSheetName, int rowIndex, int rowCount, int colIndex, int colCount) {
		HSSFSheet sheet = this.m_Workbook.cloneSheet(sheetIndex);
		if ((rowIndex > 0 && rowCount > 0) || (colIndex > 0 && colCount > 0)) {
			int startColumn = (colIndex > 0 && colCount > 0) ? colIndex - 1 : -1;
			int endColumn = (colIndex > 0 && colCount > 0) ? startColumn + colCount - 1 : -1;
			int startRow = (rowIndex > 0 && rowCount > 0) ? rowIndex - 1 : -1;
			int endRow = (rowIndex > 0 && rowCount > 0) ? startRow + rowCount - 1 : -1;
			this.m_Workbook.setRepeatingRowsAndColumns(this.m_Workbook.getSheetIndex(sheet), startColumn, endColumn, startRow, endRow);
		}
		if (newSheetName != null) {
			this.m_Workbook.setSheetName(this.m_Workbook.getSheetIndex(sheet), newSheetName);
		}
	}

	/**
	 * 指定シート・セルに値をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @param value 設定値
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setCellValue(int, int, int, java.lang.String)
	 */
	@Override
	public void setCellValue(int sheetIndex, int rowIndex, int colIndex, String value) {
		this.getCell(sheetIndex, rowIndex, colIndex).setCellValue(new HSSFRichTextString(value));
	}

	/**
	 * 指定シート・セルに値(数値型)をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @param value 設定値(数値型)
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setCellValue(int, int, int, double)
	 */
	@Override
	public void setCellValue(int sheetIndex, int rowIndex, int colIndex, double value) {
		this.getCell(sheetIndex, rowIndex, colIndex).setCellValue(value);
	}

	/**
	 * 指定シート・セルに前景色を設定
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @param colorName 色名(org.apache.poi.ss.usermodel.IndexedColorsに定義された色)
	 * @throws IllegalArgumentException 色名が不正な場合
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setFillForegroundColor(int, int, int, java.lang.String)
	 */
	@Override
	public void setFillForegroundColor(int sheetIndex, int rowIndex, int colIndex, String colorName) throws IOException {
		if (colorName != null) {
			short colorIndex = IndexedColors.valueOf(colorName).getIndex();
			HSSFCellStyle currentCellStyle = this.getCell(sheetIndex, rowIndex, colIndex).getCellStyle();
			for (HSSFCellStyle cachedStyle : this.cellStyleList) {

				if (cachedStyle.getAlignment() != currentCellStyle.getAlignment()) {
					continue;
				}
				if (cachedStyle.getBorderBottom() != currentCellStyle.getBorderBottom()) {
					continue;
				}
				if (cachedStyle.getBorderLeft() != currentCellStyle.getBorderLeft()) {
					continue;
				}
				if (cachedStyle.getBorderRight() != currentCellStyle.getBorderRight()) {
					continue;
				}
				if (cachedStyle.getBorderTop() != currentCellStyle.getBorderTop()) {
					continue;
				}
				if (cachedStyle.getBottomBorderColor() != currentCellStyle.getBottomBorderColor()) {
					continue;
				}
				if (cachedStyle.getDataFormat() != currentCellStyle.getDataFormat()) {
					continue;
				}
				if (cachedStyle.getDataFormatString() != currentCellStyle.getDataFormatString()) {
					continue;
				}
				if (cachedStyle.getFillBackgroundColor() != currentCellStyle.getFillBackgroundColor()) {
					continue;
				}
				if (cachedStyle.getFontIndex() != currentCellStyle.getFontIndex()) {
					continue;
				}
				if (cachedStyle.getHidden() != currentCellStyle.getHidden()) {
					continue;
				}
				if (cachedStyle.getIndention() != currentCellStyle.getIndention()) {
					continue;
				}
				if (cachedStyle.getLeftBorderColor() != currentCellStyle.getLeftBorderColor()) {
					continue;
				}
				if (cachedStyle.getLocked() != currentCellStyle.getLocked()) {
					continue;
				}
				if (cachedStyle.getRightBorderColor() != currentCellStyle.getRightBorderColor()) {
					continue;
				}
				if (cachedStyle.getRotation() != currentCellStyle.getRotation()) {
					continue;
				}
				if (cachedStyle.getTopBorderColor() != currentCellStyle.getTopBorderColor()) {
					continue;
				}
				if (cachedStyle.getVerticalAlignment() != currentCellStyle.getVerticalAlignment()) {
					continue;
				}
				if (cachedStyle.getWrapText() != currentCellStyle.getWrapText()) {
					continue;
				}
				if (cachedStyle.getFillPattern() != CellStyle.SOLID_FOREGROUND) {
					continue;
				}
				if (cachedStyle.getFillForegroundColor() != colorIndex) {
					continue;
				}
				// キャッシュ済み発見
				this.getCell(sheetIndex, rowIndex, colIndex).setCellStyle(cachedStyle);
				return;
			}
			HSSFCellStyle cellStyle = this.m_Workbook.createCellStyle();
			cellStyle.cloneStyleFrom(currentCellStyle);
			cellStyle.setFillPattern(CellStyle.SOLID_FOREGROUND);
			cellStyle.setFillForegroundColor(colorIndex);
			this.getCell(sheetIndex, rowIndex, colIndex).setCellStyle(cellStyle);
			this.cellStyleList.add(cellStyle);
		}
	}

	/**
	 * 指定シート・セル範囲に画像をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param colIndexFrom 開始列番号(1始まり)
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param colIndexTo 終了列番号(1始まり)
	 * @param image 画像データ
	 * @param dx1 位置微調整用パラメタ（0～1023）
	 * @param dy1 位置微調整用パラメタ（0～255）
	 * @param dx2 位置微調整用パラメタ（0～1023）
	 * @param dy2 位置微調整用パラメタ（0～255）
	 */
	@Override
	public void setCellRangePicture(int sheetIndex, int rowIndexFrom, int colIndexFrom, int rowIndexTo, int colIndexTo, byte[] image, int dx1,
			int dy1, int dx2, int dy2) {
		rowIndexFrom--;
		colIndexFrom--;
		// rowIndexTo--;
		// colIndexTo--;

		// HSSFPatriarchの取得
		HSSFPatriarch patriarch;
		if (this.m_PatriarchHash.containsKey(sheetIndex) == true) {
			patriarch = this.m_PatriarchHash.get(sheetIndex);
		} else {
			patriarch = this.m_Workbook.getSheetAt(sheetIndex).createDrawingPatriarch();
			this.m_PatriarchHash.put(sheetIndex, patriarch);
		}

		// アンカーの生成
		HSSFClientAnchor anchor = new HSSFClientAnchor(dx1, dy1, dx2, dy2, (short) colIndexFrom, rowIndexFrom, (short) colIndexTo, rowIndexTo);
		// 0 = Move and size with Cells.
		// 2 = Move but don't size with cells.
		// 3 = Don't move or size with cells.
		anchor.setAnchorType(2);
		// 画像を設定
		patriarch.createPicture(anchor, this.m_Workbook.addPicture(image, HSSFWorkbook.PICTURE_TYPE_JPEG));
	}

	/**
	 * 指定シート・セルの数値を取得
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @return セルに記録された数値
	 * @see jp.co.toho.reportStrategy.IReportStrategy#getCellNumeric(int, int, int)
	 */
	@Override
	public double getCellNumeric(int sheetIndex, int rowIndex, int colIndex) {
		return this.getCell(sheetIndex, rowIndex, colIndex).getNumericCellValue();
	}

	/**
	 * 指定シート・セルの文字列を取得
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @return セルに記録された文字列
	 * @see jp.co.toho.reportStrategy.IReportStrategy#getCellString(int, int, int)
	 */
	@Override
	public String getCellString(int sheetIndex, int rowIndex, int colIndex) {
		return this.getCell(sheetIndex, rowIndex, colIndex).getRichStringCellValue().getString();
	}

	/**
	 * 指定シートを処分。<br>
	 * Excelの場合は指定範囲を削除し、シート名を変更する。（シートを削除すると不具合が生じる為）
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexStart 開始行番号(1始まり)
	 * @param rowIndexEnd 終了行番号(1始まり)
	 * @param pargeName シート名
	 * @see jp.co.toho.reportStrategy.IReportStrategy#pargeSheet(int, int, int, java.lang.String)
	 */
	@Override
	public void pargeSheet(int sheetIndex, int rowIndexStart, int rowIndexEnd, String pargeName) {
		this.removeRowRange(sheetIndex, rowIndexStart, rowIndexEnd);
		this.setSheetName(sheetIndex, pargeName);
		// this.removeSheet(sheetIndex);
	}

	/**
	 * 指定シートを削除
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#removeSheet(int)
	 */
	@Override
	public void removeSheet(int sheetIndex) throws IOException {
		// TODO 未実装・指定シートを削除
		throw new IOException("OpenOffice未実装");
	}

	/**
	 * 指定シート・行範囲を削除
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexStart 開始行番号(1始まり)
	 * @param rowIndexEnd 終了行番号(1始まり)
	 * @see jp.co.toho.reportStrategy.IReportStrategy#removeRowRange(int, int, int)
	 */
	@Override
	public void removeRowRange(int sheetIndex, int rowIndexStart, int rowIndexEnd) {
		rowIndexStart--;
		rowIndexEnd--;
		HSSFSheet sheet = this.m_Workbook.getSheetAt(sheetIndex);
		for (int i = rowIndexStart; i < rowIndexEnd; i++) {
			HSSFRow row = sheet.getRow(i);
			if (i == 358) {
				i++;
				i--;
			}
			if (row != null) {
				sheet.removeRow(row);
			}
		}
	}

	/**
	 * 指定シート・行範囲をグループ化
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param isOpened 展開表示フラグ
	 * @see jp.co.toho.reportStrategy.IReportStrategy#groupRowRange(int, int, int, java.lang.Boolean)
	 */
	@Override
	public void groupRowRange(int sheetIndex, int rowIndexFrom, int rowIndexTo, Boolean isOpened) {
		rowIndexFrom--;
		rowIndexTo--;
		HSSFSheet sheet = this.m_Workbook.getSheetAt(sheetIndex);
		sheet.groupRow(rowIndexFrom, rowIndexTo);
		sheet.setRowGroupCollapsed(rowIndexFrom, !(isOpened));
	}

	/**
	 * 指定シートの名称を設定
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param name シート名
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setSheetName(int, java.lang.String)
	 */
	@Override
	public void setSheetName(int sheetIndex, String name) {
		this.m_Workbook.setSheetName(sheetIndex, name);
	}

	/**
	 * 指定シート・セルのオブジェクトを取得する
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @return 指定シート・セルのオブジェクト
	 */
	private HSSFCell getCell(int sheetIndex, int rowIndex, int colIndex) {
		rowIndex--;
		colIndex--;
		HSSFSheet sheet = this.m_Workbook.getSheetAt(sheetIndex);
		HSSFRow row = sheet.getRow(rowIndex);
		if (row == null) {
			row = sheet.createRow(rowIndex);
		}
		HSSFCell cell = row.getCell(colIndex);
		if (cell == null) {
			cell = row.createCell(colIndex);
		}
		return cell;
	}

	/**
	 * 指定シート・セル範囲を結合
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param colIndexFrom 開始列番号(1始まり)
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param colIndexTo 終了列番号(1始まり)
	 * @see jp.co.toho.reportStrategy.IReportStrategy#joinCellRange(int, int, int, int, int)
	 */
	@Override
	public void joinCellRange(int sheetIndex, int rowIndexFrom, int colIndexFrom, int rowIndexTo, int colIndexTo) {
		rowIndexFrom--;
		colIndexFrom--;
		rowIndexTo--;
		colIndexTo--;
		CellRangeAddress region = new CellRangeAddress(rowIndexFrom, rowIndexTo, colIndexFrom, colIndexTo);
		this.m_Workbook.getSheetAt(sheetIndex).addMergedRegion(region);
	}

	/**
	 * fromRowIndexをコピー元とし、toRowIndexまで行を複製挿入する。<br>
	 * 値も複製するので、データの上書きに注意すること。<br>
	 * fromRowIndex≧toRowIndexの場合、何も行わない。
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param fromRowIndex コピー元行番号(1始まり)
	 * @param toRowIndex 終了行番号(1始まり)
	 * @see jp.co.toho.reportStrategy.IReportStrategy#cloneRows(int, int, int)
	 */
	@Override
	public void cloneRows(int sheetIndex, int fromRowIndex, int toRowIndex) {
		fromRowIndex--;
		toRowIndex--;
		if (fromRowIndex >= toRowIndex) {
			return;
		}
		HSSFSheet sheet = this.m_Workbook.getSheetAt(sheetIndex);
		// まず、セル結合情報を収集する。
		List<CellRangeAddress> mergedRegionList = new ArrayList<CellRangeAddress>();
		for (int index = 0; index < sheet.getNumMergedRegions(); index++) {
			CellRangeAddress region = sheet.getMergedRegion(index);
			if (region.getFirstRow() >= fromRowIndex && region.getLastRow() <= toRowIndex) {
				mergedRegionList.add(region);
			}
		}
		// toRowIndex+1以降の行を、移動する。
		int diff = toRowIndex - fromRowIndex + 1;
		if (sheet.getLastRowNum() >= toRowIndex + 1) {
			sheet.shiftRows(toRowIndex + 1, sheet.getLastRowNum(), diff);
		}
		// 空いた所に行作成
		for (int rowIndex = fromRowIndex; rowIndex <= toRowIndex; rowIndex++) {
			HSSFRow copyFromRow = sheet.getRow(rowIndex);
			if (copyFromRow != null) {
				HSSFRow copyToRow = sheet.createRow(rowIndex + diff);
				copyToRow.setHeight(copyFromRow.getHeight());
				if (copyFromRow.getRowStyle() != null) {
					copyToRow.setRowStyle(copyFromRow.getRowStyle());
				}
			}
		}
		// 値・スタイルを複製
		for (int rowIndex = fromRowIndex; rowIndex <= toRowIndex; rowIndex++) {
			HSSFRow copyFromRow = sheet.getRow(rowIndex);
			if (copyFromRow != null) {
				HSSFRow copyToRow = sheet.getRow(rowIndex + diff);
				for (int colIndex = 0; colIndex < copyFromRow.getLastCellNum(); colIndex++) {
					HSSFCell copyFromCell = copyFromRow.getCell(colIndex);
					if (copyFromCell != null) {
						HSSFCell copyToCell = copyToRow.createCell(colIndex);
						switch (copyFromCell.getCellType()) {
						case Cell.CELL_TYPE_NUMERIC:
							copyToCell.setCellValue(copyFromCell.getNumericCellValue());
							break;
						case Cell.CELL_TYPE_STRING:
							copyToCell.setCellValue(copyFromCell.getStringCellValue());
							break;
						case Cell.CELL_TYPE_FORMULA:
							copyToCell.setCellFormula(copyFromCell.getCellFormula());
							break;
						case Cell.CELL_TYPE_BOOLEAN:
							copyToCell.setCellValue(copyFromCell.getBooleanCellValue());
							break;
						case Cell.CELL_TYPE_ERROR:
							copyToCell.setCellErrorValue(copyFromCell.getErrorCellValue());
							break;

						}
						if (copyFromCell.getCellStyle() != null) {
							copyToCell.setCellStyle(copyFromCell.getCellStyle());
						}
					}
				}
			}
		}
		// セルを結合
		for (CellRangeAddress region : mergedRegionList) {
			int rowIndexFrom = region.getFirstRow() + 1 + diff;
			int colIndexFrom = region.getFirstColumn() + 1;
			int rowIndexTo = region.getLastRow() + 1 + diff;
			int colIndexTo = region.getLastColumn() + 1;
			this.joinCellRange(sheetIndex, rowIndexFrom, colIndexFrom, rowIndexTo, colIndexTo);
		}
	}

	/**
	 * fromRowIndexからtoRowIndexまでをコピー元とし、insertRowIndex以下に行を複製挿入する。<br>
	 * 値も複製するので、データの上書きに注意すること。<br>
	 * fromRowIndex≧toRowIndexの場合、および、toRowIndex≧destRowIndexの場合何も行わない。
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param fromRowIndex コピー元(開始)行番号(1始まり)
	 * @param toRowIndex コピー元(終了)行番号(1始まり)
	 * @param destRowIndex コピー先行番号
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#cloneRows(int, int, int, int)
	 */
	@Override
	public void cloneRows(int sheetIndex, int fromRowIndex, int toRowIndex, int destRowIndex) throws IOException {
		fromRowIndex--;
		toRowIndex--;
		destRowIndex--;
		if (fromRowIndex >= toRowIndex) {
			return;
		}
		if (toRowIndex >= destRowIndex) {
			return;
		}
		HSSFSheet sheet = this.m_Workbook.getSheetAt(sheetIndex);
		// まず、セル結合情報を収集する。
		List<CellRangeAddress> mergedRegionList = new ArrayList<CellRangeAddress>();
		for (int index = 0; index < sheet.getNumMergedRegions(); index++) {
			CellRangeAddress region = sheet.getMergedRegion(index);
			if (region.getFirstRow() >= fromRowIndex && region.getLastRow() <= toRowIndex) {
				mergedRegionList.add(region);
			}
		}
		// toRowIndex+1以降の行を、移動する。
		int diff = toRowIndex - fromRowIndex + 1;
		if (sheet.getLastRowNum() >= destRowIndex) {
			sheet.shiftRows(destRowIndex, sheet.getLastRowNum(), diff);
		}
		// 空いた所に行作成
		for (int rowIndex = 0; rowIndex < diff; rowIndex++) {
			HSSFRow copyFromRow = sheet.getRow(fromRowIndex + rowIndex);
			if (copyFromRow != null) {
				HSSFRow copyToRow = sheet.createRow(destRowIndex + rowIndex);
				copyToRow.setHeight(copyFromRow.getHeight());
				if (copyFromRow.getRowStyle() != null) {
					copyToRow.setRowStyle(copyFromRow.getRowStyle());
				}
			}
		}
		// 値・スタイルを複製
		for (int rowIndex = 0; rowIndex < diff; rowIndex++) {
			HSSFRow copyFromRow = sheet.getRow(fromRowIndex + rowIndex);
			if (copyFromRow != null) {
				HSSFRow copyToRow = sheet.getRow(destRowIndex + rowIndex);
				for (int colIndex = 0; colIndex < copyFromRow.getLastCellNum(); colIndex++) {
					HSSFCell copyFromCell = copyFromRow.getCell(colIndex);
					if (copyFromCell != null) {
						HSSFCell copyToCell = copyToRow.createCell(colIndex);
						switch (copyFromCell.getCellType()) {
						case Cell.CELL_TYPE_NUMERIC:
							copyToCell.setCellValue(copyFromCell.getNumericCellValue());
							break;
						case Cell.CELL_TYPE_STRING:
							copyToCell.setCellValue(copyFromCell.getStringCellValue());
							break;
						case Cell.CELL_TYPE_FORMULA:
							copyToCell.setCellFormula(copyFromCell.getCellFormula());
							break;
						case Cell.CELL_TYPE_BOOLEAN:
							copyToCell.setCellValue(copyFromCell.getBooleanCellValue());
							break;
						case Cell.CELL_TYPE_ERROR:
							copyToCell.setCellErrorValue(copyFromCell.getErrorCellValue());
							break;
						}
						if (copyFromCell.getCellStyle() != null) {
							copyToCell.setCellStyle(copyFromCell.getCellStyle());
						}
					}
				}
			}
		}
		// セルを結合
		for (CellRangeAddress region : mergedRegionList) {
			int rowIndexFrom = region.getFirstRow() + 1 + (destRowIndex - fromRowIndex);
			int colIndexFrom = region.getFirstColumn() + 1;
			int rowIndexTo = region.getLastRow() + 1 + (destRowIndex - fromRowIndex);
			int colIndexTo = region.getLastColumn() + 1;
			this.joinCellRange(sheetIndex, rowIndexFrom, colIndexFrom, rowIndexTo, colIndexTo);
		}
	}

	/**
	 * 指定したrowIndex行の下側に水平方向の改ページを設定する。
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setRowBreak(int, int)
	 */
	@Override
	public void setRowBreak(int sheetIndex, int rowIndex) throws IOException {
		rowIndex--;
		HSSFSheet sheet = this.m_Workbook.getSheetAt(sheetIndex);
		sheet.setRowBreak(rowIndex);
	}
}
