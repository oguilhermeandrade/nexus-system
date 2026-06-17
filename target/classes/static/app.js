const API = window.location.origin;
let token = null, userRole = null, paginaProd = 0;
let sessionInterval = null, sessionExpiry = null;
let fornecedoresCache = [], produtosCache = [], clientesCache = [], vendasCache = [];
const CATEGORIAS_PC = ["Processador","Placa-mãe","Memória RAM","Placa de Vídeo","Armazenamento","Fonte","Gabinete","Refrigeração","Periféricos e Acessórios"];
let categoriaAtivaPc = CATEGORIAS_PC[0];

// ============================================================
// AUTH
// ============================================================
async function fazerLogin() {
    const email = document.getElementById('loginEmail').value.trim();
    const senha = document.getElementById('loginSenha').value;
    if (!email || !senha) { mostrarLoginErr('Preencha e-mail e senha.'); return; }
    try {
        const res = await fetch(`${API}/auth/login`, {
            method:'POST', headers:{'Content-Type':'application/json'},
            body: JSON.stringify({email, senha})
        });
        if (!res.ok) { const e = await res.json(); mostrarLoginErr(e.erro || 'Credenciais inválidas.'); return; }
        const dados = await res.json();
        token = dados.token;
        sessionExpiry = Date.now() + 86400000;
        const payload = JSON.parse(atob(token.split('.')[1]));
        const isAdmin = String(payload.authorities || '').includes('ADMIN');
        userRole = isAdmin ? 'ROLE_ADMIN' : 'ROLE_USER';

        document.getElementById('headerEmail').textContent = dados.email;
        document.getElementById('headerAvatar').textContent = dados.email.charAt(0).toUpperCase();
        document.getElementById('headerRole').textContent = isAdmin ? 'ADMIN' : 'USER';
        document.getElementById('telaLogin').style.display = 'none';
        document.getElementById('app').style.display = 'block';

        document.getElementById('navUsuarios').style.display = isAdmin ? 'flex' : 'none';
        document.getElementById('sectionAdmin').style.display = isAdmin ? 'block' : 'none';
        document.getElementById('navFornecedores').style.display = isAdmin ? 'flex' : 'none';
        document.getElementById('btnNovoProduto').style.display = isAdmin ? 'inline-flex' : 'none';
        document.getElementById('btnNovoSetup').style.display = isAdmin ? 'inline-flex' : 'none';
        document.getElementById('thAcoesProd').style.display = isAdmin ? '' : 'none';

        iniciarTimer();
        ir('dashboard', document.querySelector('.side-btn'));
    } catch(e) { mostrarLoginErr('Erro ao conectar com o servidor.'); }
}

function mostrarLoginErr(msg) {
    const el = document.getElementById('loginMsg');
    el.textContent = msg; el.style.display = 'block';
}

function logout() {
    document.getElementById('toast').style.display = 'none';
    token = null; userRole = null;
    fornecedoresCache=[]; produtosCache=[]; clientesCache=[]; vendasCache=[];
    clearInterval(sessionInterval);
    document.getElementById('telaLogin').style.display = 'flex';
    document.getElementById('app').style.display = 'none';
    document.getElementById('loginEmail').value = '';
    document.getElementById('loginSenha').value = '';
    document.getElementById('loginMsg').style.display = 'none';
}

function ah() { return {'Authorization':`Bearer ${token}`,'Content-Type':'application/json'}; }

async function req(url, opts = {}) {
    opts.headers = {...ah(), ...(opts.headers||{})};
    const res = await fetch(url, opts);
    if (res.status === 401) { toast('Sessão expirada.','aviso'); setTimeout(logout,1500); throw new Error('401'); }
    return res;
}

function iniciarTimer() {
    clearInterval(sessionInterval);
    sessionInterval = setInterval(() => {
        const r = sessionExpiry - Date.now();
        if (r <= 0) { clearInterval(sessionInterval); toast('Sessão expirada.','aviso'); setTimeout(logout,1500); return; }
        const h = Math.floor(r/3600000), m = Math.floor((r%3600000)/60000);
        const t = document.getElementById('sessionTimer');
        t.textContent = `⏱ ${String(h).padStart(2,'0')}:${String(m).padStart(2,'0')}`;
        t.className = r < 300000 ? 'expirando' : '';
    }, 10000);
}

// ============================================================
// NAVEGAÇÃO
// ============================================================
function ir(secao, btn) {
    if ((secao==='usuarios'||secao==='fornecedores') && userRole!=='ROLE_ADMIN') return;
    ['dashboard','produtos','setups','vendas','clientes','fornecedores','usuarios'].forEach(s => {
        const el = document.getElementById('sec'+cap(s));
        if (el) el.style.display = 'none';
    });
    document.querySelectorAll('.side-btn').forEach(b => b.classList.remove('active'));
    if (btn) btn.classList.add('active');
    const sec = document.getElementById('sec'+cap(secao));
    if (sec) sec.style.display = 'block';
    const titulos = {dashboard:'Dashboard',produtos:'Produtos',setups:'Setups Gamer',vendas:'Vendas',clientes:'Clientes',fornecedores:'Fornecedores',usuarios:'Usuários'};
    const titleEl = document.getElementById('headerPageTitle');
    if (titleEl) titleEl.textContent = titulos[secao] || '';
    const fn = {dashboard:carregarDashboard,produtos:carregarProdutos,setups:carregarSetups,
                vendas:carregarVendas,clientes:carregarClientes,
                fornecedores:carregarFornecedores,usuarios:carregarUsuarios};
    if (fn[secao]) fn[secao]();
}
const cap = s => s.charAt(0).toUpperCase() + s.slice(1);

// ============================================================
// TOAST & MODAL
// ============================================================
function toast(txt, tipo='sucesso') {
    const el = document.getElementById('toast');
    clearTimeout(el._t);
    el.textContent = txt; el.className = tipo; el.style.display = 'block';
    el._t = setTimeout(() => el.style.display = 'none', 3000);
}

function confirmar(titulo, msg, cb) {
    document.getElementById('confirmTitulo').textContent = titulo;
    document.getElementById('confirmMsg').textContent = msg;
    document.getElementById('modalConfirm').classList.add('aberto');
    document.getElementById('confirmBtn').onclick = () => { fecharModal('modalConfirm'); cb(); };
}
function abrirModal(id) { document.getElementById(id).classList.add('aberto'); }
function fecharModal(id) { document.getElementById(id).classList.remove('aberto'); }

