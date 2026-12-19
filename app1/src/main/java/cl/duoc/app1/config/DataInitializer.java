package cl.duoc.app1.config;

import cl.duoc.app1.model.AppUser;
import cl.duoc.app1.model.GamerEvent;
import cl.duoc.app1.repository.AppUserRepository;
import cl.duoc.app1.repository.GamerEventRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner inicializarDatos(
            AppUserRepository userRepository,
            GamerEventRepository eventRepository,
            @Lazy PasswordEncoder passwordEncoder) {

        return args -> {

            crearOActualizarUsuario(
                    userRepository,
                    passwordEncoder,
                    "Admin Portal",
                    "admin@gamer.cl",
                    "admingamer",
                    "Gamer123!",
                    List.of("ROLE_ADMIN", "ROLE_USER"));

            crearOActualizarUsuario(
                    userRepository,
                    passwordEncoder,
                    "Usuario Demo",
                    "demo@gamer.cl",
                    "demogamer",
                    "Gamer123!",
                    List.of("ROLE_USER"));

            crearOActualizarUsuario(
                    userRepository,
                    passwordEncoder,
                    "Ana Gamer",
                    "ana@gamer.cl",
                    "anagamer",
                    "Gamer123!",
                    List.of("ROLE_USER"));

            crearOActualizarUsuario(
                    userRepository,
                    passwordEncoder,
                    "Marco Gamer",
                    "marco@gamer.cl",
                    "marcogamer",
                    "Gamer123!",
                    List.of("ROLE_USER"));

            Map<String, GamerEvent> eventosExistentes = new HashMap<>();
            eventRepository.findAll().forEach(evento ->
                    eventosExistentes.put(evento.getTitulo().toLowerCase(), evento));

            GamerEvent evento1 = crearOActualizarEvento(
                    eventosExistentes.get("santiago gaming fest"),
                    "Santiago Gaming Fest",
                    "Encuentro gamer con torneos, concursos, "
                            + "juegos competitivos y actividades para la comunidad.",
                    "Gaming",
                    15,
                    LocalTime.of(10, 0),
                    "Santiago",
                    "Centro de eventos, Santiago, Chile",
                    "Comunidad Gamer Chile",
                    true,
                    true,
                    true,
                    false,
                    "Creadores de contenido, equipos de esports "
                            + "y tiendas especializadas.",
                    true);

            GamerEvent evento2 = crearOActualizarEvento(
                    eventosExistentes.get("torneo de esports"),
                    "Torneo de Esports",
                    "Competencia de videojuegos con inscripción "
                            + "para equipos y jugadores individuales.",
                    "Esports",
                    25,
                    LocalTime.of(12, 0),
                    "Valparaíso",
                    "Recinto de competencias, Valparaíso, Chile",
                    "Esports Chile",
                    true,
                    true,
                    true,
                    true,
                    "Jugadores profesionales y comentaristas.",
                    true);

            GamerEvent evento3 = crearOActualizarEvento(
                    eventosExistentes.get("feria de juegos indie"),
                    "Feria de Juegos Indie",
                    "Exhibición de videojuegos independientes, "
                            + "demostraciones y charlas con desarrolladores.",
                    "Indie",
                    40,
                    LocalTime.of(11, 0),
                    "Concepción",
                    "Centro cultural, Concepción, Chile",
                    "Desarrollo Indie Chile",
                    false,
                    true,
                    true,
                    false,
                    "Estudios independientes y desarrolladores locales.",
                    false);

            eventRepository.saveAll(List.of(evento1, evento2, evento3));
        };
    }

    private GamerEvent crearOActualizarEvento(
            GamerEvent evento,
            String titulo,
            String descripcion,
            String categoria,
            int diasDesdeHoy,
            LocalTime hora,
            String ubicacion,
            String direccion,
            String organizadores,
            boolean estacionamiento,
            boolean locomocion,
            boolean comidas,
            boolean alojamiento,
            String expositores,
            boolean destacado) {

        GamerEvent eventoActualizado = evento != null ? evento : new GamerEvent();
        eventoActualizado.setTitulo(titulo);
        eventoActualizado.setDescripcion(descripcion);
        eventoActualizado.setCategoria(categoria);
        eventoActualizado.setFecha(LocalDate.now().plusDays(diasDesdeHoy));
        eventoActualizado.setHora(hora);
        eventoActualizado.setUbicacion(ubicacion);
        eventoActualizado.setDireccion(direccion);
        eventoActualizado.setOrganizadores(organizadores);
        eventoActualizado.setEstacionamiento(estacionamiento);
        eventoActualizado.setLocomocion(locomocion);
        eventoActualizado.setComidas(comidas);
        eventoActualizado.setAlojamiento(alojamiento);
        eventoActualizado.setExpositores(expositores);
        eventoActualizado.setDestacado(destacado);
        return eventoActualizado;
    }

    private void crearOActualizarUsuario(
            AppUserRepository repository,
            PasswordEncoder encoder,
            String nombre,
            String email,
            String username,
            String password,
            List<String> roles) {

        AppUser usuario = repository.findByEmailIgnoreCase(email)
                .orElseGet(AppUser::new);

        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setUsername(username);
        usuario.setPassword(encoder.encode(password));
        usuario.setRoles(new java.util.ArrayList<>(roles));
        usuario.setNotificaciones(true);

        repository.save(usuario);

        System.out.println("Usuario de prueba configurado: " + email);
        System.out.println("Contraseña válida: "
                + encoder.matches(password, usuario.getPassword()));
    }
}