package com.golfmaster.moduel.putt;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 推桿擊球數據建議的文字。
 *
 * 正本：golf_anl_ws putting-extraction 分支
 *   app/docs/design_putting_analytics/working_spec/feedback/shot_data_putting_text.json（commit 78c6ded）。
 * 改文字要先改正本，再照抄到這裡。多筆項目（session）沒有用到，沒有抄。
 * 開發用比對程式會逐字比對這裡和正本。
 */
public final class PuttShotAdviceText {

	private PuttShotAdviceText() {
	}

	/** 項目說明（點開才看的那一層）。 */
	public static final class Item {
		public final String title;
		public final String what;
		public final String effect;

		Item(String title, String what, String effect) {
			this.title = title;
			this.what = what;
			this.effect = effect;
		}
	}

	/**
	 * 每推建議：現象、有推桿影片結果時改顯示的現象（只有部分代碼有，其他是 null）、
	 * 可能原因（可能是 null）、要挑建議的池。
	 */
	public static final class Shot {
		public final String phenomenon;
		public final String phenomenonVideo;
		public final String cause;
		public final String[] tipPools;

		Shot(String phenomenon, String cause, String... tipPools) {
			this(phenomenon, null, cause, tipPools);
		}

		private Shot(String phenomenon, String phenomenonVideo, String cause, String[] tipPools) {
			this.phenomenon = phenomenon;
			this.phenomenonVideo = phenomenonVideo;
			this.cause = cause;
			this.tipPools = tipPools;
		}

		static Shot withVideo(String phenomenon, String phenomenonVideo, String cause, String... tipPools) {
			return new Shot(phenomenon, phenomenonVideo, cause, tipPools);
		}
	}

	public static final String ITEM_DIRECTION = "item.direction";
	public static final String ITEM_LAUNCH = "item.launch";

	public static final String GUIDE_OFF_WITH_ISSUE = "guide.video.off_with_issue";
	public static final String GUIDE_OFF_NO_ISSUE = "guide.video.off_no_issue";
	public static final String GUIDE_LAUNCH_NO_ISSUE = "guide.video.launch_no_issue";
	public static final String GUIDE_GOOD_WITH_ISSUE = "guide.video.good_with_issue";

	public static final Map<String, Item> ITEMS;
	public static final Map<String, Shot> SHOTS;
	public static final Map<String, String[]> TIP_POOLS;
	public static final Map<String, String> VIDEO_GUIDE;

