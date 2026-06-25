/**
 * resultados.js - Capa de Integracion Frontend a Backend
 * Olimpiadas PERU 2026
 *
 * Responsabilidades:
 *   - Cargar y renderizar el cronograma de competencias (GET /api/competencias)
 *   - Registrar nuevas competencias desde el modal de administracion (POST /api/competencias)
 *   - Finalizar competencias con asignacion de podio dinamico (PUT /api/competencias)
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

const CONFIG_ESTILOS_DISCIPLINAS = {
    'atletismo': { bg: '#CC1F26', text: '#FFFFFF' },
    'natacion':  { bg: '#0EA5E9', text: '#FFFFFF' },
    'voley':     { bg: '#F59E0B', text: '#FFFFFF' },
    'ciclismo':  { bg: '#10B981', text: '#FFFFFF' },
    'judo':      { bg: '#8B5CF6', text: '#FFFFFF' },
    'gimnasia':  { bg: '#EC4899', text: '#FFFFFF' }
};

function obtenerEstiloBadge(disciplina) {
    const estiloFallback = 'background-color: #64748B; color: #FFFFFF; font-weight: 600; text-transform: uppercase; padding: 6px 14px; border-radius: 6px; font-size: 0.75rem; display: inline-block; min-width: 90px; text-align: center;';
    if (!disciplina) return estiloFallback;
    
    const claveLimpia = disciplina.toLowerCase()
                                  .trim()
                                  .normalize("NFD")
                                  .replace(/[\u0300-\u036f]/g, "");
                                  
    const configuracion = CONFIG_ESTILOS_DISCIPLINAS[claveLimpia];
    if (configuracion) {
        return `background-color: ${configuracion.bg}; color: ${configuracion.text}; font-weight: 600; text-transform: uppercase; padding: 6px 14px; border-radius: 6px; font-size: 0.75rem; display: inline-block; min-width: 90px; text-align: center;`;
    }
    return estiloFallback;
}

const API_COMPETENCIAS_URL = `${window.location.origin}/api/competencias`;
const API_ATLETAS_URL      = `${window.location.origin}/api/atletas`;

// ─────────────────────────────────────────────────────────────────────────────
// Instancias de Modal Bootstrap (inicializadas tras DOMContentLoaded)
// ─────────────────────────────────────────────────────────────────────────────
let modalNuevaCompetencia = null;
let modalRegistrarPodio   = null;

document.addEventListener('DOMContentLoaded', () => {
    // Inicializar modales Bootstrap
    const elModalNueva = document.getElementById('modal-nueva-competencia');
    const elModalPodio = document.getElementById('modal-registrar-podio');
    if (elModalNueva) modalNuevaCompetencia = new bootstrap.Modal(elModalNueva);
    if (elModalPodio) {
        modalRegistrarPodio = new bootstrap.Modal(elModalPodio);
        
        // Limpieza total al ocultarse (reset de ciclo de vida)
        elModalPodio.addEventListener('hidden.bs.modal', function () {
            const form = document.getElementById('form-registrar-podio');
            if (form) form.reset();
            const feedback = document.getElementById('feedback-podio');
            if (feedback) feedback.hidden = true;
            // Forzar la remoción de cualquier backdrop huérfano en el DOM por seguridad
            document.querySelectorAll('.modal-backdrop').forEach(el => el.remove());
            document.body.style.overflow = 'auto'; // Restaurar el scroll de la página
        });
    }

    // Vincular el formulario de nueva competencia
    const formNueva = document.getElementById('form-nueva-competencia');
    if (formNueva) {
        formNueva.addEventListener('submit', manejarSubmitNuevaCompetencia);
    }

    // Vincular el formulario de podio
    const formPodio = document.getElementById('form-registrar-podio');
    if (formPodio) {
        formPodio.addEventListener('submit', manejarSubmitPodio);
    }

    // Event delegation para abrir modal de podio
    const tbody = document.getElementById('tbody-competencias');
    if (tbody) {
        tbody.addEventListener('click', manejarClickRegistrarPodio);
    }

    cargarCompetencias();
});

// ─────────────────────────────────────────────────────────────────────────────
// SECCION 1 — Carga y renderizado del cronograma (GET)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Realiza la peticion GET y delega el renderizado al tbody del cronograma.
 */
