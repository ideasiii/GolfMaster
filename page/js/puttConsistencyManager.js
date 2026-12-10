/**
 * @fileoverview puttConsistencyManager.js：推桿頁右欄上方的「推桿穩定度」圖。
 *
 * 資料來自 PuttingShotData.processPuttConsistency()：同一個 Player、同一支球桿的最近幾推（含這一推）。
 *
 * 兩軸都是碰球瞬間量到的值，不用滾動後的結果（TotalDistFt 是模擬器依草皮摩擦係數算的），
 * 也不用 ShortGameData 的 landing_points（那是球飛行模型反推的落點，對推桿不成立）。
 *   橫軸：LaunchDirection 原始值。中線 0 度是目標線，正值偏右，各機台相同，跟擊球結果分頁的出球方向是同一個基準。
 *   縱軸：BallSpeed 減這幾推的平均。推的距離每次不同，球速沒有正確值，所以只跟自己的平均比。
 *   平均點：（這幾推的平均出球方向, 0）。離中線多遠表示習慣往哪邊推。
 *   虛線橢圓：圍著平均點，兩軸各一個樣本標準差（兩軸單位不同，所以是橢圓），少於 2 推不畫。圈的大小表示穩不穩。
 * 之前幾推裡，出球方向絕對值超過 PUTT_CONSISTENCY_DIRECTION_LIMIT 的不畫，也不算進平均和標準差，
 * 所以畫的點可能少於後端撈的筆數。這一推不論出球方向多少都保留，跟其他點一樣算進平均和標準差。
 * 這個值跟擊球結果不判的門檻 PuttRuleParams.DIRECTION_IMPLAUSIBLE 相同，改一邊要改另一邊。
 * 不分推的距離：距離不同的推混在一起時，散得開也可能只是距離不同（方向的散布也會隨距離變大）。
 *
 * 軸標「力道偏強／力道偏弱」不寫「太強／太弱」，因為縱軸的原點是自己的平均，不是正確的力道。
 * 橫軸寫「出球」，因為那是出球方向，不是球最後停的位置。
 * 圖上不顯示數字（刻度、tooltip 都關掉），中線不標字。
 *
 * 顏色比照 shortTableManager.js 的落點圖：
 *   最新這一推：亮綠 rgba(0,255,132,1)，半徑放大加白框
 *   之前幾推：亮黃 rgb(255,206,86)，越新越不透明（alpha 0.35 到 0.90；這一頁會投在投影機上，比切桿頁的 0.20 高）
 *   平均點與散布圈：亮藍 rgb(54,162,235)
 * 圖說的記號顏色寫在 GM08_putt.css 的 .putt-consistency-legend .mk-*，兩邊要一致。
 */

const PUTT_CONSISTENCY_TEXT = {
    title: '推桿穩定度',
    note: '越集中越穩定',
    up: '力道偏強', down: '力道偏弱', left: '出球偏左', right: '出球偏右',
};

// 之前幾推的出球方向（度，絕對值）超過這個值不畫，這一推不受限制；跟 PuttRuleParams.DIRECTION_IMPLAUSIBLE 相同
const PUTT_CONSISTENCY_DIRECTION_LIMIT = 20.0;

const PUTT_CONSISTENCY_COLORS = {
    current: 'rgba(0, 255, 132, 1)',
    previous: function (alpha) { return 'rgba(255, 206, 86, ' + alpha + ')'; },
    average: 'rgba(54, 162, 235, 1)',
    spread: 'rgba(54, 162, 235, 0.85)',
    axis: '#8f979b',
    text: '#ffffff',
};

/**
 * 把後端的最近幾推換成圖上的點。不碰 DOM，驗收程式直接測它。
 *
 * @param {Object} data {currentId, shots:[{id, ballSpeed, launchDirection}]}，新的在前；可以是 null
 * @returns {{n:number, points:Array, meanX:number, sdX:(number|null), sdY:(number|null), rangeX:number, rangeY:number}}
 *   points: [{x, y, current, alpha}]，x 是出球方向原始值（0 是目標線），y 是球速減平均
 *   meanX: 平均出球方向，平均點和散布圈畫在 (meanX, 0)
 */
