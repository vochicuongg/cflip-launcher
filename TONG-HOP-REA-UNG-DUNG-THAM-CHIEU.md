# Tổng hợp REA ứng dụng tham chiếu — toàn bộ những gì đã dịch ngược

Ngày tổng hợp: 2026-12-12. Nguồn: báo cáo gốc `BAO-CAO-WIDGET-LAG.md` (2026-11-20, cùng thư mục này),
các file bằng chứng REA trong `results/`, và lịch sử CFlip sau đó.
Tên ứng dụng được viết trung tính theo quy tắc Cường đặt ngày 2026-11-20; tên gói gốc nằm trong
`manifest.json` ở từng thư mục chứa APK.

## 1. Đối tượng đã dịch ngược

Phương pháp: REA (rea-agents 6.9.0 + JADX 0.7.1, phân tích tĩnh, không chạy APK), đối chiếu với
source CFlip (branch `vc30-code-only` vc258 và `main` 3.6.0 lúc đó).

| App | Version | minSdk / targetSdk | SHA-256 base APK |
|---|---|---|---|
| Ứng dụng tham chiếu (launcher màn hình phụ) | 9.9.9 (154) | 34 / 36 | `cd827dd8…373123` |
| Ứng dụng cover thứ hai | 0.4.4 (35) | 30 / 36 | `48af7736…8e7f3268` |
| CFlip (của Cường) | vc258 / 3.6.0 | — | source tại `~/workspace/CFlip` |

Cả hai đều là gói XAPK v2 có config split (arm64_v8a, ngôn ngữ, mật độ màn hình).
Tổng dung lượng gói: ứng dụng tham chiếu ~23,6 MB; ứng dụng cover thứ hai ~3,0 MB.

Quyền đáng chú ý (từ manifest):

- **Ứng dụng tham chiếu:** Internet, trạng thái mạng, nhận boot, chỉnh âm lượng, rung, đặt hình nền,
  foreground service (kèm media projection), thanh toán + kiểm tra giấy phép Play.
- **Ứng dụng cover thứ hai:** thông báo, nhận boot, **API của Shizuku**, vẽ đè hệ thống
  (SYSTEM_ALERT_WINDOW), đặt hình nền, foreground service (special use + media projection),
  Wi-Fi/Bluetooth, Internet, thanh toán + kiểm tra giấy phép Play.

## 2. Kiến trúc widget của ứng dụng tham chiếu — snapshot dựng sẵn, factory chỉ đọc

Đây là bằng chứng mạnh nhất của đợt REA. Widget lưới ứng dụng của nó không hề làm việc nặng
trong factory:

- Factory là class `t5.a`. `onGetViewFactory` gán sẵn snapshot và settings vào factory.
- `onCreate` / `onDataSetChanged` → `f()`: thử đọc **render snapshot đã lưu sẵn** qua store
  (`b1.i` + `b5.a(context)`); chỉ khi đọc lỗi mới fallback dựng lại từ catalog manager
  (`h.k(...)`). **Không hề query PackageManager trong factory.**
- Kiểu dữ liệu snapshot: `v5.c` = RenderSnapshot(danh sách item `v5.a`, metrics `v5.b`, chuỗi, thời gian);
  mỗi item `v5.a` chứa sẵn **Bitmap icon đã render**, label, badge, cờ favorite/dual,
  click_action, danh sách package của nhóm. Chuỗi trong dex xác nhận các tên nội bộ của
  snapshot lưới ứng dụng, snapshot catalog (`apps_snapshot.json`), snapshot icon theo package,
  kèm các trường `cacheHit=` và `iconBitmap=`.
- `getViewAt()`: chỉ `setImageViewBitmap` từ bitmap có sẵn + set text/visibility — thuần đọc RAM,
  không render lại.
- `getLoadingView()`: trả view giữ chỗ thật (layout item, icon/label INVISIBLE), không trả null.
- `onUpdate()`: update ngay bằng snapshot hiện có, rồi `postDelayed` 2 nhịp refresh
  **350 ms và 1200 ms** — không chặn lần hiển thị đầu tiên.

## 3. Ứng dụng cover thứ hai — cache icon/nhãn + throttle

- Factory là `g4.c` (1 trong 2 class implement RemoteViewsFactory, tìm bằng parser DEX interfaces).
- Có field static `ConcurrentHashMap` cache nhãn theo package và một lớp con `LruCache`
  (có `sizeOf()`) cache Bitmap icon: `getViewAt` tra cache trước, chỉ miss mới load drawable +
  convert + `put` vào cache.
