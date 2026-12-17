package com.rentar.configuracion;

import com.rentar.modelo.DetalleReserva;
import com.rentar.modelo.MedioPago;
import com.rentar.modelo.Modelo;
import com.rentar.modelo.Oficina;
import com.rentar.modelo.Persona;
import com.rentar.modelo.Reserva;
import com.rentar.modelo.TipoModelo;
import com.rentar.modelo.Vehiculo;
import com.rentar.repositorio.MedioPagoRepositorio;
import com.rentar.repositorio.ModeloRepositorio;
import com.rentar.repositorio.OficinaRepositorio;
import com.rentar.repositorio.PersonaRepositorio;
import com.rentar.repositorio.ReservaRepositorio;
import com.rentar.repositorio.TipoModeloRepositorio;
import com.rentar.repositorio.VehiculoRepositorio;
import com.rentar.seguridad.servicio.RolServicio;
import com.rentar.seguridad.servicio.UsuarioServicio;
import com.rentar.servicio.precio.CalculadoraPrecio;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// Carga datos de ejemplo la primera vez (si la base esta vacia). Corre despues de CargaRolesIniciales.
//
// Usuarios de prueba:
//   sysadmin@rentar.com.ar / sysadmin123   (SYSADMIN)
//   admin@rentar.com.ar    / admin123      (ADMIN)
//   diego@rentar.com.ar    / vendedor123   (VENDEDOR)
//   lucia@rentar.com.ar    / vendedor123   (VENDEDOR)
//   ema@gmail.com, martin@gmail.com, sofia@gmail.com, juan@gmail.com / cliente123 (CLIENTE)
//
// Las fechas de las reservas se calculan desde el dia en que se levanta la aplicacion,
// asi los reportes del año en curso siempre tienen datos. El historial es coherente con
// UbicacionDeFlota: cada auto esta en la oficina donde se devolvio por ultima vez,
// y sus reservas futuras salen de ahi.
@Component
@Order(2)
@RequiredArgsConstructor
public class CargaDatosIniciales implements CommandLineRunner {

    // Como queda cada reserva de ejemplo
    private enum Estado { DEVUELTA, CANCELADA, PENDIENTE }

    private final RolServicio rolServicio;
    private final UsuarioServicio usuarioServicio;
    private final PersonaRepositorio personaRepositorio;
    private final MedioPagoRepositorio medioPagoRepositorio;
    private final OficinaRepositorio oficinaRepositorio;
    private final TipoModeloRepositorio tipoModeloRepositorio;
    private final ModeloRepositorio modeloRepositorio;
    private final VehiculoRepositorio vehiculoRepositorio;
    private final ReservaRepositorio reservaRepositorio;
    private final CalculadoraPrecio calculadoraPrecio;

    // Primera tarjeta de cada cliente: la usan sus reservas online de ejemplo
    private final Map<Long, MedioPago> primeraTarjeta = new HashMap<>();

