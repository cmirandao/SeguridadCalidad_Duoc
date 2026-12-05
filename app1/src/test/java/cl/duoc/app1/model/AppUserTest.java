package cl.duoc.app1.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppUserTest {

    @Test
    void testSetNombreYGetNombre() {

        // Arrange
        AppUser usuario = new AppUser();

        // Act
        usuario.setNombre("Usuario Demo");

        // Assert
        assertEquals("Usuario Demo", usuario.getNombre());
    }

    @Test
    void testValoresPorDefecto() {
        AppUser usuario = new AppUser();

        assertNull(usuario.getId());
        assertNull(usuario.getNombre());
        assertNull(usuario.getEmail());
        assertNull(usuario.getPassword());
        assertNull(usuario.getUsername());
        assertEquals("", usuario.getJuegosInteres());
        assertEquals("", usuario.getAvatarUrl());
        assertTrue(usuario.isNotificaciones());
        assertNull(usuario.getRoles());
    }

    @Test
    void testSettersYGettersCompletos() {
        AppUser usuario = new AppUser();

        usuario.setEmail("demo@gamer.cl");
        usuario.setPassword("Gamer123!");
        usuario.setUsername("demogamer");
        usuario.setJuegosInteres("Valorant, League of Legends");
        usuario.setAvatarUrl("https://ejemplo.cl");
        usuario.setNotificaciones(false);
        usuario.setRoles(List.of("ROLE_USER", "ROLE_ADMIN"));

        assertEquals("demo@gamer.cl", usuario.getEmail());
        assertEquals("Gamer123!", usuario.getPassword());
        assertEquals("demogamer", usuario.getUsername());
        assertEquals("Valorant, League of Legends", usuario.getJuegosInteres());
        assertEquals("https://ejemplo.cl", usuario.getAvatarUrl());
        assertFalse(usuario.isNotificaciones());
        assertEquals(List.of("ROLE_USER", "ROLE_ADMIN"), usuario.getRoles());
    }
}
