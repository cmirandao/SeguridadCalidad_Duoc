package cl.duoc.app1.controller;

import cl.duoc.app1.model.AppUser;
import cl.duoc.app1.repository.AppUserRepository;
import cl.duoc.app1.security.JwtTokenUtil;
import cl.duoc.app1.security.TokenStore;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private JwtTokenUtil jwtTokenUtil;

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Authentication authentication;

    @Test
    void testLoginApiExitoso() {
        TokenStore tokenStore = new TokenStore();

        AuthController controller = new AuthController(
                authenticationManager,
                userDetailsService,
                jwtTokenUtil,
                userRepository,
                passwordEncoder,
                tokenStore
        );

        UserDetails usuario = User.withUsername("usuario@gamer.cl")
                .password("password-encriptada")
                .authorities("ROLE_USER")
                .build();

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        when(userDetailsService.loadUserByUsername("usuario"))
                .thenReturn(usuario);

        when(jwtTokenUtil.generateToken(usuario))
                .thenReturn("jwt-de-prueba");

        ResponseEntity<String> respuesta =
                controller.loginApi("usuario", "Password123");

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals("jwt-de-prueba", respuesta.getBody());
        assertEquals("jwt-de-prueba", tokenStore.getToken("usuario@gamer.cl"));
    }

    @Test
    void testMostrarVistasLoginYRegistro() {
        TokenStore tokenStore = new TokenStore();
        AuthController controller = new AuthController(
                authenticationManager,
                userDetailsService,
                jwtTokenUtil,
                userRepository,
                passwordEncoder,
                tokenStore
        );

        assertEquals("login", controller.mostrarLogin());
        assertEquals("registro", controller.mostrarRegistro());
    }

    @Test
    void testLoginWebExitoso() {
        TokenStore tokenStore = new TokenStore();
        HttpServletResponse response = mock(HttpServletResponse.class);

        AuthController controller = new AuthController(
                authenticationManager,
                userDetailsService,
                jwtTokenUtil,
                userRepository,
                passwordEncoder,
                tokenStore
        );

        UserDetails usuario = User.withUsername("demo@gamer.cl")
                .password("password-encriptada")
                .authorities("ROLE_USER")
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userDetailsService.loadUserByUsername("demogamer"))
                .thenReturn(usuario);
        when(jwtTokenUtil.generateToken(usuario))
                .thenReturn("jwt-web-token");

        String vista = controller.loginWeb("demogamer", "Gamer123!", response);

        assertEquals("redirect:/inicio", vista);
        assertEquals("jwt-web-token", tokenStore.getToken("demo@gamer.cl"));


        ArgumentCaptor<Cookie> cookieCaptor = ArgumentCaptor.forClass(Cookie.class);
        verify(response).addCookie(cookieCaptor.capture());

        Cookie cookie = cookieCaptor.getValue();
        assertEquals("auth_token", cookie.getName());
        assertEquals("jwt-web-token", cookie.getValue());
        assertTrue(cookie.isHttpOnly());
        assertFalse(cookie.getSecure());
        assertEquals("/", cookie.getPath());
        assertEquals(24 * 60 * 60, cookie.getMaxAge());
    }

    @Test
    void testLoginWebFallido() {
        TokenStore tokenStore = new TokenStore();
        HttpServletResponse response = mock(HttpServletResponse.class);

        AuthController controller = new AuthController(
                authenticationManager,
                userDetailsService,
                jwtTokenUtil,
                userRepository,
                passwordEncoder,
                tokenStore
        );

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciales incorrectas"));

        String vista = controller.loginWeb("usuario", "clave-mala", response);

        assertEquals("redirect:/login?error", vista);
        assertNull(tokenStore.getToken("usuario"));
        verify(response, never()).addCookie(any(Cookie.class));
    }

    @Test
    void testLoginApiFallido() {
        TokenStore tokenStore = new TokenStore();

        AuthController controller = new AuthController(
                authenticationManager,
                userDetailsService,
                jwtTokenUtil,
                userRepository,
                passwordEncoder,
                tokenStore
        );

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciales incorrectas"));

        ResponseEntity<String> respuesta = controller.loginApi("usuario", "clave-mala");

        assertEquals(401, respuesta.getStatusCode().value());
        assertEquals("Credenciales inválidas", respuesta.getBody());
        assertNull(tokenStore.getToken("usuario"));
    }

    @Test
    void testProcesarRegistroExitoso() {
        TokenStore tokenStore = new TokenStore();
        Model model = new ExtendedModelMap();

        AuthController controller = new AuthController(
                authenticationManager,
                userDetailsService,
                jwtTokenUtil,
                userRepository,
                passwordEncoder,
                tokenStore
        );

        when(userRepository.findByEmailIgnoreCase("nuevo@gamer.cl"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("Clave123!"))
                .thenReturn("clave-encriptada");

        String vista = controller.procesarRegistro(
                "Nuevo Gamer",
                "nuevo@gamer.cl",
                "nuevogamer",
                "Clave123!",
                model
        );

        assertEquals("redirect:/login?registrado=true", vista);

        ArgumentCaptor<AppUser> userCaptor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(userCaptor.capture());

        AppUser usuarioGuardado = userCaptor.getValue();
        assertEquals("Nuevo Gamer", usuarioGuardado.getNombre());
        assertEquals("nuevo@gamer.cl", usuarioGuardado.getEmail());
        assertEquals("nuevogamer", usuarioGuardado.getUsername());
        assertEquals("clave-encriptada", usuarioGuardado.getPassword());
        assertEquals(List.of("ROLE_USER"), usuarioGuardado.getRoles());
        assertTrue(usuarioGuardado.isNotificaciones());
    }

    @Test
    void testProcesarRegistroEmailYaRegistrado() {
        TokenStore tokenStore = new TokenStore();
        Model model = new ExtendedModelMap();

        AuthController controller = new AuthController(
                authenticationManager,
                userDetailsService,
                jwtTokenUtil,
                userRepository,
                passwordEncoder,
                tokenStore
        );

        when(userRepository.findByEmailIgnoreCase("demo@gamer.cl"))
                .thenReturn(Optional.of(new AppUser()));

        String vista = controller.procesarRegistro(
                "Usuario Demo",
                "demo@gamer.cl",
                "demogamer",
                "Gamer123!",
                model
        );

        assertEquals("registro", vista);
        assertEquals("El correo electrónico ya está registrado", model.getAttribute("error"));
        verify(userRepository, never()).save(any(AppUser.class));
    }
}
