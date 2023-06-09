package jp.co.toho.batchrep.definedata;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import jp.co.toho.batchrep.FileFormatException;

/**
 * 項目定義情報ロードクラス。<br>
 * 項目定義ファイル（XML）をDOMを使用して読み込む。<br>
 *
 * @author t.yoshimura
 * @version Rev 11.9.20 新規作成 by 吉村
 * @version Rev 13.9.10 ブロック横ループ対応(国分見積作成支援対応） by tamura
 * @varsion Rev 23.6.9  V2A9-397 ASPITシステム　次期システムへの移行（s-1177）・XPathの新APIに対応 by 吉村
 */
public class CatalogDefineDataLoader {

	/**
	 * インスタンス化禁止
	 */
	private CatalogDefineDataLoader() {
	}

	/**
	 * 項目定義ファイルをロードして、CatalogWriteFacadeを生成し返却する。
	 *
	 * @param defineFile 項目定義ファイルパス
	 * @return CatalogWriteFacadeインスタンス
	 * @throws FileFormatException XMLロードに失敗した場合、ファイルに設定された値が不正な場合
	 * @throws IOException 入出力エラー発生時
	 */
	public static CatalogWriteFacade loadDefineData(File defineFile) throws FileFormatException, IOException {
		if (!defineFile.isFile()) {
			throw new FileNotFoundException("項目定義ファイルが見つかりません");
		}
		try {
			Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(defineFile);
			final XPath xpath = XPathFactory.newInstance().newXPath();
			return new CatalogWriteFacade(createSheet(document, xpath));
		} catch (SAXException | IOException | ParserConfigurationException | XPathExpressionException e) {
			throw new FileFormatException("項目定義ファイルのロードに失敗しました", e);
		}
	}

	/**
	 * Sheetオブジェクトの作成。
	 *
	 * @param document Documentインスタンス
	 * @param xpath XPathインスタンス
	 * @return Sheetオブジェクト
	 * @throws FileFormatException ファイルに設定された値が不正な場合
	 * @throws XPathExpressionException 
	 */
	private static Sheet createSheet(Document document, XPath xpath) throws FileFormatException, XPathExpressionException {
		Element element = (Element) xpath.evaluate("/reportItemDefine/sheet", document, XPathConstants.NODE);
		String key = element.getAttribute("key");
		String sheetName = element.getAttribute("sheetName");
		int repeatMax = getIntAttribute(element, "repeatMax", 1);
		int printRepeatingRowIndex = getIntAttribute(element, "printRepeatingRowIndex", 0);
		int printRepeatingRowCount = getIntAttribute(element, "printRepeatingRowCount", 0);
		if (key == null) {
			key = "";
		}
		if (repeatMax <= 0) {
			repeatMax = Integer.MAX_VALUE;
		}
		return new Sheet(key, sheetName, repeatMax, createPage(document, xpath), createPrintTitle(document, xpath), printRepeatingRowIndex,
				printRepeatingRowCount);
	}

	/**
	 * PrintTitleオブジェクトの作成。
	 *
	 * @param document Documentインスタンス
	 * @param xpath XPathインスタンス
	 * @return PrintTitleオブジェクト
	 * @throws FileFormatException ファイルに設定された値が不正な場合
	 * @throws XPathExpressionException 
	 */
	private static PrintTitle createPrintTitle(Document document, XPath xpath) throws FileFormatException, XPathExpressionException {
		PrintTitle printTitle = new PrintTitle();
		List<Item> items = new ArrayList<Item>();
		NodeList nodeList = (NodeList)xpath.evaluate("/reportItemDefine/sheet/printTitle/items/item", document, XPathConstants.NODESET);
		int num = nodeList.getLength();
		for (int i = 0; i < num; i++) {
			Element element = (Element)nodeList.item(i);
			Item item = createItem(element);
			items.add(item);
		}
		printTitle.setItems(items);
		return printTitle;
	}

	/**
	 * Pageオブジェクトの作成。
	 *
	 * @param document Documentインスタンス
	 * @param evaluator XPathEvaluatorインスタンス
	 * @return Pageオブジェクト
	 * @throws FileFormatException ファイルに設定された値が不正な場合
	 * @throws XPathExpressionException 
	 */
	private static Page createPage(Document document, XPath xpath) throws FileFormatException, XPathExpressionException {
		Element element = (Element) xpath.evaluate("/reportItemDefine/sheet/page", document, XPathConstants.NODE);
		String key = element.getAttribute("key");
		int rowIndex = getIntAttribute(element, "rowIndex", 1, 1);
		int colIndex = getIntAttribute(element, "colIndex", 1, 1);
		int rowCount = getIntAttribute(element, "rowCount", 1, 1);
		int colCount = getIntAttribute(element, "colCount", 1, 1);
		int repeatMax = getIntAttribute(element, "repeatMax", 1);
		boolean rowBreak = Boolean.parseBoolean(element.getAttribute("rowBreak"));
		if (key == null) {
			key = "";
		}
		if (repeatMax <= 0) {
			repeatMax = 65536 / rowCount;
		}
		Page page = new Page(key, rowIndex, colIndex, rowCount, colCount, repeatMax, rowBreak);
		page.setFixedItems(createFixedItems(document, xpath));
		page.setBlockItemsMap(createBlockItemsMap(document, xpath, rowCount));
		return page;
	}

