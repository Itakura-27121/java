package jp.co.toho.batchfdb.menucommodityCSV;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.co.toho.BaseLogging;
import jp.co.toho.batchfdb.BaseOutputExcel;
import jp.co.toho.batchfdb.BatchFdbPropertiesLoader;
import jp.co.toho.util.UtilityCompare;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;

/**
 * ﾒﾆｭｰ別商品情報のCSVを出力するクラス。
 * 
 * @author suzuki, 吉村
 * @version Rev 14.7.18 No.14_004 食の安心情報 カロリー表記を修正・処理を大幅にリファクタリング by 吉村
 */
public class MenuCommodityCSVOutputCSV extends BaseOutputExcel {
	/** 食材情報表示列保持マップ（キー：項目名、値：Excelでの列名） */
	private Map<String, String> posColMapFoodData = new HashMap<String, String>();

	/** 項目設定記述箇所(行)：食材情報開始行 */
	private static final int ROW_SETTING_FOOD_INFO_START = 12;
	/** 項目設定記述箇所(行)：食材情報終了行 */
	private static final int ROW_SETTING_FOOD_INFO_END = 374;
	/** 項目設定記述箇所(列)：明細データ項目名 */
	private static final String COL_SETTING_MEISAI_DATE_ITEM_NAME = "E";
	/** 項目設定記述箇所(列)：明細データ出力列 */
	private static final String COL_SETTING_MEISAI_DATE_OUTPUT_COL = "F";

	/** 非公開項目フラグ設定時出力文字列(商品ごと) */
	private static final String STR_NOT_OPEN_DATA = "(非公開)";
	/** 非公開項目フラグ設定時出力文字列(項目全体) */
	private static final String STR_NOT_OPEN_DATA_ALL = "(非公開項目)";
	/** 非公開商品存在時出力文字列 */
	private static final String STR_NOT_OPENGOODS_EXIST = "(非公開商品有)";

	/**
	 * 取得したFDBデータを使用し、CSV形式でファイルを出力する
	 *
	 * @param fileTemplate ファイルテンプレート
	 * @param menuArg 引数
	 * @param menuMap メニュー名称Map
	 * @param fdbDataList FDB情報リスト
	 * @param notOpenDataList 非公開項目ﾘｽﾄ
	 * @throws Exception
	 *
	 * @author y.ikematsu
	 */
	public void outputCSVFile(String fileTemplate,
			MenuCommodityCSVArguments menuArg,
			Map<String, String> menuMap,
			List<MenuCommodityCSVFDBData> fdbDataList,
			List<String> notOpenDataList) throws Exception {

		// イベントログ
		BaseLogging.eventlog("CSVファイル出力開始");

		// テンプレートファイルロード
		BaseLogging.debuglog("テンプレートファイルのロード【PATH】%s%s", BatchFdbPropertiesLoader.getTemplateFilePath(), fileTemplate);
		HSSFWorkbook workbook = this.loadTemplate(fileTemplate, BatchFdbPropertiesLoader.getTemplateFilePath());

		// FDB情報表示位置取得
		for (int i = ROW_SETTING_FOOD_INFO_START; i <= ROW_SETTING_FOOD_INFO_END; i++) {
			String tempColName = this.getCell(workbook.getSheetAt(1), COL_SETTING_MEISAI_DATE_OUTPUT_COL, i).toString();
			if (!UtilityCompare.isEmpty(tempColName)) {
				// 表示位置の入力がある項目の場合、項目名をキー値としてマップに追加保存
				posColMapFoodData.put(this.getCell(workbook.getSheetAt(1), COL_SETTING_MEISAI_DATE_ITEM_NAME, i).toString(), tempColName);
			}
		}

		// ファイル書込み
		this.writeData(menuArg, menuMap, fdbDataList, notOpenDataList);

		// イベントログ
		BaseLogging.eventlog("CSVファイル出力終了");
	}

