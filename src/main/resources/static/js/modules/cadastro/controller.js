import { ApiError } from '../../shared/api.js';
import { go, registrarTela, toast } from '../../shared/roteador.js';
import { cadastrarDoador, cadastrarInstituicao, entrar } from './model.js';
import { exibirErros, limparErros, validarObrigatorios, valores } from '../../shared/formulario.js';
import { alternarPerfil, renderizarCadastro, renderizarLogin } from './view.js';

function ligarLinks(app) {
    app.querySelectorAll('[data-ir]').forEach(b => b.addEventListener('click', () => go(b.dataset.ir)));
}

function telaCadastro(app) {
    const form = renderizarCadastro(app);
    ligarLinks(app);
    form.querySelector('#profile').addEventListener('change', e => alternarPerfil(form, e.target.value));
    form.addEventListener('submit', async e => {
        e.preventDefault();
        limparErros(form);
        const erros = validarObrigatorios(form);
        if (Object.keys(erros).length) { exibirErros(form, erros); return; }
        const v = valores(form);
        try {
            if (v.perfil === 'INSTITUICAO') await cadastrarInstituicao(v);
            else await cadastrarDoador(v);
            toast('Cadastro concluído. Entre com seu e-mail e senha.');
            go('login');
        } catch (err) {
            if (err instanceof ApiError) exibirErros(form, err.porCampo, err.mensagem);
            else exibirErros(form, {}, 'Não foi possível concluir o cadastro. Tente novamente.');
        }
    });
}

function telaLogin(app) {
    const form = renderizarLogin(app);
    ligarLinks(app);
    form.addEventListener('submit', async e => {
        e.preventDefault();
        limparErros(form);
        const erros = validarObrigatorios(form);
        if (Object.keys(erros).length) { exibirErros(form, {}, 'Informe e-mail e senha.'); return; }
        const v = valores(form);
        try {
            const sessao = await entrar(v.email, v.senha);
            toast(`Olá, ${sessao.nome}!`);
            go(sessao.perfil === 'INSTITUICAO' ? 'dashboard' : 'explore');
        } catch (err) {
            exibirErros(form, {}, err instanceof ApiError && err.status === 401
                ? err.mensagem : 'Não foi possível entrar. Tente novamente.');
        }
    });
}

registrarTela('signup', telaCadastro);
registrarTela('login', telaLogin);
