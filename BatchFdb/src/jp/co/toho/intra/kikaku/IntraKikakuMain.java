package jp.co.toho.intra.kikaku;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import jp.co.toho.*;
import jp.co.toho.fdbFoodInfo.FdbData;
import jp.co.toho.fdbFoodInfo.FdbImageData;
import jp.co.toho.fdbFoodInfo.FdbItfData;
import jp.co.toho.fdbFoodInfo.FdbShohinData;
import jp.co.toho.intra.IntraPropertiesLoader;
import jp.co.toho.util.UtilityFile;

/**
 * 規格書作成処理のメインクラス。
 *
 * @version 10.8.26 新規作成 By 鈴木
 */
public class IntraKikakuMain {

	/** 画像区分の配列 */
	private static final String[] arrImageKbn = {
		"G01"
		, "G02"
		, "G03"
		, "G04"
		, "G05"
		, "G06"
		, "G07"
		, "G08"
		//, "G09"
		//, "G10"
		, "G11"
		, "G012"
		, "G013"
		};
	
	/** 画像名称の配列 */
	private static final String[] arrImageName = {
		"外観画像"
		, "棚割画像（正面）"
		, "棚割画像（上面）"
		, "棚割画像（右側面）"
		, "棚割画像（左側面）"
		, "棚割画像（裏面）"
		, "棚割画像（底面）"
		, "高精細画像"
		//, "添付ファイル(製造工程図)"
		//, "添付ファイル(品質管理規格と管理基準)"
		, "ケース外観画像"
		, "調理済み外観画像"
		, "原型バラ画像"
		};
	
	/** 引数格納 */
	private IntraKikakuArguments m_Argument;
	
	/** データアクセスオブジェクト*/
	private IntraKikakuDao m_Dao;
	
	/**
	 * 規格書出力のメイン処理。
	 *
	 * @param args コマンドライン引数
	 */
	public void main(String[] args) {
				
		//-----------------------------------------
		// 初期化処理実行
		//-----------------------------------------
		try {
			// コマンドライン引数をセット
			m_Argument = new IntraKikakuArguments();
			m_Argument.ReadArgument(args);
			
			// 設定ファイルの読込み
			IntraPropertiesLoader.initialize();
			
			// ログ機能初期化
			BaseLogging.inisitalize(m_Argument.getOutputFlg(), IntraPropertiesLoader.getLogFolder(), "kikaku");
			
		} catch (Exception e) {	
			e.printStackTrace();
			System.exit(0);
			return;
		}
		
		//-----------------------------------------
		// メイン処理実行
		//-----------------------------------------
		try {
			BaseLogging.eventlog("◆◆◆処理開始◆◆◆");
			BaseLogging.eventlog("取得引数一覧");
			BaseLogging.eventlog("　ログ出力フラグ   : " + m_Argument.getOutputFlg());
			BaseLogging.eventlog("　SESSIONID        : " + m_Argument.getSessionid());
			BaseLogging.eventlog("　作成日時         : " + m_Argument.getCreateDate());
			BaseLogging.eventlog("　テンプレート区分 : " + m_Argument.getTemplateKbn());
			BaseLogging.eventlog("　テンプレート番号 : " + m_Argument.getTemplateCd());
			BaseLogging.eventlog("　TOHO商品コード   : " + m_Argument.getTohoShohinCd());
			BaseLogging.eventlog("　画像フォルダパス : " + m_Argument.getImageFolderPath());
			BaseLogging.eventlog("　作業フォルダパス : " + m_Argument.getWorkFolderPath());
			BaseLogging.eventlog("　テンプレートパス : " + m_Argument.getTemplateFilePath());
			
			// DB接続
			m_Dao = IntraKikakuDaoFactory.createIntraKikakuDao();
			
			// 作業フォルダが存在しない場合は処理を中断する
			File rptFolder = new File(m_Argument.getWorkFolderPath());
			if (rptFolder.exists() == false) {
				throw new Exception("作業フォルダが存在しません。");
			}
			
			// 処理対象の商品毎に処理を行う
			for (int i = 0; i < m_Argument.getTohoShohinCd().size(); i++) {
				String targetTohoShnCd = m_Argument.getTohoShohinCd().get(i);
				BaseLogging.eventlog("処理対象TOHO商品CD:" + targetTohoShnCd);
				
				// FDB商品情報取得
				FdbData fdbData = new FdbData();
				//   商品情報取得
				fdbData.setShohinDataList(getFdbInfoList(targetTohoShnCd));
				//   ITF情報取得
				fdbData.setItfDataList(getFdbItfInfoList(targetTohoShnCd));
				//   画像情報取得
				fdbData.setImageDataList(getFdbImageInfoList(targetTohoShnCd));
				
				// 取得データを表計算ファイルに帳票出力
				createKikakuReport(targetTohoShnCd, fdbData);
			}
			
			BaseLogging.eventlog("◆◆◆処理終了◆◆◆");
			
		} catch (Exception e) {	
			BaseLogging.errorlog(e.toString());
			e.printStackTrace();
			// 作業フォルダを削除
			File rptFolder = new File(m_Argument.getWorkFolderPath());
			if (rptFolder.exists() == true) {
				UtilityFile.delete(rptFolder);
			}
		} finally {
			m_Dao.close();
		}
		
		// 処理終了
		System.exit(0);
	}
	
