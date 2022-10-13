package jp.co.aspit.report.output;

import jp.co.aspit.report.exception.SvfException;
import jp.co.aspit.report.logging.SvfLogging;
import jp.co.aspit.report.utility.SvfConst;
import jp.co.aspit.report.utility.SvfPropertiesLoader;

/**
 * 帳票出力処理のサンプル処理クラス
 * 
 * @author Suzuki
 * @version Rev 22.10.13 V2A9-81 請求システム開発支援（s-1115） 吉村
 */
public class CreateReport{
	
	/**
	 * メイン処理。
	 *
	 * @param args バッチ処理呼び出し引数の配列
	 * 
	 */
	public static void main(String[] args){
		
		//-----------------------------------
		// プロパティ読込みオブジェクトの初期化
		//-----------------------------------
		try
		{
			SvfPropertiesLoader.initialize();
		}
		catch (Exception e)
		{
			e.printStackTrace();
			System.exit(SvfConst.RETURN_FAIL_INITIAL_PROPERTIES);
			return;
		}
		
		//-----------------------------------
		// ログ機能初期化
		//-----------------------------------
		try
		{
			SvfLogging.initialize(args[0], args[1]);
		}
		catch (Exception e)
		{
			e.printStackTrace();
			System.exit(SvfConst.RETURN_FAIL_INITIAL_LOG);
			return;
		}
		
		SvfLogging.eventlog("-------処理開始-------");
		
		//-----------------------------------
		// 引数格納インスタンス生成
		//-----------------------------------
		SvfArguments baseArgs = null;
		try
		{	
			baseArgs = new SvfArguments(args);	
		}
		catch (SvfException e)
		{	
			// エラーログ出力
			SvfLogging.eventlog("-------異常終了--------" + System.getProperty("line.separator"));
			SvfLogging.errorlog(e.getLogString());
			e.printStackTrace();
			System.exit(SvfConst.RETURN_INVALID_ARGS);
			return;
		}
		
		//-----------------------------------
		// 帳票作成処理
		//-----------------------------------
		WrappedSvfrClient svf = null;
		try
		{	
			// 帳票生成オブジェクトのインスタンス生成
			svf = new WrappedSvfrClient(SvfPropertiesLoader.getReportServerHost(), SvfPropertiesLoader.getReportServerPort());
			
			// 設定初期化
			svf.initialize(baseArgs);
			
			int count = baseArgs.getListCount();
			for (int index = 0; index < count; index++) {
				// 帳票レイアウトの設定
				svf.setLayoutForm(baseArgs, index);
				
				// 共通書式項目の設定
				svf.setCommonFormat(baseArgs);
				
				// 出力形式の設定
				svf.setOutputFormat(baseArgs);
				
				// 改行項目の設定
				svf.setBreakItem(baseArgs, index);
				
				// 項目の直接操作
				svf.setFieldValue(baseArgs, index);
				
				// SQLクエリの設定
				svf.setSqlQuery(baseArgs, index);
			}
			
			// PDFファイル生成
			svf.createPDFFile(baseArgs);
		}
		catch (SvfException e)
		{
			// エラーログ出力
			SvfLogging.eventlog("-------異常終了--------" + System.getProperty("line.separator"));
			SvfLogging.errorlog(e.getLogString());
			e.printStackTrace();
			System.exit(SvfConst.RETURN_FAIL_CREATE_REPORT);
			return;
		}
		finally
		{		
			// 帳票サーバーへの接続終了
			if (svf != null) {
				svf.close();
			}
		}
		
		//-----------------------------------
		// 処理正常終了
		//-----------------------------------
		SvfLogging.eventlog("-------正常終了--------" + System.getProperty("line.separator"));
		
		System.exit(SvfConst.RETURN_SUCCESS);
		
		
	}
}
