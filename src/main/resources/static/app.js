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

        const respuesta = await fetch("/api/restaurantes", {
            cache: "no-store"
        });

        if (!respuesta.ok) {
            throw new Error("No se pudieron obtener los restaurantes");
        }

        restaurantes = await respuesta.json();

        // Actualizar el selector del formulario de reseñas
        actualizarSelectorRestaurantes();

        // Actualizar el catálogo conservando el filtro por ciudad
        await aplicarFiltroCiudad();

    } catch (error) {

        console.error("Error al cargar restaurantes:", error);

        versionBusqueda++;

        contenedor.textContent =
            "No se pudieron cargar los restaurantes.";
    }
}


 // Mostrar restaurantes con valoraciones reales

async function mostrarRestaurantes(lista) {

    const versionActual = ++versionBusqueda;
    contenedor.replaceChildren();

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
        listaResenas.replaceChildren();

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



// Aplicar el filtro por ciudad al catálogo público
function aplicarFiltroCiudad() {

    const ciudadBuscada = buscador.value.toLowerCase().trim();

    const filtrados = restaurantes.filter(function (restaurante) {

        return restaurante.ciudad.toLowerCase()
            .includes(ciudadBuscada);
    });

    return mostrarRestaurantes(filtrados);
}

// Buscar restaurantes por ciudad
buscador.addEventListener("input", aplicarFiltroCiudad);


// REGISTRO DE USUARIOS

const formularioRegistro = document.getElementById("formRegistro");
const mensajeRegistro = document.getElementById("mensajeRegistro");
const rolRegistro = document.getElementById("rolRegistro");
const descripcionRolRegistro = document.getElementById("descripcionRolRegistro");

// Mostrar la descripción del tipo de cuenta seleccionado
function actualizarDescripcionRol() {

    if (rolRegistro.value === "ESTABLECIMIENTO") {

        descripcionRolRegistro.textContent =
            "Registra y gestiona tus propios establecimientos.";

    } else {

        descripcionRolRegistro.textContent =
            "Descubre restaurantes y comparte tus experiencias gastronómicas.";
    }
}

// Actualizar la descripción al cambiar el tipo de cuenta
rolRegistro.addEventListener("change", actualizarDescripcionRol);

// Mostrar la descripción inicial
actualizarDescripcionRol();

formularioRegistro.addEventListener("submit", async function (evento) {

    evento.preventDefault();

    const nombre = document.getElementById("nombreRegistro").value.trim();
    const email = document.getElementById("emailRegistro").value.trim();
    const password = document.getElementById("passwordRegistro").value;
    const rol = rolRegistro.value;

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
                password: password,
                rol: rol
            })
        });

        const resultado = await respuesta.json();

        if (!respuesta.ok) {
            throw new Error(resultado.error || "Error al registrar usuario");
        }

        mensajeRegistro.textContent = resultado.mensaje;
        mensajeRegistro.style.color = "green";

        formularioRegistro.reset();
        actualizarDescripcionRol();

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

const rolSesion = document.getElementById("rolSesion");
const rolPerfil = document.getElementById("rolPerfil");
const seccionResenas = document.getElementById("seccionResenas");

// Mostrar el tipo de cuenta del usuario
function mostrarIndicadorRol(elemento, rol) {

    elemento.classList.remove(
        "rol-usuario",
        "rol-establecimiento"
    );

    if (rol === "USUARIO") {

        elemento.textContent = "Usuario particular";
        elemento.classList.add("rol-usuario");

    } else if (rol === "ESTABLECIMIENTO") {

        elemento.textContent = "Establecimiento";
        elemento.classList.add("rol-establecimiento");

    } else {

        elemento.textContent = "";
    }
}

let rolUsuarioActual = null;

// Mostrar la interfaz según la sesión y el tipo de cuenta
function actualizarInterfazSesion(autenticado, rol = null) {

    formularioLogin.hidden = autenticado;
    panelSesion.hidden = !autenticado;

    // Guardar el rol del usuario autenticado
    rolUsuarioActual = autenticado ? rol : null;

    // Mostrar el indicador del tipo de cuenta
    mostrarIndicadorRol(rolSesion, rolUsuarioActual);

    // Mostrar la publicación de reseñas solo a usuarios particulares
    seccionResenas.hidden =
        !autenticado || rolUsuarioActual !== "USUARIO";

    // Mostrar la gestión de restaurantes solo a establecimientos
    botonMisRestaurantes.hidden =
        !autenticado || rolUsuarioActual !== "ESTABLECIMIENTO";

    // Limpiar la gestión si no existen permisos de establecimiento
    if (!autenticado || rolUsuarioActual !== "ESTABLECIMIENTO") {

        limpiarGestionRestaurantes();
    }

    // Limpiar los datos al cerrar sesión
    if (!autenticado) {

        limpiarPerfil();
        mostrarIndicadorRol(rolPerfil, null);

        formularioResena.reset();
        mensajeResena.textContent = "";
    }
}

