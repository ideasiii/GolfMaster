package com.golfmaster.moduel.putt;

/**
 * WindRider（馭風）機台，LID 017、018、028。
 *
 * 球桿欄是 Putter 時（推桿模式），出球角度幾乎都是固定值 0.004，
 * 這時出球角度不拿來判等級，值照原樣保留。
 * 依據：core 盤點 2026-12-08，017 選 Putter 的 5,845 桿有 5,743 桿是 0.004，
 * 018 是 5,261／5,310，028 是 825／825。
 * 出球方向正值是偏右，和 E6 規範相同。
 */
public class WindRiderNormalizer extends DefaultNormalizer {

	static final String PUTTER_CLUB = "Putter";

	@Override
	public String name() {
		return "WindRiderNormalizer";
	}

	@Override
	public NormalizedShot normalize(long id, String lid, String clubType,
			Float ballSpeed, Float launchAngle, Float launchDirection) {
		NormalizedShot shot = super.normalize(id, lid, clubType, ballSpeed, launchAngle, launchDirection);
		shot.normalizerName = name();
		if (PUTTER_CLUB.equals(clubType)) {
			shot.launchAngleGradable = false;
			shot.launchAngleNotGradableReason = "club_putter_mode";
		}
		return shot;
	}
}
