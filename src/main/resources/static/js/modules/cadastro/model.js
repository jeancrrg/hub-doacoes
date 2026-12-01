import { api } from '../../shared/api.js';
import { salvarSessao } from '../../shared/sessao.js';

export function cadastrarDoador(v) {
    return api('/api/doadores', {
        method: 'POST',
        body: { nome: v.nome, tipo: v.tipo, telefone: v.telefone, email: v.email, senha: v.senha },
    });
}

export function cadastrarInstituicao(v) {
    return api('/api/instituicoes', {
        method: 'POST',
        body: {
            nome: v.nome, telefone: v.telefone, email: v.email, senha: v.senha,
            endereco: {
                logradouro: v['endereco.logradouro'], numero: v['endereco.numero'], bairro: v['endereco.bairro'],
                cidade: v['endereco.cidade'], siglaEstado: v['endereco.siglaEstado'].toUpperCase(),
            },
            orientacoesRecebimento: v.orientacoesRecebimento,
            horariosRecebimento: v.horariosRecebimento,
        },
    });
}

export async function entrar(email, senha) {
    const sessao = await api('/api/auth/login', { method: 'POST', body: { email, senha } });
    salvarSessao(sessao);
    return sessao;
}
