package cl.duoc.app1.repository;

import cl.duoc.app1.model.GamerEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class GamerEventRepositoryTest {

    @Autowired
    private GamerEventRepository repository;

    @Test
    public void testGuardarYBuscarEvento() {
        GamerEvent evento = new GamerEvent();
        evento.setTitulo("Torneo Valorant");
        evento.setCategoria("Esports");
        evento.setFecha(LocalDate.now().plusDays(2));
        evento.setUbicacion("Santiago");
        repository.save(evento);

        List<GamerEvent> encontrados = repository
                .findByTituloContainingIgnoreCaseAndFechaGreaterThanEqualOrderByFechaAsc("valorant", LocalDate.now());

        assertThat(encontrados).isNotEmpty();
        assertThat(encontrados.get(0).getTitulo()).isEqualTo("Torneo Valorant");
        assertThat(encontrados.get(0).getCategoria()).isEqualTo("Esports");
    }

    @Test
    public void testBuscarDestacadosDesdeFecha() {
        String sufijo = UUID.randomUUID().toString();
        LocalDate hoy = LocalDate.now();

        GamerEvent destacadoFuturo = crearEvento("Destacado-" + sufijo, "Gaming", hoy.plusDays(5), "Santiago", true);
        GamerEvent noDestacadoFuturo = crearEvento("Normal-" + sufijo, "Gaming", hoy.plusDays(3), "Santiago", false);
        GamerEvent destacadoPasado = crearEvento("Pasado-" + sufijo, "Gaming", hoy.minusDays(2), "Santiago", true);

        repository.saveAllAndFlush(List.of(destacadoFuturo, noDestacadoFuturo, destacadoPasado));

        List<GamerEvent> resultados = repository
                .findByDestacadoTrueAndFechaGreaterThanEqualOrderByFechaAsc(hoy);

        assertThat(resultados).extracting(GamerEvent::getTitulo)
                .contains("Destacado-" + sufijo)
                .doesNotContain("Normal-" + sufijo, "Pasado-" + sufijo);
    }

    @Test
    public void testBuscarProximosEventosDesdeFecha() {
        String sufijo = UUID.randomUUID().toString();
        LocalDate hoy = LocalDate.now();

        GamerEvent eventoHoy = crearEvento("Hoy-" + sufijo, "Indie", hoy, "Concepción", false);
        GamerEvent eventoManana = crearEvento("Manana-" + sufijo, "Indie", hoy.plusDays(1), "Concepción", false);
        GamerEvent eventoAyer = crearEvento("Ayer-" + sufijo, "Indie", hoy.minusDays(1), "Concepción", false);

        repository.saveAllAndFlush(List.of(eventoManana, eventoHoy, eventoAyer));

        List<GamerEvent> resultados = repository
                .findByFechaGreaterThanEqualOrderByFechaAsc(hoy);

        assertThat(resultados).extracting(GamerEvent::getTitulo)
                .contains("Hoy-" + sufijo, "Manana-" + sufijo)
                .doesNotContain("Ayer-" + sufijo);
    }

    @Test
    public void testBuscarPorCategoriaYFechaIgnorandoMayusculas() {
        String categoriaUnica = "Cat-" + UUID.randomUUID();
        LocalDate hoy = LocalDate.now();

        GamerEvent futuro = crearEvento("Evento Futuro", categoriaUnica, hoy.plusDays(4), "Valparaíso", false);
        GamerEvent pasado = crearEvento("Evento Pasado", categoriaUnica, hoy.minusDays(3), "Valparaíso", false);

        repository.saveAllAndFlush(List.of(futuro, pasado));

        List<GamerEvent> resultados = repository
                .findByCategoriaIgnoreCaseAndFechaGreaterThanEqualOrderByFechaAsc(
                        categoriaUnica.toLowerCase(), hoy);

        assertThat(resultados).hasSize(1);
        assertThat(resultados.get(0).getTitulo()).isEqualTo("Evento Futuro");
    }

    @Test
    public void testBuscarPorUbicacionYFecha() {
        String ubicacionUnica = "Ciudad-" + UUID.randomUUID();
        LocalDate hoy = LocalDate.now();

        GamerEvent futuro = crearEvento("LAN Party", "Gaming", hoy.plusDays(6), ubicacionUnica + " Centro", false);
        GamerEvent pasado = crearEvento("LAN Antigua", "Gaming", hoy.minusDays(6), ubicacionUnica + " Norte", false);

        repository.saveAllAndFlush(List.of(futuro, pasado));

        List<GamerEvent> resultados = repository
                .findByUbicacionContainingIgnoreCaseAndFechaGreaterThanEqualOrderByFechaAsc(
                        ubicacionUnica.toLowerCase(), hoy);

        assertThat(resultados).hasSize(1);
        assertThat(resultados.get(0).getTitulo()).isEqualTo("LAN Party");
    }

    @Test
    public void testBuscarPorFechaExacta() {
        LocalDate fechaExacta = LocalDate.now().plusDays(99);
        String tituloUnico = "Exacto-" + UUID.randomUUID();

        GamerEvent eventoEnFecha = crearEvento(tituloUnico, "Esports", fechaExacta, "Temuco", true);
        GamerEvent eventoOtroDia = crearEvento("Otro-" + UUID.randomUUID(), "Esports", fechaExacta.plusDays(1), "Temuco", true);

        repository.saveAllAndFlush(List.of(eventoEnFecha, eventoOtroDia));

        List<GamerEvent> resultados = repository.findByFechaOrderByFechaAsc(fechaExacta);

        assertThat(resultados).extracting(GamerEvent::getTitulo)
                .contains(tituloUnico)
                .doesNotContain(eventoOtroDia.getTitulo());
    }

    @Test
    public void testBuscarPorUbicacionSinFiltroDeFecha() {
        String ubicacionUnica = "Zona-" + UUID.randomUUID();
        LocalDate hoy = LocalDate.now();

        GamerEvent eventoPasado = crearEvento("Pasado", "Indie", hoy.minusDays(10), ubicacionUnica, false);
        GamerEvent eventoFuturo = crearEvento("Futuro", "Indie", hoy.plusDays(10), ubicacionUnica, false);

        repository.saveAllAndFlush(List.of(eventoFuturo, eventoPasado));

        List<GamerEvent> resultados = repository
                .findByUbicacionContainingIgnoreCaseOrderByFechaAsc(ubicacionUnica.toLowerCase());

        assertThat(resultados).hasSize(2);
        assertThat(resultados).extracting(GamerEvent::getTitulo)
                .containsExactly("Pasado", "Futuro");
    }

    private GamerEvent crearEvento(String titulo, String categoria, LocalDate fecha, String ubicacion, boolean destacado) {
        GamerEvent evento = new GamerEvent();
        evento.setTitulo(titulo);
        evento.setCategoria(categoria);
        evento.setFecha(fecha);
        evento.setUbicacion(ubicacion);
        evento.setDestacado(destacado);
        return evento;
    }
}
