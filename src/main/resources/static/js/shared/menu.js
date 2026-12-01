import { aoNavegar, go, toast } from './roteador.js';
import { encerrarSessao, sessaoAtual } from './sessao.js';

const EXPLORAR = { nav: 'explore', rotulo: 'Explorar necessidades' };
const COMO_FUNCIONA = { nav: 'how', rotulo: 'Como funciona' };
const CADASTRAR = { nav: 'signup', rotulo: 'Cadastrar-se', secundario: true };
const AREA_INSTITUICAO = { nav: 'dashboard', rotulo: 'Área da instituição' };
const SAIR = { acao: 'sair', rotulo: 'Sair' };

function botoesDo(sessao) {
    if (!sessao) return [EXPLORAR, COMO_FUNCIONA, CADASTRAR, AREA_INSTITUICAO];
    if (sessao.perfil === 'INSTITUICAO') return [EXPLORAR, COMO_FUNCIONA, { ...SAIR, secundario: true }, AREA_INSTITUICAO];
    return [EXPLORAR, COMO_FUNCIONA, SAIR];
}

function renderizar(telaAtiva) {
    const menu = document.getElementById('menu');
    menu.innerHTML = botoesDo(sessaoAtual()).map(b =>
        `<button type="button" class="${[b.secundario ? 'secondary' : '', b.nav === telaAtiva ? 'active' : ''].join(' ').trim()}"` +
        (b.nav ? ` data-nav="${b.nav}"` : ` data-acao="${b.acao}"`) + `>${b.rotulo}</button>`).join('');
}

export function iniciarMenu() {
    const menu = document.getElementById('menu');
    menu.addEventListener('click', e => {
        const botao = e.target.closest('button');
        if (!botao) return;
        if (botao.dataset.acao === 'sair') {
            encerrarSessao();
            toast('Você saiu da sua conta.');
            go('explore');
        } else if (botao.dataset.nav) {
            go(botao.dataset.nav);
        }
    });
    aoNavegar(renderizar);
}