	/**
	 * CSVを出力する
	 *
	 * @param menuArg 引数
	 * @param menuMap メニュー名称Map
	 * @param fdbDataList FDB情報リスト
	 * @param notOpenDataList 非公開項目ﾘｽﾄ
	 * @throws Exception
	 */
	protected void writeData(MenuCommodityCSVArguments menuArg,
			Map<String, String> menuMap,
			List<MenuCommodityCSVFDBData> fdbDataList,
			List<String> notOpenDataList) throws Exception {
		// ★★★ 出力項目 ★★★
		// "企業CD,企業名称,業態CD,業態名称,店舗CD,店舗名称,ﾒﾆｭｰｸﾞﾙｰﾌﾟCD,ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称,ﾒﾆｭｰ部門CD,ﾒﾆｭｰ部門名称,ﾒﾆｭｰCD,ﾒﾆｭｰ名称,予約日,終了日,売価,原価,原価率,消費税区分,ｱﾚﾙｹﾞﾝ,ｴﾈﾙｷﾞｰ,原産国\n";
		// ★★★★★★★★★★★
		StringBuilder dataBuf = new StringBuilder();
		String keyMenuCd = "";
		// String endDate = "";
		for (MenuCommodityCSVFDBData fdbData : fdbDataList) {
			if (!fdbData.getMenuCD().equals(keyMenuCd)) {
				// メニューコードブレイク時、メニュー情報を書き出す
				keyMenuCd = fdbData.getMenuCD();
				// 企業CD,企業名称,業態CD,業態名称,店舗CD,店舗名称,ﾒﾆｭｰｸﾞﾙｰﾌﾟCD,ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称(新旧普遍部分)
				String headerData = this.createHeaderDataCSV(menuArg, fdbData);
				dataBuf.append(headerData);
				dataBuf.append(",");
				// ﾒﾆｭｰ部門CD,ﾒﾆｭｰ部門名称,ﾒﾆｭｰCD,ﾒﾆｭｰ名称,予約日,終了日,売価,原価,原価率
				dataBuf.append(this.createOldMenuDataCSV(menuMap, fdbData));
				dataBuf.append(",");
				// 消費税区分
				dataBuf.append(fdbData.getTaxKbn());
				dataBuf.append(",");
				// ｱﾚﾙｹﾞﾝ,ｴﾈﾙｷﾞｰ,原産国
				String txtAllergenCalorieCountry = createAllergenCalorieCountryCSV(fdbDataList, notOpenDataList, keyMenuCd);
				dataBuf.append(txtAllergenCalorieCountry);
				// 行末
				dataBuf.append("\r\n");

				if (!"9999/99/99".equals(this.chkNullStrDate(fdbData.getNewStartDate(), 2))) {
					// 新ﾒﾆｭｰ予約日がある場合、もう一列追加
					// 企業CD,企業名称,業態CD,業態名称,店舗CD,店舗名称,ﾒﾆｭｰｸﾞﾙｰﾌﾟCD,ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称(新旧普遍部分)
					dataBuf.append(headerData);
					dataBuf.append(",");
					// ﾒﾆｭｰ部門CD,ﾒﾆｭｰ部門名称,ﾒﾆｭｰCD,ﾒﾆｭｰ名称,予約日,終了日,売価,原価,原価率
					dataBuf.append(this.createNewMenuDataCSV(fdbData));
					dataBuf.append(",");
					// 消費税区分
					dataBuf.append(fdbData.getNewTaxKbn());
					dataBuf.append(",");
					// ｱﾚﾙｹﾞﾝ,ｴﾈﾙｷﾞｰ,原産国
					dataBuf.append(txtAllergenCalorieCountry);
					// 行末
					dataBuf.append("\r\n");

				}
			}
		}

		// ファイル出力
		FileOutputStream outputCsvFile = null;
		OutputStreamWriter out = null;
		BufferedWriter bw = null;
		try {
			outputCsvFile = new FileOutputStream(menuArg.getOutputPath());
			out = new OutputStreamWriter(outputCsvFile, "Shift_JIS");
			bw = new BufferedWriter(out);
			bw.write(dataBuf.toString());
		} finally {
			if (bw != null) {
				bw.close();
			}
			if (out != null) {
				out.close();
			}
			if (outputCsvFile != null) {
				outputCsvFile.close();
			}
		}

		// String keyMenuCD = "";
		//
		// String outputBuf = "";
		// String allergen = "";
		// String country = "";
		// String calorieStr;
		// String allergenNoOpenKMK;
		// String allergenNoOpenSHN;
		// String Al_En_ClStr;
		//
		// String HeaderData = "";
		// String EndDate = "";
		// double calorie = 0;
		// boolean noOpenFlg;
		//
		// // ★★★ for debug　★★★
		// // outputBuf = outputBuf + "企業CD,企業名称,業態CD,業態名称,店舗CD,店舗名称,ﾒﾆｭｰｸﾞﾙｰﾌﾟCD,ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称,ﾒﾆｭｰ部門CD,ﾒﾆｭｰ部門名称," +
		// // "ﾒﾆｭｰCD,ﾒﾆｭｰ名称,予約日,終了日,売価,原価,原価率,消費税区分,ｱﾚﾙｹﾞﾝ,ｴﾈﾙｷﾞｰ,原産国\n";
		// // // ★★★ for debug ★★★
		//
		// for (MenuCommodityCSVFDBData outputData : fdbDataList) {
		// // ◆◆◆ﾒﾆｭｰ情報出力
		//
		// // ｶﾛﾘｰ合計値・ｱﾚﾙｹﾞﾝ文字列の初期化
		// calorie = 0;
		// allergen = "";
		// country = "";
		// noOpenFlg = false;
		// calorieStr = "";
		// allergenNoOpenKMK = "";
		// allergenNoOpenSHN = "";
		// Al_En_ClStr = "";
		//
		// String originCountry = "";
		//
		// // メニューコードブレイク時、メニュー情報を書き出す
		// if (!outputData.getMenuCD().equals(keyMenuCD)) {
		// // キー値設定
		// keyMenuCD = outputData.getMenuCD();
		//
		// // 企業CD,企業名称,業態CD,業態名称,店舗CD,店舗名称,ﾒﾆｭｰｸﾞﾙｰﾌﾟCD,ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称(新旧普遍部分)
		// HeaderData = createHeaderData(menuArg, outputData);
		//
		// // 終了日を設定(新予約日がある場合、新予約日マイナス1日を設定)、入力null時、"9999/99/99"
		// // 新ﾒﾆｭｰ開始日(未入力時はDB上9999/99/99が設定されている)
		// if (this.chkNullStrDate(outputData.getNewStartDate(), 2).equals("9999/99/99") == true) {
		// // 新ﾒﾆｭｰ開始日未入力時
		// EndDate = this.chkNullStrDate(outputData.getEndDate(), 2);
		// } else {
		// Calendar cal1 = null;
		// cal1 = Calendar.getInstance();
		//
		// String[] dateInfo = outputData.getNewStartDate().split("/");
		// cal1.set(Integer.parseInt(dateInfo[0]), Integer.parseInt(dateInfo[1]) - 1, Integer.parseInt(dateInfo[2]));
		// cal1.add(Calendar.DATE, -1);
		//
		// EndDate = String.valueOf(cal1.get(Calendar.YEAR)) + "/" +
		// String.valueOf(cal1.get(Calendar.MONTH) + 1) + "/" +
		// String.valueOf(cal1.get(Calendar.DATE));
		// }
		//
		// // ﾒﾆｭｰ部門CD,ﾒﾆｭｰ部門名称,ﾒﾆｭｰCD,ﾒﾆｭｰ名称,予約日,終了日,売価,原価,原価率
		// outputBuf = outputBuf + HeaderData +
		// outputData.getMenuBumonCD() + "," + this.chkNullStr(outputData.getMenuBumonNm()) + "," +
		// outputData.getMenuCD() + "," + menuMap.get(keyMenuCD) + "," +
		// this.chkNullStrDate(outputData.getStartDate(), 1) + "," + EndDate + "," +
		// outputData.getPrice() + "," + outputData.getCost() + "," +
		// outputData.getCostPer() + ",";
		//
		// // 消費税区分
		// outputBuf = outputBuf + outputData.getTaxKbn();
		//
		// for (MenuCommodityCSVFDBData setALGandEnergy : fdbDataList) {
		// if (setALGandEnergy.getMenuCD().equals(keyMenuCD)) {
		// // メニューコードが一致するもののみ、繰り返す
		// // 非公開商品の場合、フラグを立てる
		// if (setALGandEnergy.getNotOpenFlg() == 1) {
		// noOpenFlg = true;
		// }
		//
		// // --------- カロリー ---------
		// // ｶﾛﾘｰの合計(非公開商品以外のもの)
		// for (String noOpenKmk : notOpenDataList) {
		// if (noOpenKmk.equals("表示栄養成分：エネルギー")) {
		// calorieStr = STR_NOT_OPEN_DATA_ALL;
		// break;
		// }
		// }
		// // 非公開項目でない場合に限り、商品ごとの設定確認を行う
		// if (calorieStr.equals(STR_NOT_OPEN_DATA_ALL) == true) {
		// } else {
		// if (setALGandEnergy.getNotOpenFlg() == 1) {
		// } else {
		// calorie = calorie + setALGandEnergy.getCalorie();
		// }
		// }
		//
		// // --------- アレルゲンー ---------
		// // 項目非公開の場合、"(非公開項目)"と出力する
		// String[] alTitle;
		// for (String noOpenKmk : notOpenDataList) {
		// alTitle = null;
		// if (noOpenKmk.indexOf("アレルギー物質：") != -1) {
		// alTitle = noOpenKmk.split("：", 0);
		// if (allergenNoOpenKMK.equals("") == true) {
		// allergenNoOpenKMK = alTitle[1] + STR_NOT_OPEN_DATA_ALL;
		// } else {
		// if (allergenNoOpenKMK.indexOf(alTitle[1]) == -1) {
		// allergenNoOpenKMK = allergenNoOpenKMK + "／" + alTitle[1] + STR_NOT_OPEN_DATA_ALL;
		// }
		// }
		// continue;
		// }
		// }
		//
		// for (String posColMapFoodDataKey : posColMapFoodData.keySet()) {
		// if (setALGandEnergy.getFdbInfoMap().containsKey(posColMapFoodDataKey) == true) {
		// if (posColMapFoodDataKey.indexOf("アレルギー物質：") != -1) {
		// // アレルギー物質項目が"1"(含む)の場合のみ、以下の判定を行う
		// if (UtilityCompare.isEmpty(setALGandEnergy.getFdbInfoMap().get(posColMapFoodDataKey)) == false) {
		// // 現在の列名
		// String[] tempKeyName = posColMapFoodDataKey.split("：", 0);
		// // 非公開項目対象でなければ、アレルゲン情報に追加する
		// if (allergenNoOpenKMK.indexOf(tempKeyName[1]) == -1) {
		// // 非公開対象の商品の場合、ｱﾚﾙｹﾞﾝﾀｲﾄﾙに(非公開商品有)を追加する
		// if (setALGandEnergy.getNotOpenFlg() == 1) {
		// if (allergenNoOpenSHN.equals("") == true) {
		// allergenNoOpenSHN = tempKeyName[1] + STR_NOT_OPENGOODS_EXIST;
		// } else {
		// // 既に含まれている文字列でなければ、追加
		// if (allergenNoOpenSHN.indexOf(tempKeyName[1]) == -1) {
		// allergenNoOpenSHN = allergenNoOpenSHN + "／" + tempKeyName[1] + STR_NOT_OPENGOODS_EXIST;
		// }
		// }
		// } else {
		// if (setALGandEnergy.getFdbInfoMap().get(posColMapFoodDataKey).equals("1") == true) {
		// // 非公開対象でなく、かつ「含む」だった場合は文字列の判定へ
		// if (allergen.equals("") == true) {
		// allergen = tempKeyName[1];
		// } else {
		// // 既に含まれている文字列でなければ、追加
		// if (allergen.indexOf(tempKeyName[1]) == -1) {
		// allergen = allergen + "／" + tempKeyName[1];
		// }
		// }
		// }
		// }
		// }
		// }
		// }
		// }
		// }
		//
		// // --------- 原産国 ---------
		// // 項目非公開の場合、"(非公開項目)"と出力する
		// for (String noOpenKmk : notOpenDataList) {
		// if (noOpenKmk.equals("原産国")) {
		// country = STR_NOT_OPEN_DATA_ALL;
		// break;
		// }
		// }
		//
		// // 非公開項目でなければ、商品ごとの設定を確認する
		// if (country.equals(STR_NOT_OPEN_DATA_ALL) == true) {
		// }
		// else {
		// if (!UtilityCompare.isEmpty(setALGandEnergy.getFdbInfoMap().get("原産国"))) {
		// if (setALGandEnergy.getFdbInfoMap().get("原産国").equals("") == false) {
		// // 非公開商品 、"非公開"と出力する
		// if (setALGandEnergy.getNotOpenFlg() == 1) {
		// // 非公開商品の場合
		// originCountry = this.STR_NOT_OPEN_DATA;
		// } else {
		// originCountry = this.chkNullStr(setALGandEnergy.getFdbInfoMap().get("原産国"));
		// }
		//
		// if (UtilityCompare.isEmpty(country) == true) {
		// country = this.chkNullStr(setALGandEnergy.getCompanyFoodNM()) + "：" + originCountry;
		// }
		// else {
		// country = country + "／" +
		// this.chkNullStr(setALGandEnergy.getCompanyFoodNM()) + "：" + originCountry;
		// }
		// }
		// }
		// }
		// }
		// }
		//
		// // ｱﾚﾙｹﾞﾝ,ｴﾈﾙｷﾞｰ,原産国
		// if (noOpenFlg == true) {
		// // 非公開商品有
		// if (allergenNoOpenKMK.equals("") == true) {
		// Al_En_ClStr = "," + allergenNoOpenSHN;
		// } else {
		// if (allergenNoOpenSHN.equals("") == true) {
		// Al_En_ClStr = "," + allergenNoOpenKMK;
		// } else {
		// Al_En_ClStr = "," + allergenNoOpenSHN + "／" + allergenNoOpenKMK;
		// }
		// }
		//
		// // カロリー
		// if (calorieStr.equals(STR_NOT_OPEN_DATA_ALL) == true) {
		// Al_En_ClStr = Al_En_ClStr + "," + calorieStr;
		// } else {
		// Al_En_ClStr = Al_En_ClStr + "," + String.valueOf(calorie) + "kcal" + " " + STR_NOT_OPENGOODS_EXIST;
		// }
		//
		// // 原産国
		// if (country.equals(STR_NOT_OPEN_DATA_ALL) == true) {
		// Al_En_ClStr = Al_En_ClStr + "," + country;
		// } else {
		// Al_En_ClStr = Al_En_ClStr + "," + country + " " + STR_NOT_OPENGOODS_EXIST;
		// }
		// } else {
		// // 非公開商品無し
		// if (allergenNoOpenKMK.equals("") == true) {
		// Al_En_ClStr = "," + allergen;
		// } else {
		// if (allergen.equals("") == true) {
		// Al_En_ClStr = "," + allergenNoOpenKMK;
		// } else {
		// Al_En_ClStr = "," + allergen + "／" + allergenNoOpenKMK;
		// }
		// }
		//
		// Al_En_ClStr = Al_En_ClStr + "," + String.valueOf(calorie) + "kcal" + "," + country;
		// }
		//
		// // 文末に改行コードを付与
		// outputBuf = outputBuf + Al_En_ClStr + "\n";
		//
		// // 新ﾒﾆｭｰ予約日がある場合、もう一列追加
		// // DB上、新ﾒﾆｭｰ予約日未入力の場合、"9999/99/99"で設定されているので、equals"9999/99/99"で判定する
		// if (this.chkNullStrDate(outputData.getNewStartDate(), 2).equals("9999/99/99") == false) {
		// outputBuf = outputBuf + HeaderData +
		// outputData.getMenuBumonCD() + "," + this.chkNullStr(outputData.getMenuBumonNm()) + "," +
		// outputData.getMenuCD() + "," + this.chkNullStr(outputData.getNewMenuNm()) + "," +
		// outputData.getNewStartDate() + "," + this.chkNullStr(outputData.getEndDate()) + "," +
		// outputData.getNewPrice() + "," + outputData.getNewCost() + "," +
		// outputData.getNewCostPer() + ",";
		//
		// // 消費税区分
		// outputBuf = outputBuf + outputData.getNewTaxKbn();
		//
		// // ｱﾚﾙｹﾞﾝ,ｴﾈﾙｷﾞｰ,原産国
		// outputBuf = outputBuf + Al_En_ClStr + "\n";
		// }
		// }
		// }
	}

