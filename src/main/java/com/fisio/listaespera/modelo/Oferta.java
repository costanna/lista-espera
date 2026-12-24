package com.fisio.listaespera.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class Oferta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Hueco hueco;

    @ManyToOne
    private Paciente paciente;

    @Enumerated(EnumType.STRING)
    private EstadoOferta estado = EstadoOferta.PENDIENTE;

    private LocalDateTime fechaLimite;

    // Solo se puede salir de PENDIENTE
    public void cambiarEstado(EstadoOferta nuevoEstado) {
        if (estado != EstadoOferta.PENDIENTE) {
            throw new IllegalStateException("La oferta ya está cerrada");
        }
        estado = nuevoEstado;
    }

    public Long getId() {
        return id;
    }

    public Hueco getHueco() {
        return hueco;
    }

    public void setHueco(Hueco hueco) {
        this.hueco = hueco;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public EstadoOferta getEstado() {
        return estado;
    }

    public LocalDateTime getFechaLimite() {
        return fechaLimite;
    }

    public void setFechaLimite(LocalDateTime fechaLimite) {
        this.fechaLimite = fechaLimite;
    }
}
