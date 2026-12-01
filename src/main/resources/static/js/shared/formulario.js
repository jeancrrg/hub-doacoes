export function valores(form) {
    const v = {};
    form.querySelectorAll('input[name], select[name], textarea[name]').forEach(c => {
        if (c.closest('[hidden]')) return;
        v[c.name] = c.value.trim();
    });
    return v;
}

export function limparErros(form) {
    form.querySelectorAll('[data-erro-para]').forEach(e => { e.textContent = ''; });
    form.querySelectorAll('[aria-invalid]').forEach(c => c.removeAttribute('aria-invalid'));
    const geral = form.querySelector('#erroGeral');
    geral.hidden = true;
    geral.textContent = '';
}

export function exibirErros(form, porCampo, mensagemGeral) {
    let primeiro = null;
    Object.entries(porCampo).forEach(([campo, mensagem]) => {
        const alvo = form.querySelector(`[data-erro-para="${CSS.escape(campo)}"]`);
        const entrada = form.querySelector(`[name="${CSS.escape(campo)}"]`);
        if (!alvo || !entrada) { mensagemGeral = mensagemGeral || `${campo}: ${mensagem}`; return; }
        alvo.textContent = mensagem;
        entrada.setAttribute('aria-invalid', 'true');
        primeiro = primeiro || entrada;
    });
    if (!primeiro && mensagemGeral) {
        const geral = form.querySelector('#erroGeral');
        geral.textContent = mensagemGeral;
        geral.hidden = false;
    }
    if (primeiro) primeiro.focus();
}

export function validarObrigatorios(form) {
    const erros = {};
    form.querySelectorAll('input[required], textarea[required], select[required]').forEach(c => {
        if (c.closest('[hidden]')) return;
        if (!c.value.trim()) erros[c.name] = 'Campo obrigatório.';
        else if (c.type === 'email' && !c.checkValidity()) erros[c.name] = 'Informe um e-mail válido.';
        else if (c.minLength > 0 && c.value.length < c.minLength) erros[c.name] = `Use ao menos ${c.minLength} caracteres.`;
    });
    return erros;
}
