package com.golfmaster.moduel.putt;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 只用擊球數據的推桿判斷：是不是推桿、出球方向與出球角度的等級、建議代碼、挑哪一條建議。
 * 規則照 golf_anl_ws 的 putt_rules.py 與 ui_handoff/advice_fixtures.py，門檻在 PuttRuleParams。
 * 每次呼叫重新算，結果不存。
 */
public final class PuttShotAdvisor {

	public static final String STATUS_PUTT = "putt";
	public static final String STATUS_NOT_PUTT = "not_putt";
	/** 球速是空值或不大於 0，整筆不分析。 */
	public static final String STATUS_NO_BALL_SPEED = "no_ball_speed";

	public static final String PATH_DECLARED = "declared";
	public static final String PATH_LOW = "low";

	public static final String GOOD = "good";
	public static final String FAIR = "fair";
	public static final String WORK = "needs_work";
	public static final String NOT_GRADED = "not_graded";

	/** 擊球偏了（方向普通或需加強，或角度偏高）。 */
	public static final String VERDICT_OFF = "off";
	/** 判得出的項目都好。 */
	public static final String VERDICT_GOOD = "good";
	/** 兩項都不判（shot.summary.no_advice）。 */
	public static final String VERDICT_NONE = "none";

	public static final String CODE_NO_ADVICE = "shot.summary.no_advice";

	private PuttShotAdvisor() {
	}

	/** 挑到的一條建議。 */
	public static final class Tip {
		public final String pool;
		public final int index;
		public final String text;

		Tip(String pool, int index, String text) {
			this.pool = pool;
			this.index = index;
			this.text = text;
		}
	}

	public static final class Result {
		public NormalizedShot shot;
		public String status;
		/** declared（球桿欄 Putter）或 low（低速低角度）；不是推桿時是 null。 */
		public String detectPath;
		public String directionGrade;
		/** 出球方向不判的原因：missing、over_limit。 */
		public String directionReason;
		public String launchGrade;
		/** 出球角度不判的原因：club_putter_mode、missing、zero_or_negative。 */
		public String launchReason;
		public String code;
		public String verdict;
		public List<Tip> tips = new ArrayList<>();

		public boolean isPutt() {
			return STATUS_PUTT.equals(status);
		}

		/** 給頁面的 JSON。文字一起放進去，頁面不用再查表。 */
		public JSONObject toJson() {
			JSONObject json = new JSONObject();
			json.put("status", status);
			json.put("detectPath", nullable(detectPath));
			json.put("lid", nullable(shot == null ? null : shot.lid));
			json.put("normalizer", nullable(shot == null ? null : shot.normalizerName));

			JSONObject input = new JSONObject();
			input.put("clubType", nullable(shot == null ? null : shot.clubType));
			input.put("ballSpeed", number(shot == null ? null : shot.ballSpeed));
			input.put("launchAngle", number(shot == null ? null : shot.launchAngle));
			input.put("launchDirection", number(shot == null ? null : shot.launchDirection));
			json.put("input", input);

			if (!isPutt()) {
				return json;
			}
			json.put("directionGrade", directionGrade);
			json.put("directionReason", nullable(directionReason));
			json.put("launchGrade", launchGrade);
			json.put("launchReason", nullable(launchReason));
			json.put("code", code);
			json.put("verdict", verdict);

			PuttShotAdviceText.Shot shotText = PuttShotAdviceText.SHOTS.get(code);
			json.put("phenomenon", shotText == null ? JSONObject.NULL : shotText.phenomenon);
			// 有推桿影片結果時頁面改顯示這一句；這個代碼沒有時是 null，頁面照用 phenomenon
			json.put("phenomenonVideo", shotText == null || shotText.phenomenonVideo == null
					? JSONObject.NULL : shotText.phenomenonVideo);
			json.put("cause", shotText == null || shotText.cause == null ? JSONObject.NULL : shotText.cause);

			JSONArray tipArray = new JSONArray();
			for (Tip tip : tips) {
				JSONObject tipJson = new JSONObject();
				tipJson.put("pool", tip.pool);
				tipJson.put("index", tip.index);
				tipJson.put("text", tip.text);
				tipArray.put(tipJson);
			}
			json.put("tips", tipArray);

			// 項目說明只放這一桿有判的項目
			JSONArray items = new JSONArray();
			if (!NOT_GRADED.equals(directionGrade)) {
				items.put(itemJson(PuttShotAdviceText.ITEM_DIRECTION));
			}
			if (!NOT_GRADED.equals(launchGrade)) {
				items.put(itemJson(PuttShotAdviceText.ITEM_LAUNCH));
			}
			json.put("items", items);

			JSONObject guide = new JSONObject();
			guide.put("offWithIssue", PuttShotAdviceText.VIDEO_GUIDE.get(PuttShotAdviceText.GUIDE_OFF_WITH_ISSUE));
			guide.put("offNoIssue", PuttShotAdviceText.VIDEO_GUIDE.get(PuttShotAdviceText.GUIDE_OFF_NO_ISSUE));
			guide.put("launchNoIssue", PuttShotAdviceText.VIDEO_GUIDE.get(PuttShotAdviceText.GUIDE_LAUNCH_NO_ISSUE));
			guide.put("goodWithIssue", PuttShotAdviceText.VIDEO_GUIDE.get(PuttShotAdviceText.GUIDE_GOOD_WITH_ISSUE));
			json.put("videoGuide", guide);
			return json;
		}

