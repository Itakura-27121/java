package jp.co.toho.batchfdb.kikaku;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;
import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;
import jp.co.toho.fdbFoodInfo.FdbData;
import jp.co.toho.fdbFoodInfo.FdbImageData;
import jp.co.toho.fdbFoodInfo.FdbItfData;
import jp.co.toho.fdbFoodInfo.FdbShohinData;

/**
 * バッチ処理のメインクラス。
 * 
 * @version Rev 9.11.5 企業登録フラグ、非公開フラグ追加 By 鈴木
 * @version Rev 10.8.24 食の安心改善対応 By 土井
 * @version Rev 14.7.23 No.14_004 食の安心情報 商品規格書(既存)の表示内容の追加・商品規格書(PITS)ﾃﾝﾌﾟﾚｰﾄの追加 by 吉村
 */
public class KikakuMain {

	/** 引数格納 */
	private KikakuArguments m_Argument;

	/** データアクセスオブジェクト */
	private KikakuDao m_Dao;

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
			m_Argument = new KikakuArguments();
			m_Argument.ReadArgument(args);

			// 設定ファイルの読込み
			BatchFdbPropertiesLoader.initialize();

			// ログ機能初期化
			BaseLogging.inisitalize(m_Argument.getOutputFlg(), BatchFdbPropertiesLoader.getLogFolder(), "kikaku");
			BaseLogging.debuglog("引数：%s%n" +
					"----------------------------------------------------------------------%n" +
					"SESSIONID             ：%s%n" +
					"作成日時              ：%s%n" +
					"出力ﾌｧｲﾙﾊﾟｽ           ：%s%n" +
					"業者CD                ：%s%n" +
					"メーカーCD            ：%s%n" +
					"メーカーPVCD          ：%s%n" +
					"共通商品CD            ：%s%n" +
					"ITFコード             ：%s%n" +
					"企業登録FLG           ：%s%n" +
					"非公開FLG             ：%s%n" +
					"品質非公開FLG         ：%s%n" +
					"価格非公開FLG         ：%s%n" +
					"企業CD                ：%s%n" +
					"店舗CD                ：%s%n" +
					"FileTemplateID        ：%s%n" +
					"利用者区分            ：%s%n" +
					"----------------------------------------------------------------------"
					, Arrays.toString(args)
					, this.m_Argument.getSessionid()
					, this.m_Argument.getCreateDate()
					, this.m_Argument.getOutputPath()
					, this.m_Argument.getTraderCd()
					, this.m_Argument.getMakerCd()
					, this.m_Argument.getMakerPrivateCd()
					, this.m_Argument.getCommonItemCd()
					, this.m_Argument.getItfCd()
					, this.m_Argument.isKigyouRegistFlg()
					, this.m_Argument.isSecretFlg()
					, this.m_Argument.isSecretQualityFlg()
					, this.m_Argument.isSecretValueFlg()
					, this.m_Argument.getKigyouCd()
					, this.m_Argument.getTenpoCd()
					, this.m_Argument.getFileTemplateId()
					, this.m_Argument.getRiyoshaKubun());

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

			// DB接続
			m_Dao = KikakuDaoFactory.createKikakuDao();
			setProcessStatus(10);

			// FDB商品情報取得
			FdbData fdbData = new FdbData();
			//   商品情報取得
			fdbData.setShohinDataList(getFdbInfoList());
			setProcessStatus(20);
			//   ITF情報取得
			fdbData.setItfDataList(getFdbItfInfoList());
			setProcessStatus(30);
			//   画像情報取得
			fdbData.setImageDataList(getFdbImageInfoList());
			setProcessStatus(40);
			// 商品登録元情報取得
			fdbData.setShohinTourokuMoto(getShohinTourokuMoto());
			setProcessStatus(50);

			// 取得データを表計算ファイルに帳票出力
			createKikakuReport(fdbData);

