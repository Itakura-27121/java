package jp.co.toho.reportStrategy;

import java.io.IOException;

/**
 * 帳票出力処理のインターフェース。
 * 
 * @version 10.8.4 新規作成 By 鈴木
 * @version Rev 11.7.8 cloneRowsメソッド、setCellValueメソッド(数値型)追加 by 吉村
 */
public interface IReportStrategy {

	/**
	 * 初期化処理
	 * 
	 * @throws IOException
	 */
	public void start() throws IOException;

	/**
	 * 終了処理
	 * 
	 * @throws IOException
	 */
	public void close() throws IOException;

	/**
	 * ファイルの読込み処理
	 * 
	 * @param path 読込みファイルパス
	 * @throws IOException
	 */
	public void loadTemplateFile(String path) throws IOException;

	/**
	 * ファイルの出力処理
	 * 
	 * @param path 出力ファイルパス
	 * @throws IOException
	 */
	public void createReportFile(String path) throws IOException;

	/**
	 * 指定シートを複製して末尾に追加
	 * 
	 * @param sheetIndex シート番号
	 */
	public void cloneSheetAndAppendEnd(int sheetIndex);

	/**
	 * 指定シートを複製して末尾に追加
	 * 
	 * @param sheetIndex シート番号
	 * @param newSheetName 追加シートの名称
	 */
	public void cloneSheetAndAppendEnd(int sheetIndex, String newSheetName);

	/**
	 * 指定シートを複製して末尾に追加
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param newSheetName 追加シートの名称
	 * @param rowIndex 行番号(1始まり)
	 * @param rowCount 行数
	 * @param colIndex 列番号(1始まり)
	 * @param colCount 列数
	 */
	public void cloneSheetAndAppendEnd(int sheetIndex, String newSheetName, int rowIndex, int rowCount, int colIndex, int colCount);

	/**
	 * 指定シート・セルに値をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colName 列名
	 * @param value 設定値
	 * @throws IOException
	 */
	public void setCellValue(int sheetIndex, int rowIndex, String colName, String value) throws IOException;

	/**
	 * 指定シート・セルに値をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @param value 設定値
	 * @throws IOException
	 */
	public void setCellValue(int sheetIndex, int rowIndex, int colIndex, String value) throws IOException;

	/**
	 * 指定シート・セルに値(数値型)をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colName 列名
	 * @param value 設定値(数値型)
	 * @throws IOException
	 */
	public void setCellValue(int sheetIndex, int rowIndex, String colName, double value) throws IOException;

	/**
	 * 指定シート・セルに値(数値型)をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @param value 設定値(数値型)
	 * @throws IOException
	 */
	public void setCellValue(int sheetIndex, int rowIndex, int colIndex, double value) throws IOException;

	/**
	 * 指定シート・セルに前景色を設定
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @param colorName 色名
	 * @throws IllegalArgumentException 色名が不正な場合
	 * @throws IOException
	 */
	public void setFillForegroundColor(int sheetIndex, int rowIndex, int colIndex, String colorName) throws IllegalArgumentException, IOException;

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
	public void setCellRangePicture(int sheetIndex, int rowIndexFrom, String colNameFrom, int rowIndexTo, String colNameTo, byte[] image)
			throws IOException;

	/**
	 * 指定シート・セル範囲に画像をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param colNameFrom 開始列名
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param colNameTo 終了列名
	 * @param image 画像データ
	 * @param dx1 位置微調整用パラメタ（0～1023・OpenOffice無効）
	 * @param dy1 位置微調整用パラメタ（0～255・OpenOffice無効）
	 * @param dx2 位置微調整用パラメタ（0～1023・OpenOffice無効）
	 * @param dy2 位置微調整用パラメタ（0～255・OpenOffice無効）
	 * @throws IOException
	 */
	public void setCellRangePicture(int sheetIndex, int rowIndexFrom, String colNameFrom, int rowIndexTo, String colNameTo, byte[] image, int dx1,
			int dy1, int dx2, int dy2) throws IOException;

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
	 */
	public void setCellRangePicture(int sheetIndex, int rowIndexFrom, int colIndexFrom, int rowIndexTo, int colIndexTo, byte[] image)
			throws IOException;

