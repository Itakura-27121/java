package jp.co.toho.batchfdb.kikaku;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import jp.co.toho.BaseLogging;
import jp.co.toho.Const;
import jp.co.toho.fdbFoodInfo.FdbData;
import jp.co.toho.fdbFoodInfo.FdbImageData;
import jp.co.toho.fdbFoodInfo.FdbItfData;
import jp.co.toho.reportStrategy.IReportStrategy;
import jp.co.toho.reportStrategy.ReportStrategyFactory;
import jp.co.toho.reportStrategy.ReportStrategyFactory.ReportType;

/**
 * 規格書作成処理クラス
 * 
 * @version Rev 10.8.6 OpenOffice対応で帳票操作処理をStrategyパターン化 By 鈴木
 * @version Rev 10.8.24 食の安心改善対応 By 土井
 * @version Rev 14.7.23 No.14_004 食の安心情報 商品規格書(既存)の表示内容の追加・商品規格書(PITS)ﾃﾝﾌﾟﾚｰﾄの追加 by 吉村
 */
public class KikakuReportCreator {

	/** メイン処理オブジェクト */
	private KikakuMain m_KikakuMain;
	/** 帳票操作オブジェクト */
	private IReportStrategy m_StrategyReport;

	/** FDB商品情報 */
	private FdbData m_FdbData;
	/** プログラム引数情報 */
	private KikakuArguments m_KikakuArguments;
	/** テンプレートファイルパス */
	private String m_TemplateFilePath;
	/** 出力ファイルパス */
	private String m_OutputFilePath;
	/** 非公開項目リスト */
	private List<String> m_SecretItemList;
	/** 品質非公開項目リスト */
	private List<String> m_SecretItemQualityList;
	/** 価格非公開項目リスト */
	private List<String> m_SecretItemValueList;

	/**
	 * コンストラクタ
	 * 
	 * @param fdbData FDB商品情報
	 * @param templateFilePath テンプレートファイルのパス
	 * @param kikakuMain メイン処理オブジェクト
	 * @param kikakuArguments プログラム引数情報
	 * @throws IOException
	 */
	public KikakuReportCreator(FdbData fdbData, String templateFilePath, KikakuMain kikakuMain, KikakuArguments kikakuArguments) throws IOException {

		// 取得値を各フィールドにセット
		this.m_FdbData = fdbData;
		this.m_TemplateFilePath = templateFilePath;
		this.m_KikakuMain = kikakuMain;
		this.m_KikakuArguments = kikakuArguments;

		// 帳票操作オブジェクトを生成
		if (this.m_TemplateFilePath.endsWith("xlt") == true) {
			this.m_OutputFilePath = this.m_KikakuArguments.getOutputPath();
			this.m_StrategyReport = ReportStrategyFactory.createStrategyReport(ReportType.EXCEL);
		} else {
			this.m_OutputFilePath = this.m_KikakuArguments.getOutputPath().replace(".xls", ".ods");
			this.m_StrategyReport = ReportStrategyFactory.createStrategyReport(ReportType.OPEN_OFFICE);
		}
	}

	/**
	 * 規格書出力処理を実行する。
	 * 
	 * @throws IOException 入出力エラー発生時
	 */
	public void createKikakuReport() throws IOException {

		// イベントログ
		BaseLogging.eventlog("規格書出力開始");

		try {
			try {
				// 帳票操作クラス初期化
				this.m_StrategyReport.start();
				m_KikakuMain.setProcessStatus(50);

				// テンプレートファイル読込み
				this.m_StrategyReport.loadTemplateFile(this.m_TemplateFilePath);
				m_KikakuMain.setProcessStatus(60);

				// データ書き込み
				this.writeData();
				m_KikakuMain.setProcessStatus(70);

				// ファイル出力
				this.m_StrategyReport.createReportFile(this.m_OutputFilePath);
				m_KikakuMain.setProcessStatus(80);

			} finally {
				// 帳票操作クラス終了
				this.m_StrategyReport.close();
				m_KikakuMain.setProcessStatus(90);
			}

		} catch (Exception e) {
			BaseLogging.errorlog("規格書作成時エラー");
			BaseLogging.errorlog(e);
			throw new IOException(e);
		}

		// イベントログ
		BaseLogging.eventlog("規格書出力終了");
	}

