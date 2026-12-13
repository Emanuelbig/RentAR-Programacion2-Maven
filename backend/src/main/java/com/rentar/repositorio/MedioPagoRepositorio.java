package com.rentar.repositorio;

import com.rentar.modelo.MedioPago;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedioPagoRepositorio extends JpaRepository<MedioPago, Long> {

    List<MedioPago> findByPersonaIdAndFechaBajaIsNullOrderByIdAsc(Long personaId);

    Optional<MedioPago> findByIdAndPersonaIdAndFechaBajaIsNull(Long id, Long personaId);
}
