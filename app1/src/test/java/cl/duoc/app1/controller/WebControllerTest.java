package cl.duoc.app1.controller;

import cl.duoc.app1.model.AppUser;
import cl.duoc.app1.model.GamerEvent;
import cl.duoc.app1.repository.AppUserRepository;
import cl.duoc.app1.repository.GamerEventRepository;
import cl.duoc.app1.security.TokenStore;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WebControllerTest {

        @Mock
        private GamerEventRepository gamerEventRepository;

        @Mock
        private AppUserRepository appUserRepository;

        @Test
        void testCargarPaginaInicio() {
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                new TokenStore());

                GamerEvent eventoDestacado = new GamerEvent();
                eventoDestacado.setTitulo("Santiago Gaming Fest");

                GamerEvent eventoProximo = new GamerEvent();
                eventoProximo.setTitulo("Torneo de Esports");

                when(gamerEventRepository
                                .findByDestacadoTrueAndFechaGreaterThanEqualOrderByFechaAsc(any()))
                                .thenReturn(List.of(eventoDestacado));

                when(gamerEventRepository
                                .findByFechaGreaterThanEqualOrderByFechaAsc(any()))
                                .thenReturn(List.of(eventoDestacado, eventoProximo));

                ExtendedModelMap model = new ExtendedModelMap();

                String vista = controller.inicio(model);

                assertEquals("index", vista);
                assertEquals(1, ((List<?>) model.get("destacados")).size());
                assertEquals(2, ((List<?>) model.get("proximos")).size());
        }

        @Test
        void testMostrarPerfilAutenticado() {
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                new TokenStore());

                Authentication auth = mock(Authentication.class);
                when(auth.isAuthenticated()).thenReturn(true);
                when(auth.getName()).thenReturn("demogamer");

                AppUser usuario = new AppUser();
                usuario.setUsername("demogamer");
                usuario.setNombre("Usuario Demo");

                when(appUserRepository.findByUsernameIgnoreCase("demogamer"))
                                .thenReturn(Optional.of(usuario));

                ExtendedModelMap model = new ExtendedModelMap();
                String vista = controller.mostrarPerfil(auth, model);

                assertEquals("perfil", vista);
                assertEquals(usuario, model.get("usuario"));
        }

        @Test
        void testMostrarPerfilSinAutenticar() {
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                new TokenStore());

                ExtendedModelMap model = new ExtendedModelMap();
                String vista = controller.mostrarPerfil(null, model);

                assertEquals("perfil", vista);
                assertFalse(model.containsAttribute("usuario"));
                verify(appUserRepository, never()).findByUsernameIgnoreCase(any());
        }

        @Test
        void testBuscarEventosPorTitulo() {
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                new TokenStore());

                GamerEvent evento = new GamerEvent();
                evento.setTitulo("Santiago Gaming Fest");

                when(gamerEventRepository
                                .findByTituloContainingIgnoreCaseAndFechaGreaterThanEqualOrderByFechaAsc(eq("Santiago"),
                                                any(LocalDate.class)))
                                .thenReturn(List.of(evento));

                ExtendedModelMap model = new ExtendedModelMap();
                String vista = controller.buscarEventos("Santiago", null, null, null, model);

                assertEquals("eventos", vista);
                assertEquals(1, ((List<?>) model.get("eventos")).size());
        }

        @Test
        void testBuscarEventosPorCategoria() {
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                new TokenStore());

                GamerEvent evento = new GamerEvent();
                evento.setCategoria("Esports");

                when(gamerEventRepository
                                .findByCategoriaIgnoreCaseAndFechaGreaterThanEqualOrderByFechaAsc(eq("Esports"),
                                                any(LocalDate.class)))
                                .thenReturn(List.of(evento));

                ExtendedModelMap model = new ExtendedModelMap();
                String vista = controller.buscarEventos(null, "Esports", null, null, model);

                assertEquals("eventos", vista);
                assertEquals(1, ((List<?>) model.get("eventos")).size());
                assertEquals("Esports", model.get("categoriaSeleccionada"));
        }

        @Test
        void testBuscarEventosPorFecha() {
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                new TokenStore());

                LocalDate fechaBuscada = LocalDate.of(2026, 12, 20);
                GamerEvent evento = new GamerEvent();
                evento.setFecha(fechaBuscada);

                when(gamerEventRepository.findByFechaOrderByFechaAsc(fechaBuscada))
                                .thenReturn(List.of(evento));

                ExtendedModelMap model = new ExtendedModelMap();
                String vista = controller.buscarEventos(null, null, fechaBuscada, null, model);

                assertEquals("eventos", vista);
                assertEquals(1, ((List<?>) model.get("eventos")).size());
                assertEquals(fechaBuscada, model.get("fechaSeleccionada"));
        }

        @Test
        void testBuscarEventosPorUbicacion() {
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                new TokenStore());

                GamerEvent evento = new GamerEvent();
                evento.setUbicacion("Valparaíso");

                when(gamerEventRepository.findByUbicacionContainingIgnoreCaseOrderByFechaAsc("Valparaíso"))
                                .thenReturn(List.of(evento));

                ExtendedModelMap model = new ExtendedModelMap();
                String vista = controller.buscarEventos(null, null, null, "Valparaíso", model);

                assertEquals("eventos", vista);
                assertEquals(1, ((List<?>) model.get("eventos")).size());
                assertEquals("Valparaíso", model.get("ubicacionSeleccionada"));
        }

        @Test
        void testBuscarEventosSinFiltros() {
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                new TokenStore());

                when(gamerEventRepository.findByFechaGreaterThanEqualOrderByFechaAsc(any(LocalDate.class)))
                                .thenReturn(List.of(new GamerEvent(), new GamerEvent()));

                ExtendedModelMap model = new ExtendedModelMap();
                String vista = controller.buscarEventos("", "", null, "", model);

                assertEquals("eventos", vista);
                assertEquals(2, ((List<?>) model.get("eventos")).size());
                assertNull(model.get("fechaSeleccionada"));
        }

        @Test
        void testDetalleEventoExistente() {
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                new TokenStore());

                GamerEvent evento = new GamerEvent();
                evento.setTitulo("Feria de Juegos Indie");

                when(gamerEventRepository.findById(1L)).thenReturn(Optional.of(evento));

                ExtendedModelMap model = new ExtendedModelMap();
                RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

                String vista = controller.detalleEvento(1L, model, redirectAttributes);

                assertEquals("detalle-evento", vista);
                assertEquals(evento, model.get("evento"));
        }

        @Test
        void testDetalleEventoNoEncontrado() {
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                new TokenStore());

                when(gamerEventRepository.findById(99L)).thenReturn(Optional.empty());

                ExtendedModelMap model = new ExtendedModelMap();
                RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

                String vista = controller.detalleEvento(99L, model, redirectAttributes);

                assertEquals("redirect:/inicio", vista);
                assertEquals(
                                "El evento seleccionado ya no está disponible.",
                                redirectAttributes.getFlashAttributes().get("alertaPopup"));
        }

        @Test
        void testApiGreeting() {
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                new TokenStore());

                ResponseEntity<String> respuesta = controller.apiGreeting("Ana");

                assertEquals(200, respuesta.getStatusCode().value());
                assertEquals(
                                "¡Hola, Ana! Acceso autorizado con éxito mediante token JWT.",
                                respuesta.getBody());
        }

        @Test
        void testGreetingConUsuarioAutenticadoPorEmail() {
                TokenStore tokenStore = new TokenStore();
                tokenStore.setToken("ana@gamer.cl", "jwt-token-activo");
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                tokenStore);
                Authentication auth = mock(Authentication.class);
                when(auth.isAuthenticated()).thenReturn(true);
                when(auth.getName()).thenReturn("ana@gamer.cl");
                AppUser usuario = new AppUser();
                usuario.setNombre("Ana Gamer");
                when(appUserRepository.findByUsernameIgnoreCase("ana@gamer.cl"))
                                .thenReturn(Optional.empty());
                when(appUserRepository.findByEmailIgnoreCase("ana@gamer.cl"))
                                .thenReturn(Optional.of(usuario));
                try (MockedConstruction mockedRest = mockConstruction(
                                RestTemplate.class,
                                (mockTemplate, context) -> when(mockTemplate.exchange(
                                                eq("http://localhost:8081/api/greetings?name={name}"),
                                                eq(HttpMethod.GET),
                                                any(HttpEntity.class),
                                                eq(String.class),
                                                eq("Ana Gamer"))).thenReturn(ResponseEntity.ok("¡Hola, Ana Gamer!")))) {
                        ExtendedModelMap model = new ExtendedModelMap();
                        String vista = controller.greeting(auth, model);
                        assertEquals("greetings", vista);
                        assertEquals("¡Hola, Ana Gamer!", model.get("name"));
                        assertEquals(1, mockedRest.constructed().size());
                }
        }

        @Test
        void testGreetingSinAutenticarUsaNombrePorDefecto() {
                TokenStore tokenStore = new TokenStore();
                tokenStore.setToken("ana@gamer.cl", "jwt-token-activo");
                WebController controller = new WebController(
                                gamerEventRepository,
                                appUserRepository,
                                tokenStore);
                try (MockedConstruction mockedRest = mockConstruction(
                                RestTemplate.class,
                                (mockTemplate, context) -> when(mockTemplate.exchange(
                                                eq("http://localhost:8081/api/greetings?name={name}"),
                                                eq(HttpMethod.GET),
                                                any(HttpEntity.class),
                                                eq(String.class),
                                                eq("Usuario"))).thenReturn(ResponseEntity.ok("¡Hola, Usuario!")))) {
                        ExtendedModelMap model = new ExtendedModelMap();
                        String vista = controller.greeting(null, model);
                        assertEquals("greetings", vista);
                        assertEquals("¡Hola, Usuario!", model.get("name"));
                }
        }
}