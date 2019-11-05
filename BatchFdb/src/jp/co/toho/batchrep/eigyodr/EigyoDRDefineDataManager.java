package jp.co.toho.batchrep.eigyodr;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

/**
 * 項目定義情報管理クラス。<br>
 * 項目定義ファイル（XML）から情報を読み込んで返却する機能を提供する。<br>
 * StAXパーサを使用しているため、順番にEigyoDRDefineItemを取得することだけ可能。<br>
 * 構造
 * <ul>
 * <li>ルート root</li>
 * <li>アイテム item</li>
 * <li>項目名 name</li>
 * <li>項目名 name</li>
 * <li>レイアウト layout</li>
 * <li>└レイアウト縦位置 rowIndex</li>
 * <li>└レイアウト横位置 colIndex</li>
 * <li>グループ group</li>
 * <li>└繰り返しキー項目 key</li>
 * <li>└繰り返し方向・縦 vertical</li>
 * <li>└繰り返し回数 repeatCount</li>
 * <li>└繰り返し前項目 keyBefore</li>
 * <li>└あふれ件数縦位置 overCountRow</li>
 * <li>└あふれ件数横位置 overCountCol</li>
 * </ul>
 * 
 * @version Rev 11.7.8 新規作成 by 吉村
 */
public class EigyoDRDefineDataManager {
	/**
	 * タグ名
	 */
	private enum TagName {
		ITEM, LAYOUT, GROUP;
		private boolean equalsName(QName qName) {
			return (qName == null) ? false : toString().equalsIgnoreCase(qName.getLocalPart());
		}
	}

	/**
	 * 属性名
	 */
	private enum AttrName {
		NAME("name"), KEY("key"), NUMERIC("numeric"), ROW_INDEX("rowIndex"), COL_INDEX("colIndex"), REPEAT_COUNT("repeatCount"), VERTICAL("vertical"), OVER_COUNT_ROW(
				"overCountRow"), OVER_COUNT_COL("overCountCol");
		private String name;

		AttrName(String name) {
			this.name = name;
		}

		@Override
		public String toString() {
			return name;
		}

		private QName getQName() {
			return new QName(name);
		}
	}

	/** 項目定義ファイルパス */
	private File defineFile;
	/** XMLInputFactoryインスタンス */
	private XMLInputFactory factory;
	/** ファイル読込用 */
	private InputStream inStream;
	/** XML読込用 */
	private XMLEventReader reader;
	/** 次のアイテム */
	private EigyoDRDefineItem nextEntry;

	/**
	 * コンストラクタ。
	 * 
	 * @param defineFilePath 項目定義ファイルパス
	 */
	public EigyoDRDefineDataManager(String defineFilePath) {
		this.defineFile = new File(defineFilePath);
		this.factory = XMLInputFactory.newInstance();
		if (!this.defineFile.isFile()) {
			throw new IllegalArgumentException("Wrong defineFilePath.");
		}
	}

	/**
	 * 情報読み込みを開始する。
	 * 
	 * @throws IOException 入出力エラー発生時
	 * @throws XMLStreamException XML読込エラー発生時
	 */
	public void open() throws IOException, XMLStreamException {
		inStream = new BufferedInputStream(new FileInputStream(this.defineFile));
		reader = factory.createXMLEventReader(inStream, "UTF-8");
	}

	/**
	 * 情報読み込みを終了する。
	 * 
	 * @throws IOException 入出力エラー発生時
	 * @throws XMLStreamException XML読込エラー発生時
	 */
	public void close() throws IOException, XMLStreamException {
		reader.close();
		inStream.close();
	}

	/**
	 * 次のEigyoDRDefineItemが取得できる場合に true を返します。
	 * 
	 * @return 次のEigyoDRDefineItemが取得できる場合は true
	 * @throws XMLStreamException XML読込エラー発生時
	 * @throws NumberFormatException 数値変換失敗時
	 */
	public boolean hasNextItem() throws XMLStreamException {
		nextEntry = getNextEntry();
		return (nextEntry != null);
	}

	/**
	 * 次のEigyoDRDefineItemを返します。
	 * 
	 * @return 次のEigyoDRDefineItem
	 */
	public EigyoDRDefineItem nextItem() {
		return nextEntry;
	}

	/**
	 * 次のEigyoDRDefineItemを生成します。
	 * 
	 * @return 次のEigyoDRDefineItem
	 * @throws XMLStreamException XML読込エラー発生時
	 * @throws NumberFormatException 数値変換失敗時
	 */
	private EigyoDRDefineItem getNextEntry() throws XMLStreamException {
		EigyoDRDefineItem item = null;
		EigyoDRDefineItem group = null;
		XMLEvent event = null;
		while (reader.hasNext()) {
			event = reader.nextEvent();
			if (event.isStartElement()) {
				StartElement start = event.asStartElement();
				QName qName = start.getName();
				if (TagName.ITEM.equalsName(qName)) {
					// <item name="xxx">
					item = new EigyoDRDefineItem();
					Attribute nameAttr = start.getAttributeByName(AttrName.NAME.getQName());
					Attribute numAttr = start.getAttributeByName(AttrName.NUMERIC.getQName());
					if (nameAttr != null) {
						item.setName(nameAttr.getValue());
					}
					if (numAttr != null) {
						item.setNumeric(Boolean.parseBoolean(numAttr.getValue()));
					}
				} else if (TagName.LAYOUT.equalsName(qName)) {
					// <layout rowIndex="999" colIndex="999" />
					if (item != null) {
						Attribute rowIndexAttr = start.getAttributeByName(AttrName.ROW_INDEX.getQName());
						Attribute colIndexAttr = start.getAttributeByName(AttrName.COL_INDEX.getQName());
						item.setRowIndex(Integer.parseInt(rowIndexAttr.getValue()));
						item.setColIndex(Integer.parseInt(colIndexAttr.getValue()));
					}
				} else if (TagName.GROUP.equalsName(qName)) {
					// <group key="xxxxx" vertical="true" repeatCount="999" overCountRow="999" overCountCol="999">
					group = new EigyoDRDefineItem();
					Attribute keyAttr = start.getAttributeByName(AttrName.KEY.getQName());
					Attribute verticalAttr = start.getAttributeByName(AttrName.VERTICAL.getQName());
					Attribute repeatCountAttr = start.getAttributeByName(AttrName.REPEAT_COUNT.getQName());
					Attribute overCountRow = start.getAttributeByName(AttrName.OVER_COUNT_ROW.getQName());
					Attribute overCountCol = start.getAttributeByName(AttrName.OVER_COUNT_COL.getQName());
					group.setKey(keyAttr.getValue());
					group.setVertical((verticalAttr == null) ? true : Boolean.parseBoolean(verticalAttr.getValue()));
					if (repeatCountAttr != null) {
						group.setRepeatCount(Integer.parseInt(repeatCountAttr.getValue()));
					}
					if (overCountRow != null) {
						group.setOverCountRow(Integer.parseInt(overCountRow.getValue()));
					}
					if (overCountCol != null) {
						group.setOverCountCol(Integer.parseInt(overCountCol.getValue()));
					}
				}

			} else if (event.isEndElement()) {
				EndElement end = event.asEndElement();
				QName qName = end.getName();
				if (TagName.ITEM.equalsName(qName)) {
					if (group == null) {
						// </item>終了タグで脱出
						return item;
					} else {
						group.getChildList().add(item);
						item = null;
					}
				}
				if (TagName.GROUP.equalsName(qName)) {
					// </group>終了タグで脱出
					return group;
				}
			}
		}
		return null;
	}
}
