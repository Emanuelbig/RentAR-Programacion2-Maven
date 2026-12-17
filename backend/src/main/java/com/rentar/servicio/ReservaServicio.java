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

    // Se lee como una receta: validar, armar los detalles, chequear al cliente y guardar.
    // Cada paso es un metodo con nombre; el orden de las validaciones es el de siempre.
    @Transactional
    public Reserva crear(NuevaReserva datos) {
        validarFechas(datos.fechaDesde(), datos.fechaHasta());
        List<DetalleReserva> detalles = armarDetalles(datos);
        Persona cliente = clienteHabilitado(datos.clienteId(), datos.fechaHasta());

        Reserva reserva = new Reserva();
        reserva.setCliente(cliente);
        reserva.setMedioPago(medioPagoDe(cliente, datos.medioPagoId()));
        reserva.setVendedor(vendedorDe(datos.vendedorId()));
        detalles.forEach(reserva::agregarDetalle);
        reserva.setOficinaOrigen(oficinaServicio.buscarActiva(datos.oficinaOrigenId()));
        reserva.setOficinaDestino(oficinaServicio.buscarActiva(datos.oficinaDestinoId()));
        reserva.setFechaDesde(datos.fechaDesde());
        reserva.setFechaHasta(datos.fechaHasta());
        reserva.setPrecioTotal(totalDe(detalles));
        reserva.setDevuelto(false);
        return reservaRepositorio.save(reserva);
    }

    private void validarFechas(LocalDate fechaDesde, LocalDate fechaHasta) {
        if (fechaHasta.isBefore(fechaDesde)) {
            throw new DatosInvalidosExcepcion("La fecha de fin no puede ser anterior a la de inicio");
        }
    }

    // Un detalle por vehiculo pedido, sin repetir vehiculos
    private List<DetalleReserva> armarDetalles(NuevaReserva datos) {
        if (datos.detalles() == null || datos.detalles().isEmpty()) {
            throw new DatosInvalidosExcepcion("La reserva debe incluir al menos un vehiculo");
        }
        Set<Long> ids = new HashSet<>();
        List<DetalleReserva> detalles = new ArrayList<>();
        for (NuevoDetalleReserva pedido : datos.detalles()) {
            if (pedido == null || pedido.vehiculoId() == null) {
                throw new DatosInvalidosExcepcion("Cada detalle debe indicar el vehiculo");
            }
            if (!ids.add(pedido.vehiculoId())) {
                throw new DatosInvalidosExcepcion("Un vehiculo no puede repetirse en la misma reserva");
            }
            detalles.add(detalleDe(pedido, datos));
        }
        return detalles;
    }

    // El vehiculo tiene que estar libre en esas fechas y en la oficina de retiro (la misma regla que el buscador).
    // El detalle guarda una copia de patente, color y año, y el precio de ese momento.
    private DetalleReserva detalleDe(NuevoDetalleReserva pedido, NuevaReserva datos) {
        Vehiculo vehiculo = vehiculoServicio.buscarActivo(pedido.vehiculoId());
        ubicacionDeFlota.exigirDisponible(vehiculo, datos.fechaDesde(), datos.fechaHasta(),
                datos.oficinaOrigenId(), datos.oficinaDestinoId());
        DetalleReserva detalle = new DetalleReserva();
        detalle.setVehiculo(vehiculo);
        detalle.setPatente(vehiculo.getPatente());
        detalle.setColor(vehiculo.getColor());
        detalle.setAnio(vehiculo.getAnio());
        detalle.setLitrosNafta(litrosDe(vehiculo, pedido.litrosExtra()));
        detalle.setPrecioAlquiler(calculadoraPrecio.calcular(vehiculo, datos.fechaDesde(), datos.fechaHasta()));
        return detalle;
    }

    // Lo que ya tiene el tanque mas lo que se pide cargar: el auto no puede salir vacio ni pasarse del tanque
    private int litrosDe(Vehiculo vehiculo, Integer litrosExtra) {
        int extra = litrosExtra == null ? 0 : litrosExtra;
        if (extra < 0) {
            throw new DatosInvalidosExcepcion("Los litros a cargar no pueden ser negativos");
        }
        int lugarEnElTanque = Vehiculo.TANQUE_LITROS - vehiculo.getLitrosNafta();
        if (extra > lugarEnElTanque) {
            throw new DatosInvalidosExcepcion("Al vehiculo " + vehiculo.getPatente()
                    + " le entran hasta " + lugarEnElTanque + " litros mas");
        }
        int total = vehiculo.getLitrosNafta() + extra;
        if (total == 0) {
            throw new DatosInvalidosExcepcion("El vehiculo " + vehiculo.getPatente()
                    + " no tiene nafta: indica cuantos litros cargar");
        }
        return total;
    }

    // Activo, con permiso para alquilar y con la licencia vigente hasta el ultimo dia del alquiler
    private Persona clienteHabilitado(Long clienteId, LocalDate fechaHasta) {
        Persona cliente = personaServicio.buscarActiva(clienteId);
        exigirCapacidad(cliente, Accion.ALQUILAR, "cliente");
        if (cliente.getLicenciaVencimiento() != null && cliente.getLicenciaVencimiento().isBefore(fechaHasta)) {
            throw new ConflictoExcepcion("La licencia de conducir del cliente vence antes de terminar el alquiler");
        }
        return cliente;
    }

    // Opcional: la tarjeta tiene que ser del mismo cliente y estar activa
    private MedioPago medioPagoDe(Persona cliente, Long medioPagoId) {
        return medioPagoId == null ? null : medioPagoServicio.buscarActivoDe(cliente.getId(), medioPagoId);
    }

    // Sin vendedor es una reserva online, hecha por el mismo cliente
    private Persona vendedorDe(Long vendedorId) {
        if (vendedorId == null) {
            return null;
        }
        Persona vendedor = personaServicio.buscarActiva(vendedorId);
        exigirCapacidad(vendedor, Accion.VENDER, "vendedor");
        return vendedor;
    }

    private static BigDecimal totalDe(List<DetalleReserva> detalles) {
        return detalles.stream().map(DetalleReserva::getPrecioAlquiler).reduce(BigDecimal.ZERO, BigDecimal::add);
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
