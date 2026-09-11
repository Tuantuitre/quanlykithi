package com.truong.quanlykythi.scheduler;

import com.truong.quanlykythi.service.CaThiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Đảm bảo trạng thái ca thi lưu trong CSDL không bao giờ "đối lập" với thực tế:
 * cứ định kỳ quét toàn bộ ca thi chưa HOAN_THANH, ca nào đã qua giờ kết thúc thì
 * ép ghi HOAN_THANH xuống CSDL. Đây là lớp bảo vệ chạy nền — màn hình quản lý
 * ca thi/thí sinh cũng chủ động gọi CaThiService.dongCacCaThiDaKetThuc() mỗi khi
 * tải trang để không phải chờ tới chu kỳ chạy tiếp theo mới thấy đúng.
 */
@Component
public class CaThiTrangThaiScheduler {

    private static final Logger log = LoggerFactory.getLogger(CaThiTrangThaiScheduler.class);

    private final CaThiService caThiService;

    public CaThiTrangThaiScheduler(CaThiService caThiService) {
        this.caThiService = caThiService;
    }

    // Chạy mỗi 5 phút, và 30 giây sau khi ứng dụng khởi động.
    @Scheduled(initialDelay = 30_000, fixedRate = 5 * 60 * 1000)
    public void dongCacCaThiDaKetThuc() {
        int soLuong = caThiService.dongCacCaThiDaKetThuc();
        if (soLuong > 0) {
            log.info("Đã tự động ép đóng (HOAN_THANH) {} ca thi đã trôi qua thời gian.", soLuong);
        }
    }
}
