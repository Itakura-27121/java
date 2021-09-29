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

	/** 通知処理ID */
	private long id;

	/**
	 * コンストラクタ。
	 * @param title     タイトル
	 * @param body      メッセージボディ
	 * @param token     FCMトークン
	 * @param projectId 通知処理ID
	 */
	public Message(long id, String title, String body, String token) {
		this.id = id;

		JsonObject jNotification = new JsonObject();
		jNotification.addProperty(KEY_TITLE, title);
		jNotification.addProperty(KEY_BODY, body);

		JsonObject jMessage = new JsonObject();
		jMessage.add(KEY_NOTIFICATION, jNotification);
		jMessage.addProperty(KEY_TOKEN, token);

		this.notificationMessage = new JsonObject();
		notificationMessage.add(KEY_MESSAGE, jMessage);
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
	 * 通知処理IDを返却する。
	 *
	 * @return 通知処理ID
	 */
	public long getId() {
		return this.id;
	}

	@Override
	public String toString() {
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		return gson.toJson(this.notificationMessage);
	}
}
