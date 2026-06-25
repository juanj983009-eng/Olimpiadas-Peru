/**
 * registro.js - Capa de Integracion Frontend a Backend
 * Olimpiadas PERU 2026
 */

'use strict';

const URL_BASE = window.location.origin + window.location.pathname.substring(0, window.location.pathname.lastIndexOf('/'));
const API_ATLETAS_URL = `${URL_BASE}/api/atletas`;

let atletaId = null;
let esEdicion = false;

document.addEventListener('DOMContentLoaded', async () => {

    const form       = document.getElementById('formInscripcion');
    const btnSubmit  = document.getElementById('btnRegistro');
    const paisCodigo = document.getElementById('paisCodigo');
    const documento  = document.getElementById('documento');

    if (!form) {
        console.error('[registro.js] No se encontro #formInscripcion en el DOM.');
        return;
    }

    // Inicializar carga dinamica de paises
    if (paisCodigo) {
        await cargarPaises(paisCodigo);
    }

    form.addEventListener('submit', manejarEnvio);

    // Deteccion del parametro ID para flujo de edicion
    const urlParams = new URLSearchParams(window.location.search);
    atletaId = urlParams.get('id');
    esEdicion = !!atletaId;

    if (esEdicion) {
        configurarModoEdicion();
        await cargarDatosAtleta(atletaId);
    }

    if (paisCodigo && documento) {
        const validarDocumento = () => {
            const pais = paisCodigo.value;
            let valor = documento.value;
            let esValido = true;
            let mensaje = "";

            if (!pais) {
                esValido = false;
                mensaje = "Debe seleccionar un pais.";
            } else if (pais === "PER") {
                valor = valor.replace(/[^0-9]/g, '').slice(0, 8);
                if (documento.value !== valor) {
                    documento.value = valor;
                }
                documento.maxLength = 8;
                documento.placeholder = "DNI (8 digitos)";
                documento.setAttribute("pattern", "\\d{8}");
                
                if (valor.length !== 8) {
                    esValido = false;
                    mensaje = "El DNI para Peru debe tener exactamente 8 digitos numericos.";
                }
            } else {
                valor = valor.replace(/[^a-zA-Z0-9]/g, '').slice(0, 15);
                if (documento.value !== valor) {
                    documento.value = valor;
                }
                documento.maxLength = 15;
                documento.placeholder = "Pasaporte (max 15 caracteres)";
                documento.setAttribute("pattern", "[A-Za-z0-9]{1,15}");

                if (valor.length === 0 || valor.length > 15) {
                    esValido = false;
                    mensaje = "El pasaporte debe ser alfanumerico y tener maximo 15 caracteres.";
                }
            }

            if (esValido) {
                documento.setCustomValidity("");
                documento.classList.remove("is-invalid");
                btnSubmit.disabled = false;
            } else {
                documento.setCustomValidity(mensaje);
                documento.classList.add("is-invalid");
                btnSubmit.disabled = true;
            }
        };

        paisCodigo.addEventListener('change', () => {
            if (!esEdicion) {
                documento.value = '';
            }
            validarDocumento();
        });

        documento.addEventListener('input', validarDocumento);

        // Exponer validarDocumento en el scope del DOMContentLoaded para inicializaciones
        documento.addEventListener('trigger-validation', validarDocumento);
    }
});

/**
 * Carga dinamicamente la lista de paises desde la API rest y puebla el select.
 * @param {HTMLSelectElement} selectElement Elemento de seleccion
 */
async function cargarPaises(selectElement) {
    try {
        const respuesta = await fetch(`${URL_BASE}/api/paises`, {
            method: 'GET',
            headers: { 'Accept': 'application/json' }
        });
        if (!respuesta.ok) {
            throw new Error(`Fallo al cargar paises: HTTP ${respuesta.status}`);
        }
        const paises = await respuesta.json();
        selectElement.innerHTML = '<option value="" disabled selected>Seleccionar...</option>';
        paises.forEach(pais => {
            const option = document.createElement('option');
            option.value = pais.codigoIso;
            option.textContent = pais.nombre;
            selectElement.appendChild(option);
        });
    } catch (error) {
        console.error('[registro.js] Error al poblar catalogo de paises:', error);
        selectElement.innerHTML = '<option value="">Error al cargar paises</option>';
    }
}

/**
 * Cambia los textos de la interfaz dinamica para el modo de edicion.
 */
