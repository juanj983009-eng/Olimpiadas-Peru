/**
 * atletas.js - Capa de Integracion Frontend a Backend
 * Olimpiadas PERU 2026
 */

'use strict';

const MAPEO_ISO = {
    'PER': 'pe', 'USA': 'us', 'FRA': 'fr', 'CHN': 'cn', 'JPN': 'jp',
    'BRA': 'br', 'ARG': 'ar', 'COL': 'co', 'CHI': 'cl', 'ECU': 'ec',
    'BEL': 'be', 'DNK': 'dk', 'JAM': 'jm', 'MEX': 'mx', 'POL': 'pl',
    'ZAF': 'za', 'SWE': 'se', 'CHE': 'ch', 'TUR': 'tr', 'URY': 'uy',
    'EGY': 'eg', 'ESP': 'es', 'ETH': 'et', 'FIN': 'fi', 'GRE': 'gr',
    'IND': 'in', 'ITA': 'it', 'GER': 'de', 'GBR': 'gb', 'AUS': 'au',
    'BOL': 'bo', 'CAN': 'ca', 'VEN': 've', 'PAR': 'py', 'GTM': 'gt',
    'CUB': 'cu', 'CRC': 'cr', 'PAN': 'pa', 'SLV': 'sv', 'HND': 'hn'
};

function obtenerUrlBandera(codigoIso3, esGrande = false) {
    if (!codigoIso3) return 'https://flagcdn.com/16x12/un.png'; // Fallback ONU global directo del CDN
    
    const limpio = codigoIso3.toUpperCase().trim();
    const iso2 = MAPEO_ISO[limpio] || limpio.substring(0, 2).toLowerCase();
    
    const dimension = esGrande ? 'w40' : '16x12';
    return `https://flagcdn.com/${dimension}/${iso2}.png`;
}

/**
 * Endpoint del Servlet de atletas resuelto dinamicamente segun el origen del navegador.
 */
const API_ATLETAS_URL = `${window.location.origin}/api/atletas`;

document.addEventListener('DOMContentLoaded', () => {
    inicializarEventos();
    cargarAtletas();
});

function inicializarEventos() {
    const filtroDisciplina = document.getElementById('filtro-disciplina');
    if (filtroDisciplina) {
        filtroDisciplina.addEventListener('change', filtrarAtletas);
    }

    const filtroDelegacion = document.getElementById('filtro-delegacion');
    if (filtroDelegacion) {
        filtroDelegacion.addEventListener('change', filtrarAtletas);
    }
}

function filtrarAtletas() {
    const valorDisciplina = document.getElementById('filtro-disciplina')?.value || '';
    const valorPais = document.getElementById('filtro-delegacion')?.value || '';
    cargarAtletas(valorDisciplina, valorPais);
}

/**
 * Realiza la peticion GET para obtener atletas y delega el renderizado.
 */
async function cargarAtletas(valorDisciplina = '', valorPais = '') {
    const tbody         = document.getElementById('tbody-atletas');
    const contadorBadge = document.getElementById('contador-atletas');
    const zonaError     = document.getElementById('zona-error');

    mostrarSpinner(tbody);

    try {
        const url = `${window.location.origin}/api/atletas?disciplina=${encodeURIComponent(valorDisciplina)}&pais=${encodeURIComponent(valorPais)}`;
        const respuesta = await fetch(url, {
            method:  'GET',
            headers: { 'Accept': 'application/json' }
        });

        if (!respuesta.ok) {
            throw new Error(`El servidor respondio con HTTP ${respuesta.status}`);
        }

        const atletas = await respuesta.json();

        if (contadorBadge) {
            contadorBadge.textContent = atletas.length;
        }

        if (atletas.length === 0) {
            mostrarTablaVacia(tbody);
        } else {
            renderTabla(tbody, atletas);
        }

    } catch (errorRed) {
        console.error('[atletas.js] Error de red:', errorRed);
        mostrarError(tbody, zonaError, errorRed.message);
    }
}

/**
 * Construye y añade las filas al tbody de la tabla.
 * @param {HTMLTableSectionElement} tbody Cuerpo de la tabla
 * @param {Array<Object>} atletas Lista de atletas
 */
