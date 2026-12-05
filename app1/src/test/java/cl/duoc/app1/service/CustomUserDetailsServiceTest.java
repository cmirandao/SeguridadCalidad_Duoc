package cl.duoc.app1.service;

import cl.duoc.app1.model.AppUser;
import cl.duoc.app1.repository.AppUserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void testCargarUsuarioPorCorreo() {
        AppUser usuario = new AppUser();

        usuario.setNombre("Usuario Prueba");
        usuario.setEmail("prueba@gamer.cl");
        usuario.setUsername("gamer123");
        usuario.setPassword("Password123");
        usuario.setRoles(List.of("ROLE_USER"));

        when(userRepository.findByEmailIgnoreCase("prueba@gamer.cl"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado =
                userDetailsService.loadUserByUsername(" prueba@gamer.cl ");

        assertEquals("prueba@gamer.cl", resultado.getUsername());
        assertEquals("Password123", resultado.getPassword());
        assertTrue(resultado.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void testUsuarioNoEncontradoLanzaUsernameNotFoundException() {
        when(userRepository.findByEmailIgnoreCase("inexistente@gamer.cl"))
                .thenReturn(Optional.empty());

        UsernameNotFoundException excepcion = assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("  inexistente@gamer.cl  ")
        );

        assertEquals("Usuario no encontrado: inexistente@gamer.cl", excepcion.getMessage());
        verify(userRepository).findByEmailIgnoreCase("inexistente@gamer.cl");
    }

    @Test
    void testCargarUsuarioConMultiplesRoles() {
        AppUser usuario = new AppUser();
        usuario.setEmail("admin@gamer.cl");
        usuario.setPassword("AdminPass123!");
        usuario.setRoles(List.of("ROLE_USER", "ROLE_ADMIN"));

        when(userRepository.findByEmailIgnoreCase("admin@gamer.cl"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado = userDetailsService.loadUserByUsername("admin@gamer.cl");

        assertEquals("admin@gamer.cl", resultado.getUsername());
        assertEquals(2, resultado.getAuthorities().size());
        assertTrue(resultado.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
        assertTrue(resultado.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void testCargarUsuarioSinRolesAsignados() {
        AppUser usuario = new AppUser();
        usuario.setEmail("sinroles@gamer.cl");
        usuario.setPassword("Pass123!");
        usuario.setRoles(List.of());

        when(userRepository.findByEmailIgnoreCase("sinroles@gamer.cl"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado = userDetailsService.loadUserByUsername("sinroles@gamer.cl");

        assertEquals("sinroles@gamer.cl", resultado.getUsername());
        assertTrue(resultado.getAuthorities().isEmpty());
    }
}
