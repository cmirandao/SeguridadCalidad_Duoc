package cl.duoc.app1.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class JwtTokenUtilTest {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Test
    public void testGenerarYValidarToken() {
        UserDetails userDetails = new User("usuario@gamer.cl", "password123", new ArrayList<>());

        String token = jwtTokenUtil.generateToken(userDetails);
        assertNotNull(token, "El token no debería ser nulo");

        String username = jwtTokenUtil.extractUsername(token);
        assertEquals("usuario@gamer.cl", username, "El usuario extraído debe coincidir");

        boolean isValido = jwtTokenUtil.validateToken(token, userDetails);
        assertTrue(isValido, "El token debería ser válido para este usuario");
    }

    @Test
    public void testExtraerExpiracionYClaimPersonalizado() {
        UserDetails userDetails = new User("ana@gamer.cl", "password123", new ArrayList<>());
        String token = jwtTokenUtil.generateToken(userDetails);

        Date expiracion = jwtTokenUtil.extractExpiration(token);
        Date fechaEmision = jwtTokenUtil.extractClaim(token, Claims::getIssuedAt);

        assertNotNull(expiracion);
        assertNotNull(fechaEmision);
        assertTrue(expiracion.after(new Date()));
        assertFalse(fechaEmision.after(expiracion));
    }

    @Test
    public void testValidarTokenConUsuarioDistintoRetornaFalse() {
        UserDetails usuarioOriginal = new User("ana@gamer.cl", "password123", new ArrayList<>());
        UserDetails otroUsuario = new User("marco@gamer.cl", "password123", new ArrayList<>());

        String token = jwtTokenUtil.generateToken(usuarioOriginal);

        assertFalse(jwtTokenUtil.validateToken(token, otroUsuario));
    }

    @Test
    public void testTokenExpiradoLanzaExpiredJwtException() {
        JwtTokenUtil utilExpirado = new JwtTokenUtil();
        String secret = (String) ReflectionTestUtils.getField(jwtTokenUtil, "secret");
        ReflectionTestUtils.setField(utilExpirado, "secret", secret);
        ReflectionTestUtils.setField(utilExpirado, "expiration", -1000L);

        UserDetails userDetails = new User("demo@gamer.cl", "password123", new ArrayList<>());
        String tokenExpirado = utilExpirado.generateToken(userDetails);

        assertThrows(ExpiredJwtException.class, () -> jwtTokenUtil.validateToken(tokenExpirado, userDetails));
    }

    @Test
    public void testTokenAlteradoLanzaJwtException() {
        UserDetails userDetails = new User("demo@gamer.cl", "password123", new ArrayList<>());
        String token = jwtTokenUtil.generateToken(userDetails);
        String tokenAlterado = token.substring(0, token.length() - 4) + "XXXX";

        assertThrows(JwtException.class, () -> jwtTokenUtil.extractUsername(tokenAlterado));
    }
}
