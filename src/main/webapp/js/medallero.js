/**
 * medallero.js - Capa de Integración Frontend para el Medallero Analítico
 * Olimpiadas PERÚ 2026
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
    if (!codigoIso3) return 'https://flagcdn.com/16x12/un.png';
    const limpio = codigoIso3.toUpperCase().trim();
    const iso2 = MAPEO_ISO[limpio] || limpio.substring(0, 2).toLowerCase();
    const dimension = esGrande ? 'w40' : '16x12';
    return `https://flagcdn.com/${dimension}/${iso2}.png`;
}

let miGrafico = null;

window.addEventListener('load', function () {
    const URL_BASE = window.location.origin + window.location.pathname.substring(0, window.location.pathname.lastIndexOf('/'));
    const API_ESTADISTICAS_URL = `${URL_BASE}/api/estadisticas?action=medallero-oficial`;

    fetch(API_ESTADISTICAS_URL)
        .then(response => {
            if (!response.ok) throw new Error('HTTP ' + response.status);
            return response.json();
        })
        .then(datos => {
            const labels  = [];
            const oros    = [];
            const platas  = [];
            const bronces = [];

            let totalOro    = 0;
            let totalPlata  = 0;
            let totalBronce = 0;
            let totalGlobal = 0;

            const tbody = document.getElementById('tbody-medallero');
            if (tbody) tbody.innerHTML = '';

            // Delegación de banderas a FlagCDN (ISO 3166-1 alpha-2) via MAPEO_ISO

            datos.forEach((item, index) => {
                const posicion = index + 1;
                const countryName = item.pais_nombre || '';
                const totalPais = item.oro + item.plata + item.bronce;

                totalOro    += item.oro;
                totalPlata  += item.plata;
                totalBronce += item.bronce;
                totalGlobal += totalPais;

                labels.push(countryName.toUpperCase());
                oros.push(item.oro);
                platas.push(item.plata);
                bronces.push(item.bronce);

                if (tbody) {
                    const codigoIso2 = MAPEO_ISO[(item.pais_codigo || '').toUpperCase().trim()]
                                       || (item.pais_codigo || '').substring(0, 2).toLowerCase();
                    const flagUrl = `https://flagcdn.com/w40/${codigoIso2}.png`;

                    let puestoClass = 'puesto-badge--neutro';
                    if (posicion === 1) puestoClass = 'puesto-1';
                    else if (posicion === 2) puestoClass = 'puesto-2';

                    let goldClass   = 'text-center';
                    let silverClass = 'text-center';
                    let bronzeClass = 'text-center';
                    if (posicion <= 2) {
                        goldClass   += ' fw-bold';
                        silverClass += ' fw-bold';
                        bronzeClass += ' fw-bold';
                    }

                    const tr = document.createElement('tr');
                    tr.className = `animate__animated animate__fadeInUp${posicion === 1 ? ' fila-pais-lider' : ''}`;
                    tr.style.cssText = `animation-delay: ${index * 50}ms; animation-fill-mode: both;`;

                    tr.innerHTML = `
                        <td class="text-center ps-4">
                            <span class="puesto-badge ${puestoClass}" aria-label="Posicion ${posicion}">${posicion}</span>
                        </td>
                        <th scope="row">
                            <img src="${flagUrl}"
                                 alt="Bandera de ${item.pais_nombre || ''}"
                                 class="flag-img"
                                 onerror="this.onerror=null; this.style.visibility='hidden';">
                            ${countryName.toUpperCase()}
                        </th>
                        <td class="${goldClass}">${item.oro}</td>
                        <td class="${silverClass}">${item.plata}</td>
                        <td class="${bronzeClass}">${item.bronce}</td>
                        <td class="text-center">
                            <span class="badge-total ${posicion === 1 ? 'badge-total--azul' : posicion === 2 ? 'badge-total--rojo' : 'badge-total--gris'}">${totalPais}</span>
                        </td>
                    `;
                    tbody.appendChild(tr);
                }
            });

            // KPIs superiores y resumen del tfoot
            const setEl = (id, val) => {
                const el = document.getElementById(id);
                if (el) el.textContent = val;
            };

            setEl('total-oros',     totalOro);
            setEl('total-platas',   totalPlata);
            setEl('total-bronces',  totalBronce);
            setEl('total-medallas', totalGlobal);

            const tfD = document.getElementById('tfoot-delegaciones');
            if (tfD) tfD.innerHTML = `<i class="bi bi-globe-americas me-2 text-rojo" aria-hidden="true"></i>RESUMEN GLOBAL (${datos.length} delegaciones)`;
            setEl('tfoot-oro',    totalOro);
            setEl('tfoot-plata',  totalPlata);
            setEl('tfoot-bronce', totalBronce);
            const tfT = document.getElementById('tfoot-total');
            if (tfT) tfT.innerHTML = `<strong>${totalGlobal}</strong>`;

            actualizarGrafico(labels, oros, platas, bronces);
        })
        .catch(err => {
            console.error('[medallero.js] Error al cargar medallero:', err);
        });
});

function actualizarGrafico(labels, oros, platas, bronces) {
    const ctx = document.getElementById('grafico-medallero');
    if (!ctx || typeof Chart === 'undefined') return;

    if (miGrafico) {
        miGrafico.data.labels = labels;
        miGrafico.data.datasets[0].data = oros;
        miGrafico.data.datasets[1].data = platas;
        miGrafico.data.datasets[2].data = bronces;
        miGrafico.update();
    } else {
        miGrafico = new Chart(ctx, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [
                    {
                        label: '🥇 Oro',
                        data: oros,
                        backgroundColor: 'rgba(255, 215, 0, 0.88)',
                        borderColor:     'rgba(255, 193, 7, 1)',
                        borderWidth: 1,
                        borderRadius: 4
                    },
                    {
                        label: '🥈 Plata',
                        data: platas,
                        backgroundColor: 'rgba(192, 192, 192, 0.88)',
                        borderColor:     'rgba(140, 140, 140, 1)',
                        borderWidth: 1,
                        borderRadius: 4
                    },
                    {
                        label: '🥉 Bronce',
                        data: bronces,
                        backgroundColor: 'rgba(205, 127, 50, 0.88)',
                        borderColor:     'rgba(160, 82, 20, 1)',
                        borderWidth: 1,
                        borderRadius: 4
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                animation: {
                    duration: 800,
                    easing: 'easeOutQuart'
                },
                plugins: {
                    legend: {
                        position: 'top',
                        labels: {
                            font: { family: "'Outfit', sans-serif", size: 13 },
                            color: '#334155',
                            padding: 20,
                            usePointStyle: true
                        }
                    },
                    tooltip: {
                        mode: 'index',
                        intersect: false,
                        callbacks: {
                            footer: function(items) {
                                const total = items.reduce((sum, i) => sum + i.parsed.y, 0);
                                return 'Total: ' + total;
                            }
                        }
                    }
                },
                scales: {
                    x: {
                        stacked: true,
                        grid: { display: false },
                        ticks: {
                            font: { family: "'Outfit', sans-serif", size: 12, weight: '600' },
                            color: '#475569'
                        }
                    },
                    y: {
                        stacked: true,
                        beginAtZero: true,
                        grid: { color: 'rgba(0,0,0,0.06)' },
                        ticks: {
                            stepSize: 1,
                            font: { family: "'Outfit', sans-serif", size: 12 },
                            color: '#475569'
                        }
                    }
                }
            }
        });
    }
}
