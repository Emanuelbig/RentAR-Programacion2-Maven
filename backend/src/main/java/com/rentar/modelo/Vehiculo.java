package com.rentar.modelo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "vehiculo")
@Getter
@Setter
@NoArgsConstructor
public class Vehiculo {

    // Capacidad del tanque: la misma para toda la flota
    public static final int TANQUE_LITROS = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String patente;

    private String color;
    private int anio;

    // Nafta que tiene hoy en el tanque. El default es para los autos que ya estaban en la base
    @Column(nullable = false)
    @ColumnDefault("30")
    private int litrosNafta;

    private Instant fechaCreacion;
    private Instant fechaBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modelo_id", nullable = false)
    private Modelo modelo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oficina_id", nullable = false)
    private Oficina oficina;

    // Baja logica: el vehiculo sigue en la base (por sus reservas) pero no se alquila mas
    public boolean estaActivo() {
        return fechaBaja == null;
    }

    @PrePersist
    void alCrear() {
        fechaCreacion = Instant.now();
    }
}
