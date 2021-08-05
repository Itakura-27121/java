package jp.aspit.batch.fcm;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

/**
 * 送信メッセージ用のクラス。
 *
 * @version Rev 21.7.29  V2A9-243 勤怠シフトアプリの開発
 */
public class Message {

	private static final String KEY_TITLE = "title";
	private static final String KEY_BODY = "body";
	private static final String KEY_NOTIFICATION = "notification";
	private static final String KEY_TOKEN = "token";
	private static final String KEY_MESSAGE = "message";

	/** 送信用のJsonObject */
	private JsonObject notificationMessage;

	/** プロジェクトID */
	private String projectId;

	/**
	 * コンストラクタ。
	 *
	 * @param title     タイトル
	 * @param body      メッセージボディ
	 * @param token     FCMトークン
	 * @param projectId プロジェクトID
	 */
	public Message(String title, String body, String token, String projectId) {
		JsonObject jNotification = new JsonObject();
		jNotification.addProperty(KEY_TITLE, title);
		jNotification.addProperty(KEY_BODY, body);

		JsonObject jMessage = new JsonObject();
		jMessage.add(KEY_NOTIFICATION, jNotification);
		jMessage.addProperty(KEY_TOKEN, token);

		this.notificationMessage = new JsonObject();
		notificationMessage.add(KEY_MESSAGE, jMessage);

		this.projectId = projectId;
	}

	/**
	 * 送信用のJsonObjectを返却する。
	 *
	 * @return 送信用のJsonObject
	 */
	public JsonObject getJsonObject() {
		return this.notificationMessage;
	}

	/**
	 * プロジェクトIDを返却する。
	 *
	 * @return プロジェクトID
	 */
	public String getProjectId() {
		return this.projectId;
	}

	@Override
	public String toString() {
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		return gson.toJson(this.notificationMessage);
	}
}
