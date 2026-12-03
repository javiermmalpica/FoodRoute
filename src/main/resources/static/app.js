
const buscador = document.getElementById("buscarCiudad");

const tarjetas = document.querySelectorAll(".tarjeta");

buscador.addEventListener("input", function () {

    const ciudadBuscada = buscador.value.toLowerCase().trim();

    tarjetas.forEach(function (tarjeta) {

        const ciudad = tarjeta.dataset.ciudad;

        if (ciudad.includes(ciudadBuscada)) {
            tarjeta.style.display = "";
        } else {
            tarjeta.style.display = "none";
        }

    });

});