	static {
		Map<String, Item> items = new LinkedHashMap<>();
		items.put(ITEM_DIRECTION, new Item("出球方向",
				"球離開推桿時往哪個方向出去，主要由擊球那一瞬間桿面朝哪裡決定。",
				"出球方向偏了，推的距離越遠，球偏離目標越多。"));
		items.put(ITEM_LAUNCH, new Item("出球角度",
				"球離開推桿時往上的角度。",
				"角度太高時，球可能先跳一下、滑一段才開始滾，方向和距離都比較難控制。"));
		ITEMS = Collections.unmodifiableMap(items);

		Map<String, Shot> shots = new LinkedHashMap<>();
		shots.put("shot.direction.fair.right", new Shot("推得不錯，推出去時稍微偏右。", "可能瞄準線或觸球瞬間的桿面沒有對正。", "tip.aim"));
		shots.put("shot.direction.fair.left", new Shot("推得不錯，推出去時稍微偏左。", "可能瞄準線或觸球瞬間的桿面沒有對正。", "tip.aim"));
		shots.put("shot.direction.fair.nolr", new Shot("推得不錯，推出去時稍微偏離目標。", "可能瞄準線或觸球瞬間的桿面沒有對正。", "tip.aim"));
		shots.put("shot.direction.fair.right.launch_good", new Shot("滾動不錯，推出去時偏右。", "可能瞄準線或觸球瞬間的桿面沒有對正。", "tip.aim"));
		shots.put("shot.direction.fair.left.launch_good", new Shot("滾動不錯，推出去時偏左。", "可能瞄準線或觸球瞬間的桿面沒有對正。", "tip.aim"));
		shots.put("shot.direction.fair.nolr.launch_good", new Shot("滾動不錯，推出去時偏離目標。", "可能瞄準線或觸球瞬間的桿面沒有對正。", "tip.aim"));
		shots.put("shot.direction.needs_work.right", Shot.withVideo("起推偏右，注意手腕。", "起推偏右了。", "可能瞄準線或觸球瞬間的桿面沒有對正。", "tip.aim"));
		shots.put("shot.direction.needs_work.left", Shot.withVideo("起推偏左，注意手腕。", "起推偏左了。", "可能瞄準線或觸球瞬間的桿面沒有對正。", "tip.aim"));
		shots.put("shot.direction.needs_work.nolr", Shot.withVideo("起推偏離目標，注意手腕。", "起推偏離目標了。", "可能瞄準線或觸球瞬間的桿面沒有對正。", "tip.aim"));
		shots.put("shot.launch.needs_work", new Shot("出球有點偏高。", "可能架桿時雙手沒有對齊球，桿面跟著往上仰。", "tip.shaft_upright"));
		shots.put("shot.combo.direction_launch.right", new Shot("起推偏右，出球也偏高。", "可能架桿跑掉，或擊球時手腕翻轉把球撈起。", "tip.combo"));
		shots.put("shot.combo.direction_launch.left", new Shot("起推偏左，出球也偏高。", "可能架桿跑掉，或擊球時手腕翻轉把球撈起。", "tip.combo"));
		shots.put("shot.combo.direction_launch.nolr", new Shot("起推偏離目標，出球也偏高。", "可能架桿跑掉，或擊球時手腕翻轉把球撈起。", "tip.combo"));
		shots.put("shot.summary.all_good.launch", new Shot("方向瞄得很準，保持下去！", null, "tip.keep"));
		shots.put("shot.summary.all_good", new Shot("完美推桿，方向很正！", null, "tip.keep"));
		shots.put("shot.summary.launch_good", new Shot("出球高度剛好，保持下去！", null, "tip.keep"));
		shots.put("shot.summary.no_advice", new Shot("這一桿的擊球數據不完整，這次沒有推桿建議。", null));
		SHOTS = Collections.unmodifiableMap(shots);

		Map<String, String[]> pools = new LinkedHashMap<>();
		pools.put("tip.aim", new String[] {
				"專注觸球瞬間，桿面請保持方正。",
				"檢查球是否在慣用眼上方，腳、髖、肩是否平行目標線。",
				"固定手腕，用肩膀帶動推桿擺動。" });
		pools.put("tip.shaft_upright", new String[] {
				"架桿時讓桿身保持直立，雙手對齊球。",
				"肩膀和雙臂維持三角形，一起擺動。",
				"記得固定手腕，桿面才不會往上仰。" });
		pools.put("tip.keep", new String[] {
				"繼續保持這個節奏！再多練習5-7顆。",
				"記得這個感覺，再多練幾顆觀察分布。",
				"看幾次目標後盯住球再推，推完別急著抬頭（靜眼練習）。" });
		pools.put("tip.combo", new String[] {
				"先把桿面對準目標，方向穩了再讓球貼地滾出去。",
				"先把方向練準，再記得架桿時讓桿身保持直立。",
				"先請人從後方看桿面有沒有對準，穩了再固定手腕。" });
		pools.put("tip.tempo", new String[] {
				"用上桿的長短控制力道，下桿保持同樣的節奏。",
				"上桿和送桿長度差不多，擊球時不要突然加速或放慢。" });
		TIP_POOLS = Collections.unmodifiableMap(pools);


		Map<String, String> guide = new LinkedHashMap<>();
		guide.put(GUIDE_OFF_WITH_ISSUE, "{tabs}動作再調整一下。");
		guide.put(GUIDE_OFF_NO_ISSUE, "先檢查瞄準線和觸球時的桿面。");
		guide.put(GUIDE_LAUNCH_NO_ISSUE, "先檢查架桿時雙手有沒有對齊球。");
		guide.put(GUIDE_GOOD_WITH_ISSUE, "{tabs}動作還可以更好。");
		VIDEO_GUIDE = Collections.unmodifiableMap(guide);
	}
}
