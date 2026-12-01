// Casca do front: roteador de telas, toast e helpers. Cada módulo registra suas telas
// (js/modules/<modulo>/controller.js) com registrarTela(); nada de regra de negócio aqui.

const telas = new Map();
const app = document.getElementById('app');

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

export function go(nome, params) {
    document.querySelectorAll('[data-nav]').forEach(b => b.classList.toggle('active', b.dataset.nav === nome));
    const renderizar = telas.get(nome);
    if (renderizar) {
        renderizar(app, params);
    } else {
        app.innerHTML = '<div class="empty panel">Esta tela será entregue no módulo correspondente.</div>';
    }
    window.scrollTo(0, 0);
}

document.querySelectorAll('[data-nav]').forEach(b => b.addEventListener('click', () => go(b.dataset.nav)));

go('explore');
