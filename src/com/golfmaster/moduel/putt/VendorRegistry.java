package com.golfmaster.moduel.putt;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * LID 對應到哪一家廠商的轉換類別。
 * 沒有列在表上的 LID 用 DefaultNormalizer。
 */
public final class VendorRegistry {

	private static final ShotNormalizer DEFAULT = new DefaultNormalizer();
	private static final ShotNormalizer WIND_RIDER = new WindRiderNormalizer();
	private static final ShotNormalizer ITRI = new ItriNormalizer();

	private static final Map<String, ShotNormalizer> BY_LID;
	static {
		Map<String, ShotNormalizer> byLid = new HashMap<>();
		// WindRider（馭風）
		byLid.put("017", WIND_RIDER);
		byLid.put("018", WIND_RIDER);
		byLid.put("028", WIND_RIDER);
		// 工研院
		byLid.put("1000", ITRI);
		byLid.put("3000", ITRI);
		// Power Swing（力揮 2000）
		byLid.put("2000", DEFAULT);
		BY_LID = Collections.unmodifiableMap(byLid);
	}

	private VendorRegistry() {
	}

	public static ShotNormalizer forLid(String lid) {
		if (lid == null) {
			return DEFAULT;
		}
		ShotNormalizer normalizer = BY_LID.get(lid.trim());
		return normalizer == null ? DEFAULT : normalizer;
	}
}