// Toggle de formulários inline
function toggleForm(cardId, btnId, textoAberto, textoFechado) {
    const card = document.getElementById(cardId);
    const btn  = document.getElementById(btnId);
    const aberto = card.style.display !== 'none';
    card.style.display = aberto ? 'none' : 'block';
    if (btn) btn.textContent = aberto ? textoFechado : textoAberto;
}
function toggleFormProduto()    { toggleForm('formProdutoCard','btnNovoProduto','✕ Cancelar','+ Novo Produto'); }
function toggleFormSetup()      { toggleForm('formSetupCard','btnNovoSetup','✕ Cancelar','+ Novo Setup'); }
function toggleFormVenda()      { toggleForm('formVendaCard','btnNovaVenda','✕ Cancelar','+ Nova Venda'); }
function toggleFormCliente()    { toggleForm('formClienteCard','btnNovoCliente','✕ Cancelar','+ Novo Cliente'); }
function toggleFormFornecedor() { toggleForm('formFornCard','btnNovoFornecedor','✕ Cancelar','+ Novo Fornecedor'); }
function toggleFormUsuario()    { toggleForm('formUsuCard','btnNovoUsuario','✕ Cancelar','+ Novo Usuário'); }

// ============================================================
// DASHBOARD
// ============================================================
// Renderiza lista de estoque crítico limitada a 5 itens, com botão "Ver mais"
let estoqueExpandido = {};
function renderListaEstoque(elementId, lista, zero) {
    const el = document.getElementById(elementId);
    if (!el) return;
    if (lista.length === 0) {
        el.innerHTML = zero
            ? '<p class="empty-txt">✅ Todos os produtos têm estoque.</p>'
            : '<p class="empty-txt">✅ Nenhum produto com estoque baixo.</p>';
        return;
    }
    const expandido = !!estoqueExpandido[elementId];
    const visiveis = expandido ? lista : lista.slice(0, 5);
    const itensHtml = visiveis.map(p => `<div class="estq-item ${zero?'zero':''}"><div><div class="estq-nome">${p.nome}</div><div class="estq-cat">${p.categoria}</div></div><div class="estq-qtd">${zero?'0':p.quantidade} un.</div></div>`).join('');
    const botaoHtml = lista.length > 5
        ? `<button class="btn btn-ghost btn-sm btn-full" style="margin-top:8px" onclick="toggleEstoqueExpandido('${elementId}')">${expandido ? '▲ Ver menos' : `▼ Ver mais (${lista.length - 5})`}</button>`
        : '';
    el.innerHTML = itensHtml + botaoHtml;
}

function toggleEstoqueExpandido(elementId) {
    estoqueExpandido[elementId] = !estoqueExpandido[elementId];
    carregarDashboard();
}

async function carregarDashboard() {
    try {
        const res = await req(`${API}/dashboard`);
        const d = await res.json();
        document.getElementById('dProdutos').textContent = d.totalProdutos;
        document.getElementById('dClientes').textContent = d.totalClientes;
        document.getElementById('dFornecedores').textContent = d.totalFornecedores;
        document.getElementById('dVendas').textContent = d.totalVendas;
        document.getElementById('dSetups').textContent = d.totalSetups;
        document.getElementById('dFaturamento').textContent = 'R$ ' + Number(d.faturamentoMes).toLocaleString('pt-BR',{minimumFractionDigits:2});

        const top = d.topProdutos || [];
        document.getElementById('topProdutos').innerHTML = top.length === 0
            ? '<p class="empty-txt">Nenhuma venda registrada.</p>'
            : top.map((p,i) => `<div class="top-item"><span class="top-rank">#${i+1}</span><span class="top-nome">${p.nome}</span><span class="top-qtd">${p.totalVendido} un.</span></div>`).join('');

        const baixo = (d.estoqueBaixo || []).slice().sort((a,b) => a.quantidade - b.quantidade);
        renderListaEstoque('dashEstoqueBaixo', baixo, false);

        const zero = d.semEstoque || [];
        renderListaEstoque('dashSemEstoque', zero, true);

        const meses = d.faturamentoPorMes || [];
        if (meses.length > 0) {
            const max = Math.max(...meses.map(m => Number(m.faturamento) || 0), 1);
            document.getElementById('chartFaturamento').innerHTML = meses.map(m => {
                const h = Math.max(Math.round((Number(m.faturamento)/max)*100), 4);
                return `<div class="chart-bar" style="height:${h}%" title="R$ ${Number(m.faturamento).toLocaleString('pt-BR',{minimumFractionDigits:2})}">
                    <span class="chart-bar-label">${m.mes}</span>
                    <span class="chart-bar-val">R$${Math.round(Number(m.faturamento)/1000)}k</span>
                </div>`;
            }).join('');
        } else {
            document.getElementById('chartFaturamento').innerHTML = '<p class="empty-txt">Nenhuma venda registrada no ano atual.</p>';
        }
    } catch(e) { if(e.message!=='401') console.error(e); }
}

// ============================================================
// PRODUTOS — STOCK MENU
// ============================================================
async function carregarProdutos(pagina=0) {
    paginaProd = pagina;
    await carregarFornecedoresCache();
    try {
        const res = await req(`${API}/produtos?page=${pagina}&size=10&sort=nome`);
        const r = await res.json();
        renderProdutos(r.content);
        renderPag(r.totalPages, pagina, 'pagProdutos', carregarProdutos);
    } catch(e) { if(e.message!=='401') document.getElementById('tbProdutos').innerHTML='<tr><td colspan="8" class="empty-td" style="color:var(--red)">Erro ao carregar.</td></tr>'; }
}

async function buscarProdutos() {
    const nome = document.getElementById('buscaPNome').value.trim();
    const cat  = document.getElementById('buscaPCat').value.trim();
    try {
        let url;
        if (nome) url = `${API}/produtos/busca?nome=${encodeURIComponent(nome)}&page=0&size=10`;
        else if (cat) url = `${API}/produtos/categoria/${encodeURIComponent(cat)}?page=0&size=10`;
        else { carregarProdutos(); return; }
        const res = await req(url);
        const r = await res.json();
        renderProdutos(r.content);
        renderPag(r.totalPages, 0, 'pagProdutos', carregarProdutos);
    } catch(e) { if(e.message!=='401') console.error(e); }
}

