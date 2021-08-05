package jp.aspit.batch.fcm;

import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * FCMによるPUSH通知のメインクラスです。
 *
 * @version Rev 21.7.29  V2A9-243 勤怠シフトアプリの開発
 */
public class Main {

	/**
	 * メインメソッド。
	 *
	 * @param args 起動引数
	 */
	public static void main(String[] args) {
		Logger logger = LoggerFactory.getLogger(Main.class);

	    logger.debug("START : {}", Arrays.toString(args));
	    for (String arg : args) {
		    try {
				(new Notifier(Integer.parseInt(arg))).execute();
			} catch (NumberFormatException e) {
				logger.warn("Invalid Argument", e);
			}
	    }
	    logger.debug("END : {}", Arrays.toString(args));
	}

}
