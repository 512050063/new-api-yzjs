
package com.newapi.yzjs.config;


import com.newapi.yzjs.security.JwtAuthenticationFilter;
import com.newapi.yzjs.security.TokenAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final TokenAuthFilter tokenAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        // 公开访问接口
                        .requestMatchers("/v1/**","/v1beta/**","/v3/**","/aa/**").permitAll()
                        .requestMatchers("/api/setup",
                                "/api/status",
                                "/api/uptime/status",
                                "/api/notice",
                                "/api/user-agreement",
                                "/api/privacy-policy",
                                "/api/about",
                                "/api/home_page_content",
                                "/api/tiered-pricing/modelSquare",
                                "/api/tiered-pricing/**",
                                "/api/ratio_config",
                                "/api/channel/models",
                                "/api/stripe/webhook",
                                "/api/creem/webhook",
                                "/api/waffo/webhook",
                                "/api/user/register",
                                "/api/user/login",
                                "/api/user/login/2fa",
                                "/api/user/passkey/**",
                                "/api/user/logout",
                                "/api/user/captcha",
                                "/api/user/email/verify-code/send",
                                "/api/user/password/reset",
                                "/api/user/epay/notify",
                                "/api/subscription/epay/**",
                                "/api/subscription/plans",
                                "/api/option/public",
                                "/api/health",
                                "/api/payment/**",
                                "/doc.html",
                                "/swagger-ui/**",
                                "/webjars/**",
                                "/v3/api-docs/swagger-config",
                                "/v3/api-docs/default",
                                "/v3/api-docs/**",
                                "/v3/api-docs",
                                "/minio/**",
                                "/koTime/**"
                        ).permitAll()
                        // 管理员权限接口（需要先配置更具体的路径
                        .requestMatchers("/api/subscription/admin/**").hasAnyRole("ADMIN", "ROOT")
                        // Root 权限接口
                        .requestMatchers("/api/option/**",
                                "/api/custom-oauth-provider/**",
                                "/api/performance/**",
                                "/api/ratio_sync/**",
                                "/api/price-source/**",
                                "/api/price-sync/**",
                                "/api/channel-balance/**",
                                "/api/task-plugin/**",
                                "/api/root/**"
                        ).hasRole("ROOT")
                        // 用户认证接口
                        .requestMatchers("/api/user/self/**",
                                "/api/token/**",
                                "/api/subscription/**",
                                "/api/verify"
                        ).authenticated()
                        // 其他需要认证的请求
                        .anyRequest().authenticated()
                )
                .addFilterBefore(tokenAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