function configurarModoEdicion() {
    const tituloPagina = document.getElementById('titulo-pagina');
    if (tituloPagina) {
        tituloPagina.innerHTML = '<i class="bi bi-person-fill text-rojo me-2" aria-hidden="true"></i>Editar Atleta';
    }

    const formTitulo = document.querySelector('.form-titulo');
    if (formTitulo) {
        formTitulo.textContent = 'Editar Atleta';
    }

    const formSubtitulo = document.querySelector('.form-subtitulo');
    if (formSubtitulo) {
        formSubtitulo.textContent = 'Modifique los datos oficiales del deportista.';
    }

    const btnSubmit = document.getElementById('btnRegistro');
    if (btnSubmit) {
        btnSubmit.innerHTML = 'Actualizar Atleta <i class="bi bi-pencil-square" aria-hidden="true"></i>';
    }
}

/**
 * Consume la API para precargar la informacion del atleta en el formulario.
 * @param {string} id Identificador del atleta
 */
async function cargarDatosAtleta(id) {
    try {
        const respuesta = await fetch(`${API_ATLETAS_URL}?id=${id}`, {
            method: 'GET',
            headers: { 'Accept': 'application/json' }
        });

        if (!respuesta.ok) {
            throw new Error(`No se pudo obtener la informacion del atleta: HTTP ${respuesta.status}`);
        }

        const atleta = await respuesta.json();

        const form = document.getElementById('formInscripcion');
        if (form) {
            if (form.nombres) form.nombres.value = atleta.nombres || '';
            if (form.apellidos) form.apellidos.value = atleta.apellidos || '';
            if (form.paisCodigo) form.paisCodigo.value = atleta.paisCodigo || '';
            if (form.disciplina) form.disciplina.value = atleta.disciplina || '';
            if (form.categoria) form.categoria.value = atleta.categoria || '';
            if (form.documento) form.documento.value = atleta.dni || '';

            // Precargar campos de contacto obligatorios con valores validos por defecto
            const emailField = document.getElementById('email');
            const telefonoField = document.getElementById('telefono');
            const ciudadField = document.getElementById('ciudad');

            if (emailField) {
                const dummyEmail = `${(atleta.nombres || 'atleta').toLowerCase().replace(/[^a-z0-9]/g, '')}@olimpiadas.org`;
                emailField.value = dummyEmail;
            }
            if (telefonoField) {
                telefonoField.value = '999999999';
            }
            if (ciudadField) {
                ciudadField.value = atleta.paisCodigo || '';
            }

            // Disparar evento de validacion para actualizar el estado del documento
            const documento = document.getElementById('documento');
            if (documento) {
                documento.dispatchEvent(new Event('trigger-validation'));
            }
        }
    } catch (error) {
        console.error('[registro.js] Error al cargar atleta:', error);
        mostrarMensaje('error', `
            <strong>Error al precargar datos del atleta:</strong> 
            ${error.message}
        `);
    }
}

/**
 * Maneja el evento de envio del formulario enviando POST o PUT segun corresponda.
 * @param {Event} evento Evento de envio
 */
async function manejarEnvio(evento) {
    evento.preventDefault();

    const form      = evento.currentTarget;
    const btnSubmit = document.getElementById('btnRegistro');

    if (!form.checkValidity()) {
        form.reportValidity();
        return;
    }

    setEstadoCargando(btnSubmit, true);
    ocultarMensaje();

    try {
        let respuesta;
        if (esEdicion) {
            const payload = {
                nombres:    form.nombres?.value?.trim()      ?? '',
                apellidos:  form.apellidos?.value?.trim()    ?? '',
                disciplina: form.disciplina?.value?.trim()   ?? '',
                categoria:  form.categoria?.value?.trim()    ?? '',
                documento:  form.documento?.value?.trim()    ?? '',
                paisCodigo: form.paisCodigo?.value?.trim()   ?? ''
            };
            respuesta = await fetch(`${API_ATLETAS_URL}?id=${atletaId}`, {
                method:  'PUT',
                headers: {
                    'Content-Type': 'application/json; charset=UTF-8'
                },
                body: JSON.stringify(payload)
            });
        } else {
            const params = new URLSearchParams({
                nombres:    form.nombres?.value?.trim()      ?? '',
                apellidos:  form.apellidos?.value?.trim()    ?? '',
                disciplina: form.disciplina?.value?.trim()   ?? '',
                categoria:  form.categoria?.value?.trim()    ?? '',
                documento:  form.documento?.value?.trim()    ?? '',
                paisCodigo: form.paisCodigo?.value?.trim()   ?? ''
            });
            respuesta = await fetch(API_ATLETAS_URL, {
                method:  'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'
                },
                body: params.toString()
            });
        }

        let datos;
        try {
            datos = await respuesta.json();
        } catch {
            throw new Error(`Respuesta no JSON del servidor (HTTP ${respuesta.status})`);
        }

        const msgInfo = datos.mensaje || datos.message || '';

        switch (respuesta.status) {
            case 200:
                mostrarMensaje('exito', `
                    <strong>Actualizacion exitosa!</strong> 
                    El atleta ha sido actualizado con exito. Redirigiendo al padron...
                `);
                setTimeout(() => {
                    window.location.href = 'atletas';
                }, 1500);
                break;

            case 201:
                mostrarMensaje('exito', `
                    <strong>Registro exitoso!</strong> 
                    ${datos.atleta} ha sido inscrito con ID #${datos.id}.
                `);
                form.reset();
                form.classList.remove('was-validated');
                break;

            case 400:
                mostrarMensaje('advertencia',
                    `<strong>Datos invalidos:</strong> ${msgInfo}`
                );
                break;

            case 409:
                mostrarMensaje('advertencia',
                    `<strong>Documento ya registrado:</strong> ${msgInfo}`
                );
                resaltarCampo('documento', true);
                break;

            default:
                mostrarMensaje('error',
                    `<strong>Error del servidor (${respuesta.status}):</strong> ${msgInfo}`
                );
                break;
        }

    } catch (errorRed) {
        console.error('[registro.js] Error de red:', errorRed);
        mostrarMensaje('error', `
            <strong>Sin conexion con el servidor.</strong> 
            Verifique que el backend este en linea.
            <small class="d-block mt-1 text-muted">${errorRed.message}</small>
        `);
    } finally {
        setEstadoCargando(btnSubmit, false);
    }
}

