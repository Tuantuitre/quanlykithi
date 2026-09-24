#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Sinh sql/06_du_lieu_mau_5_nam.sql — DỮ LIỆU MẪU cho chức năng "Tổng quan 5 năm".

- Xác định (deterministic): random.seed cố định -> chạy lại luôn ra đúng cùng 1 file SQL.
- Chỉ THÊM dữ liệu lịch sử cho các năm học 2021-2022 .. 2025-2026. KHÔNG đụng năm 2026-2027
  và không sửa/xoá bất kỳ dòng nào đã có (kỳ thi id=1,3,4 giữ nguyên; kỳ thi id=5 "Thi hè
  2025-2026" đang rỗng nên được lấp thêm môn/ca/thí sinh).
- Đánh dấu để xoá sạch: ky_thi.mo_ta bắt đầu bằng '[DEMO-5NAM]' và các khoá chính nằm trong
  dải riêng (xem ID_* bên dưới) -> sql/06_xoa_du_lieu_mau_5_nam.sql xoá đúng phần này.
- Danh mục (khoa/lớp/phòng/giảng viên/môn) được tra theo MÃ nghiệp vụ bằng biến SQL nên chạy
  được trên DB có id danh mục khác; thiếu danh mục -> script dừng ngay, không nạp dở.

Chạy:  python3 tools/gen_seed_5_nam.py > sql/06_du_lieu_mau_5_nam.sql
"""
import random
import sys
import datetime as dt

random.seed(2026)

MARK = "[DEMO-5NAM]"

# Dải khoá chính riêng cho dữ liệu mẫu (để script xoá nhận diện chính xác)
ID_KY_THI = 101      # ky_thi mới: 101..
ID_KTMT = 1001       # ky_thi_mon_thi: 1001..1999
ID_CA = 2001         # ca_thi: 2001..
ID_CTPT = 3001       # ca_thi_phong_thi
ID_PC = 4001         # phan_cong_coi_thi
ID_TS = 10001        # thi_sinh

# ----------------------------------------------------------------------------
# Danh mục (đọc từ CSDL hiện tại của người dùng: hihihi.sql sau khi chuẩn hoá 3NF)
# ----------------------------------------------------------------------------
KHOA = ["CNTT", "DTVT", "KTE", "NN"]
KHOA_W = {"CNTT": 0.40, "DTVT": 0.20, "KTE": 0.25, "NN": 0.15}
LOP = {"CNTT": ["CNTT01", "CNTT02", "CNTT03"], "DTVT": ["DTVT01", "DTVT02"],
       "KTE": ["KTE01", "KTE02"], "NN": ["NN01", "NN02"]}
PHONG = [("A101", 60), ("A102", 50), ("A103", 25), ("B201", 35), ("B202", 35), ("B203", 30),
         ("C301", 40), ("C302", 40), ("P.101-A2", 40), ("P.102-A2", 45), ("P.201-A2", 60)]
MON = {  # ma_mon: thoi_luong_phut
    "CSDL": 90, "LTJ": 90, "GT": 120, "KTVM": 90, "MMT": 90, "INT3110": 90, "INT3220": 120}
GV = [("GV001", "CSDL"), ("GV002", "LTJ"), ("GV003", "GT"), ("GV004", "KTVM"), ("GV005", "MMT"),
      ("GV006", "CSDL"), ("GV007", "LTJ"), ("GV008", "GT"), ("GV009", "KTVM"), ("GV010", "MMT"),
      ("GV011", "CSDL"), ("GV012", "LTJ"), ("GV013", "GT"), ("GV014", "KTVM"), ("GV015", "MMT")]
# Khoá học cần có (tên -> năm bắt đầu). K18/K19 đã có sẵn; các khoá còn lại thêm nếu thiếu.
KHOA_HOC = {"K15": 2018, "K16": 2019, "K17": 2020, "K18": 2021, "K19": 2022, "K20": 2023, "K21": 2024, "K22": 2025}
# Quy mô mỗi khoá học (tổng số sinh viên) — tăng dần theo khoá => quy mô thi tăng ~8-10%/năm
KHOA_HOC_SIZE = {"K15": 30, "K16": 34, "K17": 38, "K18": 42, "K19": 46, "K20": 50, "K21": 54, "K22": 58}

# 50 sinh viên đang có (ma_sv, ho_ten, ngay_sinh, khoa, khoa_hoc, lop) — giữ nguyên tên để nhất quán
def load_existing():
    rows = []
    with open("tools/existing_students.tsv", encoding="utf-8") as f:
        for line in f:
            p = line.rstrip("\n").split("\t")
            if len(p) == 6:
                rows.append(tuple(p))
    return rows

HO = ["Nguyễn", "Trần", "Lê", "Phạm", "Hoàng", "Huỳnh", "Phan", "Vũ", "Võ", "Đặng", "Bùi", "Đỗ",
      "Hồ", "Ngô", "Dương", "Lý", "Đinh", "Trương", "Mai", "Đoàn"]
DEM_NAM = ["Văn", "Hữu", "Đức", "Minh", "Quốc", "Công", "Thanh", "Anh", "Xuân", "Tiến"]
DEM_NU = ["Thị", "Ngọc", "Thu", "Thùy", "Bảo", "Kim", "Mỹ", "Hồng"]
TEN_NAM = ["An", "Bình", "Cường", "Dũng", "Đạt", "Hải", "Hiếu", "Hùng", "Khang", "Khánh", "Long", "Nam",
           "Phúc", "Quân", "Sơn", "Thắng", "Tuấn", "Việt", "Bảo", "Kiên", "Lộc", "Nghĩa", "Trung", "Vinh"]
TEN_NU = ["Anh", "Chi", "Dung", "Giang", "Hà", "Hương", "Lan", "Linh", "Mai", "My", "Nga", "Nhi",
          "Phương", "Quỳnh", "Thảo", "Trang", "Vy", "Yến", "Loan", "Ngọc", "Trâm", "Uyên"]

LY_DO_CAM = ["Nghỉ quá số buổi học cho phép", "Chưa hoàn thành nghĩa vụ học phí",
             "Không đủ điều kiện dự thi theo quy chế", "Vi phạm quy chế thi ở kỳ trước"]
LY_DO_THAT_BAI = ["Vắng mặt không có lý do", "Bận đột xuất, đã bố trí người thay"]


def q(s):
    return "'" + str(s).replace("\\", "\\\\").replace("'", "''") + "'"


def san(s):
    return "".join(c if c.isalnum() else "_" for c in s)


def weekdays(d0, d1):
    out, d = [], d0
    while d <= d1:
        if d.weekday() < 5:
            out.append(d)
        d += dt.timedelta(days=1)
    return out


def pick_rooms(n):
    """Chọn phòng cho 1 ca có n thí sinh: ưu tiên phòng vừa khít, không vượt sức chứa."""
    r = 2 if (n > 60 or (n >= 28 and random.random() < 0.4)) else 1
    while True:
        need = -(-n // r)
        cands = sorted([p for p in PHONG if p[1] >= need], key=lambda p: (p[1], random.random()))
        if len(cands) >= r:
            return random.sample(cands[:max(r + 3, 4)], r)
        r += 1


# ----------------------------------------------------------------------------
# 1. Sinh viên theo khoá học
# ----------------------------------------------------------------------------
existing = load_existing()
students = {k: [] for k in KHOA_HOC}   # khoa_hoc -> list[dict]
for ma, ten, ns, khoa, kh, lop in existing:
    students[kh].append(dict(ma=ma, ten=ten, ns=ns, khoa=khoa, kh=kh, lop=lop))

next_no = 1001
for kh, size in KHOA_HOC_SIZE.items():
    need = size - len(students[kh])
    for _ in range(max(0, need)):
        khoa = random.choices(KHOA, weights=[KHOA_W[k] for k in KHOA])[0]
        nu = random.random() < 0.48
        ten = "%s %s %s" % (random.choice(HO), random.choice(DEM_NU if nu else DEM_NAM),
                            random.choice(TEN_NU if nu else TEN_NAM))
        y = KHOA_HOC[kh] - 18 + random.choice([0, 0, 1])
        ns = dt.date(y, random.randint(1, 12), random.randint(1, 28)).isoformat()
        students[kh].append(dict(ma="SV%04d" % next_no, ten=ten, ns=ns, khoa=khoa, kh=kh,
                                 lop=random.choice(LOP[khoa])))
        next_no += 1

# ----------------------------------------------------------------------------
# 2. Lịch kỳ thi
# ----------------------------------------------------------------------------
# (hoc_ky, loai, dot, (thang, ngay_bd), (thang, ngay_kt), nam_offset, so_mon, ti_le_thi, ten)
KY_SPEC = [
    ("HOC_KY_1", "GIUA_KY", "DOT_1", (10, 13), (10, 24), 0, 3, 0.25, "Thi giữa kỳ HK1"),
    ("HOC_KY_1", "CUOI_KY", "DOT_1", (12, 15), (12, 28), 0, 5, 0.40, "Thi cuối kỳ HK1"),
    ("HOC_KY_2", "GIUA_KY", "DOT_1", (3, 10), (3, 21), 1, 3, 0.25, "Thi giữa kỳ HK2"),
    ("HOC_KY_2", "CUOI_KY", "DOT_1", (5, 12), (5, 24), 1, 5, 0.40, "Thi cuối kỳ HK2"),
    ("HOC_KY_HE", "CUOI_KY", "DOT_HE", (7, 1), (7, 15), 1, 3, 0.10, "Thi hè"),
]
NAM_HOC_LIST = [2021, 2022, 2023, 2024, 2025]
# Hệ số điều chỉnh quy mô theo năm học (để xu hướng tổng thể tăng ~8-10%/năm, có 1 điểm trũng
# nhẹ ở 2023-2024 do có 1 kỳ bị huỷ; 2025-2026 bù cho việc kỳ HK1 cuối kỳ (id=1) có sẵn khá nhỏ)
NAM_FACTOR = {2021: 1.0, 2022: 1.0, 2023: 1.12, 2024: 1.0, 2025: 1.30}

kys = []        # danh sách kỳ thi cần sinh
for y in NAM_HOC_LIST:
    nh = "%d-%d" % (y, y + 1)
    for hk, loai, dot, bd, kt, off, nmon, ratio, ten in KY_SPEC:
        d0 = dt.date(y + off, bd[0], bd[1])
        d1 = dt.date(y + off, kt[0], kt[1])
        spec = dict(nam=y, nam_hoc=nh, hoc_ky=hk, loai=loai, dot=dot, d0=d0, d1=d1,
                    nmon=nmon, ratio=ratio, ten="%s %s" % (ten, nh), huy=False, existing_id=None)
        # Kỳ thi đã có sẵn trong CSDL: HK1 cuối kỳ 2025-2026 (id=1) -> bỏ qua hoàn toàn
        if y == 2025 and hk == "HOC_KY_1" and loai == "CUOI_KY":
            continue
        # Kỳ thi hè 2025-2026 đã có (id=5, đang rỗng) -> chỉ lấp môn/ca/thí sinh
        if y == 2025 and hk == "HOC_KY_HE":
            spec["existing_id"] = 5
        # 1 kỳ bị huỷ để minh hoạ quy tắc loại kỳ DA_HUY khỏi số liệu
        if y == 2023 and hk == "HOC_KY_2" and loai == "GIUA_KY":
            spec["huy"] = True
        kys.append(spec)

# ----------------------------------------------------------------------------
# 3. Sinh dữ liệu
# ----------------------------------------------------------------------------
ky_rows, ktmt_rows, ca_rows, ctpt_rows, pc_rows, ts_rows = [], [], [], [], [], []
gv_weight = {ma: random.uniform(0.6, 1.6) for ma, _ in GV}
mon_list = list(MON)

ky_id = ID_KY_THI
ktmt_id, ca_id, ctpt_id, pc_id, ts_id = ID_KTMT, ID_CA, ID_CTPT, ID_PC, ID_TS

for ky in kys:
    if ky["existing_id"]:
        this_ky_id = ky["existing_id"]
    else:
        this_ky_id = ky_id
        ky_id += 1
        created = (ky["d0"] - dt.timedelta(days=45)).strftime("%Y-%m-%d 08:30:00")
        ky_rows.append((this_ky_id, ky["ten"] + (" (đã huỷ)" if ky["huy"] else ""),
                        ky["d0"], ky["d1"], "DA_HUY" if ky["huy"] else "DA_KET_THUC",
                        "%s %s — dữ liệu mẫu lịch sử" % (MARK, ky["ten"]),
                        created, ky["d1"].strftime("%Y-%m-%d 17:00:00"),
                        "Điều chỉnh kế hoạch đào tạo, gộp nội dung vào kỳ thi cuối kỳ" if ky["huy"] else None,
                        ky["dot"], ky["hoc_ky"], ky["loai"], ky["nam_hoc"]))
    if ky["huy"]:
        continue

    # Sinh viên đủ điều kiện trong năm học này: 4 khoá học đang theo học
    active = [kh for kh, ns in KHOA_HOC.items() if ns <= ky["nam"] <= ns + 3]
    eligible = [s for kh in active for s in students[kh]]

    days = weekdays(ky["d0"], ky["d1"])
    nmon = ky["nmon"]
    step = max(1, len(days) // nmon)
    chosen_days = [days[min(i * step, len(days) - 1)] for i in range(nmon)]
    mons = random.sample(mon_list, nmon)

    for mon, ngay in zip(mons, chosen_days):
        k = int(round(len(eligible) * ky["ratio"] * NAM_FACTOR[ky["nam"]] * random.uniform(0.92, 1.08)))
        k = max(12, min(k, len(eligible)))
        takers = random.sample(eligible, k)
        n_ca = 2 if k > 45 else 1
        created = (ngay - dt.timedelta(days=14)).strftime("%Y-%m-%d 09:00:00")
        ktmt_rows.append((ktmt_id, this_ky_id, mon, ngay.isoformat(), created))
        cur_ktmt = ktmt_id
        ktmt_id += 1

        chunks = [takers[i::n_ca] for i in range(n_ca)]
        for ci, chunk in enumerate(chunks):
            start_h = (7, 30) if ci == 0 else (13, 30)
            st = dt.datetime.combine(ngay, dt.time(*start_h))
            en = st + dt.timedelta(minutes=MON[mon])
            ghi_chu = "Ca thi hè (thi lại)" if ky["hoc_ky"] == "HOC_KY_HE" else "Ca thi chính thức"
            ca_rows.append((ca_id, cur_ktmt, st.strftime("%H:%M:%S"), en.strftime("%H:%M:%S"), ghi_chu,
                            created, created, "HOAN_THANH"))
            cur_ca = ca_id
            ca_id += 1

            # chọn phòng: 1 phòng nếu vừa, chia 2 phòng khi đông (hoặc ngẫu nhiên khi >= 28 người)
            n = len(chunk)
            rooms = pick_rooms(n)
            assert sum(c for _, c in rooms) >= n, "không đủ sức chứa cho %d thí sinh" % n
            for name, _cap in rooms:
                ctpt_rows.append((ctpt_id, cur_ca, name, created))
                ctpt_id += 1

            # chia thí sinh vào phòng, không vượt sức chứa
            remaining, idx = n, 0
            used_gv = set()
            for ri, (name, cap) in enumerate(rooms):
                left_rooms = len(rooms) - ri
                cnt = min(cap, -(-remaining // left_rooms))
                room_students = chunk[idx: idx + cnt]
                idx += cnt
                remaining -= cnt
                assert cnt <= cap
                for stt, s in enumerate(room_students, start=1):
                    cam = random.random() < 0.02
                    ts_rows.append((ts_id, s["ma"], s["ten"], s["ns"], s["lop"], "%s-%s" % (s["ma"], mon),
                                    stt, cur_ca, name, "CAM_THI" if cam else "BINH_THUONG",
                                    random.choice(LY_DO_CAM) if cam else None, created,
                                    ngay.strftime("%Y-%m-%d 12:00:00"), s["khoa"], s["kh"]))
                    ts_id += 1
                # 2 giám thị / phòng: không dạy chính môn này, không trùng trong cùng ca
                for vai in ("GIAM_THI_1", "GIAM_THI_2"):
                    cand = [g for g, m in GV if m != mon and g not in used_gv]
                    g = random.choices(cand, weights=[gv_weight[c] for c in cand])[0]
                    used_gv.add(g)
                    bad = random.random() < 0.025
                    pc_rows.append((pc_id, g, cur_ca, name, vai, created,
                                    random.choice(LY_DO_THAT_BAI) if bad else None,
                                    "THAT_BAI" if bad else "DA_HOAN_THANH"))
                    pc_id += 1

assert ktmt_id < 2000, "vượt dải khoá chính ky_thi_mon_thi"

# ----------------------------------------------------------------------------
# 4. Xuất SQL
# ----------------------------------------------------------------------------
out = []
w = out.append
w("/*")
w("================================================================================")
w(" 06_du_lieu_mau_5_nam.sql  —  DỮ LIỆU MẪU cho chức năng \"Tổng quan hệ thống 5 năm\"")
w(" (SINH TỰ ĐỘNG bởi tools/gen_seed_5_nam.py, random.seed=2026 — đừng sửa tay, hãy sửa")
w("  script sinh rồi chạy lại.)")
w("")
w(" Nội dung: các năm học 2021-2022 .. 2025-2026 (kỳ thi, môn, ca thi, phòng, phân công coi")
w(" thi, thí sinh) + các khoá học K16..K22 còn thiếu. Năm 2026-2027 KHÔNG đụng tới.")
w(" Đây là dữ liệu MÔ PHỎNG lịch sử phục vụ demo/bảo vệ đồ án — không phải dữ liệu thật.")
w(" Nhận diện để xoá: ky_thi.mo_ta bắt đầu bằng '%s'; ky_thi_mon_thi.id 1001..1999;" % MARK)
w(" xoá sạch bằng sql/06_xoa_du_lieu_mau_5_nam.sql.")
w("")
w(" Yêu cầu: đã chạy 03_chuan_hoa_3nf.sql + 05_drop_cot_chuoi_cu.sql (schema 3NF).")
w(" Chạy lại nhiều lần an toàn (ON DUPLICATE KEY UPDATE id=id: không nhân đôi).")
w("================================================================================")
w("*/")
w("")
w("SET NAMES utf8mb4;")
w("USE `quanlykythi`;")
w("")
w("-- ---------------------------------------------------------------------------")
w("-- 0. Khoá học còn thiếu (K15, K16, K17, K20, K21, K22) — bỏ qua nếu đã có (UNIQUE ten_khoa_hoc)")
w("-- ---------------------------------------------------------------------------")
w("INSERT INTO `khoa_hoc`(`created_at`,`nam_bat_dau`,`ten_khoa_hoc`) VALUES")
missing = [k for k in KHOA_HOC if k not in ("K18", "K19")]  # K18/K19 đã có sẵn
w(",\n".join("(NOW(),%d,%s)" % (KHOA_HOC[k], q(k)) for k in missing))
w("ON DUPLICATE KEY UPDATE `ten_khoa_hoc` = `ten_khoa_hoc`;")
w("")
w("-- ---------------------------------------------------------------------------")
w("-- 1. Tra danh mục theo MÃ nghiệp vụ (không phụ thuộc id)")
w("-- ---------------------------------------------------------------------------")
for k in KHOA:
    w("SET @khoa_%s = (SELECT id FROM khoa WHERE ma_khoa = %s);" % (k, q(k)))
for k in KHOA:
    for l in LOP[k]:
        w("SET @lop_%s = (SELECT id FROM lop WHERE ten_lop = %s AND khoa_id = @khoa_%s);" % (l, q(l), k))
for kh in KHOA_HOC:
    w("SET @kh_%s = (SELECT id FROM khoa_hoc WHERE ten_khoa_hoc = %s);" % (kh, q(kh)))
for name, _ in PHONG:
    w("SET @ph_%s = (SELECT id FROM phong_thi WHERE ten_phong = %s);" % (san(name), q(name)))
for m in MON:
    w("SET @mon_%s = (SELECT id FROM mon_thi WHERE ma_mon = %s);" % (san(m), q(m)))
for g, _ in GV:
    w("SET @gv_%s = (SELECT id FROM giang_vien WHERE ma_gv = %s);" % (g, q(g)))
w("")
all_vars = (["@khoa_%s" % k for k in KHOA] + ["@lop_%s" % l for k in KHOA for l in LOP[k]]
            + ["@kh_%s" % kh for kh in KHOA_HOC] + ["@ph_%s" % san(n) for n, _ in PHONG]
            + ["@mon_%s" % san(m) for m in MON] + ["@gv_%s" % g for g, _ in GV])
w("-- Chốt chặn: thiếu danh mục / dải id đã bị chiếm / kỳ thi hè id=5 không còn rỗng -> lỗi CHECK ngay tại đây, chưa nạp dòng nào")
w("CREATE TEMPORARY TABLE `_chan_danh_muc` (`x` INT NOT NULL, CHECK (`x` = 1));")
guards = ["%s IS NULL" % v for v in all_vars] + [
    # kỳ thi hè 2025-2026 (id=5) phải tồn tại và còn RỖNG (chưa có môn thi nào ngoài dữ liệu mẫu)
    "NOT EXISTS (SELECT 1 FROM ky_thi WHERE id = 5 AND nam_hoc = '2025-2026' AND hoc_ky = 'HOC_KY_HE')",
    "EXISTS (SELECT 1 FROM ky_thi_mon_thi WHERE ky_thi_id = 5 AND id NOT BETWEEN %d AND 1999)" % ID_KTMT,
    # dải khoá chính dành riêng cho dữ liệu mẫu phải chưa bị dữ liệu thật chiếm
    "EXISTS (SELECT 1 FROM ky_thi WHERE id >= %d AND mo_ta NOT LIKE '%s%%')" % (ID_KY_THI, MARK),
    "EXISTS (SELECT 1 FROM ky_thi_mon_thi WHERE id BETWEEN %d AND 1999 AND ky_thi_id NOT IN "
    "(SELECT id FROM ky_thi WHERE mo_ta LIKE '%s%%' OR id = 5))" % (ID_KTMT, MARK),
    "EXISTS (SELECT 1 FROM ca_thi WHERE id >= %d AND ky_thi_mon_thi_id NOT BETWEEN %d AND 1999)" % (ID_CA, ID_KTMT),
    "EXISTS (SELECT 1 FROM ca_thi_phong_thi WHERE id >= %d AND ca_thi_id < %d)" % (ID_CTPT, ID_CA),
    "EXISTS (SELECT 1 FROM phan_cong_coi_thi WHERE id >= %d AND ca_thi_id < %d)" % (ID_PC, ID_CA),
    "EXISTS (SELECT 1 FROM thi_sinh WHERE id >= %d AND ca_thi_id < %d)" % (ID_TS, ID_CA),
]
w("INSERT INTO `_chan_danh_muc` VALUES (IF(%s, NULL, 1));" % "\n   OR ".join(guards))
w("DROP TEMPORARY TABLE `_chan_danh_muc`;")
w("")
w("START TRANSACTION;")
w("")

if ky_rows:
    w("-- 2. ky_thi (mới)")
    w("INSERT INTO `ky_thi`(`id`,`ten_ky_thi`,`ngay_bat_dau`,`ngay_ket_thuc`,`trang_thai`,`mo_ta`,`created_at`,"
      "`updated_at`,`ly_do_huy`,`dot`,`hoc_ky`,`loai_ky_thi`,`nam_hoc`) VALUES")
    w(",\n".join("(%d,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s)" % (
        r[0], q(r[1]), q(r[2]), q(r[3]), q(r[4]), q(r[5]), q(r[6]), q(r[7]),
        "NULL" if r[8] is None else q(r[8]), q(r[9]), q(r[10]), q(r[11]), q(r[12])) for r in ky_rows))
    w("ON DUPLICATE KEY UPDATE `id` = `id`;")
    w("")


def batch(header, rows, fmt, size=250):
    for i in range(0, len(rows), size):
        w(header)
        w(",\n".join(fmt(r) for r in rows[i:i + size]))
        w("ON DUPLICATE KEY UPDATE `id` = `id`;")
        w("")


w("-- 3. ky_thi_mon_thi (%d dòng)" % len(ktmt_rows))
batch("INSERT INTO `ky_thi_mon_thi`(`id`,`ky_thi_id`,`mon_thi_id`,`ngay_thi`,`created_at`) VALUES", ktmt_rows,
      lambda r: "(%d,%d,@mon_%s,%s,%s)" % (r[0], r[1], san(r[2]), q(r[3]), q(r[4])))

w("-- 4. ca_thi (%d dòng)" % len(ca_rows))
batch("INSERT INTO `ca_thi`(`id`,`ky_thi_mon_thi_id`,`gio_bat_dau`,`gio_ket_thuc`,`ghi_chu`,`created_at`,"
      "`updated_at`,`trang_thai`) VALUES", ca_rows,
      lambda r: "(%d,%d,%s,%s,%s,%s,%s,%s)" % (r[0], r[1], q(r[2]), q(r[3]), q(r[4]), q(r[5]), q(r[6]), q(r[7])))

w("-- 5. ca_thi_phong_thi (%d dòng)" % len(ctpt_rows))
batch("INSERT INTO `ca_thi_phong_thi`(`id`,`ca_thi_id`,`phong_thi_id`,`created_at`) VALUES", ctpt_rows,
      lambda r: "(%d,%d,@ph_%s,%s)" % (r[0], r[1], san(r[2]), q(r[3])))

w("-- 6. phan_cong_coi_thi (%d dòng)" % len(pc_rows))
batch("INSERT INTO `phan_cong_coi_thi`(`id`,`giang_vien_id`,`ca_thi_id`,`phong_thi_id`,`vai_tro`,`created_at`,"
      "`ly_do`,`trang_thai`) VALUES", pc_rows,
      lambda r: "(%d,@gv_%s,%d,@ph_%s,%s,%s,%s,%s)" % (
          r[0], r[1], r[2], san(r[3]), q(r[4]), q(r[5]), "NULL" if r[6] is None else q(r[6]), q(r[7])))

w("-- 7. thi_sinh (%d dòng)" % len(ts_rows))
batch("INSERT INTO `thi_sinh`(`id`,`ma_sv`,`ho_ten`,`ngay_sinh`,`lop_id`,`sbd`,`so_thu_tu_phong`,`ca_thi_id`,"
      "`phong_thi_id`,`trang_thai`,`ly_do_cam_thi`,`created_at`,`updated_at`,`khoa_id`,`khoa_hoc_id`) VALUES",
      ts_rows,
      lambda r: "(%d,%s,%s,%s,@lop_%s,%s,%d,%d,@ph_%s,%s,%s,%s,%s,@khoa_%s,@kh_%s)" % (
          r[0], q(r[1]), q(r[2]), q(r[3]), r[4], q(r[5]), r[6], r[7], san(r[8]), q(r[9]),
          "NULL" if r[10] is None else q(r[10]), q(r[11]), q(r[12]), r[13], r[14]))

w("COMMIT;")
w("")
w("-- Kiểm chứng nhanh sau khi nạp (kỳ thi / ca thi / lượt thí sinh theo năm học)")
w("-- SELECT k.nam_hoc, COUNT(DISTINCT k.id) ky_thi, COUNT(DISTINCT ct.id) ca_thi, COUNT(ts.id) luot_ts")
w("-- FROM ky_thi k LEFT JOIN ky_thi_mon_thi km ON km.ky_thi_id = k.id")
w("--   LEFT JOIN ca_thi ct ON ct.ky_thi_mon_thi_id = km.id LEFT JOIN thi_sinh ts ON ts.ca_thi_id = ct.id")
w("-- GROUP BY k.nam_hoc ORDER BY k.nam_hoc;")

sys.stdout.write("\n".join(out) + "\n")
sys.stderr.write("ky_thi=%d ktmt=%d ca=%d ctpt=%d pc=%d ts=%d\n" % (
    len(ky_rows), len(ktmt_rows), len(ca_rows), len(ctpt_rows), len(pc_rows), len(ts_rows)))
