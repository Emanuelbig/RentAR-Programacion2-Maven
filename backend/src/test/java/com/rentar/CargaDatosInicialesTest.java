package com.rentar;

import static org.assertj.core.api.Assertions.assertThat;

import com.rentar.modelo.DetalleReserva;
import com.rentar.modelo.Oficina;
import com.rentar.modelo.Reserva;
import com.rentar.repositorio.OficinaRepositorio;
import com.rentar.repositorio.PersonaRepositorio;
import com.rentar.repositorio.ReservaRepositorio;
import com.rentar.repositorio.VehiculoRepositorio;
import com.rentar.servicio.UbicacionDeFlota;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Los datos de ejemplo que se cargan al levantar la aplicacion con la base vacia
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:carga-inicial;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=", "spring.jpa.show-sql=false"})
@Transactional
class CargaDatosInicialesTest {

    @Autowired PersonaRepositorio personas;
    @Autowired OficinaRepositorio oficinas;
    @Autowired VehiculoRepositorio vehiculos;
    @Autowired ReservaRepositorio reservas;
    @Autowired UbicacionDeFlota ubicacion;

    @Test
    void cargaPersonasOficinasFlotaYReservas() {
        assertThat(personas.count()).isEqualTo(8);
        List<String> ciudades = new ArrayList<>();
        for (Oficina oficina : oficinas.findAll()) {
            ciudades.add(oficina.getZona());
        }
        assertThat(ciudades).containsExactly("Buenos Aires", "Córdoba", "Rosario", "Mendoza");
        assertThat(vehiculos.count()).isEqualTo(9);
        assertThat(reservas.count()).isEqualTo(11);
    }

    @Test
    void cadaReservaPendienteSaleDeLaOficinaDondeVaAEstarElAuto() {
        int pendientes = 0;
        for (Reserva reserva : reservas.findAll()) {
            if (Boolean.TRUE.equals(reserva.getDevuelto()) || reserva.getFechaCancelacion() != null) {
                continue;
            }
            pendientes++;
            for (DetalleReserva detalle : reserva.getDetalles()) {
                Oficina dondeEstara = ubicacion.oficinaEn(detalle.getVehiculo(), reserva.getFechaDesde());
                assertThat(dondeEstara.getId()).as(detalle.getPatente()).isEqualTo(reserva.getOficinaOrigen().getId());
            }
        }
        assertThat(pendientes).isEqualTo(2);
    }
}
