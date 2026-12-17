package com.rentar;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;

// Mi cuenta por HTTP: tarjetas simuladas, licencia y reserva con pago
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:mi-cuenta-api;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=", "spring.jpa.show-sql=false"})
class MiCuentaApiTest {
    @LocalServerPort int puerto;
    @Autowired ObjectMapper json;
    private final HttpClient http = HttpClient.newHttpClient();

    private HttpResponse<String> enviar(String token, String metodo, String ruta, Object datos) throws Exception {
        var cuerpo = datos == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(datos));
        var pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta))
                .header("Content-Type", "application/json").method(metodo, cuerpo);
        if (token != null) pedido.header("Authorization", "Bearer " + token);
        return http.send(pedido.build(), HttpResponse.BodyHandlers.ofString());
    }
    private String login(String email, String clave) throws Exception {
        var respuesta = enviar(null, "POST", "/api/login", Map.of("email", email, "contrasenia", clave));
        assertThat(respuesta.statusCode()).as(respuesta.body()).isEqualTo(200);
        return json.readTree(respuesta.body()).get("token").asText();
    }
    private Map<String, Object> tarjeta() {
        return new HashMap<>(Map.of("banco", "Galicia", "red", "VISA", "tipo", "CREDITO",
                "titular", "EMA MORANO", "ultimos4", "9999", "vencimiento", "12/99"));
    }
    // Arma el pedido de una reserva online para el cliente logueado
    private Map<String, Object> reserva(String token, long clienteId, int diasDesde, int diasHasta) throws Exception {
        String desde = LocalDate.now().plusDays(diasDesde).toString();
        String hasta = LocalDate.now().plusDays(diasHasta).toString();
        long oficinaId = json.readTree(enviar(token, "GET", "/api/oficinas", null).body()).get(0).get("id").asLong();
        var disponibles = enviar(token, "GET", "/api/vehiculos/disponibles?desde=" + desde + "&hasta=" + hasta
                + "&oficinaOrigenId=" + oficinaId + "&oficinaDestinoId=" + oficinaId, null);
        long vehiculoId = json.readTree(disponibles.body()).get(0).get("id").asLong();
        return new HashMap<>(Map.of("clienteId", clienteId, "oficinaOrigenId", oficinaId,
                "oficinaDestinoId", oficinaId, "fechaDesde", desde, "fechaHasta", hasta,
                "detalles", List.of(Map.of("vehiculoId", vehiculoId, "litrosExtra", 10))));
    }

    @Test
    void elClienteListaAgregaYQuitaSusTarjetas() throws Exception {
        var ema = login("ema@gmail.com", "cliente123");
        var lista = json.readTree(enviar(ema, "GET", "/api/mi-cuenta/medios-pago", null).body());
        assertThat(lista.size()).isEqualTo(2);
        assertThat(lista.get(0).get("ultimos4").asText()).isEqualTo("4821");
        assertThat(lista.get(0).has("persona")).isFalse();

        var creada = enviar(ema, "POST", "/api/mi-cuenta/medios-pago", tarjeta());
        assertThat(creada.statusCode()).as(creada.body()).isEqualTo(201);
        long id = json.readTree(creada.body()).get("id").asLong();
        assertThat(json.readTree(enviar(ema, "GET", "/api/mi-cuenta/medios-pago", null).body()).size()).isEqualTo(3);

        assertThat(enviar(ema, "DELETE", "/api/mi-cuenta/medios-pago/" + id, null).statusCode()).isEqualTo(204);
        assertThat(json.readTree(enviar(ema, "GET", "/api/mi-cuenta/medios-pago", null).body()).size()).isEqualTo(2);
        // Ya dada de baja: no existe mas para el cliente
        assertThat(enviar(ema, "DELETE", "/api/mi-cuenta/medios-pago/" + id, null).statusCode()).isEqualTo(404);
    }

    @Test
    void rechazaNumeroCompletoRedInvalidaYTarjetaVencida() throws Exception {
        var ema = login("ema@gmail.com", "cliente123");
        var completo = tarjeta();
        completo.put("ultimos4", "4111111111111111");
        assertThat(enviar(ema, "POST", "/api/mi-cuenta/medios-pago", completo).statusCode()).isEqualTo(400);
        var red = tarjeta();
        red.put("red", "DINERS");
        assertThat(enviar(ema, "POST", "/api/mi-cuenta/medios-pago", red).statusCode()).isEqualTo(400);
        var vencida = tarjeta();
        vencida.put("vencimiento", "01/20");
        assertThat(enviar(ema, "POST", "/api/mi-cuenta/medios-pago", vencida).statusCode()).isEqualTo(400);
    }

    @Test
    void noSePuedeQuitarLaTarjetaDeOtroCliente() throws Exception {
        var ema = login("ema@gmail.com", "cliente123");
        var martin = login("martin@gmail.com", "cliente123");
        long deMartin = json.readTree(enviar(martin, "GET", "/api/mi-cuenta/medios-pago", null).body()).get(0).get("id").asLong();
        assertThat(enviar(ema, "DELETE", "/api/mi-cuenta/medios-pago/" + deMartin, null).statusCode()).isEqualTo(404);
        assertThat(json.readTree(enviar(martin, "GET", "/api/mi-cuenta/medios-pago", null).body()).size()).isEqualTo(1);
    }

    @Test
    void sinAlquilarNoHayMiCuenta() throws Exception {
        var admin = login("admin@rentar.com.ar", "admin123");
        assertThat(enviar(admin, "GET", "/api/mi-cuenta/medios-pago", null).statusCode()).isEqualTo(403);
        assertThat(enviar(admin, "GET", "/api/mi-cuenta", null).statusCode()).isEqualTo(403);
        assertThat(enviar(null, "GET", "/api/mi-cuenta", null).statusCode()).isEqualTo(401);
    }

    @Test
    void elClienteVeYActualizaSuLicencia() throws Exception {
        var ema = login("ema@gmail.com", "cliente123");
        var cuenta = json.readTree(enviar(ema, "GET", "/api/mi-cuenta", null).body());
        assertThat(cuenta.get("licenciaNumero").asText()).isEqualTo("B-38258469");
        assertThat(cuenta.get("licenciaVencimiento").asText()).isEqualTo("2029-05-01");
        var nueva = enviar(ema, "PUT", "/api/mi-cuenta/licencia", Map.of("numero", "B-38258469", "vencimiento", "2031-01-31"));
        assertThat(nueva.statusCode()).as(nueva.body()).isEqualTo(200);
        assertThat(json.readTree(nueva.body()).get("licenciaVencimiento").asText()).isEqualTo("2031-01-31");
        assertThat(enviar(ema, "PUT", "/api/mi-cuenta/licencia", Map.of("numero", " ", "vencimiento", "2031-01-31")).statusCode())
                .isEqualTo(400);
    }

    @Test
    void reservaConSuTarjetaPeroNoConLaDeOtro() throws Exception {
        var ema = login("ema@gmail.com", "cliente123");
        var martin = login("martin@gmail.com", "cliente123");
        long emaId = json.readTree(enviar(ema, "GET", "/api/mi-cuenta", null).body()).get("id").asLong();
        long deEma = json.readTree(enviar(ema, "GET", "/api/mi-cuenta/medios-pago", null).body()).get(0).get("id").asLong();
        long martinId = json.readTree(enviar(martin, "GET", "/api/mi-cuenta", null).body()).get("id").asLong();

        // Martin intenta pagar con la tarjeta de Ema
        var robada = reserva(martin, martinId, 200, 202);
        robada.put("medioPagoId", deEma);
        assertThat(enviar(martin, "POST", "/api/reservas", robada).statusCode()).isEqualTo(404);

        var propia = reserva(ema, emaId, 200, 202);
        propia.put("medioPagoId", deEma);
        var respuesta = enviar(ema, "POST", "/api/reservas", propia);
        assertThat(respuesta.statusCode()).as(respuesta.body()).isEqualTo(201);
        var medio = json.readTree(respuesta.body()).get("medioPago");
        assertThat(medio.get("ultimos4").asText()).isEqualTo("4821");
    }

    @Test
    void conLaLicenciaVencidaLaReservaDa409() throws Exception {
        var ema = login("ema@gmail.com", "cliente123");
        long emaId = json.readTree(enviar(ema, "GET", "/api/mi-cuenta", null).body()).get("id").asLong();
        // Licencia que vence antes de que termine el alquiler (se restaura al final)
        String vence = LocalDate.now().plusDays(300).toString();
        try {
            assertThat(enviar(ema, "PUT", "/api/mi-cuenta/licencia", Map.of("numero", "B-38258469", "vencimiento", vence))
                    .statusCode()).isEqualTo(200);
            var pedido = reserva(ema, emaId, 400, 402);
            var respuesta = enviar(ema, "POST", "/api/reservas", pedido);
            assertThat(respuesta.statusCode()).as(respuesta.body()).isEqualTo(409);
            assertThat(respuesta.body()).contains("licencia");
        } finally {
            enviar(ema, "PUT", "/api/mi-cuenta/licencia", Map.of("numero", "B-38258469", "vencimiento", "2029-05-01"));
        }
    }
}
