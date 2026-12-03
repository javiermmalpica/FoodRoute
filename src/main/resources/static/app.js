
const buscador = document.getElementById("buscarCiudad");
const contenedor = document.getElementById("listaRestaurantes");

let restaurantes = [];

// Obtener los restaurantes desde nuestra API
async function cargarRestaurantes() {

    try {
        const respuesta = await fetch("/api/restaurantes");

        if (!respuesta.ok) {
            throw new Error("No se pudieron obtener los restaurantes");
        }

        restaurantes = await respuesta.json();

        mostrarRestaurantes(restaurantes);

    } catch (error) {
        console.error("Error al cargar restaurantes:", error);

        contenedor.textContent =
            "No se pudieron cargar los restaurantes.";
    }
}

// Mostrar restaurantes en la página
function mostrarRestaurantes(lista) {

    contenedor.innerHTML = "";

    lista.forEach(function (restaurante) {

        const tarjeta = document.createElement("article");
        tarjeta.className = "tarjeta";

        const titulo = document.createElement("h3");
        titulo.textContent = restaurante.nombre;

        const ciudad = document.createElement("p");
        ciudad.textContent = "Ciudad: " + restaurante.ciudad;

        const categoria = document.createElement("p");
        categoria.textContent = "Tipo: " + restaurante.categoria;

        tarjeta.appendChild(titulo);
        tarjeta.appendChild(ciudad);
        tarjeta.appendChild(categoria);

        contenedor.appendChild(tarjeta);
    });
}

// Buscar restaurantes por ciudad
buscador.addEventListener("input", function () {

    const ciudadBuscada = buscador.value.toLowerCase().trim();

    const filtrados = restaurantes.filter(function (restaurante) {

        return restaurante.ciudad.toLowerCase()
            .includes(ciudadBuscada);

    });

    mostrarRestaurantes(filtrados);
});

// Cargar los datos cuando se abre la página
cargarRestaurantes();

// REGISTRO DE USUARIOS

const formularioRegistro = document.getElementById("formRegistro");
const mensajeRegistro = document.getElementById("mensajeRegistro");

formularioRegistro.addEventListener("submit", async function (evento) {

    evento.preventDefault();

    const nombre = document.getElementById("nombreRegistro").value.trim();
    const email = document.getElementById("emailRegistro").value.trim();
    const password = document.getElementById("passwordRegistro").value;

    mensajeRegistro.textContent = "Registrando usuario...";

    try {
        const respuesta = await fetch("/api/usuarios/registro", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                nombre: nombre,
                email: email,
                password: password
            })
        });

        const resultado = await respuesta.json();

        if (!respuesta.ok) {
            throw new Error(resultado.error || "Error al registrar usuario");
        }

        mensajeRegistro.textContent = resultado.mensaje;
        mensajeRegistro.style.color = "green";

        formularioRegistro.reset();

    } catch (error) {
        mensajeRegistro.textContent = error.message;
        mensajeRegistro.style.color = "red";
    }
});

// INICIO Y CIERRE DE SESIÓN

const formularioLogin = document.getElementById("formLogin");
const mensajeLogin = document.getElementById("mensajeLogin");
const panelSesion = document.getElementById("panelSesion");
const botonLogout = document.getElementById("botonLogout");

// Mostrar la interfaz según la sesión
function actualizarInterfazSesion(autenticado) {
    formularioLogin.hidden = autenticado;
    panelSesion.hidden = !autenticado;
}

// Comprobar si existe una sesión al cargar la página
async function comprobarSesion() {
    try {
        const respuesta = await fetch("/api/usuarios/sesion");

        if (respuesta.status === 401) {
            actualizarInterfazSesion(false);
            return;
        }

        if (!respuesta.ok) {
            throw new Error("Error al consultar la sesión");
        }

        const datos = await respuesta.json();
        actualizarInterfazSesion(datos.autenticado === true);

    } catch (error) {
        console.error(error);
        actualizarInterfazSesion(false);
    }
}

// Enviar el formulario de inicio de sesión
formularioLogin.addEventListener("submit", async function (evento) {
    evento.preventDefault();

    const email = document.getElementById("emailLogin").value.trim();
    const password = document.getElementById("passwordLogin").value;

    mensajeLogin.style.color = "#333";
    mensajeLogin.textContent = "Comprobando credenciales...";

    try {
        const respuesta = await fetch("/api/usuarios/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ email, password })
        });

        const resultado = await respuesta.json();

        if (!respuesta.ok) {
            throw new Error(resultado.error || "No se pudo iniciar sesión");
        }

        formularioLogin.reset();
        mensajeLogin.textContent = "";
        actualizarInterfazSesion(true);

    } catch (error) {
        mensajeLogin.style.color = "red";
        mensajeLogin.textContent = error.message;
    }
});

// Cerrar sesión
botonLogout.addEventListener("click", async function () {
    try {
        const respuesta = await fetch("/api/usuarios/logout", {
            method: "POST"
        });

        if (!respuesta.ok) {
            throw new Error("No se pudo cerrar la sesión");
        }

        actualizarInterfazSesion(false);
        mensajeLogin.textContent = "";

    } catch (error) {
        console.error(error);
        alert("No se pudo cerrar la sesión");
    }
});

// Revisar la sesión al abrir FoodRoute
comprobarSesion();

