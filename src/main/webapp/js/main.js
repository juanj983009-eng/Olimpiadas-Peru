/**
 * main.js - Capa de Interaccion Dinamica para el Listado de Atletas
 * Olimpiadas PERU 2026
 */

'use strict';

const URL_BASE = window.location.origin + window.location.pathname.substring(0, window.location.pathname.lastIndexOf('/'));
const API_ATLETAS_URL = `${URL_BASE}/api/atletas`;

const DELEGACIONES = ['Perú', 'Colombia', 'Brasil', 'Argentina', 'Chile', 'Ecuador'];

let listaAtletas = [];

document.addEventListener('DOMContentLoaded', () => {
    inicializarEventos();
    cargarAtletas();
});

function inicializarEventos() {
    const buscador = document.getElementById('buscador-nombre');
    if (buscador) {
        buscador.addEventListener('input', filtrarAtletas);
    }

    const filtroDisciplina = document.getElementById('filtro-disciplina');
    if (filtroDisciplina) {
        filtroDisciplina.addEventListener('change', filtrarAtletas);
    }

    const filtroDelegacion = document.getElementById('filtro-delegacion');
    if (filtroDelegacion) {
        filtroDelegacion.addEventListener('change', filtrarAtletas);
    }

    const btnCerrar = document.getElementById('btnCerrarModal');
    if (btnCerrar) {
        btnCerrar.addEventListener('click', cerrarModal);
    }

    const modalOverlay = document.getElementById('atletaModal');
    if (modalOverlay) {
        modalOverlay.addEventListener('click', (e) => {
            if (e.target === modalOverlay) {
                cerrarModal();
            }
        });
    }

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            cerrarModal();
        }
    });

    const tbody = document.getElementById('tbody-atletas');
    if (tbody) {
        tbody.addEventListener('click', (e) => {
            const btnEditar = e.target.closest('.btn-editar-atleta');
            if (btnEditar) {
                e.stopPropagation();
                const idAtleta = parseInt(btnEditar.getAttribute('data-id'), 10);
                window.location.href = `registro.html?id=${idAtleta}`;
                return;
            }

            const btnEliminar = e.target.closest('.btn-eliminar-atleta');
            if (btnEliminar) {
                e.stopPropagation();
                const idAtleta = parseInt(btnEliminar.getAttribute('data-id'), 10);
                confirmarYEliminarAtleta(idAtleta);
                return;
            }

            const fila = e.target.closest('tr.fila-atleta');
            if (fila) {
                const idAtleta = parseInt(fila.getAttribute('data-id'), 10);
                abrirModalAtleta(idAtleta);
            }
        });
    }
}

async function cargarAtletas() {
    const tbody         = document.getElementById('tbody-atletas');
    const contadorBadge = document.getElementById('contador-atletas');
    const contadorHeader = document.getElementById('contador-badge-2');
    const zonaError     = document.getElementById('zona-error');

    mostrarSpinner(tbody);

    try {
        const respuesta = await fetch(API_ATLETAS_URL, {
            method:  'GET',
            headers: { 'Accept': 'application/json' }
        });

        if (!respuesta.ok) {
            throw new Error(`Error en el servidor: HTTP ${respuesta.status}`);
        }

        const data = await respuesta.json();

        listaAtletas = data.map(a => {
            const delegacion = a.delegacion || DELEGACIONES[a.id % DELEGACIONES.length];
            const bio = generarBiografia(a.nombres, a.apellidos, a.disciplina, a.categoria, delegacion);
            return {
                ...a,
                delegacion,
                bio
            };
        });

        if (contadorBadge) contadorBadge.textContent = listaAtletas.length;
        if (contadorHeader) contadorHeader.textContent = listaAtletas.length;

        if (listaAtletas.length === 0) {
            mostrarTablaVacia(tbody);
        } else {
            renderTabla(tbody, listaAtletas);
        }

    } catch (err) {
        console.error('[main.js] Error al cargar los atletas:', err);
        mostrarError(tbody, zonaError, err.message);
    }
}

async function confirmarYEliminarAtleta(id) {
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
        console.error('[main.js] Error al eliminar atleta:', error);
        alert(`Ocurrio un error al eliminar al atleta: ${error.message}`);
    }
}

