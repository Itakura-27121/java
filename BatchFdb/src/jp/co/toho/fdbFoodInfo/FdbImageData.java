package jp.co.toho.fdbFoodInfo;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import jp.co.toho.util.UtilityFile;

/**
* FDB画像情報のデータ
*
* @version 10.8.26 新規作成 By 鈴木 
*/
public class FdbImageData {
	
	/** ファイル形式の列挙型 */
	public enum FileType {JPEG, BMP}

	/** 画像区分 */
	private String dataImageKubun;
	/** 画像ファイル */
	private byte[] dataImage;
	/** ファイル形式 */
	private FileType fileType;
	
	/**
	 * @return 画像区分
	 */
	public String getDataImageKubun() {
		return dataImageKubun;
	}
	/**
	 * @param dataImageKubun 画像区分
	 */
	public void setDataImageKubun(String dataImageKubun) {
		this.dataImageKubun = dataImageKubun;
	}
	
	/**
	 * @return 画像ファイル
	 */
	public byte[] getDataImage() {
		return dataImage;
	}
	/**
	 * @param dataImage 画像ファイル
	 */
	public void setDataImage(byte[] dataImage) {
		this.dataImage = dataImage;
	}
	
	/**
	 * @return ファイル形式
	 */
	public FileType getFileType() {
		return fileType;
	}
	/**
	 * @param fileType ファイル形式
	 */
	public void setFileType(FileType fileType) {
		this.fileType = fileType;
	}
	
	/**
	 * コンストラクタ
	 */
	public FdbImageData() {
		this.dataImageKubun = null;
		this.dataImage = null;
		this.fileType = null;
	}
	
	/**
	 * コンストラクタ
	 * @param ImageKbn 画像区分
	 * @param filePath 画像ファイルパス
	 * @throws IOException 
	 */
	public FdbImageData(String ImageKbn, String filePath) throws IOException {
		this.dataImageKubun = ImageKbn;
		// 画像ファイルの拡張子を取得し、ファイル形式を設定
		String suffix = UtilityFile.getSuffix(filePath).toLowerCase();
		if (suffix.equals("jpg") || suffix.equals("jpeg")) {
			this.fileType = FileType.JPEG;
		} else if (suffix.equals("bmp")) {
			this.fileType = FileType.BMP;
		}
		// 画像ファイルを読み込む
		File file = null;
		FileInputStream fis = null;
		try {
			file = new File(filePath);
			fis = new FileInputStream(file);
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			int ch;
			while ((ch = fis.read()) != -1) {
				outputStream.write(ch);
			}
			byte[] byteData = outputStream.toByteArray();
			this.dataImage = byteData;
		} finally {
			if (fis != null) {
				fis.close();
			}
		}
		
		
	}
	
}
