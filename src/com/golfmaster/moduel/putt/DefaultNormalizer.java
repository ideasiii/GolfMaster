package com.golfmaster.moduel.putt;

/**
 * 符合 E6 規範的廠商（含 Power Swing 2000），以及 VendorRegistry 沒有列到的 LID。
 * 欄位照原值。
 */
public class DefaultNormalizer implements ShotNormalizer {

	@Override
	public String name() {
		return "DefaultNormalizer";
	}

	@Override
	public NormalizedShot normalize(long id, String lid, String clubType,
			Float ballSpeed, Float launchAngle, Float launchDirection) {
		NormalizedShot shot = new NormalizedShot();
		shot.id = id;
		shot.lid = lid;
		shot.clubType = clubType;
		shot.ballSpeed = ballSpeed;
		shot.launchAngle = launchAngle;
		shot.launchDirection = launchDirection;
		shot.normalizerName = name();
		return shot;
	}
}
