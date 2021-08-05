package jp.aspit.batch.fcm;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.auth.oauth2.GoogleCredentials;

/**
 * PUSH通知の送信クラス。
 *
 * @version Rev 21.7.29  V2A9-243 勤怠シフトアプリの開発
 */
public class Notifier {
	/** ベースURL */
	private static final String BASE_URL = "https://fcm.googleapis.com/v1/projects/%s/messages:send";
	/** メッセージスコープ */
	private static final String MESSAGING_SCOPE = "https://www.googleapis.com/auth/firebase.messaging";

	/** ロガー */
	private final Logger logger = LoggerFactory.getLogger(getClass());

	/** ID */
	private int id;

	/**
	 * コンストラクタ
	 *
	 * @param id ID
	 */
	public Notifier(int id) {
		this.id = id;
	}

	/**
	 * PUSH通知の送信処理を実行する。
	 */
	public void execute() {
		logger.debug("START : {}", this.id);
		try {
			List<Message> list = this.getNotificationMessages();

			if (list.isEmpty()) {
				logger.debug("No message.");
			} else {
				for (Message message : list) {
					this.sendMessage(message);
				}

			}
		} catch (Exception e) {
			logger.debug("Exception", e);
		} finally {
			logger.debug("END : {}", this.id);
		}
	}

	/**
	 * 送信メッセージの取得処理。
	 *
	 * @return 送信メッセージリスト
	 */
	private List<Message> getNotificationMessages() {
		// TODO DBからメッセージの為の情報を取得する・・・ハズだがとりあえずはテストメソッド呼び出し。
		try (Dao dao = new Dao("jdbc:sqlserver://aspitdbdev2012;databaseName=aspit;", "sa", "sa")) {
			String result = dao.selectTest();
			logger.debug("dao.selectTest() result={}", result);
		} catch (ClassNotFoundException e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		} catch (SQLException e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		} catch (Exception e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		}

		// TODO とりあえず固定メッセージ
		Message message = new Message("FcmTest", "Notification message",
				"ck7nEiYBSte38-LpyB9EMR:APA91bG0nFnq9pjXE1EL0g7XNKiKHbvZjstOw25bdEtsbmhuusV-nv67GHex5sdB6uUsqk54y-r98pVJWgvuDPH8H6B0_An3P486Ne-1abqPoouFySK03qvWQYrhGUkNMkICuLMBxkP_",
				"aspit-app");
		List<Message> list = Stream.of(message).collect(Collectors.toList());
		return list;
	}

	/**
	 * メッセージ送信処理。
	 *
	 * @param message メッセージ
	 * @throws IOException
	 */
	private void sendMessage(Message message) throws IOException {
		URL url = new URL(String.format(BASE_URL, message.getProjectId()));
		HttpURLConnection connection = (HttpURLConnection) url.openConnection();
		connection.setRequestProperty("Authorization", "Bearer " + this.getAccessToken());
		connection.setRequestProperty("Content-Type", "application/json; UTF-8");
		connection.setDoOutput(true);
		OutputStreamWriter writer = new OutputStreamWriter(connection.getOutputStream(), "UTF-8");
		writer.write(message.getJsonObject().toString());
		writer.flush();
		writer.close();

		int responseCode = connection.getResponseCode();
		if (responseCode == 200) {
			logger.info("Message sent to Firebase for delivery, response:{}",
					inputstreamToString(connection.getInputStream()));
		} else {
			logger.info("Unable to send message to Firebase:{}", inputstreamToString(connection.getErrorStream()));
		}
	}

	/**
	 * 送信のためのアクセストークン取得処理。
	 *
	 * @return アクセストークン
	 * @throws IOException
	 * @throws FileNotFoundException
	 */
	private String getAccessToken() throws FileNotFoundException, IOException {
		// TODO 現在の記述の場合、service-account.jsonはカレントフォルダ想定。パス指定できた方が？
		GoogleCredentials googleCredentials = GoogleCredentials.fromStream(new FileInputStream("service-account.json"))
				.createScoped(Arrays.asList(MESSAGING_SCOPE));
		String accessToken = googleCredentials.refreshAccessToken().getTokenValue();
		return accessToken;
	}

	/**
	 * 送信結果のInputStreamを文字列にして返却する。
	 *
	 * @param inputStream 送信結果のInputStream
	 * @return 結果文字列
	 * @throws IOException
	 */
	private static String inputstreamToString(InputStream inputStream) throws IOException {
		StringBuilder stringBuilder = new StringBuilder();
		try (Scanner scanner = new Scanner(inputStream)) {
			while (scanner.hasNext()) {
				stringBuilder.append(scanner.nextLine());
			}
		}
		return stringBuilder.toString();
	}

}
