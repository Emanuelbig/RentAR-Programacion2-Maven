<%@include file="header.jspf" %>

        <%-- Pantalla del cliente: se reserva a su nombre, sin vendedor --%>
        <c:set var="accionReserva" value="/reservar" />
        <c:set var="elegirCliente" value="${false}" />

        <%-- Portada con la foto de la 9 de Julio y el buscador azul marino encima --%>
        <section class="sx-hero-foto sx-hero-redondeado">
            <div class="sx-hero-interior">
                <h1 class="sx-display">Reservá tu auto en Buenos Aires</h1>
                <p class="sx-subtitulo">Elegí dónde lo retirás, dónde lo devolvés y las fechas.</p>
                <%@include file="reserva-buscador.jspf" %>
            </div>
        </section>

        <%@include file="reserva-vehiculos.jspf" %>

<%@include file="footer.jspf" %>
