package jp.co.toho.batchrep;

/**
 * [MNT_帳票ﾌｧｲﾙﾃﾝﾌﾟﾚｰﾄ]のデータクラス。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
public class MstTemplateData {
	/** [ﾃﾝﾌﾟﾚｰﾄID] */
	private int templateId;
	/** [ﾌｧｲﾙ区分] */
	private int fileKbn;
	/** [企業区分] */
	private int kigyoKbn;
	/** [企業CD] */
	private int kigyoCd;
	/** [ﾃﾝﾌﾟﾚｰﾄ名称] */
	private String templateNm;
	/** [帳票種別] */
	private int reportType;
	/** [ﾃﾝﾌﾟﾚｰﾄﾌｧｲﾙ] */
	private String templateFileNm;
	/** [項目定義ﾌｧｲﾙ] */
	private String defineFileNm;
	/** [ﾌﾟﾛｸﾞﾗﾑ種別] */
	private int programType;
	/** [ﾌﾟﾛｸﾞﾗﾑ定義] */
	private String program;
	/** [ﾕｰｻﾞID] */
	private String userId;
	/** [更新日付] */
	private String updateDateString;

	/**
	 * [ﾃﾝﾌﾟﾚｰﾄID]を取得します。
	 * 
	 * @return [ﾃﾝﾌﾟﾚｰﾄID]
	 */
	public int getTemplateId() {
		return templateId;
	}

	/**
	 * [ﾃﾝﾌﾟﾚｰﾄID]を設定します。
	 * 
	 * @param templateId [ﾃﾝﾌﾟﾚｰﾄID]
	 */
	public void setTemplateId(int templateId) {
		this.templateId = templateId;
	}

	/**
	 * [ﾌｧｲﾙ区分]を取得します。
	 * 
	 * @return [ﾌｧｲﾙ区分]
	 */
	public int getFileKbn() {
		return fileKbn;
	}

	/**
	 * [ﾌｧｲﾙ区分]を設定します。
	 * 
	 * @param fileKbn [ﾌｧｲﾙ区分]
	 */
	public void setFileKbn(int fileKbn) {
		this.fileKbn = fileKbn;
	}

	/**
	 * [企業区分]を取得します。
	 * 
	 * @return [企業区分]
	 */
	public int getKigyoKbn() {
		return kigyoKbn;
	}

	/**
	 * [企業区分]を設定します。
	 * 
	 * @param kigyoKbn [企業区分]
	 */
	public void setKigyoKbn(int kigyoKbn) {
		this.kigyoKbn = kigyoKbn;
	}

	/**
	 * [企業CD]を取得します。
	 * 
	 * @return [企業CD]
	 */
	public int getKigyoCd() {
		return kigyoCd;
	}

	/**
	 * [企業CD]を設定します。
	 * 
	 * @param kigyoCd [企業CD]
	 */
	public void setKigyoCd(int kigyoCd) {
		this.kigyoCd = kigyoCd;
	}

	/**
	 * [ﾃﾝﾌﾟﾚｰﾄ名称]を取得します。
	 * 
	 * @return [ﾃﾝﾌﾟﾚｰﾄ名称]
	 */
	public String getTemplateNm() {
		return templateNm;
	}

	/**
	 * [ﾃﾝﾌﾟﾚｰﾄ名称]を設定します。
	 * 
	 * @param templateNm [ﾃﾝﾌﾟﾚｰﾄ名称]
	 */
	public void setTemplateNm(String templateNm) {
		this.templateNm = templateNm;
	}

	/**
	 * [帳票種別]を取得します。
	 * 
	 * @return [帳票種別]
	 */
	public int getReportType() {
		return reportType;
	}

	/**
	 * [帳票種別]を設定します。
	 * 
	 * @param reportType [帳票種別]
	 */
	public void setReportType(int reportType) {
		this.reportType = reportType;
	}

	/**
	 * [ﾃﾝﾌﾟﾚｰﾄﾌｧｲﾙ]を取得します。
	 * 
	 * @return [ﾃﾝﾌﾟﾚｰﾄﾌｧｲﾙ]
	 */
	public String getTemplateFileNm() {
		return templateFileNm;
	}

	/**
	 * [ﾃﾝﾌﾟﾚｰﾄﾌｧｲﾙ]を設定します。
	 * 
	 * @param templateFileNm [ﾃﾝﾌﾟﾚｰﾄﾌｧｲﾙ]
	 */
	public void setTemplateFileNm(String templateFileNm) {
		this.templateFileNm = templateFileNm;
	}

	/**
	 * [項目定義ﾌｧｲﾙ]を取得します。
	 * 
	 * @return [項目定義ﾌｧｲﾙ]
	 */
	public String getDefineFileNm() {
		return defineFileNm;
	}

	/**
	 * [項目定義ﾌｧｲﾙ]を設定します。
	 * 
	 * @param defineFileNm [項目定義ﾌｧｲﾙ]
	 */
	public void setDefineFileNm(String defineFileNm) {
		this.defineFileNm = defineFileNm;
	}

	/**
	 * [ﾌﾟﾛｸﾞﾗﾑ種別]を取得します。
	 * 
	 * @return [ﾌﾟﾛｸﾞﾗﾑ種別]
	 */
	public int getProgramType() {
		return programType;
	}

	/**
	 * [ﾌﾟﾛｸﾞﾗﾑ種別]を設定します。
	 * 
	 * @param programType [ﾌﾟﾛｸﾞﾗﾑ種別]
	 */
	public void setProgramType(int programType) {
		this.programType = programType;
	}

	/**
	 * [ﾌﾟﾛｸﾞﾗﾑ定義]を取得します。
	 * 
	 * @return [ﾌﾟﾛｸﾞﾗﾑ定義]
	 */
	public String getProgram() {
		return program;
	}

	/**
	 * [ﾌﾟﾛｸﾞﾗﾑ定義]を設定します。
	 * 
	 * @param program [ﾌﾟﾛｸﾞﾗﾑ定義]
	 */
	public void setProgram(String program) {
		this.program = program;
	}

	/**
	 * [ﾕｰｻﾞID]を取得します。
	 * 
	 * @return [ﾕｰｻﾞID]
	 */
	public String getUserId() {
		return userId;
	}

	/**
	 * [ﾕｰｻﾞID]を設定します。
	 * 
	 * @param userId [ﾕｰｻﾞID]
	 */
	public void setUserId(String userId) {
		this.userId = userId;
	}

	/**
	 * [更新日付]を取得します。
	 * 
	 * @return [更新日付]
	 */
	public String getUpdateDateString() {
		return updateDateString;
	}

	/**
	 * [更新日付]を設定します。
	 * 
	 * @param updateDateString [更新日付]
	 */
	public void setUpdateDateString(String updateDateString) {
		this.updateDateString = updateDateString;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("MstTemplateData [defineFilePath=");
		builder.append(defineFileNm);
		builder.append(", fileKbn=");
		builder.append(fileKbn);
		builder.append(", kigyoCd=");
		builder.append(kigyoCd);
		builder.append(", kigyoKbn=");
		builder.append(kigyoKbn);
		builder.append(", program=");
		builder.append(program);
		builder.append(", programType=");
		builder.append(programType);
		builder.append(", reportType=");
		builder.append(reportType);
		builder.append(", templateFileNm=");
		builder.append(templateFileNm);
		builder.append(", templateId=");
		builder.append(templateId);
		builder.append(", templateNm=");
		builder.append(templateNm);
		builder.append(", updateDateString=");
		builder.append(updateDateString);
		builder.append(", userId=");
		builder.append(userId);
		builder.append("]");
		return builder.toString();
	}
}
