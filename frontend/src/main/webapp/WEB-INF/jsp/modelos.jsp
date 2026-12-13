<%@include file="header.jspf" %>

        <h1 class="sx-h2">Catálogo</h1>
        <%@include file="catalogo-pestanias.jspf" %>

        <div class="sx-abm">
            <%-- El mismo formulario sirve para alta y para edicion (si hay "editando") --%>
            <%-- Formulario de alta (puedeCrear) o de edicion (puedeEditar): lo calcula PantallaServlet
                 segun el recurso de la pantalla. Igual decide el backend: esto evita mostrar lo que no se puede usar --%>
            <c:if test="${(empty editando and puedeCrear) or (not empty editando and puedeEditar)}">
            <details class="sx-desplegable" id="formulario" ${empty editando ? '' : 'open'}>
                <summary class="sx-btn">${empty editando ? '+ Nuevo modelo' : 'Editar modelo'}</summary>
            <div class="sx-panel">
                <h2 class="sx-panel-titulo">${empty editando ? 'Nuevo modelo' : 'Editar modelo'}</h2>
                <form action="${ctx}/modelos" method="POST">
                    <input type="hidden" name="id" value="${editando.id}">
                    <div class="sx-campo">
                        <label for="marca" class="sx-label">Marca</label>
                        <input id="marca" name="marca" value="${fn:escapeXml(editando.marca)}" placeholder="Fiat" class="sx-input" required>
                    </div>
                    <div class="sx-campo">
                        <label for="nombre" class="sx-label">Modelo</label>
                        <input id="nombre" name="nombre" value="${fn:escapeXml(editando.nombre)}" placeholder="Polo" class="sx-input" required>
                    </div>
                    <div class="sx-campo">
                        <label for="tipoId" class="sx-label">Tipo</label>
                        <select id="tipoId" name="tipoId" class="sx-select">
                            <c:forEach var="tipo" items="${tipos}">
                                <option value="${tipo.id}" ${tipo.id == editando.tipo.id ? 'selected' : ''}>
                                    <c:out value="${tipo.nombre}"/> ($ <fmt:formatNumber value="${tipo.precio}" maxFractionDigits="0"/> por día)
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <button type="submit" class="sx-btn sx-btn-ancho">Guardar</button>
                    <c:if test="${not empty editando}">
                        <a href="${ctx}/modelos" class="sx-btn sx-btn-claro sx-btn-ancho">Cancelar</a>
                    </c:if>
                </form>
            </div>
            </details>
            </c:if>

            <%-- Selector de vista: sin JavaScript. Por defecto cards; ?vista=tabla muestra la tabla --%>
            <nav class="sx-selector-vista">
                <span class="sx-texto-gris">Ver como</span>
                <a href="${ctx}/modelos?vista=tabla" class="sx-chip ${param.vista == 'tabla' ? 'sx-chip-activo' : ''}">Tabla</a>
                <a href="${ctx}/modelos" class="sx-chip ${param.vista != 'tabla' ? 'sx-chip-activo' : ''}">Cards</a>
            </nav>

            <c:choose>
            <c:when test="${param.vista != 'tabla'}">
                <div class="sx-categorias">
                    <c:forEach var="modelo" items="${modelos}">
                        <%-- La foto sale del nombre del modelo (ej: "Polo" -> img/autos/polo.png); si no hay, una generica --%>
                        <c:set var="foto" value="${fn:toLowerCase(fn:replace(modelo.nombre, ' ', '-'))}" />
                        <article class="sx-categoria">
                            <span class="sx-etiqueta"><c:out value="${modelo.tipo.nombre}"/></span>
                            <h3><c:out value="${modelo.marca} ${modelo.nombre}"/></h3>
                            <img src="${ctx}/img/autos/${fn:escapeXml(foto)}.png" alt="<c:out value='${modelo.marca} ${modelo.nombre}'/>"
                                 onerror="this.onerror = null; this.src = '${ctx}/img/autos/generico.png'">
                            <div>
                                <span class="sx-precio">$ <fmt:formatNumber value="${modelo.tipo.precio}" maxFractionDigits="0"/></span>
                                <span class="sx-texto-gris">por día</span>
                            </div>
                            <div class="sx-categoria-pie">
                                <div class="sx-acciones">
                                    <c:if test="${puedeEditar}"><a href="${ctx}/modelos?editar=${modelo.id}#formulario" class="sx-btn sx-btn-chico sx-btn-borde">Editar</a></c:if>
                                    <c:if test="${puedeEliminar}">
                                    <form action="${ctx}/modelos/baja" method="POST" onsubmit="return confirm('¿Eliminar este modelo?')">
                                        <input type="hidden" name="id" value="${modelo.id}">
                                        <button class="sx-btn sx-btn-chico sx-btn-peligro">Eliminar</button>
                                    </form>
                                    </c:if>
                                </div>
                            </div>
                        </article>
                    </c:forEach>
                </div>
                <c:if test="${empty modelos}">
                    <div class="sx-panel sx-texto-gris">No hay modelos cargados</div>
                </c:if>
            </c:when>
            <c:otherwise>
            <div class="sx-tabla-caja">
                <table class="sx-tabla">
                    <thead>
                        <tr><th>#</th><th>Marca</th><th>Modelo</th><th>Tipo</th><th>Precio por día</th><th></th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="modelo" items="${modelos}">
                            <tr>
                                <td>${modelo.id}</td>
                                <td class="sx-negrita"><c:out value="${modelo.marca}"/></td>
                                <td><c:out value="${modelo.nombre}"/></td>
                                <td><span class="sx-etiqueta"><c:out value="${modelo.tipo.nombre}"/></span></td>
                                <%-- El precio viene del tipo: se cambia en la otra pestaña --%>
                                <td class="sx-sin-corte">$ <fmt:formatNumber value="${modelo.tipo.precio}" maxFractionDigits="0"/></td>
                                <td>
                                    <div class="sx-acciones">
                                        <c:if test="${puedeEditar}"><a href="${ctx}/modelos?vista=tabla&editar=${modelo.id}#formulario" class="sx-btn sx-btn-chico sx-btn-borde">Editar</a></c:if>
                                        <%-- Solo se puede si nadie lo usa: si no, el backend responde con el motivo --%>
                                        <c:if test="${puedeEliminar}">
                                        <form action="${ctx}/modelos/baja" method="POST" onsubmit="return confirm('¿Eliminar este modelo?')">
                                            <input type="hidden" name="id" value="${modelo.id}">
                                            <button class="sx-btn sx-btn-chico sx-btn-peligro">Eliminar</button>
                                        </form>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty modelos}">
                            <tr><td colspan="6" class="sx-vacio">No hay modelos cargados</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
            </c:otherwise>
            </c:choose>
        </div>

<%@include file="footer.jspf" %>