function renderProdutos(lista) {
    const isAdmin = userRole==='ROLE_ADMIN';
    const tb = document.getElementById('tbProdutos');
    if (!lista||lista.length===0) { tb.innerHTML='<tr><td colspan="8" class="empty-td">Nenhum produto encontrado.</td></tr>'; return; }
    tb.innerHTML = lista.map(p => {
        const acoes = isAdmin
            ? `<td class="acoes"><button class="btn btn-icon btn-warn" title="Editar" onclick="abrirEditarProduto(${p.id})">✏️</button><button class="btn btn-icon btn-danger" title="Excluir" onclick="excluirProduto(${p.id})">🗑️</button></td>`
            : '<td></td>';
        return `<tr>
        <td>#${String(p.id).padStart(3,'0')}</td>
        <td class="prod-info"><strong>${p.nome}</strong>${p.descricao ? `<small>${p.descricao}</small>` : ''}</td>
        <td>${p.marca||'—'}</td>
        <td>${p.categoria}</td>
        <td style="color:var(--purple-light);font-weight:700">R$ ${Number(p.preco).toLocaleString('pt-BR',{minimumFractionDigits:2})}</td>
        <td>${p.quantidade} un.</td>
        <td>${badgeProd(p.quantidade)}</td>
        ${acoes}
    </tr>`;
    }).join('');
}

function badgeProd(q) {
    if (q===0) return '<span class="badge badge-zero">Sem estoque</span>';
    if (q<=5)  return '<span class="badge badge-low">Estoque baixo</span>';
    return '<span class="badge badge-ok">Normal</span>';
}

async function carregarFornecedoresCache() {
    if (fornecedoresCache.length>0) return;
    try {
        const res = await req(`${API}/fornecedores`);
        fornecedoresCache = await res.json();
        ['pFornecedor','mpFornecedor'].forEach(id => {
            const sel = document.getElementById(id);
            if (!sel) return;
            sel.innerHTML = '<option value="">— Nenhum —</option>' +
                fornecedoresCache.map(f=>`<option value="${f.id}">${f.nome}</option>`).join('');
        });
    } catch(e) {}
}

async function salvarProduto() {
    const body = {
        nome: document.getElementById('pNome').value.trim(),
        marca: document.getElementById('pMarca').value.trim(),
        descricao: document.getElementById('pDesc').value.trim(),
        preco: parseFloat(document.getElementById('pPreco').value),
        quantidade: parseInt(document.getElementById('pQtd').value),
        categoria: document.getElementById('pCategoria').value.trim(),
        fornecedorId: document.getElementById('pFornecedor').value || null
    };
    if (!body.nome||!body.categoria||!body.preco||isNaN(body.quantidade)) { toast('Preencha os campos obrigatórios.','erro'); return; }
    try {
        const res = await req(`${API}/produtos`,{method:'POST',body:JSON.stringify(body)});
        if (!res.ok) { const e=await res.json(); toast(e.campos?Object.values(e.campos).join(', '):(e.erro||'Erro.'),'erro'); return; }
        toast('Produto cadastrado!'); limparProduto(); carregarProdutos(paginaProd); carregarDashboard();
    } catch(e) { if(e.message!=='401') toast('Erro de conexão.','erro'); }
}

async function abrirEditarProduto(id) {
    await carregarFornecedoresCache();
    try {
        const res = await req(`${API}/produtos/${id}`);
        const p = await res.json();
        document.getElementById('mpId').value = p.id;
        document.getElementById('mpNome').value = p.nome;
        document.getElementById('mpMarca').value = p.marca||'';
        document.getElementById('mpCat').value = p.categoria;
        document.getElementById('mpPreco').value = Number(p.preco).toFixed(2);
        document.getElementById('mpQtd').value = p.quantidade;
        document.getElementById('mpDesc').value = p.descricao||'';
        document.getElementById('modalProdTitulo').textContent = `Editando Produto #${p.id}`;
        abrirModal('modalProduto');
        setTimeout(() => {
            document.getElementById('mpFornecedor').value = p.fornecedor ? p.fornecedor.id : '';
        }, 50);
    } catch(e) { if(e.message!=='401') toast('Erro ao carregar produto.','erro'); }
}

async function salvarEdicaoProduto() {
    const id = document.getElementById('mpId').value;
    const body = {
        nome: document.getElementById('mpNome').value.trim(),
        marca: document.getElementById('mpMarca').value.trim(),
        descricao: document.getElementById('mpDesc').value.trim(),
        preco: parseFloat(document.getElementById('mpPreco').value),
        quantidade: parseInt(document.getElementById('mpQtd').value),
        categoria: document.getElementById('mpCat').value.trim(),
        fornecedorId: document.getElementById('mpFornecedor').value||null
    };
    try {
        const res = await req(`${API}/produtos/${id}`,{method:'PUT',body:JSON.stringify(body)});
        if (!res.ok) { const e=await res.json(); toast(e.campos?Object.values(e.campos).join(', '):(e.erro||'Erro.'),'erro'); return; }
        fecharModal('modalProduto'); toast('Produto atualizado!'); carregarProdutos(paginaProd); carregarDashboard();
    } catch(e) { if(e.message!=='401') toast('Erro de conexão.','erro'); }
}

async function excluirProduto(id) {
    confirmar('Excluir Produto','Tem certeza que deseja excluir este produto? Esta ação não pode ser desfeita.', async () => {
        try {
            await req(`${API}/produtos/${id}`,{method:'DELETE'});
            toast('Produto excluído.'); carregarProdutos(paginaProd); carregarDashboard();
        } catch(e) { if(e.message!=='401') toast('Erro ao excluir.','erro'); }
    });
}

function limparProduto() {
    ['pNome','pMarca','pDesc','pPreco','pQtd','pCategoria'].forEach(id=>document.getElementById(id).value='');
    document.getElementById('pFornecedor').value='';
}

// ============================================================
// SETUPS
// ============================================================
let setupsCache = [];

async function carregarSetups() {
    await carregarProdutosCacheCompleto();
    renderSetupCategorias();
    renderSetupProdutos();
    renderSetupCart();
    try {
        const res = await req(`${API}/setups`);
        setupsCache = await res.json();
        const isAdmin = userRole==='ROLE_ADMIN';
        const container = document.getElementById('listaSetups');
        if (!setupsCache.length) { container.innerHTML='<p style="color:var(--text3);text-align:center;padding:40px">Nenhum setup cadastrado.</p>'; return; }
        container.innerHTML = setupsCache.map(s => `
            <div class="setup-card">
                <div class="setup-titulo">${s.nome}</div>
                <div class="setup-cat">${s.categoria||'Setup Gamer'}</div>
                ${s.descricao?`<div class="setup-desc">${s.descricao}</div>`:''}
                <div class="setup-produtos">${(s.produtos||[]).map(p=>`<div class="setup-produto-item">${p.nome}${p.marca?' — '+p.marca:''}</div>`).join('')}</div>
                <div class="setup-preco">R$ ${Number(s.precoTotal).toLocaleString('pt-BR',{minimumFractionDigits:2})}</div>
                ${isAdmin?`<div class="setup-acoes"><button class="btn btn-danger btn-sm" onclick="excluirSetup(${s.id})">Excluir</button></div>`:''}
            </div>`).join('');
    } catch(e) { if(e.message!=='401') console.error(e); }
}

