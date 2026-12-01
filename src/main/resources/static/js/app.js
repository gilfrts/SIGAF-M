const $ = (selector) => document.querySelector(selector);
const content = $('#page-content');
const notice = $('#notice');
const isAdmin = $('meta[name="_admin"]')?.content === 'true';

const modules = {
    veiculos: {
        title: 'Veículos', desc: 'Cadastro e disponibilidade da frota municipal.', url: '/api/veiculos',
        cols: [['id', 'ID'], ['placa', 'Placa'], ['modelo', 'Modelo'], ['marca', 'Marca'], ['anoFabricacao', 'Ano'], ['quilometragemAtual', 'Quilometragem'], ['disponivel', 'Disponível']],
        fields: [['tipo', 'Tipo', 'select', ['CARRO_PASSEIO', 'AMBULANCIA', 'CAMINHAO']], ['placa', 'Placa', 'text'], ['modelo', 'Modelo', 'text'], ['marca', 'Marca', 'text'], ['anoFabricacao', 'Ano de fabricação', 'number'], ['quilometragemAtual', 'Quilometragem atual', 'number'], ['capacidadePassageiros', 'Capacidade de passageiros (carro)', 'number'], ['volumePortaMalas', 'Volume do porta-malas (carro)', 'number'], ['possuiUTIMovel', 'Possui UTI móvel (ambulância)', 'select', ['false', 'true']], ['registroSanitario', 'Registro sanitário (ambulância)', 'text'], ['capacidadeCargaToneladas', 'Capacidade de carga (caminhão)', 'number'], ['quantidadeEixos', 'Quantidade de eixos (caminhão)', 'number']]
    },
    motoristas: {
        title: 'Motoristas', desc: 'Condutores, habilitação e disponibilidade.', url: '/api/motoristas',
        cols: [['id', 'ID'], ['nome', 'Nome'], ['cpf', 'CPF'], ['numeroCNH', 'Nº CNH'], ['categoriaCNH', 'Categoria'], ['dataValidadeCNH', 'Validade CNH'], ['ocupado', 'Ocupado']],
        fields: [['cpf', 'CPF', 'text'], ['nome', 'Nome completo', 'text'], ['numeroCNH', 'Número da CNH', 'text'], ['categoriaCNH', 'Categoria CNH', 'select', ['A', 'B', 'C', 'D', 'E', 'AB', 'AC', 'AD', 'AE', 'BC', 'BD', 'BE', 'CD', 'CE', 'DE']], ['dataValidadeCNH', 'Validade da CNH', 'date']]
    },
    secretarias: {
        title: 'Secretarias', desc: 'Órgãos municipais e centros de custo.', url: '/api/secretarias',
        cols: [['id', 'ID'], ['nome', 'Nome'], ['sigla', 'Sigla'], ['centroCusto', 'Centro de custo']],
        fields: [['nome', 'Nome da secretaria', 'text'], ['sigla', 'Sigla', 'text'], ['centroCusto', 'Centro de custo', 'text']]
    },
    solicitacoes: {
        title: 'Solicitações de viagem', desc: 'Solicitações, aprovação, alocação e execução das viagens.', url: '/api/solicitacoes',
        cols: [['id', 'ID'], ['destino', 'Destino'], ['finalidade', 'Finalidade'], ['dataHoraPrevistaSaida', 'Saída prevista'], ['dataHoraPrevistaRetorno', 'Retorno previsto'], ['quantidadePassageiros', 'Passageiros'], ['status', 'Status']],
        fields: [['secretariaId', 'Secretaria', 'select', 'secretarias'], ['dataHoraPrevistaSaida', 'Saída prevista', 'datetime-local'], ['dataHoraPrevistaRetorno', 'Retorno previsto', 'datetime-local'], ['destino', 'Destino', 'text'], ['finalidade', 'Finalidade', 'text'], ['quantidadePassageiros', 'Quantidade de passageiros', 'number']]
    },
    ordens: {
        title: 'Ordens de serviço', desc: 'Abertura, acompanhamento e encerramento de manutenções.', url: '/api/ordens-servico',
        cols: [['id', 'ID'], ['descricaoProblema', 'Problema'], ['mecanicoResponsavel', 'Responsável'], ['estado', 'Estado'], ['valorMaoDeObra', 'Mão de obra'], ['dataAbertura', 'Abertura']],
        fields: [['veiculoId', 'Veículo', 'select', 'veiculos'], ['mecanicoResponsavel', 'Responsável técnico', 'text'], ['descricaoProblema', 'Descrição do problema', 'text'], ['valorMaoDeObra', 'Valor da mão de obra', 'number']]
    },
    pecas: {
        title: 'Estoque de peças', desc: 'Catálogo de peças e movimentações de estoque.', url: '/api/pecas',
        cols: [['id', 'ID'], ['codigo', 'Código'], ['descricao', 'Descrição'], ['valorUnitario', 'Preço unitário'], ['quantidadeEstoque', 'Estoque']],
        fields: [['codigo', 'Código', 'text'], ['descricao', 'Descrição', 'text'], ['valorUnitario', 'Preço unitário', 'number'], ['quantidadeEstoque', 'Estoque inicial', 'number']]
    },
    abastecimentos: {
        title: 'Abastecimentos', desc: 'Histórico de abastecimento e consumo médio por veículo.', url: '/api/abastecimentos',
        cols: [['id', 'ID'], ['nomePosto', 'Posto'], ['dataHora', 'Data'], ['quantidadeLitros', 'Litros'], ['valorTotal', 'Valor total'], ['quilometragem', 'Quilometragem']],
        fields: [['veiculoId', 'Veículo', 'select', 'veiculos'], ['motoristaId', 'Motorista', 'select', 'motoristas'], ['nomePosto', 'Posto', 'text'], ['dataHora', 'Data e hora', 'datetime-local'], ['quantidadeLitros', 'Litros', 'number'], ['valorTotal', 'Valor total', 'number'], ['quilometragem', 'Quilometragem', 'number']]
    },
    usuarios: {
        title: 'Usuários', desc: 'Contas de acesso e perfis do sistema (somente ADMIN).', url: '/api/usuarios',
        cols: [['id', 'ID'], ['nomeUsuario', 'Usuário'], ['perfil', 'Perfil'], ['ativo', 'Ativo']],
        fields: [['nomeUsuario', 'Nome de usuário', 'text'], ['senha', 'Senha (mínimo 8 caracteres)', 'password'], ['perfil', 'Perfil', 'select', ['ADMIN', 'OPERADOR']], ['ativo', 'Ativo', 'select', ['true', 'false']]]
    }
};