	/**
	 * ヘッダ部データCSV文字列を作成して返却する
	 * 
	 * @param menuArg 引数
	 * @param fdbData FDB情報
	 * @return ヘッダ部データCSV文字列
	 */
	private String createHeaderDataCSV(MenuCommodityCSVArguments menuArg, MenuCommodityCSVFDBData fdbData) {
		// 企業CD,企業名称,業態CD,業態名称,店舗CD,店舗名称,ﾒﾆｭｰｸﾞﾙｰﾌﾟCD,ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称(新旧普遍部分)
		StringBuilder buf = new StringBuilder();
		buf.append(menuArg.getCompanyCD());
		buf.append(",");
		buf.append(this.chkNullStr(menuArg.getCompanyNM()));
		buf.append(",");
		buf.append(fdbData.getGyotaiCD());
		buf.append(",");
		buf.append(this.chkNullStr(fdbData.getGyotaiNm()));
		buf.append(",");
		buf.append(menuArg.getStoreCD());
		buf.append(",");
		buf.append(this.chkNullStr(menuArg.getStoreNM()));
		buf.append(",");
		buf.append(fdbData.getMenuGroupCD());
		buf.append(",");
		buf.append(this.chkNullStr(fdbData.getMenuGroupNm()));
		return buf.toString();
	}

