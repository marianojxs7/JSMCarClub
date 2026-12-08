document.addEventListener("DOMContentLoaded", function () {

    const panel = document.getElementById("comparadorPanel");

    if (!panel) {
        return;
    }

    const CLAVE = "jsmcarclub.comparador";

    const botones = document.querySelectorAll("[data-compare-id]");
    const contador = document.getElementById("cantidadComparador");
    const botonComparar = document.getElementById("botonComparar");
    const botonLimpiar = document.getElementById("limpiarComparador");
    const mensaje = document.getElementById("mensajeComparador");

    const resultado = document.querySelector("[data-compare-result]");

    const paginaComparador =
            panel.dataset.comparePage === "true";

    let seleccion = [];
    let almacenamientoDisponible = true;

    function mostrarMensaje(texto) {

        if (!mensaje) {
            return;
        }

        mensaje.textContent = texto;
        mensaje.classList.toggle("d-none", !texto);
    }

    function normalizarIds(valores) {

        if (!Array.isArray(valores)) {
            return [];
        }

        return [...new Set(
            valores.map(String)
                    .filter(id => /^[1-9]\d*$/.test(id))
        )].slice(0, 3);
    }

    function cargarSeleccion() {

        try {

            const datos = sessionStorage.getItem(CLAVE);

            if (!datos) {
                return [];
            }

            try {

                return normalizarIds(JSON.parse(datos));

            } catch (error) {

                sessionStorage.removeItem(CLAVE);
                return [];
            }

        } catch (error) {

            almacenamientoDisponible = false;

            mostrarMensaje(panel.dataset.storageError);

            return [];
        }
    }

    function guardarSeleccion() {

        try {

            sessionStorage.setItem(
                    CLAVE,
                    JSON.stringify(seleccion));

            return true;

        } catch (error) {

            almacenamientoDisponible = false;

            mostrarMensaje(panel.dataset.storageError);

            actualizarInterfaz();

            return false;
        }
    }

    function actualizarInterfaz() {

        if (contador) {

            contador.textContent = seleccion.length + "/3";
        }

        botones.forEach(function (boton) {

            const id = boton.dataset.compareId;
            const seleccionado = seleccion.includes(id);

            boton.disabled = !almacenamientoDisponible;

            if (boton.dataset.compareRemove === "true") {
                return;
            }

            boton.textContent = seleccionado
                    ? panel.dataset.remove
                    : panel.dataset.add;

            boton.classList.toggle(
                    "btn-outline-secondary",
                    seleccionado);

            boton.classList.toggle(
                    "btn-outline-dark",
                    !seleccionado);

            boton.setAttribute(
                    "aria-pressed",
                    String(seleccionado));
        });

        if (botonComparar) {

            botonComparar.disabled =
                    !almacenamientoDisponible
                    || seleccion.length < 2;
        }

        if (botonLimpiar) {

            botonLimpiar.disabled =
                    !almacenamientoDisponible
                    || seleccion.length === 0;
        }
    }

    function abrirComparador() {

        if (seleccion.length < 2) {

            mostrarMensaje(panel.dataset.minimum);

            return;
        }

        const url = new URL(
                panel.dataset.compareUrl,
                window.location.origin);

        seleccion.forEach(function (id) {

            url.searchParams.append("ids", id);
        });

        window.location.href = url.toString();
    }

    seleccion = cargarSeleccion();

    if (resultado && almacenamientoDisponible) {

        seleccion = normalizarIds(
                Array.from(botones)
                        .map(boton => boton.dataset.compareId));

        guardarSeleccion();
    }

    botones.forEach(function (boton) {

        boton.addEventListener("click", function () {

            if (!almacenamientoDisponible) {
                return;
            }

            const id = boton.dataset.compareId;

            if (!/^[1-9]\d*$/.test(id)) {
                return;
            }

            mostrarMensaje("");

            if (seleccion.includes(id)) {

                seleccion = seleccion.filter(
                        seleccionado => seleccionado !== id);

            } else {

                if (boton.dataset.compareRemove === "true") {
                    return;
                }

                if (seleccion.length >= 3) {

                    mostrarMensaje(panel.dataset.maximum);

                    return;
                }

                seleccion.push(id);
            }

            if (!guardarSeleccion()) {
                return;
            }

            actualizarInterfaz();

            if (paginaComparador) {

                if (seleccion.length >= 2) {

                    abrirComparador();

                } else {

                    window.location.href =
                            panel.dataset.catalogUrl;
                }
            }
        });
    });

    if (botonComparar) {

        botonComparar.addEventListener(
                "click",
                abrirComparador);
    }

    if (botonLimpiar) {

        botonLimpiar.addEventListener("click", function () {

            seleccion = [];

            if (!guardarSeleccion()) {
                return;
            }

            mostrarMensaje("");

            actualizarInterfaz();

            if (paginaComparador) {

                window.location.href =
                        panel.dataset.catalogUrl;
            }
        });
    }

    window.addEventListener("pageshow", function (evento) {

        if (evento.persisted) {

            seleccion = cargarSeleccion();

            actualizarInterfaz();
        }
    });

    actualizarInterfaz();
});