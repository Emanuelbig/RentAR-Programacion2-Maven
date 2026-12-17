<%@include file="header.jspf" %>

        <h1 class="sx-h2">Vehículos</h1>

        <div class="sx-abm">
            <%-- El mismo formulario sirve para alta y para edicion (si hay "editando") --%>
            <%-- Formulario de alta (puedeCrear) o de edicion (puedeEditar): lo calcula PantallaServlet
                 segun el recurso de la pantalla. Igual decide el backend: esto evita mostrar lo que no se puede usar --%>
            <c:if test="${(empty editando and puedeCrear) or (not empty editando and puedeEditar)}">
            <details class="sx-desplegable" id="formulario" ${empty editando ? '' : 'open'}>
                <summary class="sx-btn">${empty editando ? '+ Nuevo vehículo' : 'Editar vehículo'}</summary>
            <div class="sx-panel">
                <h2 class="sx-panel-titulo">${empty editando ? 'Nuevo vehículo' : 'Editar vehículo'}</h2>
                <form action="${ctx}/vehiculos" method="POST">
                    <input type="hidden" name="id" value="${editando.id}">
                    <div class="sx-campo">
                        <label for="patente" class="sx-label">Patente</label>
                        <input id="patente" name="patente" value="${fn:escapeXml(editando.patente)}" placeholder="AB123CD" class="sx-input" required>
                    </div>
                    <div class="sx-campo">
                        <label for="color" class="sx-label">Color</label>
                        <input id="color" name="color" value="${fn:escapeXml(editando.color)}" class="sx-input" required>
                    </div>
                    <div class="sx-campo">
                        <label for="anio" class="sx-label">Año</label>
                        <input id="anio" name="anio" value="${editando.anio}" type="number" min="1950" class="sx-input" required>
                    </div>
                    <div class="sx-campo">
                        <label for="litrosNafta" class="sx-label">Nafta en el tanque (litros)</label>
                        <input id="litrosNafta" name="litrosNafta" value="${editando.litrosNafta}" type="number" min="0" max="50" class="sx-input" required>
                    </div>
                    <div class="sx-campo">
                        <label for="modeloId" class="sx-label">Modelo</label>
                        <span class="sx-chico">¿No está? Cargalo en <a href="${ctx}/modelos">Catálogo</a>.</span>
                        <select id="modeloId" name="modeloId" class="sx-select">
                            <c:forEach var="modelo" items="${modelos}">
                                <option value="${modelo.id}" ${modelo.id == editando.modelo.id ? 'selected' : ''}>
                                    <c:out value="${modelo.marca} ${modelo.nombre} (${modelo.tipo.nombre})"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="sx-campo">
                        <label for="oficinaId" class="sx-label">Oficina</label>
                        <select id="oficinaId" name="oficinaId" class="sx-select">
                            <c:forEach var="oficina" items="${oficinas}">
                                <option value="${oficina.id}" ${oficina.id == editando.oficina.id ? 'selected' : ''}><c:out value="${oficina.zona}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <button type="submit" class="sx-btn sx-btn-ancho">Guardar</button>
                    <c:if test="${not empty editando}">
                        <a href="${ctx}/vehiculos" class="sx-btn sx-btn-claro sx-btn-ancho">Cancelar</a>
                    </c:if>
                </form>
            </div>
            </details>
            </c:if>

            <%-- Selector de vista: sin JavaScript. Por defecto cards; ?vista=tabla muestra la tabla --%>
            <nav class="sx-selector-vista">
                <span class="sx-texto-gris">Ver como</span>
                <a href="${ctx}/vehiculos?vista=tabla" class="sx-chip ${param.vista == 'tabla' ? 'sx-chip-activo' : ''}">Tabla</a>
                <a href="${ctx}/vehiculos" class="sx-chip ${param.vista != 'tabla' ? 'sx-chip-activo' : ''}">Cards</a>
            </nav>

            <c:choose>
            <c:when test="${param.vista != 'tabla'}">
                <div class="sx-categorias">
                    <c:forEach var="vehiculo" items="${vehiculos}">
                        <%-- La foto sale del nombre del modelo (ej: "Polo" -> img/autos/polo.png); si no hay, una generica --%>
                        <c:set var="foto" value="${fn:toLowerCase(fn:replace(vehiculo.modelo.nombre, ' ', '-'))}" />
                        <article class="sx-categoria">
                            <span class="sx-etiqueta"><c:out value="${vehiculo.modelo.tipo.nombre}"/></span>
                            <h3><c:out value="${vehiculo.modelo.marca} ${vehiculo.modelo.nombre}"/></h3>
                            <img src="${ctx}/img/autos/${fn:escapeXml(foto)}.png" alt="<c:out value='${vehiculo.modelo.marca} ${vehiculo.modelo.nombre}'/>"
                                 onerror="this.onerror = null; this.src = '${ctx}/img/autos/generico.png'">
                            <div class="sx-chips-auto">
                                <span class="sx-chip-dato sx-negrita"><c:out value="${vehiculo.patente}"/></span>
                                <span class="sx-chip-dato"><c:out value="${vehiculo.color}"/></span>
                                <span class="sx-chip-dato">${vehiculo.anio}</span>
                                <span class="sx-chip-dato">⛽ ${vehiculo.litrosNafta} L</span>
                            </div>
                            <p class="sx-texto-gris">Está en <c:out value="${vehiculo.oficina.zona}"/></p>
                            <div class="sx-categoria-pie">
                                <div class="sx-acciones">
                                    <c:if test="${puedeEditar}"><a href="${ctx}/vehiculos?editar=${vehiculo.id}#formulario" class="sx-btn sx-btn-chico sx-btn-borde">Editar</a></c:if>
                                    <c:if test="${puedeEliminar}">
                                    <form action="${ctx}/vehiculos/baja" method="POST" onsubmit="return confirm('¿Dar de baja este vehículo?')">
                                        <input type="hidden" name="id" value="${vehiculo.id}">
                                        <button class="sx-btn sx-btn-chico sx-btn-peligro">Dar de baja</button>
                                    </form>
                                    </c:if>
                                </div>
                            </div>
                        </article>
                    </c:forEach>
                </div>
                <c:if test="${empty vehiculos}">
                    <div class="sx-panel sx-texto-gris">No hay vehículos cargados</div>
                </c:if>
            </c:when>
            <c:otherwise>
            <div class="sx-tabla-caja">
                <table class="sx-tabla">
                    <thead>
                        <tr><th>#</th><th>Patente</th><th>Modelo</th><th>Tipo</th><th>Color</th><th>Año</th><th>Nafta</th><th>Oficina</th><th></th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="vehiculo" items="${vehiculos}">
                            <tr>
                                <td>${vehiculo.id}</td>
                                <td class="sx-negrita sx-sin-corte"><c:out value="${vehiculo.patente}"/></td>
                                <td><c:out value="${vehiculo.modelo.marca} ${vehiculo.modelo.nombre}"/></td>
                                <td><span class="sx-etiqueta"><c:out value="${vehiculo.modelo.tipo.nombre}"/></span></td>
                                <td><c:out value="${vehiculo.color}"/></td>
                                <td>${vehiculo.anio}</td>
                                <td class="sx-sin-corte">${vehiculo.litrosNafta} L</td>
                                <td class="sx-texto-gris"><c:out value="${vehiculo.oficina.zona}"/></td>
                                <td>
                                    <div class="sx-acciones">
                                        <c:if test="${puedeEditar}"><a href="${ctx}/vehiculos?vista=tabla&editar=${vehiculo.id}#formulario" class="sx-btn sx-btn-chico sx-btn-borde">Editar</a></c:if>
                                        <c:if test="${puedeEliminar}">
                                        <form action="${ctx}/vehiculos/baja" method="POST" onsubmit="return confirm('¿Dar de baja este vehículo?')">
                                            <input type="hidden" name="id" value="${vehiculo.id}">
                                            <button class="sx-btn sx-btn-chico sx-btn-peligro">Dar de baja</button>
                                        </form>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty vehiculos}">
                            <tr><td colspan="9" class="sx-vacio">No hay vehículos cargados</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
            </c:otherwise>
            </c:choose>
        </div>

<%@include file="footer.jspf" %>
