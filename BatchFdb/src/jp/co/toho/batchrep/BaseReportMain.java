package jp.co.toho.batchrep;

import java.io.File;
import java.io.IOException;

import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;
import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;
import jp.co.toho.reportStrategy.IReportStrategy;

/**
 * 基本的な帳票出力のメイン処理用基底クラス。<br>
 * 
 * @version Rev 11.9.20 新規作成 by 吉村
 */
public abstract class BaseReportMain extends ReportMain {

	/** 処理率：995:帳票出力失敗 */
	protected static final int PROGRESS_RATE_REPORT_OUTPUT_ERROR = 995;
	/** 処理率：996:データベースエラー */
	protected static final int PROGRESS_RATE_DATABASE_ERROR = 996;
	/** 処理率：997:テンプレートファイル読込エラー */
	protected static final int PROGRESS_RATE_LOAD_TEMPLATE_ERROR = 997;
	/** 処理率：998:項目定義ファイル読込エラー */
	protected static final int PROGRESS_RATE_LOAD_DEFINE_ERROR = 998;
	/** 帳票操作オブジェクト */
	protected IReportStrategy reportStrategy;
	/** テンプレートファイルパス */
	private File templateFilePath;

	/**
	 * コンストラクタ。
	 * 
	 * @param params パラメータ情報
	 * @param dao DAOインスタンス
	 */
	public BaseReportMain(ReportParameters params, ReportDao dao) {
		super(params, dao);
		this.templateFilePath = new File(BatchFdbPropertiesLoader.getTemplateFilePath() + this.params.getMstTemplateData().getTemplateFileNm());
	}

	/**
	 * テンプレートファイル・項目定義ファイル存在チェック
	 */
	protected void checkExistTemplateFile() {
		File defineFile = new File(BatchFdbPropertiesLoader.getTemplateFilePath() + this.params.getMstTemplateData().getDefineFileNm());
		if (!defineFile.isFile() || !defineFile.exists()) {
			setProgress(PROGRESS_RATE_LOAD_DEFINE_ERROR);
			BaseLogging.errorlog("項目定義ファイル読込処理エラー");
			throw new DataAccessException(new IOException("項目定義ファイルが存在しません。[" + defineFile + "]"));
		}
		File templateFile = new File(this.templateFilePath.getPath());
		if (!templateFile.isFile() || !templateFile.exists()) {
			setProgress(PROGRESS_RATE_LOAD_TEMPLATE_ERROR);
			BaseLogging.errorlog("帳票テンプレートファイル読込み処理エラー");
			throw new DataAccessException(new IOException("テンプレートファイルが存在しません。[" + templateFile + "]"));
		}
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
			BaseLogging.errorlog(e);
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
			BaseLogging.errorlog("帳票テンプレートファイル読込み処理エラー");
			BaseLogging.errorlog(e);
			throw new DataAccessException(e);
		}
	}

	/**
	 * ファイル出力。
	 * 
	 * @param outputFile 出力先ファイル
	 */
	protected void createReportFile(File outputFile) {
		try {
			this.reportStrategy.createReportFile(outputFile.getPath());
		} catch (Exception e) {
			this.setProgress(PROGRESS_RATE_REPORT_OUTPUT_ERROR);
			// エラーログ
			BaseLogging.errorlog("帳票ファイル出力処理エラー");
			BaseLogging.errorlog(e);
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
			BaseLogging.errorlog(e);
			throw new DataAccessException(e);
		}
	}
}
