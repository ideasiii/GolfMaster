package com.golfmaster.moduel.putt;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 推桿擊球數據建議的文字。
 *
 * 正本：golf_anl_ws putting-extraction 分支
 *   app/docs/design_putting_analytics/working_spec/feedback/shot_data_putting_text.json（commit 08a06ed）。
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

	/** 每推建議：現象、可能原因（可能是 null）、要挑建議的池。 */
	public static final class Shot {
		public final String phenomenon;
		public final String cause;
		public final String[] tipPools;

		Shot(String phenomenon, String cause, String... tipPools) {
			this.phenomenon = phenomenon;
			this.cause = cause;
			this.tipPools = tipPools;
		}
	}

	public static final String ITEM_DIRECTION = "item.direction";
	public static final String ITEM_LAUNCH = "item.launch";

	public static final String GUIDE_OFF_WITH_ISSUE = "guide.video.off_with_issue";
	public static final String GUIDE_OFF_NO_ISSUE = "guide.video.off_no_issue";
	public static final String GUIDE_GOOD_WITH_ISSUE = "guide.video.good_with_issue";

	public static final Map<String, Item> ITEMS;
	public static final Map<String, Shot> SHOTS;
	public static final Map<String, String[]> TIP_POOLS;
	public static final String[] SHARED_TIPS;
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
		shots.put("shot.direction.fair.right", new Shot("出球稍微偏右。", "可能架桿時桿面朝右。", "tip.aim"));
		shots.put("shot.direction.fair.left", new Shot("出球稍微偏左。", "可能架桿時桿面朝左。", "tip.aim"));
		shots.put("shot.direction.fair.nolr", new Shot("出球稍微偏離目標方向。", "可能架桿時桿面沒有對準目標。", "tip.aim"));
		shots.put("shot.direction.needs_work.right", new Shot("出球明顯偏右。", "可能架桿時桿面朝右。", "tip.aim"));
		shots.put("shot.direction.needs_work.left", new Shot("出球明顯偏左。", "可能架桿時桿面朝左。", "tip.aim"));
		shots.put("shot.direction.needs_work.nolr", new Shot("出球明顯偏離目標方向。", "可能架桿時桿面沒有對準目標。", "tip.aim"));
		shots.put("shot.launch.needs_work", new Shot("出球偏高。", "可能架桿時桿面就往上仰。", "tip.shaft_upright"));
		shots.put("shot.combo.direction_launch.right", new Shot("出球偏右且偏高。", "可能架桿時桿面朝右且往上仰。", "tip.combo"));
		shots.put("shot.combo.direction_launch.left", new Shot("出球偏左且偏高。", "可能架桿時桿面朝左且往上仰。", "tip.combo"));
		shots.put("shot.combo.direction_launch.nolr", new Shot("出球方向偏了且偏高。", "可能架桿時桿面沒有對準目標且往上仰。", "tip.combo"));
		shots.put("shot.summary.all_good.launch", new Shot("出球方向和高度都很好。", null, "tip.keep"));
		shots.put("shot.summary.all_good", new Shot("出球方向很正。", null, "tip.keep"));
		shots.put("shot.summary.launch_good", new Shot("出球高度到位。", null, "tip.keep"));
		shots.put("shot.summary.no_advice", new Shot("這一桿的擊球數據不完整，這次沒有推桿建議。", null));
		SHOTS = Collections.unmodifiableMap(shots);

		Map<String, String[]> pools = new LinkedHashMap<>();
		pools.put("tip.aim", new String[] {
				"桿面對準目標之後，雙腳和肩膀擺成跟目標線平行。",
				"在球上方拉一條線指向目標，練習讓球沿著線出去。",
				"請人從後方看，確認架桿時桿面對著目標。",
				"球放在兩腳中間、稍微靠前腳。" });
		pools.put("tip.shaft_upright", new String[] {
				"架桿時桿身保持直立，雙手對齊球。",
				"推桿時肩膀和雙臂維持三角形，一起擺動。",
				"手腕保持不動，桿面才不會往上仰。" });
		pools.put("tip.keep", new String[] {
				"在球上方拉一條線，確認每一推都沿著線出去。",
				"每一推都用一樣的準備，看目標、對桿面、站好再推。" });
		pools.put("tip.combo", new String[] {
				"先讓桿面對準目標，等方向穩了，再讓球貼著地面滾出去。",
				"先拉一條線練出球方向，等方向穩了，再讓桿身保持直立。",
				"先請人從後方看桿面有沒有對準，等方向穩了，再注意手腕保持不動。" });
		pools.put("tip.tempo", new String[] {
				"用上桿的長短控制力道，下桿保持同樣的節奏。",
				"上桿和送桿長度差不多，擊球時不要突然加速或放慢。" });
		TIP_POOLS = Collections.unmodifiableMap(pools);

		SHARED_TIPS = new String[] { "球放在兩腳中間、稍微靠前腳。" };

		Map<String, String> guide = new LinkedHashMap<>();
		guide.put(GUIDE_OFF_WITH_ISSUE, "{tabs}動作需調整。");
		guide.put(GUIDE_OFF_NO_ISSUE, "請先檢查架桿時桿面有沒有對準目標。");
		guide.put(GUIDE_GOOD_WITH_ISSUE, "{tabs}動作可再調整。");
		VIDEO_GUIDE = Collections.unmodifiableMap(guide);
	}
}
