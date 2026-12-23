(function (global) {
    "use strict";

    const CLAVE_TOKEN = "gallinero_token";
    const CLAVE_USUARIO = "gallinero_usuario";
    const EVENTO_SESION_INVALIDA = "gallinero:sesion-invalida";

    let alAutenticar = function () {};
    let alCerrarSesion = function () {};

    function obtenerToken() {
        return global.localStorage.getItem(CLAVE_TOKEN);
    }

    function obtenerUsuario() {
        const crudo = global.localStorage.getItem(CLAVE_USUARIO);
        if (!crudo) {
            return null;
        }
        try {
            return JSON.parse(crudo);
        } catch (error) {
            return null;
        }
    }

    function guardarSesion(respuesta) {
        global.localStorage.setItem(CLAVE_TOKEN, respuesta.token);
        global.localStorage.setItem(CLAVE_USUARIO, JSON.stringify({
            idUsuario: respuesta.idUsuario,
            email: respuesta.email,
            nombre: respuesta.nombre
        }));
    }

    function limpiarSesion() {
        global.localStorage.removeItem(CLAVE_TOKEN);
        global.localStorage.removeItem(CLAVE_USUARIO);
    }

    function estaAutenticado() {
        return Boolean(obtenerToken()) && Boolean(obtenerUsuario());
    }

    function sesionInvalida(mensaje) {
        limpiarSesion();
        global.dispatchEvent(new CustomEvent(EVENTO_SESION_INVALIDA, {
            detail: { mensaje: mensaje || "Tu sesión no es válida. Iniciá sesión nuevamente." }
        }));
    }

    async function login(email, password) {
        const respuesta = await global.API.post("/api/auth/login", {
            email: email,
            password: password
        });
        guardarSesion(respuesta);
        return respuesta;
    }

    async function registrar(nombre, email, password) {
        const respuesta = await global.API.post("/api/auth/register", {
            nombre: nombre,
            email: email,
            password: password
        });
        guardarSesion(respuesta);
        return respuesta;
    }

    async function cerrarSesion() {
        const token = obtenerToken();
        try {
            if (token) {
                await global.API.post("/api/auth/logout");
            }
        } catch (error) {
            limpiarSesion();
        } finally {
            limpiarSesion();
            alCerrarSesion();
        }
    }

    function mostrarMensaje(texto, tipo) {
        const contenedor = document.getElementById("mensajeAuth");
        if (!contenedor) {
            return;
        }
        contenedor.textContent = texto;
        contenedor.className = "mensaje " + (tipo || "error");
        contenedor.hidden = false;
    }

    function limpiarMensaje() {
        const contenedor = document.getElementById("mensajeAuth");
        if (contenedor) {
            contenedor.hidden = true;
            contenedor.textContent = "";
        }
    }

    function activarPestana(nombre) {
        const esLogin = nombre === "login";
        document.getElementById("formLogin").hidden = !esLogin;
        document.getElementById("formRegistro").hidden = esLogin;

        const pestanaLogin = document.getElementById("pestanaLogin");
        const pestanaRegistro = document.getElementById("pestanaRegistro");
        pestanaLogin.classList.toggle("activa", esLogin);
        pestanaRegistro.classList.toggle("activa", !esLogin);
        pestanaLogin.setAttribute("aria-selected", String(esLogin));
        pestanaRegistro.setAttribute("aria-selected", String(!esLogin));
        limpiarMensaje();
    }

    function inicializar(opciones) {
        alAutenticar = opciones.alAutenticar;
        alCerrarSesion = opciones.alCerrarSesion;

        document.getElementById("pestanaLogin").addEventListener("click", function () {
            activarPestana("login");
        });
        document.getElementById("pestanaRegistro").addEventListener("click", function () {
            activarPestana("registro");
        });

        const formLogin = document.getElementById("formLogin");
        const formRegistro = document.getElementById("formRegistro");
        const botonLogin = document.getElementById("btnLogin");
        const botonRegistro = document.getElementById("btnRegistro");

        formLogin.addEventListener("submit", async function (evento) {
            evento.preventDefault();
            limpiarMensaje();
            botonLogin.disabled = true;
            try {
                const respuesta = await login(
                    formLogin.elements.email.value.trim(),
                    formLogin.elements.password.value
                );
                formLogin.reset();
                mostrarMensaje("¡Bienvenido, " + (respuesta.nombre || respuesta.email) + "!", "exito");
                alAutenticar();
            } catch (error) {
                mostrarMensaje(error.message, "error");
            } finally {
                botonLogin.disabled = false;
            }
        });

        formRegistro.addEventListener("submit", async function (evento) {
            evento.preventDefault();
            limpiarMensaje();
            botonRegistro.disabled = true;
            try {
                const respuesta = await registrar(
                    formRegistro.elements.nombre.value.trim(),
                    formRegistro.elements.email.value.trim(),
                    formRegistro.elements.password.value
                );
                formRegistro.reset();
                mostrarMensaje("Cuenta creada. ¡Bienvenido, " + (respuesta.nombre || respuesta.email) + "!", "exito");
                alAutenticar();
            } catch (error) {
                mostrarMensaje(error.message, "error");
            } finally {
                botonRegistro.disabled = false;
            }
        });

        document.getElementById("btnCerrarSesion").addEventListener("click", function () {
            cerrarSesion();
        });

        activarPestana("login");
    }

    global.Auth = {
        EVENTO_SESION_INVALIDA: EVENTO_SESION_INVALIDA,
        inicializar: inicializar,
        obtenerToken: obtenerToken,
        obtenerUsuario: obtenerUsuario,
        estaAutenticado: estaAutenticado,
        guardarSesion: guardarSesion,
        limpiarSesion: limpiarSesion,
        sesionInvalida: sesionInvalida,
        cerrarSesion: cerrarSesion,
        prepararLogin: function () {
            activarPestana("login");
        },
        mostrarMensaje: mostrarMensaje,
        limpiarMensaje: limpiarMensaje
    };
})(window);