	/**
	 * 旧メニュー用終了日の取得
	 * 
	 * @param fdbData FDB情報
	 * @return 終了日
	 */
	private String getEndDate(MenuCommodityCSVFDBData fdbData) {
		// 終了日を設定(新予約日がある場合、新予約日マイナス1日を設定)、入力null時、"9999/99/99"
		// 新ﾒﾆｭｰ開始日(未入力時はDB上9999/99/99が設定されている)
		String endDate;
		if (this.chkNullStrDate(fdbData.getNewStartDate(), 2).equals("9999/99/99")) {
			// 新ﾒﾆｭｰ開始日未入力時
			endDate = this.chkNullStrDate(fdbData.getEndDate(), 2);
		} else {
			DateFormat df = new SimpleDateFormat("yyyy/MM/dd");
			Calendar cal = Calendar.getInstance();
			try {
				cal.setTime(df.parse(fdbData.getNewStartDate()));
			} catch (ParseException ignore) {
			}
			cal.add(Calendar.DATE, -1);
			endDate = df.format(cal.getTime());
		}
		return endDate;
	}

	/**
	 * 旧メニューデータCSV文字列を作成して返却する
	 * 
	 * @param menuMap メニュー名称Map
	 * @param fdbData FDB情報
	 * @return 旧メニューデータCSV文字列
	 */
	private String createOldMenuDataCSV(Map<String, String> menuMap, MenuCommodityCSVFDBData fdbData) {
		// ﾒﾆｭｰ部門CD,ﾒﾆｭｰ部門名称,ﾒﾆｭｰCD,ﾒﾆｭｰ名称,予約日,終了日,売価,原価,原価率
		StringBuilder buf = new StringBuilder();
		buf.append(fdbData.getMenuBumonCD());
		buf.append(",");
		buf.append(this.chkNullStr(fdbData.getMenuBumonNm()));
		buf.append(",");
		buf.append(fdbData.getMenuCD());
		buf.append(",");
		buf.append(menuMap.get(fdbData.getMenuCD()));
		buf.append(",");
		buf.append(this.chkNullStrDate(fdbData.getStartDate(), 1));
		buf.append(",");
		buf.append(this.getEndDate(fdbData));
		buf.append(",");
		buf.append(fdbData.getPrice());
		buf.append(",");
		buf.append(fdbData.getCost());
		buf.append(",");
		buf.append(fdbData.getCostPer());
		return buf.toString();
	}

