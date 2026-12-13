package com.rentar.repositorio;

import com.rentar.modelo.Vehiculo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepositorio extends JpaRepository<Vehiculo, Long> {

    List<Vehiculo> findByFechaBajaIsNull();

    long countByFechaBajaIsNull();

    boolean existsByOficinaIdAndFechaBajaIsNull(Long oficinaId);

    boolean existsByModeloId(Long modeloId);

    boolean existsByPatenteIgnoreCase(String patente);

    boolean existsByPatenteIgnoreCaseAndIdNot(String patente, Long id);
}