// ---- MONTAR SETUP (mesmo padrão visual do Monte seu PC de Vendas) ----
let categoriaAtivaSetup = CATEGORIAS_PC[0];
let carrinhoSetup = {};

function renderSetupCategorias() {
    const bar = document.getElementById('setupCatBar');
    if (!bar) return;
    bar.innerHTML = CATEGORIAS_PC.map(c => {
        const count = produtosCache.filter(p => p.categoria === c).length;
        const active = c === categoriaAtivaSetup ? 'active' : '';
        return `<button class="pc-cat-btn ${active}" onclick="selecionarCategoriaSetup('${c.replace(/'/g,"\\'")}')">${c} <span class="pc-cat-badge">${count}</span></button>`;
    }).join('');
}

function selecionarCategoriaSetup(cat) {
    categoriaAtivaSetup = cat;
    renderSetupCategorias();
    renderSetupProdutos();
}

function renderSetupProdutos() {
    const grid = document.getElementById('setupProdGrid');
    if (!grid) return;
    const termo = (document.getElementById('setupBusca')?.value || '').toLowerCase().trim();

    let lista = produtosCache.filter(p => p.categoria === categoriaAtivaSetup);
    if (termo) lista = lista.filter(p => p.nome.toLowerCase().includes(termo));

    if (!lista.length) { grid.innerHTML = '<p class="empty-txt">Nenhum produto encontrado nesta categoria.</p>'; return; }

    grid.innerHTML = lista.map(p => {
        const selecionado = !!carrinhoSetup[p.id];
        const acao = selecionado
            ? `<button class="btn btn-danger btn-sm pc-add-btn" onclick="alternarProdutoSetup(${p.id})">✓ Selecionado — Remover</button>`
            : `<button class="btn btn-purple btn-sm pc-add-btn" onclick="alternarProdutoSetup(${p.id})">+ Adicionar ao Setup</button>`;
        return `<div class="pc-prod-card">
            <div class="pc-prod-brand">${p.marca||p.categoria}</div>
            <div class="pc-prod-name">${p.nome}</div>
            <div class="pc-prod-price">R$ ${Number(p.preco).toLocaleString('pt-BR',{minimumFractionDigits:2})}</div>
            <div class="pc-prod-stock">Estoque: ${p.quantidade} un.</div>
            ${acao}
        </div>`;
    }).join('');
}

function alternarProdutoSetup(produtoId) {
    const p = produtosCache.find(x => x.id === produtoId);
    if (!p) return;
    if (carrinhoSetup[produtoId]) delete carrinhoSetup[produtoId];
    else carrinhoSetup[produtoId] = { nome: p.nome, preco: p.preco };
    renderSetupProdutos();
    renderSetupCart();
}

function renderSetupCart() {
    const div = document.getElementById('setupCartItems');
    if (!div) return;
    const ids = Object.keys(carrinhoSetup);
    if (!ids.length) {
        div.innerHTML = '<p class="pc-cart-empty">Nenhum produto selecionado</p>';
    } else {
        div.innerHTML = ids.map(id => {
            const item = carrinhoSetup[id];
            return `<div class="pc-cart-item">
                <div class="pc-cart-item-name">${item.nome}<div class="pc-cart-item-sub">R$ ${Number(item.preco).toLocaleString('pt-BR',{minimumFractionDigits:2})}</div></div>
                <button class="btn btn-icon btn-ghost" onclick="alternarProdutoSetup(${id})" title="Remover">✕</button>
            </div>`;
        }).join('');
    }
    const total = Object.values(carrinhoSetup).reduce((s,i)=>s+Number(i.preco), 0);
    document.getElementById('setupPrecoTotal').textContent = 'R$ ' + total.toLocaleString('pt-BR',{minimumFractionDigits:2});
}

async function salvarSetup() {
    const nome = document.getElementById('sNome').value.trim();
    const ids  = Object.keys(carrinhoSetup).map(id => parseInt(id));
    if (!nome) { toast('Informe o nome do setup.','erro'); return; }
    if (!ids.length) { toast('Selecione pelo menos um produto.','erro'); return; }
    const body = {nome, descricao:document.getElementById('sDesc').value.trim(), categoria:document.getElementById('sCat').value.trim(), produtoIds:ids};
    try {
        const res = await req(`${API}/setups`,{method:'POST',body:JSON.stringify(body)});
        if (!res.ok) { const e=await res.json(); toast(e.erro||'Erro.','erro'); return; }
        toast('Setup criado!');
        limparSetup();
        carregarSetups();
        carregarDashboard();
        toggleFormSetup();
    } catch(e) { if(e.message!=='401') toast('Erro de conexão.','erro'); }
}

async function excluirSetup(id) {
    confirmar('Excluir Setup','Tem certeza que deseja excluir este setup?', async () => {
        try {
            await req(`${API}/setups/${id}`,{method:'DELETE'});
            toast('Setup excluído.'); carregarSetups(); carregarDashboard();
        } catch(e) { if(e.message!=='401') toast('Erro ao excluir.','erro'); }
    });
}

function limparSetup() {
    ['sNome','sDesc','sCat','setupBusca'].forEach(id=>{
        const el = document.getElementById(id);
        if (el) el.value = '';
    });
    carrinhoSetup = {};
    categoriaAtivaSetup = CATEGORIAS_PC[0];
    renderSetupCategorias();
    renderSetupProdutos();
    renderSetupCart();
}

// ============================================================
// VENDAS — ORDERS STYLE
// ============================================================
async function carregarVendas() {
    await carregarClientesCache();
    await carregarProdutosCacheCompleto();
    await carregarSetupsCache();
    renderPcCategorias();
    renderPcProdutos();
    renderCarrinho();
    try {
        const res = await req(`${API}/vendas`);
        vendasCache = await res.json();
        atualizarTabsVendas();
        renderVendas(vendasCache);
    } catch(e) { if(e.message!=='401') console.error(e); }
}

