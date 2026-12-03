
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
