/**
 * @fileoverview 此檔案負責管理頁首的導覽按鈕。
 * 它會動態判斷當前頁面，並禁用對應的導覽按鈕。
 * 對於其他導覽按鈕，它會添加點擊事件監聽器，以便在切換頁面時保留原始的 URL 查詢參數。
 */

/**
 * 當 DOM 內容完全加載後，初始化頁首導覽按鈕的功能。
 *
 * 此事件監聽器會執行以下操作：
 * 1. 查找所有具有 'nav-button' 類別的按鈕。
 * 2. 獲取當前頁面的 URL、檔案名稱和查詢參數。
 * 3. 遍歷所有導覽按鈕：
 *    - 如果按鈕對應的頁面是當前頁面，則禁用該按鈕並添加 'current-page' 樣式。
 *    - 否則，為按鈕添加點擊事件，點擊後會導向目標頁面，並附加原始的 URL 參數。
 *
 * @listens DOMContentLoaded
 * @returns {void}
 */
document.addEventListener('DOMContentLoaded', function() {
    const navButtons = document.querySelectorAll('.nav-button');

    // 獲取當前頁面的 URL 參數和檔案名稱
    const currentUrl = new URL(window.location.href);
    // 取得路徑的最後一部分作為當前檔案名
    const currentPath = currentUrl.pathname.split('/').pop();
    // 獲取所有參數 (例如: ?user=xxx&id=yyy)
    const urlParams = currentUrl.search;

    // 設置按鈕事件監聽和禁用狀態
    navButtons.forEach(button => {
        const targetPage = button.getAttribute('data-page');

        // 防呆：沒有 data-page 屬性的按鈕跳過（例如純動作按鈕誤掛 nav-button class）
        if (!targetPage) return;

        // 檢查目標頁面是否是當前頁面
        if (targetPage === currentPath) {
            // 禁用當前頁面按鈕
            button.disabled = true;
            button.classList.add('current-page'); // 可選：用於額外的樣式標記
        } else {
            // 添加點擊事件
            button.addEventListener('click', function() {
                // 建構新的 URL： [目標頁面] + [原始參數]
                const newUrl = targetPage + urlParams;

                // 執行頁面跳轉
                window.location.href = newUrl;
            });
        }
    });
});

/**
 * 版面等比縮小（清單第 13 項，12-01 定：固定畫布等比縮放、只縮不放）。
 *
 * 揮桿、切桿、推桿三頁是照固定 1240 寬的畫布（.c_m）設計的展示畫面。
 * 視窗放不下時整塊等比縮小：比例 = max(MIN_SCALE, min(1, 視窗寬 / 畫布寬, 視窗高 / 畫布高))。
 * 小到比例低於 MIN_SCALE（0.45，12-01 user 定）就停在 0.45、改用捲軸看，排法維持電腦版、不會跑版。
 *   0.45 時：640×480、直立 608×1080 都還能整頁看完；寬 < 558 或高 < 320 才出現捲軸。
 * 對齊（一律靠上、左右 safe center）寫在各頁 CSS 檔尾。
 *
 * ⭐ 用 transform: scale()，⛔ 不要改回 CSS zoom：
 *    zoom 在 Firefox 會被取整到 1/64（算 0.87 實際用 0.875，內容超出畫面），
 *    而且 Chart.js 量到的尺寸各家不同，圖表會被縮兩次（12-01 Firefox 136 實測）。
 *    transform 只改看起來的大小，版面與 JS 量到的尺寸維持原本 1240 寬，各家行為一致。
 *    代價是縮小後原本的版面空間還在，所以用負的 margin 把多出來的寬高補回去。
 *
 * ⛔ 只套用在載入 GM08_3 / GM08_short / GM08_putt.css 的頁面；realtime 頁也載入這支，但不在範圍內。
 * 12-01 user 定停用手機版排法（三支 CSS 原本 712px 以下的手機設定已拿掉）：任何寬度都用電腦版排法加上面的縮放。
 */
(function () {
    const PAGE_CSS = 'link[href*="GM08_3.css"], link[href*="GM08_short.css"], link[href*="GM08_putt.css"]';
    const MIN_SCALE = 0.45;

    function resetCanvas(canvas) {
        canvas.style.transform = '';
        canvas.style.transformOrigin = '';
        canvas.style.marginRight = '';
        canvas.style.marginBottom = '';
    }

    function fitCanvas() {
        const canvas = document.querySelector('.c_m');
        if (!canvas || !document.querySelector(PAGE_CSS)) return;

        // 先回到原尺寸量畫布大小；同一段同步程式裡再套回去，畫面不會閃
        resetCanvas(canvas);

        // ⚠️ 要連溢出畫布的內容一起算：切桿頁右欄實際約 826 高，會超出 .c_m 的 710（只量 offsetHeight 會吃掉底部兩列）
        const w = Math.max(canvas.offsetWidth, canvas.scrollWidth);
        const h = Math.max(canvas.offsetHeight, canvas.scrollHeight);
        // ⛔ 不要用 innerWidth/innerHeight：手機或觸控模擬（含 Chrome 開發者工具的裝置模擬）內容比螢幕寬時，
        //    瀏覽器會自動拉遠，innerWidth 跟著變大（608 寬量到 1238），算出來就不縮放（12-01 實測）。
        //    clientWidth/clientHeight 是版面的寬高，不受拉遠、雙指縮放影響。
        //    代價：量的當下畫布是原尺寸，可能暫時有捲軸，會少算捲軸寬（約 15px），比例略小一點，看不出差別。
        const vw = document.documentElement.clientWidth;
        const vh = document.documentElement.clientHeight;
        if (!w || !h) return;

        // 留 2px 餘裕，避免小數像素進位後剛好超出 1px 出現捲軸
        const scale = Math.max(MIN_SCALE, Math.min(1, (vw - 2) / w, (vh - 2) / h));
        if (scale >= 1) return;

        canvas.style.transformOrigin = 'top left';
        canvas.style.transform = `scale(${scale})`;
        // 補回縮小後多出來的版面空間：外框寬高變成縮小後的大小，置中與捲軸才會正確
        canvas.style.marginRight = `${-canvas.offsetWidth * (1 - scale)}px`;
        canvas.style.marginBottom = `${-canvas.offsetHeight * (1 - scale)}px`;
    }

    let pending = false;
    function scheduleFit() {
        if (pending) return;
        pending = true;
        requestAnimationFrame(() => { pending = false; fitCanvas(); });
    }

    document.addEventListener('DOMContentLoaded', () => {
        fitCanvas();
        // 畫布內容載入後高度可能改變（數據、圖表、⇄ 切換面板），跟著重算
        const canvas = document.querySelector('.c_m');
        if (canvas && window.ResizeObserver) new ResizeObserver(scheduleFit).observe(canvas);
    });
    window.addEventListener('load', fitCanvas);
    window.addEventListener('resize', scheduleFit);
})();
