import { esc } from '../../shared/roteador.js';

const ICONES = { ALIMENTOS: '🌾', ROUPAS: '🧣', HIGIENE: '🧼', OUTROS: '♡' };
const CATEGORIAS = { ALIMENTOS: 'Alimentos', ROUPAS: 'Roupas', HIGIENE: 'Higiene', OUTROS: 'Outros' };
const UNIDADES = { UNIDADES: 'unidades', KG: 'kg', LITROS: 'litros', PACOTES: 'pacotes' };
const STATUS = {
    ABERTA: 'Aberta',
    PARCIALMENTE_ATENDIDA: 'Parcialmente atendida',
    ATENDIDA: 'Atendida',
    ENCERRADA: 'Encerrada',
};

const rotuloCategoria = c => CATEGORIAS[c] || c;
const rotuloUnidade = u => UNIDADES[u] || u;
const rotuloStatus = s => STATUS[s] || s;

function passos() {
    return '<div class="steps"><div><b>1</b><h3>Encontre uma necessidade</h3><p class="muted">Consulte os itens solicitados pelas instituições locais.</p></div><div><b>2</b><h3>Entregue diretamente</h3><p class="muted">Confira as orientações e leve os itens à instituição.</p></div><div><b>3</b><h3>A instituição confirma</h3><p class="muted">O recebimento é registrado e as quantidades são atualizadas.</p></div></div>';
}

function cartao(n) {
    const unidade = rotuloUnidade(n.unidade);
    return `<article class="card"><div class="cover" aria-hidden="true">${ICONES[n.categoria] || '♡'}</div><div class="card-body"><span class="badge">${esc(rotuloCategoria(n.categoria))}</span><h3>${esc(n.item)}</h3><small>${esc(n.instituicao.nome)} · ${esc(n.instituicao.bairro)}</small><p style="margin-top:14px">Faltam <strong>${n.quantidadeRestante} ${esc(unidade)}</strong></p><progress value="${Math.min(n.quantidadeAtendida, n.quantidadeNecessaria)}" max="${n.quantidadeNecessaria}" aria-label="Progresso de arrecadação"></progress><small>${n.quantidadeAtendida} de ${n.quantidadeNecessaria} ${esc(unidade)} recebidos</small><button class="secondary" data-detalhe="${n.codigo}">Ver necessidade →</button></div></article>`;
}

export function renderizarExplorar(app, filtros) {
    const opcoes = [['', 'Todas'], ...Object.entries(CATEGORIAS)]
        .map(([valor, rotulo]) => `<option value="${valor}"${valor === filtros.categoria ? ' selected' : ''}>${rotulo}</option>`).join('');
    app.innerHTML = `<section class="hero"><div><div class="eyebrow">Solidariedade que começa perto · Uberlândia/MG</div><h1>O que você tem pode ser o que alguém precisa.</h1><p class="muted">Encontre necessidades de instituições locais e descubra onde seus itens podem fazer a diferença.</p><button id="encontrar">Encontrar onde doar ↓</button></div><div class="art"><div class="eyebrow" style="color:#d5e8bc">Cada contribuição conta</div><h2>Uma cidade.<br>Muitas formas de ajudar.</h2><div class="mini">🌾 Alimentos para uma mesa mais completa</div><div class="mini">🧣 Roupas e cobertores para acolher</div><div class="mini">🧼 Itens essenciais para o cuidado diário</div></div></section><section id="listing"><div class="section-head"><div><h2>Encontre um destino para sua doação</h2><span class="muted" id="count"></span></div><span class="badge">📍 Uberlândia/MG</span></div><div class="filters"><input id="search" aria-label="Buscar necessidades" placeholder="Busque por item, instituição ou bairro" value="${esc(filtros.busca)}"><select id="category" aria-label="Filtrar categoria">${opcoes}</select></div><div class="grid" id="cards"></div></section>${passos()}`;
}

export function renderizarResultados(necessidades) {
    const cartoes = document.getElementById('cards');
    if (!cartoes) return;
    cartoes.innerHTML = necessidades.length
        ? necessidades.map(cartao).join('')
        : '<div class="empty panel">Nenhuma necessidade encontrada. Experimente outra busca ou categoria.</div>';
    document.getElementById('count').textContent = necessidades.length + ' necessidades disponíveis';
}

export function renderizarErroListagem() {
    const cartoes = document.getElementById('cards');
    if (!cartoes) return;
    cartoes.innerHTML = '<div class="empty panel">Não foi possível carregar as necessidades. Tente novamente.</div>';
    document.getElementById('count').textContent = '';
}

