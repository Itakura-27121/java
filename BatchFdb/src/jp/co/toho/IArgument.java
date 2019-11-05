package jp.co.toho;

/**
 * 引数のインターフェース。
 *
 * @version 10.8.27 新規作成 By 鈴木
 */
public interface IArgument {

	/**
	 * コマンドライン引数の読込み処理を行う。
	 * @param args コマンドライン引数
	 */
	abstract public void ReadArgument(String[] args);
	
	/**
	 * @return イベントログ出力フラグ
	 */
	abstract public String getOutputFlg();
}

