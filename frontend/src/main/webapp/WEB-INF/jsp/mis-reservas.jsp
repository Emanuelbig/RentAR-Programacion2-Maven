<%@include file="header.jspf" %>

        <h1 class="sx-h2">Mis reservas</h1>

        <div class="sx-tabla-caja">
            <table class="sx-tabla">
                <thead>
                    <tr>
                        <th>#</th><th>Vehículos</th><th>Desde</th><th>Hasta</th>
                        <th>Origen → Destino</th><th class="sx-derecha">Total</th><th>Estado</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="reserva" items="${reservas}">
                        <tr>
                            <td>${reserva.id}</td>
                            <td>
                                <c:forEach var="detalle" items="${reserva.detalles}">
                                    <%-- Marca y modelo arriba; abajo la patente y lo que se cobro por ese auto --%>
                                    <div class="sx-detalle-auto">
                                        <span class="sx-negrita"><c:out value="${detalle.vehiculo.modelo.marca} ${detalle.vehiculo.modelo.nombre}"/></span>
                                        <span class="sx-texto-gris sx-sin-corte"><c:out value="${detalle.patente}"/> · <c:out value="${detalle.color}"/>
                                            · $ <fmt:formatNumber value="${detalle.precioAlquiler}" maxFractionDigits="0"/> · <c:out value="${detalle.litrosNafta}"/> L</span>
                                    </div>
                                </c:forEach>
                            </td>
                            <td class="sx-sin-corte">${reserva.fechaDesde}</td>
                            <td class="sx-sin-corte">${reserva.fechaHasta}</td>
                            <td class="sx-texto-gris"><c:out value="${reserva.oficinaOrigen.zona}"/> → <c:out value="${reserva.oficinaDestino.zona}"/></td>
                            <td class="sx-derecha sx-negrita sx-sin-corte">$ <fmt:formatNumber value="${reserva.precioTotal}" maxFractionDigits="0"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty reserva.fechaCancelacion}">
                                        <span class="sx-etiqueta">Cancelada</span>
                                    </c:when>
                                    <c:when test="${reserva.devuelto}">
                                        <span class="sx-etiqueta sx-etiqueta-ok">Devuelto</span>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="sx-acciones">
                                            <%-- Si todavia no empezo esta "Reservada"; si ya empezo, "En curso" --%>
                                            <span class="sx-etiqueta sx-etiqueta-alerta">${reserva.fechaDesde > hoy ? 'Reservada' : 'En curso'}</span>
                                            <%-- Cancelar solo si todavia no empezo (las fechas ISO se comparan como texto) --%>
                                            <c:if test="${reserva.fechaDesde > hoy}">
                                                <form action="${ctx}/mis-reservas/cancelar" method="POST" onsubmit="return confirm('¿Cancelar esta reserva?')">
                                                    <input type="hidden" name="id" value="${reserva.id}">
                                                    <button class="sx-btn sx-btn-chico sx-btn-peligro">Cancelar</button>
                                                </form>
                                            </c:if>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty reservas}">
                        <tr><td colspan="7" class="sx-vacio">Todavía no tenés reservas</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>

<%@include file="footer.jspf" %>
