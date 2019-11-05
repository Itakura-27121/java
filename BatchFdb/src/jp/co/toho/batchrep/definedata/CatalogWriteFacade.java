package jp.co.toho.batchrep.definedata;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import jp.co.toho.reportStrategy.IReportStrategy;

/**
 * 項目定義情報管理インスタンス。<br>
 * 項目定義とデータを元に帳票出力するロジックを一手に引き受けるクラス。
 *
 * @version Rev 11.9.20 新規作成 by 吉村
 * @version Rev 13.9.10 ブロック横ループ対応(国分見積作成支援対応） by tamura
 */
public class CatalogWriteFacade {
	/** Sheetインスタンス */
	private Sheet sheet;
	/** キーブレーク管理・判定用 */
	private KeyControlSet controlSet;
	/** シート名重複防止用 */
	private Map<String, Integer> sheetNameMap = new HashMap<String, Integer>();

	/**
	 * loopLogicメソッド用の処理段階
	 */
	private enum Phase {
		CLONE_SHEET, CLONE_PAGE, ADD_ROW_BREAK, SET_CELL_VALUE;
	}

	/**
	 * コンストラクタ。
	 *
	 * @param sheet Sheetインスタンス
	 */
	public CatalogWriteFacade(Sheet sheet) {
		this.sheet = sheet;
		this.controlSet = new KeyControlSet();
		// シートKey・繰り返し上限
		this.controlSet.setSheetKey(this.sheet.getKey());
		this.controlSet.setSheetRepeatMax(this.sheet.getRepeatMax());
		// ページKey・繰り返し上限
		this.controlSet.setPageKey(this.sheet.getPage().getKey());
		this.controlSet.setPageRepeatMax(this.sheet.getPage().getRepeatMax());
		// ブロックKey・繰り返し上限リスト
		for (Entry<String, BlockItems> entry : this.sheet.getPage().getBlockItemsMap().entrySet()) {
			String id = entry.getValue().getId();
			this.controlSet.getBlockIdList().add(id);
			this.controlSet.getBlockKeyMap().put(id, entry.getValue().getKey());
			this.controlSet.getBlockRepeatMaxMap().put(id, entry.getValue().getRepeatMax());
		}
	}

	/**
	 * データ書き込み。
	 *
	 * @param reportStrategy 帳票操作オブジェクト
	 * @param reportDataList 帳票データリスト((キー:項目名、値:値)であるMapのList)
	 * @throws IOException Excelのため実際にはthrowされない
	 */
	public void writeData(IReportStrategy reportStrategy, List<Map<String, String>> reportDataList) throws IOException {
		// シート名設定
		String newSheetName = getNewSheetName(reportDataList.get(0));
		if (newSheetName != null && !"".equals(newSheetName)) {
			reportStrategy.setSheetName(0, newSheetName);
		}
		// 必要なだけシートを複写
		this.loopLogic(reportStrategy, reportDataList, Phase.CLONE_SHEET);
		// ページ複写
		this.loopLogic(reportStrategy, reportDataList, Phase.CLONE_PAGE);
		// 改ページ挿入
		this.loopLogic(reportStrategy, reportDataList, Phase.ADD_ROW_BREAK);
		// シートにデータを設定
		this.loopLogic(reportStrategy, reportDataList, Phase.SET_CELL_VALUE);
	}

	/**
	 * 帳票データリストのループ処理。シート複写orデータ出力用。<br>
	 * 先にシート複写後、データ出力すること。
	 *
	 * @param reportStrategy 帳票操作オブジェクト
	 * @param reportDataList 帳票データリスト
	 * @param phase 処理段階
	 * @retrurn 通常終了時true、出力限界の場合false
	 * @throws IOException Excelのため実際にはthrowされない
	 */
	private boolean loopLogic(IReportStrategy reportStrategy, List<Map<String, String>> reportDataList, Phase phase) throws IOException {
		if (phase == null) {
			throw new IllegalArgumentException();
		}
		for (int dataIndex = 0; dataIndex < reportDataList.size(); dataIndex++) {
			Map<String, String> map = reportDataList.get(dataIndex);
			if (dataIndex == 0) {
				// 初期リセット
				this.controlSet.initialize(map);
				// 印刷タイトル部項目出力・固定項目出力・ブロック項目出力
				if (phase == Phase.SET_CELL_VALUE) {
					this.setCellValuePrintTitleItems(reportStrategy, map);
					this.setCellValueFixedItems(reportStrategy, map);
					for (String blockId : this.controlSet.getBlockIdList()) {
						this.setCellValueBlockItems(reportStrategy, map, blockId);
					}
				}
			} else {
				// シートBreak判定
				if (this.controlSet.isSheetKeyBreak(map)) {
					if (!sheetBreakLogic(reportStrategy, map, phase)) {
						// 繰り返し限界につき終了
						return false;
					}
				} else {
					// ページキーBreak判定
					if (this.controlSet.isPageKeyBreak(map)) {
						if (!pageBreakLogic(reportStrategy, map, phase)) {
							// 繰り返し限界につき終了
							return false;
						}
					} else {
						// ブロックキーBreak判定
						for (int index = 0; index < this.controlSet.getBlockIdList().size(); index++) {
							String blockId = this.controlSet.getBlockIdList().get(index);
							if (this.controlSet.isBlockKeyBreak(map, index)) {
								// ブロック上限判定
								if (this.controlSet.isBlockLimitOver(map, index)) {
									if (!pageBreakLogic(reportStrategy, map, phase)) {
										// 繰り返し限界につき終了
										return false;
									}
								} else {
									// ブロック項目出力
									if (phase == Phase.SET_CELL_VALUE) {
										this.setCellValueBlockItems(reportStrategy, map, blockId);
									}
								}
								// 次のdataIndexへ
								break;
							}
						}
					}
				}
			}
		}
		return true;
	}

