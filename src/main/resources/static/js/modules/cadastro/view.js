export function renderizarCadastro(app) {
    app.innerHTML = `<div class="form panel"><div class="eyebrow">Faça parte</div><h2>Comece sua participação</h2><p class="muted">Escolha como deseja contribuir.</p>
<form id="signup" novalidate>
<div class="field"><label for="profile">Perfil</label><select id="profile" name="perfil" style="width:100%"><option value="DOADOR">Doador</option><option value="INSTITUICAO">Instituição</option></select></div>
<div class="field"><label for="nome">Nome ou razão social</label><input id="nome" name="nome" required maxlength="100" autocomplete="name"><small class="erro-campo" data-erro-para="nome" role="alert"></small></div>
<div class="field" id="typeField"><label for="tipo">Tipo de doador</label><select id="tipo" name="tipo" style="width:100%"><option value="PESSOA_FISICA">Pessoa física</option><option value="EMPRESA">Empresa</option><option value="ORGANIZACAO">Organização</option></select><small class="erro-campo" data-erro-para="tipo" role="alert"></small></div>
<div class="field"><label for="telefone">Telefone de contato</label><input id="telefone" name="telefone" type="tel" required maxlength="30" autocomplete="tel"><small class="erro-campo" data-erro-para="telefone" role="alert"></small></div>
<div class="field"><label for="email">E-mail (será seu login)</label><input id="email" name="email" type="email" required autocomplete="email"><small class="erro-campo" data-erro-para="email" role="alert"></small></div>
<div class="field"><label for="senha">Senha (mínimo de 8 caracteres)</label><input id="senha" name="senha" type="password" required minlength="8" maxlength="72" autocomplete="new-password"><small class="erro-campo" data-erro-para="senha" role="alert"></small></div>
<div id="orgFields" hidden>
<div class="field"><label for="logradouro">Endereço de entrega (rua)</label><input id="logradouro" name="endereco.logradouro" maxlength="180"><small class="erro-campo" data-erro-para="endereco.logradouro" role="alert"></small></div>
<div class="row"><div class="field"><label for="numero">Número</label><input id="numero" name="endereco.numero" maxlength="20"><small class="erro-campo" data-erro-para="endereco.numero" role="alert"></small></div><div class="field"><label for="bairro">Bairro</label><input id="bairro" name="endereco.bairro" maxlength="100"><small class="erro-campo" data-erro-para="endereco.bairro" role="alert"></small></div></div>
<div class="row"><div class="field"><label for="cidade">Cidade</label><input id="cidade" name="endereco.cidade" maxlength="100" value="Uberlândia"><small class="erro-campo" data-erro-para="endereco.cidade" role="alert"></small></div><div class="field"><label for="uf">UF</label><input id="uf" name="endereco.siglaEstado" maxlength="2" value="MG"><small class="erro-campo" data-erro-para="endereco.siglaEstado" role="alert"></small></div></div>
<div class="field"><label for="hours">Horários de recebimento</label><input id="hours" name="horariosRecebimento" maxlength="120"><small class="erro-campo" data-erro-para="horariosRecebimento" role="alert"></small></div>
<div class="field"><label for="orientacoes">Orientações e condições de recebimento</label><textarea id="orientacoes" name="orientacoesRecebimento" maxlength="500" placeholder="Ex.: produtos lacrados e dentro da validade"></textarea><small class="erro-campo" data-erro-para="orientacoesRecebimento" role="alert"></small></div>
</div>
<div class="notice" id="erroGeral" role="alert" hidden></div>
<button type="submit">Concluir cadastro</button>
<p class="muted" style="margin-top:16px">Já tem conta? <button type="button" class="back" data-ir="login">Entrar</button></p>
</form></div>`;
    return document.getElementById('signup');
}

export function renderizarLogin(app) {
    app.innerHTML = `<div class="form panel"><div class="eyebrow">Bem-vindo de volta</div><h2>Entrar</h2><p class="muted">Acesse sua conta de doador ou de instituição.</p>
<form id="login" novalidate>
<div class="field"><label for="email">E-mail</label><input id="email" name="email" type="email" required autocomplete="username"></div>
<div class="field"><label for="senha">Senha</label><input id="senha" name="senha" type="password" required autocomplete="current-password"></div>
<div class="notice" id="erroGeral" role="alert" hidden></div>
<button type="submit">Entrar</button>
<p class="muted" style="margin-top:16px">Ainda não tem conta? <button type="button" class="back" data-ir="signup">Cadastre-se</button></p>
</form></div>`;
    return document.getElementById('login');
}

export function alternarPerfil(form, perfil) {
    const instituicao = perfil === 'INSTITUICAO';
    form.querySelector('#orgFields').hidden = !instituicao;
    form.querySelector('#typeField').hidden = instituicao;
    form.querySelectorAll('#orgFields input, #orgFields textarea').forEach(c => { c.required = instituicao; });
}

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
