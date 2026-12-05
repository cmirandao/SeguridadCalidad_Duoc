package cl.duoc.app1.service;

import cl.duoc.app1.model.AppUser;
import cl.duoc.app1.repository.AppUserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceImplTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private RegistrationServiceImpl registrationService;

    @Test
    void testRegistrarUsuarioCorrectamente() {
        when(userRepository.existsByEmailIgnoreCase("prueba@gamer.cl"))
                .thenReturn(false);

        when(userRepository.existsByUsernameIgnoreCase("gamer123"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("password-encriptada");

        registrationService.registrar(
                "Usuario Prueba",
                "prueba@gamer.cl",
                "gamer123",
                "Password123",
                "Password123"
        );

        ArgumentCaptor<AppUser> captor =
                ArgumentCaptor.forClass(AppUser.class);

        verify(userRepository).save(captor.capture());

        AppUser usuarioGuardado = captor.getValue();

        assertEquals("Usuario Prueba", usuarioGuardado.getNombre());
        assertEquals("prueba@gamer.cl", usuarioGuardado.getEmail());
        assertEquals("gamer123", usuarioGuardado.getUsername());
        assertEquals("password-encriptada", usuarioGuardado.getPassword());
        assertEquals("ROLE_USER", usuarioGuardado.getRoles().get(0));
        assertTrue(usuarioGuardado.isNotificaciones());
    }

    @Test
    void testRegistrarNormalizaEspaciosYMinusculasEnEmail() {
        when(userRepository.existsByEmailIgnoreCase("ANA@GAMER.CL"))
                .thenReturn(false);
        when(userRepository.existsByUsernameIgnoreCase("anagamer"))
                .thenReturn(false);
        when(passwordEncoder.encode("Password123"))
                .thenReturn("password-encriptada");

        registrationService.registrar(
                "  Ana Gamer  ",
                "ANA@GAMER.CL",
                "  anagamer  ",
                "Password123",
                "Password123"
        );

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());

        AppUser usuarioGuardado = captor.getValue();
        assertEquals("Ana Gamer", usuarioGuardado.getNombre());
        assertEquals("ana@gamer.cl", usuarioGuardado.getEmail());
        assertEquals("anagamer", usuarioGuardado.getUsername());
    }

    @Test
    void testNombreNuloOEnBlancoLanzaExcepcion() {
        IllegalArgumentException exNulo = assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.registrar(null, "prueba@gamer.cl", "gamer123", "Password123", "Password123")
        );
        assertEquals("Debes ingresar tu nombre.", exNulo.getMessage());

        IllegalArgumentException exBlanco = assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.registrar("   ", "prueba@gamer.cl", "gamer123", "Password123", "Password123")
        );
        assertEquals("Debes ingresar tu nombre.", exBlanco.getMessage());

        verify(userRepository, never()).save(any());
    }

    @Test
    void testEmailNuloOEnBlancoLanzaExcepcion() {
        IllegalArgumentException exNulo = assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", null, "gamer123", "Password123", "Password123")
        );
        assertEquals("Debes ingresar tu correo electrónico.", exNulo.getMessage());

        IllegalArgumentException exBlanco = assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "   ", "gamer123", "Password123", "Password123")
        );
        assertEquals("Debes ingresar tu correo electrónico.", exBlanco.getMessage());

        verify(userRepository, never()).save(any());
    }

    @Test
    void testUsernameNuloOEnBlancoLanzaExcepcion() {
        IllegalArgumentException exNulo = assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "prueba@gamer.cl", null, "Password123", "Password123")
        );
        assertEquals("Debes ingresar un nombre de usuario.", exNulo.getMessage());

        IllegalArgumentException exBlanco = assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "prueba@gamer.cl", "   ", "Password123", "Password123")
        );
        assertEquals("Debes ingresar un nombre de usuario.", exBlanco.getMessage());

        verify(userRepository, never()).save(any());
    }

    @Test
    void testEmailConFormatoInvalidoLanzaExcepcion() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "correo-sin-arroba.cl", "gamer123", "Password123", "Password123")
        );

        assertEquals("El correo electrónico no tiene un formato válido.", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void testContrasenaInvalidaLanzaExcepcion() {
        String mensajeEsperado = "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número.";

        assertEquals(mensajeEsperado, assertThrows(IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "ana@gamer.cl", "anagamer", null, null)).getMessage());

        assertEquals(mensajeEsperado, assertThrows(IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "ana@gamer.cl", "anagamer", "Pass12", "Pass12")).getMessage());

        assertEquals(mensajeEsperado, assertThrows(IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "ana@gamer.cl", "anagamer", "password123", "password123")).getMessage());

        assertEquals(mensajeEsperado, assertThrows(IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "ana@gamer.cl", "anagamer", "PASSWORD123", "PASSWORD123")).getMessage());

        assertEquals(mensajeEsperado, assertThrows(IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "ana@gamer.cl", "anagamer", "PasswordSinNum", "PasswordSinNum")).getMessage());

        verify(userRepository, never()).save(any());
    }

    @Test
    void testContrasenasNoCoincidenLanzaExcepcion() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "ana@gamer.cl", "anagamer", "Password123", "OtraPassword123")
        );

        assertEquals("Las contraseñas no coinciden.", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void testEmailYaRegistradoLanzaExcepcion() {
        when(userRepository.existsByEmailIgnoreCase("ana@gamer.cl")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "ana@gamer.cl", "anagamer", "Password123", "Password123")
        );

        assertEquals("Ese correo electrónico ya está registrado.", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void testUsernameYaOcupadoLanzaExcepcion() {
        when(userRepository.existsByEmailIgnoreCase("ana@gamer.cl")).thenReturn(false);
        when(userRepository.existsByUsernameIgnoreCase("anagamer")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.registrar("Ana", "ana@gamer.cl", "anagamer", "Password123", "Password123")
        );

        assertEquals("Ese nombre de usuario ya está ocupado.", ex.getMessage());
        verify(userRepository, never()).save(any());
    }
}
