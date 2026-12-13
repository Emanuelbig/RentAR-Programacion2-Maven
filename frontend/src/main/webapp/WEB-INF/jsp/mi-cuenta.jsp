<%@include file="header.jspf" %>

        <h1 class="sx-h2">Mi cuenta</h1>

        <c:if test="${usuario.permisos.contains('RESERVA:ALQUILAR')}">
            <%-- Indicadores del cliente (no cuentan las reservas canceladas) --%>
            <div class="sx-grilla sx-indicadores">
                <div class="sx-stat">
                    <div class="sx-stat-numero sx-stat-chico">$ <fmt:formatNumber value="${gastadoAnio}" maxFractionDigits="0"/></div>
                    <div class="sx-texto-gris">Gastado este año</div>
                </div>
                <div class="sx-stat">
                    <div class="sx-stat-numero sx-stat-chico">${alquileres}</div>
                    <div class="sx-texto-gris">Alquileres</div>
                </div>
                <div class="sx-stat">
                    <div class="sx-stat-numero sx-stat-chico">${diasManejados}</div>
                    <div class="sx-texto-gris">Días manejados</div>
                </div>
                <div class="sx-stat">
                    <div class="sx-stat-numero sx-stat-chico">${puntos}</div>
                    <div class="sx-texto-gris">RentAR Puntos</div>
                </div>
            </div>

            <%-- Proximo alquiler --%>
            <div class="sx-panel sx-separado">
                <h2 class="sx-panel-titulo">Próximo alquiler</h2>
                <c:choose>
                    <c:when test="${proxima != null}">
                        <c:set var="modelo" value="${proxima.detalles[0].vehiculo.modelo}" />
                        <c:set var="foto" value="${fn:toLowerCase(fn:replace(modelo.nombre, ' ', '-'))}" />
                        <article class="sx-card-auto">
                            <img src="${ctx}/img/autos/${fn:escapeXml(foto)}.png" alt="<c:out value='${modelo.marca} ${modelo.nombre}'/>"
                                 onerror="this.onerror = null; this.src = '${ctx}/img/autos/generico.png'">
                            <div>
                                <h3 class="sx-h3 sx-titulo-auto"><c:out value="${modelo.marca} ${modelo.nombre}"/></h3>
                                <div>
                                    <c:choose>
                                        <c:when test="${diasParaProxima == 0}"><span class="sx-etiqueta sx-etiqueta-alerta">Es hoy</span></c:when>
                                        <c:otherwise><span class="sx-etiqueta sx-etiqueta-alerta">Faltan ${diasParaProxima} días</span></c:otherwise>
                                    </c:choose>
                                </div>
                                <p>Del ${proxima.fechaDesde} al ${proxima.fechaHasta}</p>
                                <span class="sx-texto-gris">Retirás en <c:out value="${proxima.oficinaOrigen.zona}"/> · devolvés en <c:out value="${proxima.oficinaDestino.zona}"/></span>
                            </div>
                            <div class="sx-precio-auto">
                                <span class="sx-texto-gris">Total</span>
                                <div class="sx-precio">$ <fmt:formatNumber value="${proxima.precioTotal}" maxFractionDigits="0"/></div>
                                <a href="${ctx}/mis-reservas">Mis reservas</a>
                            </div>
                        </article>
                    </c:when>
                    <c:otherwise>
                        <p class="sx-texto-gris">No tenés alquileres próximos</p>
                        <a href="${ctx}/reservar" class="sx-btn">Reservar</a>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="sx-mitades sx-separado">
                <%-- Medios de pago --%>
                <div class="sx-panel">
                    <h2 class="sx-panel-titulo">Medios de pago</h2>
                    <div class="sx-tarjetas">
                        <c:forEach var="medio" items="${mediosPago}">
                            <div>
                                <div class="sx-tarjeta sx-banco-${fn:replace(fn:toLowerCase(medio.banco), 'ó', 'o')}">
                                    <div class="sx-tarjeta-fila">
                                        <strong><c:out value="${medio.banco}"/></strong>
                                        <span>${medio.tipo == 'CREDITO' ? 'Crédito' : 'Débito'}</span>
                                    </div>
                                    <div class="sx-tarjeta-numero">•••• <c:out value="${medio.ultimos4}"/></div>
                                    <div class="sx-tarjeta-fila">
                                        <div>
                                            <div><c:out value="${medio.titular}"/></div>
                                            <div>Vence <c:out value="${medio.vencimiento}"/></div>
                                        </div>
                                        <strong><c:out value="${medio.red}"/></strong>
                                    </div>
                                </div>
                                <form action="${ctx}/mi-cuenta" method="POST" onsubmit="return confirm('¿Quitar esta tarjeta?')">
                                    <input type="hidden" name="accion" value="quitarTarjeta">
                                    <input type="hidden" name="id" value="${medio.id}">
                                    <button class="sx-btn sx-btn-chico sx-btn-peligro">Quitar</button>
                                </form>
                            </div>
                        </c:forEach>
                        <c:if test="${empty mediosPago}">
                            <p class="sx-texto-gris">Todavía no cargaste ninguna tarjeta</p>
                        </c:if>
                    </div>

                    <details class="sx-desplegable sx-separado">
                        <summary class="sx-btn sx-btn-borde">+ Agregar tarjeta</summary>
                        <form action="${ctx}/mi-cuenta" method="POST">
                            <input type="hidden" name="accion" value="agregarTarjeta">
                            <div class="sx-campo">
                                <label for="banco" class="sx-label">Banco</label>
                                <select id="banco" name="banco" class="sx-select" required>
                                    <option>Galicia</option><option>Santander</option><option>BBVA</option>
                                    <option>Macro</option><option>Nación</option><option>Brubank</option>
                                </select>
                            </div>
                            <div class="sx-campo">
                                <label for="red" class="sx-label">Red</label>
                                <select id="red" name="red" class="sx-select" required>
                                    <option value="VISA">Visa</option>
                                    <option value="MASTERCARD">Mastercard</option>
                                    <option value="AMEX">American Express</option>
                                </select>
                            </div>
                            <div class="sx-campo">
                                <label for="tipo" class="sx-label">Tipo</label>
                                <select id="tipo" name="tipo" class="sx-select" required>
                                    <option value="CREDITO">Crédito</option>
                                    <option value="DEBITO">Débito</option>
                                </select>
                            </div>
                            <div class="sx-campo">
                                <label for="titular" class="sx-label">Titular</label>
                                <input id="titular" name="titular" type="text" class="sx-input" required>
                            </div>
                            <div class="sx-campo">
                                <label for="ultimos4" class="sx-label">Últimos 4 dígitos</label>
                                <input id="ultimos4" name="ultimos4" type="text" maxlength="4" inputmode="numeric"
                                       pattern="\d{4}" class="sx-input" required>
                            </div>
                            <div class="sx-campo">
                                <label for="vencimientoTarjeta" class="sx-label">Vencimiento</label>
                                <input id="vencimientoTarjeta" name="vencimiento" type="text" placeholder="MM/AA"
                                       pattern="(0[1-9]|1[0-2])/\d{2}" class="sx-input" required>
                            </div>
                            <button type="submit" class="sx-btn sx-btn-ancho">Agregar</button>
                        </form>
                    </details>
                    <p class="sx-texto-gris sx-separado">Es una simulación: nunca se pide ni se guarda el número completo de la tarjeta.</p>
                </div>

                <%-- Licencia de conducir --%>
                <div class="sx-panel">
                    <h2 class="sx-panel-titulo">Licencia de conducir</h2>
                    <p>
                        <c:choose>
                            <c:when test="${estadoLicencia == 'VIGENTE'}"><span class="sx-etiqueta sx-etiqueta-ok">Vigente</span></c:when>
                            <c:when test="${estadoLicencia == 'VENCE_PRONTO'}"><span class="sx-etiqueta sx-etiqueta-alerta">Vence pronto</span></c:when>
                            <c:when test="${estadoLicencia == 'VENCIDA'}"><span class="sx-etiqueta sx-etiqueta-error">Vencida</span></c:when>
                            <c:otherwise><span class="sx-etiqueta">Sin cargar</span></c:otherwise>
                        </c:choose>
                    </p>
                    <c:if test="${estadoLicencia != 'SIN_CARGAR'}">
                        <dl class="sx-ficha">
                            <dt>Número</dt><dd><c:out value="${cuenta.licenciaNumero}"/></dd>
                            <dt>Vencimiento</dt><dd><c:out value="${cuenta.licenciaVencimiento}"/></dd>
                        </dl>
                    </c:if>
                    <form action="${ctx}/mi-cuenta" method="POST">
                        <input type="hidden" name="accion" value="licencia">
                        <div class="sx-campo">
                            <label for="numero" class="sx-label">Número de licencia</label>
                            <input id="numero" name="numero" type="text" maxlength="20" class="sx-input"
                                   value="${fn:escapeXml(cuenta.licenciaNumero)}" required>
                        </div>
                        <div class="sx-campo">
                            <label for="vencimientoLicencia" class="sx-label">Vencimiento</label>
                            <input id="vencimientoLicencia" name="vencimiento" type="date" class="sx-input"
                                   value="${fn:escapeXml(cuenta.licenciaVencimiento)}" required>
                        </div>
                        <button type="submit" class="sx-btn sx-btn-ancho">Actualizar licencia</button>
                    </form>
                </div>
            </div>

            <%-- Historial de pagos --%>
            <h2 class="sx-h3 sx-separado">Historial de pagos</h2>
            <div class="sx-tabla-caja">
                <table class="sx-tabla">
                    <thead>
                        <tr>
                            <th>Fecha</th><th>Autos</th><th>Recorrido</th><th>Medio de pago</th>
                            <th class="sx-derecha">Monto</th><th>Estado</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="reserva" items="${historial}">
                            <c:set var="cancelada" value="${not empty reserva.fechaCancelacion}" />
                            <tr>
                                <td class="sx-sin-corte">${reserva.fechaDesde} → ${reserva.fechaHasta}</td>
                                <td>
                                    <c:forEach var="detalle" items="${reserva.detalles}">
                                        <div class="sx-sin-corte"><c:out value="${detalle.patente}"/></div>
                                    </c:forEach>
                                </td>
                                <td class="sx-texto-gris"><c:out value="${reserva.oficinaOrigen.zona}"/> → <c:out value="${reserva.oficinaDestino.zona}"/></td>
                                <td class="sx-sin-corte">
                                    <c:choose>
                                        <c:when test="${reserva.medioPago != null}"><c:out value="${reserva.medioPago.banco}"/> •••• <c:out value="${reserva.medioPago.ultimos4}"/></c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="sx-derecha sx-negrita sx-sin-corte">
                                    <c:choose>
                                        <c:when test="${cancelada}"><s>$ <fmt:formatNumber value="${reserva.precioTotal}" maxFractionDigits="0"/></s></c:when>
                                        <c:otherwise>$ <fmt:formatNumber value="${reserva.precioTotal}" maxFractionDigits="0"/></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${cancelada}"><span class="sx-etiqueta">No se cobró</span></c:when>
                                        <c:otherwise><span class="sx-etiqueta sx-etiqueta-ok">Cobrado</span></c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty historial}">
                            <tr><td colspan="6" class="sx-vacio">Todavía no tenés pagos</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </c:if>

        <div class="sx-mitades sx-separado">
            <div class="sx-panel">
                <h2 class="sx-panel-titulo">Mis datos</h2>
                <dl class="sx-ficha">
                    <dt>Nombre</dt><dd><c:out value="${usuario.nombre}"/></dd>
                    <dt>Dirección</dt><dd><c:out value="${usuario.direccion}"/></dd>
                    <dt>Email</dt><dd><c:out value="${usuario.email}"/></dd>
                    <dt>Rol</dt><dd><c:out value="${usuario.rol}"/></dd>
                    <dt>Permisos</dt>
                    <dd>
                        <c:forEach var="permiso" items="${usuario.permisos}">
                            <span class="sx-etiqueta"><c:out value="${permiso}"/></span>
                        </c:forEach>
                    </dd>
                </dl>
            </div>

            <div class="sx-panel">
                <h2 class="sx-panel-titulo">Cambiar contraseña</h2>
                <form action="${ctx}/mi-cuenta" method="POST">
                    <input type="hidden" name="accion" value="contrasenia">
                    <div class="sx-campo">
                        <label for="contraseniaActual" class="sx-label">Contraseña actual</label>
                        <input id="contraseniaActual" name="contraseniaActual" type="password" class="sx-input" required>
                    </div>
                    <div class="sx-campo">
                        <label for="contraseniaNueva" class="sx-label">Contraseña nueva</label>
                        <input id="contraseniaNueva" name="contraseniaNueva" type="password" minlength="6" class="sx-input" required>
                    </div>
                    <button type="submit" class="sx-btn sx-btn-ancho">Cambiar</button>
                </form>
            </div>
        </div>

<%@include file="footer.jspf" %>
