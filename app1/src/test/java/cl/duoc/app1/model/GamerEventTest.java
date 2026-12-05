package cl.duoc.app1.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class GamerEventTest {

    @Test
    void testSetTituloYGetTitulo() {

        // Arrange
        GamerEvent evento = new GamerEvent();

        // Act
        evento.setTitulo("Santiago Gaming Fest");

        // Assert
        assertEquals("Santiago Gaming Fest", evento.getTitulo());
    }

    @Test
    void testValoresPorDefecto() {
        GamerEvent evento = new GamerEvent();

        assertNull(evento.getId());
        assertNull(evento.getTitulo());
        assertNull(evento.getDescripcion());
        assertNull(evento.getCategoria());
        assertNull(evento.getFecha());
        assertNull(evento.getHora());
        assertNull(evento.getUbicacion());
        assertNull(evento.getDireccion());
        assertNull(evento.getOrganizadores());
        assertFalse(evento.isEstacionamiento());
        assertFalse(evento.isLocomocion());
        assertFalse(evento.isComidas());
        assertFalse(evento.isAlojamiento());
        assertNull(evento.getExpositores());
        assertFalse(evento.isDestacado());
    }

    @Test
    void testSettersYGettersCompletos() {
        GamerEvent evento = new GamerEvent();
        LocalDate fecha = LocalDate.of(2026, 12, 20);
        LocalTime hora = LocalTime.of(10, 30);

        evento.setDescripcion("Encuentro gamer con torneos y actividades.");
        evento.setCategoria("Gaming");
        evento.setFecha(fecha);
        evento.setHora(hora);
        evento.setUbicacion("Santiago");
        evento.setDireccion("Centro de eventos, Santiago, Chile");
        evento.setOrganizadores("Comunidad Gamer Chile");
        evento.setEstacionamiento(true);
        evento.setLocomocion(true);
        evento.setComidas(true);
        evento.setAlojamiento(true);
        evento.setExpositores("Creadores de contenido y equipos de esports.");
        evento.setDestacado(true);

        assertEquals("Encuentro gamer con torneos y actividades.", evento.getDescripcion());
        assertEquals("Gaming", evento.getCategoria());
        assertEquals(fecha, evento.getFecha());
        assertEquals(hora, evento.getHora());
        assertEquals("Santiago", evento.getUbicacion());
        assertEquals("Centro de eventos, Santiago, Chile", evento.getDireccion());
        assertEquals("Comunidad Gamer Chile", evento.getOrganizadores());
        assertTrue(evento.isEstacionamiento());
        assertTrue(evento.isLocomocion());
        assertTrue(evento.isComidas());
        assertTrue(evento.isAlojamiento());
        assertEquals("Creadores de contenido y equipos de esports.", evento.getExpositores());
        assertTrue(evento.isDestacado());
    }
}
