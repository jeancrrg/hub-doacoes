// Cliente da API REST: envia o token JWT, e converte erros no formato
// {status, mensagem, erros:[{campo, mensagem}]} em ApiError com mapa de erros por campo (RNF08).

const CHAVE_TOKEN = 'hub-doacoes-token';

export function guardarToken(token) {
    try { sessionStorage.setItem(CHAVE_TOKEN, token); } catch { /* navegador bloqueou: segue sem persistir */ }
}

export function lerToken() {
    try { return sessionStorage.getItem(CHAVE_TOKEN); } catch { return null; }
}

export function limparToken() {
    try { sessionStorage.removeItem(CHAVE_TOKEN); } catch { /* ignora */ }
}

export class ApiError extends Error {
    constructor(status, mensagem, erros) {
        super(mensagem);
        this.status = status;
        this.erros = erros || [];
        this.porCampo = Object.fromEntries(this.erros.map(e => [e.campo, e.mensagem]));
    }
}

export async function api(caminho, { method = 'GET', body } = {}) {
    const headers = { 'Accept': 'application/json' };
    const token = lerToken();
    if (token) headers['Authorization'] = 'Bearer ' + token;
    if (body !== undefined) headers['Content-Type'] = 'application/json';

    const resposta = await fetch(caminho, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined,
    });
    if (resposta.ok) {
        return resposta.status === 204 ? null : resposta.json();
    }
    let corpo = {};
    try { corpo = await resposta.json(); } catch { /* resposta sem corpo JSON */ }
    throw new ApiError(resposta.status, corpo.mensagem || 'Não foi possível concluir a operação.', corpo.erros);
}
