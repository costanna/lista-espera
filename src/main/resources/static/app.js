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

const anadir = (padre, etiqueta, texto, clase) => {
    const elemento = document.createElement(etiqueta);
    elemento.textContent = texto;
    elemento.className = clase;
    padre.appendChild(elemento);
    return elemento;
};

const vaciar = (selector) => {
    document.querySelector(selector).textContent = '';
};

const ponerTotal = (selector, total) => {
    document.querySelector(selector).textContent = total;
};

const pintarHuecos = (huecos) => {
    vaciar('#huecos');
    const tabla = document.querySelector('#huecos');
    let diaAnterior = '';
    let libres = 0;
    for (const hueco of huecos) {
        const diaHueco = dia(hueco.inicio);
        if (diaHueco !== diaAnterior) {
            const cabecera = anadir(tabla, 'tr', '', 'dia');
            const celda = anadir(cabecera, 'td', diaHueco, '');
            celda.colSpan = 4;
            diaAnterior = diaHueco;
        }

        const fila = anadir(tabla, 'tr', '', '');
        anadir(fila, 'td', hora(hueco.inicio), '');
        if (hueco.paciente === null) {
            libres++;
            anadir(fila, 'td', 'Sin asignar', 'detalle');
            anadir(fila, 'td', 'Libre', 'estado libre');
            anadir(fila, 'td', '', '');
        } else {
            anadir(fila, 'td', hueco.paciente.nombre, '');
            anadir(fila, 'td', 'Reservada', 'estado');
            const celda = anadir(fila, 'td', '', '');
            celda.appendChild(crearBoton('Cancelar cita', '/api/huecos/' + hueco.id + '/cancelar'));
        }
    }
    ponerTotal('#total-libres', libres);
};

const pintarOfertas = (ofertas) => {
    vaciar('#ofertas');
    const lista = document.querySelector('#ofertas');
    for (const oferta of ofertas) {
        const fila = anadir(lista, 'li', '', '');
        anadir(fila, 'strong', oferta.paciente.nombre, '');
        anadir(fila, 'span', 'Cita del ' + fecha(oferta.hueco.inicio), 'detalle');
        anadir(fila, 'span', 'Responder antes del ' + fecha(oferta.fechaLimite), 'limite');
        const aceptar = crearBoton('Aceptar', '/api/ofertas/' + oferta.id + '/aceptar');
        aceptar.className = 'principal';
        fila.appendChild(aceptar);
        fila.appendChild(crearBoton('Rechazar', '/api/ofertas/' + oferta.id + '/rechazar'));
    }
    ponerTotal('#total-ofertas', ofertas.length);
};

const pintarPacientes = (pacientes) => {
    vaciar('#pacientes');
    const lista = document.querySelector('#pacientes');
    for (const paciente of pacientes) {
        const fila = anadir(lista, 'li', '', '');
        anadir(fila, 'strong', paciente.nombre, '');
        anadir(fila, 'span', paciente.telefono, 'detalle');
    }
    ponerTotal('#total-pacientes', pacientes.length);
};

const nombresEstado = {
    ACEPTADA: 'Aceptada',
    RECHAZADA: 'Rechazada',
    CADUCADA: 'Caducada'
};

const pintarHistorial = (ofertas) => {
    vaciar('#historial');
    const lista = document.querySelector('#historial');
    for (const oferta of ofertas) {
        const fila = anadir(lista, 'li', '', '');
        anadir(fila, 'strong', oferta.paciente.nombre + ': ' + nombresEstado[oferta.estado], '');
        anadir(fila, 'span', 'Cita del ' + fecha(oferta.hueco.inicio), 'detalle');
    }
};

const cargar = async () => {
    try {
        const huecos = await pedir('/api/huecos');
        const ofertas = await pedir('/api/ofertas');
        const pacientes = await pedir('/api/pacientes');
        const historial = await pedir('/api/ofertas/historial');

        pintarHuecos(huecos);
        pintarOfertas(ofertas);
        pintarPacientes(pacientes);
        pintarHistorial(historial);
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
