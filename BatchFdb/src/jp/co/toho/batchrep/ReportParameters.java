package jp.co.toho.batchrep;

import java.io.File;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 帳票出力のパラメータ情報クラス。
 * <ul>
 * <li>0:処理プログラム特定キー</li>
 * <li>1:イベントログファイル名</li>
 * <li>2:イベントログ出力フラグ</li>
 * <li>3:SESSIONID</li>
 * <li>4:作成日時</li>
 * <li>5:ユーザID</li>
 * <li>6:プログラムID</li>
 * <li>7:出力テンプレートID</li>
 * <li>8:ファイルパス</li>
 * <li>9～:オプションパラメータ(KEY=VALUE形式)</li>
 * </ul>
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 * @version Rev 11.9.20 optionalMapを追加 by 吉村
 */
public class ReportParameters {

	/** 必須引数長 */
	private static final int ARGUMENT_LENGTH = 9;
	/** 引数INDEX:0:処理プログラム特定キー */
	private static final int ARG_IDX_CLASS_KEYWORD = 0;
	/** 引数INDEX:1:イベントログファイル名 */
	private static final int ARG_IDX_OUT_LOG_NAME = 1;
	/** 引数INDEX:2:イベントログ出力フラグ */
	private static final int ARG_IDX_OUT_LOG_FLG = 2;
	/** 引数INDEX:3:SESSIONID */
	private static final int ARG_IDX_SESSION_ID = 3;
	/** 引数INDEX:4:作成日時 */
	private static final int ARG_IDX_CREATE_DATE = 4;
	/** 引数INDEX:5:ユーザID */
	private static final int ARG_IDX_USER_ID = 5;
	/** 引数INDEX:6:プログラムID */
	private static final int ARG_IDX_PROGRAM_ID = 6;
	/** 引数INDEX:7:テンプレートID */
	private static final int ARG_IDX_TEMPLATE_ID = 7;
	/** 引数INDEX:8:ファイルパス */
	private static final int ARG_IDX_OUTPUT_PATH = 8;
	/** 引数INDEX:9:オプションパラメータ */
	private static final int ARG_IDX_OPTIONAL = 9;

	/** 処理プログラム特定キー */
	private String classKeyword;
	/** イベントログファイル名 */
	private String outLogName;
	/** イベントログ出力フラグ */
	private String outLogFlg;
	/** SESSIONID */
	private String sessionId;
	/** 作成日時 */
	private Date createDate;
	/** ユーザID */
	private String userId;
	/** プログラムID */
	private String programId;
	/** テンプレートID */
	private int templateId;
	/** ファイルパス */
	private File outputPath;
	/** オプションパラメータ */
	private Map<String, String> optionalMap = new LinkedHashMap<String, String>();

	/** 作成日時用のDateFormat */
	private DateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
	/** テンプレート情報 */
	private MstTemplateData mstTemplateData;

