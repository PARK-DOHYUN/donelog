package com.donelog.global.config;

import com.donelog.global.exception.BusinessException;
import com.donelog.global.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
public class SecurityConfig {

    private final HandlerExceptionResolver resolver;

    public SecurityConfig(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, TokenBasedRememberMeServices rememberMeServices) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .securityContext(context -> context
                        .securityContextRepository(securityContextRepository()))
                .rememberMe(remember -> remember.rememberMeServices(rememberMeServices))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**",
                                "/api/health", "/api/auth/**").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(exception -> exception
                        // 로그인 안 함 → 401
                        .authenticationEntryPoint((request, response, e) ->
                                resolver.resolveException(request, response, null,
                                        new BusinessException(ErrorCode.UNAUTHORIZED)))
                        // 로그인은 했지만 권한 없음 → 403
                        .accessDeniedHandler((request, response, e) ->
                                resolver.resolveException(request, response, null,
                                        new BusinessException(ErrorCode.FORBIDDEN))));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 매표소 직원: 명부(UserDetailsService) + 비번 비교기(PasswordEncoder)
    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    // 장부: 로그인 정보를 세션에 저장하는 곳
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // 자동 로그인 증표 발급기 (14일)
    @Bean
    public TokenBasedRememberMeServices rememberMeServices(
            @Value("${REMEMBER_ME_KEY}") String key,
            UserDetailsService userDetailsService) {
        TokenBasedRememberMeServices services = new TokenBasedRememberMeServices(key, userDetailsService);
        services.setTokenValiditySeconds(60 * 60 * 24 * 14);
        services.setAlwaysRemember(true); // 체크 여부는 컨트롤러에서 직접 판단
        return services;
    }

}