function generarBiografia(nombres, apellidos, disciplina, categoria, delegacion) {
    const descripciones = {
        atletismo: 'en las pistas de velocidad, destacando por su tecnica impecable y gran explosividad en cada zancada',
        natacion: 'en la piscina olimpica, sobresaliendo por su excelente capacidad de resistencia aerobica y potencia de patada',
        voley: 'en las competencias de voley sala, liderando el juego tactico y destacandose por su gran alcance de bloqueo',
        ciclismo: 'en las exigentes pruebas de ruta panamericanas, manteniendo un ritmo constante y gran inteligencia estrategica',
        judo: 'en el tatami de combate, dominando tecnicas de proyeccion y defensa cuerpo a cuerpo con notable disciplina',
        boxeo: 'en el cuadrilatero, demostrando velocidad de puños, precision quirurgica y excelente juego de piernas'
    };

    const disciplinaDesc = descripciones[disciplina] || 'en su disciplina deportiva, representando con orgullo sus colores institucionales';
    const categoriaLabel = categoria === 'juvenil' ? 'Promesa Juvenil' : categoria === 'masters' ? 'Deportista Consagrado (Master)' : 'Atleta de Elite (Mayores)';

    return `${nombres} ${apellidos} es un atleta representante de la delegacion de ${delegacion}. Reconocido como una ${categoriaLabel}, compite activamente ${disciplinaDesc}. Su constancia en los entrenamientos diarios y su gran rendimiento competitivo lo posicionan como un claro referente en estas olimpiadas.`;
}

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
        <tr class="fila-atleta animate-row" data-id="${a.id}" style="animation-delay: ${index * 40}ms">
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
                <span class="badge-delegacion">${escapeHtml(a.delegacion)}</span>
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
                    <button type="button"
                            class="btn btn-sm btn-outline-primary btn-editar btn-editar-atleta"
                            data-id="${a.id}"
                            onclick="prepararEdicion(${a.id})"
                            title="Editar Atleta">
                        <i class="bi bi-pencil-fill me-1"></i>Editar
                    </button>
                    <button type="button"
                            class="btn btn-sm btn-outline-danger btn-eliminar btn-eliminar-atleta"
                            data-id="${a.id}"
                            onclick="confirmarEliminacion(${a.id})"
                            title="Eliminar Atleta">
                        <i class="bi bi-trash-fill me-1"></i>Eliminar
                    </button>
                </div>
            </td>
        </tr>`;
    }).join('');
}

function filtrarAtletas() {
    const query = normalizarTexto(document.getElementById('buscador-nombre')?.value);
    const disciplinaFiltro = document.getElementById('filtro-disciplina')?.value || '';
    const delegacionFiltro = document.getElementById('filtro-delegacion')?.value || '';

    const filas = document.querySelectorAll('#tbody-atletas tr.fila-atleta');
    let contadorVisibles = 0;

    filas.forEach(fila => {
        const id = parseInt(fila.getAttribute('data-id'), 10);
        const atleta = listaAtletas.find(a => a.id === id);

        if (!atleta) return;

        const coincideBusqueda = 
            normalizarTexto(atleta.nombres).includes(query) ||
            normalizarTexto(atleta.apellidos).includes(query) ||
            normalizarTexto(atleta.dni).includes(query);

        const coincideDisciplina = !disciplinaFiltro || atleta.disciplina === disciplinaFiltro;
        const coincideDelegacion = !delegacionFiltro || atleta.delegacion.includes(delegacionFiltro);

        if (coincideBusqueda && coincideDisciplina && coincideDelegacion) {
            fila.style.display = '';
            contadorVisibles++;
        } else {
            fila.style.display = 'none';
        }
    });

    const contadorBadge = document.getElementById('contador-atletas');
    const contadorHeader = document.getElementById('contador-badge-2');
    if (contadorBadge) contadorBadge.textContent = contadorVisibles;
    if (contadorHeader) contadorHeader.textContent = contadorVisibles;
}

function normalizarTexto(txt) {
    if (!txt) return '';
    return txt.toString()
              .toLowerCase()
              .normalize("NFD")
              .replace(/[\u0300-\u036f]/g, "");
}

function abrirModalAtleta(idAtleta) {
    const atleta = listaAtletas.find(a => a.id === idAtleta);
    if (!atleta) return;

    const modal = document.getElementById('atletaModal');
    const modalBody = modal.querySelector('.atleta-modal-body');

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

    const iniciales = obtenerIniciales(atleta.nombres, atleta.apellidos);

    modalBody.innerHTML = `
        <div class="atleta-ficha">
            <div class="atleta-ficha-header">
                <div class="atleta-foto-container">
                    <span>${iniciales}</span>
                </div>
                <h3 class="atleta-ficha-nombre">${escapeHtml(atleta.nombres)} ${escapeHtml(atleta.apellidos)}</h3>
                <div class="atleta-ficha-documento">
                    <i class="bi bi-card-text me-1"></i>Documento: ${escapeHtml(atleta.dni)}
                </div>
            </div>
            <div class="atleta-ficha-body">
                <div class="atleta-detalles-grid">
                    <div class="atleta-detalle-item">
                        <div class="atleta-detalle-label">Delegación</div>
                        <div class="atleta-detalle-value">${escapeHtml(atleta.delegacion)}</div>
                    </div>
                    <div class="atleta-detalle-item">
                        <div class="atleta-detalle-label">Disciplina</div>
                        <div class="atleta-detalle-value">${labelDisciplina[atleta.disciplina] || atleta.disciplina}</div>
                    </div>
                    <div class="atleta-detalle-item">
                        <div class="atleta-detalle-label">Categoría</div>
                        <div class="atleta-detalle-value">${labelCategoria[atleta.categoria] || atleta.categoria}</div>
                    </div>
                    <div class="atleta-detalle-item">
                        <div class="atleta-detalle-label">ID Registro</div>
                        <div class="atleta-detalle-value">
                            <span class="badge-id">#${atleta.id}</span>
                        </div>
                    </div>
                </div>
                <div class="atleta-bio-section">
                    <div class="atleta-bio-titulo">
                        <i class="bi bi-file-person-fill text-rojo"></i> Resumen del Perfil
                    </div>
                    <p class="atleta-bio-texto">"${escapeHtml(atleta.bio)}"</p>
                </div>
            </div>
        </div>
    `;

    modal.style.display = 'flex';
    setTimeout(() => {
        modal.classList.add('show');
    }, 10);
    
    document.body.style.overflow = 'hidden';
}

function cerrarModal() {
    const modal = document.getElementById('atletaModal');
    if (!modal) return;

    modal.classList.remove('show');
    
    setTimeout(() => {
        modal.style.display = 'none';
        document.body.style.overflow = '';
    }, 300);
}

function obtenerIniciales(nombres, apellidos) {
    const n = (nombres  || '').trim().charAt(0).toUpperCase();
    const a = (apellidos || '').trim().charAt(0).toUpperCase();
    return n + a;
}

function escapeHtml(str) {
    if (!str) return '';
    return str
        .replace(/&/g,  '&amp;')
        .replace(/</g,  '&lt;')
        .replace(/>/g,  '&gt;')
        .replace(/"/g,  '&quot;')
        .replace(/'/g,  '&#039;');
}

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

function mostrarTablaVacia(tbody) {
    tbody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center py-5">
                <i class="bi bi-person-slash" style="font-size: 3rem; color: #CBD5E1;"></i>
                <p class="mt-3 text-muted">No hay atletas registrados aun.</p>
                <a href="registro.html" class="btn-registro-mini">
                    <i class="bi bi-person-plus-fill me-1"></i>Registrar el primero
                </a>
            </td>
        </tr>`;
}

function mostrarError(tbody, zonaError, mensaje) {
    tbody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center py-4 text-danger">
                <i class="bi bi-x-circle-fill" style="font-size:2rem;"></i>
                <p class="mt-2 mb-0"><strong>No se pudo conectar con el servidor.</strong></p>
                <p class="text-muted small">Verifique que Tomcat este corriendo en el puerto 8081.</p>
            </td>
        </tr>`;

    if (zonaError) {
        zonaError.textContent = mensaje;
        zonaError.removeAttribute('hidden');
    }
}

/**
 * Redirige al formulario de registro en modo edicion.
 * @param {number} id Identificador del atleta
 */
window.prepararEdicion = function(id) {
    window.location.href = `registro.html?id=${id}`;
};

/**
 * Solicita confirmacion y ejecuta la baja logica del atleta.
 * @param {number} id Identificador del atleta
 */
window.confirmarEliminacion = function(id) {
    confirmarYEliminarAtleta(id);
};
