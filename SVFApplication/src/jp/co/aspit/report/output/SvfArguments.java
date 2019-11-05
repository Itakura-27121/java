package jp.co.aspit.report.output;

import java.text.DateFormat;
import java.text.MessageFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import jp.co.aspit.report.exception.SvfException;
import jp.co.aspit.report.logging.SvfLogging;

/**
 * バッチ処理の引数オブジェクト。
 *
 * @author R.Suzuki
 */
public class SvfArguments {
	
	/** リスト項目 -- 区切り文字 */
	private final static String cARG_SEPARATOR = ":";
	/** リスト項目 -- 代入文字 */
	private final static String cARG_ASSIGN = ";";
	/** 出力形式(ページ数) -- 出力無し */
	public final static int cARG_FORMAT_PAGE_NONE = 0;
	/** 出力形式(ページ数) -- n */
	public final static int cARG_FORMAT_PAGE_N = 1;
	/** 出力形式(ページ数) -- n/m */
	public final static int cARG_FORMAT_PAGE_N_M = 2;
	/** 出力形式(日付) -- 出力無し */
	public final static int cARG_FORMAT_DATE_NONE = 0;
	/** 出力形式(日付) -- 9999/99/99 */
	public final static int cARG_FORMAT_DATE_YYYYMMDD = 1;
	/** 出力形式(日付) -- 99/99/99 */
	public final static int cARG_FORMAT_DATE_YYMMDD = 2;
	/** 出力形式(日付) -- 9999年99月99日 */
	public final static int cARG_FORMAT_DATE_YYYY_MM_DD = 3;
	/** 出力形式(日付) -- 99年99月99日 */
	public final static int cARG_FORMAT_DATE_YY_MM_DD = 4;
	/** 出力形式(時間) -- 出力無し */
	public final static int cARG_FORMAT_TIME_NONE = 0;
	/** 出力形式(時間) -- 99:99 */
	public final static int cARG_FORMAT_TIME_24_HHMM = 1;
	/** 出力形式(時間) -- AM/PM 99:99 */
	public final static int cARG_FORMAT_TIME_AMPM_HHMM = 2;
	
	/** 操作ﾕｰｻﾞID */
	private String userId;
	/** ﾌﾟﾛｸﾞﾗﾑID */
	private String pgId;
	/** 出力PDFファイル名 */
	private String outputPDFFileName;
	/** 帳票レイアウトファイル名(サーバー側パス) */
	private String formFileName;
	/** SQL文字列 */
	private String sql;
	/** 出力形式(ページ数) */
	private int pageFormat;
	/** 出力形式(日付) */
	private int pageDate;
	/** 出力形式(時間) */
	private int pageTime;
	/** 改行項目リスト */
	private List<String> lstItemBreak = new ArrayList<String>();
	/** 代入項目・値マップ */
	private HashMap<String,String> mapItemAssign = new HashMap<String,String>();
	/** 指定出力日時 */
	private Date pageOutputDateTime;
	
	/**
	 * コンストラクタ。
	 *
	 * @param args バッチ処理呼び出し引数の配列
	 * 
	 * @throws IllegalArgumentException 
	 * @throws SvfException 
	 */
	public SvfArguments(String[] args) throws SvfException {
		int i = 0;
		
		SvfLogging.eventlog("引数取得処理開始");
		
		try
		{
			// 操作ﾕｰｻﾞID
			this.userId = args[i];
			// ﾌﾟﾛｸﾞﾗﾑID
			this.pgId = args[++i];
			// 出力PDFファイル名
			this.outputPDFFileName = args[++i];
			// 帳票レイアウトファイル名
			this.formFileName = args[++i];
			// SQL文字列
			this.sql = args[++i];
			// 出力形式(ページ数)
			this.pageFormat = Integer.parseInt(args[++i]);
			// 出力形式(日付)
			this.pageDate = Integer.parseInt(args[++i]);
			// 出力形式(時間)
			this.pageTime = Integer.parseInt(args[++i]);
			// 改行項目リスト
			if ("".equals(args[++i].trim()) == false)
			{
				lstItemBreak = java.util.Arrays.asList(args[i].split(cARG_SEPARATOR));
			}
			// 代入項目・値マップ
			if ("".equals(args[++i].trim()) == false)
			{
				for (String temp : args[i].split(cARG_SEPARATOR))
				{
					mapItemAssign.put(temp.split(cARG_ASSIGN)[0], temp.split(cARG_ASSIGN)[1]);
				}
			}
			// 指定出力日時
			if ("".equals(args[++i].trim()) == false)
			{
				this.pageOutputDateTime = DateFormat.getDateTimeInstance().parse(args[i]);
			}
			else
			{
				this.pageOutputDateTime = Calendar.getInstance().getTime();
			}
		}
		catch (ArrayIndexOutOfBoundsException e)
		{
			// 引数が想定数よりも少ない
			throw new SvfException("Arguments are too short.", e);
		}
		catch (NumberFormatException e)
		{
			// 数値変換エラー
			throw new SvfException(MessageFormat.format("Argument NumberFormatError at Index({0})", i), e);
		}
		catch (ParseException e)
		{
			// その他変換エラー
			throw new SvfException(MessageFormat.format("Argument FormatError at Index({0})", i), e);
		}
		catch (Exception e)
		{
			// エラーログ出力
			SvfLogging.errorlog(e.getMessage());
			throw new SvfException(MessageFormat.format("Argument Error at Index({0})", i), e);
		}
		
		SvfLogging.eventlog("  操作ﾕｰｻﾞID               :" + args[0]);
		SvfLogging.eventlog("  ﾌﾟﾛｸﾞﾗﾑID                :" + args[1]);
		SvfLogging.eventlog("  出力PDFファイル名        :" + args[2]);
		SvfLogging.eventlog("  帳票レイアウトファイル名 :" + args[3]);
		SvfLogging.eventlog("  SQL文字列                :" + args[4]);
		SvfLogging.eventlog("  出力形式(ページ数)       :" + args[5]);
		SvfLogging.eventlog("  出力形式(日付)           :" + args[6]);
		SvfLogging.eventlog("  出力形式(時間)           :" + args[7]);
		SvfLogging.eventlog("  改行項目リスト           :" + args[8]);
		SvfLogging.eventlog("  代入項目・値リスト       :" + args[9]);
		SvfLogging.eventlog("  指定出力日時             :" + args[10]);
	}

