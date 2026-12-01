import { ApiError } from '../../shared/api.js';
import { abrirDialogo, fecharDialogo } from '../../shared/dialogo.js';
import { exibirErros, limparErros, validarObrigatorios, valores } from '../../shared/formulario.js';
import { go, registrarTela, toast } from '../../shared/roteador.js';
import { encerrarSessao, sessaoAtual } from '../../shared/sessao.js';
import { cadastrar, detalhar, encerrar, listarDisponiveis, minhasNecessidades } from './model.js';
import {
    htmlConfirmarEncerramento, htmlNovaNecessidade, renderizarComoFunciona, renderizarDetalhe, renderizarErroDetalhe,
    renderizarErroListagem, renderizarExplorar, renderizarPainel, renderizarResultados,
} from './view.js';

const ESPERA_DA_BUSCA_MS = 300;
const filtros = { busca: '', categoria: '' };

function sessaoExpirada(erro) {
    if (erro instanceof ApiError && erro.status === 401) {
        encerrarSessao();
        toast('Sua sessão expirou. Entre novamente.');
        go('login');
        return true;
    }
    return false;
}

async function atualizarResultados() {
    try {
        renderizarResultados(await listarDisponiveis(filtros.busca, filtros.categoria));
    } catch {
        renderizarErroListagem();
    }
}

function telaExplorar(app) {
    renderizarExplorar(app, filtros);
    let espera;
    document.getElementById('search').addEventListener('input', e => {
        filtros.busca = e.target.value;
        clearTimeout(espera);
        espera = setTimeout(atualizarResultados, ESPERA_DA_BUSCA_MS);
    });
    document.getElementById('category').addEventListener('change', e => {
        filtros.categoria = e.target.value;
        atualizarResultados();
    });
    document.getElementById('encontrar').addEventListener('click', () => {
        document.getElementById('search').focus();
        document.getElementById('listing').scrollIntoView({ behavior: 'smooth' });
    });
    document.getElementById('cards').addEventListener('click', e => {
        const botao = e.target.closest('[data-detalhe]');
        if (botao) go('detail', { codigo: botao.dataset.detalhe });
    });
    atualizarResultados();
}

function telaComoFunciona(app) {
    renderizarComoFunciona(app);
    document.getElementById('explorar').addEventListener('click', () => go('explore'));
}

async function telaDetalhe(app, params) {
    try {
        renderizarDetalhe(app, await detalhar(params.codigo));
        document.getElementById('orientacoes').addEventListener('click',
            () => toast('Confira o endereço, os horários e as condições dos itens nesta tela.'));
    } catch {
        renderizarErroDetalhe(app);
    }
    document.getElementById('voltar').addEventListener('click', () => go('explore'));
}

async function telaPainel(app) {
    let painel;
    try {
        painel = await minhasNecessidades();
    } catch (erro) {
        if (!sessaoExpirada(erro)) toast('Não foi possível carregar suas necessidades.');
        return;
    }
    renderizarPainel(app, sessaoAtual().nome, painel);
    document.getElementById('nova').addEventListener('click', abrirNovaNecessidade);
    app.querySelector('tbody').addEventListener('click', e => {
        const botao = e.target.closest('[data-encerrar]');
        if (botao && !botao.disabled) confirmarEncerramento(botao.dataset.encerrar);
    });
}

function confirmarEncerramento(codigo) {
    abrirDialogo(htmlConfirmarEncerramento());
    document.getElementById('cancelar').addEventListener('click', fecharDialogo);
    document.getElementById('confirmar').addEventListener('click', async () => {
        try {
            await encerrar(codigo);
            fecharDialogo();
            toast('Necessidade encerrada.');
        } catch (erro) {
            fecharDialogo();
            if (!sessaoExpirada(erro)) toast(erro instanceof ApiError ? erro.mensagem : 'Não foi possível encerrar.');
        }
        go('dashboard');
    });
}

function abrirNovaNecessidade() {
    abrirDialogo(htmlNovaNecessidade());
    const form = document.getElementById('formNecessidade');
    document.getElementById('cancelar').addEventListener('click', fecharDialogo);
    form.addEventListener('submit', async e => {
        e.preventDefault();
        limparErros(form);
        const erros = validarObrigatorios(form);
        if (Object.keys(erros).length) { exibirErros(form, erros); return; }
        try {
            await cadastrar(valores(form));
            fecharDialogo();
            toast('Necessidade publicada e disponível para consulta.');
            go('dashboard');
        } catch (erro) {
            if (sessaoExpirada(erro)) { fecharDialogo(); return; }
            if (erro instanceof ApiError) exibirErros(form, erro.porCampo, erro.mensagem);
            else exibirErros(form, {}, 'Não foi possível publicar. Tente novamente.');
        }
    });
}

registrarTela('explore', telaExplorar);
registrarTela('how', telaComoFunciona);
registrarTela('detail', telaDetalhe);
registrarTela('dashboard', telaPainel);
