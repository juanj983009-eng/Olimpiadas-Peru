/**
 * @fileoverview Controlador para la gestion y renderizado dinamico del cronograma de competencias.
 * Administra el estado de la jornada deportiva y actualiza la grilla de sedes en base a la estructura de datos.
 *
 * @version 1.0.0
 */

'use strict';

/**
 * Representa la lista de eventos programados para la jornada de competencias.
 * @type {Array<Object>}
 */
const JORNADA_COMPETENCIAS = [
    {
        horario: '08:00 - 11:00',
        estado: 'en-curso',
        eventoEstadio: {
            tipo: 'atletismo',
            nombre: 'ATLETISMO',
            subtitulo: 'Clasificatorias 100m',
            rowspan: 2,
            colspan: 1,
            clase: 'celda-evento-principal text-start',
            insignia: '2 turnos',
            icono: 'bi-activity'
        },
        eventoVidena: {
            tipo: 'natacion',
            nombre: 'Natación Libre',
            rowspan: 1,
            colspan: 1,
            clase: 'text-center',
            icono: 'bi-water icon-natacion'
        }
    },
    {
        horario: '11:00 - 13:00',
        estado: 'en-curso',
        eventoEstadio: null,
        eventoVidena: {
            tipo: 'natacion',
            nombre: 'Natación Relevos',
            rowspan: 1,
            colspan: 1,
            clase: 'text-center',
            icono: 'bi-water icon-natacion'
        }
    },
    {
        horario: '13:00 - 14:00',
        estado: 'receso',
        eventoReceso: {
            nombre: 'Receso Oficial — Pausa de 1 hora en todas las sedes',
            colspan: 2,
            rowspan: 1,
            clase: 'celda-receso text-center',
            icono: 'bi-clock-history'
        }
    },
    {
        horario: '14:00 - 16:00',
        estado: 'programado',
        eventoEstadio: {
            tipo: 'voley',
            nombre: 'Vóley: PER vs BRA',
            rowspan: 1,
            colspan: 1,
            clase: 'fw-bold text-center',
            icono: 'bi-volleyball icon-voley'
        },
        eventoVidena: {
            tipo: 'ciclismo',
            nombre: 'Final Ciclismo',
            decisivo: true,
            rowspan: 1,
            colspan: 1,
            clase: 'celda-exito text-center',
            icono: 'bi-bicycle'
        }
    },
    {
        horario: '16:00 - 18:00',
        estado: 'proximamente',
        eventoEstadio: {
            tipo: 'judo',
            nombre: 'Judo — Categoría Ligero',
            rowspan: 1,
            colspan: 1,
            clase: 'text-center',
            icono: 'bi-person-arms-up icon-judo'
        },
        eventoVidena: {
            tipo: 'natacion',
            nombre: 'Natación de Fondo',
            rowspan: 1,
            colspan: 1,
            clase: 'text-center',
            icono: 'bi-bicycle icon-natacion-fondo'
        }
    }
];

document.addEventListener('DOMContentLoaded', () => {
    inicializarCronograma();
});

/**
 * Inicializa el cronograma de competencias cargando los datos en la tabla.
 */
function inicializarCronograma() {
    const tbody = document.getElementById('tabla-cronograma-body');
    if (!tbody) {
        return;
    }
    renderizarCronograma(tbody, JORNADA_COMPETENCIAS);
}

/**
 * Renderiza dinamicamente el cronograma de competencias en el cuerpo de la tabla.
 *
 * @param {HTMLElement} tbody Cuerpo de la tabla donde se inyectaran las filas.
 * @param {Array<Object>} competencias Lista de competencias estructurada.
 */
