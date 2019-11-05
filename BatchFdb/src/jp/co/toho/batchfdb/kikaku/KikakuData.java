package jp.co.toho.batchfdb.kikaku;

import java.util.ArrayList;
import java.util.List;

/**
* バッチ処理のデータ。
*
* @author m.iiduka
*/
public class KikakuData {
	/** FDB商品項目（全て文字列表現） */
	private List<String> dataAll = new ArrayList<String>();

	/** FDBITF項目（全て文字列表現） */
	private List<String> dataItf = new ArrayList<String>();
	
	/** FDB画像（画像ファイル） */
	private byte[] dataImage;
	
	/** FDB画像（画像区分） */
	private String dataImageKubun;
	
	/** ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄ名称 */
	private String fileTemplate;

	/**
	 * @return the dataAll
	 */
	public List<String> getDataAll() {
		return dataAll;
	}
	/**
	 * @param dataAll the dataAll to set
	 */
	public void setDataAll(List<String> dataAll) {
		this.dataAll = dataAll;
	}
	
	/**
	 * @return the dataItf
	 */
	public List<String> getDataItf() {
		return dataItf;
	}
	/**
	 * @param dataItf the dataItf to set
	 */
	public void setDataItf(List<String> dataItf) {
		this.dataItf = dataItf;
	}
	
	/**
	 * @return the dataImage
	 */
	public byte[] getDataImage() {
		return dataImage;
	}
	/**
	 * @param dataImage the dataImage to set
	 */
	public void setDataImage(byte[] dataImage) {
		this.dataImage = dataImage;
	}
	
	/**
	 * @return the dataImageKubun
	 */
	public String getDataImageKubun() {
		return dataImageKubun;
	}
	/**
	 * @param dataImageKubun the dataImageKubun to set
	 */
	public void setDataImageKubun(String dataImageKubun) {
		this.dataImageKubun = dataImageKubun;
	}
	
	/**
	 * @return the fileTemplate
	 */
	public String getFileTemplate() {
		return fileTemplate;
	}
	/**
	 * @param fileTemplate the fileTemplate to set
	 */
	public void setFileTemplate(String fileTemplate) {
		this.fileTemplate = fileTemplate;
	}
	
}
