package com.golfmaster.moduel.putt;

/**
 * 推桿判斷用的一筆擊球數據，欄位格式以 E6 規範為準。
 * 出球方向正值是偏右。數值欄位用 Float，資料庫是 NULL 時為 null。
 */
public class NormalizedShot {
	public long id;
	public String lid;
	public String clubType;
	public Float ballSpeed;
	public Float launchAngle;
	public Float launchDirection;

	/** 出球角度能不能拿來判等級。值本身不改。 */
	public boolean launchAngleGradable = true;
	/** 出球角度不拿來判等級的原因代碼，例如 club_putter_mode。可以判時是 null。 */
	public String launchAngleNotGradableReason;

	/** 做轉換的類別名稱，給〔詳細數值〕的「狀態」分頁顯示。 */
	public String normalizerName;
}