			BaseLogging.eventlog("◆◆◆処理終了◆◆◆");
			setProcessStatus(100);

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			m_Dao.close();
		}

		// 処理終了
		System.exit(0);
	}

	/**
	 * FDB商品情報のリストを取得する
	 * @return FDB商品情報リスト
	 */
	private FdbShohinData getFdbInfoList() {
		try {
			return m_Dao.selectKikakuData(m_Argument);
		} catch (Exception e) {
			setProcessStatus(999);
			// エラーログ
			BaseLogging.errorlog("FDB商品情報取得処理エラー");
			BaseLogging.errorlog(e);
			throw new DataAccessException(e);
		}
	}

	/**
	 * FDBITF情報のリストを取得する
	 * @return FDBITF情報リスト
	 */
	private List<FdbItfData> getFdbItfInfoList() {
		try {
			return m_Dao.selectKikakuItfData(m_Argument);
		} catch (Exception e) {
			setProcessStatus(998);
			// エラーログ
			BaseLogging.errorlog("FDBITF情報取得処理エラー");
			BaseLogging.errorlog(e);
			throw new DataAccessException(e);
		}
	}

	/**
	 * FDB画像情報のリストを取得する
	 * @return FDB画像情報リスト
	 */
	private List<FdbImageData> getFdbImageInfoList() {
		try {
			return m_Dao.selectKikakuImageData(m_Argument);
		} catch (Exception e) {
			setProcessStatus(997);
			// エラーログ
			BaseLogging.errorlog("FDB画像情報取得処理エラー");
			BaseLogging.errorlog(e);
			throw new DataAccessException(e);
		}
	}

	/**
	 * 商品登録元情報を取得する
	 * 
	 * @return 商品登録元情報
	 */
	private String getShohinTourokuMoto() {
		try {
			if ("0".equals(this.m_Argument.getTraderCd())) {
				if (this.m_Dao.selectExistFdbShokuhinHyojunSeibunhyoMaker(this.m_Argument.getMakerCd())) {
					return "食品標準成分表登録商品";
				} else {
					return "";
				}
			} else {
				String comType = this.m_Argument.getRiyoshaKubun();
				if ("3".equals(comType) || "4".equals(comType)) {
					if (this.m_Argument.isKigyouRegistFlg()) {
						return "自社登録商品";
					} else {
						return "";
					}
				} else if ("2".equals(comType)) {
					if (this.m_Argument.getTraderCd().equals(this.m_Argument.getKigyouCd())) {
						return "自社登録商品";
					} else {
						return "";
					}
				} else if ("6".equals(comType)) {
					return "";
				} else {
					throw new Exception("Unknown comType");
				}
			}
		} catch (Exception e) {
			setProcessStatus(999);
			// エラーログ
			BaseLogging.errorlog("商品登録元情報取得処理エラー");
			BaseLogging.errorlog(e);
			throw new DataAccessException(e);
		}
	}

	/**
	 * 帳票出力処理を実行する
	 * 
	 * @param fdbData FDB商品情報
	 * @throws IOException
	 */
	private void createKikakuReport(FdbData fdbData) throws IOException {
		try {
			// テンプレートファイルパス取得
			String templateFilePath = m_Dao.selectFileTemplate(m_Argument);
			templateFilePath = BatchFdbPropertiesLoader.getTemplateFilePath() + templateFilePath;

			// テンプレートファイル存在チェック
			java.io.File objFile = new java.io.File(templateFilePath);
		    if (objFile.exists() == false) {
		        throw new IOException("テンプレートファイルが存在しません。[" + templateFilePath+ "]");
		    }

			// 規格書出力処理実行
			KikakuReportCreator kikakuReportCreator = new KikakuReportCreator(fdbData, templateFilePath, this, m_Argument);
			kikakuReportCreator.createKikakuReport();

		} catch (IOException e) {
			setProcessStatus(996);
			// エラーログ
			BaseLogging.errorlog("規格書出力処理エラー");
			BaseLogging.errorlog(e);
			throw new IOException(e);
		}
	}

	/**
	 * 処理状況設定
	 * @param percent 処理パーセント
	 */
	public void setProcessStatus(int percent) {
		try {
			if (m_Dao.selectProgressPercent(m_Argument.getSessionid(), m_Argument.getCreateDate()) == true) {
				m_Dao.updateProgressPercent(m_Argument.getSessionid(), m_Argument.getCreateDate(), percent);
			}else{
				m_Dao.insertProgressPercent(m_Argument.getSessionid(), m_Argument.getCreateDate(), percent);
			}
		} catch (Exception e) {
			BaseLogging.errorlog("処理状況更新中にエラーが発生しました");
			BaseLogging.errorlog(e);
			throw new DataAccessException(e);
		}
	}

}
