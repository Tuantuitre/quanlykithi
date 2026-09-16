package com.truong.quanlykythi.config;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.time.LocalDateTime;
import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final NguoiDungRepository nguoiDungRepository;
    private final CustomAuthenticationSuccessHandler successHandler;
    private final CustomAuthenticationFailureHandler failureHandler;
    private final CustomLogoutSuccessHandler logoutSuccessHandler;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final Environment environment;

    public SecurityConfig(NguoiDungRepository nguoiDungRepository,
                           CustomAuthenticationSuccessHandler successHandler,
                           CustomAuthenticationFailureHandler failureHandler,
                           CustomLogoutSuccessHandler logoutSuccessHandler,
                           CustomAccessDeniedHandler accessDeniedHandler,
                           Environment environment) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.successHandler = successHandler;
        this.failureHandler = failureHandler;
        this.logoutSuccessHandler = logoutSuccessHandler;
        this.accessDeniedHandler = accessDeniedHandler;
        this.environment = environment;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return email -> {
            NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Tài khoản không tồn tại: " + email));

            if (!nguoiDung.isKichHoat()) {
                throw new UsernameNotFoundException("Tài khoản đã bị khóa!");
            }

            // Khoá tài khoản tạm thời sau nhiều lần đăng nhập sai liên tiếp (chống dò
            // mật khẩu tự động / brute-force). Xem CustomAuthenticationFailureHandler
            // và CustomAuthenticationSuccessHandler để biết nơi tăng/đặt lại bộ đếm.
            if (nguoiDung.getKhoaDenThoiDiem() != null && nguoiDung.getKhoaDenThoiDiem().isAfter(LocalDateTime.now())) {
                throw new LockedException("Tài khoản tạm thời bị khoá do đăng nhập sai nhiều lần. Vui lòng thử lại sau.");
            }

            return User.builder()
                    .username(nguoiDung.getEmail())
                    .password(nguoiDung.getMatKhau())
                    .roles(nguoiDung.getVaiTro().name())
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                // Không còn "/api/test-db" permitAll: endpoint này không tồn tại trong bất
                // kỳ controller nào trong project - một rule permitAll thừa là một bề mặt
                // tấn công không cần thiết (nếu sau này ai đó lỡ tạo lại endpoint đó sẽ vô
                // tình public nó ra ngoài mà không hay biết).
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/quan-ly/**").hasRole("QUAN_LY")
                .requestMatchers("/giang-vien/**").hasRole("GIANG_VIEN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("matKhau")
                .successHandler(successHandler)
                .failureHandler(failureHandler)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessHandler(logoutSuccessHandler)
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                // Ghi nhật ký + trả 403 chuẩn khi một tài khoản đã đăng nhập cố truy cập
                // khu vực không thuộc quyền (thay vì chỉ dựa vào auto-resolve mặc định).
                .accessDeniedHandler(accessDeniedHandler)
            )
            .sessionManagement(session -> session
                // Chống session fixation: cấp session mới khi đăng nhập thành công.
                .sessionFixation(sf -> sf.migrateSession())
                // Giới hạn 1 phiên đăng nhập đồng thời cho mỗi tài khoản; phiên cũ bị
                // vô hiệu khi đăng nhập ở nơi khác, thay vì chặn lần đăng nhập mới.
                .maximumSessions(1).maxSessionsPreventsLogin(false)
            )
            .headers(headers -> headers
                // Chặn nhúng trang vào <iframe> từ site khác (chống clickjacking).
                .frameOptions(frame -> frame.deny())
                // CSP: mặc định chỉ cho phép tài nguyên từ chính domain, CỘNG THÊM các
                // domain CDN mà giao diện đang thực sự dùng (đã rà lại toàn bộ templates/**):
                //  - cdn.tailwindcss.com: nạp toàn bộ Tailwind CSS qua <script> — nếu
                //    chặn, trang mất hết style (đúng lỗi đã gặp: giao diện về dạng HTML thô).
                //  - fonts.googleapis.com / fonts.gstatic.com: font "Be Vietnam Pro" và
                //    icon "Material Symbols Outlined" — nếu chặn, icon hiện thành chữ thô
                //    (account_balance, dashboard...) thay vì hình icon.
                //  - cdn.jsdelivr.net: thư viện Chart.js (biểu đồ ở dashboard, thống kê kỳ thi).
                //  - cdnjs.cloudflare.com: html2pdf.js + xlsx.js (xuất PDF/Excel ở lịch thi tổng thể).
                // Nếu sau này thêm CDN khác, liệt kê rõ domain đó ra thay vì mở toang '*'.
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'self'; " +
                    "script-src 'self' 'unsafe-inline' https://cdn.tailwindcss.com https://cdn.jsdelivr.net https://cdnjs.cloudflare.com; " +
                    "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; " +
                    "img-src 'self' data:; " +
                    "font-src 'self' data: https://fonts.gstatic.com; " +
                    "connect-src 'self'; " +
                    "object-src 'none'; " +
                    "base-uri 'self'"
                ))
            );

        // Chỉ ép buộc kênh HTTPS khi ứng dụng thực sự đang chạy với SSL bật (profile
        // "https", xem application.yml). Khi chạy ở profile mặc định (HTTP thuần, cổng
        // 8081, dùng cho môi trường dev/nộp bài không có TLS termination phía trước),
        // requiresSecure() sẽ chặn TOÀN BỘ request nên không được bật vô điều kiện.
        if (Arrays.asList(environment.getActiveProfiles()).contains("https")) {
            http.requiresChannel(channel -> channel.anyRequest().requiresSecure());
        }

        return http.build();
    }
}
