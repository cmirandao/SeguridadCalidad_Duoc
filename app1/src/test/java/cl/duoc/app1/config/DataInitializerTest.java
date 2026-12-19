package cl.duoc.app1.config;

import cl.duoc.app1.model.AppUser;
import cl.duoc.app1.model.GamerEvent;
import cl.duoc.app1.repository.AppUserRepository;
import cl.duoc.app1.repository.GamerEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class DataInitializerTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private GamerEventRepository eventRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void testInicializarUsuariosDeDemostracion() throws Exception {
        DataInitializer initializer = new DataInitializer();
        when(userRepository.findByEmailIgnoreCase(any(String.class)))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("Gamer123!"))
                .thenReturn("password-encriptada");
        when(eventRepository.findAll()).thenReturn(List.of());

        CommandLineRunner runner = initializer.inicializarDatos(
                userRepository, eventRepository, passwordEncoder
        );
        runner.run();

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository, org.mockito.Mockito.times(4))
                .save(captor.capture());

        assertEquals(4, captor.getAllValues().size());
        assertEquals(
                "admin@gamer.cl", captor.getAllValues().get(0).getEmail()
        );
        assertEquals(
                List.of("ROLE_ADMIN", "ROLE_USER"), captor.getAllValues().get(0).getRoles()
        );
        assertEquals(
                "demo@gamer.cl", captor.getAllValues().get(1).getEmail()
        );
        assertEquals(
                "ana@gamer.cl", captor.getAllValues().get(2).getEmail()
        );
        assertEquals(
                "marco@gamer.cl", captor.getAllValues().get(3).getEmail()
        );
        assertTrue(captor.getAllValues().get(0).isNotificaciones());
    }

    @Test
    void testCrearEventosCuandoNoExisten() throws Exception {
        DataInitializer initializer = new DataInitializer();
        when(userRepository.findByEmailIgnoreCase(any(String.class)))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("Gamer123!"))
                .thenReturn("password-encriptada");
        when(eventRepository.findAll()).thenReturn(List.of());

        CommandLineRunner runner = initializer.inicializarDatos(
                userRepository, eventRepository, passwordEncoder
        );
        runner.run();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<GamerEvent>> captor = ArgumentCaptor.forClass(List.class);
        verify(eventRepository).saveAll(captor.capture());

        List<GamerEvent> eventosGuardados = captor.getValue();
        assertEquals(3, eventosGuardados.size());

        GamerEvent evento1 = eventosGuardados.get(0);
        assertEquals("Santiago Gaming Fest", evento1.getTitulo());
        assertEquals("Gaming", evento1.getCategoria());
        assertEquals(LocalDate.now().plusDays(15), evento1.getFecha());
        assertEquals(LocalTime.of(10, 0), evento1.getHora());
        assertEquals("Santiago", evento1.getUbicacion());
        assertTrue(evento1.isEstacionamiento());
        assertFalse(evento1.isAlojamiento());
        assertTrue(evento1.isDestacado());

        GamerEvent evento2 = eventosGuardados.get(1);
        assertEquals("Torneo de Esports", evento2.getTitulo());
        assertEquals("Esports", evento2.getCategoria());
        assertEquals(LocalDate.now().plusDays(25), evento2.getFecha());
        assertEquals(LocalTime.of(12, 0), evento2.getHora());
        assertEquals("Valparaíso", evento2.getUbicacion());
        assertTrue(evento2.isAlojamiento());
        assertTrue(evento2.isDestacado());

        GamerEvent evento3 = eventosGuardados.get(2);
        assertEquals("Feria de Juegos Indie", evento3.getTitulo());
        assertEquals("Indie", evento3.getCategoria());
        assertEquals(LocalDate.now().plusDays(40), evento3.getFecha());
        assertEquals(LocalTime.of(11, 0), evento3.getHora());
        assertEquals("Concepción", evento3.getUbicacion());
        assertFalse(evento3.isEstacionamiento());
        assertFalse(evento3.isDestacado());
    }

    @Test
    void testActualizaEventosCuandoYaExisten() throws Exception {
        DataInitializer initializer = new DataInitializer();
        when(userRepository.findByEmailIgnoreCase(any(String.class)))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("Gamer123!"))
                .thenReturn("password-encriptada");

        GamerEvent eventoExistente = new GamerEvent();
        eventoExistente.setTitulo("Santiago Gaming Fest");
        eventoExistente.setFecha(LocalDate.now().minusDays(1));
        when(eventRepository.findAll()).thenReturn(List.of(eventoExistente));

        CommandLineRunner runner = initializer.inicializarDatos(
                userRepository, eventRepository, passwordEncoder
        );
        runner.run();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<GamerEvent>> captor = ArgumentCaptor.forClass(List.class);
        verify(eventRepository).saveAll(captor.capture());

        List<GamerEvent> eventosGuardados = captor.getValue();
        assertEquals(3, eventosGuardados.size());
        assertEquals(eventoExistente, eventosGuardados.get(0));
        assertEquals(LocalDate.now().plusDays(15), eventoExistente.getFecha());
    }

    @Test
    void testActualizaUsuarioExistenteConservandoInstancia() throws Exception {
        DataInitializer initializer = new DataInitializer();

        AppUser usuarioExistente = new AppUser();
        usuarioExistente.setNombre("Nombre Antiguo");
        usuarioExistente.setEmail("demo@gamer.cl");
        usuarioExistente.setUsername("viejo");
        usuarioExistente.setPassword("clave-vieja");
        usuarioExistente.setRoles(List.of("ROLE_OLD"));
        usuarioExistente.setNotificaciones(false);

        when(userRepository.findByEmailIgnoreCase("admin@gamer.cl"))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("demo@gamer.cl"))
                .thenReturn(Optional.of(usuarioExistente));
        when(userRepository.findByEmailIgnoreCase("ana@gamer.cl"))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("marco@gamer.cl"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("Gamer123!"))
                .thenReturn("nueva-password-encriptada");
        when(eventRepository.findAll()).thenReturn(List.of());

        CommandLineRunner runner = initializer.inicializarDatos(
                userRepository, eventRepository, passwordEncoder
        );
        runner.run();

        assertEquals("Usuario Demo", usuarioExistente.getNombre());
        assertEquals("demogamer", usuarioExistente.getUsername());
        assertEquals("nueva-password-encriptada", usuarioExistente.getPassword());
        assertEquals(List.of("ROLE_USER"), usuarioExistente.getRoles());
        assertTrue(usuarioExistente.isNotificaciones());
    }
}
