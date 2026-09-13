package com.truong.quanlykythi.config;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final NguoiDungRepository nguoiDungRepository;
    private final CustomAuthenticationSuccessHandler successHandler;
    private final CustomAuthenticationFailureHandler failureHandler;
    private final CustomLogoutSuccessHandler logoutSuccessHandler;

    public SecurityConfig(NguoiDungRepository nguoiDungRepository,
                           CustomAuthenticationSuccessHandler successHandler,
                           CustomAuthenticationFailureHandler failureHandler,
                           CustomLogoutSuccessHandler logoutSuccessHandler) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.successHandler = successHandler;
        this.failureHandler = failureHandler;
        this.logoutSuccessHandler = logoutSuccessHandler;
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
                .requestMatchers("/api/test-db").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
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
            );
            
        return http.build();
    }
}