package com.rentar.frontend.controlador;

import java.util.List;
import java.util.Map;

// Un modulo de la app (Reservas, Vehiculos...). La lista de cada usuario sale de sus permisos
// y la usan las cards del inicio y el carrusel de arriba de cada pantalla: un solo lugar.
public final class Modulo {

    // Todos los modulos de la app, en el orden en que se muestran, con los permisos que los habilitan.
    // Es una tabla de datos: agregar un modulo es agregar una linea aca (abierto a extension).
    // Sin permisos = lo ve cualquiera que haya iniciado sesion (Mi cuenta).
    private static final List<Modulo> TODOS = List.of(
            new Modulo("/reservar", "Reservar", "🔎", "Buscá un auto libre para tus fechas.", null, null, "RESERVA:ALQUILAR"),
            new Modulo("/mis-reservas", "Mis reservas", "🧾", "Seguí o cancelá tus alquileres.", null, null, "RESERVA:ALQUILAR"),
            new Modulo("/reservas", "Reservas", "📋", "Registrar, devolver y cancelar reservas.", "reservas", "activas", "RESERVA:VER"),
            new Modulo("/vehiculos", "Vehículos", "🚗", "La flota: cada auto con su patente y dónde está.", "vehiculos", "en la flota", "VEHICULO:VER"),
            new Modulo("/modelos", "Catálogo", "📘", "Modelos de auto y precio por día de cada tipo.", null, null, "VEHICULO:VER"),
            new Modulo("/oficinas", "Oficinas", "🏢", "Sucursales donde se retiran y devuelven los autos.", "oficinas", "activas", "OFICINA:VER"),
            new Modulo("/personas", "Personas", "👥", "Empleados y clientes del sistema.", "personas", "activas", "USUARIO:VER", "CLIENTE:VER"),
            new Modulo("/roles", "Roles", "🔐", "Qué puede hacer cada rol.", null, null, "ROL:VER"),
            new Modulo("/reportes", "Reportes", "📊", "Facturación y ocupación de la flota.", null, null, "REPORTE:VER"),
            new Modulo("/mi-cuenta", "Mi cuenta", "👤", "Tus datos, tu contraseña y, si alquilás, tus pagos.", null, null));

    private final String ruta;
    private final String nombre;
    private final String icono;
    private final String descripcion;
    // Contador del inicio: nombre del dato en "resumen" y texto que va abajo (o null si no tiene)
    private final String dato;
    private final String datoTexto;
    // Alcanza con tener uno de estos permisos para ver el modulo
    private final List<String> permisos;

    private Modulo(String ruta, String nombre, String icono, String descripcion, String dato, String datoTexto,
                   String... permisos) {
        this.ruta = ruta;
        this.nombre = nombre;
        this.icono = icono;
        this.descripcion = descripcion;
        this.dato = dato;
        this.datoTexto = datoTexto;
        this.permisos = List.of(permisos);
    }

    // Los modulos que puede usar este usuario: los de la tabla que habilita alguno de sus permisos.
    // Son las mismas condiciones que PermisosDePantalla; igual la decision real la toma el backend.
    static List<Modulo> de(Map<?, ?> usuario) {
        return TODOS.stream().filter(modulo -> modulo.loPuedeVer(usuario)).toList();
    }

    private boolean loPuedeVer(Map<?, ?> usuario) {
        return permisos.isEmpty() || permisos.stream().anyMatch(permiso -> UsuarioEnSesion.puede(usuario, permiso));
    }

    // Posicion del modulo de esta pantalla en la lista, o -1 si no es de ningun modulo (inicio).
    // Tipos es una pestaña del Catalogo, asi que cuenta como /modelos.
    static int posicion(List<Modulo> modulos, String ruta) {
        String buscada = "/tipos".equals(ruta) ? "/modelos" : ruta;
        for (int i = 0; i < modulos.size(); i++) {
            if (modulos.get(i).ruta.equals(buscada)) {
                return i;
            }
        }
        return -1;
    }

    public String getRuta() {
        return ruta;
    }

    public String getNombre() {
        return nombre;
    }

    public String getIcono() {
        return icono;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getDato() {
        return dato;
    }

    public String getDatoTexto() {
        return datoTexto;
    }
}