export function renderizarComoFunciona(app) {
    app.innerHTML = '<div class="eyebrow">Doar com informação</div><h1>Da intenção à entrega.</h1><p class="muted">O Hub aproxima você das necessidades locais. A entrega dos itens acontece diretamente na instituição.</p>' + passos() + '<div class="notice">Confira o tipo de item, a quantidade ainda necessária e as condições de recebimento antes de realizar a entrega.</div><button id="explorar">Explorar necessidades</button>';
}

export function renderizarDetalhe(app, n, podeDoar) {
    const unidade = esc(rotuloUnidade(n.unidade));
    app.innerHTML = `<button class="back" id="voltar">← Voltar às necessidades</button><div class="detail"><section class="panel"><span class="badge">${esc(rotuloCategoria(n.categoria))} · ${esc(rotuloStatus(n.status))}</span><h1 style="font-size:36px">${esc(n.item)}</h1><p class="muted">${esc(n.instituicao.nome)} · ${esc(n.instituicao.bairro)}</p><div class="cover" style="border-radius:12px;height:170px">${ICONES[n.categoria] || '♡'}</div><h3>Sobre esta necessidade</h3><p>${esc(n.descricao)}</p><h3>O que a instituição precisa</h3><p>${esc(n.item)} · Meta: ${n.quantidadeNecessaria} ${unidade}</p><progress max="${n.quantidadeNecessaria}" value="${Math.min(n.quantidadeAtendida, n.quantidadeNecessaria)}"></progress><p class="muted">${n.quantidadeAtendida} recebidos · ${n.quantidadeRestante} ainda necessários</p></section><aside class="panel"><div class="eyebrow">Sua contribuição começa aqui</div><h2>Como entregar</h2><h3>📍 Local</h3><p>${esc(n.orientacoes.endereco)}</p><h3>◷ Horários</h3><p>${esc(n.orientacoes.horarios)}</p><h3>Condições dos itens</h3><p>${esc(n.orientacoes.condicoes)}</p><h3>Contato da instituição</h3><p>${esc(n.orientacoes.telefone)}</p><div class="notice">A entrega ocorre diretamente na instituição. Somente o recebimento confirmado atualiza as quantidades.</div><div class="row">${podeDoar ? '<button id="doar">Quero doar</button>' : ''}<button class="secondary" id="orientacoes">Consultar orientações</button></div></aside></div>`;
}

export function renderizarErroDetalhe(app) {
    app.innerHTML = '<button class="back" id="voltar">← Voltar às necessidades</button><div class="empty panel">Esta necessidade não está mais disponível.</div>';
}

function linhaDaTabela(n) {
    const unidade = esc(rotuloUnidade(n.unidade));
    const encerravel = n.status === 'ABERTA' || n.status === 'PARCIALMENTE_ATENDIDA';
    return `<tr><td><strong>${esc(n.item)}</strong><br><small>${esc(rotuloCategoria(n.categoria))} (${unidade})</small></td><td>${n.quantidadeAtendida} / ${n.quantidadeNecessaria}</td><td><span class="badge">${esc(rotuloStatus(n.status))}</span></td><td><button data-recebimentos="${n.codigo}"${encerravel ? '' : ' class="secondary"'}>${encerravel ? 'Registrar recebimento' : 'Ver recebimentos'}</button> <button class="secondary" data-encerrar="${n.codigo}"${encerravel ? '' : ' disabled'}>Encerrar</button></td></tr>`;
}

export function renderizarPainel(app, nomeInstituicao, painel) {
    const linhas = painel.necessidades.length
        ? painel.necessidades.map(linhaDaTabela).join('')
        : '<tr><td colspan="4">Publique sua primeira necessidade para começar.</td></tr>';
    app.innerHTML = `<div class="section-head"><div><div class="eyebrow">Área da instituição</div><h1 style="font-size:36px;margin:10px 0">Suas necessidades, em um só lugar.</h1><p class="muted">Publique necessidades e acompanhe o recebimento dos itens.</p></div><button id="nova">+ Nova necessidade</button></div><p class="muted">Instituição: <strong>${esc(nomeInstituicao)}</strong></p><div class="stats"><div class="stat"><strong>${painel.abertas}</strong>Necessidades abertas</div><div class="stat"><strong>${painel.atendidas}</strong>Necessidades atendidas</div><div class="stat"><strong>${painel.total}</strong>Necessidades cadastradas</div></div><div class="panel table-wrap"><h2>Necessidades e recebimentos</h2><table><thead><tr><th>Necessidade / item</th><th>Recebido / meta</th><th>Status</th><th>Ações</th></tr></thead><tbody>${linhas}</tbody></table></div>`;
}

export function htmlConfirmarEncerramento() {
    return '<h2>Encerrar necessidade?</h2><p>A necessidade deixará de aparecer na busca de necessidades disponíveis. O histórico de recebimentos será preservado.</p><div class="row"><button class="secondary" id="cancelar">Cancelar</button><button id="confirmar">Encerrar necessidade</button></div>';
}

