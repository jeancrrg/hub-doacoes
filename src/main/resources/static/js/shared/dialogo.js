const dialogo = () => document.getElementById('modal');

export function abrirDialogo(html) {
    dialogo().innerHTML = html;
    dialogo().showModal();
    return dialogo();
}

export function fecharDialogo() {
    dialogo().close();
}
