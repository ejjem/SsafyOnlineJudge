package com.security.config;

import com.security.jwt.AccessTokenProvider;
import com.security.jwt.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final AccessTokenProvider accessTokenProvider;
    private final SecurityErrorHandlers securityErrorHandlers; // 아래 4번에서 추가

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtAuthFilter jwtAuthFilter = new JwtAuthFilter(accessTokenProvider);

        http
                // REST API면 보통 비활성화 (쿠키 세션 기반이 아니라서)
                .csrf(csrf -> csrf.disable())

                // 세션 안 씀(JWT stateless)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 예외(401/403) 응답을 JSON으로 통일하기 위한 핸들러
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(securityErrorHandlers)
                        .accessDeniedHandler(securityErrorHandlers)
                )

                // 권한 규칙
                .authorizeHttpRequests(auth -> auth
                        // 인증 없이 허용
                        .requestMatchers("/auth/login", "/auth/refresh", "/user/check-email", "/user/signup").permitAll()

                        // (선택) 문제 크롤링을 로그인 없이도 허용할지 결정
                        // .requestMatchers(HttpMethod.GET, "/problem/crawl/**").permitAll()

                        // 나머지는 로그인 필요
                        .anyRequest().authenticated()
                )

                // 폼 로그인/기본 로그인 화면 끄기
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable());

        // 필터 체인에 JWT 필터 삽입
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}