	/**
	 * fixedItems配下のItemオブジェクトのリスト作成。
	 *
	 * @param document Documentインスタンス
	 * @param evaluator XPathEvaluatorインスタンス
	 * @return fixedItems配下のItemオブジェクトのリスト
	 * @throws FileFormatException ファイルに設定された値が不正な場合
	 * @throws XPathExpressionException 
	 */
	private static List<Item> createFixedItems(Document document, XPath xpath) throws FileFormatException, XPathExpressionException {
		List<Item> fixedItems = new ArrayList<Item>();
		NodeList nodeList = (NodeList)xpath.evaluate("/reportItemDefine/sheet/page/fixedItems/item", document, XPathConstants.NODESET);
		int num = nodeList.getLength();
		for (int i = 0; i < num; i++) {
			Element element = (Element)nodeList.item(i);
			if (element == null) {
				break;
			}
			Item item = createItem(element);
			fixedItems.add(item);
		}
		return fixedItems;
	}

	/**
	 * BlockItemsのMap作成。
	 *
	 * @param document Documentインスタンス
	 * @param evaluator XPathEvaluatorインスタンス
	 * @param pageRowCount pageの行数
	 * @return BlockItemsのMap
	 * @throws FileFormatException ファイルに設定された値が不正な場合
	 * @throws XPathExpressionException 
	 */
	private static Map<String, BlockItems> createBlockItemsMap(Document document, XPath xpath, int pageRowCount)
			throws FileFormatException, XPathExpressionException {
		Map<String, BlockItems> blockItemsMap = new LinkedHashMap<String, BlockItems>();
		NodeList nodeList = (NodeList)xpath.evaluate("/reportItemDefine/sheet/page/blockItems", document, XPathConstants.NODESET);
		int num = nodeList.getLength();
		for (int i = 0; i < num; i++) {
			Element element = (Element)nodeList.item(i);
			if (element == null) {
				break;
			}
			String id = element.getAttribute("id");
			String key = element.getAttribute("key");
			int rowIndex = getIntAttribute(element, "rowIndex", 1, 1);
			int colIndex = getIntAttribute(element, "colIndex", 1, 1);
			int rowCount = getIntAttribute(element, "rowCount", 1, 1);
			int colCount = getIntAttribute(element, "colCount", 1, 1);
			int repeatMax = getIntAttribute(element, "repeatMax", 1);
			int repeatHorizonMax = getIntAttribute(element, "repeatHorizonMax", 1);
			if (id == null) {
				id = "";
			}
			if (key == null) {
				key = id;
			}
			if (repeatMax <= 0) {
				repeatMax = pageRowCount / rowCount;
			}
			BlockItems blockItems = new BlockItems(id, key, rowIndex, colIndex, rowCount, colCount, repeatMax, repeatHorizonMax);
			NodeList itemNodeList = (NodeList)xpath.evaluate("/reportItemDefine/sheet/page/blockItems/item", document, XPathConstants.NODESET);
			int itemNum = itemNodeList.getLength();
			for (int itemIdx = 0; itemIdx < itemNum; itemIdx++) {
				Element elementItem = (Element)itemNodeList.item(itemIdx);
				if (elementItem == null) {
					break;
				}
				Item item = createItem(elementItem);
				blockItems.getItemList().add(item);
			}
			if (blockItemsMap.containsKey(id)) {
				String message = "項目定義ファイルにてblockItemsのidが一意でありません";
				throw new FileFormatException(message);
			}
			blockItemsMap.put(id, blockItems);
		}
		if (blockItemsMap.size() > 1) {
			for (Entry<String, BlockItems> entrySet : blockItemsMap.entrySet()) {
				if ("".equals(entrySet.getValue().getKey())) {
					String message = "項目定義ファイルにてblockItemsのkeyが不正に省略されています";
					throw new FileFormatException(message);
				}
			}
		}
		return blockItemsMap;
	}