	/**
	 * 指定シート・セル範囲に画像をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param colIndexFrom 開始列番号(1始まり)
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param colIndexTo 終了列番号(1始まり)
	 * @param image 画像データ
	 * @param dx1 位置微調整用パラメタ（0～1023・OpenOffice無効）
	 * @param dy1 位置微調整用パラメタ（0～255・OpenOffice無効）
	 * @param dx2 位置微調整用パラメタ（0～1023・OpenOffice無効）
	 * @param dy2 位置微調整用パラメタ（0～255・OpenOffice無効）
	 * @throws IOException
	 */
	public void setCellRangePicture(int sheetIndex, int rowIndexFrom, int colIndexFrom, int rowIndexTo, int colIndexTo, byte[] image, int dx1,
			int dy1, int dx2, int dy2) throws IOException;

	/**
	 * 指定シート・セルの数値を取得
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colName 列名
	 * @return セルに記録された数値
	 * @throws IOException
	 */
	public double getCellNumeric(int sheetIndex, int rowIndex, String colName) throws IOException;

	/**
	 * 指定シート・セルの数値を取得
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @return セルに記録された数値
	 * @throws IOException
	 */
	public double getCellNumeric(int sheetIndex, int rowIndex, int colIndex) throws IOException;

	/**
	 * 指定シート・セルの文字列を取得
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colName 列名
	 * @return セルに記録された文字列
	 * @throws IOException
	 */
	public String getCellString(int sheetIndex, int rowIndex, String colName) throws IOException;

	/**
	 * 指定シート・セルの文字列を取得
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @return セルに記録された文字列
	 * @throws IOException
	 */
	public String getCellString(int sheetIndex, int rowIndex, int colIndex) throws IOException;

	/**
	 * 指定シートを処分。<br>
	 * Excelの場合は指定範囲を削除し、シート名を変更する。<br>
	 * OpenOffice(Calc)の場合は、シートを削除する。
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexStart 開始行番号(1始まり)
	 * @param rowIndexEnd 終了行番号(1始まり)
	 * @param pargeName シート名
	 * @throws IOException
	 */
	public void pargeSheet(int sheetIndex, int rowIndexStart, int rowIndexEnd, String pargeName) throws IOException;

	/**
	 * 指定シートを削除
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @throws IOException
	 */
	public void removeSheet(int sheetIndex) throws IOException;

	/**
	 * 指定シート・行範囲を削除
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexStart 開始行番号(1始まり)
	 * @param rowIndexEnd 終了行番号(1始まり)
	 * @throws IOException
	 */
	public void removeRowRange(int sheetIndex, int rowIndexStart, int rowIndexEnd) throws IOException;

	/**
	 * 指定シートの名称を設定
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param name シート名
	 * @throws IOException
	 */
	public void setSheetName(int sheetIndex, String name) throws IOException;

	/**
	 * 指定シート・行範囲をグループ化
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param isOpened 展開表示フラグ
	 * @throws IOException
	 */
	public void groupRowRange(int sheetIndex, int rowIndexFrom, int rowIndexTo, Boolean isOpened) throws IOException;

	/**
	 * 指定シート・セル範囲を結合
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param colNameFrom 開始列名
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param colNameTo 終了列名
	 * @throws IOException
	 */
	public void joinCellRange(int sheetIndex, int rowIndexFrom, String colNameFrom, int rowIndexTo, String colNameTo) throws IOException;

	/**
	 * 指定シート・セル範囲を結合
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param colIndexFrom 開始列番号(1始まり)
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param colIndexTo 終了列番号(1始まり)
	 * @throws IOException
	 */
	public void joinCellRange(int sheetIndex, int rowIndexFrom, int colIndexFrom, int rowIndexTo, int colIndexTo) throws IOException;

	/**
	 * fromRowIndexをコピー元とし、toRowIndexまで行を複製挿入する。<br>
	 * 値も複製するので、データの上書きに注意すること。<br>
	 * fromRowIndex≧toRowIndexの場合、何も行わない。
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param fromRowIndex コピー元行番号(1始まり)
	 * @param toRowIndex 終了行番号(1始まり)
	 * @throws IOException
	 */
	public void cloneRows(int sheetIndex, int fromRowIndex, int toRowIndex) throws IOException;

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
	 */
	public void cloneRows(int sheetIndex, int fromRowIndex, int toRowIndex, int destRowIndex) throws IOException;

	/**
	 * 指定したrowIndex行の下側に水平方向の改ページを設定する。
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @throws IOException
	 */
	public void setRowBreak(int sheetIndex, int rowIndex) throws IOException;

}