let current = 'inicio';
let cache = {};

function msg(text, type = 'success') {
    notice.textContent = text;
    notice.className = `notice ${type}`;
    window.scrollTo({ top: 0, behavior: 'smooth' });
    setTimeout(() => notice.classList.add('hidden'), 5500);
}

function esc(value) {
    return String(value ?? '—').replace(/[&<>"']/g, char => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[char]);
}

function csrf() {
    const token = $('meta[name="_csrf"]')?.content;
    const header = $('meta[name="_csrf_header"]')?.content;
    return token && header ? { [header]: token } : {};
}

async function api(url, options = {}) {
    const method = (options.method || 'GET').toUpperCase();
    const headers = { Accept: 'application/json', ...(options.headers || {}) };
    if (options.body) headers['Content-Type'] = 'application/json';
    if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) Object.assign(headers, csrf());

    const response = await fetch(url, { ...options, headers, credentials: 'same-origin' });
    if (response.status === 204) return null;

    const raw = await response.text();
    let data;
    try { data = raw ? JSON.parse(raw) : null; } catch { data = raw; }

    if (response.redirected && response.url.includes('/login')) {
        window.location.href = '/login';
        throw new Error('Sua sessão expirou. Entre novamente no sistema.');
    }
    if (!response.ok) {
        const message = data?.erro || data?.message || data?.error || `Falha HTTP ${response.status}`;
        throw new Error(message);
    }
    if (typeof data === 'string' && data.trim().startsWith('<!DOCTYPE')) {
        window.location.href = '/login';
        throw new Error('Sua sessão expirou. Entre novamente no sistema.');
    }
    return data;
}

function date(value) {
    if (!value) return '—';
    return String(value).replace('T', ' ').slice(0, 16);
}

function cell(value, key) {
    if (typeof value === 'boolean') return `<span class="pill ${value ? 'ok' : 'bad'}">${value ? 'Sim' : 'Não'}</span>`;
    if (key.toLowerCase().includes('data')) return esc(date(value));
    if (key === 'status' || key === 'estado') {
        const good = String(value).includes('CONCLUIDA') || value === 'APROVADA';
        const bad = String(value).includes('CANCEL') || value === 'REJEITADA';
        return `<span class="pill ${good ? 'ok' : bad ? 'bad' : 'warn'}">${esc(value)}</span>`;
    }
    if (typeof value === 'object' && value !== null) return esc(value.nome || value.placa || value.id || JSON.stringify(value));
    return esc(value);
}

function canCreate(key) {
    return !['veiculos', 'motoristas', 'secretarias', 'pecas', 'usuarios'].includes(key) || isAdmin;
}

async function go(page) {
    current = page;
    document.querySelectorAll('.nav-item').forEach(button => button.classList.toggle('active', button.dataset.page === page));
    $('#sidebar').classList.remove('open');
    if (page === 'inicio') return dashboard();
    return listPage(page);
}

async function dashboard() {
    $('#page-title').textContent = 'Painel geral';
    content.innerHTML = `
        <div class="welcome"><div><h2>Bem-vindo ao SIGAF-M</h2><p>Acompanhe os principais indicadores da frota e acesse os módulos do sistema.</p></div><span class="welcome-tag">● SISTEMA ATIVO</span></div>
        <div class="stats" id="stats"><div class="stat"><div class="stat-top">Veículos cadastrados</div><strong>—</strong><small>Carregando dados</small></div><div class="stat"><div class="stat-top">Motoristas</div><strong>—</strong><small>Carregando dados</small></div><div class="stat"><div class="stat-top">Solicitações</div><strong>—</strong><small>Carregando dados</small></div><div class="stat"><div class="stat-top">Ordens de serviço</div><strong>—</strong><small>Carregando dados</small></div></div>
        <div class="panel"><div class="panel-head"><div><h3>Acesso rápido</h3><p>Selecione um módulo para começar.</p></div></div><div class="quick-grid"><button class="quick" data-go="veiculos">▰<b>Gestão de veículos</b><small>Consultar a frota</small></button><button class="quick" data-go="solicitacoes">⇄<b>Viagens</b><small>Solicitações e alocações</small></button><button class="quick" data-go="ordens">⚙<b>Manutenção</b><small>Ordens de serviço</small></button><button class="quick" data-go="pecas">◈<b>Estoque</b><small>Peças e entradas</small></button></div></div>
        <div class="panel"><div class="panel-head"><div><h3>Fluxo de trabalho</h3><p>Etapas principais da operação municipal.</p></div></div><div class="quick-grid"><div class="quick">01 <b>Solicitar viagem</b><small>Registrar destino, período e passageiros.</small></div><div class="quick">02 <b>Aprovar e alocar</b><small>Validar motorista e veículo.</small></div><div class="quick">03 <b>Executar viagem</b><small>Registrar saída e quilometragem final.</small></div><div class="quick">04 <b>Manter a frota</b><small>Controlar manutenção, peças e combustível.</small></div></div></div>`;

    const keys = ['veiculos', 'motoristas', 'solicitacoes', 'ordens'];
    const values = await Promise.all(keys.map(key => api(modules[key].url).catch(() => [])));
    $('#stats').innerHTML = values.map((rows, index) => `<div class="stat"><div class="stat-top">${['Veículos cadastrados', 'Motoristas', 'Solicitações', 'Ordens de serviço'][index]}</div><strong>${rows.length}</strong><small>${['Registros da frota', 'Condutores cadastrados', 'Pedidos registrados', 'Manutenções registradas'][index]}</small></div>`).join('');
    content.querySelectorAll('[data-go]').forEach(button => button.onclick = () => go(button.dataset.go));
}

async function listPage(key) {
    const module = modules[key];
    if (!module) return;
    $('#page-title').textContent = module.title;
    content.innerHTML = `<div class="toolbar"><div><h2>${module.title}</h2><p>${module.desc}</p></div>${canCreate(key) ? '<button class="btn" id="add">＋ Novo registro</button>' : ''}</div><div class="panel"><div class="panel-head"><div><h3>Registros cadastrados</h3><p id="count">Consultando dados...</p></div><button class="btn secondary small" id="refresh">↻ Atualizar</button></div><div class="table-wrap" id="table"></div></div><div class="hint">Os dados são carregados diretamente da API do SIGAF-M. As permissões são validadas pelo servidor.</div>`;
    if ($('#add')) $('#add').onclick = () => openForm(key);
    $('#refresh').onclick = () => listPage(key);
    await renderTable(key);
}

function actionButtons(key, row) {
    const id = row.id;
    const button = (action, label, extraClass = 'secondary') => `<button class="btn ${extraClass} small" data-act="${action}" data-id="${id}">${label}</button>`;
    if (key === 'solicitacoes') {
        const status = row.status;
        let html = '';
        if (status === 'PENDENTE') {
            if (isAdmin) html += button('aprovar', 'Aprovar', '');
            if (isAdmin) html += button('rejeitar', 'Rejeitar', 'danger');
            html += button('cancelar', 'Cancelar');
        }
        if (status === 'APROVADA') html += button('alocar', 'Alocar') + button('iniciar', 'Iniciar') + button('cancelar', 'Cancelar');
        if (status === 'EM_ANDAMENTO') html += button('finalizar', 'Finalizar', '');
        return html;
    }
    if (key === 'ordens') return button('diagnostico', 'Diagnóstico') + button('aguardar-pecas', 'Aguardar peças') + button('execucao', 'Executar') + button('pecas', '＋ Peça') + button('custo-total', 'Custo') + button('concluir', 'Concluir', '') + button('cancelar', 'Cancelar', 'danger');
    if (key === 'pecas') return isAdmin ? button('entrada', '＋ Entrada') : '';
    if (key === 'abastecimentos') return button('consumo-medio', 'Consumo') + button('preco-por-litro', 'Preço/litro');
    if (key === 'usuarios') return button('desativar', 'Desativar', 'danger');
    if (['veiculos', 'motoristas', 'secretarias'].includes(key) && isAdmin) {
        const extras = key === 'veiculos' ? button('custo-preventivo', 'Custo preventivo') : '';
        return button('editar', 'Editar') + button('excluir', 'Excluir', 'danger') + extras;
    }
    return '';
}

async function renderTable(key) {
    const module = modules[key];
    const element = $('#table');
    try {
        const rows = await api(module.url);
        cache[key] = rows;
        $('#count').textContent = `${rows.length} registro(s)`;
        if (!rows.length) {
            element.innerHTML = '<div class="empty">Nenhum registro encontrado.</div>';
            return;
        }
        element.innerHTML = `<table><thead><tr>${module.cols.map(column => `<th>${column[1]}</th>`).join('')}<th>Ações</th></tr></thead><tbody>${rows.map(row => `<tr>${module.cols.map(column => `<td>${cell(row[column[0]], column[0])}</td>`).join('')}<td><div class="actions">${actionButtons(key, row)}</div></td></tr>`).join('')}</tbody></table>`;
        element.querySelectorAll('[data-act]').forEach(button => button.onclick = () => action(key, button.dataset.act, Number(button.dataset.id)));
    } catch (error) {
        element.innerHTML = `<div class="empty">Não foi possível carregar: ${esc(error.message)}</div>`;
        msg(error.message, 'error');
    }
}

async function action(key, actionName, id) {
    const baseUrl = modules[key].url;
    const row = (cache[key] || []).find(item => item.id === id);
    try {
        if (actionName === 'editar') {
            openForm(key, row);
            return;
        }
        if (actionName === 'excluir' || actionName === 'desativar') {
            const confirmation = actionName === 'desativar' ? 'Desativar este usuário?' : 'Excluir este registro? Esta ação pode ser impedida se houver histórico relacionado.';
            if (!confirm(confirmation)) return;
            await api(`${baseUrl}/${id}`, { method: 'DELETE' });
            msg(actionName === 'desativar' ? 'Usuário desativado.' : 'Registro excluído.');
            await renderTable(key);
            return;
        }
        if (actionName === 'consumo-medio') {
            const result = await api(`${baseUrl}/${id}/consumo-medio`);
            msg(`Consumo médio: ${result.kmPorLitro} km/l`);
            return;
        }
        if (actionName === 'preco-por-litro') {
            const result = await api(`${baseUrl}/${id}/preco-por-litro`);
            msg(`Preço por litro: R$ ${result.precoPorLitro}`);
            return;
        }
        if (actionName === 'custo-preventivo') {
            const result = await api(`${baseUrl}/${id}/custo-manutencao-preventiva`);
            msg(`Custo estimado da manutenção preventiva: R$ ${result.custo}`);
            return;
        }
        if (actionName === 'custo-total') {
            const result = await api(`${baseUrl}/${id}/custo-total`);
            msg(`Custo total da ordem de serviço: R$ ${result.custoTotal}`);
            return;
        }

        let url = `${baseUrl}/${id}/${actionName}`;
        let body = null;
        if (actionName === 'alocar') {
            const vehicleId = prompt('ID do veículo:');
            if (!vehicleId) return;
            const driverId = prompt('ID do motorista:');
            if (!driverId) return;
            body = { veiculoId: Number(vehicleId), motoristaId: Number(driverId) };
        } else if (actionName === 'finalizar') {
            const mileage = prompt('Quilometragem de retorno:');
            if (mileage === null) return;
            body = { quilometragemRetorno: Number(mileage), observacoesDanos: prompt('Observações (opcional):') || '' };
        } else if (actionName === 'pecas') {
            const partId = prompt('ID da peça:');
            if (!partId) return;
            const quantity = prompt('Quantidade:');
            if (!quantity) return;
            body = { pecaId: Number(partId), quantidade: Number(quantity) };
            url = `${baseUrl}/${id}/pecas`;
        } else if (actionName === 'entrada') {
            const quantity = prompt('Quantidade a adicionar ao estoque:');
            if (!quantity) return;
            body = { quantidade: Number(quantity) };
            url = `${baseUrl}/${id}/entrada-estoque`;
        } else if (!confirm(`Confirmar ação "${actionName}"?`)) {
            return;
        }

        await api(url, { method: 'POST', ...(body ? { body: JSON.stringify(body) } : {}) });
        msg('Operação realizada com sucesso.');
        await renderTable(key);
    } catch (error) {
        msg(error.message, 'error');
    }
}

function fieldHtml(field, existing = {}) {
    const [name, label, type, extra] = field;
    const value = existing[name] ?? '';
    if (type === 'select' && Array.isArray(extra)) {
        let options;
        if (name === 'tipo') {
            const labels = { CARRO_PASSEIO: 'Carro de passeio', AMBULANCIA: 'Ambulância', CAMINHAO: 'Caminhão' };
            options = extra.map(option => `<option value="${option}" ${String(value) === option ? 'selected' : ''}>${labels[option]}</option>`).join('');
        } else if (name === 'possuiUTIMovel') {
            options = `<option value="false" ${String(value) === 'false' ? 'selected' : ''}>Não</option><option value="true" ${String(value) === 'true' ? 'selected' : ''}>Sim</option>`;
        } else if (name === 'ativo') {
            options = `<option value="true" ${String(value) === 'true' ? 'selected' : ''}>Sim</option><option value="false" ${String(value) === 'false' ? 'selected' : ''}>Não</option>`;
        } else {
            options = extra.map(option => `<option value="${option}" ${String(value) === option ? 'selected' : ''}>${option}</option>`).join('');
        }
        return `<div class="field"><label>${label}</label><select name="${name}" required>${options}</select></div>`;
    }
    if (type === 'select') {
        return `<div class="field"><label>${label}</label><select name="${name}" data-source="${extra}" data-selected="${value?.id ?? value ?? ''}" required><option value="">Carregando opções...</option></select></div>`;
    }
    return `<div class="field"><label>${label}</label><input name="${name}" type="${type}" value="${esc(value)}" ${['number', 'date', 'datetime-local'].includes(type) ? 'required' : ''} ${type === 'number' ? 'step="any"' : ''}></div>`;
}

async function openForm(key, existing = null) {
    const module = modules[key];
    if (!module || (existing && !isAdmin) || (!existing && !canCreate(key))) return;
    const isEditing = Boolean(existing);
    const record = { ...(existing || {}) };
    if (key === 'veiculos' && !record.tipo) {
        if ('capacidadePassageiros' in record) record.tipo = 'CARRO_PASSEIO';
        else if ('possuiUTIMovel' in record) record.tipo = 'AMBULANCIA';
        else if ('capacidadeCargaToneladas' in record) record.tipo = 'CAMINHAO';
    }

    const modal = document.createElement('div');
    modal.className = 'modal open';
    modal.innerHTML = `<div class="modal-box"><div class="modal-head"><h3>${isEditing ? 'Editar registro' : 'Novo registro'} · ${module.title}</h3><button class="close" type="button">✕</button></div><form id="record-form"><div class="form-grid">${module.fields.map(field => fieldHtml(field, record)).join('')}</div><div class="hint">Preencha os campos. O servidor fará as validações das regras de negócio e preservará os dados operacionais.</div><div class="modal-actions"><button type="button" class="btn secondary cancel">Cancelar</button><button class="btn" type="submit">${isEditing ? 'Salvar alterações' : 'Salvar registro'}</button></div></form></div>`;
    document.body.append(modal);
    const close = () => modal.remove();
    modal.querySelector('.close').onclick = close;
    modal.querySelector('.cancel').onclick = close;

    for (const select of modal.querySelectorAll('[data-source]')) {
        const source = select.dataset.source;
        try {
            const rows = await api(modules[source].url);
            select.innerHTML = '<option value="">Selecione...</option>' + rows.map(item => {
                const label = item.placa ? `${item.placa} · ${item.modelo}` : item.nome || item.descricao || item.id;
                return `<option value="${item.id}" ${String(item.id) === select.dataset.selected ? 'selected' : ''}>${esc(label)}</option>`;
            }).join('');
        } catch {
            select.innerHTML = '<option value="">Não foi possível carregar</option>';
        }
    }

    if (key === 'veiculos') {
        const groups = {
            CARRO_PASSEIO: ['capacidadePassageiros', 'volumePortaMalas'],
            AMBULANCIA: ['possuiUTIMovel', 'registroSanitario'],
            CAMINHAO: ['capacidadeCargaToneladas', 'quantidadeEixos']
        };
        const typeSelect = modal.querySelector('[name="tipo"]');
        const allFields = Object.values(groups).flat();
        const updateVehicleFields = () => {
            allFields.forEach(name => {
                const input = modal.querySelector(`[name="${name}"]`);
                const visible = groups[typeSelect.value].includes(name);
                input.closest('.field').style.display = visible ? '' : 'none';
                input.disabled = !visible;
                input.required = visible;
            });
        };
        typeSelect.addEventListener('change', updateVehicleFields);
        updateVehicleFields();
        if (isEditing) {
            const originalType = document.createElement('input');
            originalType.type = 'hidden';
            originalType.name = 'tipo';
            originalType.value = typeSelect.value;
            modal.querySelector('#record-form').append(originalType);
            typeSelect.disabled = true; // não migrar registros entre tabelas de herança.
        }
    }

    modal.querySelector('#record-form').onsubmit = async event => {
        event.preventDefault();
        const formData = new FormData(event.currentTarget);
        const payload = {};
        for (const [name, value] of formData.entries()) {
            const field = module.fields.find(item => item[0] === name);
            const type = field?.[2];
            payload[name] = type === 'number' ? Number(value) : value;
        }
        if (key === 'veiculos' && payload.possuiUTIMovel !== undefined) payload.possuiUTIMovel = payload.possuiUTIMovel === 'true';
        if (key === 'usuarios' && payload.ativo !== undefined) payload.ativo = payload.ativo === 'true';
        try {
            const url = isEditing ? `${module.url}/${existing.id}` : module.url;
            await api(url, { method: isEditing ? 'PUT' : 'POST', body: JSON.stringify(payload) });
            close();
            msg(isEditing ? 'Registro atualizado com sucesso.' : 'Registro cadastrado com sucesso.');
            await renderTable(key);
        } catch (error) {
            msg(error.message, 'error');
        }
    };
}

// Identificação visual da sessão e controles exclusivos de administração.
const currentUser = $('meta[name="_user"]')?.content || 'Usuário';
if ($('#logged-user')) $('#logged-user').textContent = currentUser;
if ($('#logged-role')) $('#logged-role').textContent = isAdmin ? 'ADMIN' : 'OPERADOR';
if ($('#avatar')) $('#avatar').textContent = currentUser.charAt(0).toUpperCase();
document.querySelectorAll('.admin-only').forEach(element => {
    element.style.display = isAdmin ? '' : 'none';
});

document.querySelectorAll('.nav-item').forEach(button => button.onclick = () => go(button.dataset.page));
$('#mobile-menu').onclick = () => $('#sidebar').classList.toggle('open');
$('#today').textContent = new Intl.DateTimeFormat('pt-BR', { dateStyle: 'medium' }).format(new Date());
go('inicio');
