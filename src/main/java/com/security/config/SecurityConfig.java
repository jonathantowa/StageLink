package com.security.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.h2console.autoconfigure.H2ConsoleProperties;
import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

// Spring Security 인증, 인가, 비밀번호 암호화 및 세션 관련 보안 설정을 담당한다.
@Configuration
// 콘솔이 비활성화된 환경에서도 PathRequest가 경로 설정을 조회할 수 있게 한다.
@EnableConfigurationProperties(H2ConsoleProperties.class)
public class SecurityConfig {

    // 회원 비밀번호 암호화 및 로그인 시 비밀번호 검증에 사용할 BCryptPasswordEncoder를 등록한다.
    // 사용 기능: MemberService의 회원가입, 비밀번호 변경 및 Spring Security 인증
    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    // H2 및 Oracle 환경의 공통 Spring Security 필터 체인 설정
    // 사용자 역할 및 요청 경로에 따른 접근 권한, 로그인, 로그아웃, CSRF 보호를 설정한다.
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http, Environment environment) throws Exception {

        // H2 개발 환경에서만 H2 콘솔 관련 보안 예외를 적용한다.
        boolean h2Profile = environment.acceptsProfiles(Profiles.of("h2"));

        http
                // ==================================================
                // 1. 요청 경로 및 사용자 권한 설정
                // ==================================================

                .authorizeHttpRequests(auth -> auth

                        // 오류 응답을 처리하기 위한 내부 ERROR 디스패치 허용
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                                // H2 콘솔은 H2 환경의 관리자만 접근할 수 있다.
// Oracle 환경에서는 모든 사용자의 H2 콘솔 접근을 차단한다.
                                .requestMatchers(PathRequest.toH2Console())
                                .access((authentication, context) ->
                                        new org.springframework.security.authorization.AuthorizationDecision(
                                                h2Profile && authentication.get().getAuthorities().stream()
                                                        .anyMatch(authority ->
                                                                authority.getAuthority().equals("ROLE_ADMIN"))
                                        ))

                        // 메인, 로그인, 회원가입 페이지 및 React 정적 리소스 공개
                        .requestMatchers("/", "/login", "/signup", "/react/**").permitAll()

                        // 비회원의 회원가입 요청 허용
                        .requestMatchers(HttpMethod.POST, "/api/members").permitAll()

                        // 비회원도 CSRF 토큰을 조회할 수 있도록 허용
                        .requestMatchers(HttpMethod.GET, "/api/members/csrf").permitAll()

                        // 비회원도 최초 접속 시 로그인 여부를 확인할 수 있도록 세션 조회만 허용한다.
                        // 회원정보 조회(GET /api/members/me)는 기존과 동일하게 로그인이 필요하다.
                        .requestMatchers(HttpMethod.GET, "/api/members/session").permitAll()

                        // 회원가입 시 아이디 및 이메일 중복확인 API 공개
                        .requestMatchers(HttpMethod.GET,
                                "/api/members/check-login-id",
                                "/api/members/check-email").permitAll()

                        // 일반 회원의 탈퇴 가능 여부는 회원 잠금 후 서비스에서 확인한다.
                        .requestMatchers(HttpMethod.DELETE, "/api/members/me").hasRole("USER")
                        .requestMatchers("/organizer/**", "/entry/**", "/api/organizer/**", "/api/entry-validations").hasRole("ORGANIZER")
                        .requestMatchers(HttpMethod.GET, "/uploads/poster/*", "/uploads/banner/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/notices", "/api/faqs", "/api/banners").permitAll()

                        // 관리자 페이지 및 관리자 API는 ADMIN 권한을 가진 사용자만 접근 허용
                        .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")

                        // 공연 목록, 공연 상세 페이지 및 공연 관련 조회 API 공개
                        // 공연장 물리적 좌석 배치, 등급, 가격 및 할인 정책은 기존 공개 범위를 유지한다.
                        .requestMatchers(HttpMethod.GET,
                                "/performances",
                                "/performances/{performanceId}",
                                "/api/performances",
                                "/api/performances/categories",
                                "/api/performances/{performanceId}",
                                "/api/performances/{performanceId}/venue",
                                "/api/performances/{performanceId}/sessions",
                                "/api/performances/{performanceId}/venue/seats",
                                "/api/performances/{performanceId}/grades",
                                "/api/performances/{performanceId}/sessions/{sessionId}/prices",
                                "/api/performances/{performanceId}/discounts").permitAll()

                        // 공식 티켓 양도 목록 및 공개 매물 상세 조회는 비회원도 허용한다.
                        // 지정 양도 매물의 접근 권한은 TransferService에서 추가 검증한다.
                        .requestMatchers(HttpMethod.GET,
                                "/transfer",
                                "/api/transfers",
                                "/api/transfers/{listingId}").permitAll()

                        // CAPTCHA 이미지 발급, 새로고침, 검증 및 상태 조회는 로그인 회원만 허용한다.
                        .requestMatchers("/api/reservations/sessions/{sessionId}/captcha/**").authenticated()

                        // 실시간 판매 좌석 조회는 로그인 회원만 허용한다.
                        // 회차별 CAPTCHA 인증 여부는 ReservationRestController에서 추가로 검증한다.
                        .requestMatchers(HttpMethod.GET,
                                "/api/reservations/sessions/{sessionId}/seats").authenticated()

                        // 좌석 선점은 로그인 및 해당 회차의 CAPTCHA 인증이 필요하다.
                        // CAPTCHA 검증 이후 기존 멱등성 및 비관적 잠금 기반 선점 업무를 수행한다.
                        .requestMatchers(HttpMethod.POST,
                                "/api/reservations/sessions/{sessionId}/hold").authenticated()

                        // 별도로 허용하지 않은 요청은 로그인한 사용자만 접근 가능
                        .anyRequest().authenticated()
                )

                // ==================================================
                // 2. CSRF 보호 설정
                // ==================================================

                // CSRF 보호를 유지하고 H2 콘솔 요청만 검사 대상에서 제외한다.
                // H2 개발 환경에서만 H2 콘솔을 CSRF 검사 대상에서 제외한다.
                .csrf(csrf -> {
                    if (h2Profile) {
                        csrf.ignoringRequestMatchers(PathRequest.toH2Console());
                    }
                })

                // H2 콘솔의 프레임 출력을 위해 동일 출처의 프레임 사용을 허용한다.
                // H2 개발 환경에서만 동일 출처의 프레임 사용을 허용한다.
// Oracle 환경에서는 Spring Security의 기본 프레임 보호 정책을 유지한다.
                .headers(headers -> {
                    if (h2Profile) {
                        headers.frameOptions(frame -> frame.sameOrigin());
                    }
                })

                // ==================================================
                // 3. 로그인 및 세션 인증 설정
                // ==================================================

                // React 로그인 화면 및 Spring Security의 폼 로그인 처리를 연결한다.
                // 로그인 성공 시 HTTP 204, 인증 실패 시 HTTP 401을 반환한다.
                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/api/members/login")
                        .usernameParameter("loginId")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_NO_CONTENT))
                        .failureHandler((request, response, exception) ->
                                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED))
                        .permitAll()
                )

                // ==================================================
                // 4. 로그아웃 설정
                // ==================================================

                // 로그아웃 시 로그인 세션과 세션에 저장된 CAPTCHA 인증 정보를 모두 폐기한다.
                // 로그아웃 성공 시 HTTP 204를 반환한다.
                .logout(logout -> logout
                        .logoutUrl("/api/members/logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_NO_CONTENT))
                )

                // ==================================================
                // 5. REST API 인증 실패 응답 설정
                // ==================================================

                // 인증이 필요한 REST API를 비회원이 요청하면 HTTP 401을 반환한다.
                .exceptionHandling(exception -> exception
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                );

        return http.build();
    }
}
