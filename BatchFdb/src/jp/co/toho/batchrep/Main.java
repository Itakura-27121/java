package jp.co.toho.batchrep;

import jp.co.toho.BaseLogging;
import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;

/**
 * 帳票出力のMainクラス。<br>
 * ここから開始。<br>
 * 引数については、ReportParametersを参照。
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
public class Main {

	// MEMO
	// ・このjp.co.toho.batchrepパッケージは一切手を加えずに個別の帳票作成処理を追加できるように設計してある。
	// ・帳票を追加したい場合、以下の3つのクラスを作成すること。
	// 　・ReportFactoryを継承するファクトリクラス
	// 　・ReportDaoを継承するDAOクラス
	// 　・ReportMainを継承するメインクラス
	// ・ファクトリクラスは"コマンドラインに渡すキーワード+Factory"というクラス名にする。
	// 　（例："jp.co.toho.batchrep.eigyodr.EigyoDR"+"Factory"）
	// ・ファクトリクラスは抽象メソッド２つをオーバーライドするだけでよい。
	// ・DAOクラスの中身は自由に作成してよい。全く不要な場合、ReportDaoで代用可能。
	// ・メインクラスのmainLogicに帳票作成の主処理を実装する。
	//
	// 注意
	// ・コマンド引数を増やそうなどと考えないこと。パラメータはDBを経由させる。
	// ・営業日報では[WZ_ﾊﾞｯﾁ処理ﾊﾟﾗﾒｰﾀ]を使うが、このテーブルはJavaプログラム内に一切出てこない。
	// ・営業日報ではストアドプロシージャを呼び出すが、ストアドプロシージャ名はJavaプログラム内に一切出てこない。

	/**
	 * 帳票出力の開始処理。
	 * 
	 * @param args コマンドライン引数
	 */
	public static void main(String[] args) {
		Main main;
		try {
			main = new Main(new ReportParameters(args));
			main.mainLogic();
		} catch (Exception e) {
			e.printStackTrace();
			System.exit(1);
			return;
		}
		System.exit(0);
		return;
	}

	/** パラメータ情報 */
	private ReportParameters params = null;
	/** ファクトリ */
	private ReportFactory factory;
	/** DAO */
	private ReportDao dao;
	/** SESSIONID */
	private String sessionId;
	/** 作成日時 */
	private String createDate;

	/**
	 * コンストラクタ。
	 * 
	 * @param params パラメータ情報
	 * @throws Exception エラー発生時
	 */
	public Main(ReportParameters params) throws Exception {
		this.params = params;
		// 設定ファイルの読込み
		BatchFdbPropertiesLoader.initialize();

		// ログ機能初期化・初期ログ出力
		BaseLogging.inisitalize(params.getOutLogFlg(), BatchFdbPropertiesLoader.getLogFolder(), params.getOutLogName());
		BaseLogging.checkPointLog("処理開始・初期インスタンス生成");
		BaseLogging.debuglog("java.version           :%1$s", System.getProperty("java.version"));
		BaseLogging.debuglog("user.name              :%1$s", System.getProperty("user.name"));
		BaseLogging.eventlog("処理メインクラス       :%1$s", params.getClassKeyword());
		BaseLogging.eventlog("イベントログファイル名 :%1$s", params.getOutLogName());
		BaseLogging.eventlog("イベントログ出力フラグ :%1$s", params.getOutLogFlg());
		BaseLogging.eventlog("SESSIONID              :%1$s", params.getSessionId());
		BaseLogging.eventlog("作成日時               :%1$s", params.getCreateDateString());
		BaseLogging.eventlog("ユーザID               :%1$s", params.getUserId());
		BaseLogging.eventlog("プログラムID           :%1$s", params.getProgramId());
		BaseLogging.eventlog("テンプレートID         :%1$d", params.getTemplateId());
		BaseLogging.eventlog("ファイルパス           :%1$s", params.getOutputPath().getAbsolutePath());
		BaseLogging.eventlog("オプションパラメータ   :%1$s", params.getOptionalParametersString());

		// ファクトリ取得・DAO取得
		factory = ReportFactory.getFactory(params.getClassKeyword());
		dao = factory.getReportDao();
		sessionId = params.getSessionId();
		createDate = params.getCreateDateString();
	}

	/**
	 * メイン処理。
	 * 
	 * @throws Exception エラー発生時
	 */
	public void mainLogic() throws Exception {

		BaseLogging.eventlog("◆◆◆処理開始◆◆◆");
		setProgress(ReportMain.PROGRESS_RATE_10);

		BaseLogging.checkPointLog("テンプレート情報取得");
		try {
			MstTemplateData mstTemplateData = dao.selectMstTemplateData(params.getTemplateId());
			if (mstTemplateData == null) {
				throw new Exception("selectMstTemplateData");
			}
			params.setMstTemplateData(mstTemplateData);
			setProgress(ReportMain.PROGRESS_RATE_20);
		} catch (Exception e) {
			setProgress(ReportMain.PROGRESS_RATE_GET_TEMPLATE_DATA_ERROR);
			// エラーログ
			BaseLogging.errorlog("テンプレート情報取得エラー");
			BaseLogging.errorlog(e);
			e.printStackTrace();
			System.exit(1);
			return;
		}

		try {
			BaseLogging.checkPointLog("メインクラス取得・メイン処理開始");
			ReportMain reportMain = factory.getReportMain(params);
			reportMain.mainLogic();

			// 終了処理
			BaseLogging.eventlog("◆◆◆処理終了◆◆◆");
			setProgress(ReportMain.PROGRESS_RATE_100);
		} finally {
			if (this.dao != null) {
				try {
					this.dao.close();
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			BaseLogging.checkPointLog("処理終了");
		}
	}

	/**
	 * 処理率設定処理。
	 * 
	 * @param percent 処理パーセント
	 */
	private void setProgress(int percent) {
		dao.setProgress(sessionId, createDate, percent);
	}
}