	/**
	 * @return 操作ﾕｰｻﾞID
	 */
	public String getUserId() {
		return userId;
	}
	/**
	 * @param userId セットする操作ﾕｰｻﾞID
	 */
	public void setUserId(String userId) {
		this.userId = userId;
	}
	/**
	 * @return ﾌﾟﾛｸﾞﾗﾑID
	 */
	public String getPgId() {
		return pgId;
	}
	/**
	 * @param pgId セットするﾌﾟﾛｸﾞﾗﾑID
	 */
	public void setPgId(String pgId) {
		this.pgId = pgId;
	}
	/**
	 * @return 出力PDFファイル名
	 */
	public String getOutputPDFFileName() {
		return outputPDFFileName;
	}
	/**
	 * @param outputPDFFileName セットする出力PDFファイル名
	 */
	public void setOutputPDFFileName(String outputPDFFileName) {
		this.outputPDFFileName = outputPDFFileName;
	}
	/**
	 * @return 帳票レイアウトファイル名
	 */
	public String getFormFileName() {
		return formFileName;
	}
	/**
	 * @param formFileName セットする帳票レイアウトファイル名
	 */
	public void setFormFileName(String formFileName) {
		this.formFileName = formFileName;
	}
	/**
	 * @return SQL文字列
	 */
	public String getSql() {
		return sql;
	}
	/**
	 * @param sql セットするSQL文字列
	 */
	public void setSql(String sql) {
		this.sql = sql;
	}
	/**
	 * @return 出力形式(ページ数)
	 */
	public int getPageFormat() {
		return pageFormat;
	}
	/**
	 * @param pageFormat セットする出力形式(ページ数)
	 */
	public void setPageFormat(int pageFormat) {
		this.pageFormat = pageFormat;
	}
	/**
	 * @return 出力形式(日付)
	 */
	public int getPageDate() {
		return pageDate;
	}
	/**
	 * @param pageDate セットする出力形式(日付)
	 */
	public void setPageDate(int pageDate) {
		this.pageDate = pageDate;
	}
	/**
	 * @return 出力形式(時間)
	 */
	public int getPageTime() {
		return pageTime;
	}
	/**
	 * @param pageTime セットする出力形式(時間)
	 */
	public void setPageTime(int pageTime) {
		this.pageTime = pageTime;
	}
	/**
	 * @return 改行項目リスト
	 */
	public List<String> getLstItemBreak() {
		return lstItemBreak;
	}
	/**
	 * @param listBreakItem セットする改行項目リスト
	 */
	public void setLstItemBreak(List<String> listBreakItem) {
		this.lstItemBreak = listBreakItem;
	}

	/**
	 * @return 代入項目・値マップ
	 */
	public HashMap<String, String> getMapItemAssign() {
		return mapItemAssign;
	}

	/**
	 * @param mapItemAssign セットする代入項目・値マップ
	 */
	public void setMapItemAssign(HashMap<String, String> mapItemAssign) {
		this.mapItemAssign = mapItemAssign;
	}
	
	/**
	 * @return 指定出力日時
	 */
	public Date getPageOutputDateTime() {
		return pageOutputDateTime;
	}
}

