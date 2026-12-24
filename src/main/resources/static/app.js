const mensaje = document.querySelector('#mensaje');
const formulario = document.querySelector('#formulario');

const botonTema = document.querySelector('#tema');

// Los colores de cada tema están en estilos.css
const ponerTema = (tema) => {
    document.documentElement.dataset.tema = tema;
    let etiqueta = 'Cambiar a modo oscuro';
    if (tema === 'dark') {
        etiqueta = 'Cambiar a modo claro';
    }
    botonTema.setAttribute('aria-label', etiqueta);
};

let temaActual = localStorage.getItem('tema');
if (temaActual === null) {
    temaActual = 'light';
    if (window.matchMedia('(prefers-color-scheme: dark)').matches) {
        temaActual = 'dark';
    }
}
ponerTema(temaActual);

botonTema.addEventListener('click', () => {
    if (temaActual === 'dark') {
        temaActual = 'light';
    } else {
        temaActual = 'dark';
    }
    localStorage.setItem('tema', temaActual);
    ponerTema(temaActual);
});

const fecha = (texto) => {
    const opciones = { dateStyle: 'full', timeStyle: 'short' };
    return new Date(texto).toLocaleString('es-ES', opciones);
};

const dia = (texto) => {
    const opciones = { weekday: 'long', day: 'numeric', month: 'long' };
    return new Date(texto).toLocaleDateString('es-ES', opciones);
};

const hora = (texto) => {
    const opciones = { hour: '2-digit', minute: '2-digit' };
    return new Date(texto).toLocaleTimeString('es-ES', opciones);
};

const pedir = async (url, opciones) => {
    const respuesta = await fetch(url, opciones);
    if (!respuesta.ok) {
        throw new Error(respuesta.status);
    }
    const texto = await respuesta.text();
    if (texto === '') {
        return null;
    }
    return JSON.parse(texto);
};

const enviar = async (url, opciones) => {
    mensaje.textContent = '';
    try {
        await pedir(url, opciones);
    } catch (error) {
        mensaje.textContent = 'No se ha podido completar la acción. Revisa los datos e inténtalo de nuevo.';
    }
    await cargar();
};

const crearBoton = (texto, url) => {
    const boton = document.createElement('button');
    boton.textContent = texto;
    boton.addEventListener('click', () => enviar(url, { method: 'POST' }));
    return boton;
};

const crearFila = (lista, texto) => {
    const fila = document.createElement('li');
    fila.textContent = texto;
    document.querySelector(lista).appendChild(fila);
    return fila;
};

const anadirTexto = (fila, clase, texto) => {
    const trozo = document.createElement('span');
    trozo.className = clase;
    trozo.textContent = texto;
    fila.appendChild(trozo);
};

const vaciar = (lista) => {
    document.querySelector(lista).textContent = '';
};

const pintarHuecos = (huecos) => {
    vaciar('#huecos');
    let diaAnterior = '';
    for (const hueco of huecos) {
        const diaHueco = dia(hueco.inicio);
        if (diaHueco !== diaAnterior) {
            const cabecera = crearFila('#huecos', diaHueco);
            cabecera.className = 'dia';
            diaAnterior = diaHueco;
        }

        const fila = crearFila('#huecos', '');
        anadirTexto(fila, 'hora', hora(hueco.inicio));
        if (hueco.paciente === null) {
            anadirTexto(fila, 'libre', 'Libre');
        } else {
            anadirTexto(fila, 'nombre', hueco.paciente.nombre);
            fila.appendChild(crearBoton('Cancelar cita', '/api/huecos/' + hueco.id + '/cancelar'));
        }
    }
};

const pintarOfertas = (ofertas) => {
    vaciar('#ofertas');
    for (const oferta of ofertas) {
        const texto = oferta.paciente.nombre + ', para el ' + fecha(oferta.hueco.inicio);
        const fila = crearFila('#ofertas', texto);
        anadirTexto(fila, 'limite', 'Responder antes del ' + fecha(oferta.fechaLimite));
        fila.appendChild(crearBoton('Aceptar', '/api/ofertas/' + oferta.id + '/aceptar'));
        fila.appendChild(crearBoton('Rechazar', '/api/ofertas/' + oferta.id + '/rechazar'));
    }
};

const pintarPacientes = (pacientes) => {
    vaciar('#pacientes');
    for (const paciente of pacientes) {
        crearFila('#pacientes', paciente.nombre + ' (' + paciente.telefono + ')');
    }
};

const cargar = async () => {
    try {
        const huecos = await pedir('/api/huecos');
        const ofertas = await pedir('/api/ofertas');
        const pacientes = await pedir('/api/pacientes');

        pintarHuecos(huecos);
        pintarOfertas(ofertas);
        pintarPacientes(pacientes);
    } catch (error) {
        mensaje.textContent = 'No se han podido cargar los datos. Recarga la página.';
    }
};

formulario.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    const datos = new FormData(formulario);
    const paciente = {
        nombre: datos.get('nombre'),
        telefono: datos.get('telefono'),
        dias: datos.getAll('dias'),
        franjas: datos.getAll('franjas')
    };
    await enviar('/api/pacientes', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(paciente)
    });
    if (mensaje.textContent === '') {
        formulario.reset();
    }
});

cargar();