function buildPuttConsistencyPoints(data) {
    const isNumber = function (value) { return typeof value === 'number' && isFinite(value); };
    const currentId = data ? data.currentId : null;
    const isCurrent = function (shot) {
        return currentId !== null && currentId !== undefined && shot.id === currentId;
    };
    const shots = ((data && data.shots) || []).filter(function (shot) {
        return shot && isNumber(shot.ballSpeed) && isNumber(shot.launchDirection)
            && (isCurrent(shot) || Math.abs(shot.launchDirection) <= PUTT_CONSISTENCY_DIRECTION_LIMIT);
    });
    const count = shots.length;
    const empty = { n: 0, points: [], meanX: 0, sdX: null, sdY: null, rangeX: 1, rangeY: 1 };
    if (count === 0) return empty;

    const mean = function (key) {
        return shots.reduce(function (sum, shot) { return sum + shot[key]; }, 0) / count;
    };
    const stdev = function (key, average) {
        if (count < 2) return null;
        const squares = shots.reduce(function (sum, shot) { return sum + Math.pow(shot[key] - average, 2); }, 0);
        return Math.sqrt(squares / (count - 1));
    };
    const meanDirection = mean('launchDirection');
    const meanSpeed = mean('ballSpeed');

    const points = shots.map(function (shot, index) {
        // 新的在前：index 0 最新。之前幾推越舊越淡（0.90 到 0.35）
        const older = count > 1 ? index / (count - 1) : 0;
        return {
            x: shot.launchDirection,
            y: shot.ballSpeed - meanSpeed,
            current: isCurrent(shot),
            alpha: Number((0.90 - 0.55 * older).toFixed(2)),
        };
    });

    const sdX = stdev('launchDirection', meanDirection);
    const sdY = stdev('ballSpeed', meanSpeed);
    // 兩軸都以 0 為中心對稱；範圍包住最遠的點和散布圈再留邊，全部是 0 時給 1 避免範圍是 0
    const reach = function (key, center, spread) {
        const farthest = points.reduce(function (max, point) { return Math.max(max, Math.abs(point[key])); }, 0);
        const range = Math.max(farthest, Math.abs(center) + (spread || 0)) * 1.25;
        return range > 0 ? range : 1;
    };
    return {
        n: count, points: points, meanX: meanDirection, sdX: sdX, sdY: sdY,
        rangeX: reach('x', meanDirection, sdX), rangeY: reach('y', 0, sdY),
    };
}


class PuttConsistencyManager {

    /**
     * @param {Object} opts
     * @param {string} opts.consistencyId 穩定度區塊的容器 id（內含 .box-title、.putt-consistency-map、.putt-consistency-legend）
     */
    constructor(opts) {
        this.el = document.getElementById(opts.consistencyId);
        this.chart = null;
    }

    /** @param {Object} data processPuttConsistency() 的回傳值；沒有就給 null */
    render(data) {
        if (!this.el) return;
        // 診斷用：圖是拿「這一桿的球桿」撈同球員的最近幾筆。
        // 最新一桿不是推桿時（LID 模式下會發生），畫的就是那支球桿的散布 ——
        // 畫面上看不出來，所以在這裡留一行給工程師對。
        if (data) {
            // 球桿種類有兩種異常，後端處理不同（PuttingShotData.queryRecentPutts），畫面上都看不出來，所以在這裡講明白：
            //   空的：後端不撈其他推 → 圖上沒有資料點
            //   '0' ：當成一般值撈同球員所有 '0' 的紀錄 → 可能混到別支球桿，力道軸的尺度就不只是推桿的
            const club = (data.clubType === null || data.clubType === undefined) ? '' : String(data.clubType).trim();
            if (club === '') {
                console.warn('[推桿穩定度] 這一桿沒有球桿種類，不撈其他推，穩定度圖沒有資料');
            } else if (club === '0') {
                console.warn('[推桿穩定度] 這一桿的球桿種類是 \'0\'，取樣可能混入其他球桿');
            }
            console.log('[推桿穩定度] 球桿=' + (data.clubType === null || data.clubType === undefined ? '(不明)' : data.clubType)
                + '　球員=' + (data.player === null || data.player === undefined ? '(不明)' : data.player)
                + '　LID=' + (data.lid === null || data.lid === undefined ? '(不明)' : data.lid)
                + '　這一桿 id=' + data.currentId
                + '　取樣 ' + ((data.shots || []).length) + ' 筆');
            const overLimit = (data.shots || []).filter(function (shot) {
                return shot && shot.id !== data.currentId && typeof shot.launchDirection === 'number'
                    && Math.abs(shot.launchDirection) > PUTT_CONSISTENCY_DIRECTION_LIMIT;
            });
            if (overLimit.length > 0) {
                console.log('[推桿穩定度] 出球方向超過 ' + PUTT_CONSISTENCY_DIRECTION_LIMIT + ' 度不畫 ' + overLimit.length + ' 筆，id='
                    + overLimit.map(function (shot) { return shot.id; }).join(','));
            }
        }
        const titleEl = this.el.querySelector('.box-title');
        const mapEl = this.el.querySelector('.putt-consistency-map');
        const legendEl = this.el.querySelector('.putt-consistency-legend');

        if (titleEl) titleEl.textContent = PUTT_CONSISTENCY_TEXT.title;
        // 圖說只有一行
        if (legendEl) {
            legendEl.innerHTML =
                '<span class="mk mk-new">●</span> 最新一推'
                + '<span class="mk mk-avg">⊕</span> 平均'
                + '<span class="mk"></span>' + PUTT_CONSISTENCY_TEXT.note;
        }
        if (!mapEl || typeof Chart === 'undefined') return;

        mapEl.innerHTML = '<div class="putt-consistency-canvas"><canvas></canvas></div>';
        if (this.chart) this.chart.destroy();
        this.chart = new Chart(mapEl.querySelector('canvas'), this.buildConfig(buildPuttConsistencyPoints(data)));
    }