// Comprobar si existe una sesión al cargar la página
async function comprobarSesion() {
    try {
        const respuesta = await fetch("/api/usuarios/sesion", {
            cache: "no-store",
            credentials: "same-origin"
        });

        if (respuesta.status === 401) {
            actualizarInterfazSesion(false);
            return;
        }

        if (!respuesta.ok) {
            throw new Error("Error al consultar la sesión");
        }

        const datos = await respuesta.json();

        actualizarInterfazSesion(
            datos.autenticado === true,
            datos.rol
        );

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
actualizarInterfazSesion(true, resultado.rol);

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



 // PUBLICACIÓN DE RESEÑAS

const formularioResena = document.getElementById("formResena");
const selectorRestaurante = document.getElementById("restauranteResena");
const mensajeResena = document.getElementById("mensajeResena");

// Actualizar el selector de restaurantes para publicar reseñas
function actualizarSelectorRestaurantes() {

    const seleccionAnterior = selectorRestaurante.value;

    selectorRestaurante.replaceChildren();

    const opcionInicial = document.createElement("option");

    opcionInicial.value = "";
    opcionInicial.textContent = "Selecciona un restaurante";

    selectorRestaurante.appendChild(opcionInicial);

    restaurantes.forEach(function (restaurante) {

        const opcion = document.createElement("option");

        opcion.value = restaurante.id;

        opcion.textContent =
            restaurante.nombre + " (" + restaurante.ciudad + ")";

        selectorRestaurante.appendChild(opcion);
    });

    // Conservar la selección si el restaurante todavía existe
    if (restaurantes.some(restaurante =>
        String(restaurante.id) === seleccionAnterior)) {

        selectorRestaurante.value = seleccionAnterior;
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

// PERFIL DE USUARIO

const botonPerfil = document.getElementById("botonPerfil");
const botonCerrarPerfil = document.getElementById("botonCerrarPerfil");
const seccionPerfil = document.getElementById("seccionPerfil");

const formularioPerfil = document.getElementById("formPerfil");
const mensajePerfil = document.getElementById("mensajePerfil");

// Datos personales

const nombrePerfil = document.getElementById("nombrePerfil");
const emailPerfil = document.getElementById("emailPerfil");
const ciudadPerfil = document.getElementById("ciudadPerfil");

// Cabecera del perfil

const nombrePerfilCabecera = document.getElementById("nombrePerfilCabecera");
const ciudadPerfilCabecera = document.getElementById("ciudadPerfilCabecera");
const fechaRegistroPerfil = document.getElementById("fechaRegistroPerfil");

// Estadísticas personales

const totalResenasPerfil = document.getElementById("totalResenasPerfil");
const mediaResenasPerfil = document.getElementById("mediaResenasPerfil");

// Reseñas propias

const listaResenasPerfil = document.getElementById("listaResenasPerfil");
const mensajeResenasPerfil = document.getElementById("mensajeResenasPerfil");

// Mostrar los datos personales del usuario

function mostrarDatosPerfil(perfil) {

    nombrePerfil.value = perfil.nombre;
    emailPerfil.value = perfil.email;
    ciudadPerfil.value = perfil.ciudad || "";

    nombrePerfilCabecera.textContent = perfil.nombre;

    mostrarIndicadorRol(rolPerfil, rolUsuarioActual);

    ciudadPerfilCabecera.textContent =
        perfil.ciudad || "Ciudad no especificada";

    if (perfil.fechaRegistro) {

        const fecha = new Date(perfil.fechaRegistro);

        fechaRegistroPerfil.textContent =
            "Miembro desde el " +
            fecha.toLocaleDateString("es-ES");

    } else {

        fechaRegistroPerfil.textContent =
            "Fecha de registro no disponible";
    }
}

// Obtener el perfil desde la API REST

async function cargarPerfil() {

    const respuesta = await fetch("/api/usuarios/perfil", {
        cache: "no-store",
        credentials: "same-origin"
    });

    if (respuesta.status === 401) {

        actualizarInterfazSesion(false);

        throw new Error("Debes iniciar sesión");
    }

    if (!respuesta.ok) {

        throw new Error("No se pudo cargar el perfil");
    }

    const perfil = await respuesta.json();

    mostrarDatosPerfil(perfil);
}

// Actualizar los datos personales del usuario

formularioPerfil.addEventListener("submit", async function (evento) {

    evento.preventDefault();

    const nombre = nombrePerfil.value.trim();
    const ciudad = ciudadPerfil.value.trim();

    mensajePerfil.style.color = "#333";
    mensajePerfil.textContent = "Guardando cambios...";

    try {

        const respuesta = await fetchConCsrf("/api/usuarios/perfil", {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                nombre: nombre,
                ciudad: ciudad
            })
        });

        if (respuesta.status === 401) {
            actualizarInterfazSesion(false);
            throw new Error("Debes iniciar sesión");
        }

        const resultado = await respuesta.json().catch(() => ({}));

        if (!respuesta.ok) {
            throw new Error(
                resultado.error || "No se pudo actualizar el perfil"
            );
        }

        mostrarDatosPerfil(resultado);

        mensajePerfil.style.color = "green";
        mensajePerfil.textContent =
            "Perfil actualizado correctamente.";

    } catch (error) {

        mensajePerfil.style.color = "red";
        mensajePerfil.textContent = error.message;
    }
});

// Calcular y mostrar las estadísticas del perfil

function mostrarEstadisticasPerfil(resenas) {

    totalResenasPerfil.textContent = resenas.length;

    if (resenas.length === 0) {

        mediaResenasPerfil.textContent = "—";
        return;
    }

    const suma = resenas.reduce(
        (total, resena) => total + resena.puntuacion,
        0
    );

    const media = suma / resenas.length;

    mediaResenasPerfil.textContent =
        media.toFixed(1).replace(".", ",") + " / 5";
}

// Mostrar las reseñas propias del usuario

function mostrarResenasPropias(resenas) {

    // Limpiar el contenido anterior
    listaResenasPerfil.replaceChildren();
    mensajeResenasPerfil.textContent = "";

    // Actualizar las estadísticas personales
    mostrarEstadisticasPerfil(resenas);

    // Comprobar si el usuario tiene reseñas
    if (resenas.length === 0) {

        mensajeResenasPerfil.textContent =
            "Todavía no has publicado ninguna reseña.";

        return;
    }

    // Crear una tarjeta para cada reseña
    resenas.forEach(function (resena) {

        const tarjeta = document.createElement("article");
        tarjeta.className = "tarjeta-resena-perfil";

        const titulo = document.createElement("h4");
        titulo.textContent = resena.nombreRestaurante;

        const estrellas = document.createElement("div");
        estrellas.className = "estrellas-resena-perfil";

        estrellas.textContent =
            "★".repeat(resena.puntuacion) +
            "☆".repeat(5 - resena.puntuacion) +
            " " + resena.puntuacion + "/5";

        const comentario = document.createElement("p");

        comentario.textContent =
            resena.comentario || "Sin comentario";

        const fecha = document.createElement("span");
        fecha.className = "fecha-resena-perfil";

        fecha.textContent = resena.fechaPublicacion
            ? new Date(resena.fechaPublicacion)
                .toLocaleDateString("es-ES")
            : "Fecha no disponible";

        // Incorporar los elementos a la tarjeta
        tarjeta.appendChild(titulo);
        tarjeta.appendChild(estrellas);
        tarjeta.appendChild(comentario);
        tarjeta.appendChild(fecha);

        // Incorporar la tarjeta al listado
        listaResenasPerfil.appendChild(tarjeta);
    });
}

// Obtener las reseñas propias desde la API REST

async function cargarResenasPropias() {

    mensajeResenasPerfil.style.color = "#666";
    mensajeResenasPerfil.textContent = "Cargando tus reseñas...";

    listaResenasPerfil.replaceChildren();

    try {

        const respuesta = await fetch("/api/resenas/mis-resenas", {
            cache: "no-store",
            credentials: "same-origin"
        });

        if (respuesta.status === 401) {

            actualizarInterfazSesion(false);

            throw new Error("Debes iniciar sesión");
        }

        if (!respuesta.ok) {

            throw new Error("No se pudieron cargar tus reseñas");
        }

        const resenas = await respuesta.json();

        mostrarResenasPropias(resenas);

    } catch (error) {

        listaResenasPerfil.replaceChildren();

        totalResenasPerfil.textContent = "—";
        mediaResenasPerfil.textContent = "—";

        mensajeResenasPerfil.style.color = "red";
        mensajeResenasPerfil.textContent = error.message;
    }
}

// Limpiar y ocultar los datos del perfil

function limpiarPerfil() {

    seccionPerfil.hidden = true;

    formularioPerfil.reset();

    nombrePerfil.value = "";
    emailPerfil.value = "";
    ciudadPerfil.value = "";

    nombrePerfilCabecera.textContent = "";
    ciudadPerfilCabecera.textContent = "";
    fechaRegistroPerfil.textContent = "";
    mostrarIndicadorRol(rolPerfil, null);

    totalResenasPerfil.textContent = "0";
    mediaResenasPerfil.textContent = "—";

    listaResenasPerfil.replaceChildren();

    mensajePerfil.textContent = "";
    mensajeResenasPerfil.textContent = "";

}

// Abrir el perfil del usuario

botonPerfil.addEventListener("click", async function () {

    limpiarPerfil();

    mensajePerfil.style.color = "#333";
    mensajePerfil.textContent = "Cargando perfil...";

    botonPerfil.disabled = true;

    try {

        await cargarPerfil();

        if (panelSesion.hidden) {
            limpiarPerfil();
            return;
        }

        seccionPerfil.hidden = false;

        mensajePerfil.textContent = "";

        await cargarResenasPropias();

        if (panelSesion.hidden) {
            limpiarPerfil();
            return;
        }

        seccionPerfil.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });

    } catch (error) {

        if (!panelSesion.hidden) {
            seccionPerfil.hidden = false;
            mensajePerfil.style.color = "red";
            mensajePerfil.textContent = error.message;
        }

    } finally {

        botonPerfil.disabled = false;
    }
});

