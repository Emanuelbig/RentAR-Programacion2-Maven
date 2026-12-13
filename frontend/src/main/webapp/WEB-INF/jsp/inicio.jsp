<%@include file="header.jspf" %>

        <h1 class="sx-h2">Hola, <c:out value="${usuario.nombre}"/></h1>
        <p class="sx-texto-gris">¿Qué querés hacer hoy?</p>

        <%-- Una card por modulo. La lista (segun los permisos del rol) la arma Modulo.java y la
             comparte con el carrusel de las pantallas. Igual la decision real la toma el backend --%>
        <div class="sx-modulos">
            <c:forEach var="modulo" items="${modulos}">
                <a href="${ctx}${modulo.ruta}" class="sx-modulo ${modulo.ruta == '/reservar' ? 'sx-modulo-destacado' : ''}">
                    <div class="sx-modulo-cabecera">
                        <span class="sx-modulo-icono">${modulo.icono}</span>
                        <c:if test="${not empty modulo.dato}">
                            <span class="sx-modulo-dato">${resumen[modulo.dato]}<small>${modulo.datoTexto}</small></span>
                        </c:if>
                    </div>
                    <h3>${modulo.nombre}</h3>
                    <p>${modulo.descripcion}</p>
                    <span class="sx-modulo-entrar">Entrar →</span>
                </a>
            </c:forEach>
        </div>

<%@include file="footer.jspf" %>