    buildConfig(built) {
        const C = PUTT_CONSISTENCY_COLORS;
        const datasets = [];

        if (built.sdX > 0 && built.sdY > 0) {
            const ring = [];
            for (let i = 0; i <= 64; i++) {
                const t = (i / 64) * Math.PI * 2;
                ring.push({ x: built.meanX + built.sdX * Math.cos(t), y: built.sdY * Math.sin(t) });
            }
            datasets.push({
                type: 'line', data: ring, borderColor: C.spread, borderWidth: 1.6, borderDash: [5, 5],
                pointRadius: 0, fill: false, tension: 0, order: 50,
            });
        }

        const previous = built.points.filter(function (p) { return !p.current; });
        datasets.push({
            type: 'scatter', data: previous,
            backgroundColor: previous.map(function (p) { return C.previous(p.alpha); }),
            pointRadius: 5, pointBorderWidth: 0, order: 40,
        });

        if (built.n > 0) {
            // 平均點：空心圓加十字，畫在 (平均出球方向, 0)
            datasets.push({
                type: 'scatter', data: [{ x: built.meanX, y: 0 }], pointStyle: 'circle', pointRadius: 9,
                backgroundColor: 'rgba(0,0,0,0)', borderColor: C.average, pointBorderWidth: 2.6, order: 20,
            });
            datasets.push({
                type: 'scatter', data: [{ x: built.meanX, y: 0 }], pointStyle: 'cross', pointRadius: 9,
                borderColor: C.average, pointBorderWidth: 2.6, order: 19,
            });
        }

        const current = built.points.filter(function (p) { return p.current; });
        datasets.push({
            type: 'scatter', data: current, backgroundColor: C.current,
            pointRadius: 7, pointBorderColor: 'rgba(255,255,255,0.8)', pointBorderWidth: 2, order: 1,
        });

        const T = PUTT_CONSISTENCY_TEXT;
        // 字級 22px 是投影機上看得清楚的大小（舊示意圖放大後約 24px）。
        // 軸標畫在圖表區外的留白裡，留白依標籤字數計算（中文字寬約等於字級），文案字數改了也不會被切掉。
        // 直線畫在 x = 0（目標線），橫線畫在 y = 0（平均力道）。
        const AXIS_FONT_PX = 22;
        const AXIS_GAP_PX = 6;
        const sidePad = Math.max(T.left.length, T.right.length) * AXIS_FONT_PX + AXIS_GAP_PX + 4;
        const vertPad = AXIS_FONT_PX + AXIS_GAP_PX + 2;
        const axesPlugin = {
            id: 'puttConsistencyAxes',
            beforeDatasetsDraw: function (chart) {
                const ctx = chart.ctx;
                const a = chart.chartArea;
                const x0 = chart.scales.x.getPixelForValue(0);
                const y0 = chart.scales.y.getPixelForValue(0);
                ctx.save();
                ctx.strokeStyle = C.axis;
                ctx.lineWidth = 1.4;
                ctx.beginPath();
                ctx.moveTo(x0, a.top); ctx.lineTo(x0, a.bottom);
                ctx.moveTo(a.left, y0); ctx.lineTo(a.right, y0);
                ctx.stroke();
                ctx.fillStyle = C.text;
                ctx.font = AXIS_FONT_PX + 'px sans-serif';
                ctx.textAlign = 'center';
                ctx.textBaseline = 'bottom';
                ctx.fillText(T.up, x0, a.top - 4);
                ctx.textBaseline = 'top';
                ctx.fillText(T.down, x0, a.bottom + 4);
                ctx.textBaseline = 'middle';
                ctx.textAlign = 'right';
                ctx.fillText(T.left, a.left - AXIS_GAP_PX, y0);
                ctx.textAlign = 'left';
                ctx.fillText(T.right, a.right + AXIS_GAP_PX, y0);
                ctx.restore();
            },
        };

        return {
            type: 'scatter',
            data: { datasets: datasets },
            options: {
                // 關掉動畫：截圖（PDF）時點要在最終位置
                animation: false,
                responsive: true,
                maintainAspectRatio: false,
                layout: { padding: { top: vertPad, bottom: vertPad, left: sidePad, right: sidePad } },
                plugins: { legend: { display: false }, tooltip: { enabled: false } },
                events: [],
                scales: {
                    x: { type: 'linear', min: -built.rangeX, max: built.rangeX,
                        ticks: { display: false }, grid: { display: false }, border: { display: false } },
                    y: { type: 'linear', min: -built.rangeY, max: built.rangeY,
                        ticks: { display: false }, grid: { display: false }, border: { display: false } },
                },
            },
            plugins: [axesPlugin],
        };
    }
}