// Cerrar la sección del perfil

botonCerrarPerfil.addEventListener("click", function () {

    limpiarPerfil();
});
// =========================================
// GESTIÓN DE RESTAURANTES PROPIOS
// =========================================

// Referencias a los elementos del panel de gestión
const botonMisRestaurantes =
    document.getElementById("botonMisRestaurantes");

const seccionMisRestaurantes =
    document.getElementById("seccionMisRestaurantes");

const botonCerrarGestion =
    document.getElementById("botonCerrarGestion");

const totalRestaurantesPropios =
    document.getElementById("totalRestaurantesPropios");

const botonNuevoRestaurante =
    document.getElementById("botonNuevoRestaurante");

const mensajeGestionRestaurantes =
    document.getElementById("mensajeGestionRestaurantes");

const contenedorFormularioRestaurante =
    document.getElementById("contenedorFormularioRestaurante");

const listaRestaurantesPropios =
    document.getElementById("listaRestaurantesPropios");

// Referencias a los elementos del formulario
const tituloFormularioRestaurante =
    document.getElementById("tituloFormularioRestaurante");

const formRestaurante =
    document.getElementById("formRestaurante");

const idRestauranteEdicion =
    document.getElementById("idRestauranteEdicion");

const nombreRestaurante =
    document.getElementById("nombreRestaurante");

