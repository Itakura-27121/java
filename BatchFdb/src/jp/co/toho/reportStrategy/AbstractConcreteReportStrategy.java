package jp.co.toho.reportStrategy;

import java.io.IOException;

/**
 * 帳票操作処理基底クラス。
 * 
 * @version 10.8.4 新規作成 By 鈴木
 * @version Rev 11.7.8 setCellValueメソッド(数値型)追加 by 吉村
 */
public abstract class AbstractConcreteReportStrategy implements IReportStrategy {

	/** 列名リスト */
	private final String[] colNameList = { " ", "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T",
			"U", "V", "W", "X", "Y", "Z", "AA", "AB", "AC", "AD", "AE", "AF", "AG", "AH", "AI", "AJ", "AK", "AL", "AM", "AN", "AO", "AP", "AQ", "AR",
			"AS", "AT", "AU", "AV", "AW", "AX", "AY", "AZ", "BA", "BB", "BC", "BD", "BE", "BF", "BG", "BH", "BI", "BJ", "BK", "BL", "BM", "BN", "BO",
			"BP", "BQ", "BR", "BS", "BT", "BU", "BV", "BW", "BX", "BY", "BZ", "CA", "CB", "CC", "CD", "CE", "CF", "CG", "CH", "CI", "CJ", "CK", "CL",
			"CM", "CN", "CO", "CP", "CQ", "CR", "CS", "CT", "CU", "CV", "CW", "CX", "CY", "CZ", "DA", "DB", "DC", "DD", "DE", "DF", "DG", "DH", "DI",
			"DJ", "DK", "DL", "DM", "DN", "DO", "DP", "DQ", "DR", "DS", "DT", "DU", "DV", "DW", "DX", "DY", "DZ", "EA", "EB", "EC", "ED", "EE", "EF",
			"EG", "EH", "EI", "EJ", "EK", "EL", "EM", "EN", "EO", "EP", "EQ", "ER", "ES", "ET", "EU", "EV", "EW", "EX", "EY", "EZ", "FA", "FB", "FC",
			"FD", "FE", "FF", "FG", "FH", "FI", "FJ", "FK", "FL", "FM", "FN", "FO", "FP", "FQ", "FR", "FS", "FT", "FU", "FV", "FW", "FX", "FY", "FZ",
			"GA", "GB", "GC", "GD", "GE", "GF", "GG", "GH", "GI", "GJ", "GK", "GL", "GM", "GN", "GO", "GP", "GQ", "GR", "GS", "GT", "GU", "GV", "GW",
			"GX", "GY", "GZ", "HA", "HB", "HC", "HD", "HE", "HF", "HG", "HH", "HI", "HJ", "HK", "HL", "HM", "HN", "HO", "HP", "HQ", "HR", "HS", "HT",
			"HU", "HV", "HW", "HX", "HY", "HZ", "IA", "IB", "IC", "ID", "IE", "IF", "IG", "IH", "II", "IJ", "IK", "IL", "IM", "IN", "IO", "IP", "IQ",
			"IR", "IS", "IT", "IU", "IV" };

	/**
	 * 指定シート・セルの数値を取得
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colName 列名
	 * @param value 設定値
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setCellValue(int, int, java.lang.String, java.lang.String)
	 */
	@Override
	public void setCellValue(int sheetIndex, int rowIndex, String colName, String value) throws IOException {
		this.setCellValue(sheetIndex, rowIndex, this.convertColNameToIndex(colName), value);
	}

	/**
	 * 指定シート・セルに値(数値型)をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colName 列名
	 * @param value 設定値(数値型)
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setCellValue(int, int, java.lang.String, double)
	 */
	@Override
	public void setCellValue(int sheetIndex, int rowIndex, String colName, double value) throws IOException {
		this.setCellValue(sheetIndex, rowIndex, this.convertColNameToIndex(colName), value);
	}

	/**
	 * 指定シート・セル範囲に画像をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param colNameFrom 開始列名
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param colNameTo 終了列名
	 * @param image 画像データ
	 * @throws IOException
	 */
	@Override
	public void setCellRangePicture(int sheetIndex, int rowIndexFrom, String colNameFrom, int rowIndexTo, String colNameTo, byte[] image)
			throws IOException {
		this.setCellRangePicture(sheetIndex, rowIndexFrom, this.convertColNameToIndex(colNameFrom), rowIndexTo,
				this.convertColNameToIndex(colNameTo), image, 0, 0, 0, 0);
	}

	/**
	 * 指定シート・セル範囲に画像をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param colNameFrom 開始列名
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param colNameTo 終了列名
	 * @param image 画像データ
	 * @param dx1 位置微調整用パラメタ（0～1023）
	 * @param dy1 位置微調整用パラメタ（0～255）
	 * @param dx2 位置微調整用パラメタ（0～1023）
	 * @param dy2 位置微調整用パラメタ（0～255）
	 * @throws IOException
	 */
	@Override
	public void setCellRangePicture(int sheetIndex, int rowIndexFrom, String colNameFrom, int rowIndexTo, String colNameTo, byte[] image, int dx1,
			int dy1, int dx2, int dy2) throws IOException {
		this.setCellRangePicture(sheetIndex, rowIndexFrom, this.convertColNameToIndex(colNameFrom), rowIndexTo,
				this.convertColNameToIndex(colNameTo), image, dx1, dy1, dx2, dy2);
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
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setCellRangePicture(int, int, int, int, int, byte[])
	 */
	@Override
	public void setCellRangePicture(int sheetIndex, int rowIndexFrom, int colIndexFrom, int rowIndexTo, int colIndexTo, byte[] image)
			throws IOException {
		setCellRangePicture(sheetIndex, rowIndexFrom, colIndexFrom, rowIndexTo, colIndexTo, image, 0, 0, 0, 0);
	}

	/**
	 * 指定シート・セルの数値を取得
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colName 列名
	 * @return セルに記録された文字列
	 * @throws IOException
	 */
	@Override
	public double getCellNumeric(int sheetIndex, int rowIndex, String colName) throws IOException {
		return this.getCellNumeric(sheetIndex, rowIndex, this.convertColNameToIndex(colName));
	}

	/**
	 * 指定シート・セルの文字列を取得
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colName 列名
	 * @return セルに記録された文字列
	 * @throws IOException
	 */
	@Override
	public String getCellString(int sheetIndex, int rowIndex, String colName) throws IOException {
		return this.getCellString(sheetIndex, rowIndex, this.convertColNameToIndex(colName));
	}

	/**
	 * 行名を行番号に変換
	 * 
	 * @param colName 行名
	 * @return 行番号(1始まり)
	 */
	protected short convertColNameToIndex(String colName) {
		short colIndex = 0;
		for (String tmpColName : colNameList) {
			if (tmpColName.equals(colName)) {
				break;
			}
			colIndex++;
		}
		return colIndex;
	}

	/**
	 * 行番号を行名に変換
	 * 
	 * @param colIndex 行番号(1始まり)
	 * @return 行名
	 */
	protected String ConvertColIndexToName(int colIndex) {
		return this.colNameList[colIndex];
	}

	/**
	 * 指定シート・セル範囲を結合
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param colNameFrom 開始列名
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param colNameTo 終了列名
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#joinCellRange(int, int, java.lang.String, int, java.lang.String)
	 */
	@Override
	public void joinCellRange(int sheetIndex, int rowIndexFrom, String colNameFrom, int rowIndexTo, String colNameTo) throws IOException {
		this.joinCellRange(sheetIndex, rowIndexFrom, this.convertColNameToIndex(colNameFrom), rowIndexTo, this.convertColNameToIndex(colNameTo));
	}

}