function renderizarCronograma(tbody, competencias) {
    tbody.innerHTML = '';

    competencias.forEach((bloque) => {
        const tr = document.createElement('tr');

        const thHorario = document.createElement('th');
        thHorario.setAttribute('scope', 'row');
        thHorario.className = 'py-3 celda-horario-fila';
        
        let iconHtml = '';
        if (bloque.estado === 'en-curso') {
            iconHtml = '<i class="bi bi-circle-fill me-1 indicador-estado indicador-verde" aria-label="En curso"></i>';
        } else if (bloque.estado === 'receso') {
            iconHtml = '<i class="bi bi-moon-stars me-1 icon-receso" aria-hidden="true"></i>';
        } else if (bloque.estado === 'programado') {
            iconHtml = '<i class="bi bi-circle-fill me-1 indicador-estado indicador-azul" aria-label="Programado"></i>';
        } else {
            iconHtml = '<i class="bi bi-circle me-1 indicador-estado indicador-gris" aria-label="Proximamente"></i>';
        }

        thHorario.innerHTML = `<div class="celda-flex-content">${iconHtml}${bloque.horario}</div>`;
        tr.appendChild(thHorario);

        if (bloque.eventoReceso) {
            const tdReceso = document.createElement('td');
            tdReceso.setAttribute('colspan', bloque.eventoReceso.colspan);
            tdReceso.setAttribute('rowspan', bloque.eventoReceso.rowspan);
            tdReceso.className = bloque.eventoReceso.clase || '';
            tdReceso.setAttribute('aria-label', bloque.eventoReceso.nombre);
            tdReceso.innerHTML = `<div class="celda-flex-content"><i class="bi ${bloque.eventoReceso.icono} me-2" aria-hidden="true"></i>${bloque.eventoReceso.nombre}</div>`;
            tr.appendChild(tdReceso);
        } else {
            if (bloque.eventoEstadio !== null) {
                const tdEstadio = document.createElement('td');
                tdEstadio.setAttribute('rowspan', bloque.eventoEstadio.rowspan);
                tdEstadio.setAttribute('colspan', bloque.eventoEstadio.colspan);
                tdEstadio.className = bloque.eventoEstadio.clase || '';
                
                let estadioHtml = '';
                if (bloque.eventoEstadio.clase.includes('celda-evento-principal')) {
                    estadioHtml = `
                        <div class="celda-flex-content--vertical">
                            <span class="evento-nombre">${bloque.eventoEstadio.nombre}</span>
                            <span class="evento-sub">
                                <i class="bi bi-clock-history me-1" aria-hidden="true"></i>
                                ${bloque.eventoEstadio.subtitulo}
                            </span>
                            ${bloque.eventoEstadio.insignia ? `<span class="badge-turno">${bloque.eventoEstadio.insignia}</span>` : ''}
                        </div>
                    `;
                } else {
                    let innerContent = '';
                    if (bloque.eventoEstadio.icono) {
                        innerContent += `<i class="${bloque.eventoEstadio.icono} me-1" aria-hidden="true"></i>`;
                    }
                    innerContent += bloque.eventoEstadio.nombre;
                    estadioHtml = `<div class="celda-flex-content">${innerContent}</div>`;
                }
                
                tdEstadio.innerHTML = estadioHtml;
                tr.appendChild(tdEstadio);
            }

            if (bloque.eventoVidena !== null) {
                const tdVidena = document.createElement('td');
                tdVidena.setAttribute('rowspan', bloque.eventoVidena.rowspan);
                tdVidena.setAttribute('colspan', bloque.eventoVidena.colspan);
                tdVidena.className = bloque.eventoVidena.clase || '';
                
                let videnaHtml = '';
                if (bloque.eventoVidena.decisivo) {
                    videnaHtml = `
                        <div class="celda-flex-content--vertical">
                            <div>
                                <i class="${bloque.eventoVidena.icono} me-1" aria-hidden="true"></i>
                                ${bloque.eventoVidena.nombre}
                            </div>
                            <div class="evento-decisivo-label">
                                <i class="bi bi-star-fill me-1" aria-hidden="true"></i>Evento Decisivo
                            </div>
                        </div>
                    `;
                } else {
                    let innerContent = '';
                    if (bloque.eventoVidena.icono) {
                        innerContent += `<i class="${bloque.eventoVidena.icono} me-1" aria-hidden="true"></i>`;
                    }
                    innerContent += bloque.eventoVidena.nombre;
                    videnaHtml = `<div class="celda-flex-content">${innerContent}</div>`;
                }
                
                tdVidena.innerHTML = videnaHtml;
                tr.appendChild(tdVidena);
            }
        }

        tbody.appendChild(tr);
    });
}
