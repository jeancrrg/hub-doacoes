import { ApiError } from '../../shared/api.js';
import { abrirDialogo, fecharDialogo } from '../../shared/dialogo.js';
import { exibirErros, limparErros, validarObrigatorios, valores } from '../../shared/formulario.js';
import { go, registrarTela, toast } from '../../shared/roteador.js';
import { encerrarSessao, sessaoAtual } from '../../shared/sessao.js';
import {
    cadastrar, confirmarRecebimento, detalhar, encerrar, listarDisponiveis, listarDoacoes, minhasNecessidades,
    registrarDoacao,
} from './model.js';
import {
    htmlConfirmarEncerramento, htmlDoacao, htmlNovaNecessidade, htmlRecebimentos, renderizarComoFunciona,
    renderizarDetalhe, renderizarErroDetalhe, renderizarErroListagem, renderizarExplorar, renderizarPainel,
    renderizarResultados,
} from './view.js';

const ESPERA_DA_BUSCA_MS = 300;
const filtros = { busca: '', categoria: '' };
let necessidadesDoPainel = [];

function sessaoExpirada(erro) {
    if (erro instanceof ApiError && erro.status === 401) {
        encerrarSessao();
        toast('Sua sessão expirou. Entre novamente.');
        go('login');
        return true;
    }
    return false;
}

function mensagemDoErro(erro, padrao) {
    return erro instanceof ApiError ? erro.mensagem : padrao;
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
        const necessidade = await detalhar(params.codigo);
        const sessao = sessaoAtual();
        renderizarDetalhe(app, necessidade, !sessao || sessao.perfil === 'DOADOR');
        document.getElementById('orientacoes').addEventListener('click',
            () => toast('Confira o endereço, os horários e as condições dos itens nesta tela.'));
        const doar = document.getElementById('doar');
        if (doar) doar.addEventListener('click', () => iniciarDoacao(necessidade));
    } catch {
        renderizarErroDetalhe(app);
    }
    document.getElementById('voltar').addEventListener('click', () => go('explore'));
}

function iniciarDoacao(necessidade) {
    if (!sessaoAtual()) {
        toast('Entre como doador para registrar uma doação.');
        go('login');
        return;
    }
    abrirDialogo(htmlDoacao(necessidade));
    const form = document.getElementById('formDoacao');
    document.getElementById('cancelar').addEventListener('click', fecharDialogo);
    form.addEventListener('submit', async e => {
        e.preventDefault();
        limparErros(form);
        const erros = validarObrigatorios(form);
        if (Object.keys(erros).length) { exibirErros(form, erros); return; }
        try {
            await registrarDoacao(necessidade.codigo, Number(valores(form).quantidade));
            fecharDialogo();
            toast('Doação registrada. Aguarde a confirmação do recebimento pela instituição.');
            go('detail', { codigo: necessidade.codigo });
        } catch (erro) {
            if (sessaoExpirada(erro)) { fecharDialogo(); return; }
            exibirErros(form, erro instanceof ApiError ? erro.porCampo : {},
                mensagemDoErro(erro, 'Não foi possível registrar a doação. Tente novamente.'));
        }
    });
}

async function carregarPainel(app) {
    const painel = await minhasNecessidades();
    necessidadesDoPainel = painel.necessidades;
    renderizarPainel(app, sessaoAtual().nome, painel);
    document.getElementById('nova').addEventListener('click', abrirNovaNecessidade);
    app.querySelector('tbody').addEventListener('click', e => {
        const encerrarBotao = e.target.closest('[data-encerrar]');
        if (encerrarBotao && !encerrarBotao.disabled) {
            confirmarEncerramento(encerrarBotao.dataset.encerrar);
            return;
        }
        const recebimentos = e.target.closest('[data-recebimentos]');
        if (recebimentos) abrirRecebimentos(Number(recebimentos.dataset.recebimentos));
    });
}

async function telaPainel(app) {
    try {
        await carregarPainel(app);
    } catch (erro) {
        if (!sessaoExpirada(erro)) toast('Não foi possível carregar suas necessidades.');
    }
}

async function abrirRecebimentos(codigo) {
    const necessidade = necessidadesDoPainel.find(n => n.codigo === codigo);
    let doacoes;
    try {
        doacoes = await listarDoacoes(codigo);
    } catch (erro) {
        if (!sessaoExpirada(erro)) toast(mensagemDoErro(erro, 'Não foi possível carregar os recebimentos.'));
        return;
    }
    const podeConfirmar = necessidade.status === 'ABERTA' || necessidade.status === 'PARCIALMENTE_ATENDIDA';
    abrirDialogo(htmlRecebimentos(necessidade, doacoes, podeConfirmar), '720px');
    document.getElementById('fechar').addEventListener('click', fecharDialogo);
    document.querySelector('#modal tbody').addEventListener('click', e => {
        const botao = e.target.closest('[data-confirmar]');
        if (botao) confirmarDoacao(codigo, botao);
    });
}

async function confirmarDoacao(codigoNecessidade, botao) {
    botao.disabled = true;
    try {
        await confirmarRecebimento(codigoNecessidade, botao.dataset.confirmar);
    } catch (erro) {
        fecharDialogo();
        if (!sessaoExpirada(erro)) toast(mensagemDoErro(erro, 'Não foi possível confirmar o recebimento.'));
        go('dashboard');
        return;
    }
    toast('Recebimento confirmado. Quantidades atualizadas.');
    fecharDialogo();
    try {
        await carregarPainel(document.getElementById('app'));
    } catch {
        go('dashboard');
        return;
    }
    abrirRecebimentos(codigoNecessidade);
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
            if (!sessaoExpirada(erro)) toast(mensagemDoErro(erro, 'Não foi possível encerrar.'));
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
            exibirErros(form, erro instanceof ApiError ? erro.porCampo : {},
                mensagemDoErro(erro, 'Não foi possível publicar. Tente novamente.'));
        }
    });
}

registrarTela('explore', telaExplorar);
registrarTela('how', telaComoFunciona);
registrarTela('detail', telaDetalhe);
registrarTela('dashboard', telaPainel);