	/**
	 * Excelのワークブックオブジェクトにデータを出力する。
	 * 
	 * @throws IOException
	 */
	private void writeData() throws IOException {
		// DB接続
		KikakuDao dao = KikakuDaoFactory.createKikakuDao();

		try {
			// 非公開商品情報を取得
			this.SecretItemInfo(dao);

			// FDB商品情報のデータセット
			this.WriteFdbInfoToReport(dao);

			// FDBITF情報のデータセット
			this.WriteFdbItfAndImageInfoToReport();

			// 設定情報シートの情報を除去する
			this.m_StrategyReport.pargeSheet(Const.KIKAKU_SHEET_INDEX_SETTING, 1, 401, "_");

		} finally {
			// DB接続解除
			dao.close();
			dao = null;
		}
	}

	/**
	 * 非公開商品情報を取得する
	 * 
	 * @param dao DB接続オブジェクト
	 */
	private void SecretItemInfo(KikakuDao dao) {
		BaseLogging.eventlog("非公開商品情報取得");
		this.m_SecretItemList = dao.getListSecretItem(this.m_KikakuArguments);
		this.m_SecretItemQualityList = dao.getListSecretItemQuality(this.m_KikakuArguments);
		this.m_SecretItemValueList = dao.getListSecretItemValue(this.m_KikakuArguments);
	}