    @Override
    public void run(String... args) {
        if (personaRepositorio.count() > 0) {
            return;
        }

        // Personas: empleados y clientes
        persona(2, "Nicolás Herrera", "sysadmin@rentar.com.ar", "1100000001", "Av. Corrientes 1000, CABA", "sysadmin123", "SYSADMIN");
        persona(1, "Valeria Torres", "admin@rentar.com.ar", "1100000000", "Av. Corrientes 1000, CABA", "admin123", "ADMIN");
        Persona diego = persona(30111222, "Diego Sosa", "diego@rentar.com.ar", "1133445566", "Av. Rivadavia 2000, CABA", "vendedor123", "VENDEDOR");
        Persona lucia = persona(31444555, "Lucía Fernández", "lucia@rentar.com.ar", "3514556677", "Bv. San Juan 450, Córdoba", "vendedor123", "VENDEDOR");
        Persona ema = persona(38258469, "Ema Morano", "ema@gmail.com", "1133168094", "Av. Acoyte 300, CABA", "cliente123", "CLIENTE");
        Persona martin = persona(35777888, "Martín Gómez", "martin@gmail.com", "3415667788", "Bv. Oroño 1200, Rosario", "cliente123", "CLIENTE");
        Persona sofia = persona(40123456, "Sofía Ruiz", "sofia@gmail.com", "2614223344", "Av. San Martín 800, Mendoza", "cliente123", "CLIENTE");
        Persona juan = persona(33999000, "Juan Pérez", "juan@gmail.com", "1145678901", "Av. Cabildo 2500, CABA", "cliente123", "CLIENTE");

        // Licencias de conducir (Juan no tiene) y tarjetas simuladas
        licencia(ema, "B-38258469", LocalDate.of(2029, 5, 1));
        licencia(martin, "B-35777888", LocalDate.of(2028, 9, 15));
        licencia(sofia, "B-40123456", LocalDate.of(2027, 3, 10));
        tarjeta(ema, "Galicia", "VISA", "CREDITO", "4821", "12/28");
        tarjeta(ema, "Santander", "MASTERCARD", "DEBITO", "1093", "05/27");
        tarjeta(martin, "BBVA", "VISA", "CREDITO", "7744", "08/28");
        tarjeta(sofia, "Macro", "MASTERCARD", "DEBITO", "3310", "11/27");

        // Oficinas en ciudades de Argentina. La primera es donde arranca la flota original
        Oficina buenosAires = oficina("Buenos Aires", "Av. Corrientes 1200, CABA");
        Oficina cordoba = oficina("Córdoba", "Av. Colón 350, Córdoba");
        Oficina rosario = oficina("Rosario", "Bv. Oroño 1500, Rosario");
        Oficina mendoza = oficina("Mendoza", "Av. San Martín 1100, Mendoza");

        // Catalogo: tipos con su precio por dia y modelos
        TipoModelo auto = tipoModelo("AUTO", "10000");
        TipoModelo camioneta = tipoModelo("CAMIONETA", "18000");
        TipoModelo suv = tipoModelo("SUV", "15000");

        // Modelos y flota: uno por cada foto de frontend/webapp/img/autos (la foto se busca por el nombre del modelo)
        Modelo polo = modelo("Polo", "Volkswagen", auto);
        Modelo tiguan = modelo("Tiguan", "Volkswagen", camioneta);
        Modelo clio = modelo("Clio", "Renault", auto);
        Modelo duster = modelo("Duster", "Renault", suv);
        Modelo sentra = modelo("Sentra", "Nissan", auto);
        Modelo corolla = modelo("Corolla", "Toyota", auto);
        Modelo vento = modelo("Vento", "Volkswagen", auto);
        Modelo corsa = modelo("Corsa", "Opel", auto);
        Modelo leaf = modelo("Leaf", "Nissan", auto);

        // Flota: cada auto en la oficina donde termino su ultima reserva devuelta
        Vehiculo poloAzul = vehiculo("APG023", "azul", 2023, 35, polo, buenosAires);
        Vehiculo tiguanAzul = vehiculo("AE123CD", "azul", 2022, 40, tiguan, buenosAires);
        Vehiculo clioRojo = vehiculo("AF456GH", "rojo", 2023, 30, clio, cordoba);
        Vehiculo dusterBlanca = vehiculo("AG789JK", "blanco", 2024, 38, duster, rosario);
        Vehiculo sentraGris = vehiculo("AD321LM", "plateado", 2021, 25, sentra, cordoba);
        Vehiculo corollaBlanco = vehiculo("AH654NP", "blanco", 2024, 40, corolla, cordoba);
        vehiculo("AI111QR", "gris", 2024, 35, vento, buenosAires);
        vehiculo("AJ222ST", "gris", 2023, 28, corsa, buenosAires);
        vehiculo("AK333UV", "blanco", 2024, 30, leaf, buenosAires);

        // Reservas ya devueltas (historial para los reportes)
        reserva(sofia, diego, buenosAires, buenosAires, -150, -148, Estado.DEVUELTA, poloAzul, tiguanAzul);
        reserva(martin, lucia, cordoba, rosario, -120, -116, Estado.DEVUELTA, clioRojo);
        reserva(martin, null, rosario, rosario, -90, -85, Estado.DEVUELTA, dusterBlanca);
        reserva(ema, lucia, rosario, cordoba, -60, -57, Estado.DEVUELTA, clioRojo);
        reserva(ema, diego, buenosAires, buenosAires, -45, -43, Estado.DEVUELTA, poloAzul);
        reserva(juan, diego, mendoza, cordoba, -30, -26, Estado.DEVUELTA, sentraGris);
        reserva(sofia, lucia, cordoba, cordoba, -10, -8, Estado.DEVUELTA, corollaBlanco);
        reserva(juan, null, buenosAires, buenosAires, -5, -3, Estado.DEVUELTA, tiguanAzul);

        // Una cancelada: no se factura, aparece en el contador de canceladas
        reserva(martin, lucia, rosario, rosario, -20, -18, Estado.CANCELADA, dusterBlanca);

        // Proximas reservas, todavia sin retirar
        reserva(ema, lucia, cordoba, mendoza, 10, 13, Estado.PENDIENTE, clioRojo);
        reserva(sofia, null, rosario, buenosAires, 15, 18, Estado.PENDIENTE, dusterBlanca);
    }