		private static JSONObject itemJson(String key) {
			PuttShotAdviceText.Item item = PuttShotAdviceText.ITEMS.get(key);
			JSONObject itemJson = new JSONObject();
			itemJson.put("key", key);
			itemJson.put("title", item.title);
			itemJson.put("what", item.what);
			itemJson.put("effect", item.effect);
			return itemJson;
		}

		private static Object nullable(String text) {
			return text == null ? JSONObject.NULL : text;
		}

		private static Object number(Float value) {
			// 用 Float 的字串轉 Double，避免 8.2 變成 8.199999809265137
			return value == null ? JSONObject.NULL : Double.valueOf(value.toString());
		}
	}

	/** 讀到原始欄位後，依 LID 轉換再判斷。 */
	public static Result advise(long id, String lid, String clubType,
			Float ballSpeed, Float launchAngle, Float launchDirection) {
		NormalizedShot shot = VendorRegistry.forLid(lid)
				.normalize(id, lid, clubType, ballSpeed, launchAngle, launchDirection);
		return advise(shot);
	}

	public static Result advise(NormalizedShot shot) {
		Result result = new Result();
		result.shot = shot;

		Float speed = shot.ballSpeed;
		if (speed == null || speed <= 0f) {
			result.status = STATUS_NO_BALL_SPEED;
			return result;
		}
		result.detectPath = detectPath(shot);
		if (result.detectPath == null) {
			result.status = STATUS_NOT_PUTT;
			return result;
		}
		result.status = STATUS_PUTT;

		gradeDirection(shot, result);
		gradeLaunch(shot, result);
		result.code = adviceCode(result.directionGrade, result.launchGrade, shot.launchDirection);
		result.verdict = verdictOf(result.code);
		result.tips = pickTips(result.code, shot.id);
		return result;
	}

	/** declared、low，或 null（不是推桿）。兩條都成立時算 declared。 */
	static String detectPath(NormalizedShot shot) {
		double speed = shot.ballSpeed;
		if (PuttRuleParams.CLUB_PUTTER.equals(shot.clubType)
				&& speed <= PuttRuleParams.CLUB_PUTTER_MAX_SPEED) {
			return PATH_DECLARED;
		}
		Float launch = shot.launchAngle;
		if (launch != null && launch >= 0f && launch <= PuttRuleParams.LOW_MAX_LAUNCH
				&& speed <= PuttRuleParams.LOW_MAX_SPEED) {
			return PATH_LOW;
		}
		return null;
	}

