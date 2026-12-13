package com.rentar.frontend.controlador;

import com.rentar.frontend.ClienteBackend;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

// Datos de quien inicio sesion, cambio de contraseña (PATCH) y, para el cliente, su panel:
// tarjetas, licencia, historial de pagos y resumen (todo calculado aca con lo que devuelve el backend)
@WebServlet("/mi-cuenta")
public class MiCuentaServlet extends PantallaServlet {

    @Override
    protected void cargarDatos(HttpServletRequest request) throws ServletException {
        String ok = request.getParameter("ok");
        if (ok != null) {
            request.setAttribute("mensaje", mensajeDe(ok));
        }
        if (UsuarioEnSesion.puede(request, "RESERVA:ALQUILAR")) {
            cargarPanelCliente(request);
        }
    }

    private static String mensajeDe(String accion) {
        switch (accion) {
            case "agregarTarjeta":
                return "Tarjeta agregada";
            case "quitarTarjeta":
                return "Tarjeta quitada";
            case "licencia":
                return "Licencia actualizada";
            default:
                return "La contraseña se cambió correctamente";
        }
    }

    // Trae tarjetas, cuenta e historial y calcula los indicadores del cliente
    private void cargarPanelCliente(HttpServletRequest request) throws ServletException {
        request.setAttribute("mediosPago", ClienteBackend.getLista(request, "/api/mi-cuenta/medios-pago"));
        Map<String, Object> cuenta = ClienteBackend.getObjeto(request, "/api/mi-cuenta");
        request.setAttribute("cuenta", cuenta);

        List<Map<String, Object>> historial = new ArrayList<>(ClienteBackend.getLista(request,
                "/api/reservas?clienteId=" + UsuarioEnSesion.id(request)));
        // Las fechas ISO se ordenan bien como texto: de la mas nueva a la mas vieja
        historial.sort(Comparator.comparing((Map<String, Object> r) -> String.valueOf(r.get("fechaDesde"))).reversed());
        request.setAttribute("historial", historial);

        LocalDate hoy = LocalDate.now();
        double gastadoAnio = 0;
        double gastadoTotal = 0;
        int alquileres = 0;
        long diasManejados = 0;
        Map<String, Object> proxima = null;
        LocalDate fechaProxima = null;
        for (Map<String, Object> reserva : historial) {
            if (reserva.get("fechaCancelacion") != null) {
                continue; // Las canceladas no cuentan
            }
            LocalDate desde = LocalDate.parse(String.valueOf(reserva.get("fechaDesde")));
            LocalDate hasta = LocalDate.parse(String.valueOf(reserva.get("fechaHasta")));
            double total = reserva.get("precioTotal") instanceof Number n ? n.doubleValue() : 0;
            gastadoTotal += total;
            if (desde.getYear() == hoy.getYear()) {
                gastadoAnio += total;
            }
            alquileres++;
            diasManejados += ChronoUnit.DAYS.between(desde, hasta) + 1;
            boolean devuelto = Boolean.TRUE.equals(reserva.get("devuelto"));
            if (!devuelto && !desde.isBefore(hoy) && (fechaProxima == null || desde.isBefore(fechaProxima))) {
                proxima = reserva;
                fechaProxima = desde;
            }
        }
        request.setAttribute("gastadoAnio", gastadoAnio);
        request.setAttribute("gastadoTotal", gastadoTotal);
        request.setAttribute("alquileres", alquileres);
        request.setAttribute("diasManejados", diasManejados);
        request.setAttribute("puntos", (long) (gastadoTotal / 1000));
        if (proxima != null) {
            request.setAttribute("proxima", proxima);
            request.setAttribute("diasParaProxima", ChronoUnit.DAYS.between(hoy, fechaProxima));
        }
        request.setAttribute("estadoLicencia", estadoLicencia(cuenta.get("licenciaVencimiento"), hoy));
    }

    private static String estadoLicencia(Object vencimiento, LocalDate hoy) {
        if (vencimiento == null) {
            return "SIN_CARGAR";
        }
        LocalDate fecha = LocalDate.parse(vencimiento.toString());
        if (fecha.isBefore(hoy)) {
            return "VENCIDA";
        }
        if (ChronoUnit.DAYS.between(hoy, fecha) < 60) {
            return "VENCE_PRONTO";
        }
        return "VIGENTE";
    }

    @Override
    protected String vista() {
        return "mi-cuenta.jsp";
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null) {
            accion = "contrasenia";
        }
        ClienteBackend.Respuesta respuesta;
        switch (accion) {
            case "agregarTarjeta":
                respuesta = ClienteBackend.post(request, "/api/mi-cuenta/medios-pago", Formulario.campos(request,
                        "banco", "red", "tipo", "titular", "ultimos4", "vencimiento"));
                break;
            case "quitarTarjeta":
                respuesta = ClienteBackend.delete(request,
                        "/api/mi-cuenta/medios-pago/" + request.getParameter("id"));
                break;
            case "licencia":
                respuesta = ClienteBackend.put(request, "/api/mi-cuenta/licencia",
                        Formulario.campos(request, "numero", "vencimiento"));
                break;
            default:
                accion = "contrasenia";
                // El backend toma el id del token: cada uno cambia solo su propia contraseña
                respuesta = ClienteBackend.patch(request, "/api/cuenta/contrasenia",
                        Formulario.campos(request, "contraseniaActual", "contraseniaNueva"));
                break;
        }
        responder(respuesta, "/mi-cuenta?ok=" + accion, request, response);
    }
}
