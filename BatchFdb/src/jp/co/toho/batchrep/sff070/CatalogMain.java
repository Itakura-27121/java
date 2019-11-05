package jp.co.toho.batchrep.sff070;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;
import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;
import jp.co.toho.batchrep.BaseReportMain;
import jp.co.toho.batchrep.ReportParameters;
import jp.co.toho.batchrep.definedata.CatalogDefineDataLoader;
import jp.co.toho.batchrep.definedata.CatalogWriteFacade;
import jp.co.toho.reportStrategy.ReportStrategyFactory;
import jp.co.toho.reportStrategy.ReportStrategyFactory.ReportType;

/**
 * 食の安心（規格書・カタログ）出力処理クラス。<br>
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
public class CatalogMain extends BaseReportMain {

	/** 引数オプションパラメータのキー：仕入先CD */
	private static final String OPTIONAL_PARAMETER_KEY_SHIIRESAKI_CD = "SHIIRESAKI_CD";
	/** 引数オプションパラメータのキー：基準日 */
	private static final String OPTIONAL_PARAMETER_KEY_KIJUNBI = "KIJUNBI";
	/** 引数オプションパラメータのキー：会計単位 */
	private static final String OPTIONAL_PARAMETER_KEY_KAIKEI_TANI = "KAIKEI_TANI";
	/** 引数オプションパラメータのキー：JIコード */
	private static final String OPTIONAL_PARAMETER_KEY_JI_CD = "JI_CD";
	/** DAOインスタンス */
	private CatalogDao dao = null;
	/** ストアドプロシージャクエリ用パラメータ（1:セッションID、2:作成日時、3:仕入先CD、4:基準日、5:会計単位、6:JIコード） */
	private List<Object> queryParameters = new ArrayList<Object>();

	/**
	 * コンストラクタ。
	 * 
	 * @param params パラメータ情報
	 * @param dao DAOインスタンス
	 */
	public CatalogMain(ReportParameters params, CatalogDao dao) {
		super(params, dao);
		this.dao = dao;
		this.reportStrategy = ReportStrategyFactory.createStrategyReport(ReportType.EXCEL);
		// クエリパラメータ初期化
		this.queryParameters = new ArrayList<Object>();
		// セッションID
		this.queryParameters.add(this.params.getSessionId());
		// 作成日時
		this.queryParameters.add(this.params.getCreateDateString());
		// 仕入先CD
		try {
			this.queryParameters.add(Integer.valueOf(this.params.getOptionalParameter(OPTIONAL_PARAMETER_KEY_SHIIRESAKI_CD)));
		} catch (Exception e) {
			this.setProgress(PROGRESS_RATE_REPORT_OUTPUT_ERROR);
			throw new IllegalArgumentException("Wrong shiiresakiCd", e);
		}
		// 基準日
		this.queryParameters.add(this.params.getOptionalParameter(OPTIONAL_PARAMETER_KEY_KIJUNBI));
		// 会計単位
		this.queryParameters.add(this.params.getOptionalParameter(OPTIONAL_PARAMETER_KEY_KAIKEI_TANI));
		// JIコード
		if (this.params.getOptionalParameter(OPTIONAL_PARAMETER_KEY_JI_CD) != null) {
			this.queryParameters.add(this.params.getOptionalParameter(OPTIONAL_PARAMETER_KEY_JI_CD));
		} else {
			this.queryParameters.add("");
		}
	}

	/**
	 * 規格書・カタログ出力メイン処理。
	 * 
	 * @see jp.co.toho.batchrep.ReportMain#mainLogic()
	 */
	@Override
	public void mainLogic() {
		try {
			BaseLogging.checkPointLog("テンプレートファイル・項目定義ファイル存在チェック・出力先確保");
			checkExistTemplateFile();
			try {
				File oldFile = new File(this.params.getOutputPath(), this.params.getOutputPath() + ".old");
				this.params.getOutputPath().renameTo(oldFile);
				oldFile.deleteOnExit();
			} catch (Exception e) {
				this.setProgress(PROGRESS_RATE_REPORT_OUTPUT_ERROR);
				// エラーログ
				BaseLogging.errorlog("ファイル出力先エラー");
				BaseLogging.errorlog(e);
				throw new DataAccessException(e);
			}
			setProgress(PROGRESS_RATE_30);

			BaseLogging.checkPointLog("項目定義情報取得処理");
			CatalogWriteFacade writeFacade = getCatalogWriteFacade();
			setProgress(PROGRESS_RATE_40);

			BaseLogging.checkPointLog("帳票データ取得処理");
			List<Map<String, String>> reportDataList = getReportDataList();
			BaseLogging.eventlog("データレコード数＝%1$d", reportDataList.size());
			setProgress(PROGRESS_RATE_50);

			BaseLogging.checkPointLog("帳票操作クラス開始");
			openReportStrategy();

			BaseLogging.checkPointLog("テンプレートファイル読込み");
			loadTemplateFile();
			setProgress(PROGRESS_RATE_60);

			BaseLogging.checkPointLog("データ書き込み");
			try {
				writeFacade.writeData(this.reportStrategy, reportDataList);
				setProgress(PROGRESS_RATE_70);
			} catch (Exception e) {
				this.setProgress(PROGRESS_RATE_REPORT_OUTPUT_ERROR);
				// エラーログ
				BaseLogging.errorlog("帳票データ書き込み処理エラー");
				BaseLogging.errorlog(e);
				throw new DataAccessException(e);
			}

			BaseLogging.checkPointLog("ファイル出力");
			createReportFile(this.params.getOutputPath());
			setProgress(PROGRESS_RATE_80);

			BaseLogging.checkPointLog("帳票操作クラス終了");
			closeReportStrategy();
			setProgress(PROGRESS_RATE_90);
		} catch (DataAccessException e) {
			try {
				File errFile = new File(this.params.getOutputPath().getParentFile(), this.params.getOutputPath().getName() + ".err");
				PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(errFile)));
				// エラーファイルにエラー情報出力
				DateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
				pw.println("発生日時　　　　：" + df.format(new Date()));
				pw.println("プログラム定義　：" + this.params.getMstTemplateData().getProgram());
				pw.println("クエリパラメータ：" + this.queryParameters);
				pw.println("スタックトレース");
				e.printStackTrace(pw);
				pw.close();
			} catch (Exception ignore) {
			}
			throw e;
		}
	}

	/**
	 * 項目定義情報取得処理。 DOMを使用してLOADする。
	 * 
	 * @return 項目定義情報管理インスタンス
	 */
	private CatalogWriteFacade getCatalogWriteFacade() {
		try {
			File defineFile = new File(BatchFdbPropertiesLoader.getTemplateFilePath() + this.params.getMstTemplateData().getDefineFileNm());
			return CatalogDefineDataLoader.loadDefineData(defineFile);
		} catch (Exception e) {
			setProgress(PROGRESS_RATE_LOAD_DEFINE_ERROR);
			// エラーログ
			BaseLogging.errorlog("項目定義ファイル読込処理エラー");
			BaseLogging.errorlog(e);
			throw new DataAccessException(e);
		}
	}

	/**
	 * 帳票データ取得処理。
	 * 
	 * @return 帳票データリスト((キー:項目名、値:値)であるMapのList)
	 */
	private List<Map<String, String>> getReportDataList() {
		List<Map<String, String>> reportDataList;
		try {
			int programType = this.params.getMstTemplateData().getProgramType();
			switch (programType) {
			case 0:
				// ストアドプロシージャ実行
				reportDataList = this.dao.callSelectReportDataProcedure(this.params.getMstTemplateData().getProgram(), this.queryParameters);
				break;
			default:
				throw new IllegalArgumentException("Unsupported programType. " + programType);
			}
		} catch (Exception e) {
			// エラーログ
			StringBuilder buf = new StringBuilder();
			buf.append("帳票データ取得処理エラー").append(System.getProperty("line.separator"));
			buf.append(e).append(System.getProperty("line.separator"));
			buf.append("プログラム定義　：" + this.params.getMstTemplateData().getProgram()).append(System.getProperty("line.separator"));
			buf.append("クエリパラメータ：" + this.queryParameters);
			BaseLogging.errorlog(buf.toString());
			throw new DataAccessException(e);
		}
		if (reportDataList == null) {
			// エラーログ
			Exception e = new NullPointerException();
			StringBuilder buf = new StringBuilder();
			buf.append("帳票データ取得処理エラー").append(System.getProperty("line.separator"));
			buf.append(e).append(System.getProperty("line.separator"));
			buf.append("プログラム定義　：" + this.params.getMstTemplateData().getProgram()).append(System.getProperty("line.separator"));
			buf.append("クエリパラメータ：" + this.queryParameters);
			BaseLogging.errorlog(buf.toString());
			throw new DataAccessException(e);
		}
		if (reportDataList.isEmpty()) {
			// エラーログ
			StringBuilder buf = new StringBuilder();
			buf.append("帳票データ取得処理エラー").append(System.getProperty("line.separator"));
			buf.append("帳票データ０件").append(System.getProperty("line.separator"));
			buf.append("プログラム定義　：" + this.params.getMstTemplateData().getProgram()).append(System.getProperty("line.separator"));
			buf.append("クエリパラメータ：" + this.queryParameters);
			BaseLogging.errorlog(buf.toString());
			throw new DataAccessException("帳票データ０件");
		}
		return reportDataList;
	}
}