	private static void gradeDirection(NormalizedShot shot, Result result) {
		Float direction = shot.launchDirection;
		if (direction == null) {
			result.directionGrade = NOT_GRADED;
			result.directionReason = "missing";
			return;
		}
		double size = Math.abs(direction.doubleValue());
		if (size > PuttRuleParams.DIRECTION_IMPLAUSIBLE) {
			result.directionGrade = NOT_GRADED;
			result.directionReason = "over_limit";
		} else if (size <= PuttRuleParams.DIRECTION_GOOD_MAX) {
			result.directionGrade = GOOD;
		} else if (size <= PuttRuleParams.DIRECTION_FAIR_MAX) {
			result.directionGrade = FAIR;
		} else {
			result.directionGrade = WORK;
		}
	}

	private static void gradeLaunch(NormalizedShot shot, Result result) {
		Float launch = shot.launchAngle;
		if (!shot.launchAngleGradable) {
			result.launchGrade = NOT_GRADED;
			result.launchReason = shot.launchAngleNotGradableReason;
		} else if (launch == null) {
			result.launchGrade = NOT_GRADED;
			result.launchReason = "missing";
		} else if (launch <= 0f) {
			result.launchGrade = NOT_GRADED;
			result.launchReason = "zero_or_negative";
		} else {
			result.launchGrade = (launch <= PuttRuleParams.LAUNCH_GOOD_MAX) ? GOOD : WORK;
		}
	}

	private static boolean isOff(String grade) {
		return FAIR.equals(grade) || WORK.equals(grade);
	}

	/** 出球方向正值是偏右。 */
	private static String sideOf(Float direction) {
		return direction > 0f ? "right" : "left";
	}

	static String adviceCode(String directionGrade, String launchGrade, Float direction) {
		if (isOff(directionGrade) && WORK.equals(launchGrade)) {
			return "shot.combo.direction_launch." + sideOf(direction);
		}
		if (FAIR.equals(directionGrade) && GOOD.equals(launchGrade)) {
			// 方向稍微偏而且出球角度好：現象句先講滾動不錯
			return "shot.direction." + FAIR + "." + sideOf(direction) + ".launch_good";
		}
		if (isOff(directionGrade)) {
			return "shot.direction." + directionGrade + "." + sideOf(direction);
		}
		if (WORK.equals(launchGrade)) {
			return "shot.launch.needs_work";
		}
		if (GOOD.equals(directionGrade)) {
			return GOOD.equals(launchGrade) ? "shot.summary.all_good.launch" : "shot.summary.all_good";
		}
		if (GOOD.equals(launchGrade)) {
			return "shot.summary.launch_good";
		}
		return CODE_NO_ADVICE;
	}

	private static String verdictOf(String code) {
		if (CODE_NO_ADVICE.equals(code)) {
			return VERDICT_NONE;
		}
		return code.startsWith("shot.summary.") ? VERDICT_GOOD : VERDICT_OFF;
	}

	/**
	 * 每個池挑一條：shot_data id 除以池子條數取餘數。
	 * 後面的池挑到前面已經挑過的同一句時，改挑下一條。
	 */
	static List<Tip> pickTips(String code, long id) {
		List<Tip> picks = new ArrayList<>();
		PuttShotAdviceText.Shot shotText = PuttShotAdviceText.SHOTS.get(code);
		if (shotText == null) {
			return picks;
		}
		for (String poolName : shotText.tipPools) {
			String[] pool = PuttShotAdviceText.TIP_POOLS.get(poolName);
			if (pool == null || pool.length == 0) {
				continue;
			}
			int index = (int) (id % pool.length);
			for (Tip picked : picks) {
				if (picked.text.equals(pool[index])) {
					index = (index + 1) % pool.length;
					break;
				}
			}
			picks.add(new Tip(poolName, index, pool[index]));
		}
		return picks;
	}
}