	/**
	 * FDB商品情報データセット
	 * 
	 * @param dao DB接続オブジェクト
	 * @throws IOException
	 */
	private void WriteFdbInfoToReport(KikakuDao dao) throws IOException {

		// イベントログ
		BaseLogging.eventlog("FDB商品情報データセット");

		List<String> dataAll = this.m_FdbData.getShohinData().getDataShohin();

		for (int i = 0; i < dataAll.size(); i++) {

			// [項目設定]の読込み対象行を設定
			int readRowIndex = i + 2;

			// sheet[項目設定]からデータ書き込み位置を取得
			String writeColName = this.m_StrategyReport.getCellString(Const.KIKAKU_SHEET_INDEX_SETTING, readRowIndex, "B");
			if (writeColName.equals("") == true) {
				// 書き込み位置指定が無い場合、次のデータの処理へ移る
				continue;
			}
			int writeRowIndex = (int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, readRowIndex, "C");

			// 書込みデータを取得
			String data = dataAll.get(i);

			switch (i) {
			// 使用資材(複合)の場合
			case KikakuReportConst.cSHN_SEQ_USE_MATERIAL_MULTI:
				// 使用部材名の公開フラグを取得
				String masterCd1 = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING,
						KikakuReportConst.cSHN_SEQ_USE_MATERIAL + 2, "D"));
				String itemSeqNo1 = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING,
						KikakuReportConst.cSHN_SEQ_USE_MATERIAL + 2, "E"));
				String secretItemCd1 = (masterCd1 + "," + itemSeqNo1);
				boolean secretFlag1 = this.m_SecretItemList.contains(secretItemCd1);
				// 使用資材（部位名）の公開フラグを取得
				String masterCd2 = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING,
						KikakuReportConst.cSHN_SEQ_USE_MATERIAL_PART_NAME + 2, "D"));
				String itemSeqNo2 = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING,
						KikakuReportConst.cSHN_SEQ_USE_MATERIAL_PART_NAME + 2, "E"));
				String secretItemCd2 = (masterCd2 + "," + itemSeqNo2);
				boolean secretFlag2 = this.m_SecretItemList.contains(secretItemCd2);
				// 表示文字列を生成
				StringBuffer sb = new StringBuffer();
				for (Map.Entry<String, String> useMaterial : this.m_FdbData.getShohinData().getUseMaterialMap().entrySet()) {
					if (sb.length() != 0) {
						sb.append("、");
					}
					if (secretFlag1 == true) {
						sb.append("非公開");
					} else {
						sb.append(useMaterial.getKey());
					}
					sb.append("：");
					if (secretFlag2 == true) {
						sb.append("非公開");
					} else {
						sb.append(useMaterial.getValue());
					}
				}
				data = sb.toString();
				break;
			// 調理方法有無区分の場合
			case KikakuReportConst.cSHN_SEQ_USE_COOKING:
				ArrayList<String> xCookingList = new ArrayList<String>(Arrays.asList(data.split("、")));
				String xCookingMasterCd = "";
				String xCookingItemSeqNo = "";
				// 「揚げる」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_AGERU + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_AGERU + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("揚げる");
				}
				// 「電子レンジ」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_DENSHIRENJI + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_DENSHIRENJI + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("電子レンジ");
				}
				// 「フライパン」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_FURAIPAN + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_FURAIPAN + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("フライパン");
				}
				// 「コンベクションオーブン」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_CONVECTIONOVEN + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_CONVECTIONOVEN + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("コンベクションオーブン");
				}
				// 「湯煎」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_YUSEN + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_YUSEN + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("湯煎");
				}
				// 「蒸す」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_MUSU + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_MUSU + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("蒸す");
				}
				// 「煮る」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_NIRU + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_NIRU + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("煮る");
				}
				// 「オーブントースター」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_OVENTOASTER + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_OVENTOASTER + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("オーブントースター");
				}
				// 「自然解凍」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_SHIZENKAITOU + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_SHIZENKAITOU + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("自然解凍");
				}
				// 「流水解凍」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_RYUSUIKAITOU + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_RYUSUIKAITOU + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("流水解凍");
				}
				// 「冷蔵庫解凍」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_REIZOUKOKAITOU + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_REIZOUKOKAITOU + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("冷蔵庫解凍");
				}
				// 「希釈」の公開フラグを取得
				xCookingMasterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_KISYAKU + 2, "D"));
				xCookingItemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, 
						KikakuReportConst.cSHN_SEQ_USE_COOKING_KISYAKU + 2, "E"));
				if (this.m_SecretItemList.contains(xCookingMasterCd + "," + xCookingItemSeqNo)) {
					xCookingList.remove("希釈");
				}
				// 非公開フラグが立っている項目を除外した結果で上書き
				data = String.join("、", xCookingList);
				break;
			// その他の項目の場合
			default:
				// 各種非公開フラグを取得する
				String masterCd = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, readRowIndex, "D"));
				String itemSeqNo = String.valueOf((int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, readRowIndex, "E"));
				String secretItemCd = (masterCd + "," + itemSeqNo);
				boolean secretFlag = this.m_SecretItemList.contains(secretItemCd);
				boolean secretQualityFlag = this.m_SecretItemQualityList.contains(secretItemCd);
				boolean secretValueFlag = this.m_SecretItemValueList.contains(secretItemCd);
				// 非公開ﾌﾗｸﾞが立っている場合
				if (secretFlag == true) {
					data = "非公開";
				}
				// 品質・価格非公開ﾌﾗｸﾞが立っている場合
				if ((secretQualityFlag == true) || (secretValueFlag == true)) {
					data = "";
				}
				break;
			}

			if (data != null) {
				if (!(data.equals(""))) {
					// 書込みデータが存在する場合、指定セル位置にデータを書き込む
					this.m_StrategyReport.setCellValue(Const.KIKAKU_SHEET_INDEX_REPORT, writeRowIndex, writeColName, data);
				}
			}

		}

		// イベントログ
		BaseLogging.eventlog("商品登録元情報データセット");
		// [項目設定]の読込み対象行を設定
		int readRowIndex = 2;
		// sheet[項目設定]からデータ書き込み位置を取得
		String writeColName = this.m_StrategyReport.getCellString(Const.KIKAKU_SHEET_INDEX_SETTING, readRowIndex, "U");
		int writeRowIndex = (int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, readRowIndex, "V");
		String data = this.m_FdbData.getShohinTourokuMoto();
		if (writeColName != null && !"".equals(writeColName) && writeRowIndex > 0) {
			if (data != null && !"".equals(data)) {
				// 書込みデータが存在する場合、指定セル位置にデータを書き込む
				this.m_StrategyReport.setCellValue(Const.KIKAKU_SHEET_INDEX_REPORT, writeRowIndex, writeColName, data);
			}
		}
	}

	/**
	 * FDBITF情報・画像情報データセット
	 * 
	 * @throws IOException
	 */
	private void WriteFdbItfAndImageInfoToReport() throws IOException {

		// イベントログ
		BaseLogging.eventlog("FDBITF情報データセット");

		// ITF情報の存在チェック
		if (this.m_FdbData.getItfDataList().size() == 0) {
			// ITF情報が存在しない場合、画像情報出力のみ実行して処理を終了する
			this.WriteImageInfoToReport(0);
			return;
		} else {
			// ITF情報が存在する場合、ITF情報の数だけシートを複製
			for (int i = 0; i < this.m_FdbData.getItfDataList().size() - 1; i++) {
				this.m_StrategyReport.cloneSheetAndAppendEnd(Const.KIKAKU_SHEET_INDEX_REPORT);
			}
		}

		int sheetIndex = 0;
		for (FdbItfData fdbItfData : this.m_FdbData.getItfDataList()) {

			// 処理対象シート番号の設定(設定情報シートは飛ばす)
			if (sheetIndex == 1) {
				sheetIndex++;
			}

			for (int i = 0; i < fdbItfData.getDataItf().size(); i++) {

				// [項目設定]の読込み対象行を設定
				int readRowIndex = i + 2;

				// 縦セル位置を取得
				String writeColName = this.m_StrategyReport.getCellString(Const.KIKAKU_SHEET_INDEX_SETTING, readRowIndex, "H");
				if (writeColName.equals("") == false) {
					// 縦セル位置に入力がある場合、横セル位置を取得
					int writeRowIndex = (int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, readRowIndex, "I");

					// 書込みデータを取得
					String data = fdbItfData.getDataItf().get(i);

					// 対象項目が非公開項目かどうかを取得
					String masterCd = String.valueOf(this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, readRowIndex, "J"));
					String itemSeqNo = String.valueOf(this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, readRowIndex, "K"));
					String secretItemCd = (masterCd + "," + itemSeqNo);
					if (this.m_SecretItemList.contains(secretItemCd) == true) {
						// 非公開ﾌﾗｸﾞが立っている場合
						data = "非公開";
					}
					if ((this.m_SecretItemQualityList.contains(secretItemCd) == true) || (this.m_SecretItemValueList.contains(secretItemCd) == true)) {
						// 品質・価格非公開ﾌﾗｸﾞが立っている場合
						data = "";
					}

					if (data != null) {
						if (!(data.equals(""))) {
							// 書込みデータが存在する場合、指定セル位置にデータを書き込む
							this.m_StrategyReport.setCellValue(sheetIndex, writeRowIndex, writeColName, data);
						}
					}
				}
			}

			// 画像情報の書き込み
			this.WriteImageInfoToReport(sheetIndex);

			// 処理対象シート番号を進める
			sheetIndex++;
		}

	}

	/**
	 * FDB画像情報データセット
	 * 
	 * @param sheetIndex 対象シート番号
	 * 
	 * @throws IOException
	 */
	private void WriteImageInfoToReport(int sheetIndex) throws IOException {
		// イベントログ
		BaseLogging.eventlog("FDB画像情報データセット");

		for (FdbImageData fdbImageData : this.m_FdbData.getImageDataList()) {

			byte[] dataImage = fdbImageData.getDataImage();
			String dagaImageKubun = fdbImageData.getDataImageKubun().replaceAll("G", "");
			int imageKubunRowIndex = Integer.parseInt(dagaImageKubun) + 1;

			// 画像セット処理実行
			String imageColNameFrom = this.m_StrategyReport.getCellString(Const.KIKAKU_SHEET_INDEX_SETTING, imageKubunRowIndex, "N");
			if (imageColNameFrom.equals("") == false) {
				int imageRowIndexFrom = (int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, imageKubunRowIndex, "O");
				int imageRoeIndexTo = (int) this.m_StrategyReport.getCellNumeric(Const.KIKAKU_SHEET_INDEX_SETTING, imageKubunRowIndex, "R");
				String imageColNameTo = this.m_StrategyReport.getCellString(Const.KIKAKU_SHEET_INDEX_SETTING, imageKubunRowIndex, "Q");
				// 画像セット処理実行
				this.m_StrategyReport
						.setCellRangePicture(sheetIndex, imageRowIndexFrom, imageColNameFrom, imageRoeIndexTo, imageColNameTo, dataImage);
			}
		}
	}
}