    // Primero la cuenta (app seguridad) y despues la persona, que comparte su id
    private Persona persona(int dni, String nombre, String email, String telefono, String direccion,
                            String contrasenia, String rol) {
        Persona p = new Persona();
        p.setUsuario(usuarioServicio.crear(email, contrasenia, rolServicio.buscarPorNombre(rol)));
        p.setDni(dni);
        p.setNombre(nombre);
        p.setTelefono(telefono);
        p.setDireccion(direccion);
        return personaRepositorio.save(p);
    }

    private void licencia(Persona persona, String numero, LocalDate vencimiento) {
        persona.setLicenciaNumero(numero);
        persona.setLicenciaVencimiento(vencimiento);
        personaRepositorio.save(persona);
    }

    private void tarjeta(Persona persona, String banco, String red, String tipo, String ultimos4, String vencimiento) {
        MedioPago m = new MedioPago();
        m.setPersona(persona);
        m.setBanco(banco);
        m.setRed(red);
        m.setTipo(tipo);
        m.setTitular(persona.getNombre().toUpperCase());
        m.setUltimos4(ultimos4);
        m.setVencimiento(vencimiento);
        primeraTarjeta.putIfAbsent(persona.getId(), medioPagoRepositorio.save(m));
    }

    private Oficina oficina(String zona, String direccion) {
        Oficina o = new Oficina();
        o.setZona(zona);
        o.setDireccion(direccion);
        return oficinaRepositorio.save(o);
    }

    private TipoModelo tipoModelo(String nombre, String precio) {
        TipoModelo t = new TipoModelo();
        t.setNombre(nombre);
        t.setPrecio(new BigDecimal(precio));
        return tipoModeloRepositorio.save(t);
    }

    private Modelo modelo(String nombre, String marca, TipoModelo tipo) {
        Modelo m = new Modelo();
        m.setNombre(nombre);
        m.setMarca(marca);
        m.setTipo(tipo);
        return modeloRepositorio.save(m);
    }

    private Vehiculo vehiculo(String patente, String color, int anio, int litrosNafta, Modelo modelo, Oficina oficina) {
        Vehiculo v = new Vehiculo();
        v.setPatente(patente);
        v.setColor(color);
        v.setAnio(anio);
        v.setLitrosNafta(litrosNafta);
        v.setModelo(modelo);
        v.setOficina(oficina);
        return vehiculoRepositorio.save(v);
    }

    // Arma la reserva igual que ReservaServicio (precio con la CalculadoraPrecio, copia de los datos
    // de cada vehiculo), pero sin sus validaciones: el historial puede tener fechas pasadas.
    // Los dias son relativos a hoy: -10 es hace diez dias, 15 es dentro de quince.
    // vendedor null = reserva online, hecha por el propio cliente.
    private void reserva(Persona cliente, Persona vendedor, Oficina origen, Oficina destino,
                         int desdeDias, int hastaDias, Estado estado, Vehiculo... vehiculos) {
        LocalDate hoy = LocalDate.now();
        LocalDate desde = hoy.plusDays(desdeDias);
        LocalDate hasta = hoy.plusDays(hastaDias);

        Reserva reserva = new Reserva();
        reserva.setCliente(cliente);
        reserva.setVendedor(vendedor);
        // Las online pagan con la primera tarjeta del cliente (si tiene)
        if (vendedor == null) {
            reserva.setMedioPago(primeraTarjeta.get(cliente.getId()));
        }
        reserva.setOficinaOrigen(origen);
        reserva.setOficinaDestino(destino);
        reserva.setFechaDesde(desde);
        reserva.setFechaHasta(hasta);

        BigDecimal total = BigDecimal.ZERO;
        for (Vehiculo vehiculo : vehiculos) {
            DetalleReserva detalle = new DetalleReserva();
            detalle.setVehiculo(vehiculo);
            detalle.setPatente(vehiculo.getPatente());
            detalle.setColor(vehiculo.getColor());
            detalle.setAnio(vehiculo.getAnio());
            detalle.setLitrosNafta(vehiculo.getLitrosNafta());
            detalle.setPrecioAlquiler(calculadoraPrecio.calcular(vehiculo, desde, hasta));
            total = total.add(detalle.getPrecioAlquiler());
            reserva.agregarDetalle(detalle);
        }
        reserva.setPrecioTotal(total);
        reserva.setDevuelto(estado == Estado.DEVUELTA);
        if (estado == Estado.CANCELADA) {
            reserva.setFechaCancelacion(Instant.now());
        }
        reservaRepositorio.save(reserva);
    }
}
