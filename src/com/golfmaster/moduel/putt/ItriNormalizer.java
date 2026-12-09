package com.golfmaster.moduel.putt;

/**
 * 工研院（ITRI）機台，LID 1000、3000，兩種機型共用。
 *
 * 推桿判斷用到的四個欄位（球桿、球速、出球角度、出球方向）和 E6 規範相同，照原值。
 * 出球方向正值是偏右（core 用 head 鏡頭實測，2026-12-08）。
 * 出球角度是整數度，剛好 0 時由 PuttShotAdvisor 判為不判。
 */
public class ItriNormalizer extends DefaultNormalizer {

	@Override
	public String name() {
		return "ItriNormalizer";
	}

	@Override
	public NormalizedShot normalize(long id, String lid, String clubType,
			Float ballSpeed, Float launchAngle, Float launchDirection) {
		NormalizedShot shot = super.normalize(id, lid, clubType, ballSpeed, launchAngle, launchDirection);
		shot.normalizerName = name();
		return shot;
	}
}
