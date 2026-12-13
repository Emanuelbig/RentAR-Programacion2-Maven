package com.rentar.controlador;

import com.rentar.dto.DatosLicencia;
import com.rentar.dto.DatosMedioPago;
import com.rentar.modelo.MedioPago;
import com.rentar.modelo.Persona;
import com.rentar.seguridad.servicio.UsuarioActual;
import com.rentar.servicio.MedioPagoServicio;
import com.rentar.servicio.PersonaServicio;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Datos del cliente logueado: el id sale siempre del token, nunca de la URL
@RestController
@RequestMapping("/api/mi-cuenta")
@RequiredArgsConstructor
public class MiCuentaControlador {

    private final PersonaServicio personaServicio;
    private final MedioPagoServicio medioPagoServicio;
    private final UsuarioActual usuarioActual;

    @GetMapping
    public Persona verMiCuenta() {
        return personaServicio.buscarActiva(usuarioActual.id());
    }

    @PutMapping("/licencia")
    public Persona actualizarLicencia(@Valid @RequestBody DatosLicencia datos) {
        return personaServicio.actualizarLicencia(usuarioActual.id(), datos);
    }

    @GetMapping("/medios-pago")
    public List<MedioPago> listarMediosPago() {
        return medioPagoServicio.listarDe(usuarioActual.id());
    }

    @PostMapping("/medios-pago")
    @ResponseStatus(HttpStatus.CREATED)
    public MedioPago agregarMedioPago(@Valid @RequestBody DatosMedioPago datos) {
        return medioPagoServicio.crear(usuarioActual.id(), datos);
    }

    // Baja logica: responde 204 (sin cuerpo)
    @DeleteMapping("/medios-pago/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarMedioPago(@PathVariable Long id) {
        medioPagoServicio.darDeBaja(usuarioActual.id(), id);
    }
}