- `getLoadingView()`: trả RemoteViews thật (root INVISIBLE), không null.
- Dex có chuỗi `refreshWidgetUI throttled (` — refresh giao diện widget được throttle.
- Adapter intent nhúng toàn bộ cấu hình (sort/cols/labels/category) vào data URI
  `widget://…/apps?widgetId=…&sort=…`: đổi cấu hình = factory mới, không đổi = factory cũ.

## 4. Điểm nghẽn của CFlip lúc đó và kết luận nguyên nhân

`AppGridFactory` trong `widget/AppGridWidgetProvider.kt` (cả 2 branch lúc đó):

1. `onCreate()` và `onDataSetChanged()` đều gọi `load()` **đồng bộ trên binder thread** của
   RemoteViewsService — host phải chờ `load()` xong mới gọi được `getCount()`/`getViewAt()`.
2. `load()` gồm: query PackageManager + `loadLabel` + `loadIcon` cho ~150–250 app khi process lạnh,
   query UsageStats 24h cho recents, 1 IPC `getPackageInfo`/app khi sort theo mới cài,
   6 lần đọc `CustomGroupStore` + gộp nhóm. Cache RAM của AppRepository chết cùng process.
3. `getViewAt()` **render lại Bitmap từ Drawable cho từng ô, từng lần gọi**; ô thư mục render 9 icon.
   Không có bitmap cache — cùng 1 icon bị render hàng chục lần khi cuộn/rebind.
4. `getLoadingView()` trả `null` — host không có view giữ chỗ, trên cover trông như đơ/trắng.
5. `onUpdate()` luôn `notifyAppWidgetViewDataChanged()` cho mọi widget id kể cả khi không đổi gì;
   `updateWidget()` còn tự load lại toàn bộ chỉ để lấy tiêu đề thư mục đang mở.
6. "Sau một thời gian gập mới nặng": process bị hệ thống thu hồi (cached process / Doze / LMK),
   factory bị destroy; lần chạm tiếp theo là cold start + `load()` đầy đủ chặn trước khung hình đầu.
   3–5 giây là tổng của khởi động process + query PM + loadIcon toàn bộ + render từng ô
   + có thể load 2 lần.

**Kết luận:** khựng 3–5 giây không phải do Samsung cover host chậm, mà do CFlip đặt toàn bộ việc nặng
trên đường đi của lần hiển thị đầu tiên và lặp lại ở mọi rebind — trong khi cả hai ứng dụng đối thủ
đều tách việc nặng ra khỏi factory: ứng dụng tham chiếu dựng snapshot trước và chỉ đọc;
ứng dụng cover thứ hai cache bitmap/nhãn và throttle refresh.

## 5. CFlip đã lấy gì từ đợt REA này

Bản sửa đầu tiên (branch `fix/appgrid-widget-lag`, từ `vc30-code-only`): `WidgetIconCache`
(LruCache theo `package@sizePx`), nạp app không kèm icon + load icon lười qua cache, cache
"items đã chuẩn bị" theo chữ ký cấu hình (TTL 15 s), `getLoadingView()` trả view giữ chỗ,
bỏ ép notify trong `onUpdate()` + debounce 250 ms ở `refreshAll()`, tiêu đề thư mục lưu kèm
khi mở nhóm.

**Bài học đắt nhất — host Samsung không theo hợp đồng của host tham chiếu:** bản build áp dụng
debounce notify + loading view không-null theo kiểu ứng dụng tham chiếu đã làm widget trên Flip5
của Cường chỉ hiện ô thư mục, mọi ô ứng dụng trống. Hotfix `cb0feec` (2026-11-20) khôi phục đúng
hành vi vc258: notify **ngay lập tức** trong cả `onUpdate` lẫn `refreshAll`, không debounce,
`getLoadingView()` trả về null, cộng chốt chặn không bao giờ publish lần load trống tạm thời.
Quy tắc đứng từ đó: không đưa lại notify trì hoãn/debounce hay loading view không-null cho
widget cover Samsung nếu chưa có bằng chứng trên máy thật.

