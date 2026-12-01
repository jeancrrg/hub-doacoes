import { sessaoAtual } from './sessao.js';

const telas = new Map();
const ouvintes = [];
const EXIGE_PERFIL = { dashboard: 'INSTITUICAO' };

export const esc = s => String(s).replace(/[&<>"']/g,
    c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

export function toast(texto) {
    const el = document.getElementById('toast');
    el.textContent = texto;
    el.style.display = 'block';
    setTimeout(() => { el.style.display = 'none'; }, 4500);
}

export function registrarTela(nome, renderizar) {
    telas.set(nome, renderizar);
}

export function aoNavegar(ouvinte) {
    ouvintes.push(ouvinte);
}

export function go(nome, params) {
    const exigido = EXIGE_PERFIL[nome];
    if (exigido) {
        const sessao = sessaoAtual();
        if (!sessao) { nome = 'login'; }
        else if (sessao.perfil !== exigido) {
            toast('Esta área é exclusiva para instituições.');
            nome = 'explore';
        }
    }
    const renderizar = telas.get(nome);
    const app = document.getElementById('app');
    if (renderizar) {
        renderizar(app, params);
    } else {
        app.innerHTML = '<div class="empty panel">Esta tela será entregue no módulo correspondente.</div>';
    }
    ouvintes.forEach(o => o(nome));
    window.scrollTo(0, 0);
}
