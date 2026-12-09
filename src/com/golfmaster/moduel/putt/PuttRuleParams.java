package com.golfmaster.moduel.putt;

/**
 * 推桿擊球數據規則的門檻。
 *
 * 來源：golf_anl_ws putting-extraction 分支
 *   app/putting_exp/shot_data_rules/putt_rules.py（commit 11ad92d），
 *   說明見 app/docs/design_putting_analytics/working_spec/feedback/shot_data_putting_rules.md。
 * 改門檻時兩邊要一起改。
 */
public final class PuttRuleParams {

	private PuttRuleParams() {
	}

	/* 判斷是不是推桿：球桿欄是 Putter 且球速不超過 CLUB_PUTTER_MAX_SPEED，
	   或球速不超過 LOW_MAX_SPEED 且出球角度在 0 到 LOW_MAX_LAUNCH 之間。 */

	/** 判斷條件裡比對的球桿欄字串，和 putt_rules.py 的 GENERIC_DETECT 相同。 */
	public static final String CLUB_PUTTER = "Putter";

	/**
	 * 初始建議值。WindRider 選 Putter 的球速分布在 30 到 50 最少，
	 * 50 以上又變多（選了 Putter 卻打全揮桿）。
	 */
	public static final double CLUB_PUTTER_MAX_SPEED = 30.0;

	/** 初始建議值。user 看影片確認的 8 支工研院推桿全抓到的組合裡最窄的（規則文件 2.3 節）。 */
	public static final double LOW_MAX_SPEED = 15.0;

	/** 初始建議值。同上。 */
	public static final double LOW_MAX_LAUNCH = 6.0;

	/* 出球方向（度，取絕對值）。依據：球洞直徑 108 mm（高爾夫規則），
	   直線平地推要進，約 3 公尺 1.0 度、1 公尺 3.1 度以內（Karlsen 2010 p.63）。 */

	/** 不超過這個值是「好」，約 3 公尺直線推的容許範圍。 */
	public static final double DIRECTION_GOOD_MAX = 1.0;

	/** 不超過這個值是「普通」，超過是「需加強」，約 1 公尺直線推的容許範圍。 */
	public static final double DIRECTION_FAIR_MAX = 3.0;

	/** 初始建議值。超過這個值當作讀錯，不判。 */
	public static final double DIRECTION_IMPLAUSIBLE = 20.0;

	/* 出球角度（度）。0 以下或空值不判。 */

	/**
	 * 初始建議值。大於 0 且不超過這個值是「好」，超過是「偏高」。
	 * 參考 SAM PuttLab 第 4 集：快果嶺約 2 度、慢果嶺 3 到 4 度。
	 */
	public static final double LAUNCH_GOOD_MAX = 4.0;
}