async function cargarCompetencias() {
    const tbody = document.getElementById('tbody-competencias');
    if (!tbody) {
        console.error('[resultados.js] No se encontro el contenedor #tbody-competencias.');
        return;
    }

    mostrarSpinner(tbody);

    try {
        const respuesta = await fetch(API_COMPETENCIAS_URL, {
            method: 'GET',
            headers: { 'Accept': 'application/json' }
        });

        if (!respuesta.ok) {
            throw new Error(`El servidor respondio con HTTP ${respuesta.status}`);
        }

        const competencias = await respuesta.json();

        if (competencias.length === 0) {
            mostrarTablaVacia(tbody);
        } else {
            renderCompetencias(tbody, competencias);
        }

    } catch (errorRed) {
        console.error('[resultados.js] Error al consultar competencias:', errorRed);
        mostrarError(tbody, errorRed.message);
    }
}

/**
 * Renderiza el cronograma de competencias de forma dinamica.
 * Para filas con estado EN_VIVO o PROGRAMADO añade el boton de registro de resultados.
 * @param {HTMLTableSectionElement} tbody Elemento contenedor
 * @param {Array<Object>} competencias Lista de competencias obtenidas de la API
 */
function renderCompetencias(tbody, competencias) {
    tbody.innerHTML = competencias.map((c, index) => {
        const inlineStyles = obtenerEstiloBadge(c.disciplina);
        const badgeHtml = `<span class="badge-disciplina-olimpica" style="${inlineStyles}">${escapeHtml(c.disciplina)}</span>`;

        // Formateo de fecha y hora local en dos lineas
        let fechaStr = '—';
        let horaStr  = '—';
        if (c.fechaHora) {
            const fecha = new Date(c.fechaHora);
            fechaStr = fecha.toLocaleDateString('es-PE', {
                day: '2-digit', month: 'short', year: 'numeric'
            });
            horaStr = fecha.toLocaleTimeString('es-PE', {
                hour: '2-digit', minute: '2-digit', hour12: true
            });
        }

        // Badge de estado condicional
        let badgeEstadoHtml = '';
        if (c.estado === 'FINALIZADO') {
            badgeEstadoHtml = '<span class="status-indicator finalizado"><i class="bi bi-check-circle-fill" aria-hidden="true"></i>Finalizado</span>';
        } else if (c.estado === 'EN_VIVO') {
            badgeEstadoHtml = '<span class="status-indicator en-vivo"><i class="bi bi-broadcast" aria-hidden="true"></i>En Vivo</span>';
        } else {
            badgeEstadoHtml = '<span class="status-indicator programado"><i class="bi bi-clock-fill" aria-hidden="true"></i>Programado</span>';
        }

        // Podio o boton de accion segun estado
        let podioHtml = '';
        if (c.estado === 'FINALIZADO') {
            const oroItem = c.oroAtleta ? `
                <div class="podio-item oro" title="Oro">
                    <i class="bi bi-award-fill text-warning" aria-hidden="true"></i>
                    <img src="${obtenerUrlBandera(c.oroPais)}"
                         width="16" height="12" alt="Bandera"
                         class="flag-shadow"
                         onerror="this.onerror=null; this.src='https://flagcdn.com/16x12/un.png';">
                    <span class="text-truncate" style="max-width: 120px;">${escapeHtml(c.oroAtleta)}</span>
                </div>` : '';

            const plataItem = c.plataAtleta ? `
                <div class="podio-item plata" title="Plata">
                    <i class="bi bi-award-fill text-secondary" aria-hidden="true"></i>
                    <img src="${obtenerUrlBandera(c.plataPais)}"
                         width="16" height="12" alt="Bandera"
                         class="flag-shadow"
                         onerror="this.onerror=null; this.src='https://flagcdn.com/16x12/un.png';">
                    <span class="text-truncate" style="max-width: 120px;">${escapeHtml(c.plataAtleta)}</span>
                </div>` : '';

            const bronceItem = c.bronceAtleta ? `
                <div class="podio-item bronce" title="Bronce">
                    <i class="bi bi-award-fill text-danger" aria-hidden="true"></i>
                    <img src="${obtenerUrlBandera(c.broncePais)}"
                         width="16" height="12" alt="Bandera"
                         class="flag-shadow"
                         onerror="this.onerror=null; this.src='https://flagcdn.com/16x12/un.png';">
                    <span class="text-truncate" style="max-width: 120px;">${escapeHtml(c.bronceAtleta)}</span>
                </div>` : '';

            podioHtml = (oroItem || plataItem || bronceItem)
                ? `<div class="podio-horizontal-layout">${oroItem}${plataItem}${bronceItem}</div>`
                : '<div class="text-center py-2"><span class="text-muted small">Sin podio registrado</span></div>';

        } else {
            // Estado EN_VIVO o PROGRAMADO: mostrar boton de accion de administracion
            podioHtml = `
                <div class="text-center">
                    <button type="button"
                            class="btn btn-sm btn-outline-primary hvr-grow-shadow btn-registrar-podio"
                            data-id="${c.id}"
                            data-disciplina="${escapeHtml(c.disciplina)}"
                            data-evento="${escapeHtml(c.evento)}"
                            aria-label="Registrar resultados para ${escapeHtml(c.evento)}">
                        <i class="bi bi-pencil-square me-1" aria-hidden="true"></i>Registrar Resultados
                    </button>
                </div>`;
        }

        return `
        <tr class="fila-competencia animate__animated animate__fadeInUp"
            style="animation-delay: ${index * 40}ms; animation-fill-mode: both;">
            <td>
                <div class="d-flex flex-column" style="gap: 2px;">
                    <span style="font-size: 0.75rem; color: #475569; font-weight: 500;">${escapeHtml(fechaStr)}</span>
                    <span class="fw-bold" style="font-size: 0.95rem; color: #1E293B;">${escapeHtml(horaStr)}</span>
                </div>
            </td>
            <td>${badgeHtml}</td>
            <td>
                <div class="fw-bold" style="color: #1E293B; font-size: 0.95rem;">${escapeHtml(c.evento)}</div>
                <div class="mt-1">
                    <span class="badge bg-light text-secondary border"
                          style="font-size: 0.75rem; font-weight: 500;">${escapeHtml(c.fase)}</span>
                </div>
            </td>
            <td>
                <div class="d-flex align-items-center gap-1" style="color: #475569; font-size: 0.9rem;">
                    <i class="bi bi-geo-alt-fill text-danger" aria-hidden="true"></i>
                    <span>${escapeHtml(c.lugar)}</span>
                </div>
            </td>
            <td>${badgeEstadoHtml}</td>
            <td class="text-center">${podioHtml}</td>
        </tr>`;
    }).join('');
}