function renderTabla(tbody, atletas) {
    const labelDisciplina = {
        atletismo: 'Atletismo',
        natacion:  'Natación',
        voley:     'Vóley',
        ciclismo:  'Ciclismo',
        judo:      'Judo',
        boxeo:     'Boxeo'
    };

    const labelCategoria = {
        juvenil: 'Juvenil (Sub-18)',
        mayores: 'Mayores (Open)',
        masters: 'Másters (+35)'
    };

    const iconosDisciplina = {
        atletismo: '<i class="bi bi-activity me-1"></i>',
        natacion:  '<i class="bi bi-water me-1"></i>',
        voley:     '<i class="bi bi-volleyball me-1"></i>',
        ciclismo:  '<i class="bi bi-bicycle me-1"></i>',
        judo:      '<i class="bi bi-people me-1"></i>',
        boxeo:     '<i class="bi bi-person-fill me-1"></i>'
    };

    tbody.innerHTML = atletas.map((a, index) => {
        const disciplinaLabel = labelDisciplina[a.disciplina] || a.disciplina;
        const categoriaLabel  = labelCategoria[a.categoria]   || a.categoria;
        const icono           = iconosDisciplina[a.disciplina] || '<i class="bi bi-award me-1"></i>';

        let fechaFormateada = '—';
        if (a.fechaRegistro) {
            const fecha = new Date(a.fechaRegistro);
            fechaFormateada = fecha.toLocaleDateString('es-PE', {
                year:  'numeric',
                month: 'short',
                day:   '2-digit'
            });
        }

        return `
        <tr class="fila-atleta animate__animated animate__fadeInUp" style="animation-delay: ${index * 40}ms; animation-fill-mode: both;">
            <td class="text-center">
                <span class="badge-id">#${a.id}</span>
            </td>
            <td>
                <div class="atleta-nombre">
                    <span class="avatar-initials">${obtenerIniciales(a.nombres, a.apellidos)}</span>
                    <div>
                        <div class="fw-semibold">${escapeHtml(a.nombres)} ${escapeHtml(a.apellidos)}</div>
                        <div class="text-muted small">${escapeHtml(a.dni)}</div>
                    </div>
                </div>
            </td>
            <td>
                <div class="d-flex align-items-center gap-2">
                    <img src="${obtenerUrlBandera(a.paisCodigo)}"
                         width="16"
                         height="12"
                         alt="Bandera de ${escapeHtml(a.paisCodigo)}"
                         onerror="this.onerror=null; this.src='https://flagcdn.com/16x12/un.png';">
                    <span class="badge-delegacion">${escapeHtml(a.paisCodigo)}</span>
                </div>
            </td>
            <td>
                <span class="badge-disciplina">
                    ${icono} ${escapeHtml(disciplinaLabel)}
                </span>
            </td>
            <td>
                <span class="badge-categoria">${escapeHtml(categoriaLabel)}</span>
            </td>
            <td class="text-center text-muted small">${fechaFormateada}</td>
            <td>
                <div class="d-flex justify-content-center gap-2">
                    <button class="btn btn-sm btn-outline-primary btn-editar hvr-grow-shadow" onclick="prepararEdicion(${a.id})">
                        <i class="bi bi-pencil-fill me-1"></i>Editar
                    </button>
                    <button class="btn btn-sm btn-outline-danger btn-eliminar hvr-grow-shadow" onclick="confirmarEliminacion(${a.id})">
                        <i class="bi bi-trash-fill me-1"></i>Eliminar
                    </button>
                </div>
            </td>
        </tr>`;
    }).join('');
}

/**
 * Muestra el spinner de carga.
 * @param {HTMLElement} tbody Cuerpo de la tabla
 */
function mostrarSpinner(tbody) {
    tbody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center py-5">
                <div class="spinner-olimpico" role="status" aria-label="Cargando atletas">
                    <div class="spinner-ring"></div>
                </div>
                <p class="mt-3 text-muted" style="font-size: 0.9rem;">Consultando base de datos...</p>
            </td>
        </tr>`;
}

/**
 * Muestra mensaje de tabla vacia.
 * @param {HTMLElement} tbody Cuerpo de la tabla
 */
function mostrarTablaVacia(tbody) {
    tbody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center py-5">
                <i class="bi bi-person-slash" style="font-size: 3rem; color: #CBD5E1;"></i>
                <p class="mt-3 text-muted">No hay atletas registrados aun.</p>
                <a href="registro" class="btn-registro-mini">
                    <i class="bi bi-person-plus-fill me-1"></i>Registrar el primero
                </a>
            </td>
        </tr>`;
}

/**
 * Muestra el mensaje de error de red.
 * @param {HTMLElement} tbody Cuerpo de la tabla
 * @param {HTMLElement|null} zonaError Contenedor de error
 * @param {string} mensaje Mensaje de error
 */
function mostrarError(tbody, zonaError, mensaje) {
    tbody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center py-4 text-danger">
                <i class="bi bi-x-circle-fill" style="font-size:2rem;"></i>
                <p class="mt-2 mb-0"><strong>No se pudo conectar con el servidor.</strong></p>
                <p class="text-muted small">Verifique que Tomcat este corriendo.</p>
            </td>
        </tr>`;

    if (zonaError) {
        zonaError.textContent = mensaje;
        zonaError.removeAttribute('hidden');
    }
}

/**
 * Obtiene las iniciales de un atleta.
 * @param {string} nombres Nombres del atleta
 * @param {string} apellidos Apellidos del atleta
 * @returns {string} Iniciales en mayusculas
 */
function obtenerIniciales(nombres, apellidos) {
    const n = (nombres  || '').charAt(0).toUpperCase();
    const a = (apellidos || '').charAt(0).toUpperCase();
    return n + a;
}

/**
 * Escapa caracteres HTML para prevenir XSS.
 * @param {string} str Cadena a escapar
 * @returns {string} Cadena escapada
 */
function escapeHtml(str) {
    if (!str) return '';
    return str
        .replace(/&/g,  '&amp;')
        .replace(/</g,  '&lt;')
        .replace(/>/g,  '&gt;')
        .replace(/"/g,  '&quot;')
        .replace(/'/g,  '&#039;');
}

/**
 * Redirige al formulario de registro en modo edicion.
 * @param {number} id Identificador del atleta
 */
window.prepararEdicion = function(id) {
    window.location.href = `registro?id=${id}`;
};

/**
 * Solicita confirmacion y ejecuta la baja logica del atleta.
 * @param {number} id Identificador del atleta
 */
window.confirmarEliminacion = async function(id) {
    if (!confirm('¿Esta seguro de que desea eliminar a este atleta del registro oficial?')) {
        return;
    }
    try {
        const respuesta = await fetch(`${API_ATLETAS_URL}?id=${id}`, {
            method: 'DELETE'
        });
        if (!respuesta.ok) {
            throw new Error(`Fallo al eliminar: HTTP ${respuesta.status}`);
        }
        const datos = await respuesta.json();
        if (datos.exito) {
            cargarAtletas();
        } else {
            alert(`Error: ${datos.mensaje}`);
        }
    } catch (error) {
        console.error('[atletas.js] Error al eliminar atleta:', error);
        alert(`Ocurrio un error al eliminar al atleta: ${error.message}`);
    }
};
