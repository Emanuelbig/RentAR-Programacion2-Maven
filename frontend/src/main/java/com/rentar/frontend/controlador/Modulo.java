package com.rentar.frontend.controlador;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Un modulo de la app (Reservas, Vehiculos...). La lista de cada usuario sale de sus permisos
// y la usan las cards del inicio y el carrusel de arriba de cada pantalla: un solo lugar.
public final class Modulo {

    private final String ruta;
    private final String nombre;
    private final String icono;
    private final String descripcion;
    // Contador del inicio: nombre del dato en "resumen" y texto que va abajo (o null si no tiene)
    private final String dato;
    private final String datoTexto;

    private Modulo(String ruta, String nombre, String icono, String descripcion, String dato, String datoTexto) {
        this.ruta = ruta;
        this.nombre = nombre;
        this.icono = icono;
        this.descripcion = descripcion;
        this.dato = dato;
        this.datoTexto = datoTexto;
    }

    // Los modulos que puede usar este usuario, en el orden en que se muestran.
    // Son las mismas condiciones que PermisosDePantalla; igual la decision real la toma el backend.
    static List<Modulo> de(Map<?, ?> usuario) {
        List<Modulo> modulos = new ArrayList<>();
        if (UsuarioEnSesion.puede(usuario, "RESERVA:ALQUILAR")) {
            modulos.add(new Modulo("/reservar", "Reservar", "🔎", "Buscá un auto libre para tus fechas.", null, null));
            modulos.add(new Modulo("/mis-reservas", "Mis reservas", "🧾", "Seguí o cancelá tus alquileres.", null, null));
        }
        if (UsuarioEnSesion.puede(usuario, "RESERVA:VER")) {
            modulos.add(new Modulo("/reservas", "Reservas", "📋", "Registrar, devolver y cancelar reservas.", "reservas", "activas"));
        }
        if (UsuarioEnSesion.puede(usuario, "VEHICULO:VER")) {
            modulos.add(new Modulo("/vehiculos", "Vehículos", "🚗", "La flota: cada auto con su patente y dónde está.", "vehiculos", "en la flota"));
            modulos.add(new Modulo("/modelos", "Catálogo", "📘", "Modelos de auto y precio por día de cada tipo.", null, null));
        }
        if (UsuarioEnSesion.puede(usuario, "OFICINA:VER")) {
            modulos.add(new Modulo("/oficinas", "Oficinas", "🏢", "Sucursales donde se retiran y devuelven los autos.", "oficinas", "activas"));
        }
        if (UsuarioEnSesion.puede(usuario, "USUARIO:VER") || UsuarioEnSesion.puede(usuario, "CLIENTE:VER")) {
            modulos.add(new Modulo("/personas", "Personas", "👥", "Empleados y clientes del sistema.", "personas", "activas"));
        }
        if (UsuarioEnSesion.puede(usuario, "ROL:VER")) {
            modulos.add(new Modulo("/roles", "Roles", "🔐", "Qué puede hacer cada rol.", null, null));
        }
        if (UsuarioEnSesion.puede(usuario, "REPORTE:VER")) {
            modulos.add(new Modulo("/reportes", "Reportes", "📊", "Facturación y ocupación de la flota.", null, null));
        }
        modulos.add(new Modulo("/mi-cuenta", "Mi cuenta", "👤", "Tus datos, tu contraseña y, si alquilás, tus pagos.", null, null));
        return modulos;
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