// ─────────────────────────────────────────────────────────────────────────────
// SECCION 2 — Registro de nueva competencia (POST)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Maneja el submit del formulario de nueva competencia.
 * Despacha POST /api/competencias con el payload JSON.
 * @param {SubmitEvent} e
 */
async function manejarSubmitNuevaCompetencia(e) {
    e.preventDefault();

    const btnSubmit = document.getElementById('btn-submit-nueva');
    const zonaFeedback = document.getElementById('feedback-nueva');

    ocultarFeedback(zonaFeedback);
    bloquearBoton(btnSubmit, 'Guardando...');

    const payload = {
        disciplina: document.getElementById('nueva-disciplina')?.value?.trim() || '',
        evento:     document.getElementById('nueva-evento')?.value?.trim()     || '',
        fase:       document.getElementById('nueva-fase')?.value?.trim()       || '',
        fechaHora:  document.getElementById('nueva-fecha-hora')?.value         || '',
        lugar:      document.getElementById('nueva-lugar')?.value?.trim()      || ''
    };

    try {
        const respuesta = await fetch(API_COMPETENCIAS_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
            body: JSON.stringify(payload)
        });

        const datos = await respuesta.json();

        if (!respuesta.ok || !datos.exito) {
            mostrarFeedback(zonaFeedback, 'danger', datos.mensaje || 'Error al registrar la competencia.');
            return;
        }

        // Exito: cerrar modal, limpiar formulario y recargar cronograma
        if (modalNuevaCompetencia) modalNuevaCompetencia.hide();
        e.target.reset();
        await cargarCompetencias();

    } catch (err) {
        console.error('[resultados.js] Error al registrar competencia:', err);
        mostrarFeedback(zonaFeedback, 'danger', 'No se pudo conectar con el servidor.');
    } finally {
        desbloquearBoton(btnSubmit, '<i class="bi bi-plus-circle me-1"></i>Guardar Competencia');
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SECCION 3 — Registro de podio / finalizacion de competencia (PUT)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Maneja el click en los botones "Registrar Resultados" del tbody.
 * @param {MouseEvent} e
 */
function manejarClickRegistrarPodio(e) {
    const btn = e.target.closest('.btn-registrar-podio');
    if (!btn) return;

    const competenciaId = parseInt(btn.getAttribute('data-id'), 10);
    const disciplina    = btn.getAttribute('data-disciplina') || '';
    const evento        = btn.getAttribute('data-evento') || '';

    // Limpiar feedback anterior
    const zonaFeedback = document.getElementById('feedback-podio');
    ocultarFeedback(zonaFeedback);

    abrirModalPodio(competenciaId, evento, disciplina);
}

/**
 * Controla la apertura del modal poblando selectores de atletas.
 * Captura la disciplina exacta del atributo data del boton para garantizar
 * que el filtro del servidor opere sobre el valor canonico de la base de datos.
 * @param {number} competenciaId ID de la competencia
 * @param {string} eventoNombre Nombre del evento
 * @param {string} disciplina Disciplina deportiva (valor canonico de BD)
 */
function abrirModalPodio(competenciaId, eventoNombre, disciplina) {
    const hdnId = document.getElementById('podio-competencia-id');
    if (hdnId) hdnId.value = competenciaId;

    const lblEvento = document.getElementById('podio-evento-label');
    if (lblEvento) lblEvento.textContent = eventoNombre;
    
    // Limpiar selects antes de cargar los nuevos
    ['select-oro', 'select-plata', 'select-bronce'].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.innerHTML = '<option value="">Cargando atletas...</option>';
    });
    
    // Poblar y luego mostrar de forma segura
    poblarSelectoresAtletas(disciplina).then(() => {
        vincularValidacionDuplicados();
        if (modalRegistrarPodio) modalRegistrarPodio.show();
    }).catch(err => console.error('[resultados.js] Error al poblar atletas:', err));
}

