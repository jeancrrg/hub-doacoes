const dialogo = () => document.getElementById('modal');

export function abrirDialogo(html, largura) {
    dialogo().style.width = largura ? `min(${largura}, 92vw)` : '';
    dialogo().innerHTML = html;
    dialogo().showModal();
    return dialogo();
}

export function fecharDialogo() {
    dialogo().close();
}
