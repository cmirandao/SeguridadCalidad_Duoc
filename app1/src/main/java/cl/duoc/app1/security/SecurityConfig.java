package cl.duoc.app1.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import io.jsonwebtoken.JwtException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtRequestFilter jwtRequestFilter;
    private final TokenStore tokenStore;
    private final JwtTokenUtil jwtTokenUtil;

    SecurityConfig(
            @Lazy JwtRequestFilter jwtRequestFilter,
            TokenStore tokenStore,
            JwtTokenUtil jwtTokenUtil) {
        this.jwtRequestFilter = jwtRequestFilter;
        this.tokenStore = tokenStore;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
        requestHandler.setCsrfRequestAttributeName(null);

        Cookie jwtLogoutCookie = new Cookie(JwtRequestFilter.JWT_COOKIE_NAME, null);
        jwtLogoutCookie.setPath("/");
        jwtLogoutCookie.setHttpOnly(true);
        jwtLogoutCookie.setSecure(false);
        jwtLogoutCookie.setMaxAge(0);

        Cookie legacyJwtLogoutCookie = new Cookie("jwt", null);
        legacyJwtLogoutCookie.setPath("/");
        legacyJwtLogoutCookie.setHttpOnly(true);
        legacyJwtLogoutCookie.setSecure(true);
        legacyJwtLogoutCookie.setMaxAge(0);

        http
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives("default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; font-src 'self' https://fonts.gstatic.com; img-src 'self' data: https:; media-src 'self' https:; frame-src 'self' https://www.youtube.com https://www.youtube-nocookie.com;")
                )
            )
            .csrf(csrf -> csrf
                .csrfTokenRepository(new CookieCsrfTokenRepository())
                .csrfTokenRequestHandler(requestHandler)
                .ignoringRequestMatchers("/api/**", "/logout")
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/", 
                        "/inicio", 
                        "/eventos",
                        "/login", 
                        "/registro",
                        "/api/login",
                        "/css/**", 
                        "/js/**", 
                        "/img/**",
                        "/error"
                ).permitAll()
                .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .addLogoutHandler((request, response, authentication) -> {
                    String username = authentication != null
                            ? authentication.getName()
                            : extraerUsuarioDeCookie(request);
                    if (username != null) {
                        tokenStore.removeToken(username);
                    }
                })
                .addLogoutHandler(new CookieClearingLogoutHandler(
                        jwtLogoutCookie,
                        legacyJwtLogoutCookie))
                .permitAll()
            )
            .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private String extraerUsuarioDeCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }

        for (Cookie cookie : request.getCookies()) {
            if (JwtRequestFilter.JWT_COOKIE_NAME.equals(cookie.getName())) {
                try {
                    return jwtTokenUtil.extractUsername(cookie.getValue());
                } catch (JwtException | IllegalArgumentException e) {
                    return null;
                }
            }
        }
        return null;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}