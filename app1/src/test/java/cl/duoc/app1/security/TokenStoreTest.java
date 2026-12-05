package cl.duoc.app1.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TokenStoreTest {

    @Test
    void testGuardarYObtenerToken() {
        TokenStore tokenStore = new TokenStore();

        String tokenEsperado = "token-jwt-prueba";

        tokenStore.setToken(tokenEsperado);

        assertEquals(tokenEsperado, tokenStore.getToken());
    }

    @Test
    void testTokenInicialEsNull() {
        TokenStore tokenStore = new TokenStore();

        assertNull(tokenStore.getToken());
    }

    @Test
    void testSobrescribirYLimpiarToken() {
        TokenStore tokenStore = new TokenStore();

        tokenStore.setToken("primer-token");
        assertEquals("primer-token", tokenStore.getToken());

        tokenStore.setToken("segundo-token");
        assertEquals("segundo-token", tokenStore.getToken());

        tokenStore.setToken(null);
        assertNull(tokenStore.getToken());
    }
}
