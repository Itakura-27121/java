package jp.aspit.batch.fcm;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.auth.oauth2.GoogleCredentials;

/**
 * FCMによるPUSH通知のメインクラスです。
 *
 * @version Rev 21.7.29  V2A9-243 勤怠シフトアプリの開発
 */
public class Main {
	/** ベースURL */
	private static final String BASE_URL = "https://fcm.googleapis.com/v1/projects/%s/messages:send";
	/** メッセージスコープ */
	private static final String MESSAGING_SCOPE = "https://www.googleapis.com/auth/firebase.messaging";

	/** ロガー */
	private final Logger logger = LoggerFactory.getLogger(getClass());

	/** コンフィグ設定 */
	private final Properties prop = new Properties();

	/** 通知識別キー */
	private String key = null;

	/** 最終エラー */
	private String errorMessage = null;

	/**
	 * コンストラクタ。
	 *
	 * @param key 通知識別キー
	 * @throws IOException コンフィグの読み込みに失敗した場合
	 */
	public Main(String key) throws IOException {
		this.key = key;
		this.prop.load(Files.newBufferedReader(Paths.get("BatchFcm.properties")));
	}

	/**
	 * メインメソッド。
	 *
	 * @param args 起動引数
	 */
	public static void main(String[] args) {
		Logger logger = LoggerFactory.getLogger(Main.class);

		logger.debug("START : {}", Arrays.toString(args));
		if (args.length >= 1) {
			String key = args[0];
			try {
				Main main = new Main(key);
				main.execute();
			} catch (IOException e) {
				logger.error("load config failed", e);
			}
		} else {
			logger.warn("No Argument");
		}
		logger.debug("END : {}", Arrays.toString(args));
	}

	/**
	 * PUSH通知の送信処理を実行する。
	 */
	private void execute() {
		logger.debug("execute() : BEGIN");
		DateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		String beginTime = df.format(new Date());
		String url = prop.getProperty("database.url");
		String user = prop.getProperty("database.user");
		String password = prop.getProperty("database.pass");
		int timeout;
		try {
			timeout = Integer.parseInt(prop.getProperty("database.timeout"));
		} catch (Exception e) {
			timeout = 180;
		}
		try (Dao dao = new Dao(url, user, password, timeout)) {
			// 送信メッセージリスト取得
			List<Message> list = selectMessageList(dao, beginTime);

			String projectId = prop.getProperty("firebase.project.name");
			String accessToken = this.getAccessToken();
			for (Message message : list) {
				try {
					// FCMメッセージ送信
					if (this.sendMessage(projectId, accessToken, message)) {
						// 送信済みメッセージの削除
						dao.deleteZFcmSendMessage(message.getId());
					} else {
						// 送信エラーの登録
						dao.updateZFcmSendMessageForError(message.getId(), errorMessage);
					}
				} catch (SQLException e) {
					logger.error("execute() : DB Error.", e);
				}
			}

		} catch (Exception e) {
			logger.error("execute() : Failed.", e);
		} finally {
			logger.debug("execute() : END");
		}
	}

	/**
	 * 送信メッセージリスト取得処理。
	 *
	 * @param dao       DAOクラス
	 * @param beginTime 処理開始日時
	 * @return 送信対象メッセージリスト
	 * @throws SQLException
	 */
	private List<Message> selectMessageList(Dao dao, String beginTime) throws SQLException {
		for (int i = 0; i <= 3; i++) {
			if (i > 0) {
				logger.debug("selectMessageList() : retry {}", i);
			}
			try {
				return dao.selectMessageList(this.key, beginTime);
			} catch (SQLException e) {
				if (i == 3) {
					throw e;
				}
			}
			try {
				Thread.sleep(5000);
			} catch (InterruptedException ignore) {
			}
		}
		return null;
	}

	/**
	 * メッセージ送信処理。
	 *
	 * @param projectId   FirebaseプロジェクトID
	 * @param accessToken アクセストークン
	 * @param message     送信メッセージ
	 * @return 送信結果
	 * @throws IOException
	 */
	private boolean sendMessage(String projectId, String accessToken, Message message) {
		errorMessage = "";
		for (int i = 0; i <= 3; i++) {
			if (i > 0) {
				logger.debug("sendMessage() : retry {}", i);
			}
			try {
				URL url = new URL(String.format(BASE_URL, projectId));
				HttpURLConnection urlConn = (HttpURLConnection) url.openConnection();
				urlConn.setRequestProperty("Authorization", "Bearer " + accessToken);
				urlConn.setRequestProperty("Content-Type", "application/json; UTF-8");
				urlConn.setDoOutput(true);
				OutputStreamWriter writer = new OutputStreamWriter(urlConn.getOutputStream(), "UTF-8");
				writer.write(message.getJsonObject().toString());
				writer.flush();
				writer.close();

				int responseCode = urlConn.getResponseCode();
				if (responseCode == 200) {
					// 送信成功
					logger.info("Message sent to Firebase for delivery : id={}", message.getId());
					logger.info("Response : {}", loadByStream(urlConn.getInputStream()));
					return true;
				} else {
					// 送信エラー
					errorMessage = responseCode + ":" + loadByStream(urlConn.getErrorStream());
					logger.error("Unable to send message to Firebase : id={} : {}", message.getId(), errorMessage);
				}
			} catch (IOException e) {
				// 送信エラー
				logger.error("Unable to send message to Firebase : id={}", message.getId());
				logger.error("Exception : ", e);
				errorMessage = e.toString();
			}
			try {
				Thread.sleep(5000);
			} catch (InterruptedException ignore) {
			}
		}
		//リトライオーバー
		return false;

	}

	/**
	 * 送信のためのアクセストークン取得処理。
	 *
	 * @return アクセストークン
	 * @throws IOException
	 * @throws FileNotFoundException
	 */
	private String getAccessToken() throws FileNotFoundException, IOException {
		GoogleCredentials googleCredentials = GoogleCredentials
				.fromStream(new FileInputStream(prop.getProperty("account.file.path")))
				.createScoped(Arrays.asList(MESSAGING_SCOPE));
		String accessToken = googleCredentials.refreshAccessToken().getTokenValue();
		return accessToken;
	}

	/**
	 * 送信結果のInputStreamを文字列にして返却する。
	 *
	 * @param inputStream 送信結果のInputStream
	 * @return 結果文字列
	 */
	private static String loadByStream(InputStream inputStream) {
		StringBuilder stringBuilder = new StringBuilder();
		try (Scanner scanner = new Scanner(inputStream)) {
			while (scanner.hasNext()) {
				stringBuilder.append(scanner.nextLine());
			}
		}
		return stringBuilder.toString();
	}

}
