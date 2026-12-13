package com.rentar.repositorio;

import com.rentar.modelo.Oficina;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OficinaRepositorio extends JpaRepository<Oficina, Long> {

    List<Oficina> findByFechaBajaIsNull();

    long countByFechaBajaIsNull();
}
