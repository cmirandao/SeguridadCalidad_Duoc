package cl.duoc.app1.security;

import jakarta.servlet.Filter;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.StaticApplicationContext;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.ObjectPostProcessor;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.header.HeaderWriterFilter;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SecurityConfigTest {

    @Test
    void testCodificadorDeContrasenasBCrypt() {
        JwtRequestFilter filtro = new JwtRequestFilter(null, null, null);

        SecurityConfig config = new SecurityConfig(filtro, new TokenStore(), null);

        PasswordEncoder encoder = config.passwordEncoder();

        String password = "Gamer123!";
        String passwordEncriptada = encoder.encode(password);

        assertNotEquals(password, passwordEncriptada);
        assertTrue(encoder.matches(password, passwordEncriptada));
    }

    @Test
    void testAuthenticationManagerBean() throws Exception {
        JwtRequestFilter filtro = new JwtRequestFilter(null, null, null);
        SecurityConfig config = new SecurityConfig(filtro, new TokenStore(), null);

        AuthenticationConfiguration authConfig = mock(AuthenticationConfiguration.class);
        AuthenticationManager expectedManager = mock(AuthenticationManager.class);
        when(authConfig.getAuthenticationManager()).thenReturn(expectedManager);

        AuthenticationManager resultado = config.authenticationManager(authConfig);

        assertSame(expectedManager, resultado);
        verify(authConfig).getAuthenticationManager();
    }

    @Test
    void testSecurityFilterChainConfiguraFiltrosYSeguridad() throws Exception {
        JwtRequestFilter filtroJwt = new JwtRequestFilter(null, null, null);
        SecurityConfig config = new SecurityConfig(filtroJwt, new TokenStore(), null);

        HttpSecurity http = crearHttpSecurity();
        SecurityFilterChain chain = config.securityFilterChain(http);

        assertNotNull(chain);
        List<Filter> filtros = chain.getFilters();
        assertTrue(filtros.contains(filtroJwt));
        assertTrue(filtros.stream().anyMatch(CsrfFilter.class::isInstance));
        assertTrue(filtros.stream().anyMatch(HeaderWriterFilter.class::isInstance));
        assertTrue(filtros.stream().anyMatch(LogoutFilter.class::isInstance));
        assertTrue(filtros.stream().anyMatch(AuthorizationFilter.class::isInstance));

        HeaderWriterFilter headerFilter = filtros.stream()
                .filter(HeaderWriterFilter.class::isInstance)
                .map(HeaderWriterFilter.class::cast)
                .findFirst()
                .orElseThrow();

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/inicio");
        request.setServletPath("/inicio");
        MockHttpServletResponse response = new MockHttpServletResponse();
        headerFilter.doFilter(request, response, (req, res) -> {
        });

        assertEquals(
                "default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; font-src 'self' https://fonts.gstatic.com; img-src 'self' data: https:; media-src 'self' https:; frame-src 'self' https://www.youtube.com https://www.youtube-nocookie.com;",
                response.getHeader("Content-Security-Policy"));
    }

    @Test
    void testLogoutConfiguradoEliminaCookieJwt() throws Exception {
        JwtRequestFilter filtroJwt = new JwtRequestFilter(null, null, null);
        TokenStore tokenStore = new TokenStore();
        JwtTokenUtil jwtTokenUtil = mock(JwtTokenUtil.class);
        SecurityConfig config = new SecurityConfig(
                filtroJwt, tokenStore, jwtTokenUtil);

        HttpSecurity http = crearHttpSecurity();
        SecurityFilterChain chain = config.securityFilterChain(http);

        LogoutFilter logoutFilter = chain.getFilters().stream()
                .filter(LogoutFilter.class::isInstance)
                .map(LogoutFilter.class::cast)
                .findFirst()
                .orElseThrow();

        assertInstanceOf(LogoutFilter.class, logoutFilter);

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/logout");
        request.setServletPath("/logout");
        request.setCookies(new Cookie("auth_token", "token"));
        MockHttpServletResponse response = new MockHttpServletResponse();
        tokenStore.setToken("admin@gamer.cl", "token");
        when(jwtTokenUtil.extractUsername("token")).thenReturn("admin@gamer.cl");
        logoutFilter.doFilter(request, response, (req, res) -> {
        });

        assertEquals("/login?logout", response.getRedirectedUrl());
        assertNotNull(response.getCookie("auth_token"));
        assertEquals(0, response.getCookie("auth_token").getMaxAge());
        assertNull(tokenStore.getToken("admin@gamer.cl"));
    }

    private HttpSecurity crearHttpSecurity() {
        ObjectPostProcessor<Object> postProcessor = new ObjectPostProcessor<>() {
            @Override
            public <O> O postProcess(O object) {
                return object;
            }
        };

        AuthenticationManagerBuilder authManagerBuilder = new AuthenticationManagerBuilder(postProcessor);

        StaticApplicationContext applicationContext = new StaticApplicationContext();
        applicationContext.refresh();

        return new HttpSecurity(
                postProcessor,
                authManagerBuilder,
                Map.of(ApplicationContext.class, applicationContext));
    }
}
