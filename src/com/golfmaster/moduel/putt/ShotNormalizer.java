package com.golfmaster.moduel.putt;

/**
 * 把各廠商送進 shot_data 的一列轉成 E6 規範的格式。
 * 每家廠商一個實作，LID 和實作的對應在 VendorRegistry。
 */
public interface ShotNormalizer {

	/** 類別名稱，給〔詳細數值〕的「狀態」分頁顯示。 */
	String name();

	/**
	 * @param id              shot_data.id
	 * @param lid             shot_data.LID
	 * @param clubType        shot_data.ClubType
	 * @param ballSpeed       shot_data.BallSpeed
	 * @param launchAngle     shot_data.LaunchAngle
	 * @param launchDirection shot_data.LaunchDirection
	 */
	NormalizedShot normalize(long id, String lid, String clubType,
			Float ballSpeed, Float launchAngle, Float launchDirection);
}
