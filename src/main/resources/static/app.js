// PROTECCIÓN CSRF

// Obtener el token CSRF desde el backend
async function obtenerTokenCsrf() {

    const respuesta = await fetch("/api/csrf", {
        cache: "no-store",
        credentials: "same-origin"
    });

    if (!respuesta.ok) {
        throw new Error("No se pudo obtener el token CSRF");
    }

    return await respuesta.json();
}

// Realizar peticiones protegidas mediante CSRF
async function fetchConCsrf(url, opciones = {}) {

    const csrf = await obtenerTokenCsrf();

    const cabeceras = new Headers(opciones.headers);

    cabeceras.set(csrf.headerName, csrf.token);

    return await fetch(url, {
        ...opciones,
        headers: cabeceras,
        credentials: "same-origin"
    });
}

const buscador = document.getElementById("buscarCiudad");
const contenedor = document.getElementById("listaRestaurantes");

let restaurantes = [];
let versionBusqueda = 0;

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


 // Mostrar restaurantes con valoraciones reales

async function mostrarRestaurantes(lista) {

    const versionActual = ++versionBusqueda;
    contenedor.innerHTML = "";

    for (const restaurante of lista) {
    if (versionActual !== versionBusqueda) {
        return;
    }
        const tarjeta = document.createElement("article");
        tarjeta.className = "tarjeta";

        const titulo = document.createElement("h3");
        titulo.textContent = restaurante.nombre;

        const ciudad = document.createElement("p");
        ciudad.textContent = "Ciudad: " + restaurante.ciudad;

        const categoria = document.createElement("p");
        categoria.textContent = "Tipo: " + restaurante.categoria;

        const valoracion = document.createElement("p");
        valoracion.textContent = "Cargando valoración...";

        tarjeta.appendChild(titulo);
        tarjeta.appendChild(ciudad);
        tarjeta.appendChild(categoria);
        tarjeta.appendChild(valoracion);

const botonResenas = document.createElement("button");
botonResenas.textContent = "Ver reseñas";
botonResenas.type = "button";

const listaResenas = document.createElement("div");
listaResenas.className = "lista-resenas";
listaResenas.hidden = true;

botonResenas.addEventListener("click", async function () {

    if (!listaResenas.hidden) {
        listaResenas.hidden = true;
        botonResenas.textContent = "Ver reseñas";
        return;
    }

    listaResenas.hidden = false;
    listaResenas.textContent = "Cargando reseñas...";

    try {
        const respuesta = await fetch(
            `/api/resenas/restaurante/${restaurante.id}`
        );

        if (!respuesta.ok) {
            throw new Error("No se pudieron cargar las reseñas");
        }

        const resenas = await respuesta.json();
        listaResenas.innerHTML = "";

        if (resenas.length === 0) {
            listaResenas.textContent = "Todavía no hay reseñas.";
        }

        resenas.forEach(function (resena) {
            const comentario = document.createElement("p");

            comentario.textContent =
                resena.usuario + " — " +
                "⭐ " + resena.puntuacion + "/5: " +
                (resena.comentario || "Sin comentario");

            listaResenas.appendChild(comentario);
        });

        botonResenas.textContent = "Ocultar reseñas";

    } catch (error) {
        listaResenas.textContent = error.message;
    }
});

tarjeta.appendChild(botonResenas);
tarjeta.appendChild(listaResenas);


        contenedor.appendChild(tarjeta);

        try {
            const datos = await obtenerValoracionRestaurante(
                restaurante.id
            );

            if (datos.total === 0) {
                valoracion.textContent = "⭐ Sin valoraciones";
            } else {
                valoracion.textContent =
                    "⭐ " + datos.media.toFixed(1) +
                    "/5 (" + datos.total + " " +
                    (datos.total === 1 ? "reseña" : "reseñas") + ")";
            }

        } catch (error) {
            valoracion.textContent =
                "No se pudo cargar la valoración";
            console.error(error);
        }
    }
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
        const respuesta = await fetchConCsrf("/api/usuarios/registro", {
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
        const respuesta = await fetchConCsrf("/api/usuarios/login", {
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
        const respuesta = await fetchConCsrf("/api/usuarios/logout", {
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

 // PUBLICACIÓN DE RESEÑAS

const formularioResena = document.getElementById("formResena");
const selectorRestaurante = document.getElementById("restauranteResena");
const mensajeResena = document.getElementById("mensajeResena");

// Cargar los restaurantes desde MySQL mediante nuestra API
async function cargarRestaurantesResena() {
    try {
        const respuesta = await fetch("/api/restaurantes");

        if (!respuesta.ok) {
            throw new Error("No se pudieron cargar los restaurantes");
        }

        const restaurantes = await respuesta.json();

        // Limpiar las opciones anteriores
        selectorRestaurante.innerHTML =
            '<option value="">Selecciona un restaurante</option>';

        restaurantes.forEach(function (restaurante) {
            const opcion = document.createElement("option");

            opcion.value = restaurante.id;
            opcion.textContent =
                restaurante.nombre + " (" + restaurante.ciudad + ")";

            selectorRestaurante.appendChild(opcion);
        });

    } catch (error) {
        mensajeResena.style.color = "red";
        mensajeResena.textContent = error.message;
    }
}

// Enviar una nueva reseña al backend
formularioResena.addEventListener("submit", async function (evento) {

    evento.preventDefault();

    const restauranteId = Number(selectorRestaurante.value);
    const puntuacion = Number(
        document.getElementById("puntuacionResena").value
    );
    const comentario =
        document.getElementById("comentarioResena").value.trim();

    mensajeResena.style.color = "#333";
    mensajeResena.textContent = "Publicando reseña...";

    try {
        const respuesta = await fetchConCsrf("/api/resenas", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                restauranteId: restauranteId,
                puntuacion: puntuacion,
                comentario: comentario
            })
        });

        const resultado = await respuesta.json();

        if (!respuesta.ok) {
            throw new Error(
                resultado.error || "No se pudo publicar la reseña"
            );
        }

        mensajeResena.style.color = "green";
        mensajeResena.textContent = resultado.mensaje;

        formularioResena.reset();

    } catch (error) {
        mensajeResena.style.color = "red";
        mensajeResena.textContent = error.message;
    }
});

// Cargar la lista de restaurantes al abrir FoodRoute
cargarRestaurantesResena();


// OBTENER VALORACIONES REALES

async function obtenerValoracionRestaurante(restauranteId) {

    const respuesta = await fetch(
        `/api/resenas/restaurante/${restauranteId}`
    );

    if (!respuesta.ok) {
        throw new Error("No se pudieron cargar las valoraciones");
    }

    const resenas = await respuesta.json();

    if (resenas.length === 0) {
        return {
            media: null,
            total: 0
        };
    }

    const suma = resenas.reduce(
        (total, resena) => total + resena.puntuacion,
        0
    );

    return {
        media: suma / resenas.length,
        total: resenas.length
    };
}
