package jp.co.toho.reportStrategy;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Random;

import jp.co.toho.BaseLogging;

import com.sun.star.beans.PropertyValue;
import com.sun.star.bridge.XUnoUrlResolver;
import com.sun.star.container.XIndexAccess;
import com.sun.star.frame.XComponentLoader;
import com.sun.star.frame.XDesktop;
import com.sun.star.frame.XDispatchHelper;
import com.sun.star.frame.XDispatchProvider;
import com.sun.star.frame.XFrame;
import com.sun.star.frame.XModel;
import com.sun.star.frame.XStorable;
import com.sun.star.lang.IndexOutOfBoundsException;
import com.sun.star.lang.XComponent;
import com.sun.star.lang.XMultiComponentFactory;
import com.sun.star.lang.XMultiServiceFactory;
import com.sun.star.sheet.XSheetCellCursor;
import com.sun.star.sheet.XSheetCellRange;
import com.sun.star.sheet.XSpreadsheet;
import com.sun.star.sheet.XSpreadsheetDocument;
import com.sun.star.sheet.XSpreadsheets;
import com.sun.star.table.XCell;
import com.sun.star.table.XCellCursor;
import com.sun.star.table.XCellRange;
import com.sun.star.table.XColumnRowRange;
import com.sun.star.table.XTableRows;
import com.sun.star.uno.UnoRuntime;
import com.sun.star.uno.XComponentContext;
import com.sun.star.uno.XInterface;
import com.sun.star.uno.XNamingService;
import com.sun.star.util.CloseVetoException;
import com.sun.star.util.XCloseable;

/**
 * 帳票操作実装クラス(OpenOffice版)
 * 
 * @version 10.8.4 新規作成 By 鈴木
 * @version Rev 11.7.8 cloneRowsメソッド、setCellValueメソッド(数値型)追加 by 吉村
 */
public class ConcreteOpenOfficeReportStrategy extends AbstractConcreteReportStrategy {

	private XMultiServiceFactory m_MSFactory;
	private XComponent m_Component;
	private XSpreadsheetDocument m_Document;

	/**
	 * コンストラクタ
	 */
	public ConcreteOpenOfficeReportStrategy() {
		this.m_MSFactory = null;
		this.m_Component = null;
		this.m_Document = null;
	}

	/**
	 * 初期化処理 サーバーモード起動したOpenOfficeに接続
	 * 
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#start()
	 */
	@Override
	public void start() throws IOException {
		String connectString = "uno:socket,host=localhost,port=8100;urp;StarOffice.NamingService";
		try {
			XComponentContext xcomponentcontext = com.sun.star.comp.helper.Bootstrap.createInitialComponentContext(null);
			XMultiComponentFactory xLocalServiceManager = xcomponentcontext.getServiceManager();
			Object xUrlResolver = xLocalServiceManager.createInstanceWithContext("com.sun.star.bridge.UnoUrlResolver", xcomponentcontext);
			XUnoUrlResolver urlResolver = (XUnoUrlResolver) UnoRuntime.queryInterface(XUnoUrlResolver.class, xUrlResolver);
			Object rInitialObject = urlResolver.resolve(connectString);
			XNamingService rName = (XNamingService) UnoRuntime.queryInterface(XNamingService.class, rInitialObject);
			if (rName != null) {
				Object rXsmgr = rName.getRegisteredObject("StarOffice.ServiceManager");
				this.m_MSFactory = (XMultiServiceFactory) UnoRuntime.queryInterface(XMultiServiceFactory.class, rXsmgr);
			}
		} catch (java.lang.Exception e) {
			throw new IOException(e);
		}
	}

	/**
	 * 終了処理
	 * 
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#close()
	 */
	@Override
	public void close() throws IOException {
		if (this.m_Component == null) {
			return;
		}

		String message = "";
		XCloseable closeable = null;
		for (int i = 0; i < 10; ++i) {
			try {
				closeable = (XCloseable) UnoRuntime.queryInterface(XCloseable.class, this.m_Component);
				closeable.close(true);
				return;
			} catch (CloseVetoException e) {
				try {
					Thread.sleep(100);
				} catch (InterruptedException e2) {
					throw new IOException(e2);
				}
				message = e.getMessage();
			}
		}
		throw new IOException("終了処理に失敗しました:" + message);
	}