/**
 * Muestra un banner de notificacion en el formulario.
 * @param {string} tipo Tipo de mensaje (exito, advertencia, error)
 * @param {string} html Contenido HTML del mensaje
 */
function mostrarMensaje(tipo, html) {
    let contenedor = document.getElementById('feedback-registro');

    if (!contenedor) {
        contenedor = document.createElement('div');
        contenedor.id = 'feedback-registro';
        const btnWrapper = document.getElementById('btnRegistro')?.parentElement;
        if (btnWrapper) {
            btnWrapper.insertAdjacentElement('beforebegin', contenedor);
        }
    }

    const clasesAlerta = {
        exito:       'alert-success',
        advertencia: 'alert-warning',
        error:       'alert-danger'
    };

    const iconos = {
        exito:       'bi-check-circle-fill',
        advertencia: 'bi-exclamation-triangle-fill',
        error:       'bi-x-circle-fill'
    };

    contenedor.className = `alert ${clasesAlerta[tipo] ?? 'alert-info'} d-flex align-items-start gap-2 mt-3 animate-in`;
    contenedor.setAttribute('role', 'alert');
    contenedor.setAttribute('aria-live', 'polite');

    contenedor.innerHTML = `
        <i class="bi ${iconos[tipo] ?? 'bi-info-circle-fill'} flex-shrink-0 mt-1" aria-hidden="true"></i>
        <div>${html}</div>
    `;

    contenedor.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

/**
 * Remueve el banner de notificacion del formulario.
 */
function ocultarMensaje() {
    const contenedor = document.getElementById('feedback-registro');
    if (contenedor) contenedor.remove();
}

/**
 * Controla el estado visual de carga del boton de envio.
 * @param {HTMLElement} btn Boton de envio
 * @param {boolean} cargando Indicador de carga
 */
function setEstadoCargando(btn, cargando) {
    if (!btn) return;

    if (cargando) {
        btn.disabled = true;
        btn.setAttribute('aria-busy', 'true');
        btn.innerHTML = `
            <span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
            ${esEdicion ? 'Actualizando...' : 'Enviando...'}
        `;
    } else {
        btn.disabled = false;
        btn.removeAttribute('aria-busy');
        if (esEdicion) {
            btn.innerHTML = `
                Actualizar Atleta
                <i class="bi bi-pencil-square" aria-hidden="true"></i>
            `;
        } else {
            btn.innerHTML = `
                Completar Registro
                <i class="bi bi-send-fill" aria-hidden="true"></i>
            `;
        }
    }
}

/**
 * Resalta un campo del formulario en caso de error.
 * @param {string} campoId ID del campo a resaltar
 * @param {boolean} invalido Si es invalido
 */
function resaltarCampo(campoId, invalido) {
    const campo = document.getElementById(campoId);
    if (!campo) return;

    if (invalido) {
        campo.classList.add('is-invalid');
        campo.focus();
        setTimeout(() => campo.classList.remove('is-invalid'), 3000);
    } else {
        campo.classList.remove('is-invalid');
    }
}