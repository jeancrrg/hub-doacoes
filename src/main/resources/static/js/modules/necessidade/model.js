import { api } from '../../shared/api.js';

export function listarDisponiveis(busca, categoria) {
    const parametros = new URLSearchParams();
    if (busca) parametros.set('busca', busca);
    if (categoria) parametros.set('categoria', categoria);
    const consulta = parametros.toString();
    return api('/api/necessidades' + (consulta ? '?' + consulta : ''));
}

export function detalhar(codigo) {
    return api('/api/necessidades/' + codigo);
}

export function cadastrar(v) {
    return api('/api/necessidades', {
        method: 'POST',
        body: {
            item: v.item,
            descricao: v.descricao,
            categoria: v.categoria,
            quantidadeNecessaria: Number(v.quantidadeNecessaria),
            unidade: v.unidade,
        },
    });
}

export function encerrar(codigo) {
    return api('/api/necessidades/' + codigo + '/encerrar', { method: 'POST' });
}

export function minhasNecessidades() {
    return api('/api/instituicoes/me/necessidades');
}

export function registrarDoacao(codigoNecessidade, quantidade) {
    return api('/api/necessidades/' + codigoNecessidade + '/doacoes', { method: 'POST', body: { quantidade } });
}

export function listarDoacoes(codigoNecessidade) {
    return api('/api/necessidades/' + codigoNecessidade + '/doacoes');
}

export function confirmarRecebimento(codigoNecessidade, codigoDoacao) {
    return api('/api/necessidades/' + codigoNecessidade + '/doacoes/' + codigoDoacao + '/confirmar', { method: 'POST' });
}