	/**
	 * FDB商品情報のリストを取得する
	 * @param tohoShnCd 対象TOHO商品コード
	 * @return FDB商品情報リスト
	 */
	private FdbShohinData getFdbInfoList(String tohoShnCd) {
		try {
			return m_Dao.selectKikakuData(tohoShnCd);
		} catch (Exception e) {
			// エラーログ
			BaseLogging.errorlog("FDB商品情報取得処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
	}
	
	/**
	 * FDBITF情報のリストを取得する
	 * @param tohoShnCd 対象TOHO商品コード
	 * @return FDBITF情報リスト
	 */
	private ArrayList<FdbItfData> getFdbItfInfoList(String tohoShnCd) {
		try {
			return m_Dao.selectKikakuItfData(tohoShnCd);
		} catch (Exception e) {
			// エラーログ
			BaseLogging.errorlog("FDBITF情報取得処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
	}
	
	/**
	 * FDB画像情報のリストを取得する
	 * @param tohoShnCd 対象TOHO商品コード
	 * @return FDB画像情報リスト
	 */
	private ArrayList<FdbImageData> getFdbImageInfoList(String tohoShnCd) {
		try {
			ArrayList<FdbImageData> list = new ArrayList<FdbImageData>();
			
			// データフォルダの存在確認
			String dataFolderPath = UtilityFile.combinePath(m_Argument.getImageFolderPath(), "10_" + tohoShnCd);
			File dataFolder = new File(dataFolderPath);
			if (dataFolder.exists() == false) {
				// データフォルダが存在しない場合は空配列のまま返却
				return list;
			}
			
			// データフォルダ以下のファイルの存在確認
		    String[] dataFilePathList = (new File(dataFolderPath)).list();
		    if (dataFilePathList.length == 0) {
		    	// データフォルダ以下にファイルが存在しない場合は空配列のまま返却
		    	return list;
		    }
		    
		    // ファイル一覧の中から画像ファイルを画像区分ごとに抽出
		    HashMap<String, String> hashMap = new HashMap<String, String>();
		    for (int i = 0; i < dataFilePathList.length; i++) {
		    	for (int k = 0; k < arrImageName.length; k++) {
		    		// 既に対応ファイルが存在する画像区分の場合、次の画像区分の処理に移る
		    		if (hashMap.containsKey(arrImageKbn[k]) == true) {
		    			continue;
		    		}
		    		// 画像区分に対応するファイルかどうかチェック
		    		if (dataFilePathList[i].contains(tohoShnCd + "_" + arrImageName[k]) == true) {
		    			// 画像区分名称を含む場合、該当画像区分のファイルとしてマップに追加
		    			hashMap.put(arrImageKbn[k], UtilityFile.combinePath(dataFolderPath, dataFilePathList[i]));
		    			break;
		    		}
		    	}
		    }

		    // 画像ファイルが１件も無い場合は空配列のまま返却
		    if (hashMap.size() == 0) {
		    	return list;
		    }
		    
			// 画像区分ごとに処理を実行
			for (int i = 0; i < arrImageKbn.length; i++) {
				// ファイルが存在しない画像区分の場合、次の画像区分の処理に移る
				if (hashMap.containsKey(arrImageKbn[i]) == false) {
					continue;
				}
				// FDB画像データオブジェクトを追加
				list.add(new FdbImageData(arrImageKbn[i], hashMap.get(arrImageKbn[i])));
			}
			
			// 結果を返却
			return list;
			
		} catch (Exception e) {
			// エラーログ
			BaseLogging.errorlog("FDB画像情報取得処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
	}
	
	/**
	 * 帳票出力処理を実行する
	 * @param tohoShnCd TOHO商品コード
	 * @param fdbData FDB商品情報
	 * @throws IOException 
	 */
	private void createKikakuReport(String tohoShnCd, FdbData fdbData) throws IOException {
		try {
			// 規格書出力処理実行
			IntraKikakuReportCreator intraKikakuReportCreator = new IntraKikakuReportCreator(fdbData, m_Argument, tohoShnCd);
			intraKikakuReportCreator.createKikakuReport();
			
		} catch (IOException e) {
			// エラーログ
			BaseLogging.errorlog("規格書出力処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new IOException(e);
		}
	}

}