export function htmlNovaNecessidade() {
    const categorias = Object.entries(CATEGORIAS).map(([v, r]) => `<option value="${v}">${r}</option>`).join('');
    const unidades = Object.entries(UNIDADES).map(([v, r]) => `<option value="${v}">${r}</option>`).join('');
    return `<h2>Nova necessidade</h2><form id="formNecessidade" novalidate>
<div class="field"><label for="item">Item solicitado</label><input id="item" name="item" required maxlength="100"><small class="erro-campo" data-erro-para="item" role="alert"></small></div>
<div class="field"><label for="descricao">Descrição</label><textarea id="descricao" name="descricao" required maxlength="255"></textarea><small class="erro-campo" data-erro-para="descricao" role="alert"></small></div>
<div class="row"><div class="field"><label for="categoria">Categoria</label><select id="categoria" name="categoria" required>${categorias}</select><small class="erro-campo" data-erro-para="categoria" role="alert"></small></div><div class="field"><label for="unidade">Unidade de medida</label><select id="unidade" name="unidade" required>${unidades}</select><small class="erro-campo" data-erro-para="unidade" role="alert"></small></div></div>
<div class="field"><label for="quantidade">Quantidade necessária</label><input id="quantidade" name="quantidadeNecessaria" type="number" min="1" step="1" required><small class="erro-campo" data-erro-para="quantidadeNecessaria" role="alert"></small></div>
<div class="notice" id="erroGeral" role="alert" hidden></div>
<div class="row"><button type="button" class="secondary" id="cancelar">Cancelar</button><button type="submit">Publicar necessidade</button></div></form>`;
}

const STATUS_DOACAO = { PENDENTE: 'Pendente', CONFIRMADA: 'Confirmada' };

function dataBrasileira(iso) {
    return iso ? iso.split('-').reverse().join('/') : '—';
}

export function htmlDoacao(n) {
    const unidade = esc(rotuloUnidade(n.unidade));
    return `<h2>Quero doar</h2><p>${esc(n.item)} · ${esc(n.instituicao.nome)}</p><p class="muted">Ainda faltam ${n.quantidadeRestante} ${unidade}.</p><form id="formDoacao" novalidate>
<div class="field"><label for="quantidade">Quantidade a doar (${unidade})</label><input id="quantidade" name="quantidade" type="number" min="1" step="1" required><small class="erro-campo" data-erro-para="quantidade" role="alert"></small></div>
<div class="notice">A entrega ocorre diretamente na instituição. A quantidade só é contabilizada depois que a instituição confirmar o recebimento.</div>
<div class="notice" id="erroGeral" role="alert" hidden></div>
<div class="row"><button type="button" class="secondary" id="cancelar">Cancelar</button><button type="submit">Registrar doação</button></div></form>`;
}

function linhaDeDoacao(d, unidade, podeConfirmar) {
    const acao = d.status === 'PENDENTE' && podeConfirmar
        ? `<button style="white-space:nowrap" data-confirmar="${d.codigo}" aria-label="Confirmar recebimento de ${d.quantidadeDoada} ${esc(unidade)}">Confirmar</button>`
        : '';
    return `<tr><td>${esc(d.doador || '—')}</td><td>${d.quantidadeDoada} ${esc(unidade)}</td><td>${dataBrasileira(d.dataDoacao)}</td><td><span class="badge">${esc(STATUS_DOACAO[d.status] || d.status)}</span></td><td>${acao}</td></tr>`;
}

export function htmlRecebimentos(n, doacoes, podeConfirmar) {
    const unidade = rotuloUnidade(n.unidade);
    const linhas = doacoes.length
        ? doacoes.map(d => linhaDeDoacao(d, unidade, podeConfirmar)).join('')
        : '<tr><td colspan="5">Nenhuma doação registrada ainda.</td></tr>';
    const orientacao = podeConfirmar
        ? 'Registre apenas os itens efetivamente recebidos.'
        : 'Esta necessidade não aceita mais confirmações; o histórico foi preservado.';
    return `<h2>Registrar recebimento</h2><p>${esc(n.item)} · ${n.quantidadeAtendida} de ${n.quantidadeNecessaria} ${esc(unidade)} recebidos</p><p class="muted">${orientacao}</p><div class="table-wrap"><table><thead><tr><th>Doador</th><th>Quantidade</th><th>Data</th><th>Status</th><th>Ação</th></tr></thead><tbody>${linhas}</tbody></table></div><div class="row" style="margin-top:16px"><button class="secondary" id="fechar">Fechar</button></div>`;
}