**Kiến trúc lại theo mẫu snapshot** (`499fffc`, 2026-11-20): `widget/AppGridSnapshot.kt` — một
snapshot dùng chung toàn process chứa view trên cùng VÀ danh sách thành viên của mọi nhóm, mỗi item
có label + Bitmap icon render sẵn đúng cỡ px của host (1x thay vì 2x — ~15–20 MB thay vì ~70 MB);
chỉ dựng lại khi chữ ký dữ liệu đổi (nhóm đang mở không nằm trong chữ ký), không bao giờ publish
snapshot trống; provider làm ấm snapshot qua `rebuildAsync`, giữ notify ngay lập tức kiểu Samsung.
Factory `load()` chọn danh sách trên-cùng-hoặc-nhóm từ snapshot; `getViewAt` ráp RemoteViews từ
trường của item. Lưu đĩa thêm ở `96d016b` (snapshot sống qua process mới — đúng mẫu
`apps_snapshot` của ứng dụng tham chiếu). Cường xác nhận 2026-11-20 bản snapshot ổn định ("ổn áp").
Điểm còn theo dõi: độ nét icon ở 1x.

## 6. Quy tắc không nhắc tên (2026-11-20)

Cùng ngày, Cường chỉ đạo tên của hai ứng dụng đối thủ không được xuất hiện ở đâu trong hệ thống.
Đã quét toàn bộ 46 file text tracked trong repo CFlip sang cách viết trung tính ("the reference app");
định danh chức năng duy nhất mang tên đối thủ — class + file của thanh trượt trong Quick Panel —
được đổi tên thành `PanelSlider`. Kiểm chứng: grep toàn repo cho mọi biến thể tên trả về 0.
Các báo cáo phân tích ngoài repo (như thư mục này) vẫn giữ tên gốc như hồ sơ lịch sử;
`CLAUDE.md` và `docs/HISTORY.md` của CFlip cũng còn nhắc tên nên được giữ ngoài git.

## 7. Liên quan gần nhất: quan sát trên màn hình phụ (2026-12-07)

Cường nhận xét ứng dụng tham chiếu (và Good Lock) vẫn dùng bình thường trên màn hình phụ, trong khi
mở Gallery từ CFlip thì hiện thông báo "Mở điện thoại để tiếp tục". Việc này dẫn tới 3 đợt REA
tiếp theo — nhưng là REA của **app khác**, không phải của ứng dụng tham chiếu:

- **MultiStar** (Good Lock): mở app y hệt CFlip — `startActivity` thường + `setLaunchDisplayId(1)`;
  khác biệt chỉ là cờ `NEW_TASK|SINGLE_TOP|CLEAR_TOP|NO_ANIMATION`, lệnh phản chiếu
  `setCustomizedCoverDensity(-1)`, và một thiết lập hệ thống app thường không ghi được.
  Cả hai khác biệt thử được đều đã thử trên máy thật (main `8a68283`, rồi `a0d71b4`) và đều không
  tắt được thông báo.
- **Gallery**: thông báo là cửa chặn của chính Gallery cho các công cụ không chạy được trên cover
  (delegate sự kiện 3204 → xin framework hiện toast), quyết định theo việc activity đang ở display 1;
  không cờ mở app nào của launcher được đọc.
- **Photo Editor** (app riêng mà Gallery mở lên): bản public 3.9.09.16 không có cửa chặn riêng nào —
  thông báo là của Gallery.

Kết luận của chuỗi này: thông báo không phụ thuộc launcher; khả năng cao nhất là các lần dùng
ứng dụng tham chiếu/Good Lock đã bấm công cụ khác (thông báo chỉ hiện với công cụ bị chặn).

## 8. Nguồn bằng chứng

- Báo cáo gốc: `~/workspace/widget-lag-analysis/BAO-CAO-WIDGET-LAG.md` (2026-11-20).
- APK đã phân tích: hai thư mục con trong `~/workspace/widget-lag-analysis/` (base APK + config splits
  + `manifest.json` từng app).
- Kết quả REA thô: `~/workspace/widget-lag-analysis/results/` — 10 file JSON
  (`rea-inspect-summary`, `rea-classes`, `rea-methods1`, `rea-search-widget`, `rea-search-widget2`,
  `rea-cp1`, `rea-t5a-1`, `rea-t5a-2`, `rea-g4c`, `rea-g4c2`).
- Evidence ID của đợt REA (inspect/search từng class/method) nằm ở mục 1 của báo cáo gốc.
- Báo cáo các đợt liên quan: `~/workspace/multistar-analysis/FINDINGS.md`,
  `~/workspace/gallery-analysis/FINDINGS.md`,
  `~/workspace/gallery-analysis/EDITOR-DIRECT-LAUNCH-FINDINGS.md`,
  `~/workspace/photo-editor-analysis/FINDINGS.md`,
  `~/workspace/systemui-analysis/FINDINGS.md` (panel thông báo cover — đã đóng 2026-11-21).