/**
 * Consulta /api/atletas filtrando por disciplina directamente en el servidor
 * mediante query param encodeURIComponent, garantizando el manejo correcto
 * de tildes y caracteres especiales del valor canonico almacenado en la BD.
 * @param {string} disciplina Nombre canonico de la disciplina (ej. 'Natacion', 'Voley')
 */
async function poblarSelectoresAtletas(disciplina) {
    const selectOro    = document.getElementById('select-oro');
    const selectPlata  = document.getElementById('select-plata');
    const selectBronce = document.getElementById('select-bronce');

    if (!selectOro || !selectPlata || !selectBronce) return;

    const placeholder = '<option value="">Cargando atletas...</option>';
    [selectOro, selectPlata, selectBronce].forEach(s => { s.innerHTML = placeholder; s.disabled = true; });

    try {
        // El filtro se delega al servidor via query param para evitar fallos
        // de comparacion de strings con diacriticos en el cliente
        const url = disciplina
            ? `${API_ATLETAS_URL}?disciplina=${encodeURIComponent(disciplina)}`
            : API_ATLETAS_URL;

        const respuesta = await fetch(url, { headers: { 'Accept': 'application/json' } });
        if (!respuesta.ok) throw new Error(`HTTP ${respuesta.status}`);

        const atletas = await respuesta.json();

        const opcionBase = '<option value="">Seleccionar atleta...</option>';
        const opciones = atletas.map(a =>
            `<option value="${a.id}">${escapeHtml(a.nombres)} ${escapeHtml(a.apellidos)} &mdash; ${escapeHtml(a.paisCodigo)}</option>`
        ).join('');

        [selectOro, selectPlata, selectBronce].forEach(s => {
            s.innerHTML = opcionBase + opciones;
            s.disabled  = false;
        });

    } catch (err) {
        console.error('[resultados.js] Error al cargar atletas para el podio:', err);
        const errorOpt = '<option value="">Error al cargar atletas</option>';
        [selectOro, selectPlata, selectBronce].forEach(s => { s.innerHTML = errorOpt; });
    }
}

