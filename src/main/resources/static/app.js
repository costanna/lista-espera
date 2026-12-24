const mensaje = document.querySelector('#mensaje');
const formulario = document.querySelector('#formulario');

const botonTema = document.querySelector('#tema');

// color-scheme hace que el navegador pinte fondo, texto y controles en claro u oscuro
const ponerTema = (tema) => {
    document.documentElement.style.colorScheme = tema;
    let icono = '🌙';
    let etiqueta = 'Cambiar a modo oscuro';
    if (tema === 'dark') {
        icono = '☀️';
        etiqueta = 'Cambiar a modo claro';
    }
    botonTema.textContent = icono;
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

const vaciar = (lista) => {
    document.querySelector(lista).textContent = '';
};

const cargar = async () => {
    try {
        const huecos = await pedir('/api/huecos');
        const ofertas = await pedir('/api/ofertas');
        const pacientes = await pedir('/api/pacientes');

        vaciar('#huecos');
        for (const hueco of huecos) {
            if (hueco.paciente === null) {
                crearFila('#huecos', fecha(hueco.inicio) + ': libre');
            } else {
                const fila = crearFila('#huecos', fecha(hueco.inicio) + ': ' + hueco.paciente.nombre);
                fila.appendChild(crearBoton('Cancelar cita', '/api/huecos/' + hueco.id + '/cancelar'));
            }
        }

        vaciar('#ofertas');
        for (const oferta of ofertas) {
            const texto = oferta.paciente.nombre + ', para el ' + fecha(oferta.hueco.inicio)
                + '. Responder antes del ' + fecha(oferta.fechaLimite);
            const fila = crearFila('#ofertas', texto);
            fila.appendChild(crearBoton('Aceptar', '/api/ofertas/' + oferta.id + '/aceptar'));
            fila.appendChild(crearBoton('Rechazar', '/api/ofertas/' + oferta.id + '/rechazar'));
        }

        vaciar('#pacientes');
        for (const paciente of pacientes) {
            crearFila('#pacientes', paciente.nombre + ' (' + paciente.telefono + ')');
        }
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