// Carrega TODOS os produtos (sem paginação) para o Monte seu PC
async function carregarProdutosCacheCompleto() {
    try {
        const res = await req(`${API}/produtos?page=0&size=200&sort=nome`);
        const r = await res.json();
        produtosCache = r.content || [];
    } catch(e) {}
}

async function carregarSetupsCache() {
    try {
        const res = await req(`${API}/setups`);
        setupsCache = await res.json();
        const sel = document.getElementById('vSetup');
        if (sel) sel.innerHTML = '<option value="">— Selecione um setup —</option>' +
            setupsCache.map(s=>`<option value="${s.id}">${s.nome} (${(s.produtos||[]).length} itens) — R$ ${Number(s.precoTotal).toLocaleString('pt-BR',{minimumFractionDigits:2})}</option>`).join('');
    } catch(e) {}
}

// Adiciona todos os produtos de um setup ao carrinho de uma vez
function adicionarSetupNaVenda() {
    const setupId = parseInt(document.getElementById('vSetup').value);
    if (!setupId) { toast('Selecione um setup.','erro'); return; }
    const setup = setupsCache.find(s => s.id === setupId);
    if (!setup || !setup.produtos?.length) { toast('Setup sem produtos.','erro'); return; }

    setup.produtos.forEach(p => {
        const prod = produtosCache.find(x => x.id === p.id);
        if (!prod || prod.quantidade <= 0) return;
        const atual = carrinhoVenda[p.id]?.qtd || 0;
        if (atual < prod.quantidade) {
            carrinhoVenda[p.id] = { nome: prod.nome, preco: prod.preco, qtd: atual + 1 };
        }
    });

    renderPcProdutos();
    renderCarrinho();
    toast(`Itens do setup "${setup.nome}" adicionados!`);
    document.getElementById('vSetup').value = '';
}

// ---- MONTE SEU PC ----
let carrinhoVenda = {};

function renderPcCategorias() {
    const bar = document.getElementById('pcCatBar');
    if (!bar) return;
    bar.innerHTML = CATEGORIAS_PC.map(c => {
        const count = produtosCache.filter(p => p.categoria === c).length;
        const active = c === categoriaAtivaPc ? 'active' : '';
        return `<button class="pc-cat-btn ${active}" onclick="selecionarCategoriaPc('${c.replace(/'/g,"\\'")}')">${c} <span class="pc-cat-badge">${count}</span></button>`;
    }).join('');
}

function selecionarCategoriaPc(cat) {
    categoriaAtivaPc = cat;
    renderPcCategorias();
    renderPcProdutos();
}

function renderPcProdutos() {
    const grid = document.getElementById('pcProdGrid');
    if (!grid) return;
    const termo = (document.getElementById('pcBusca')?.value || '').toLowerCase().trim();

    let lista = produtosCache.filter(p => p.categoria === categoriaAtivaPc);
    if (termo) lista = lista.filter(p => p.nome.toLowerCase().includes(termo));

    if (!lista.length) { grid.innerHTML = '<p class="empty-txt">Nenhum produto encontrado nesta categoria.</p>'; return; }

    grid.innerHTML = lista.map(p => {
        const semEstoque = p.quantidade === 0;
        const qtdCarrinho = carrinhoVenda[p.id]?.qtd || 0;
        let acao;
        if (semEstoque) {
            acao = `<div class="pc-out-badge">Sem estoque</div>`;
        } else if (qtdCarrinho > 0) {
            acao = `<div class="pc-qty-row">
                <button class="btn btn-icon btn-ghost" onclick="alterarQtdCarrinho(${p.id}, -1)">−</button>
                <span>${qtdCarrinho}</span>
                <button class="btn btn-icon btn-ghost" onclick="alterarQtdCarrinho(${p.id}, 1)" ${qtdCarrinho>=p.quantidade?'disabled':''}>+</button>
            </div>`;
        } else {
            acao = `<button class="btn btn-purple btn-sm pc-add-btn" onclick="alterarQtdCarrinho(${p.id}, 1)">+ Adicionar</button>`;
        }
        return `<div class="pc-prod-card ${semEstoque?'out':''}">
            <div class="pc-prod-brand">${p.marca||p.categoria}</div>
            <div class="pc-prod-name">${p.nome}</div>
            <div class="pc-prod-price">R$ ${Number(p.preco).toLocaleString('pt-BR',{minimumFractionDigits:2})}</div>
            <div class="pc-prod-stock">${semEstoque?'Indisponível':'Estoque: '+p.quantidade+' un.'}</div>
            ${acao}
        </div>`;
    }).join('');
}

function alterarQtdCarrinho(produtoId, delta) {
    const p = produtosCache.find(x => x.id === produtoId);
    if (!p) return;
    const atual = carrinhoVenda[produtoId]?.qtd || 0;
    const nova = atual + delta;
    if (nova <= 0) delete carrinhoVenda[produtoId];
    else if (nova <= p.quantidade) carrinhoVenda[produtoId] = { nome: p.nome, preco: p.preco, qtd: nova };
    renderPcProdutos();
    renderCarrinho();
}

function renderCarrinho() {
    const div = document.getElementById('pcCartItems');
    if (!div) return;
    const ids = Object.keys(carrinhoVenda);
    if (!ids.length) {
        div.innerHTML = '<p class="pc-cart-empty">Nenhum item adicionado</p>';
    } else {
        div.innerHTML = ids.map(id => {
            const item = carrinhoVenda[id];
            const sub = item.qtd * item.preco;
            const prod = produtosCache.find(p => p.id == id);
            const maxQtd = prod ? prod.quantidade : 99;
            return `<div class="pc-cart-item">
                <div class="pc-cart-item-name">${item.nome}
                    <div class="pc-cart-item-sub">R$ ${Number(item.preco).toLocaleString('pt-BR',{minimumFractionDigits:2})} / un.</div>
                </div>
                <div class="pc-cart-item-actions">
                    <button class="btn btn-icon btn-ghost" onclick="alterarQtdCarrinho(${id}, -1)" title="Remover">−</button>
                    <span style="min-width:20px;text-align:center;font-weight:700">${item.qtd}</span>
                    <button class="btn btn-icon btn-ghost" onclick="alterarQtdCarrinho(${id}, 1)" title="Adicionar" ${item.qtd>=maxQtd?'disabled':''}>+</button>
                </div>
            </div>`;
        }).join('');
    }
    const total = Object.values(carrinhoVenda).reduce((s,i)=>s+i.qtd*i.preco, 0);
    document.getElementById('vendaTotal').textContent = 'R$ ' + total.toLocaleString('pt-BR',{minimumFractionDigits:2});
}

