package jp.co.aspit.report.output;

import java.io.IOException;
import java.util.Map.Entry;

import jp.co.aspit.report.exception.SvfException;
import jp.co.aspit.report.logging.SvfLogging;
import jp.co.aspit.report.utility.SvfConst;
import jp.co.aspit.report.utility.SvfPropertiesLoader;
import jp.co.fit.vfreport.SvfrClient;

/**
 * レポート出力処理実装クラスSvrfClientのラッパークラス。
 *
 * @author R.Suzuki
 * @version Rev 22.10.13 V2A9-81 請求システム開発支援（s-1115） 吉村
 */
public class WrappedSvfrClient{
	
	/** レポート出力処理クラス */
	private SvfrClient svfr = null;
	
	/**
	 * コンストラクタ
	 * 
	 * @param host ホスト名(IPアドレス)
	 * @param port ポート番号
	 * 
	 * @throws SvfException 
	 */
	public WrappedSvfrClient(String host,String port) throws SvfException {
		
		SvfLogging.eventlog("帳票作成クラスのインスタンス生成開始");
		
		try
		{
			svfr = new SvfrClient(host, Integer.parseInt(port));
		}
		catch (Exception e)
		{
			throw new SvfException(e);
		}
	}

	/**
	 * インスタンスの初期化を行う
	 * 
	 * @param args 
	 * 
	 * @throws SvfException 
	 */
	public void initialize(SvfArguments args) throws SvfException {
		
		SvfLogging.eventlog("インスタンスの初期化開始");
		
		int result = 0;
		
		// ◇◆ ライブラリ初期化 ◆◇
		try
		{
			// ライブラリの初期化
			result = svfr.VrInit();
			
			// 出力先プリンタの設定
			if (result == 0)
			{
				result = svfr.VrSetPrinter("", "PDF");
			}
			
			// 出力PDFファイル名指定
			if (result == 0)
			{
				result = svfr.VrSetSpoolFileName2(SvfPropertiesLoader.getReportFolder() + args.getOutputPDFFileName());
			}
			
			// エラー時例外スロー
			if (result < 0)
			{
				throw new SvfException(result);
			}
			
		}
		catch (Exception e)
		{
			throw new SvfException(e);
		}
		
	}
	
	/**
	 * 帳票レイアウトの設定を行う
	 * 
	 * @param args 　　
	 * @param index
	 * 
	 * @throws SvfException 
	 */
	public void setLayoutForm(SvfArguments args, int index) throws SvfException {
		
		int result = 0;
		try
		{
			// 帳票レイアウトファイルパスの設定
			if (result == 0)
			{
				result = svfr.VrSetForm(SvfPropertiesLoader.getReportServerLayoutFolder() + args.getFormFileName(index), 4);
			}
			
			// エラー時例外スロー
			if (result < 0)
			{
				throw new SvfException(result);
			}
			
		}
		catch (Exception e)
		{
			throw new SvfException(e);
		}
		
	}
	
	/**
	 * 共通出力形式の設定を行う
	 * 
	 * @param args 　　
	 * 
	 * @throws SvfException 
	 */
	public void setCommonFormat(SvfArguments args) throws SvfException {
		
		
		
	}
	
	/**
	 * 出力形式の設定を行う
	 * 
	 * @param args 　　
	 * 
	 * @throws SvfException 
	 */
	public void setOutputFormat(SvfArguments args) throws SvfException {
		
		SvfLogging.eventlog("出力形式の設定開始");
		
		int result = 0;
		
		// 生成日時を作成
		StringBuilder sb = new StringBuilder();
		switch (args.getPageDate()) {
			case SvfArguments.cARG_FORMAT_DATE_YYYYMMDD:
				sb.append(SvfConst.DATA_FORMAT_YYYYMMDD.format(args.getPageOutputDateTime()));
				break;
			case SvfArguments.cARG_FORMAT_DATE_YYMMDD:
				sb.append(SvfConst.DATA_FORMAT_YYMMDD.format(args.getPageOutputDateTime()));
				break;
			case SvfArguments.cARG_FORMAT_DATE_YYYY_MM_DD:
				sb.append(SvfConst.DATA_FORMAT_YYYY_MM_DD.format(args.getPageOutputDateTime()));
				break;
			case SvfArguments.cARG_FORMAT_DATE_YY_MM_DD:
				sb.append(SvfConst.DATA_FORMAT_YY_MM_DD.format(args.getPageOutputDateTime()));
				break;
			default:
				break;
		}
		switch (args.getPageTime()) {
			case SvfArguments.cARG_FORMAT_TIME_24_HHMM:
				sb.append(" ");
				sb.append(SvfConst.DATA_FORMAT_24HHMM.format(args.getPageOutputDateTime()));
				break;
			case SvfArguments.cARG_FORMAT_TIME_AMPM_HHMM:
				sb.append(" ");
				sb.append(SvfConst.DATA_FORMAT_AMPM_HHMM.format(args.getPageOutputDateTime()));
				break;
			default:
				break;
		}
		
		// 生成日時をセット
		try {
			result = svfr.VrsOut("OutPtDateTime", sb.toString());
			if (result != 0)
			{
				throw new SvfException(result);
			}
		} catch (IOException e) {
			throw new SvfException(e);
		}
		
		// ページ数形式をセット
		try {
			result = svfr.VrsOut("PagNo", Integer.toString(args.getPageFormat()));
			if (result != 0)
			{
				throw new SvfException(result);
			}
		} catch (IOException e) {
			throw new SvfException(e);
		}
		
	}
	
