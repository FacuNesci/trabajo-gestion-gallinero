(function (global) {
    "use strict";

    function obtenerBaseUrl() {
        if (global.GALLINERO_API_URL) {
            return String(global.GALLINERO_API_URL).replace(/\/+$/, "");
        }
        if (global.location && global.location.protocol === "file:") {
            return "http://localhost:8080";
        }
        return "";
    }

    function manejarNoAutorizado() {
        if (global.Auth && typeof global.Auth.sesionInvalida === "function") {
            global.Auth.sesionInvalida("Tu sesión no es válida o expiró. Iniciá sesión nuevamente.");
        } else {
            global.localStorage.removeItem("gallinero_token");
            global.localStorage.removeItem("gallinero_usuario");
        }
    }

    function esSolicitudLogin(ruta) {
        return ruta === "/api/auth/login" || ruta.startsWith("/api/auth/login?");
    }

    async function solicitar(metodo, ruta, cuerpo) {
        const opciones = {
            method: metodo,
            headers: {}
        };

        const token = global.Auth ? global.Auth.obtenerToken() : null;
        if (token) {
            opciones.headers["Authorization"] = "Bearer " + token;
        }

        if (cuerpo !== undefined && cuerpo !== null) {
            opciones.headers["Content-Type"] = "application/json";
            opciones.body = JSON.stringify(cuerpo);
        }

        let respuesta;
        try {
            respuesta = await fetch(obtenerBaseUrl() + ruta, opciones);
        } catch (error) {
            throw new Error("No se pudo conectar con el servidor. Verificá que el backend esté en ejecución.");
        }

        let datos = null;
        const texto = await respuesta.text();
        if (texto) {
            try {
                datos = JSON.parse(texto);
            } catch (error) {
                datos = null;
            }
        }

        if (respuesta.status === 401) {
            if (!esSolicitudLogin(ruta)) {
                manejarNoAutorizado();
            }
            const mensaje401 = datos && datos.error
                ? datos.error
                : "Tu sesión no es válida o expiró. Iniciá sesión nuevamente.";
            throw new Error(mensaje401);
        }

        if (!respuesta.ok) {
            const mensaje = datos && datos.error
                ? datos.error
                : "Error al procesar la solicitud (código " + respuesta.status + ")";
            throw new Error(mensaje);
        }

        return datos;
    }

    global.API = {
        baseUrl: obtenerBaseUrl,
        get: function (ruta) {
            return solicitar("GET", ruta);
        },
        post: function (ruta, cuerpo) {
            return solicitar("POST", ruta, cuerpo);
        },
        put: function (ruta, cuerpo) {
            return solicitar("PUT", ruta, cuerpo);
        },
        patch: function (ruta, cuerpo) {
            return solicitar("PATCH", ruta, cuerpo);
        }
    };
})(window);