function atualizarTabsVendas() {
    const hoje = new Date(); hoje.setHours(0,0,0,0);
    const inicioMes = new Date(hoje.getFullYear(), hoje.getMonth(), 1);
    const countToday = vendasCache.filter(v => new Date(v.dataVenda) >= hoje).length;
    const countMonth = vendasCache.filter(v => new Date(v.dataVenda) >= inicioMes).length;
    document.getElementById('tabCountAll').textContent = vendasCache.length;
    document.getElementById('tabCountToday').textContent = countToday;
    document.getElementById('tabCountMonth').textContent = countMonth;
}

function filtrarVendas(tipo, btn) {
    document.querySelectorAll('.order-tab').forEach(t=>t.classList.remove('active'));
    btn.classList.add('active');
    let lista = vendasCache;
    if (tipo==='today') {
        const hoje = new Date(); hoje.setHours(0,0,0,0);
        lista = vendasCache.filter(v => new Date(v.dataVenda) >= hoje);
    } else if (tipo==='month') {
        const hoje = new Date();
        const inicioMes = new Date(hoje.getFullYear(), hoje.getMonth(), 1);
        lista = vendasCache.filter(v => new Date(v.dataVenda) >= inicioMes);
    }
    renderVendas(lista);
}

function renderVendas(lista) {
    const div = document.getElementById('listaVendas');
    const isAdmin = userRole === 'ROLE_ADMIN';
    if (!lista.length) { div.innerHTML='<p style="color:var(--text3);text-align:center;padding:40px">Nenhuma venda registrada.</p>'; return; }
    div.innerHTML = lista.sort((a,b)=>b.id-a.id).map(v => `
        <div class="order-card">
            <div class="order-header">
                <div class="order-id">Pedido #${String(v.id).padStart(4,'0')} <span class="badge badge-active">Concluída</span></div>
                <div style="display:flex;align-items:center;gap:12px">
                    <div class="order-total">R$ ${Number(v.valorTotal).toLocaleString('pt-BR',{minimumFractionDigits:2})}</div>
                    ${isAdmin ? `<button class="btn btn-danger btn-sm" onclick="excluirVenda(${v.id})">Excluir</button>` : ''}
                </div>
            </div>
            <div class="order-meta">
                <span>📅 ${new Date(v.dataVenda).toLocaleString('pt-BR')}</span>
                <span>👤 ${v.cliente?.nome||'—'}</span>
                <span>🧑‍💼 ${v.usuario?.nome||'—'}</span>
            </div>
            <div class="order-items">
                ${(v.itens||[]).map(i=>`<div class="order-item-chip"><strong>${i.quantidade}x</strong>${i.produto?.nome||'—'}</div>`).join('')}
            </div>
        </div>`).join('');
}

async function excluirVenda(id) {
    confirmar('Excluir Venda', 'Tem certeza? O estoque dos produtos será restaurado automaticamente.', async () => {
        try {
            await req(`${API}/vendas/${id}`, { method: 'DELETE' });
            toast('Venda excluída. Estoque restaurado.');
            vendasCache = vendasCache.filter(v => v.id !== id);
            atualizarTabsVendas();
            renderVendas(vendasCache);
            carregarDashboard();
        } catch(e) { if(e.message!=='401') toast('Erro ao excluir venda.','erro'); }
    });
}

async function carregarClientesCache() {
    try {
        const res = await req(`${API}/clientes`);
        clientesCache = await res.json();
    } catch(e) {}
}

function filtrarClienteVenda() {
    const termo = document.getElementById('vClienteBusca').value.toLowerCase().trim();
    const lista = document.getElementById('vClienteSugestoes');
    const resultados = termo
        ? clientesCache.filter(c => c.nome.toLowerCase().includes(termo))
        : clientesCache;

    if (!resultados.length) {
        lista.innerHTML = '<div class="autocomplete-empty">Nenhum cliente encontrado</div>';
    } else {
        lista.innerHTML = resultados.slice(0, 30).map(c => `
            <div class="autocomplete-item" onclick="selecionarClienteVenda(${c.id}, '${c.nome.replace(/'/g,"\\\\'")}')">
                ${c.nome}<small>${c.email || c.telefone || ''}</small>
            </div>`).join('');
    }
    lista.classList.add('aberta');
}

function selecionarClienteVenda(id, nome) {
    document.getElementById('vClienteId').value = id;
    document.getElementById('vClienteBusca').value = nome;
    document.getElementById('vClienteSugestoes').classList.remove('aberta');
}

// Fecha a lista de sugestões ao clicar fora dela
document.addEventListener('click', (e) => {
    const wrap = document.getElementById('vClienteSugestoes');
    const input = document.getElementById('vClienteBusca');
    if (wrap && input && !wrap.contains(e.target) && e.target !== input) {
        wrap.classList.remove('aberta');
    }
});

async function finalizarVenda() {
    const clienteId = document.getElementById('vClienteId').value;
    if (!clienteId) { toast('Selecione um cliente válido na lista.','erro'); return; }
    const itens = Object.entries(carrinhoVenda).map(([produtoId, item]) => ({
        produtoId: parseInt(produtoId), quantidade: item.qtd
    }));
    if (!itens.length) { toast('Adicione pelo menos um item ao carrinho.','erro'); return; }
    try {
        const res = await req(`${API}/vendas`,{method:'POST',body:JSON.stringify({clienteId:parseInt(clienteId),itens})});
        if (!res.ok) { const e=await res.json(); toast(e.erro||'Erro ao registrar venda.','erro'); return; }
        toast('Venda registrada com sucesso!');
        carrinhoVenda = {};
        document.getElementById('vClienteId').value = '';
        document.getElementById('vClienteBusca').value = '';
        document.getElementById('vSetup').value = '';
        await carregarProdutosCacheCompleto();
        renderPcCategorias();
        renderPcProdutos();
        renderCarrinho();
        toggleFormVenda();
        carregarVendas();
        carregarDashboard();
    } catch(e) { if(e.message!=='401') toast('Erro de conexão.','erro'); }
}

// ============================================================
// CLIENTES — USER MANAGEMENT STYLE
// ============================================================
async function carregarClientes() {
    try {
        const res = await req(`${API}/clientes`);
        clientesCache = await res.json();
        renderClientes(clientesCache);
    } catch(e) { if(e.message!=='401') console.error(e); }
}