	/**
	 * 改行項目の設定を行う
	 * 
	 * @param args 　　
	 * @param index 
	 * 
	 * @throws SvfException 
	 */
	public void setBreakItem(SvfArguments args, int index) throws SvfException {
		
		SvfLogging.eventlog("改行項目の設定開始");
		
		int result = 0;
		
		// 設定項目がない場合、処理を抜ける
		if (args.getLstItemBreak(index).size() == 0)
		{
			return;
		}
		
		// 指定項目を改行設定する
		try {
			for (String item : args.getLstItemBreak(index))
			{
				if ("".equals(item.trim()) == false)
				{
					result = svfr.VrAttribute("", item.trim() + ".FF = 1");
					if (result != 0)
					{
						throw new SvfException(result);
					}
				}
			}
		} catch (IOException e) {
			throw new SvfException(e);
		}
		
	}
	
	/**
	 * 印字フィールドへ値の設定を行う
	 * 
	 * @param args 
	 * @param index 
	 * 
	 * @throws SvfException 
	 */
	public void setFieldValue(SvfArguments args, int index) throws SvfException {
		
		SvfLogging.eventlog("印字フィールドへ値の設定開始");
		
		int result = 0;
		
		// 設定項目がない場合、処理を抜ける
		if (args.getMapItemAssign(index).size() == 0)
		{
			return;
		}
		
		// 指定項目に値をセットする
		try {
			for (Entry<String, String> e : args.getMapItemAssign(index).entrySet())
			{
				if ("".equals(e.getKey().trim()) == false)
				{
					result = svfr.VrsOut(e.getKey().trim(), e.getValue().trim());
					if (result != 0)
					{
						throw new SvfException(result);
					}
				}
			}
		} catch (IOException e) {
			throw new SvfException(e);
		}
		
	}
	
	/**
	 * SQLクエリの設定を行う
	 * 
	 * @param args
	 * @param index 
	 * 
	 * @throws SvfException 
	 */
	public void setSqlQuery(SvfArguments args, int index) throws SvfException {
		
		int result = 0;

		try
		{	
			// DB接続設定
			StringBuffer sb = new StringBuffer();
			sb.append("$KIND=");
			sb.append(SvfPropertiesLoader.getDbKind());
			sb.append(";UID=");
			sb.append(SvfPropertiesLoader.getDbUser());
			sb.append(";PWD=");
			sb.append(SvfPropertiesLoader.getDbPass());
			sb.append(";HOST=");
			sb.append(SvfPropertiesLoader.getDbServerHost());
			sb.append(";PORT=");
			sb.append(SvfPropertiesLoader.getDbServerPort());
			sb.append(";DATABASE=");
			sb.append(SvfPropertiesLoader.getDbName());
			
			// DB接続・SQLセット
			result = svfr.VrSetQuery(sb.toString(), args.getSql(index), 1);
			
			// SQL実行
			if (result == 0)
			{
				result = svfr.VrReport();
			}
			
			// エラー時例外スロー
			if (result < 0)
			{
				throw new SvfException(result);
			}
		}
		catch (IOException e)
		{
			throw new SvfException(e);
		}		
	}
	
	/**
	 * PDFファイルの作成を行う
	 * 
	 * @param args 
	 * 
	 * @throws SvfException 
	 */
	public void createPDFFile(SvfArguments args) throws SvfException {
		
		SvfLogging.eventlog("PDFファイル作成開始");
		
		int result = 0;

		try
		{	
			// PDF出力・処理終了
			if (result == 0)
			{
				result = svfr.VrQuit();
			}
			
			// エラー時例外スロー
			if (result < 0)
			{
				throw new SvfException(result);
			}
		}
		catch (IOException e)
		{
			throw new SvfException(e);
		}		
	}
	
	/**
	 * オブジェクトのクローズ処理を行う
	 */
	public void close(){
		
		SvfLogging.eventlog("クローズ処理開始");
		
		if (svfr != null)
		{
			svfr.close();
		}
	}
	
}



