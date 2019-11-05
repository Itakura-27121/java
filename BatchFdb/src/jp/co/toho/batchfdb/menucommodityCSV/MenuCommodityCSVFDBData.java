package jp.co.toho.batchfdb.menucommodityCSV;

import java.sql.ResultSet;
import java.sql.SQLException;

import jp.co.toho.batchfdb.menucommodity.MenuCommodityFDBData;

/**
 * WM_FDBﾒﾆｭｰ商品情報のデータ保持クラス
 * 
 * @author Suzuki, 吉村
 * @version Rev ??.??.?? 新規作成 by suzuki
 * @version Rev 14.7.18 No.14_004 食の安心情報 アレルゲンにカシューナッツとごまを追加 by 吉村
 */
public class MenuCommodityCSVFDBData
		extends MenuCommodityFDBData {

	/** 業態CD */
	private int GyotaiCD;
	/** 業態名称 */
	private String GyotaiNm;
	/** ﾒﾆｭｰｸﾞﾙｰﾌﾟCD */
	private long menuGroupCD;
	/** ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称 */
	private String menuGroupNm;
	/** ﾒﾆｭｰ部門CD */
	private long menuBumonCD;
	/** ﾒﾆｭｰ部門名称 */
	private String menuBumonNm;
	/** 予約日 */
	private String startDate;
	/** 終了日 */
	private String endDate;
	/** 売価 */
	private long price;
	/** 原価 */
	private long cost;
	/** 原価率 */
	private double costPer;
	/** メニュー消費税区分 */
	private int taxKbn;
	/** 新予約日 */
	private String newStartDate;
	/** 新売価 */
	private long newPrice;
	/** 新原価 */
	private long newCost;
	/** 新原価率 */
	private double newCostPer;
	/** 新消費税区分 */
	private int newTaxKbn;
	/** 新ﾒﾆｭｰ名称 */
	private String newMenuNm;

	/**
	 * FDB情報を保持するResultSetからオブジェクトを作成するコンストラクタ
	 * 
	 * @param rs FDB情報を保持するResultSet
	 * @throws SQLException
	 */
	public MenuCommodityCSVFDBData(ResultSet rs) throws SQLException {
		super(rs);
		setGyotaiCD(rs.getInt("業態CD"));
		setGyotaiNm(rs.getString("業態名称"));
		setMenuGroupCD(rs.getLong("ﾒﾆｭｰｸﾞﾙｰﾌﾟCD"));
		setMenuGroupNm(rs.getString("ﾒﾆｭｰｸﾞﾙｰﾌﾟ名称"));
		setMenuBumonCD(rs.getLong("ﾒﾆｭｰ部門CD"));
		setMenuBumonNm(rs.getString("ﾒﾆｭｰ部門名称"));
		setStartDate(rs.getString("ﾒﾆｭｰ開始日"));
		setEndDate(rs.getString("ﾒﾆｭｰ終了日"));
		setPrice(rs.getLong("売価"));
		setCost(rs.getLong("原価"));
		setCostPer(rs.getDouble("原価率"));
		setTaxKbn(rs.getInt("メニュー消費税区分"));
		setNewStartDate(rs.getString("新ﾒﾆｭｰ開始日"));
		setNewMenuNm(rs.getString("新ﾒﾆｭｰ名称"));
		setNewPrice(rs.getLong("新売価"));
		setNewCost(rs.getLong("新原価"));
		setNewCostPer(rs.getDouble("新原価率"));
		setNewTaxKbn(rs.getInt("新消費税区分"));
	}

	/**
	 * @return the gyotaiCD
	 */
	public int getGyotaiCD() {
		return GyotaiCD;
	}

	/**
	 * @param gyotaiCD the gyotaiCD to set
	 */
	public void setGyotaiCD(int gyotaiCD) {
		GyotaiCD = gyotaiCD;
	}

	/**
	 * @return the gyotaiNm
	 */
	public String getGyotaiNm() {
		return GyotaiNm;
	}

	/**
	 * @param gyotaiNm the gyotaiNm to set
	 */
	public void setGyotaiNm(String gyotaiNm) {
		GyotaiNm = gyotaiNm;
	}

	/**
	 * @return the menuGroupCD
	 */
	public long getMenuGroupCD() {
		return menuGroupCD;
	}

	/**
	 * @param menuGroupCD the menuGroupCD to set
	 */
	public void setMenuGroupCD(long menuGroupCD) {
		this.menuGroupCD = menuGroupCD;
	}

	/**
	 * @return the menuGroupNm
	 */
	public String getMenuGroupNm() {
		return menuGroupNm;
	}

	/**
	 * @param menuGroupNm the menuGroupNm to set
	 */
	public void setMenuGroupNm(String menuGroupNm) {
		this.menuGroupNm = menuGroupNm;
	}

	/**
	 * @return the menuBumonCD
	 */
	public long getMenuBumonCD() {
		return menuBumonCD;
	}

	/**
	 * @param menuBumonCD the menuBumonCD to set
	 */
	public void setMenuBumonCD(long menuBumonCD) {
		this.menuBumonCD = menuBumonCD;
	}

	/**
	 * @return the menuBumonNm
	 */
	public String getMenuBumonNm() {
		return menuBumonNm;
	}

	/**
	 * @param menuBumonNm the menuBumonNm to set
	 */
	public void setMenuBumonNm(String menuBumonNm) {
		this.menuBumonNm = menuBumonNm;
	}

	/**
	 * @return the startDate
	 */
	public String getStartDate() {
		return startDate;
	}

	/**
	 * @param startDate the startDate to set
	 */
	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	/**
	 * @return the endDate
	 */
	public String getEndDate() {
		return endDate;
	}

	/**
	 * @param endDate the endDate to set
	 */
	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}

	/**
	 * @return the price
	 */
	public long getPrice() {
		return price;
	}

	/**
	 * @param price the price to set
	 */
	public void setPrice(long price) {
		this.price = price;
	}

	/**
	 * @return the cost
	 */
	public long getCost() {
		return cost;
	}

	/**
	 * @param cost the cost to set
	 */
	public void setCost(long cost) {
		this.cost = cost;
	}

	/**
	 * @return the costPer
	 */
	public double getCostPer() {
		return costPer;
	}

	/**
	 * @param costPer the costPer to set
	 */
	public void setCostPer(double costPer) {
		this.costPer = costPer;
	}

	/**
	 * @return the taxKbn
	 */
	public int getTaxKbn() {
		return taxKbn;
	}

	/**
	 * @param taxKbn the taxKbn to set
	 */
	public void setTaxKbn(int taxKbn) {
		this.taxKbn = taxKbn;
	}

	/**
	 * @return the newStartDate
	 */
	public String getNewStartDate() {
		return newStartDate;
	}

	/**
	 * @param newStartDate the newStartDate to set
	 */
	public void setNewStartDate(String newStartDate) {
		this.newStartDate = newStartDate;
	}

	/**
	 * @return the newPrice
	 */
	public long getNewPrice() {
		return newPrice;
	}

	/**
	 * @param newPrice the newPrice to set
	 */
	public void setNewPrice(long newPrice) {
		this.newPrice = newPrice;
	}

	/**
	 * @return the newCost
	 */
	public long getNewCost() {
		return newCost;
	}

	/**
	 * @param newCost the newCost to set
	 */
	public void setNewCost(long newCost) {
		this.newCost = newCost;
	}

	/**
	 * @return the newCostPer
	 */
	public double getNewCostPer() {
		return newCostPer;
	}

	/**
	 * @param newCostPer the newCostPer to set
	 */
	public void setNewCostPer(double newCostPer) {
		this.newCostPer = newCostPer;
	}

	/**
	 * @return the newTaxKbn
	 */
	public int getNewTaxKbn() {
		return newTaxKbn;
	}

	/**
	 * @param newTaxKbn the newTaxKbn to set
	 */
	public void setNewTaxKbn(int newTaxKbn) {
		this.newTaxKbn = newTaxKbn;
	}

	/**
	 * @return the newMenuNm
	 */
	public String getNewMenuNm() {
		return newMenuNm;
	}

	/**
	 * @param newMenuNm the newMenuNm to set
	 */
	public void setNewMenuNm(String newMenuNm) {
		this.newMenuNm = newMenuNm;
	}
}