	/**
	 * "item"タグのElementインスタンスからItemインスタンスを作成する。
	 *
	 * @param element Elementインスタンス
	 * @return Itemインスタンス
	 * @throws FileFormatException ファイルに設定された値が不正な場合
	 */
	private static Item createItem(Element element) throws FileFormatException {
		Item item;
		String name = element.getAttribute("name");
		String type = element.getAttribute("type");
		int rowIndex = getIntAttribute(element, "rowIndex", 1, 1);
		int colIndex = getIntAttribute(element, "colIndex", 1, 1);
		if ("image".equalsIgnoreCase(type)) {
			int rowCount = getIntAttribute(element, "rowCount", 1, 1);
			int colCount = getIntAttribute(element, "colCount", 1, 1);
			int imageOffsetDx1 = getIntAttribute(element, "imageOffsetDx1", 0, 0, false);
			int imageOffsetDy1 = getIntAttribute(element, "imageOffsetDy1", 0, 0, false);
			int imageOffsetDx2 = getIntAttribute(element, "imageOffsetDx2", 0, 0, false);
			int imageOffsetDy2 = getIntAttribute(element, "imageOffsetDy2", 0, 0, false);
			String imageBaseUrl = element.getAttribute("imageBaseUrl");
			String imageBaseDir = element.getAttribute("imageBaseDir");
			item = new ImageItem(name, rowIndex, colIndex, rowCount, colCount, imageOffsetDx1, imageOffsetDy1, imageOffsetDx2, imageOffsetDy2,
					imageBaseUrl, imageBaseDir);
		} else if ("numeric".equalsIgnoreCase(type)) {
			item = new NumericItem(name, rowIndex, colIndex);
		} else if ("color".equalsIgnoreCase(type)) {
			item = new ColorItem(name, rowIndex, colIndex);
		} else {
			int splitmax = 0;
			String splitchar = null;
			try {
				splitmax = getIntAttribute(element, "splitmax", 1, 1);
				splitchar = element.getAttribute("splitchar");
			} catch (Exception ignore) {
			}
			if (splitmax > 0 && splitchar != null && !"".equals(splitchar)) {
				item = new SplitStringItem(name, rowIndex, colIndex, splitchar, splitmax);
			} else {
				item = new StringItem(name, rowIndex, colIndex);
			}
		}
		return item;
	}

	/**
	 * Elementインスタンスから数値型属性の値を取得する。
	 *
	 * @param element Elementインスタンス
	 * @param attributeName 属性名
	 * @param defaultValue 規定値
	 * @return 数値型属性の値
	 * @throws FileFormatException 値がint値でない場合
	 */
	private static int getIntAttribute(Element element, String attributeName, int defaultValue) throws FileFormatException {
		try {
			if (element.hasAttribute(attributeName)) {
				String attribute = element.getAttribute(attributeName);
				if (attribute == null) {
					return defaultValue;
				} else {
					return Integer.parseInt(attribute);
				}
			} else {
				return defaultValue;
			}
		} catch (Exception e) {
			String message = String.format("項目定義ファイルにて%1$sの%2$sの値が正しくありません", element.getTagName(), attributeName);
			throw new FileFormatException(message, e);
		}
	}

	/**
	 * Elementインスタンスから数値型属性の値を取得する。
	 *
	 * @param element Elementインスタンス
	 * @param attributeName 属性名
	 * @param defaultValue 規定値
	 * @param minValue 最小値
	 * @return 数値型属性の値
	 * @throws FileFormatException 値がint値でない場合
	 */
	private static int getIntAttribute(Element element, String attributeName, int defaultValue, int minValue) throws FileFormatException {
		return getIntAttribute(element, attributeName, defaultValue, minValue, true);
	}

	/**
	 * Elementインスタンスから数値型属性の値を取得する。
	 *
	 * @param element Elementインスタンス
	 * @param attributeName 属性名
	 * @param defaultValue 規定値
	 * @param minValue 最小値
	 * @param isException 値が最小値未満の場合例外にするかどうか
	 * @return 数値型属性の値
	 * @throws FileFormatException 値がint値でない場合、値が最小値未満でisExceptionが真の場合
	 */
	private static int getIntAttribute(Element element, String attributeName, int defaultValue, int minValue, boolean isException)
			throws FileFormatException {
		int iValue = getIntAttribute(element, attributeName, defaultValue);
		if (iValue >= minValue) {
			return iValue;
		} else {
			if (isException) {
				String message = String.format("項目定義ファイルにて%1$sの%2$sの値が%3$s未満です", element.getTagName(), attributeName, minValue);
				throw new FileFormatException(message);
			} else {
				return minValue;
			}
		}
	}
}