function filtrarClientes() {
    const termo = document.getElementById('buscaClienteNome').value.toLowerCase();
    renderClientes(clientesCache.filter(c => c.nome.toLowerCase().includes(termo)));
}

function renderClientes(lista) {
    const tb = document.getElementById('tbClientes');
    if (!lista.length) { tb.innerHTML='<tr><td colspan="6" class="empty-td">Nenhum cliente.</td></tr>'; return; }
    tb.innerHTML = lista.map(c=>{
        const local = [c.cidade, c.estado].filter(Boolean).join(' / ');
        return `<tr>
        <td><div class="user-info"><div class="user-row-avatar">${c.nome.charAt(0).toUpperCase()}</div><div class="user-info-text"><strong>${c.nome}</strong><span>#${String(c.id).padStart(3,'0')}</span></div></div></td>
        <td>${c.email||'—'}</td><td>${c.telefone||'—'}</td>
        <td>${local||'—'}</td>
        <td>${new Date(c.dataCadastro).toLocaleDateString('pt-BR')}</td>
        <td class="acoes">
            <button class="btn btn-icon btn-warn" title="Editar" onclick="editarCliente(${c.id})">✏️</button>
            <button class="btn btn-icon btn-danger" title="Excluir" onclick="excluirCliente(${c.id})">🗑️</button>
        </td></tr>`;
    }).join('');
}

async function salvarCliente() {
    const id = document.getElementById('cId').value;
    const body = {
        nome:document.getElementById('cNome').value.trim(),
        email:document.getElementById('cEmail').value.trim(),
        telefone:document.getElementById('cTel').value.trim(),
        endereco:document.getElementById('cEndereco').value.trim(),
        cidade:document.getElementById('cCidade').value.trim(),
        estado:document.getElementById('cEstado').value.trim().toUpperCase(),
        cep:document.getElementById('cCep').value.trim()
    };
    if (!body.nome) { toast('Nome obrigatório.','erro'); return; }
    try {
        const res = await req(id?`${API}/clientes/${id}`:`${API}/clientes`,{method:id?'PUT':'POST',body:JSON.stringify(body)});
        if (!res.ok) { const e=await res.json(); toast(e.erro||'Erro.','erro'); return; }
        toast(id?'Cliente atualizado.':'Cliente cadastrado.'); limparCliente(); carregarClientes(); carregarDashboard();
        if (document.getElementById('formClienteCard').style.display!=='none') toggleFormCliente();
    } catch(e) { if(e.message!=='401') toast('Erro.','erro'); }
}

async function editarCliente(id) {
    try {
        const res = await req(`${API}/clientes/${id}`);
        const c = await res.json();
        document.getElementById('cId').value=c.id; document.getElementById('cNome').value=c.nome;
        document.getElementById('cEmail').value=c.email||''; document.getElementById('cTel').value=c.telefone||'';
        document.getElementById('cEndereco').value=c.endereco||''; document.getElementById('cCidade').value=c.cidade||'';
        document.getElementById('cEstado').value=c.estado||''; document.getElementById('cCep').value=c.cep||'';
        document.getElementById('formClienteTitulo').textContent=`Editando Cliente #${c.id}`;
        if (document.getElementById('formClienteCard').style.display==='none') toggleFormCliente();
        window.scrollTo({top:0,behavior:'smooth'});
    } catch(e) { if(e.message!=='401') toast('Erro.','erro'); }
}

async function excluirCliente(id) {
    confirmar('Excluir Cliente','Tem certeza que deseja excluir este cliente?', async () => {
        try { await req(`${API}/clientes/${id}`,{method:'DELETE'}); toast('Cliente excluído.'); carregarClientes(); carregarDashboard(); }
        catch(e) { if(e.message!=='401') toast('Erro.','erro'); }
    });
}

function limparCliente() {
    ['cId','cNome','cEmail','cTel','cEndereco','cCidade','cEstado','cCep'].forEach(id=>document.getElementById(id).value='');
    document.getElementById('formClienteTitulo').textContent='Novo Cliente';
}

// ============================================================
// FORNECEDORES
// ============================================================
let fornecedoresFullCache = [];

async function carregarFornecedores() {
    try {
        const res = await req(`${API}/fornecedores`);
        fornecedoresFullCache = await res.json();
        renderFornecedores(fornecedoresFullCache);
    } catch(e) { if(e.message!=='401') console.error(e); }
}

function filtrarFornecedores() {
    const termo = document.getElementById('buscaFornNome').value.toLowerCase();
    renderFornecedores(fornecedoresFullCache.filter(f => f.nome.toLowerCase().includes(termo)));
}

function renderFornecedores(lista) {
    const tb = document.getElementById('tbFornecedores');
    if (!lista.length) { tb.innerHTML='<tr><td colspan="6" class="empty-td">Nenhum fornecedor.</td></tr>'; return; }
    tb.innerHTML = lista.map(f=>{
        const ativo = f.ativo !== false;
        return `<tr>
        <td><div class="user-info"><div class="user-row-avatar">${f.nome.charAt(0).toUpperCase()}</div><div class="user-info-text"><strong>${f.nome}</strong><span>#${String(f.id).padStart(3,'0')}</span></div></div></td>
        <td>${f.cnpj||'—'}</td><td>${f.email||'—'}</td><td>${f.telefone||'—'}</td>
        <td>
            <span class="badge ${ativo ? 'badge-active' : 'badge-zero'}" style="cursor:pointer" onclick="alternarStatusFornecedor(${f.id})" title="Clique para alternar">${ativo ? 'Ativo' : 'Inativo'}</span>
        </td>
        <td class="acoes">
            <button class="btn btn-icon btn-warn" title="Editar" onclick="editarFornecedor(${f.id})">✏️</button>
            <button class="btn btn-icon btn-danger" title="Excluir" onclick="excluirFornecedor(${f.id})">🗑️</button>
        </td></tr>`;
    }).join('');
}

