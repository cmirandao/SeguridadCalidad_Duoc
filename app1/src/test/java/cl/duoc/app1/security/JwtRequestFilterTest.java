package cl.duoc.app1.security;

import cl.duoc.app1.service.CustomUserDetailsService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtRequestFilterTest {

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private JwtTokenUtil jwtTokenUtil;

    @Mock
    private FilterChain filterChain;

    @Test
    void testAutenticarSolicitudConTokenValido() throws Exception {
        JwtRequestFilter filter = new JwtRequestFilter(
                userDetailsService,
                jwtTokenUtil
        );

        String token = "jwt-de-prueba";

        UserDetails usuario = User.builder()
                .username("usuario@gamer.cl")
                .password("password-encriptada")
                .authorities(List.of(
                        new SimpleGrantedAuthority("ROLE_USER")
                ))
                .build();

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtTokenUtil.extractUsername(token))
                .thenReturn("usuario@gamer.cl");

        when(userDetailsService.loadUserByUsername("usuario@gamer.cl"))
                .thenReturn(usuario);

        when(jwtTokenUtil.validateToken(token, usuario))
                .thenReturn(true);

        SecurityContextHolder.clearContext();

        try {
            filter.doFilterInternal(request, response, filterChain);

            assertEquals(
                    "usuario@gamer.cl",
                    SecurityContextHolder.getContext()
                            .getAuthentication()
                            .getName()
            );

            verify(filterChain).doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void testAutenticarSolicitudConCookieJwt() throws Exception {
        JwtRequestFilter filter = new JwtRequestFilter(userDetailsService, jwtTokenUtil);
        String token = "jwt-desde-cookie";

        UserDetails usuario = User.builder()
                .username("ana@gamer.cl")
                .password("password-encriptada")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
                .build();

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(
                new Cookie("otra-cookie", "valor"),
                new Cookie("jwt", token)
        );
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtTokenUtil.extractUsername(token)).thenReturn("ana@gamer.cl");
        when(userDetailsService.loadUserByUsername("ana@gamer.cl")).thenReturn(usuario);
        when(jwtTokenUtil.validateToken(token, usuario)).thenReturn(true);

        SecurityContextHolder.clearContext();
        try {
            filter.doFilterInternal(request, response, filterChain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
            assertEquals("ana@gamer.cl", SecurityContextHolder.getContext().getAuthentication().getName());
            verify(filterChain).doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void testSolicitudSinHeaderNiCookiesContinuaSinAutenticar() throws Exception {
        JwtRequestFilter filter = new JwtRequestFilter(userDetailsService, jwtTokenUtil);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        SecurityContextHolder.clearContext();
        try {
            filter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(jwtTokenUtil, never()).extractUsername(any());
            verify(filterChain).doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void testHeaderSinPrefijoBearerNoAutentica() throws Exception {
        JwtRequestFilter filter = new JwtRequestFilter(userDetailsService, jwtTokenUtil);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic abc12345");
        MockHttpServletResponse response = new MockHttpServletResponse();

        SecurityContextHolder.clearContext();
        try {
            filter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(jwtTokenUtil, never()).extractUsername(any());
            verify(filterChain).doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void testTokenExpiradoOMalformadoCapturaExcepcionYContinua() throws Exception {
        JwtRequestFilter filter = new JwtRequestFilter(userDetailsService, jwtTokenUtil);
        String tokenInvalido = "token-expirado";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + tokenInvalido);
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtTokenUtil.extractUsername(tokenInvalido))
                .thenThrow(new RuntimeException("Token expirado"));

        SecurityContextHolder.clearContext();
        try {
            filter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(userDetailsService, never()).loadUserByUsername(any());
            verify(filterChain).doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void testTokenNoValidoParaUsuarioNoEstableceAutenticacion() throws Exception {
        JwtRequestFilter filter = new JwtRequestFilter(userDetailsService, jwtTokenUtil);
        String token = "jwt-invalido";

        UserDetails usuario = User.builder()
                .username("marco@gamer.cl")
                .password("password-encriptada")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
                .build();

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtTokenUtil.extractUsername(token)).thenReturn("marco@gamer.cl");
        when(userDetailsService.loadUserByUsername("marco@gamer.cl")).thenReturn(usuario);
        when(jwtTokenUtil.validateToken(token, usuario)).thenReturn(false);

        SecurityContextHolder.clearContext();
        try {
            filter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void testNoSobrescribeAutenticacionExistenteEnContexto() throws Exception {
        JwtRequestFilter filter = new JwtRequestFilter(userDetailsService, jwtTokenUtil);
        String token = "jwt-de-prueba";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtTokenUtil.extractUsername(token)).thenReturn("usuario@gamer.cl");

        SecurityContextHolder.clearContext();
        try {
            UsernamePasswordAuthenticationToken authPrevia =
                    new UsernamePasswordAuthenticationToken("admin@gamer.cl", null, List.of());
            SecurityContextHolder.getContext().setAuthentication(authPrevia);

            filter.doFilterInternal(request, response, filterChain);

            assertEquals("admin@gamer.cl", SecurityContextHolder.getContext().getAuthentication().getName());
            verify(userDetailsService, never()).loadUserByUsername(any());
            verify(filterChain).doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
