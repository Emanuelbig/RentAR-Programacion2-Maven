package com.rentar.servicio;

import com.rentar.dto.NuevaReserva;
import com.rentar.dto.NuevoDetalleReserva;
import com.rentar.modelo.DetalleReserva;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import com.rentar.excepcion.ConflictoExcepcion;
import com.rentar.excepcion.DatosInvalidosExcepcion;
import com.rentar.excepcion.RecursoNoEncontradoExcepcion;
import com.rentar.modelo.MedioPago;
import com.rentar.modelo.Persona;
import com.rentar.seguridad.modelo.Accion;
import com.rentar.seguridad.modelo.Recurso;
import com.rentar.modelo.Reserva;
import com.rentar.modelo.Vehiculo;
import com.rentar.repositorio.ReservaRepositorio;
import com.rentar.servicio.precio.CalculadoraPrecio;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservaServicio {

    private final ReservaRepositorio reservaRepositorio;
    private final PersonaServicio personaServicio;
    private final MedioPagoServicio medioPagoServicio;
    private final VehiculoServicio vehiculoServicio;
    private final OficinaServicio oficinaServicio;
    private final CalculadoraPrecio calculadoraPrecio;
    private final UbicacionDeFlota ubicacionDeFlota;

    public List<Reserva> listar() {
        return reservaRepositorio.findAll();
    }

    public List<Reserva> listarDeCliente(Long clienteId) {
        return reservaRepositorio.findByClienteId(clienteId);
    }

    @Transactional
    public Reserva crear(NuevaReserva datos) {
        LocalDate fechaDesde = datos.fechaDesde();
        LocalDate fechaHasta = datos.fechaHasta();

        if (fechaHasta.isBefore(fechaDesde)) {
            throw new DatosInvalidosExcepcion("La fecha de fin no puede ser anterior a la de inicio");
        }

        if (datos.detalles() == null || datos.detalles().isEmpty()) {
            throw new DatosInvalidosExcepcion("La reserva debe incluir al menos un vehiculo");
        }
        Set<Long> ids = new HashSet<>();
        List<DetalleReserva> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (NuevoDetalleReserva pedido : datos.detalles()) {
            if (pedido == null || pedido.vehiculoId() == null || pedido.litrosNafta() == null
                    || pedido.litrosNafta() < 0) {
                throw new DatosInvalidosExcepcion("Cada detalle debe indicar vehiculo y litros no negativos");
            }
            if (!ids.add(pedido.vehiculoId())) {
                throw new DatosInvalidosExcepcion("Un vehiculo no puede repetirse en la misma reserva");
            }
            Vehiculo vehiculo = vehiculoServicio.buscarActivo(pedido.vehiculoId());
            // Libre en esas fechas y en la oficina de retiro (la misma regla que el buscador)
            ubicacionDeFlota.exigirDisponible(vehiculo, fechaDesde, fechaHasta,
                    datos.oficinaOrigenId(), datos.oficinaDestinoId());
            DetalleReserva detalle = new DetalleReserva();
            detalle.setVehiculo(vehiculo);
            detalle.setPatente(vehiculo.getPatente());
            detalle.setColor(vehiculo.getColor());
            detalle.setAnio(vehiculo.getAnio());
            detalle.setLitrosNafta(pedido.litrosNafta());
            detalle.setPrecioAlquiler(calculadoraPrecio.calcular(vehiculo, fechaDesde, fechaHasta));
            total = total.add(detalle.getPrecioAlquiler());
            detalles.add(detalle);
        }

        Persona cliente = personaServicio.buscarActiva(datos.clienteId());
        exigirCapacidad(cliente, Accion.ALQUILAR, "cliente");
        // Licencia vencida antes de devolver el auto: no se puede alquilar
        if (cliente.getLicenciaVencimiento() != null && cliente.getLicenciaVencimiento().isBefore(fechaHasta)) {
            throw new ConflictoExcepcion("La licencia de conducir del cliente vence antes de terminar el alquiler");
        }
        MedioPago medioPago = null;
        if (datos.medioPagoId() != null) {
            medioPago = medioPagoServicio.buscarActivoDe(cliente.getId(), datos.medioPagoId());
        }
        // Sin vendedor es una reserva online, hecha por el mismo cliente
        Persona vendedor = null;
        if (datos.vendedorId() != null) {
            vendedor = personaServicio.buscarActiva(datos.vendedorId());
            exigirCapacidad(vendedor, Accion.VENDER, "vendedor");
        }

        Reserva reserva = new Reserva();
        reserva.setCliente(cliente);
        reserva.setMedioPago(medioPago);
        reserva.setVendedor(vendedor);
        detalles.forEach(reserva::agregarDetalle);
        reserva.setOficinaOrigen(oficinaServicio.buscarActiva(datos.oficinaOrigenId()));
        reserva.setOficinaDestino(oficinaServicio.buscarActiva(datos.oficinaDestinoId()));
        reserva.setFechaDesde(fechaDesde);
        reserva.setFechaHasta(fechaHasta);
        reserva.setPrecioTotal(total);
        reserva.setDevuelto(false);
        return reservaRepositorio.save(reserva);
    }

    // La devolucion es conjunta: todos los vehiculos quedan en la oficina de destino
    @Transactional
    public Reserva devolver(Long id) {
        Reserva reserva = buscar(id);
        if (Boolean.TRUE.equals(reserva.getDevuelto())) {
            return reserva;
        }
        if (reserva.getFechaCancelacion() != null) {
            throw new ConflictoExcepcion("La reserva " + id + " esta cancelada, no se puede devolver");
        }
        reserva.setDevuelto(true);
        reserva.getDetalles().forEach(detalle ->
                detalle.getVehiculo().setOficina(reserva.getOficinaDestino()));
        return reservaRepositorio.save(reserva);
    }

    public Reserva buscar(Long id) {
        Reserva reserva = reservaRepositorio.findById(id).orElse(null);
        if (reserva == null) {
            throw new RecursoNoEncontradoExcepcion("la reserva", id);
        }
        return reserva;
    }

    // Se puede cancelar mientras no se haya retirado el auto: ni devuelta ni empezada.
    // Quien puede cancelar cual (vendedor: cualquiera, cliente: las suyas) lo controla ReservaControlador
    @Transactional
    public Reserva cancelar(Long id) {
        Reserva reserva = buscar(id);
        if (reserva.getFechaCancelacion() != null) {
            throw new ConflictoExcepcion("La reserva " + id + " ya estaba cancelada");
        }
        if (Boolean.TRUE.equals(reserva.getDevuelto())) {
            throw new ConflictoExcepcion("La reserva " + id + " ya fue devuelta, no se puede cancelar");
        }
        if (!reserva.getFechaDesde().isAfter(LocalDate.now())) {
            throw new ConflictoExcepcion("La reserva " + id + " ya empezo, no se puede cancelar");
        }
        reserva.setFechaCancelacion(Instant.now());
        return reservaRepositorio.save(reserva);
    }

    private void exigirCapacidad(Persona persona, Accion capacidad, String papel) {
        if (!persona.puede(Recurso.RESERVA, capacidad)) {
            throw new DatosInvalidosExcepcion(persona.getNombre() + " no puede figurar como " + papel
                    + " de una reserva: su rol " + persona.getRol().getNombre()
                    + " no tiene el permiso " + Recurso.RESERVA + ":" + capacidad);
        }
    }
}
