package com.fisio.listaespera.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class Hueco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime inicio;

    // null significa que el hueco está libre
    @ManyToOne
    private Paciente paciente;

    public boolean leVieneBien(Paciente candidato) {
        Franja franja = Franja.TARDE;
        if (inicio.getHour() < 14) {
            franja = Franja.MANANA;
        }
        boolean diaBueno = candidato.getDias().contains(inicio.getDayOfWeek());
        boolean franjaBuena = candidato.getFranjas().contains(franja);
        return diaBueno && franjaBuena;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }
}
