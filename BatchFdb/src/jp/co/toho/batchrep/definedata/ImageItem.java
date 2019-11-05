package jp.co.toho.batchrep.definedata;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

import jp.co.toho.BaseLogging;
import jp.co.toho.reportStrategy.IReportStrategy;

/**
 * 項目定義ファイル（XML）内の1項目分の定義情報。<br>
 * "item"タグのデータを保持する。 type="image"用
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
class ImageItem extends Item {
	/** 行数 */
	private int rowCount;
	/** 列数 */
	private int colCount;
	/** 位置微調整用パラメタ（0～1023） */
	private int dx1;
	/** 位置微調整用パラメタ（0～255） */
	private int dy1;
	/** 位置微調整用パラメタ（0～1023） */
	private int dx2;
	/** 位置微調整用パラメタ（0～255） */
	private int dy2;
	/** 画像ファイル配置URL */
	private String baseUrl;
	/** 画像ファイル格納フォルダ */
	private String baseDir;

	/**
	 * コンストラクタ。
	 * 
	 * @param name 項目名
	 * @param rowIndex 行INDEX
	 * @param colIndex 列INDEX
	 * @param rowCount 行数
	 * @param colCount 列数
	 * @param imageOffsetDx1 位置微調整用パラメタ（0～1023）
	 * @param imageOffsetDy1 位置微調整用パラメタ（0～255）
	 * @param imageOffsetDx2 位置微調整用パラメタ（0～1023）
	 * @param imageOffsetDy2 位置微調整用パラメタ（0～255）
	 * @param imageBaseUrl 画像ファイル配置URL
	 * @param imageBaseDir 画像ファイル基本パス
	 */
	public ImageItem(String name, int rowIndex, int colIndex, int rowCount, int colCount, int imageOffsetDx1, int imageOffsetDy1, int imageOffsetDx2,
			int imageOffsetDy2, String imageBaseUrl, String imageBaseDir) {
		super(name, rowIndex, colIndex);
		this.rowCount = rowCount;
		this.colCount = colCount;
		this.dx1 = imageOffsetDx1;
		this.dy1 = imageOffsetDy1;
		this.dx2 = imageOffsetDx2;
		this.dy2 = imageOffsetDy2;
		this.baseUrl = imageBaseUrl;
		this.baseDir = imageBaseDir;
	}

	/**
	 * 指定シート・セルに値をセット。
	 * 
	 * @param delegateReportStrategy IReportStrategyインスタンスの委譲
	 * @param sheetIndex シート番号(0始まり)
	 * @param rowIndex 行番号(1始まり)
	 * @param colName 列名
	 * @param value 設定値
	 * @throws IOException
	 * @see jp.co.toho.batchrep.definedata.Item#setCellValue(jp.co.toho.reportStrategy.IReportStrategy, int, int,
	 *      int, java.lang.String)
	 */
	@Override
	public void setCellValue(IReportStrategy delegateReportStrategy, int sheetIndex, int rowIndex, int colIndex, String value) throws IOException {
		if (value != null && !"".equals(value)) {
			byte[] image = loadImage(value);
			// if (image == null) image = loadImage("noimage.jpg");
			if (image != null) {
				int rowIndexTo = rowIndex + this.rowCount - 1;
				int colIndexTo = colIndex + this.colCount - 1;
				delegateReportStrategy.setCellRangePicture(sheetIndex, rowIndex, colIndex, rowIndexTo, colIndexTo, image, this.dx1, this.dy1,
						this.dx2, this.dy2);
			}
		}
	}

	/**
	 * 指定パスから画像データをロードする。
	 * 
	 * @param path 画像ファイルパス
	 * @return 画像データ
	 * @throws IOException
	 */
	private byte[] loadImage(String path) throws IOException {
		InputStream inputStream = null;
		try {
			if (this.baseUrl != null && this.baseUrl.length() > 0) {
				URL url = new URL(this.baseUrl + path);
				try {
					inputStream = url.openStream();
				} catch (IOException e) {
					BaseLogging.eventlog("画像ファイルが見つかりません：%1$s", url.toString());
					return null;
				}
				BaseLogging.eventlog("画像ファイルをロードします：%1$s", url.toString());
			} else {
				File file;
				if (this.baseDir != null) {
					file = new File(this.baseDir, path);
				} else {
					file = new File(path);
				}
				if (!file.isFile()) {
					BaseLogging.eventlog("画像ファイルが見つかりません：%1$s", file.getAbsolutePath());
					return null;
				}
				BaseLogging.eventlog("画像ファイルをロードします：%1$s", file.getAbsolutePath());
				inputStream = new FileInputStream(file);
			}
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			int ch;
			while ((ch = inputStream.read()) != -1) {
				outputStream.write(ch);
			}
			return outputStream.toByteArray();
		} finally {
			if (inputStream != null) {
				inputStream.close();
			}
		}
	}

	/**
	 * 行数を取得します。
	 * 
	 * @return 行数
	 */
	public int getRowCount() {
		return rowCount;
	}

	/**
	 * 行数を設定します。
	 * 
	 * @param rowCount 行数
	 */
	public void setRowCount(int rowCount) {
		this.rowCount = rowCount;
	}

	/**
	 * 列数を取得します。
	 * 
	 * @return 列数
	 */
	public int getColCount() {
		return colCount;
	}

	/**
	 * 列数を設定します。
	 * 
	 * @param colCount 列数
	 */
	public void setColCount(int colCount) {
		this.colCount = colCount;
	}

	/**
	 * 画像ファイル基本パスを取得します。
	 * 
	 * @return 画像ファイル基本パス
	 */
	public String getImageBasePath() {
		return baseDir;
	}

	/**
	 * 画像ファイル基本パスを設定します。
	 * 
	 * @param imageBasePath 画像ファイル基本パス
	 */
	public void setImageBasePath(String imageBasePath) {
		this.baseDir = imageBasePath;
	}

	/*
	 * (非 Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("ImageItem [getName()=");
		builder.append(getName());
		builder.append(", rowIndex=");
		builder.append(getRowIndex());
		builder.append(", colIndex=");
		builder.append(getColIndex());
		builder.append(", rowCount=");
		builder.append(rowCount);
		builder.append(", colCount=");
		builder.append(colCount);
		builder.append(", imageBasePath=");
		builder.append(baseDir);
		builder.append("]");
		return builder.toString();
	}

}