	/**
	 * コンストラクタ。
	 * 
	 * @param args バッチ起動引数
	 */
	ReportParameters(String[] args) {
		// 引数解析処理
		if (args.length < ARGUMENT_LENGTH) {
			throw new IllegalArgumentException("Arguments are short.");
		}
		this.classKeyword = args[ARG_IDX_CLASS_KEYWORD];
		this.outLogName = args[ARG_IDX_OUT_LOG_NAME];
		this.outLogFlg = args[ARG_IDX_OUT_LOG_FLG];
		try {
			int intOutLogFlg = Integer.parseInt(this.outLogFlg);
			int intEventlogFlg = Integer.parseInt(System.getProperty("aspit.eventlog.flg"));
			if (intEventlogFlg > intOutLogFlg) {
				this.outLogFlg = Integer.toString(intEventlogFlg);
			}
		} catch (Exception ignore) {
		}
		this.sessionId = args[ARG_IDX_SESSION_ID];
		try {
			DateFormat dfForInput = new SimpleDateFormat("yyyy/MM/dd-HH:mm:ss");
			this.createDate = dfForInput.parse(args[ARG_IDX_CREATE_DATE]);
		} catch (ParseException e) {
			throw new IllegalArgumentException("Wrong createDate", e);
		}
		this.userId = args[ARG_IDX_USER_ID];
		this.programId = args[ARG_IDX_PROGRAM_ID];
		try {
			this.templateId = Integer.parseInt(args[ARG_IDX_TEMPLATE_ID]);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Wrong templateId", e);
		}
		try {
			this.outputPath = new File(args[ARG_IDX_OUTPUT_PATH]);
		} catch (Exception e) {
			throw new IllegalArgumentException("Wrong outputPath", e);
		}
		if (this.outputPath.isDirectory()) {
			throw new IllegalArgumentException(String.format("Wrong outputPath : %1$s", args[ARG_IDX_OUTPUT_PATH]));
		} else if (this.outputPath.isFile()) {
			if (!this.outputPath.canWrite()) {
				throw new IllegalArgumentException(String.format("Wrong outputPath : %1$s", args[ARG_IDX_OUTPUT_PATH]));
			}
		}
		for (int i = ARG_IDX_OPTIONAL; i < args.length; i++) {
			try {
				// 10番目以降の引数はKEY=VALUE
				int splitIndex = args[i].indexOf("=");
				String key = args[i].substring(0, splitIndex);
				String value = args[i].substring(splitIndex + 1);
				this.optionalMap.put(key, value);
			} catch (Exception ignore) {
			}
		}
	}

	/**
	 * 処理プログラム特定キーを取得します。
	 * 
	 * @return 処理プログラム特定キー
	 */
	public String getClassKeyword() {
		return classKeyword;
	}

	/**
	 * イベントログファイル名を取得します。
	 * 
	 * @return イベントログファイル名
	 */
	public String getOutLogName() {
		return outLogName;
	}

	/**
	 * イベントログ出力フラグを取得します。
	 * 
	 * @return イベントログ出力フラグ
	 */
	public String getOutLogFlg() {
		return outLogFlg;
	}

	/**
	 * SESSIONIDを取得します。
	 * 
	 * @return SESSIONID
	 */
	public String getSessionId() {
		return sessionId;
	}

	/**
	 * 作成日時を文字列(yyyy/MM/dd HH:mm:ss形式)で取得します。
	 * 
	 * @return 作成日時
	 */
	public String getCreateDateString() {
		return df.format(this.createDate);
	}

	/**
	 * ユーザIDを取得します。
	 * 
	 * @return ユーザID
	 */
	public String getUserId() {
		return userId;
	}

	/**
	 * プログラムIDを取得します。
	 * 
	 * @return プログラムID
	 */
	public String getProgramId() {
		return programId;
	}

	/**
	 * テンプレートIDを取得します。
	 * 
	 * @return 出力テンプレートID
	 */
	public int getTemplateId() {
		return templateId;
	}

	/**
	 * ファイルパスを取得します。
	 * 
	 * @return ファイルパス
	 */
	public File getOutputPath() {
		return outputPath;
	}

	/**
	 * オプションパラメータを取得します。
	 * 
	 * @param key オプションパラメータ用のKEY
	 * @return オプションパラメータ
	 */
	public String getOptionalParameter(String key) {
		return optionalMap.get(key);
	}

	/**
	 * オプションパラメータのキーセットを取得します。
	 * 
	 * @return オプションパラメータのキーセット
	 */
	public Set<String> getOptionalParameterKeys() {
		return optionalMap.keySet();
	}

	/**
	 * オプションパラメータの文字列表現を取得します。
	 * 
	 * @return オプションパラメータの文字列表現
	 */
	public String getOptionalParametersString() {
		return optionalMap.toString();
	}

	/**
	 * テンプレート情報を取得します。
	 * 
	 * @return テンプレート情報
	 */
	public MstTemplateData getMstTemplateData() {
		return mstTemplateData;
	}

	/**
	 * テンプレート情報を設定します。
	 * 
	 * @param mstTemplateData テンプレート情報
	 */
	public void setMstTemplateData(MstTemplateData mstTemplateData) {
		this.mstTemplateData = mstTemplateData;
	}

}