	/**
	 * 新メニューデータCSV文字列を作成して返却する
	 * 
	 * @param fdbData FDB情報
	 * @return 新メニューデータCSV文字列
	 */
	private String createNewMenuDataCSV(MenuCommodityCSVFDBData fdbData) {
		// ﾒﾆｭｰ部門CD,ﾒﾆｭｰ部門名称,ﾒﾆｭｰCD,ﾒﾆｭｰ名称,予約日,終了日,売価,原価,原価率
		StringBuilder buf = new StringBuilder();
		buf.append(fdbData.getMenuBumonCD());
		buf.append(",");
		buf.append(this.chkNullStr(fdbData.getMenuBumonNm()));
		buf.append(",");
		buf.append(fdbData.getMenuCD());
		buf.append(",");
		buf.append(this.chkNullStr(fdbData.getNewMenuNm()));
		buf.append(",");
		buf.append(fdbData.getNewStartDate());
		buf.append(",");
		buf.append(this.chkNullStr(fdbData.getEndDate()));
		buf.append(",");
		buf.append(fdbData.getNewPrice());
		buf.append(",");
		buf.append(fdbData.getNewCost());
		buf.append(",");
		buf.append(fdbData.getNewCostPer());
		return buf.toString();
	}

	/**
	 * アレルゲン・カロリー・原産国のCSV文字列を作成して返却する
	 * 
	 * @param fdbDataList FDB情報リスト
	 * @param notOpenDataList 非公開項目ﾘｽﾄ
	 * @param menuCd メニューCD
	 * @return アレルゲン・カロリー・原産国のCSV文字列
	 */
	private String createAllergenCalorieCountryCSV(List<MenuCommodityCSVFDBData> fdbDataList, List<String> notOpenDataList, String menuCd) {
		boolean noOpenFlg = false;
		double calorie = 0;
		boolean calorieIsNotOpen = false;
		boolean calorieIsHidden = false;
		List<String> allergenNameList = new ArrayList<String>(); // アレルゲンリスト
		List<String> allergenNoOpenDataList = new ArrayList<String>(); // アレルゲン非公開項目リスト
		List<String> allergenNoOpenGoodsList = new ArrayList<String>(); // アレルゲン非公開商品リスト
		boolean countryIsNotOpen = false;
		List<String> countryList = new ArrayList<String>(); // 原産国リスト
		// ﾒﾆｭｰに合致するデータを収集
		for (MenuCommodityCSVFDBData fdbMenuData : fdbDataList) {
			if (fdbMenuData.getMenuCD().equals(menuCd)) {
				if (fdbMenuData.getNotOpenFlg() == 1) {
					// 非公開商品の場合、フラグを立てる
					noOpenFlg = true;
				}
				// --------- カロリー ---------
				if (notOpenDataList.contains("表示栄養成分：エネルギー")) {
					// 項目非公開
					calorieIsNotOpen = true;
				} else {
					if (fdbMenuData.getNotOpenFlg() != 1) {
						if (fdbMenuData.isRegistCalorieFlg()) {
							// 非公開商品以外の登録されているカロリーを合計
							calorie += fdbMenuData.getCalorie();
						} else {
							calorieIsHidden = true;
						}
					}
				}
				// --------- アレルゲン ---------
				for (String columeName : notOpenDataList) {
					String allergenName = this.getAllergenNameByColumeName(columeName);
					if (!"".equals(allergenName)) {
						if (!allergenNoOpenDataList.contains(allergenName)) {
							allergenNoOpenDataList.add(allergenName);
						}
					}
				}
				for (String columeName : posColMapFoodData.keySet()) {
					if (fdbMenuData.getFdbInfoMap().containsKey(columeName)) {
						String allergenName = this.getAllergenNameByColumeName(columeName);
						if (!"".equals(allergenName)) {
							String fdbAllergenValue = fdbMenuData.getFdbInfoMap().get(columeName);
							if (!UtilityCompare.isEmpty(fdbAllergenValue)) {
								if (!allergenNoOpenDataList.contains(allergenName)) {
									if (fdbMenuData.getNotOpenFlg() == 1) {
										// 非公開対象の商品
										if (!allergenNoOpenGoodsList.contains(allergenName)) {
											allergenNoOpenGoodsList.add(allergenName);
										}
									} else {
										// 非公開項目対象でなければ、アレルゲン情報に追加する
										if (fdbAllergenValue.equals("1")) {
											if (!allergenNameList.contains(allergenName)) {
												allergenNameList.add(allergenName);
											}
										}
									}
								}
							}
						}
					}
				}
				// --------- 原産国 ---------
				if (notOpenDataList.contains("原産国")) {
					// 項目非公開
					countryIsNotOpen = true;
				} else {
					String fdbCountryValue = fdbMenuData.getFdbInfoMap().get("原産国");
					if (!UtilityCompare.isEmpty(fdbCountryValue)) {
						// 非公開商品 、"非公開"と出力する
						if (fdbMenuData.getNotOpenFlg() == 1) {
							fdbCountryValue = STR_NOT_OPEN_DATA;
						}
						String countryData = this.chkNullStr(fdbMenuData.getCompanyFoodNM()) + "：" + fdbCountryValue;
						countryList.add(countryData);
					}
				}
			}
		}

		// ｱﾚﾙｹﾞﾝ,ｴﾈﾙｷﾞｰ,原産国
		StringBuilder bufAllergenCalorieCountry = new StringBuilder();
		// ・アレルゲン
		if (noOpenFlg) {
			if (!allergenNoOpenGoodsList.isEmpty()) {
				// 非公開対象の商品の場合、ｱﾚﾙｹﾞﾝﾀｲﾄﾙに(非公開商品有)を追加する
				bufAllergenCalorieCountry.append(this.joinList(allergenNoOpenGoodsList, "／", STR_NOT_OPENGOODS_EXIST));
				if (!allergenNoOpenDataList.isEmpty()) {
					bufAllergenCalorieCountry.append("／");
				}
			}
		} else {
			if (!allergenNameList.isEmpty()) {
				bufAllergenCalorieCountry.append(this.joinList(allergenNameList, "／", ""));
				if (!allergenNoOpenDataList.isEmpty()) {
					bufAllergenCalorieCountry.append("／");
				}
			}
		}
		if (!allergenNoOpenDataList.isEmpty()) {
			// 項目非公開の場合、"(非公開項目)"と出力する
			bufAllergenCalorieCountry.append(this.joinList(allergenNoOpenDataList, "／", STR_NOT_OPEN_DATA_ALL));
		}
		bufAllergenCalorieCountry.append(",");
		// ・カロリー
		if (noOpenFlg && calorieIsNotOpen) {
			// 項目非公開の場合、"(非公開項目)"と出力する
			bufAllergenCalorieCountry.append(STR_NOT_OPEN_DATA_ALL);
		} else {
			if (calorieIsHidden) {
				bufAllergenCalorieCountry.append("※ｶﾛﾘｰ計算不可");
			} else {
				bufAllergenCalorieCountry.append(Math.round(calorie)).append("kcal");
			}
			if (noOpenFlg) {
				// "(非公開商品有)"
				bufAllergenCalorieCountry.append(" ");
				bufAllergenCalorieCountry.append(STR_NOT_OPENGOODS_EXIST);
			}
		}
		bufAllergenCalorieCountry.append(",");
		// ・原産国
		if (noOpenFlg && countryIsNotOpen) {
			// 項目非公開の場合、"(非公開項目)"と出力する
			bufAllergenCalorieCountry.append(STR_NOT_OPEN_DATA_ALL);
		} else {
			bufAllergenCalorieCountry.append(this.joinList(countryList, "／", ""));
			if (noOpenFlg) {
				// "(非公開商品有)"
				bufAllergenCalorieCountry.append(" ");
				bufAllergenCalorieCountry.append(STR_NOT_OPENGOODS_EXIST);
			}
		}
		return bufAllergenCalorieCountry.toString();
	}