const ciudadRestaurante =
    document.getElementById("ciudadRestaurante");

const categoriaRestaurante =
    document.getElementById("categoriaRestaurante");

const descripcionRestaurante =
    document.getElementById("descripcionRestaurante");

const direccionRestaurante =
    document.getElementById("direccionRestaurante");

const botonGuardarRestaurante =
    document.getElementById("botonGuardarRestaurante");

const botonCancelarRestaurante =
    document.getElementById("botonCancelarRestaurante");

const mensajeFormularioRestaurante =
    document.getElementById("mensajeFormularioRestaurante");

    let versionGestionRestaurantes = 0;

    // Limpiar el panel de gestión de restaurantes
    function limpiarGestionRestaurantes() {
        versionGestionRestaurantes++;

            botonGuardarRestaurante.disabled = false;
            botonCancelarRestaurante.disabled = false;
            botonNuevoRestaurante.disabled = false;
            botonMisRestaurantes.disabled = false;
            botonCerrarGestion.disabled = false;

            seccionMisRestaurantes.hidden = true;
            contenedorFormularioRestaurante.hidden = true;

        formRestaurante.reset();

        idRestauranteEdicion.value = "";

        totalRestaurantesPropios.textContent = "0";

        listaRestaurantesPropios.replaceChildren();

        mensajeGestionRestaurantes.textContent = "";
        mensajeFormularioRestaurante.textContent = "";

        tituloFormularioRestaurante.textContent =
            "Nuevo restaurante";

        botonGuardarRestaurante.textContent =
            "Crear restaurante";
    }
    // Mostrar los restaurantes propios del establecimiento
    function mostrarRestaurantesPropios(restaurantes) {

        listaRestaurantesPropios.replaceChildren();

        // Actualizar el contador de restaurantes
        totalRestaurantesPropios.textContent = restaurantes.length;

        // Comprobar si existen restaurantes registrados
        if (restaurantes.length === 0) {

            const mensaje = document.createElement("p");

            mensaje.textContent =
                "Todavía no tienes ningún restaurante registrado.";

            listaRestaurantesPropios.appendChild(mensaje);

            return;
        }

        // Generar una tarjeta por cada restaurante
        restaurantes.forEach(restaurante => {

            const tarjeta = document.createElement("article");
            tarjeta.className = "tarjeta-restaurante-propio";

            const nombre = document.createElement("h3");
            nombre.textContent = restaurante.nombre;

            const ciudad = document.createElement("p");
            ciudad.textContent = "Ciudad: " + restaurante.ciudad;

            const categoria = document.createElement("p");
            categoria.textContent = "Categoría: " + restaurante.categoria;

            const descripcion = document.createElement("p");
            descripcion.textContent =
                restaurante.descripcion || "Sin descripción";

            const direccion = document.createElement("p");
            direccion.textContent = "Dirección: " +
                (restaurante.direccion || "No especificada");

            // Crear el contenedor de los botones
            const acciones = document.createElement("div");
            acciones.className = "acciones-restaurante-propio";

            // Botón para editar
            const botonEditar = document.createElement("button");

            botonEditar.type = "button";
            botonEditar.textContent = "Editar";

            botonEditar.addEventListener("click", () => {
                abrirFormularioEdicion(restaurante);
            });

            // Botón para eliminar
            const botonEliminar = document.createElement("button");

            botonEliminar.type = "button";
            botonEliminar.textContent = "Eliminar";
            botonEliminar.className = "boton-eliminar-restaurante";

            botonEliminar.addEventListener("click", () => {
                eliminarRestaurantePropio(restaurante);
            });

            // Incorporar los botones
            acciones.append(botonEditar, botonEliminar);

            // Incorporar los datos a la tarjeta
            tarjeta.append(
                nombre,
                ciudad,
                categoria,
                descripcion,
                direccion,
                acciones
            );

            // Incorporar la tarjeta al listado
            listaRestaurantesPropios.appendChild(tarjeta);
        });
    }
    // Consultar los restaurantes propios desde la API REST
    async function cargarRestaurantesPropios() {

        if (rolUsuarioActual !== "ESTABLECIMIENTO") {
            return;
        }

        const versionActual = ++versionGestionRestaurantes;

        listaRestaurantesPropios.replaceChildren();

        mensajeGestionRestaurantes.textContent =
            "Cargando tus restaurantes...";

        mensajeGestionRestaurantes.style.color = "#666666";

        try {

            const respuesta = await fetch(
                "/api/restaurantes/mis-restaurantes",
                {
                    method: "GET",
                    cache: "no-store",
                    credentials: "same-origin"
                }
            );

            // Ignorar respuestas de peticiones anteriores
            if (versionActual !== versionGestionRestaurantes ||
                rolUsuarioActual !== "ESTABLECIMIENTO" ||
                seccionMisRestaurantes.hidden) {
                return;
            }

            // Comprobar si la sesión sigue siendo válida
            if (respuesta.status === 401) {

                actualizarInterfazSesion(false);

                return;
            }

            if (!respuesta.ok) {

                const error = await respuesta.json().catch(() => ({}));

                throw new Error(
                    error.error || "No se pudieron cargar los restaurantes"
                );
            }

            const restaurantes = await respuesta.json();

            // Volver a comprobar el estado tras leer la respuesta
            if (versionActual !== versionGestionRestaurantes ||
                rolUsuarioActual !== "ESTABLECIMIENTO" ||
                seccionMisRestaurantes.hidden) {
                return;
            }

            mostrarRestaurantesPropios(restaurantes);

            mensajeGestionRestaurantes.textContent = "";

        } catch (error) {

            if (versionActual !== versionGestionRestaurantes ||
                rolUsuarioActual !== "ESTABLECIMIENTO" ||
                seccionMisRestaurantes.hidden) {
                return;
            }

            listaRestaurantesPropios.replaceChildren();

            totalRestaurantesPropios.textContent = "—";

            mensajeGestionRestaurantes.textContent = error.message;

            mensajeGestionRestaurantes.style.color = "#b91c1c";
        }
    }
    // Abrir el panel de gestión de restaurantes
    botonMisRestaurantes.addEventListener("click", async () => {

        if (rolUsuarioActual !== "ESTABLECIMIENTO") {
            return;
        }

        // Cerrar el perfil personal si está abierto
        limpiarPerfil();

        // Limpiar los datos anteriores del panel
        limpiarGestionRestaurantes();

        // Mostrar el panel de gestión
        seccionMisRestaurantes.hidden = false;

        const versionEsperada = versionGestionRestaurantes + 1;

        // Cargar los restaurantes del establecimiento
        await cargarRestaurantesPropios();

        // Comprobar que el panel continúa abierto
        if (rolUsuarioActual !== "ESTABLECIMIENTO" ||
            seccionMisRestaurantes.hidden ||
            versionEsperada !== versionGestionRestaurantes) {
            return;
        }

        // Desplazarse automáticamente hasta el panel
        seccionMisRestaurantes.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });
    });

    // Cerrar el panel de gestión de restaurantes
    botonCerrarGestion.addEventListener("click", () => {

        limpiarGestionRestaurantes();
    });
    // Abrir el formulario para crear un nuevo restaurante
    function abrirFormularioCreacion() {

        if (rolUsuarioActual !== "ESTABLECIMIENTO" ||
            seccionMisRestaurantes.hidden) {
            return;
        }

        formRestaurante.reset();

        idRestauranteEdicion.value = "";

        tituloFormularioRestaurante.textContent =
            "Nuevo restaurante";

        botonGuardarRestaurante.textContent =
            "Crear restaurante";

        mensajeFormularioRestaurante.textContent = "";
        mensajeGestionRestaurantes.textContent = "";

        contenedorFormularioRestaurante.hidden = false;

        contenedorFormularioRestaurante.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });

        nombreRestaurante.focus({ preventScroll: true });
    }
    // Abrir el formulario para editar un restaurante existente
    function abrirFormularioEdicion(restaurante) {

        if (rolUsuarioActual !== "ESTABLECIMIENTO" ||
            seccionMisRestaurantes.hidden) {
            return;
        }

        formRestaurante.reset();

        idRestauranteEdicion.value = restaurante.id;

        nombreRestaurante.value = restaurante.nombre;
        ciudadRestaurante.value = restaurante.ciudad;
        categoriaRestaurante.value = restaurante.categoria;

        descripcionRestaurante.value =
            restaurante.descripcion || "";

        direccionRestaurante.value =
            restaurante.direccion || "";

        tituloFormularioRestaurante.textContent =
            "Editar restaurante";

        botonGuardarRestaurante.textContent =
            "Guardar cambios";

        mensajeFormularioRestaurante.textContent = "";
        mensajeGestionRestaurantes.textContent = "";

        contenedorFormularioRestaurante.hidden = false;

        contenedorFormularioRestaurante.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });

        nombreRestaurante.focus({ preventScroll: true });
    }
    // Abrir el formulario de creación
    botonNuevoRestaurante.addEventListener("click", () => {

        abrirFormularioCreacion();
    });

    // Cancelar la creación o edición de un restaurante
    botonCancelarRestaurante.addEventListener("click", () => {

        formRestaurante.reset();

        idRestauranteEdicion.value = "";

        mensajeFormularioRestaurante.textContent = "";

        contenedorFormularioRestaurante.hidden = true;

        tituloFormularioRestaurante.textContent =
            "Nuevo restaurante";

        botonGuardarRestaurante.textContent =
            "Crear restaurante";
    });
    // Enviar el formulario de creación o edición de restaurantes
    formRestaurante.addEventListener("submit", async (evento) => {

        evento.preventDefault();

        // Comprobar los permisos y evitar envíos duplicados
        if (rolUsuarioActual !== "ESTABLECIMIENTO" ||
            seccionMisRestaurantes.hidden ||
            botonGuardarRestaurante.disabled) {
            return;
        }

        const versionActual = versionGestionRestaurantes;

        // Obtener el identificador del restaurante
        const id = idRestauranteEdicion.value;

        const esEdicion = id !== "";

        // Recoger los datos del formulario
        const datos = {
            nombre: nombreRestaurante.value.trim(),
            ciudad: ciudadRestaurante.value.trim(),
            categoria: categoriaRestaurante.value.trim(),
            descripcion: descripcionRestaurante.value.trim(),
            direccion: direccionRestaurante.value.trim()
        };

        // Validar los campos obligatorios
        if (!datos.nombre || !datos.ciudad || !datos.categoria) {

            mensajeFormularioRestaurante.textContent =
                "El nombre, la ciudad y la categoría son obligatorios.";

            mensajeFormularioRestaurante.style.color = "#b91c1c";

            return;
        }

        // Determinar la URL y el método HTTP
        const url = esEdicion
            ? "/api/restaurantes/" + id
            : "/api/restaurantes";

        const metodo = esEdicion ? "PUT" : "POST";

        // Deshabilitar los botones durante la petición
        botonGuardarRestaurante.disabled = true;
        botonCancelarRestaurante.disabled = true;
        botonNuevoRestaurante.disabled = true;

        botonMisRestaurantes.disabled = true;
        botonCerrarGestion.disabled = true;

        listaRestaurantesPropios
            .querySelectorAll("button")
            .forEach(boton => boton.disabled = true);

        mensajeFormularioRestaurante.textContent =
            "Guardando restaurante...";

        mensajeFormularioRestaurante.style.color = "#666666";

        try {

            // Enviar los datos con protección CSRF
            const respuesta = await fetchConCsrf(url, {
                method: metodo,
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(datos)
            });

            const resultado = await respuesta.json().catch(() => ({}));

            // Ignorar respuestas de sesiones o paneles anteriores
            if (versionActual !== versionGestionRestaurantes ||
                rolUsuarioActual !== "ESTABLECIMIENTO" ||
                seccionMisRestaurantes.hidden) {
                return;
            }

            // Comprobar si la sesión sigue siendo válida
            if (respuesta.status === 401) {

                actualizarInterfazSesion(false);

                return;
            }

            if (!respuesta.ok) {

                throw new Error(
                    resultado.error || "No se pudo guardar el restaurante"
                );
            }

            // Limpiar y ocultar el formulario
            formRestaurante.reset();

            idRestauranteEdicion.value = "";

            mensajeFormularioRestaurante.textContent = "";

            contenedorFormularioRestaurante.hidden = true;

           // Actualizar el catálogo público
           await cargarRestaurantes();

           // Comprobar que el panel sigue siendo el mismo
           if (versionActual !== versionGestionRestaurantes ||
               rolUsuarioActual !== "ESTABLECIMIENTO" ||
               seccionMisRestaurantes.hidden) {
               return;
           }

           // Actualizar el listado de restaurantes propios
           const versionRecarga = versionGestionRestaurantes + 1;

           await cargarRestaurantesPropios();

            if (versionRecarga !== versionGestionRestaurantes ||
                rolUsuarioActual !== "ESTABLECIMIENTO" ||
                seccionMisRestaurantes.hidden) {
                return;
            }

            // Mostrar el mensaje de éxito si se ha cargado el listado
            if (mensajeGestionRestaurantes.textContent === "") {

                mensajeGestionRestaurantes.textContent = esEdicion
                    ? "Restaurante actualizado correctamente."
                    : "Restaurante creado correctamente.";

                mensajeGestionRestaurantes.style.color = "#218838";
            }

        } catch (error) {

            if (versionActual !== versionGestionRestaurantes ||
                rolUsuarioActual !== "ESTABLECIMIENTO" ||
                seccionMisRestaurantes.hidden) {
                return;
            }

            mensajeFormularioRestaurante.textContent = error.message;

            mensajeFormularioRestaurante.style.color = "#b91c1c";

        } finally {

            // Restaurar los botones si corresponde al panel actual
            if (versionActual === versionGestionRestaurantes ||
                versionActual + 1 === versionGestionRestaurantes) {

                botonGuardarRestaurante.disabled = false;
                botonCancelarRestaurante.disabled = false;
                botonNuevoRestaurante.disabled = false;

                botonMisRestaurantes.disabled = false;
                botonCerrarGestion.disabled = false;

                listaRestaurantesPropios
                    .querySelectorAll("button")
                    .forEach(boton => boton.disabled = false);
            }
        }
    });
    // Eliminar un restaurante propio del establecimiento
    async function eliminarRestaurantePropio(restaurante) {

        // Comprobar los permisos y el estado del panel
        if (rolUsuarioActual !== "ESTABLECIMIENTO" ||
            seccionMisRestaurantes.hidden ||
            botonGuardarRestaurante.disabled) {
            return;
        }

        // Solicitar confirmación antes de eliminar
        const confirmado = window.confirm(
            '¿Estás seguro de que deseas eliminar "' +
            restaurante.nombre +
            '"?\n\nEsta acción no se puede deshacer.'
        );

        if (!confirmado) {
            return;
        }

        const versionActual = versionGestionRestaurantes;
        let versionOperacion = versionActual;

        // Deshabilitar los botones durante la petición
        botonGuardarRestaurante.disabled = true;
        botonCancelarRestaurante.disabled = true;
        botonNuevoRestaurante.disabled = true;
        botonMisRestaurantes.disabled = true;
        botonCerrarGestion.disabled = true;

        listaRestaurantesPropios
            .querySelectorAll("button")
            .forEach(boton => boton.disabled = true);

        mensajeGestionRestaurantes.textContent =
            "Eliminando restaurante...";

        mensajeGestionRestaurantes.style.color = "#666666";

        try {

            // Enviar la petición DELETE con protección CSRF
            const respuesta = await fetchConCsrf(
                "/api/restaurantes/" + restaurante.id,
                {
                    method: "DELETE"
                }
            );

            // Ignorar respuestas de paneles anteriores
            if (versionActual !== versionGestionRestaurantes ||
                rolUsuarioActual !== "ESTABLECIMIENTO" ||
                seccionMisRestaurantes.hidden) {
                return;
            }

            // Comprobar si la sesión sigue siendo válida
            if (respuesta.status === 401) {

                actualizarInterfazSesion(false);

                return;
            }

            // Gestionar los errores devueltos por el servidor
            if (!respuesta.ok) {

                const error = await respuesta.json().catch(() => ({}));

                throw new Error(
                    error.error || "No se pudo eliminar el restaurante"
                );
            }

            // Cerrar el formulario si se estaba editando
            // el restaurante que acaba de eliminarse
            if (idRestauranteEdicion.value === String(restaurante.id)) {

                formRestaurante.reset();

                idRestauranteEdicion.value = "";

                mensajeFormularioRestaurante.textContent = "";

                contenedorFormularioRestaurante.hidden = true;
            }

            // Actualizar el catálogo público
            await cargarRestaurantes();

            // Comprobar que el panel sigue siendo el mismo
            if (versionActual !== versionGestionRestaurantes ||
                rolUsuarioActual !== "ESTABLECIMIENTO" ||
                seccionMisRestaurantes.hidden) {
                return;
            }

            // Actualizar el listado de restaurantes propios
            versionOperacion = versionGestionRestaurantes + 1;

            await cargarRestaurantesPropios();

            if (versionOperacion !== versionGestionRestaurantes ||
                rolUsuarioActual !== "ESTABLECIMIENTO" ||
                seccionMisRestaurantes.hidden) {
                return;
            }

            // Mostrar el mensaje de éxito
            if (mensajeGestionRestaurantes.textContent === "") {

                mensajeGestionRestaurantes.textContent =
                    "Restaurante eliminado correctamente.";

                mensajeGestionRestaurantes.style.color = "#218838";
            }

        } catch (error) {

            if (versionOperacion !== versionGestionRestaurantes ||
                rolUsuarioActual !== "ESTABLECIMIENTO" ||
                seccionMisRestaurantes.hidden) {
                return;
            }

            mensajeGestionRestaurantes.textContent = error.message;

            mensajeGestionRestaurantes.style.color = "#b91c1c";

        } finally {

            // Restaurar los botones del panel actual
            if (versionOperacion === versionGestionRestaurantes &&
                rolUsuarioActual === "ESTABLECIMIENTO" &&
                !seccionMisRestaurantes.hidden) {

                botonGuardarRestaurante.disabled = false;
                botonCancelarRestaurante.disabled = false;
                botonNuevoRestaurante.disabled = false;
                botonMisRestaurantes.disabled = false;
                botonCerrarGestion.disabled = false;

                listaRestaurantesPropios
                    .querySelectorAll("button")
                    .forEach(boton => boton.disabled = false);
            }
        }
    }
// Cargar el catálogo y el selector de restaurantes
cargarRestaurantes();

// Revisar la sesión al abrir FoodRoute
comprobarSesion();