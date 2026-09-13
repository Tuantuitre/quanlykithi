package com.truong.quanlykythi.config;

import org.apache.catalina.connector.Connector;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Kỹ thuật chuẩn của Spring Boot khi cần "vừa nghe HTTP vừa ép chuyển hướng HTTPS" trên
 * cùng một ứng dụng: embedded Tomcat mặc định chỉ mở 1 cổng (cổng cấu hình ở
 * server.ssl.enabled=true, tức 8443 — xem application.yml, profile "https"), nên ở đây
 * ta chủ động thêm một "additional connector" thuần HTTP lắng nghe ở cổng 8080; mọi
 * request tới cổng này được Tomcat tự động redirect sang HTTPS nhờ thuộc tính
 * redirectPort trỏ về cổng HTTPS chính.
 *
 * CHỈ kích hoạt khi chạy với profile "https" (java -jar app.jar --spring.profiles.active=https).
 * Ở profile mặc định (HTTP thuần, cổng 8081, dùng cho dev/nộp bài không có TLS) bean này
 * không được tạo, tránh xung đột cổng hoặc hành vi bất ngờ.
 *
 * Lưu ý: đây là cách làm phục vụ DEMO/BÀI TẬP. Trong triển khai production thực tế, việc
 * chấm dứt TLS (TLS termination) thường do Nginx/Apache/Load Balancer đảm nhiệm phía
 * trước, Spring Boot chạy HTTP nội bộ phía sau — không dùng additional connector kiểu này.
 */
@Configuration
@Profile("https")
public class HttpsRedirectConfig {

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> httpToHttpsRedirectCustomizer() {
        return factory -> {
            Connector httpConnector = new Connector("org.apache.coyote.http11.Http11NioProtocol");
            httpConnector.setScheme("http");
            httpConnector.setPort(8080);
            httpConnector.setSecure(false);
            httpConnector.setRedirectPort(8443);
            factory.addAdditionalTomcatConnectors(httpConnector);
        };
    }
}
