package cl.duoc.app1.repository;

import cl.duoc.app1.model.AppUser;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class AppUserRepositoryTest {

    @Autowired
    private AppUserRepository userRepository;

    @Test
    void testBuscarUsuarioPorCorreoIgnorandoMayusculas() {
        String correo = "prueba-" + UUID.randomUUID() + "@gamer.cl";

        AppUser usuario = new AppUser();
        usuario.setNombre("Usuario de Prueba");
        usuario.setEmail(correo);
        usuario.setUsername("gamer-" + UUID.randomUUID());
        usuario.setPassword("password-encriptada");
        usuario.setRoles(java.util.List.of("ROLE_USER"));
        usuario.setNotificaciones(true);

        userRepository.saveAndFlush(usuario);

        Optional<AppUser> resultado =
                userRepository.findByEmailIgnoreCase(correo.toUpperCase());

        assertTrue(resultado.isPresent());
        assertEquals(correo, resultado.get().getEmail());
        assertEquals("Usuario de Prueba", resultado.get().getNombre());
    }

    @Test
    void testBuscarUsuarioPorUsernameIgnorandoMayusculas() {
        String username = "gamer-" + UUID.randomUUID();

        AppUser usuario = new AppUser();
        usuario.setNombre("Jugador Uno");
        usuario.setEmail("prueba-" + UUID.randomUUID() + "@gamer.cl");
        usuario.setUsername(username);
        usuario.setPassword("password-encriptada");
        usuario.setRoles(List.of("ROLE_USER"));
        usuario.setNotificaciones(true);

        userRepository.saveAndFlush(usuario);

        Optional<AppUser> resultado =
                userRepository.findByUsernameIgnoreCase(username.toUpperCase());

        assertTrue(resultado.isPresent());
        assertEquals(username, resultado.get().getUsername());
        assertEquals("Jugador Uno", resultado.get().getNombre());
    }

    @Test
    void testExistsByEmailIgnoreCase() {
        String correo = "existe-" + UUID.randomUUID() + "@gamer.cl";

        AppUser usuario = new AppUser();
        usuario.setNombre("Usuario Existente");
        usuario.setEmail(correo);
        usuario.setUsername("gamer-" + UUID.randomUUID());
        usuario.setPassword("password-encriptada");
        usuario.setRoles(List.of("ROLE_USER"));

        userRepository.saveAndFlush(usuario);

        assertTrue(userRepository.existsByEmailIgnoreCase(correo.toUpperCase()));
        assertFalse(userRepository.existsByEmailIgnoreCase("noexiste-" + UUID.randomUUID() + "@gamer.cl"));
    }

    @Test
    void testExistsByUsernameIgnoreCase() {
        String username = "existe-" + UUID.randomUUID();

        AppUser usuario = new AppUser();
        usuario.setNombre("Usuario Existente");
        usuario.setEmail("prueba-" + UUID.randomUUID() + "@gamer.cl");
        usuario.setUsername(username);
        usuario.setPassword("password-encriptada");
        usuario.setRoles(List.of("ROLE_USER"));

        userRepository.saveAndFlush(usuario);

        assertTrue(userRepository.existsByUsernameIgnoreCase(username.toUpperCase()));
        assertFalse(userRepository.existsByUsernameIgnoreCase("noexiste-" + UUID.randomUUID()));
    }

    @Test
    void testBuscarUsuarioInexistenteDevuelveVacio() {
        assertTrue(userRepository.findByEmailIgnoreCase("inexistente-" + UUID.randomUUID() + "@gamer.cl").isEmpty());
        assertTrue(userRepository.findByUsernameIgnoreCase("inexistente-" + UUID.randomUUID()).isEmpty());
    }
}
