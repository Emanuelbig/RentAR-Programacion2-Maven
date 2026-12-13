package com.rentar.modelo;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

// Tarjeta de un cliente. Solo se guardan los ultimos 4 digitos, como en los sistemas
// reales (nunca el numero completo ni el codigo de seguridad): es una simulacion.
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "medio_pago")
@Getter
@Setter
@NoArgsConstructor
public class MedioPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_id", nullable = false)
    private Persona persona;

    private String banco;

    // VISA, MASTERCARD o AMEX
    private String red;

    // DEBITO o CREDITO
    private String tipo;

    private String titular;

    @Column(length = 4)
    private String ultimos4;

    // Formato MM/AA
    private String vencimiento;

    @JsonIgnore
    private Instant fechaCreacion;

    // Baja logica: la tarjeta sigue en la base por las reservas que la usaron
    @JsonIgnore
    private Instant fechaBaja;

    public boolean estaActivo() {
        return fechaBaja == null;
    }

    @PrePersist
    void alCrear() {
        fechaCreacion = Instant.now();
    }
}
