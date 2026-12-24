package com.fisio.listaespera.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class OfertaTest {

    @Test
    void unaOfertaCerradaNoCambiaDeEstado() {
        Oferta oferta = new Oferta();
        oferta.cambiarEstado(EstadoOferta.RECHAZADA);

        assertThrows(IllegalStateException.class, () -> oferta.cambiarEstado(EstadoOferta.ACEPTADA));
        assertEquals(EstadoOferta.RECHAZADA, oferta.getEstado());
    }
}
