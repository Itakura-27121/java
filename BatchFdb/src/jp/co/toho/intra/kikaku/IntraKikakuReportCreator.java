package jp.co.toho.intra.kikaku;

import java.io.IOException;
import java.util.List;

import jp.co.toho.BaseLogging;
import jp.co.toho.Const;
import jp.co.toho.fdbFoodInfo.FdbData;
import jp.co.toho.fdbFoodInfo.FdbImageData;
import jp.co.toho.fdbFoodInfo.FdbItfData;
import jp.co.toho.intra.IntraPropertiesLoader;
import jp.co.toho.reportStrategy.IReportStrategy;
import jp.co.toho.reportStrategy.ReportStrategyFactory;
import jp.co.toho.reportStrategy.ReportStrategyFactory.ReportType;
import jp.co.toho.util.UtilityFile;

/**
 * 規格書作成処理クラス(イントラ専用)
 *
 * @version 10.8.24 食の安心改善対応 By 土井
 * @version 15.7.13 商品特徴(フル)の改行入力対応 By 森川
 */
public class IntraKikakuReportCreator {

	/** 帳票操作オブジェクト */
	private IReportStrategy m_StrategyReport;

	/** TOHO商品コード */
	private String m_TohoShnCd;
	/** FDB商品情報 */
	private FdbData m_FdbData;
	/** プログラム引数情報 */
	private IntraKikakuArguments m_IntraKikakuArguments;
	/** 出力ファイルパス */
	private String m_OutputFilePath;

	/**
	 * コンストラクタ
	 *
	 * @param fdbData FDB商品情報
	 * @param intraKikakuArguments プログラム引数情報
	 * @param tohoShnCd TOHO商品コード
	 * @throws IOException
	 */
	public IntraKikakuReportCreator(FdbData fdbData, IntraKikakuArguments intraKikakuArguments, String tohoShnCd) throws IOException {

		// 取得値を各フィールドにセット
		this.m_FdbData = fdbData;
		this.m_IntraKikakuArguments = intraKikakuArguments;
		this.m_TohoShnCd = tohoShnCd;

		// 帳票操作オブジェクトを生成
		String shnName = this.m_FdbData.getShohinData().getDataShohin().get(IntraKikakuReportConst.cSHN_SEQ_SHN_KNJ_L);
		shnName = UtilityFile.removeFileNameNotUseChar(shnName);
		switch (this.m_IntraKikakuArguments.getTemplateKbnEnum()) {
		case Excel:
			this.m_OutputFilePath = UtilityFile.combinePath(this.m_IntraKikakuArguments.getWorkFolderPath(), this.m_TohoShnCd + "_" + shnName
					+ ".xls");
			this.m_StrategyReport = ReportStrategyFactory.createStrategyReport(ReportType.EXCEL);
			break;
		case OpenOffice:
			// 出力ファイル名から禁則文字を削除
			shnName = shnName.replace("　", "").replace(" ", "").replace("#", "");
			this.m_OutputFilePath = UtilityFile.combinePath(this.m_IntraKikakuArguments.getWorkFolderPath(), this.m_TohoShnCd + "_" + shnName
					+ ".ods");
			this.m_StrategyReport = ReportStrategyFactory.createStrategyReport(ReportType.OPEN_OFFICE);
			break;
		default:
			throw new IOException("テンプレート区分が誤っています");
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

				// テンプレートファイル読込み
				this.m_StrategyReport.loadTemplateFile(this.m_IntraKikakuArguments.getTemplateFilePath());

				// データ書き込み
				this.writeData();

				// ファイル出力
				this.m_StrategyReport.createReportFile(this.m_OutputFilePath);

			} finally {
				// 帳票操作クラス終了
				this.m_StrategyReport.close();
			}

		} catch (Exception e) {
			BaseLogging.errorlog("規格書作成時エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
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
		// TOHO商品コードをセットする
		String row = IntraPropertiesLoader.getTohoShnCodeOutputRow().trim();
		String col = IntraPropertiesLoader.getTohoShnCodeOutputCol().trim();
		if ((row.equals("") == false) && (col.equals("") == false)) {
			this.m_StrategyReport.setCellValue(Const.KIKAKU_SHEET_INDEX_REPORT, Integer.parseInt(row), col, this.m_TohoShnCd);
		}
		// FDB商品情報のデータセット
		this.WriteFdbInfoToReport();
		// FDBITF情報のデータセット
		this.WriteFdbItfAndImageInfoToReport();
	}

	/**
	 * FDB商品情報データセット
	 *
	 * @throws IOException
	 */
	private void WriteFdbInfoToReport() throws IOException {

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
			String data = IntraKikakuReportConst.getShnOutputString(this.m_FdbData.getShohinData(), i);

			// 書込みデータを編集
			switch (i) {
			case IntraKikakuReportConst.cSHN_SEQ_SHNTKCHFULL:
				// 商品特徴(フル)
				if (data != null) {
					data = data.replaceAll("\r\n", "");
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
	}

	/**
	 * FDBITF情報・画像情報データセット
	 *
	 * @throws IOException
	 */
	private void WriteFdbItfAndImageInfoToReport() throws IOException {

		// イベントログ
		BaseLogging.eventlog("FDBITF情報データセット");

		// ITF情報の数だけ規格書シートを複製
		for (int i = 0; i < this.m_FdbData.getItfDataList().size() - 1; i++) {
			this.m_StrategyReport.cloneSheetAndAppendEnd(Const.KIKAKU_SHEET_INDEX_REPORT);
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
					if (data != null) {
						if (!(data.equals(""))) {
							// 書込みデータが存在する場合、指定セル位置にデータを書き込む
							this.m_StrategyReport.setCellValue(sheetIndex, writeRowIndex, writeColName, data);
						}
					}
				}
			}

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
					this.m_StrategyReport.setCellRangePicture(sheetIndex, imageRowIndexFrom, imageColNameFrom, imageRoeIndexTo, imageColNameTo,
							dataImage);
				}
			}

			// 処理対象シート番号を進める
			sheetIndex++;
		}

		// 設定情報シートの情報を除去する
		this.m_StrategyReport.pargeSheet(Const.KIKAKU_SHEET_INDEX_SETTING, 1, 401, "_");
	}

}