	/**
	 * テンプレートファイルの読込み処理
	 * 
	 * @param path 読込みファイルパス
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#loadTemplateFile(java.lang.String)
	 */
	@Override
	public void loadTemplateFile(String path) throws IOException {
		try {
			XInterface oInterface = (XInterface) this.m_MSFactory.createInstance("com.sun.star.frame.Desktop");
			XDesktop oDesktop = (XDesktop) UnoRuntime.queryInterface(XDesktop.class, oInterface);
			XComponentLoader oCLoader = (XComponentLoader) UnoRuntime.queryInterface(XComponentLoader.class, oDesktop);
			PropertyValue[] szEmptyArgs = new PropertyValue[1];
			szEmptyArgs[0] = new PropertyValue();
			szEmptyArgs[0].Name = "Hidden";
			szEmptyArgs[0].Value = true;
			String fileUrl = "file:///" + (path.replace("\\\\", "\\"));
			this.m_Component = oCLoader.loadComponentFromURL(fileUrl, "_blank", 0, szEmptyArgs);
			this.m_Document = (XSpreadsheetDocument) UnoRuntime.queryInterface(XSpreadsheetDocument.class, this.m_Component);
		} catch (java.lang.Exception e) {
			throw new IOException(e);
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
		XStorable xstorable = (XStorable) UnoRuntime.queryInterface(XStorable.class, this.m_Document);
		PropertyValue[] storeProps = new PropertyValue[0];
		/*
		 * PropertyValue[] storeProps = new PropertyValue[1]; storeProps[0] = new PropertyValue(); storeProps[0].Name =
		 * "Overwrite"; storeProps[0].Value = true;
		 */
		try {
			// String url = "file:///" + path.replace("\\\\", "/");
			String url = new File(path).toURI().toString();
			xstorable.storeAsURL(url, storeProps);
		} catch (com.sun.star.io.IOException e) {
			throw new IOException(e);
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
		XSpreadsheets sheets = this.m_Document.getSheets();
		short sheetAmount = (short) sheets.getElementNames().length;
		String sourceSheetName = this.convertSheetIndexToName(sheetIndex);
		String cloneSheetName = this.convertSheetIndexToName(sheetIndex) + "(" + String.valueOf(sheetAmount - 1) + ")";
		try {
			sheets.copyByName(sourceSheetName, cloneSheetName, sheetAmount);
		} catch (java.lang.RuntimeException e) {

		}
	}

	/**
	 * 指定シートを複製して末尾に追加
	 * 
	 * @param sheetIndex シート番号
	 * @param newSheetName 追加シートの名称
	 * @see jp.co.toho.reportStrategy.IReportStrategy#cloneSheetAndAppendEnd(int, java.lang.String)
	 */
	@Override
	public void cloneSheetAndAppendEnd(int sheetIndex, String newSheetName) {
		XSpreadsheets sheets = this.m_Document.getSheets();
		short sheetAmount = (short) sheets.getElementNames().length;
		String sourceSheetName = this.convertSheetIndexToName(sheetIndex);
		try {
			sheets.copyByName(sourceSheetName, newSheetName, sheetAmount);
		} catch (java.lang.RuntimeException e) {

		}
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
		XSpreadsheets sheets = this.m_Document.getSheets();
		short sheetAmount = (short) sheets.getElementNames().length;
		String sourceSheetName = this.convertSheetIndexToName(sheetIndex);
		try {
			sheets.copyByName(sourceSheetName, newSheetName, sheetAmount);
		} catch (java.lang.RuntimeException e) {

		}
		// TODO タイトル行・タイトル列の指定
	}

	/**
	 * 指定シート・セルに値をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @param value 設定値
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setCellValue(int, int, int, java.lang.String)
	 */
	@Override
	public void setCellValue(int sheetIndex, int rowIndex, int colIndex, String value) throws IOException {
		try {
			// 数値表現可能な文字列もそのまま表示するために先頭にシングルクォートを付加
			this.getCell(sheetIndex, rowIndex, colIndex).setFormula("'" + value);
		} catch (java.lang.Exception e) {
			throw new IOException(e);
		}
	}

	/**
	 * 指定シート・セルに値(数値型)をセット
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colName 列名
	 * @param value 設定値(数値型)
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setCellValue(int, int, int, double)
	 */
	@Override
	public void setCellValue(int sheetIndex, int rowIndex, int colIndex, double value) throws IOException {
		try {
			this.getCell(sheetIndex, rowIndex, colIndex).setValue(value);
		} catch (java.lang.Exception e) {
			throw new IOException(e);
		}
	}

	/**
	 * 指定シート・セルに前景色を設定
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @param colorName 色名
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setFillForegroundColor(int, int, int, java.lang.String)
	 */
	@Override
	public void setFillForegroundColor(int sheetIndex, int rowIndex, int colIndex, String colorName) throws IOException {
		// TODO 未実装・前景色を設定
		throw new IOException("OpenOffice未実装");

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
	 * @param dx1 位置微調整用パラメタ（OpenOffice無効）
	 * @param dy1 位置微調整用パラメタ（OpenOffice無効）
	 * @param dx2 位置微調整用パラメタ（OpenOffice無効）
	 * @param dy2 位置微調整用パラメタ（OpenOffice無効）
	 * @throws IOException
	 */
	@Override
	public void setCellRangePicture(int sheetIndex, int rowIndexFrom, int colIndexFrom, int rowIndexTo, int colIndexTo, byte[] image, int dx1,
			int dy1, int dx2, int dy2) throws IOException {
		// 一時保存画像ファイルの名前を決める
		String tempImageFileName = String.valueOf(new Random().nextInt(99999999)) + "TempImage.jpg";
		String tempImageFilePath = new File(System.getProperty("java.io.tmpdir"), tempImageFileName).getPath();
		BaseLogging.eventlog(tempImageFilePath);

		// 既に存在する場合は削除
		File file = new File(tempImageFilePath);
		if (file.exists() == true) {
			file.delete();
		}
		file = null;

		// バイト配列をファイルに書き込み
		FileOutputStream fos = new FileOutputStream(tempImageFilePath);
		try {
			fos.write(image);
		} catch (java.lang.Exception e) {
			throw new IOException(e);
		} finally {
			fos.close();
			fos = null;
		}

		// 画像ファイルを貼り付け
		try {
			// ディスパッチヘルパの取得
			XDispatchHelper dispatchHelper = (XDispatchHelper) UnoRuntime.queryInterface(XDispatchHelper.class, this.m_MSFactory
					.createInstance("com.sun.star.frame.DispatchHelper"));
			XModel xModel = (XModel) UnoRuntime.queryInterface(XModel.class, this.m_Component);
			XFrame xFrame = xModel.getCurrentController().getFrame();
			XDispatchProvider dispatchProvider = (XDispatchProvider) UnoRuntime.queryInterface(XDispatchProvider.class, xFrame);

			// シート・セルの移動
			PropertyValue[] args1 = new PropertyValue[1];
			args1[0] = new PropertyValue();
			args1[0].Name = "Nr";
			// args1[0].Value = this.convertSheetIndexToName(sheetIndex);
			args1[0].Value = (sheetIndex + 1);
			dispatchHelper.executeDispatch(dispatchProvider, ".uno:JumpToTable", "", 0, args1);
			PropertyValue[] args2 = new PropertyValue[1];
			args2[0] = new PropertyValue();
			args2[0].Name = "ToPoint";
			args2[0].Value = "$" + this.ConvertColIndexToName(colIndexFrom) + "$" + String.valueOf(rowIndexFrom);
			dispatchHelper.executeDispatch(dispatchProvider, ".uno:GoToCell", "", 0, args2);

			// 現在セル位置への画像の貼り付け
			PropertyValue[] dispProps = new PropertyValue[3];
			dispProps[0] = new PropertyValue();
			dispProps[0].Name = "FileName";
			dispProps[0].Value = "file:///" + tempImageFilePath.replace("\\", "/");
			dispProps[1] = new PropertyValue();
			dispProps[1].Name = "FilterName";
			// dispProps[1].Value = "JPEG - Joint Photographic Experts Group";
			dispProps[1].Value = "GIF";
			dispProps[2] = new PropertyValue();
			dispProps[2].Name = "AsLink";
			dispProps[2].Value = false;
			dispatchHelper.executeDispatch(dispatchProvider, ".uno:InsertGraphic", "", 0, dispProps);

			// シート・セルの位置を先頭に戻しておく
			PropertyValue[] args3 = new PropertyValue[1];
			args3[0] = new PropertyValue();
			args3[0].Name = "Nr";
			args3[0].Value = this.convertSheetIndexToName(0);
			dispatchHelper.executeDispatch(dispatchProvider, ".uno:JumpToTable", "", 0, args3);
			PropertyValue[] args4 = new PropertyValue[1];
			args4[0] = new PropertyValue();
			args4[0].Name = "ToPoint";
			args4[0].Value = "$A$1";
			dispatchHelper.executeDispatch(dispatchProvider, ".uno:GoToCell", "", 0, args4);

		} catch (java.lang.Exception e) {
			throw new IOException(e);
		}

		// 一時ファイルを削除
		File file2 = new File(tempImageFilePath);
		if (file2.exists() == true) {
			file2.delete();
		}
		file2 = null;
	}

	/**
	 * 指定シート・セルの数値を取得
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @return セルに記録された数値
	 * @throws IOException
	 */
	@Override
	public double getCellNumeric(int sheetIndex, int rowIndex, int colIndex) throws IOException {
		try {
			return this.getCell(sheetIndex, rowIndex, colIndex).getValue();
		} catch (java.lang.Exception e) {
			throw new IOException(e);
		}
	}

	/**
	 * 指定シート・セルの文字列を取得
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @return セルに記録された文字列
	 * @throws IOException
	 */
	@Override
	public String getCellString(int sheetIndex, int rowIndex, int colIndex) throws IOException {
		try {
			return this.getCell(sheetIndex, rowIndex, colIndex).getFormula();
		} catch (java.lang.Exception e) {
			throw new IOException(e);
		}
	}

	/**
	 * 指定シートを処分。<br>
	 * OpenOffice(Calc)の場合は、シートを削除する。
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexStart 開始行番号(1始まり)
	 * @param rowIndexEnd 終了行番号(1始まり)
	 * @param pargeName シート名
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#pargeSheet(int, int, int, java.lang.String)
	 */
	@Override
	public void pargeSheet(int sheetIndex, int rowIndexStart, int rowIndexEnd, String pargeName) throws IOException {
		// this.removeRowRange(sheetIndex, rowIndexStart, rowIndexEnd);
		// this.setSheetName(sheetIndex, pargeName);
		this.removeSheet(sheetIndex);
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
		try {
			XSpreadsheets sheets = this.m_Document.getSheets();
			sheets.removeByName(this.convertSheetIndexToName(sheetIndex));
		} catch (java.lang.Exception e) {
			throw new IOException(e);
		}
	}

	/**
	 * 指定シート・行範囲を削除
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexStart 開始行番号(1始まり)
	 * @param rowIndexEnd 終了行番号(1始まり)
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#removeRowRange(int, int, int)
	 */
	@Override
	public void removeRowRange(int sheetIndex, int rowIndexStart, int rowIndexEnd) throws IOException {
		// TODO 未実装・指定シート・行範囲を削除
		// ↓Excel版
		// rowIndexStart--;
		// rowIndexEnd--;
		// HSSFSheet sheet = this.m_Workbook.getSheetAt(sheetIndex);
		// for (int i = rowIndexStart; i < rowIndexEnd; i++) {
		// HSSFRow row = sheet.getRow(i);
		// if (i == 358) {
		// i++;
		// i--;
		// }
		// if (row != null) {
		// sheet.removeRow(row);
		// }
		// }
		throw new IOException("OpenOffice未実装");
	}

	/**
	 * 指定シート・行範囲をグループ化
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param isOpened 展開表示フラグ
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#groupRowRange(int, int, int, java.lang.Boolean)
	 */
	@Override
	public void groupRowRange(int sheetIndex, int rowIndexFrom, int rowIndexTo, Boolean isOpened) throws IOException {
		// TODO 未実装・指定シート・行範囲をグループ化
		// ↓Excel版
		// rowIndexFrom--;
		// rowIndexTo--;
		// HSSFSheet sheet = this.m_Workbook.getSheetAt(sheetIndex);
		// sheet.groupRow(rowIndexFrom, rowIndexTo);
		// sheet.setRowGroupCollapsed(rowIndexFrom, !(isOpened));
		throw new IOException("OpenOffice未実装");
	}

	/**
	 * 指定シートの名称を設定
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param name シート名
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#setSheetName(int, java.lang.String)
	 */
	@Override
	public void setSheetName(int sheetIndex, String name) throws IOException {
		XSpreadsheets sheets = this.m_Document.getSheets();
		String sourceSheetName = this.convertSheetIndexToName(sheetIndex);
		try {
			sheets.copyByName(sourceSheetName, name, (short) (sheetIndex + 1));
		} catch (RuntimeException e) {

		}
		this.removeSheet(sheetIndex);
	}

	/**
	 * 指定シート番号のシートオブジェクトを取得する
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @return シートオブジェクト
	 * @throws IOException
	 */
	private XSpreadsheet getSheet(int sheetIndex) throws IOException {
		try {
			XSpreadsheets sheets = this.m_Document.getSheets();
			XIndexAccess indexSheets = (XIndexAccess) UnoRuntime.queryInterface(XIndexAccess.class, sheets);
			return (XSpreadsheet) UnoRuntime.queryInterface(XSpreadsheet.class, indexSheets.getByIndex(sheetIndex));
		} catch (java.lang.Exception e) {
			throw new IOException(e);
		}
	}

	/**
	 * 指定シート番号・セル位置のセルオブジェクトを取得する
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colIndex 列番号(1始まり)
	 * @return セルオブジェクト
	 * @throws IndexOutOfBoundsException
	 * @throws IOException
	 */
	private XCell getCell(int sheetIndex, int rowIndex, int colIndex) throws IndexOutOfBoundsException, IOException {
		String cellName = this.ConvertColIndexToName(colIndex) + String.valueOf(rowIndex);
		XSpreadsheet sheet = this.getSheet(sheetIndex);
		XCellRange cellRange = sheet.getCellRangeByName(cellName);
		XSheetCellRange sheetCellRange = (XSheetCellRange) UnoRuntime.queryInterface(XSheetCellRange.class, cellRange);
		XSheetCellCursor sheetCellCursor = sheet.createCursorByRange(sheetCellRange);
		XCellCursor cursor = (XCellCursor) UnoRuntime.queryInterface(XCellCursor.class, sheetCellCursor);
		return cursor.getCellByPosition(0, 0);
	}

	/**
	 * 指定シート番号のシート名を取得する
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @return シート名
	 */
	private String convertSheetIndexToName(int sheetIndex) {
		return this.m_Document.getSheets().getElementNames()[sheetIndex];
	}

	/**
	 * 指定シート・セル範囲を結合
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndexFrom 開始行番号(1始まり)
	 * @param colIndexFrom 開始列番号(1始まり)
	 * @param rowIndexTo 終了行番号(1始まり)
	 * @param colIndexTo 終了列番号(1始まり)
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#joinCellRange(int, int, int, int, int)
	 */
	@Override
	public void joinCellRange(int sheetIndex, int rowIndexFrom, int colIndexFrom, int rowIndexTo, int colIndexTo) throws IOException {
		// TODO 未実装・セル範囲結合
		// ↓Excel版
		// rowIndexFrom--;
		// colIndexFrom--;
		// rowIndexTo--;
		// colIndexTo--;
		// CellRangeAddress region = new CellRangeAddress(rowIndexFrom, rowIndexTo, colIndexFrom, colIndexTo);
		// this.m_Workbook.getSheetAt(sheetIndex).addMergedRegion(region);
		throw new IOException("OpenOffice未実装");
	}

	/**
	 * fromRowIndexをコピー元とし、toRowIndexまで行を複製挿入する。<br>
	 * 値も複製するので、データの上書きに注意すること。<br>
	 * fromRowIndex≧toRowIndexの場合、何も行わない。
	 * 
	 * @param sheetIndex シート番号(0始まり)
	 * @param fromRowIndex コピー元行番号(1始まり)
	 * @param toRowIndex 終了行番号(1始まり)
	 * @throws IOException
	 * @see jp.co.toho.reportStrategy.IReportStrategy#cloneRows(int, int, int)
	 */
	@Override
	public void cloneRows(int sheetIndex, int fromRowIndex, int toRowIndex) throws IOException {
		if (fromRowIndex >= toRowIndex) {
			return;
		}
		XSpreadsheet sheet = this.getSheet(sheetIndex);
		XCellRange xcellrange = (XCellRange) UnoRuntime.queryInterface(XCellRange.class, sheet);
		XColumnRowRange xcolumnrowrange = (XColumnRowRange) UnoRuntime.queryInterface(XColumnRowRange.class, xcellrange);
		XTableRows xTableRows = xcolumnrowrange.getRows();
		// 行挿入
		xTableRows.insertByIndex(fromRowIndex, toRowIndex - fromRowIndex);
		// TODO 未実装・値も複製＆セル結合を複製
		// ・罫線＆書式は複製されるが結合情報は複製されないので、元列の結合情報を取得して、挿入列に適用しなければならない
		throw new IOException("OpenOffice未実装");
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
		if (fromRowIndex >= toRowIndex) {
			return;
		}
		if (toRowIndex >= destRowIndex) {
			return;
		}
		// TODO 未実装・cloneRows(int sheetIndex, int fromRowIndex, int toRowIndex, int destRowIndex)
		throw new IOException("OpenOffice未実装");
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
		// TODO 改ページを設定
		throw new IOException("OpenOffice未実装");

	}

}