/**
 * Deshabilita en tiempo real las opciones duplicadas entre los tres selectores del podio.
 * Garantiza que un mismo atleta no pueda ocupar mas de una posicion del podio.
 * Se ejecuta en cada evento 'change' de cualquiera de los tres selectores.
 */
function validarPodioSinDuplicados() {
    const idOro    = document.getElementById('select-oro').value;
    const idPlata  = document.getElementById('select-plata').value;
    const idBronce = document.getElementById('select-bronce').value;

    const selects = [
        { id: 'select-oro',    valorActual: idOro },
        { id: 'select-plata',  valorActual: idPlata },
        { id: 'select-bronce', valorActual: idBronce }
    ];

    selects.forEach(({ id, valorActual }) => {
        const selectEl = document.getElementById(id);
        Array.from(selectEl.options).forEach(option => {
            if (option.value === '') return; // Ignorar la opcion placeholder

            const seleccionadoEnOtroLugar =
                (id !== 'select-oro'    && option.value === idOro)   ||
                (id !== 'select-plata'  && option.value === idPlata) ||
                (id !== 'select-bronce' && option.value === idBronce);

            option.disabled = seleccionadoEnOtroLugar;
        });
    });
}

/**
 * Registra los listeners 'change' de validacion de duplicados en los tres selectores.
 * Se invoca una vez que los selectores han sido poblados con datos reales.
 */
function vincularValidacionDuplicados() {
    ['select-oro', 'select-plata', 'select-bronce'].forEach(id => {
        const el = document.getElementById(id);
        if (!el) return;
        // Remover listener previo para evitar duplicacion en reaperturas del modal
        el.removeEventListener('change', validarPodioSinDuplicados);
        el.addEventListener('change', validarPodioSinDuplicados);
    });
}

/**
 * Maneja el submit del formulario de podio.
 * Valida unicidad de selecciones y despacha PUT /api/competencias.
 * @param {SubmitEvent} e
 */
