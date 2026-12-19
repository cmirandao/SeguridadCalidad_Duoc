package cl.duoc.app1.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenStoreTest {

    @Test
    void testGuardarYObtenerTokenPorUsuario() {
        TokenStore tokenStore = new TokenStore();

        tokenStore.setToken("demo@gamer.cl", "token-jwt-prueba");

        assertEquals("token-jwt-prueba", tokenStore.getToken("demo@gamer.cl"));
        assertTrue(tokenStore.isValid("demo@gamer.cl", "token-jwt-prueba"));
    }

    @Test
    void testUsuariosMantienenTokensIndependientes() {
        TokenStore tokenStore = new TokenStore();

        tokenStore.setToken("demo@gamer.cl", "token-demo");
        tokenStore.setToken("admin@gamer.cl", "token-admin");

        assertEquals("token-demo", tokenStore.getToken("demo@gamer.cl"));
        assertEquals("token-admin", tokenStore.getToken("admin@gamer.cl"));
        assertTrue(tokenStore.isValid("demo@gamer.cl", "token-demo"));
        assertFalse(tokenStore.isValid("demo@gamer.cl", "token-admin"));
    }

    @Test
    void testSobrescribirYEliminarToken() {
        TokenStore tokenStore = new TokenStore();

        tokenStore.setToken("ana@gamer.cl", "primer-token");
        assertEquals("primer-token", tokenStore.getToken("ana@gamer.cl"));

        tokenStore.setToken("ana@gamer.cl", "segundo-token");
        assertEquals("segundo-token", tokenStore.getToken("ana@gamer.cl"));

        tokenStore.removeToken("ana@gamer.cl");
        assertNull(tokenStore.getToken("ana@gamer.cl"));
        assertFalse(tokenStore.isValid("ana@gamer.cl", "segundo-token"));
    }

    @Test
    void testManejoDeValoresNulosYUsuarioInexistente() {
        TokenStore tokenStore = new TokenStore();

        // Guardar con nulos no debe fallar ni insertar nada
        tokenStore.setToken(null, "token-sin-usuario");
        tokenStore.setToken("marco@gamer.cl", null);

        assertNull(tokenStore.getToken(null));
        assertNull(tokenStore.getToken("marco@gamer.cl"));

        // Eliminar con null no debe lanzar excepción
        tokenStore.removeToken(null);

        // Validaciones con nulos o usuario sin token
        assertFalse(tokenStore.isValid(null, "token"));
        assertFalse(tokenStore.isValid("marco@gamer.cl", null));
        assertFalse(tokenStore.isValid("marco@gamer.cl", "token-inexistente"));
    }
}
