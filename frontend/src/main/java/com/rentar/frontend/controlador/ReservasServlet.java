package com.rentar.frontend.controlador;

import com.rentar.frontend.ClienteBackend;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

// Pantalla del vendedor: todas las reservas + reservar para cualquier cliente
@WebServlet(urlPatterns = {"/reservas", "/reservas/devolver", "/reservas/cancelar"})
public class ReservasServlet extends PantallaServlet {

    @Override
    protected void cargarDatos(HttpServletRequest request) throws ServletException {
        if (request.getParameter("ok") != null) {
            request.setAttribute("mensaje", "La reserva se creó correctamente");
        }
        request.setAttribute("reservas", ClienteBackend.getLista(request, "/api/reservas"));
        // La tabla lo usa para ofrecer "Cancelar" solo en las reservas que no empezaron
        request.setAttribute("hoy", LocalDate.now().toString());
        // El formulario de alta solo se arma si puede registrar reservas como vendedor
        // (un rol de solo lectura, como un auditor, ve el listado sin el formulario)
        boolean puedeRegistrar = UsuarioEnSesion.puede(request, "RESERVA:CREAR")
                && UsuarioEnSesion.puede(request, "RESERVA:VENDER");
        request.setAttribute("puedeRegistrar", puedeRegistrar);
        if (puedeRegistrar) {
            // Para el vendedor son solo clientes; la vista ofrece los que pueden alquilar
            request.setAttribute("personas", ClienteBackend.getLista(request, "/api/personas"));
            BuscadorReserva.cargar(request);
        }
    }

    @Override
    protected String vista() {
        return "reservas.jsp";
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Devolver o cancelar: misma forma, cambia la accion al final de la URL
        String ruta = request.getServletPath();
        if (ruta.equals("/reservas/devolver") || ruta.equals("/reservas/cancelar")) {
            String accion = ruta.substring("/reservas/".length());
            ClienteBackend.Respuesta respuesta = ClienteBackend.post(request,
                    "/api/reservas/" + request.getParameter("id") + "/" + accion, Map.of());
            responder(respuesta, "/reservas", request, response);
            return;
        }
        Map<String, Object> datos = BuscadorReserva.datos(request);
        datos.put("clienteId", request.getParameter("clienteId"));
        // El vendedor es siempre quien inicio sesion: no viaja en el formulario, asi no se puede falsificar
        datos.put("vendedorId", UsuarioEnSesion.id(request));
        responder(ClienteBackend.post(request, "/api/reservas", datos), "/reservas?ok", request, response);
    }
}
