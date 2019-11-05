package jp.co.toho.batchrep.eigyodr;

import jp.co.toho.BaseLogging;
import jp.co.toho.DataAccessException;
import jp.co.toho.batchrep.ReportParameters;
import jp.co.toho.batchrep.SvfProcessBuilderFactory;

/**
 * 営業日報出力処理のメインクラス(Pdf用)。<br>
 * Excel/Calcと共通な部分が無いため、mainLogic()をオーバーライド。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
public class EigyoDRMain2 extends EigyoDRMain {

	/**
	 * コンストラクタ。
	 * 
	 * @param params パラメータ情報
	 * @param dao DAOインスタンス
	 */
	public EigyoDRMain2(ReportParameters params, EigyoDRDao dao) {
		super(params, dao);
	}

	/**
	 * 営業日報出力メイン処理。<br>
	 * SVFを起動し、待ち合わせる。
	 * 
	 * @see jp.co.toho.batchrep.ReportMain#mainLogic()
	 */
	@Override
	public void mainLogic() {
		int returnCd;
		try {
			// ユーザID
			String userId = params.getUserId();
			// プログラムID
			String programId = params.getProgramId();
			// 出力ファイル名(PDF)
			String outputFileName = params.getOutputPath().getName();
			// レイアウトファイル名(XML)
			String layoutFileName = params.getMstTemplateData().getTemplateFileNm();
			// SQL
			String sql = String.format(params.getMstTemplateData().getProgram(), this.params.getSessionId(), this.params.getCreateDateString());

			// ProcessBuilderを利用して実行
			ProcessBuilder processBuilder = SvfProcessBuilderFactory.getProcessBuilder(userId, programId, outputFileName, layoutFileName, sql);
			BaseLogging.eventlog("PDF作成SVF呼び出し：" + processBuilder.command());
			Process process = processBuilder.start();

			// 終了待ち合わせ
			returnCd = process.waitFor();

		} catch (Exception e) {
			this.setProgress(PROGRESS_RATE_REPORT_OUTPUT_ERROR);
			// エラーログ
			BaseLogging.errorlog("PDF作成SVF呼び出し処理エラー");
			BaseLogging.errorlog("【" + e + "】" + e.getMessage());
			throw new DataAccessException(e);
		}
		if (returnCd != 0) {
			this.setProgress(PROGRESS_RATE_REPORT_OUTPUT_ERROR);
			// エラーログ
			BaseLogging.errorlog("PDF作成SVF呼び出し処理エラー");
			throw new DataAccessException();
		}
	}
}