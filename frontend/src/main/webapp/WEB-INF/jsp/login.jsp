<%@include file="head.jspf" %>
<body>

    <%-- Header sin menu: todavia no hay nadie logueado --%>
    <header class="sx-header">
        <div class="sx-contenedor">
            <%@include file="logo.jspf" %>
            <span class="sx-chico">Español (AR) · $ ARS</span>
        </div>
    </header>

    <%-- Portada: foto de la 9 de Julio, titulo a la izquierda y card blanca para ingresar a la derecha --%>
    <section class="sx-hero-foto">
        <div class="sx-contenedor sx-login">
            <div>
                <h1 class="sx-display">Alquiler de autos en Buenos Aires</h1>
                <p class="sx-subtitulo">Elegí oficina y fechas: te mostramos solo los autos libres, con el precio final.</p>
            </div>

            <div class="sx-buscador">
                <h2 class="sx-h3">Ingresá a tu cuenta</h2>
                <form action="${ctx}/login" method="POST">
                    <div class="sx-campo">
                        <label for="email" class="sx-label">Email</label>
                        <input id="email" name="email" type="email" class="sx-input" placeholder="nombre@correo.com" required>
                    </div>
                    <div class="sx-campo">
                        <label for="contrasenia" class="sx-label">Contraseña</label>
                        <input id="contrasenia" name="contrasenia" type="password" class="sx-input" placeholder="••••••" required>
                    </div>

                    <c:if test="${not empty error}">
                        <div class="sx-mensaje sx-mensaje-error"><c:out value="${error}"/></div>
                    </c:if>

                    <%-- El unico boton azul de la pantalla: la accion principal --%>
                    <button type="submit" class="sx-btn sx-btn-ancho">Ingresar</button>
                </form>
            </div>
        </div>
    </section>

    <%-- Franja de ventajas debajo de la portada --%>
    <div class="sx-ventajas">
        <div class="sx-contenedor">
            <span>Disponibilidad en tiempo real</span>
            <span>Precio final, sin sorpresas</span>
            <span>Retiro y devolución en distintas oficinas</span>
        </div>
    </div>

    <%-- Los tres pasos van primero y en banda azul marino para que se destaquen --%>
    <section class="sx-pasos-banda">
        <div class="sx-contenedor">
            <span class="sx-sobretitulo">Así de fácil</span>
            <h2 class="sx-h2">Reservar lleva tres pasos</h2>
            <div class="sx-pasos">
                <div class="sx-paso"><span class="sx-paso-numero">1</span><h3 class="sx-h3">Buscá</h3><p>Elegí la oficina de retiro, la de devolución y las fechas.</p></div>
                <div class="sx-paso"><span class="sx-paso-numero">2</span><h3 class="sx-h3">Elegí</h3><p>Uno o más autos libres y, si querés, más nafta en el tanque.</p></div>
                <div class="sx-paso"><span class="sx-paso-numero">3</span><h3 class="sx-h3">Manejá</h3><p>Seguí y cancelá tu reserva desde "Mis reservas".</p></div>
            </div>
        </div>
    </section>

    <main class="sx-contenedor sx-principal">

        <%-- Vidriera de la flota: fotos fijas por categoria (los precios reales se ven al buscar) --%>
        <h2 class="sx-h2">Encontrá tu auto en Buenos Aires</h2>
        <div class="sx-categorias">
            <article class="sx-categoria">
                <h3>Volkswagen Polo</h3>
                <span class="sx-texto-gris">o económico similar</span>
                <img src="${ctx}/img/autos/polo.png" alt="Volkswagen Polo azul">
                <div class="sx-chips-auto"><span class="sx-chip-dato">5 asientos</span><span class="sx-chip-dato">Manual</span><span class="sx-chip-dato">A/A</span></div>
                <div class="sx-categoria-pie"><span>✓ Cancelación sin cargo</span><span>✓ Devolución en otra oficina</span></div>
            </article>
            <article class="sx-categoria">
                <h3>Volkswagen Vento</h3>
                <span class="sx-texto-gris">o mediano similar</span>
                <img src="${ctx}/img/autos/vento.png" alt="Volkswagen Vento gris">
                <div class="sx-chips-auto"><span class="sx-chip-dato">5 asientos</span><span class="sx-chip-dato">Automático</span><span class="sx-chip-dato">A/A</span></div>
                <div class="sx-categoria-pie"><span>✓ Cancelación sin cargo</span><span>✓ Devolución en otra oficina</span></div>
            </article>
            <article class="sx-categoria">
                <h3>Renault Duster</h3>
                <span class="sx-texto-gris">o SUV similar</span>
                <img src="${ctx}/img/autos/duster.png" alt="Renault Duster blanca">
                <div class="sx-chips-auto"><span class="sx-chip-dato">5 asientos</span><span class="sx-chip-dato">Manual</span><span class="sx-chip-dato">A/A</span></div>
                <div class="sx-categoria-pie"><span>✓ Cancelación sin cargo</span><span>✓ Devolución en otra oficina</span></div>
            </article>
        </div>

<%@include file="footer.jspf" %>
