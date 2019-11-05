package jp.co.toho.batchrep.eigyodr;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;
import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;
import jp.co.toho.batchrep.ReportMain;
import jp.co.toho.batchrep.ReportParameters;
import jp.co.toho.reportStrategy.IReportStrategy;

/**
 * 営業日報出力処理基底クラス。<br>
 * ExcelとCalc(OpenOffice)ではほぼこのまま処理する。<br>
 * PDFでは殆どの処理をオーバーライドして無効化する。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
public abstract class EigyoDRMain extends ReportMain {

	/** 処理率：995:帳票出力失敗 */
	protected static final int PROGRESS_RATE_REPORT_OUTPUT_ERROR = 995;
	/** 処理率：996:データベースエラー */
	protected static final int PROGRESS_RATE_DATABASE_ERROR = 996;
	/** 処理率：997:テンプレートファイル読込エラー */
	protected static final int PROGRESS_RATE_LOAD_TEMPLATE_ERROR = 997;
	/** 処理率：998:項目定義ファイル読込エラー */
	protected static final int PROGRESS_RATE_LOAD_DEFINE_ERROR = 998;
	/** 帳票データ項目用定数：SHEET_KEY */
	public static final String SHEET_KEY = "SHEET_KEY";
	/** 帳票データ項目用定数：SHEET_NAME */
	public static final String SHEET_NAME = "SHEET_NAME";

	/** 帳票操作オブジェクト */
	protected IReportStrategy reportStrategy;
	/** DAOインスタンス */
	private EigyoDRDao dao = null;
	/** テンプレートファイルパス */
	private File templateFilePath;
	/** 行シフト管理用 */
	private EigyoDRShiftCountManager shiftCountManager;

	/**
	 * コンストラクタ。
	 * 
	 * @param params パラメータ情報
	 * @param dao DAOインスタンス
	 */
	public EigyoDRMain(ReportParameters params, EigyoDRDao dao) {
		super(params, dao);
		this.dao = dao;
		this.templateFilePath = new File(BatchFdbPropertiesLoader.getTemplateFilePath() + this.params.getMstTemplateData().getTemplateFileNm());
		this.shiftCountManager = new EigyoDRShiftCountManager();
	}

	/**
	 * 営業日報出力メイン処理。
	 * 
	 * @see jp.co.toho.batchrep.ReportMain#mainLogic()
	 */
	@Override
	public void mainLogic() {
		// 項目定義情報取得処理
		EigyoDRDefineDataManager defineDataManager = getEigyoDRDefineDataManager();
		setProgress(PROGRESS_RATE_30);

		// テンプレートファイル・項目定義ファイル存在チェック
		checkExistTemplateFile();
		setProgress(PROGRESS_RATE_40);

		// 帳票データ取得処理
		Map<String, List<Map<String, String>>> resultMap = getReportDataList();
		setProgress(PROGRESS_RATE_50);

		// 帳票操作クラス開始
		openReportStrategy();
		// テンプレートファイル読込み
		loadTemplateFile();
		setProgress(PROGRESS_RATE_60);

		// データ書き込み
		writeData(defineDataManager, resultMap);
		setProgress(PROGRESS_RATE_70);

		// ファイル出力
		createReportFile();
		setProgress(PROGRESS_RATE_80);

		// 帳票操作クラス終了
		closeReportStrategy();
		setProgress(PROGRESS_RATE_90);
	}

	/**
	 * 項目定義情報取得処理。
	 * 
	 * @return 項目定義情報管理インスタンス
	 */
	protected EigyoDRDefineDataManager getEigyoDRDefineDataManager() {
		try {
			return new EigyoDRDefineDataManager(BatchFdbPropertiesLoader.getTemplateFilePath() + this.params.getMstTemplateData().getDefineFileNm());
		} catch (Exception e) {
			setProgress(PROGRESS_RATE_LOAD_DEFINE_ERROR);
			// エラーログ
			BaseLogging.errorlog("項目定義ファイル読込処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
	}

	/**
	 * テンプレートファイル・項目定義ファイル存在チェック
	 */
	private void checkExistTemplateFile() {
		File defineFile = new File(BatchFdbPropertiesLoader.getTemplateFilePath() + this.params.getMstTemplateData().getDefineFileNm());
		if (!defineFile.isFile() || !defineFile.exists()) {
			setProgress(PROGRESS_RATE_LOAD_DEFINE_ERROR);
			BaseLogging.errorlog("項目定義ファイル読込処理エラー");
			throw new DataAccessException(new IOException("項目定義ファイルが存在しません。[" + defineFile + "]"));
		}
		File templateFile = new File(this.templateFilePath.getPath());
		if (!templateFile.isFile() || !templateFile.exists()) {
			setProgress(PROGRESS_RATE_LOAD_TEMPLATE_ERROR);
			BaseLogging.errorlog("営業日報テンプレートファイル読込み処理エラー");
			throw new DataAccessException(new IOException("テンプレートファイルが存在しません。[" + templateFile + "]"));
		}
	}

	/**
	 * 帳票データ取得処理。
	 * 
	 * @return 帳票データリスト(キー:SHEET_KEY、値:List(値:Map(キー:項目名、値:値)))
	 */
	protected Map<String, List<Map<String, String>>> getReportDataList() {
		Map<String, List<Map<String, String>>> resultMap;
		try {
			int programType = this.params.getMstTemplateData().getProgramType();
			switch (programType) {
			case 0:
				// ストアドプロシージャ実行
				final String sessionId = this.params.getSessionId();
				final String createDate = this.params.getCreateDateString();
				String queryString = this.params.getMstTemplateData().getProgram();
				resultMap = this.dao.callSelectReportDataProcedure(queryString, sessionId, createDate);
				break;
			default:
				throw new IllegalArgumentException("Unsupported programType. " + programType);
			}
		} catch (Exception e) {
			setProgress(PROGRESS_RATE_DATABASE_ERROR);
			// エラーログ
			BaseLogging.errorlog("帳票データ取得処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
		if (resultMap == null || resultMap.isEmpty()) {
			setProgress(PROGRESS_RATE_NO_DATA);
			// エラーログ
			BaseLogging.errorlog("帳票データなし");
			throw new DataAccessException();
		}
		return resultMap;
	}

	/**
	 * 帳票操作クラス開始。
	 */
	protected void openReportStrategy() {
		try {
			this.reportStrategy.start();
		} catch (Exception e) {
			this.setProgress(PROGRESS_RATE_REPORT_OUTPUT_ERROR);
			// エラーログ
			BaseLogging.errorlog("帳票操作クラス開始処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
	}

	/**
	 * テンプレートファイル読込み。
	 */
	protected void loadTemplateFile() {
		try {
			if (!(new File(this.templateFilePath.getPath())).exists()) {
				throw new IOException("テンプレートファイルが存在しません。[" + this.templateFilePath + "]");
			}
			this.reportStrategy.loadTemplateFile(this.templateFilePath.getPath());
		} catch (Exception e) {
			this.setProgress(PROGRESS_RATE_LOAD_TEMPLATE_ERROR);
			// エラーログ
			BaseLogging.errorlog("営業日報テンプレートファイル読込み処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
	}

	/**
	 * データ書き込み。
	 * 
	 * @param defineDataManager 項目定義情報管理インスタンス
	 * @param resultMap 帳票データリスト(キー:SHEET_KEY、値:List(値:Map(キー:項目名、値:値)))
	 */
	protected void writeData(EigyoDRDefineDataManager defineDataManager, Map<String, List<Map<String, String>>> resultMap) {
		try {
			// シート複製・名称変更
			List<String> sheetKeyList = new ArrayList<String>();
			List<String> sheetNameList = new ArrayList<String>();
			for (Entry<String, List<Map<String, String>>> entry : resultMap.entrySet()) {
				sheetKeyList.add(entry.getKey());
				String sheetName = entry.getValue().get(0).get(SHEET_NAME);
				if (sheetNameList.contains(sheetName)) {
					for (int i = 0; i < sheetNameList.size(); i++) {
						String tmpName = sheetName + " (" + (i + 2) + ")";
						if (!sheetNameList.contains(tmpName)) {
							sheetNameList.add(tmpName);
							break;
						}
					}
				} else {
					sheetNameList.add(sheetName);
				}
			}
			for (int sheetIndex = 0; sheetIndex < sheetNameList.size(); sheetIndex++) {
				if (sheetIndex == 0) {
					this.reportStrategy.setSheetName(sheetIndex, sheetNameList.get(sheetIndex));
				} else {
					this.reportStrategy.cloneSheetAndAppendEnd(0, sheetNameList.get(sheetIndex));
				}
			}

			// シート毎に帳票データから値を設定
			for (int sheetIndex = 0; sheetIndex < sheetKeyList.size(); sheetIndex++) {
				String sheetkey = sheetKeyList.get(sheetIndex);
				List<Map<String, String>> mapList = resultMap.get(sheetkey);
				Map<String, String> firstMap = mapList.get(0);

				// 項目定義読込開始
				defineDataManager.open();
				try {
					while (defineDataManager.hasNextItem()) {
						EigyoDRDefineItem defineItem = defineDataManager.nextItem();
						// BaseLogging.eventlog("defineItem :" + defineItem);
						List<EigyoDRDefineItem> childList = defineItem.getChildList();
						if (childList.isEmpty()) {
							// 繰り返しなし
							int rowIndex = shiftCountManager.getRowIndexCurrent(defineItem.getRowIndex());
							int colIndex = defineItem.getColIndex();
							String name = defineItem.getName();
							String value = firstMap.get(name);
							if (value != null) {
								if (defineItem.isNumeric()) {
									this.reportStrategy.setCellValue(sheetIndex, rowIndex, colIndex, Double.parseDouble(value));
								} else {
									this.reportStrategy.setCellValue(sheetIndex, rowIndex, colIndex, value);
								}
							}
						} else {
							// 繰り返しあり・まずはグループのキーリストを作成
							String repeatKey = defineItem.getKey();
							// →繰り返しキーのリスト
							List<String> keyList = new ArrayList<String>();
							// →キー：繰り返しキー、値：mapListのINDEX
							Map<String, Integer> groupMap = new HashMap<String, Integer>();
							for (int index = 0; index < mapList.size(); index++) {
								String key = mapList.get(index).get(repeatKey);
								if (!keyList.contains(key)) {
									keyList.add(key);
									groupMap.put(key, Integer.valueOf(index));
								}
							}
							// キーリストに従い、繰り返し処理
							int repeatMax = defineItem.getRepeatCount();
							if (repeatMax <= 0) {
								repeatMax = Integer.MAX_VALUE;
							}
							for (int repeatCount = 0; repeatCount < keyList.size() && repeatCount < repeatMax; repeatCount++) {
								// データ取得のためのMap取得
								int mapListIndex = groupMap.get(keyList.get(repeatCount)).intValue();
								Map<String, String> map = mapList.get(mapListIndex);

								// 繰り返しする子要素項目毎にデータ格納
								for (EigyoDRDefineItem child : childList) {
									int rowIndex = shiftCountManager.getRowIndexCurrent(child.getRowIndex());
									int colIndex = child.getColIndex();
									// 繰り返しによる行番号シフト
									if (defineItem.isVertical()) {
										rowIndex += repeatCount;
										if (repeatMax == Integer.MAX_VALUE) {
											// 行の複写挿入
											int fromRowIndex = shiftCountManager.getRowIndexShiftFrom(child.getRowIndex(), rowIndex);
											this.reportStrategy.cloneRows(sheetIndex, fromRowIndex, rowIndex);
										}
									} else {
										colIndex += repeatCount;
									}
									// セルにデータ格納
									String value = map.get(child.getName());
									if (value != null) {
										if (child.isNumeric()) {
											this.reportStrategy.setCellValue(sheetIndex, rowIndex, colIndex, Double.parseDouble(value));
										} else {
											this.reportStrategy.setCellValue(sheetIndex, rowIndex, colIndex, value);
										}
									}
								}
								// 列ループ終わり
							}
							// 行ループ終わり

							int overCount = keyList.size() - repeatMax;
							if (overCount > 0 && defineItem.getOverCountRow() > 0 && defineItem.getOverCountCol() > 0) {
								// 繰り返しあふれ件数を出力
								int rowIndex = shiftCountManager.getRowIndexCurrent(defineItem.getOverCountRow());
								int colIndex = defineItem.getOverCountCol();
								this.reportStrategy.setCellValue(sheetIndex, rowIndex, colIndex, overCount);
							}
						}
					}
					// 1シート分のデータ格納終わり
				} finally {
					defineDataManager.close();
				}
			}
			// 全シート処理終わり
		} catch (Exception e) {
			this.setProgress(PROGRESS_RATE_REPORT_OUTPUT_ERROR);
			// エラーログ
			BaseLogging.errorlog("営業日報データ書き込み処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
	}

	/**
	 * ファイル出力。
	 */
	protected void createReportFile() {
		try {
			this.reportStrategy.createReportFile(this.params.getOutputPath().getPath());
		} catch (Exception e) {
			this.setProgress(PROGRESS_RATE_REPORT_OUTPUT_ERROR);
			// エラーログ
			BaseLogging.errorlog("営業日報ファイル出力処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
	}

	/**
	 * 帳票操作クラス終了。
	 */
	protected void closeReportStrategy() {
		try {
			this.reportStrategy.close();
		} catch (Exception e) {
			this.setProgress(PROGRESS_RATE_REPORT_OUTPUT_ERROR);
			// エラーログ
			BaseLogging.errorlog("帳票操作クラス終了処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
	}
}