async function alternarStatusFornecedor(id) {
    try {
        await req(`${API}/fornecedores/${id}/status`, { method: 'PATCH' });
        toast('Status do fornecedor atualizado.');
        carregarFornecedores();
    } catch(e) { if(e.message!=='401') toast('Erro ao atualizar status.','erro'); }
}
async function salvarFornecedor() {
    const id = document.getElementById('fId').value;
    const body = {nome:document.getElementById('fNome').value.trim(),cnpj:document.getElementById('fCnpj').value.trim(),email:document.getElementById('fEmail').value.trim(),telefone:document.getElementById('fTel').value.trim()};
    if (!body.nome) { toast('Nome obrigatório.','erro'); return; }
    try {
        const res = await req(id?`${API}/fornecedores/${id}`:`${API}/fornecedores`,{method:id?'PUT':'POST',body:JSON.stringify(body)});
        if (!res.ok) { const e=await res.json(); toast(e.erro||'Erro.','erro'); return; }
        toast(id?'Fornecedor atualizado.':'Fornecedor cadastrado.'); limparFornecedor(); carregarFornecedores(); carregarDashboard(); fornecedoresCache=[];
        if (document.getElementById('formFornCard').style.display!=='none') toggleFormFornecedor();
    } catch(e) { if(e.message!=='401') toast('Erro.','erro'); }
}

async function editarFornecedor(id) {
    try {
        const res = await req(`${API}/fornecedores/${id}`);
        const f = await res.json();
        document.getElementById('fId').value=f.id; document.getElementById('fNome').value=f.nome;
        document.getElementById('fCnpj').value=f.cnpj||''; document.getElementById('fEmail').value=f.email||'';
        document.getElementById('fTel').value=f.telefone||'';
        document.getElementById('formFornTitulo').textContent=`Editando Fornecedor #${f.id}`;
        if (document.getElementById('formFornCard').style.display==='none') toggleFormFornecedor();
        window.scrollTo({top:0,behavior:'smooth'});
    } catch(e) { if(e.message!=='401') toast('Erro.','erro'); }
}

async function excluirFornecedor(id) {
    confirmar('Excluir Fornecedor','Tem certeza que deseja excluir este fornecedor?', async () => {
        try { await req(`${API}/fornecedores/${id}`,{method:'DELETE'}); toast('Fornecedor excluído.'); carregarFornecedores(); carregarDashboard(); fornecedoresCache=[]; }
        catch(e) { if(e.message!=='401') toast('Erro.','erro'); }
    });
}

function limparFornecedor() {
    ['fId','fNome','fCnpj','fEmail','fTel'].forEach(id=>document.getElementById(id).value='');
    document.getElementById('formFornTitulo').textContent='Novo Fornecedor';
}

// ============================================================
// USUÁRIOS — USER MANAGEMENT STYLE
// ============================================================
let usuariosFullCache = [];

async function carregarUsuarios() {
    try {
        const res = await req(`${API}/usuarios`);
        usuariosFullCache = await res.json();
        renderUsuarios(usuariosFullCache);
    } catch(e) { if(e.message!=='401') console.error(e); }
}

function filtrarUsuarios() {
    const termo = document.getElementById('buscaUsuNome').value.toLowerCase();
    renderUsuarios(usuariosFullCache.filter(u => u.nome.toLowerCase().includes(termo)));
}

function renderUsuarios(lista) {
    const tb = document.getElementById('tbUsuarios');
    if (!lista.length) { tb.innerHTML='<tr><td colspan="5" class="empty-td">Nenhum usuário.</td></tr>'; return; }
    tb.innerHTML = lista.map(u=>`<tr>
        <td><div class="user-info"><div class="user-row-avatar">${u.nome.charAt(0).toUpperCase()}</div><div class="user-info-text"><strong>${u.nome}</strong><span>#${String(u.id).padStart(3,'0')}</span></div></div></td>
        <td>${u.email}</td>
        <td><span class="badge ${u.role==='ADMIN'?'badge-admin':'badge-user'}">${u.role}</span></td>
        <td><span class="badge badge-active">Ativo</span></td>
        <td class="acoes">
            <button class="btn btn-icon btn-warn" title="Editar" onclick="editarUsuario(${u.id})">✏️</button>
            <button class="btn btn-icon btn-danger" title="Excluir" onclick="excluirUsuario(${u.id})">🗑️</button>
        </td></tr>`).join('');
}

async function salvarUsuario() {
    const id = document.getElementById('uId').value;
    const senha = document.getElementById('uSenha').value;
    const body = {nome:document.getElementById('uNome').value.trim(),email:document.getElementById('uEmail').value.trim(),senha,role:document.getElementById('uRole').value};
    if (!body.nome||!body.email||(!id&&!senha)) { toast('Preencha os campos obrigatórios.','erro'); return; }
    try {
        const res = await req(id?`${API}/usuarios/${id}`:`${API}/usuarios`,{method:id?'PUT':'POST',body:JSON.stringify(body)});
        if (!res.ok) { const e=await res.json(); toast(e.erro||'Erro.','erro'); return; }
        toast(id?'Usuário atualizado.':'Usuário cadastrado.'); limparUsuario(); carregarUsuarios();
        if (document.getElementById('formUsuCard').style.display!=='none') toggleFormUsuario();
    } catch(e) { if(e.message!=='401') toast('Erro.','erro'); }
}

async function editarUsuario(id) {
    try {
        const res = await req(`${API}/usuarios/${id}`);
        const u = await res.json();
        document.getElementById('uId').value=u.id; document.getElementById('uNome').value=u.nome;
        document.getElementById('uEmail').value=u.email; document.getElementById('uRole').value=u.role;
        document.getElementById('formUsuTitulo').textContent=`Editando Usuário #${u.id}`;
        if (document.getElementById('formUsuCard').style.display==='none') toggleFormUsuario();
        window.scrollTo({top:0,behavior:'smooth'});
    } catch(e) { if(e.message!=='401') toast('Erro.','erro'); }
}

async function excluirUsuario(id) {
    confirmar('Excluir Usuário','Tem certeza que deseja excluir este usuário?', async () => {
        try { await req(`${API}/usuarios/${id}`,{method:'DELETE'}); toast('Usuário excluído.'); carregarUsuarios(); }
        catch(e) { if(e.message!=='401') toast('Erro.','erro'); }
    });
}

function limparUsuario() {
    ['uId','uNome','uEmail','uSenha'].forEach(id=>document.getElementById(id).value='');
    document.getElementById('uRole').value='USER';
    document.getElementById('formUsuTitulo').textContent='Novo Usuário';
}

// ============================================================
// PAGINAÇÃO
// ============================================================
function renderPag(total, atual, elemId, cb) {
    const div = document.getElementById(elemId);
    if (!div||total<=1) { if(div) div.innerHTML=''; return; }
    div.innerHTML = `
        <button ${atual===0?'disabled':''} onclick="${cb.name}(${atual-1})">← Anterior</button>
        <span>Página ${atual+1} de ${total}</span>
        <button ${atual===total-1?'disabled':''} onclick="${cb.name}(${atual+1})">Próxima →</button>`;
}