	/**
	 * シートブレーク発生時の処理。
	 *
	 * @param reportStrategy 帳票操作オブジェクト
	 * @param map 帳票データMap
	 * @param phase 処理段階
	 * @retrurn 通常終了時true、出力限界の場合false
	 * @throws IOException Excelのため実際にはthrowされない
	 */
	private boolean sheetBreakLogic(IReportStrategy reportStrategy, Map<String, String> map, Phase phase) throws IOException {
		// シート上限判定
		if (this.controlSet.isSheetLimitOver()) {
			// 繰り返し限界につき終了
			return false;
		}
		// シート複写
		if (phase == Phase.CLONE_SHEET) {
			this.cloneSheet(reportStrategy, map);
		}
		// 印刷タイトル部項目出力・固定項目出力・ブロック項目出力
		if (phase == Phase.SET_CELL_VALUE) {
			this.setCellValuePrintTitleItems(reportStrategy, map);
			this.setCellValueFixedItems(reportStrategy, map);
			for (String blockId : this.controlSet.getBlockIdList()) {
				this.setCellValueBlockItems(reportStrategy, map, blockId);
			}
		}
		return true;
	}

	/**
	 * ページブレーク発生時の処理。
	 *
	 * @param reportStrategy 帳票操作オブジェクト
	 * @param map 帳票データMap
	 * @param phase 処理段階
	 * @retrurn 通常終了時true、出力限界の場合false
	 * @throws IOException Excelのため実際にはthrowされない
	 */
	private boolean pageBreakLogic(IReportStrategy reportStrategy, Map<String, String> map, Phase phase) throws IOException {
		// ページ上限判定
		if (this.controlSet.isPageLimitOver(map)) {
			// シートブレーク
			if (!sheetBreakLogic(reportStrategy, map, phase)) {
				// 繰り返し限界につき終了
				return false;
			}
			return true;
		} else {
			// ページ複写
			if (phase == Phase.CLONE_PAGE) {
				this.clonePage(reportStrategy, map);
			}
			// 改ページ挿入
			if (phase == Phase.ADD_ROW_BREAK) {
				if (this.sheet.getPage().isRowBreak()) {
					this.addRowBreak(reportStrategy, map);
				}
			}
		}
		// 固定項目出力・ブロック項目出力
		if (phase == Phase.SET_CELL_VALUE) {
			this.setCellValueFixedItems(reportStrategy, map);
			for (String blockId : this.controlSet.getBlockIdList()) {
				this.setCellValueBlockItems(reportStrategy, map, blockId);
			}
		}
		return true;
	}

	/**
	 * シート複写処理。
	 *
	 * @param reportStrategy 帳票操作オブジェクト
	 * @param map 帳票データMap
	 */
	private void cloneSheet(IReportStrategy reportStrategy, Map<String, String> map) {
		String newSheetName = getNewSheetName(map);
		if (newSheetName == null || newSheetName.equals("")) {
			reportStrategy.cloneSheetAndAppendEnd(0);
		} else {
			if (this.sheet.getPrintRepeatingRowIndex() > 0 && this.sheet.getPrintRepeatingRowCount() > 0) {
				reportStrategy.cloneSheetAndAppendEnd(0, newSheetName, this.sheet.getPrintRepeatingRowIndex(),
						this.sheet.getPrintRepeatingRowCount(), 0, 0);
			} else {
				reportStrategy.cloneSheetAndAppendEnd(0, newSheetName);
			}

		}
	}

	/**
	 * ページ複写処理。
	 *
	 * @param reportStrategy 帳票操作オブジェクト
	 * @param map 帳票データMap
	 * @throws IOException Excelのため実際にはthrowされない
	 */
	private void clonePage(IReportStrategy reportStrategy, Map<String, String> map) throws IOException {
		// 行の複写挿入
		int sheetIndex = this.controlSet.getCurrentSheetIndex();
		int fromRowIndex = this.sheet.getPage().getRowIndex();
		int toRowIndex = fromRowIndex + this.sheet.getPage().getRowCount() - 1;
		int destRowIndex = fromRowIndex + ((toRowIndex - fromRowIndex + 1) * this.controlSet.getCurrentPageIndex());
		reportStrategy.cloneRows(sheetIndex, fromRowIndex, toRowIndex, destRowIndex);
	}