	/**
	 * 消費税区分を取得する
	 *
	 * @param kbn 消費税区分
	 * @return KbnNm 消費税区分名
	 */
	@SuppressWarnings(value = "unused")
	private String getTaxKbnNm(int kbn) {
		String kbnNm = "";

		if (kbn == 0) {
			kbnNm = "外税";
		}
		else if (kbn == 1) {
			kbnNm = kbnNm + "内税";
		}
		else if (kbn == 2) {
			kbnNm = kbnNm + "非課税";
		}

		return kbnNm;
	}

	/**
	 * 判定対象の文字列がnullの場合、空文字を返す
	 *
	 * @param inputStr 判定対象文字列
	 * @return returnStr nullの場合、空文字を返す
	 */
	private String chkNullStr(String inputStr) {

		if (UtilityCompare.isEmpty(inputStr) == true) {
			return "";
		} else {
			return inputStr;
		}
	}

	/**
	 * 判定対象の文字列がnull(未入力)の場合、既定の文字列を返す
	 *
	 * @param inputStr 判定対象文字列
	 * @param dataFlg 1:開始日 / 2:終了日
	 * @return returnStr 開始日の場合、0000/00/00 / 終了日の場合、9999/99/99
	 */
	private String chkNullStrDate(String inputStr, int dataFlg) {

		if (UtilityCompare.isEmpty(inputStr) == true) {
			if (dataFlg == 1) {
				return "0000/00/00";
			} else {
				return "9999/99/99";
			}
		}
		else {
			return inputStr;
		}
	}

	/**
	 * 項目名からアレルギー物質名を取得して返却する
	 * 
	 * @param columeName 項目名
	 * @return アレルギー物質名または""
	 */
	private String getAllergenNameByColumeName(String columeName) {
		int pos = columeName.indexOf("アレルギー物質：");
		if (pos != -1) {
			return columeName.substring(pos + "アレルギー物質：".length());
		} else {
			return "";
		}
	}

	/**
	 * リストを結合して、文字列を返却する
	 * 
	 * @param list リスト
	 * @param separator 結合文字列
	 * @param appendText 項目に追加する文字列
	 * @return 結合後の文字列
	 */
	private String joinList(List<?> list, String separator, String appendText) {
		StringBuilder buf = new StringBuilder();
		boolean empty = true;
		for (Object obj : list) {
			if (empty) {
				empty = false;
			} else {
				buf.append(separator);
			}
			buf.append(obj).append(appendText);
		}
		return buf.toString();
	}
}