async function manejarSubmitPodio(e) {
    e.preventDefault();

    const btnSubmit    = document.getElementById('btn-submit-podio');
    const zonaFeedback = document.getElementById('feedback-podio');

    ocultarFeedback(zonaFeedback);

    const competenciaId = parseInt(document.getElementById('podio-competencia-id')?.value, 10);
    const oroId         = parseInt(document.getElementById('select-oro')?.value, 10);
    const plataId       = parseInt(document.getElementById('select-plata')?.value, 10);
    const bronceId      = parseInt(document.getElementById('select-bronce')?.value, 10);

    if (isNaN(competenciaId) || isNaN(oroId) || isNaN(plataId) || isNaN(bronceId)) {
        mostrarFeedback(zonaFeedback, 'warning', 'Debe seleccionar un atleta para cada posicion del podio.');
        return;
    }

    if (oroId === plataId || oroId === bronceId || plataId === bronceId) {
        mostrarFeedback(zonaFeedback, 'warning', 'Los tres atletas del podio deben ser diferentes.');
        return;
    }

    bloquearBoton(btnSubmit, 'Guardando podio...');

    try {
        const respuesta = await fetch(API_COMPETENCIAS_URL, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
            body: JSON.stringify({ competenciaId, oroId, plataId, bronceId })
        });

        const datos = await respuesta.json();

        if (!respuesta.ok || !datos.exito) {
            mostrarFeedback(zonaFeedback, 'danger', datos.mensaje || 'Error al registrar el podio.');
            return;
        }

        // Exito: cerrar modal y recargar cronograma
        if (modalRegistrarPodio) modalRegistrarPodio.hide();
        e.target.reset();
        await cargarCompetencias();

    } catch (err) {
        console.error('[resultados.js] Error al finalizar competencia:', err);
        mostrarFeedback(zonaFeedback, 'danger', 'No se pudo conectar con el servidor.');
    } finally {
        desbloquearBoton(btnSubmit, '<i class="bi bi-trophy-fill me-1"></i>Confirmar Podio');
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// UTILIDADES DE UI
// ─────────────────────────────────────────────────────────────────────────────

function mostrarSpinner(tbody) {
    tbody.innerHTML = `
        <tr>
            <td colspan="6" class="text-center py-5">
                <div class="spinner-olimpico" role="status" aria-label="Cargando competencias">
                    <div class="spinner-ring"></div>
                </div>
                <p class="mt-3 text-muted" style="font-size: 0.9rem;">Consultando cronograma oficial...</p>
            </td>
        </tr>`;
}

function mostrarTablaVacia(tbody) {
    tbody.innerHTML = `
        <tr>
            <td colspan="6" class="text-center py-5">
                <i class="bi bi-calendar-x" style="font-size: 3rem; color: #CBD5E1;"></i>
                <p class="mt-3 text-muted">No hay eventos deportivos programados para el dia de hoy.</p>
            </td>
        </tr>`;
}

function mostrarError(tbody, mensaje) {
    tbody.innerHTML = `
        <tr>
            <td colspan="6" class="text-center py-4 text-danger">
                <i class="bi bi-x-circle-fill" style="font-size:2rem;"></i>
                <p class="mt-2 mb-0"><strong>No se pudo sincronizar el cronograma con el servidor.</strong></p>
                <p class="text-muted small">${escapeHtml(mensaje)}</p>
            </td>
        </tr>`;
}

function mostrarFeedback(zona, tipo, mensaje) {
    if (!zona) return;
    zona.className = `alert alert-${tipo} py-2 mt-2`;
    zona.textContent = mensaje;
    zona.removeAttribute('hidden');
}

function ocultarFeedback(zona) {
    if (!zona) return;
    zona.setAttribute('hidden', '');
    zona.textContent = '';
}

function bloquearBoton(btn, texto) {
    if (!btn) return;
    btn.disabled   = true;
    btn.innerHTML  = `<span class="spinner-border spinner-border-sm me-1" role="status" aria-hidden="true"></span>${texto}`;
}

function desbloquearBoton(btn, htmlOriginal) {
    if (!btn) return;
    btn.disabled  = false;
    btn.innerHTML = htmlOriginal;
}

/**
 * Escapa caracteres HTML para prevenir XSS en templates de cadenas.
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
