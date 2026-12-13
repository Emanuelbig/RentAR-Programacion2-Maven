package com.rentar.servicio;

import com.rentar.dto.DatosMedioPago;
import com.rentar.excepcion.DatosInvalidosExcepcion;
import com.rentar.excepcion.RecursoNoEncontradoExcepcion;
import com.rentar.modelo.MedioPago;
import com.rentar.repositorio.MedioPagoRepositorio;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Tarjetas simuladas de cada cliente: solo se guardan los ultimos 4 digitos
@Service
@RequiredArgsConstructor
public class MedioPagoServicio {

    private final MedioPagoRepositorio medioPagoRepositorio;
    private final PersonaServicio personaServicio;

    public List<MedioPago> listarDe(Long personaId) {
        return medioPagoRepositorio.findByPersonaIdAndFechaBajaIsNullOrderByIdAsc(personaId);
    }

    @Transactional
    public MedioPago crear(Long personaId, DatosMedioPago datos) {
        // La tarjeta vale hasta el ultimo dia del mes que dice MM/AA
        YearMonth vence = YearMonth.of(2000 + Integer.parseInt(datos.vencimiento().substring(3)),
                Integer.parseInt(datos.vencimiento().substring(0, 2)));
        if (vence.isBefore(YearMonth.now())) {
            throw new DatosInvalidosExcepcion("La tarjeta está vencida");
        }
        MedioPago medio = new MedioPago();
        medio.setPersona(personaServicio.buscarActiva(personaId));
        medio.setBanco(datos.banco().trim());
        medio.setRed(datos.red());
        medio.setTipo(datos.tipo());
        medio.setTitular(datos.titular().trim());
        medio.setUltimos4(datos.ultimos4());
        medio.setVencimiento(datos.vencimiento());
        return medioPagoRepositorio.save(medio);
    }

    // Baja logica: las reservas viejas siguen mostrando con que tarjeta se pagaron
    @Transactional
    public void darDeBaja(Long personaId, Long id) {
        buscarActivoDe(personaId, id).setFechaBaja(Instant.now());
    }

    public MedioPago buscarActivoDe(Long personaId, Long id) {
        return medioPagoRepositorio.findByIdAndPersonaIdAndFechaBajaIsNull(id, personaId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("el medio de pago", id));
    }
}