	/**
	 * 改ページの追加。
	 *
	 * @param reportStrategy 帳票操作オブジェクト
	 * @param map 帳票データMap
	 * @throws IOException Excelのため実際にはthrowされない
	 */
	private void addRowBreak(IReportStrategy reportStrategy, Map<String, String> map) throws IOException {
		// 必要な改ページを差し込む
		int sheetIndex = this.controlSet.getCurrentSheetIndex();
		int rowIndex = this.sheet.getPage().getRowIndex() + (this.sheet.getPage().getRowCount() * this.controlSet.getCurrentPageIndex()) - 1;
		reportStrategy.setRowBreak(sheetIndex, rowIndex);
	}

	/**
	 * 印刷タイトル部項目出力処理。
	 *
	 * @param reportStrategy 帳票操作オブジェクト
	 * @param map 帳票データMap
	 * @throws IOException Excelのため実際にはthrowされない
	 */
	private void setCellValuePrintTitleItems(IReportStrategy reportStrategy, Map<String, String> map) throws IOException {
		// 印刷タイトル部情報を元にデータセット
		for (Item item : this.sheet.getPrintTitle().getItems()) {
			int sheetIndex = this.controlSet.getCurrentSheetIndex();
			int rowIndex = item.getRowIndex();
			int colIndex = item.getColIndex();
			String value = map.get(item.getName());
			item.setCellValue(reportStrategy, sheetIndex, rowIndex, colIndex, value);
		}
	}

	/**
	 * 固定項目出力処理。
	 *
	 * @param reportStrategy 帳票操作オブジェクト
	 * @param map 帳票データMap
	 * @throws IOException Excelのため実際にはthrowされない
	 */
	private void setCellValueFixedItems(IReportStrategy reportStrategy, Map<String, String> map) throws IOException {
		// 行オフセット（ページ）＝現在ページINDEX * ページ行数 + ページの行開始位置
		int rowOffsetPage = this.controlSet.getCurrentPageIndex() * this.sheet.getPage().getRowCount() + (this.sheet.getPage().getRowIndex() - 1);
		// 固定項目情報を元にデータセット
		for (Item item : this.sheet.getPage().getFixedItems()) {
			int sheetIndex = this.controlSet.getCurrentSheetIndex();
			int rowIndex = item.getRowIndex() + rowOffsetPage;
			int colIndex = item.getColIndex();
			String value = map.get(item.getName());
			item.setCellValue(reportStrategy, sheetIndex, rowIndex, colIndex, value);
		}
	}

	/**
	 * ブロック項目出力処理。
	 *
	 * @param reportStrategy 帳票操作オブジェクト
	 * @param map 帳票データMap
	 * @param id BlockItemsの識別子
	 * @throws IOException Excelのため実際にはthrowされない
	 */
	private void setCellValueBlockItems(IReportStrategy reportStrategy, Map<String, String> map, String id) throws IOException {
		BlockItems blockItems = this.sheet.getPage().getBlockItemsMap().get(id);
		// 行オフセット（ページ）＝現在ページINDEX * ページ頁行数
		int rowOffsetPage = this.controlSet.getCurrentPageIndex() * this.sheet.getPage().getRowCount();

		// 行オフセット用ブロックインデックス
		int blockRowIndex = this.controlSet.getCurrentBlockIndexMap().get(id) / blockItems.getRepeatHorizonMax();
		// 列オフセット用ブロックインデックス
		int blockColIndex = this.controlSet.getCurrentBlockIndexMap().get(id) % blockItems.getRepeatHorizonMax();

		// 行オフセット（ブロック）＝現在ブロックINDEX * ブロック頁行数
		int rowOffsetBlock = blockRowIndex * blockItems.getRowCount();
		// 列オフセット（ブロック）＝現在ブロックINDEX * ブロック列数
		int colOffsetBlock = blockColIndex * blockItems.getColCount();
		// ブロック項目情報を元にデータセット
		for (Item item : blockItems.getItemList()) {
			int sheetIndex = this.controlSet.getCurrentSheetIndex();
			int rowIndex = (blockItems.getRowIndex() - 1) + item.getRowIndex() + rowOffsetPage + rowOffsetBlock;
			int colIndex = (blockItems.getColIndex() - 1) + item.getColIndex() + colOffsetBlock;
			String value = map.get(item.getName());
			item.setCellValue(reportStrategy, sheetIndex, rowIndex, colIndex, value);
		}
	}

	/**
	 * シート名の取得
	 *
	 * @param map 帳票データMap
	 * @return シート名
	 */
	private String getNewSheetName(Map<String, String> map) {
		if (this.sheet.getSheetName() == null) {
			return null;
		} else {
			String newSheetName = map.get(this.sheet.getSheetName());
			Integer num = this.sheetNameMap.get(newSheetName);
			if (num == null) {
				num = 1;
				this.sheetNameMap.put(newSheetName, num);
				return newSheetName;
			} else {
				num++;
				this.sheetNameMap.put(newSheetName, num);
				return newSheetName + " (" + num + ")";
			}
		}
	}
}
