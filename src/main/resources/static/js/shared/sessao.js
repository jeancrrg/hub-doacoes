import { guardarToken, lerToken, limparToken } from './api.js';

const CHAVE = 'hub-doacoes-sessao';

export function salvarSessao({ token, perfil, codigo, nome }) {
    guardarToken(token);
    try { sessionStorage.setItem(CHAVE, JSON.stringify({ perfil, codigo, nome })); } catch {}
}

export function sessaoAtual() {
    const token = lerToken();
    if (!token) return null;
    try { return JSON.parse(sessionStorage.getItem(CHAVE)); } catch { return null; }
}

export function encerrarSessao() {
    limparToken();
    try { sessionStorage.removeItem(CHAVE); } catch {}
}
