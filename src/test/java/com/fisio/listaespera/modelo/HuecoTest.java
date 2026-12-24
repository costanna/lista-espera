package com.fisio.listaespera.modelo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.Test;

class HuecoTest {

    // 2027-01-04 es lunes
    private boolean leVieneBien(String inicio, DayOfWeek dia, Franja franja) {
        Hueco hueco = new Hueco();
        hueco.setInicio(LocalDateTime.parse(inicio));
        Paciente paciente = new Paciente();
        paciente.setDias(Set.of(dia));
        paciente.setFranjas(Set.of(franja));
        return hueco.leVieneBien(paciente);
    }

    @Test
    void antesDeLasDosEsManana() {
        assertTrue(leVieneBien("2027-01-04T13:59", DayOfWeek.MONDAY, Franja.MANANA));
    }

    @Test
    void alasDosYaEsTarde() {
        assertFalse(leVieneBien("2027-01-04T14:00", DayOfWeek.MONDAY, Franja.MANANA));
        assertTrue(leVieneBien("2027-01-04T14:00", DayOfWeek.MONDAY, Franja.TARDE));
    }

    @Test
    void otroDiaNoLeVieneBien() {
        assertFalse(leVieneBien("2027-01-04T10:00", DayOfWeek.TUESDAY, Franja.MANANA));
    }
}
