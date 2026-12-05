package cl.duoc.app1.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.RememberMeAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class CustomAuthenticationProviderTest {

    private UserDetailsService userDetailsService;
    private PasswordEncoder passwordEncoder;
    private CustomAuthenticationProvider provider;

    @BeforeEach
    void setUp() {
        userDetailsService = mock(UserDetailsService.class);
        passwordEncoder = mock(PasswordEncoder.class);
        provider = new CustomAuthenticationProvider(userDetailsService, passwordEncoder);
    }

    @Test
    void authenticatesSeededUserWithoutCallingTheApplicationOverHttp() {
        var user = User.withUsername("demo@gamer.cl")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();
        when(userDetailsService.loadUserByUsername("demo@gamer.cl")).thenReturn(user);
        when(passwordEncoder.matches("Gamer123!", "encoded-password")).thenReturn(true);

        var result = provider.authenticate(
                new UsernamePasswordAuthenticationToken("demo@gamer.cl", "Gamer123!"));

        assertEquals(user, result.getPrincipal());
        assertEquals("ROLE_USER", result.getAuthorities().iterator().next().getAuthority());
        verify(userDetailsService).loadUserByUsername("demo@gamer.cl");
        verify(passwordEncoder).matches("Gamer123!", "encoded-password");
        verifyNoMoreInteractions(userDetailsService, passwordEncoder);
    }

    @Test
    void rejectsIncorrectPassword() {
        var user = User.withUsername("demo@gamer.cl")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();
        when(userDetailsService.loadUserByUsername("demo@gamer.cl")).thenReturn(user);
        when(passwordEncoder.matches("incorrect", "encoded-password")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> provider.authenticate(
                new UsernamePasswordAuthenticationToken("demo@gamer.cl", "incorrect")));
    }

    @Test
    void handlesNullCredentialsAsEmptyPassword() {
        var user = User.withUsername("demo@gamer.cl")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();
        when(userDetailsService.loadUserByUsername("demo@gamer.cl")).thenReturn(user);
        when(passwordEncoder.matches("", "encoded-password")).thenReturn(false);

        var exception = assertThrows(BadCredentialsException.class, () -> provider.authenticate(
                new UsernamePasswordAuthenticationToken("demo@gamer.cl", null)));

        assertEquals("Invalid username or password", exception.getMessage());
        assertNull(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()).getCredentials());
        verify(passwordEncoder).matches("", "encoded-password");
    }

    @Test
    void propagatesUsernameNotFoundExceptionWhenUserDoesNotExist() {
        when(userDetailsService.loadUserByUsername("desconocido@gamer.cl"))
                .thenThrow(new UsernameNotFoundException("Usuario no encontrado"));

        assertThrows(UsernameNotFoundException.class, () -> provider.authenticate(
                new UsernamePasswordAuthenticationToken("desconocido@gamer.cl", "Gamer123!")));

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void supportsOnlyUsernamePasswordAuthenticationToken() {
        assertTrue(provider.supports(UsernamePasswordAuthenticationToken.class));
        assertFalse(provider.supports(RememberMeAuthenticationToken.class));
    }
}
