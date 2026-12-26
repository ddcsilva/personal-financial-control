const {test, before, after, afterEach} = require('node:test');
const assert = require('node:assert/strict');
const {execFileSync} = require('node:child_process');
const {readFileSync} = require('node:fs');
const {chromium} = require('playwright');
const {url, iniciar, parar, reiniciar, sql, emails, mensagem} = require('./ambiente.cjs');

process.env.TZ = 'America/Sao_Paulo';
let navegador;
const erros = [];
before(async () => {
    await iniciar();
    navegador = await chromium.launch(process.env.PFC_CHROME ? {channel:'chrome'} : {});
});
afterEach(async () => {
    for (const c of navegador.contexts()) await c.close();
    assert.deepEqual(erros.splice(0), []);
});
after(async () => {
    await navegador?.close();
    parar();
});

async function pagina(contexto) {
    const p = await (contexto || await navegador.newContext({
        locale:'pt-BR', timezoneId:process.env.TZ, viewport:{width:1440, height:960}
    })).newPage();
    p.setDefaultTimeout(6000);
    p.on('pageerror', e => erros.push(e.message));
    p.on('response', r => {
        if (r.status() >= 500) erros.push(r.status() + ' ' + r.url());
    });
    return p;
}

const texto = (p, nome) => p.getByText(nome, {exact:true});
const campo = (p, id) => p.locator('[id="' + id + '"]');
const linha = (p, nome) => p.locator('tr').filter({has: texto(p, nome)}).last();
const icone = (p, nome, acao) => linha(p, nome).locator('img[src*="/' + acao + '"]');
const corpo = p => p.locator('body').innerText();
const abrir = (p, tela) => p.goto(url + 'restrito/' + tela + '.jsf');

async function preencher(p, form, valores) {
    for (const [id, valor] of Object.entries(valores)) await campo(p, form + ':' + id).fill(valor);
}

async function enviar(p, alvo) {
    const loc = typeof alvo === 'string' ? texto(p, alvo) : alvo;
    await Promise.all([p.waitForEvent('framenavigated', f => f === p.mainFrame()), loc.click()]);
    await p.waitForLoadState();
}

async function ajax(p, loc) {
    const [r] = await Promise.all([
        p.waitForResponse(r => r.request().method() === 'POST'), loc.click()
    ]);
    assert.equal(r.status(), 200);
    const xml = await r.text();
    assert.doesNotMatch(xml, /<error>|<exception>/);
    await p.waitForFunction(() => jQuery.active === 0);
}

async function selecionar(p, seletor, nome) {
    const valor = await p.locator(seletor + ' option').evaluateAll(
        (opcoes, label) => opcoes.find(o => o.text.trim() === label)?.value, nome);
    assert.ok(valor, 'Opção ausente em ' + seletor + ' - ' + nome);
    await p.locator(seletor).selectOption(valor);
}

async function preencherCadastro(p, usuario, dados = {}) {
    await p.goto(url + 'publico/login.jsf');
    await enviar(p, 'Registre-se');
    await preencher(p, 'cadastro', {
        nome:'Usuário ' + usuario, data:'29/02/2000', email:usuario + '@example.test',
        login:usuario, senha:'teste', confirmarSenha:'teste', descricao:'Corrente',
        saldoInicial:'1.000,00', ...dados
    });
}

async function registrar(p, usuario, dados) {
    await preencherCadastro(p, usuario, dados);
    await enviar(p, 'Salvar');
}

async function entrar(p, usuario, senha = 'teste', lembrar = false) {
    await p.goto(url + 'publico/login.jsf');
    await p.fill('[name=j_username]', usuario);
    await p.fill('[name=j_password]', senha);
    if (lembrar) await p.check('[name=_spring_security_remember_me]');
    await enviar(p, p.locator('[value=Acessar]'));
}

async function sessao(usuario) {
    const p = await pagina();
    await entrar(p, usuario);
    assert.match(await corpo(p), /Usuário Conectado/);
    return p;
}

function dia(deslocamento = 0) {
    const data = new Date();
    data.setDate(data.getDate() + deslocamento);
    return data.toLocaleDateString('pt-BR');
}

async function lancar(p, descricao, valor, categoria, data = dia()) {
    await preencher(p, 'edicao', {data_input:data, descricao, valor});
    await selecionar(p, '#edicao select', categoria);
    await enviar(p, 'Salvar');
}

test('cadastro', async () => {
    const p = await pagina();
    await p.goto(url);
    await p.waitForSelector('#login');
    assert.equal(await p.locator('.pfc-demo, .pfc-acesso-demo').count(), 0);
    assert.equal(sql('select count(*) from usuario'), '0');
    await enviar(p, 'Registre-se');
    await enviar(p, p.getByRole('link', {name:'Login', exact:true}));
    assert.ok(await p.locator('#login').isVisible());
    await registrar(p, 'cur', {email:'errado', data:'31/02/2000'});
    assert.match(await corpo(p), /E-mail inválido/);
    assert.match(await corpo(p), /Login deve/);
    assert.match(await corpo(p), /31\/02\/2000|data válida|data inválida/i);
    await registrar(p, 'outro', {confirmarSenha:'diferente'});
    assert.match(await corpo(p), /não foi confirmada/);
    assert.equal(sql('select count(*) from usuario'), '0');
    for (const login of ['admin','maria','pedro','joana','andre','paulo']) {
        await registrar(p, login, login === 'paulo' ? {email:'paulo+curso@example.test'} : {});
        assert.match(await corpo(p), /cadastrado com sucesso/);
        await enviar(p, 'aqui');
        assert.ok(await p.locator('#login').isVisible());
    }
    assert.equal(sql('select count(*) from usuario where ativoUsuario=1 and nascimentoUsuario="2000-02-29"'), '6');
    assert.equal(sql('select count(*) from conta where favoritaConta=1 and saldoInicialConta=1000'), '6');
    assert.equal(sql('select count(*) from categoria where descricao="Alimentação" and fator=-1'), '6');
    assert.equal(sql('select count(*) from categoria'), '84');
    assert.equal(sql('select count(*) from usuario_permissao where permissao="ROLE_USUARIO"'), '6');
    sql("insert into usuario_permissao select codigoUsuario,'ROLE_ADMINISTRADOR' from usuario where loginUsuario='admin'");
    assert.equal(emails().total, 6);
    assert.ok(emails().messages.some(m => m.To[0].Address === 'paulo+curso@example.test'));
    assert.ok(emails().messages.some(m => m.To[0].Address === 'maria@example.test' && /Bem-vindo/.test(m.Subject)));
});

test('duplicidade', async () => {
    const p = await pagina();
    await registrar(p, 'maria');
    assert.match(await corpo(p), /login já/i);
    assert.equal(sql('select count(*) from usuario'), '6');
    assert.equal(sql('select count(*) from conta'), '6');
    assert.equal(emails().total, 6);
});

test('acesso', async () => {
    const p = await pagina();
    await abrir(p, 'principal');
    assert.match(p.url(), /login.jsf/);
    await entrar(p, 'maria', 'errada');
    assert.match(await corpo(p), /Erro ao efetuar/);
    await entrar(p, 'maria', 'teste', true);
    assert.doesNotMatch(await corpo(p), /Administrativo/);
    assert.equal(await texto(p, 'Nenhum registro').count(), 2);
    assert.equal((await p.goto(url + 'admin/principal.jsf')).status(), 403);
    await p.context().clearCookies({name:'JSESSIONID'});
    await abrir(p, 'principal');
    assert.match(await corpo(p), /Conectado: maria/);
    await enviar(p, 'Logoff');
    await abrir(p, 'principal');
    assert.match(p.url(), /login.jsf/);
});

async function trocarConta(p, nome) {
    await Promise.all([
        p.waitForEvent('framenavigated', f => f === p.mainFrame()),
        selecionar(p, 'select[id$="contaAtiva"]', nome)
    ]);
    await p.waitForLoadState();
    assert.equal((await p.locator('select[id$="contaAtiva"] option:checked').innerText()).trim(), nome);
}

async function excluir(p, nome) {
    p.once('dialog', d => d.accept());
    await enviar(p, icone(p, nome, 'excluir'));
}

test('contas', async () => {
    const p = await sessao('pedro');
    await enviar(p, 'Conta');
    await excluir(p, 'Corrente');
    assert.match(await corpo(p), /pelo menos uma conta/);
    await preencher(p, 'edicao', {descricao:'  ', saldoInicial:'50abc'});
    await enviar(p, 'Salvar');
    assert.match(await corpo(p), /descrição da conta/i);
    assert.match(await corpo(p), /1.234,56/);
    await preencher(p, 'edicao', {descricao:"Reserva d'água", saldoInicial:'-50,20'});
    await enviar(p, 'Salvar');
    assert.match(await linha(p, "Reserva d'água").innerText(), /-50,20/);
    await ajax(p, icone(p, "Reserva d'água", 'favorita_false'));
    await icone(p, "Reserva d'água", 'favorita_true').waitFor();
    assert.equal(sql('select count(*) from conta where codigoUsuario=3 and favoritaConta=1'), '1');
    const outra = await sessao('pedro');
    assert.equal(await outra.locator('select option:checked').innerText(), "Reserva d'água");
    await trocarConta(p, "Reserva d'água");
    await excluir(p, "Reserva d'água");
    assert.equal(await p.locator('select option:checked').innerText(), 'Corrente');
    assert.ok(await icone(p, 'Corrente', 'favorita_true').isVisible());
    await abrir(outra, 'principal');
    assert.equal(await outra.locator('select option:checked').innerText(), 'Corrente');

    sql("update conta set dataCadastroConta='2014-05-10 12:00:00' where codigoUsuario=3");
    await ajax(p, icone(p, 'Corrente', 'editar'));
    await preencher(p, 'edicao', {descricao:'Carteira', saldoInicial:'123,50'});
    await enviar(p, 'Salvar');
    assert.match(await linha(p, 'Carteira').innerText(), /10\/05\/2014/);
    await enviar(p, 'Lançamento');
    await lancar(p, 'Mercado', '10,50', 'Alimentação');
    assert.match(await linha(p, 'Mercado').innerText(), /113,00/);
    await enviar(p, 'Conta');
    await preencher(p, 'edicao', {descricao:'Poupança', saldoInicial:'0,00'});
    await enviar(p, 'Salvar');
    await excluir(p, 'Carteira');
    assert.match(await corpo(p), /conta possui lançamentos/);
    assert.equal(sql('select count(*) from conta where codigoUsuario=3'), '2');
});

async function categoria(p, nome, pai, nova = true) {
    if (nova) await ajax(p, texto(p, 'Novo'));
    await p.fill('#edicao input[type=text]', nome);
    await selecionar(p, '#edicao select', pai);
    await ajax(p, texto(p, 'Salvar'));
}

async function no(p, ...caminho) {
    const arvore = p.locator('#arvore');
    for (const nome of caminho.slice(0, -1)) {
        const seta = texto(arvore, nome).locator('..').locator('.ui-tree-icon');
        if ((await seta.getAttribute('class')).includes('triangle-1-e')) await seta.click();
    }
    await ajax(p, texto(arvore, caminho.at(-1)));
}

async function excluirNo(p) {
    p.once('dialog', d => d.accept());
    await ajax(p, texto(p, 'Excluir'));
}

test('categorias', async () => {
    const p = await sessao('andre');
    await enviar(p, p.getByRole('link', {name:'Categoria', exact:true}));
    await no(p, 'DESPESAS');
    assert.equal(await texto(p, 'Excluir').count(), 0);
    await categoria(p, '  ', 'DESPESAS');
    await texto(p, 'Informe a descrição da categoria.').waitFor();
    await categoria(p, 'Cursos', 'Educação', false);
    await texto(p.locator('#arvore'), 'Cursos').waitFor({state:'attached'});
    await categoria(p, 'Aulas', 'Cursos');
    await no(p, 'DESPESAS', 'Educação', 'Cursos');
    await categoria(p, 'Cursos', 'Aulas', false);
    await texto(p, 'Uma categoria não pode ser filha de si mesma ou de suas subcategorias.').waitFor();
    await categoria(p, 'Cursos', 'Cursos', false);
    assert.match(await corpo(p), /filha de si mesma/);
    await excluirNo(p);
    await texto(p, 'Mova ou exclua primeiro as subcategorias.').waitFor();
    await categoria(p, 'Freelas', 'RECEITAS', false);
    assert.equal(sql("select sum(fator) from categoria where descricao in ('Freelas','Aulas')"), '2');
    await no(p, 'RECEITAS', 'Freelas', 'Aulas');
    await excluirNo(p);
    await no(p, 'RECEITAS', 'Freelas');
    await excluirNo(p);
    assert.equal(sql('select count(*) from categoria where usuario=5'), '14');
    await enviar(p, 'Lançamento');
    await lancar(p, 'Feira', '20,00', 'Alimentação');
    await enviar(p, p.getByRole('link', {name:'Categoria', exact:true}));
    await no(p, 'DESPESAS', 'Alimentação');
    await excluirNo(p);
    await texto(p, 'A categoria possui lançamentos e não pode ser excluída.').waitFor();
});

test('validacao', async () => {
    const p = await sessao('maria');
    await enviar(p, 'Lançamento');
    await lancar(p, '', '', 'Moradia', '');
    assert.match(await corpo(p), /Informe a data/);
    assert.match(await corpo(p), /Informe o valor/);
    assert.match(await corpo(p), /Informe a descrição/);
    for (const valor of ['0', '-0,01', '1,235', '12,30abc', '1.23', '100.000.000,00']) {
        await lancar(p, 'Inválido', valor, 'Moradia');
        assert.match(await corpo(p), /maior que zero|1.234,56|valor máximo/);
    }
    await lancar(p, 'Inválido', '15', 'Moradia', '31/02/2025');
    assert.match(await corpo(p), /Data inválida/);
    await campo(p, 'edicao:data_input').click();
    await p.locator('#ui-datepicker-div').waitFor({state:'visible'});
    assert.equal(sql("select count(*) from lancamento where usuario=2"), '0');
});

test('lancamentos', async () => {
    const p = await sessao('joana');
    await enviar(p, 'Lançamento');
    await lancar(p, 'Abertura', '200,00', 'Salário', dia(-40));
    assert.doesNotMatch(await p.locator('#listagem').innerText(), /Abertura/);
    await lancar(p, "Conta d'água", '100,25', 'Moradia');
    assert.match(await linha(p, "Conta d'água").innerText(), /1.099,75/);
    await enviar(p, icone(p, "Conta d'água", 'editar'));
    assert.equal(await campo(p, 'edicao:valor').inputValue(), '100,25');
    await ajax(p, texto(p, 'Novo'));
    await p.waitForFunction(() => document.getElementById('edicao:descricao').value === '');
    await enviar(p, icone(p, "Conta d'água", 'editar'));
    await lancar(p, 'Água', '75,50', 'Moradia');
    assert.match(await linha(p, 'Água').innerText(), /1.124,50/);
    assert.equal(sql('select count(*) from lancamento where usuario=4'), '2');
    await lancar(p, 'Amanhã', '0,01', 'Lazer', dia(1));
    await lancar(p, 'Ontem', '4,50', 'Deslocamento', dia(-1));
    await lancar(p, 'Extra', '0,01', 'Rendimento');
    await lancar(p, "Pão d'água", '0,02', 'Alimentação');
    await lancar(p, 'Depois', '20,00', 'Lazer', dia(2));
    assert.match(await linha(p, 'Extra').innerText(), /1.120,01/);
    assert.match(await linha(p, 'Amanhã').innerText(), /1.119,98/);
    const proxima = p.locator('#listagem .ui-paginator-next').first();
    await ajax(p, proxima);
    await texto(p, 'Depois').waitFor();
    assert.match(await linha(p, 'Depois').innerText(), /1.099,98/);
    await ajax(p, p.locator('#listagem .ui-paginator-prev').first());
    await texto(p, "Pão d'água").waitFor();
    p.once('dialog', d => d.dismiss());
    await icone(p, "Pão d'água", 'excluir').click();
    assert.equal(sql('select count(*) from lancamento where usuario=4'), '7');
    p.once('dialog', d => d.accept());
    await ajax(p, icone(p, "Pão d'água", 'excluir'));
    await texto(p, "Pão d'água").waitFor({state:'detached'});
    assert.match(await linha(p, 'Amanhã').innerText(), /1.120,00/);
    assert.equal(sql('select count(*) from lancamento where usuario=4'), '6');
    await enviar(p, 'Principal');
    const hoje = p.locator('fieldset').filter({hasText:'até hoje'});
    const futuros = p.locator('fieldset').filter({hasText:'futuros'});
    assert.match(await hoje.innerText(), /Abertura[\s\S]*Ontem[\s\S]*Água[\s\S]*Extra/);
    assert.doesNotMatch(await hoje.innerText(), /Amanhã/);
    assert.match(await futuros.innerText(), /Amanhã[\s\S]*Depois/);
    assert.doesNotMatch(await futuros.innerText(), /Água/);
});

async function baixar(p, loc, nome) {
    const [d] = await Promise.all([p.waitForEvent('download', {timeout:12000}), loc.click()]);
    assert.equal(d.suggestedFilename(), nome);
    const arquivo = await d.path();
    if (nome.endsWith('.pdf')) {
        return execFileSync('pdftotext', ['-layout', arquivo, '-'], {encoding:'utf8'});
    }
    return readFileSync(arquivo);
}

async function periodo(p, inicio, fim) {
    await preencher(p, 'relatorio', {inicio_input:inicio, fim_input:fim});
    await campo(p, 'relatorio:fim_input').press('Escape');
    await p.locator('#ui-datepicker-div').waitFor({state:'hidden'});
}

test('relatorios', async () => {
    const p = await sessao('joana');
    await enviar(p, 'Conta');
    const pdf = await baixar(p, p.getByTitle('Imprimir PDF'), 'joana_contas.pdf');
    assert.match(pdf, /Listagem de Contas/);
    assert.match(pdf, /Corrente.*1.000,00/);
    assert.doesNotMatch(pdf, /Carteira|Poupança/);
    const xls = await baixar(p, p.getByTitle('Imprimir Excel'), 'joana_contas.xls');
    assert.equal(xls.subarray(0,8).toString('hex'), 'd0cf11e0a1b11ae1');
    assert.ok(xls.includes('Corrente') || xls.includes(Buffer.from('Corrente','utf16le')));
    await enviar(p, 'Lançamento');
    await enviar(p, 'Imprimir');
    assert.match(await corpo(p), /Informe a data inicial/);
    assert.match(await corpo(p), /Informe a data final/);
    await periodo(p, '31/02/2025', '31/02/2025');
    await enviar(p, 'Imprimir');
    assert.match(await corpo(p), /Data inicial inválida/);
    assert.match(await corpo(p), /Data final inválida/);
    await periodo(p, dia(1), dia());
    await enviar(p, 'Imprimir');
    assert.match(await corpo(p), /anterior ou igual/);
    await periodo(p, dia(-20), dia(-15));
    await enviar(p, 'Imprimir');
    assert.match(await corpo(p), /Nenhum lançamento no período/);
    await periodo(p, dia(), dia());
    const extrato = await baixar(p, texto(p,'Imprimir'), 'joana_extrato.pdf');
    assert.match(extrato, /Saldo anterior:.*1.195,50/);
    assert.match(extrato, /Água.*-75,50[\s\S]*Extra.*0,01/);
    assert.match(extrato, /Saldo final.*1.120,01/);
    assert.doesNotMatch(extrato, /Ontem|Amanhã|Abertura|Feira/);
    await periodo(p, dia(-1), dia(1));
    const intervalo = await baixar(p, texto(p,'Imprimir'), 'joana_extrato.pdf');
    assert.match(intervalo, /Ontem[\s\S]*Água[\s\S]*Amanhã/);
    assert.match(intervalo, /Saldo final.*1.120,00/);
});

test('isolamento', async () => {
    const p = await sessao('pedro');
    await abrir(p, 'lancamento');
    const outra = await pagina(p.context());
    await abrir(outra, 'principal');
    await trocarConta(outra, 'Poupança');
    await lancar(p, 'Aba antiga', '10,00', 'Moradia');
    assert.match(await corpo(p), /conta mudou/);
    assert.equal(sql("select count(*) from lancamento where descricao='Aba antiga'"), '0');
    await abrir(outra, 'lancamento');
    assert.doesNotMatch(await corpo(outra), /Mercado/);
    await lancar(outra, 'Depósito', '50,00', 'Rendimento');
    assert.match(await linha(outra, 'Depósito').innerText(), /50,00\s+50,00/);
    await trocarConta(outra, 'Carteira');
    assert.match(await corpo(outra), /Mercado/);
    assert.doesNotMatch(await corpo(outra), /Depósito|Feira|Água/);
    const maria = await sessao('maria');
    assert.doesNotMatch(await corpo(maria), /Carteira|Poupança|Mercado|Depósito/);
});

test('administracao', async () => {
    const p = await sessao('admin');
    await enviar(p, 'Administrativo');
    await excluir(p, 'admin');
    assert.match(await corpo(p), /próprio usuário/);
    await enviar(p, icone(p, 'admin', 'usuario_ativo_true'));
    assert.match(await corpo(p), /desativar o próprio/);
    await enviar(p, icone(p, 'admin', 'ROLE_ADMINISTRADOR_true'));
    assert.match(await corpo(p), /sua própria permissão/);
    await excluir(p, 'pedro');
    assert.match(await corpo(p), /usuário possui lançamentos/);
    await enviar(p, icone(p, 'maria', 'editar'));
    assert.equal(await campo(p, 'cadastro:senha').inputValue(), '');
    assert.equal(await campo(p, 'cadastro:data').inputValue(), '29/02/2000');
    await preencher(p, 'cadastro', {nome:'Maria Silva', celular:'12345678'});
    await enviar(p, 'Salvar');
    const registro = linha(p, 'maria');
    assert.equal(await registro.getByText('Maria Silva', {exact:true}).count(), 1);
    assert.equal(await registro.getByText('12345678', {exact:true}).count(), 1);
    assert.equal(await registro.getByRole('link', {name:'maria@example.test'}).getAttribute('href'), 'mailto:maria@example.test');
    const maria = await sessao('maria');
    await enviar(p, icone(p, 'maria', 'usuario_ativo_true'));
    await abrir(maria, 'principal');
    assert.match(maria.url(), /login.jsf/);
    await entrar(maria, 'maria');
    assert.match(await corpo(maria), /Erro ao efetuar/);
    await enviar(p, icone(p, 'maria', 'usuario_ativo_false'));
    await enviar(p, icone(p, 'maria', 'ROLE_ADMINISTRADOR_false'));
    await enviar(p, icone(p, 'maria', 'editar'));
    await preencher(p, 'cadastro', {senha:'outra', confirmarSenha:'outra'});
    await enviar(p, 'Salvar');
    await entrar(maria, 'maria');
    assert.match(await corpo(maria), /Erro ao efetuar/);
    await entrar(maria, 'maria', 'outra');
    await enviar(maria, 'Administrativo');
    assert.match(await corpo(maria), /Área Administrativa/);
    await enviar(p, icone(p, 'maria', 'ROLE_ADMINISTRADOR_true'));
    await maria.goto(url + 'admin/principal.jsf');
    assert.doesNotMatch(await corpo(maria), /Área Administrativa/);
    await entrar(maria, 'maria', 'outra');
    assert.doesNotMatch(await corpo(maria), /Administrativo/);
    await ajax(p, p.locator('.ui-paginator-next').first());
    await texto(p, 'paulo').waitFor();
    await excluir(p, 'paulo');
    assert.equal(sql("select count(*) from usuario where loginUsuario='paulo'"), '0');
    assert.equal(sql('select count(*) from usuario_permissao where usuario=6'), '0');
    assert.equal(sql('select count(*) from categoria where usuario=6'), '0');
    assert.equal(sql('select count(*) from conta where codigoUsuario=6'), '0');
    assert.equal(sql('select count(*) from usuario'), '5');
    assert.equal(sql('select count(*) from usuario_permissao where usuario=1'), '2');
    assert.equal(emails().total, 6);
});

test('reinicio', async () => {
    await reiniciar();
    const p = await sessao('joana');
    assert.match(await corpo(p), /Abertura/);
    await enviar(p, 'Lançamento');
    assert.match(await linha(p, 'Extra').innerText(), /1.120,01/);
    assert.equal(sql('select count(*) from lancamento where usuario=4'), '6');
});

test('abas', async () => {
    const p = await sessao('admin');
    const antiga = await pagina(p.context());
    await abrir(p, 'lancamento');
    await lancar(p, 'Primeiro', '10,10', 'Educação');
    await lancar(p, 'Segundo', '5,55', 'Moradia');
    await abrir(antiga, 'lancamento');
    for (const aba of [p, antiga]) {
        aba.once('dialog', d => d.accept());
        await ajax(aba, icone(aba, 'Primeiro', 'excluir'));
    }
    assert.match(await corpo(antiga), /lista mudou/);
    assert.equal(sql('select descricao from lancamento where usuario=1'), 'Segundo');
    await abrir(p, 'conta');
    for (const descricao of ['Temporária','Reserva']) {
        await preencher(p, 'edicao', {descricao, saldoInicial:'10,00'});
        await enviar(p, 'Salvar');
    }
    await abrir(antiga, 'conta');
    await excluir(p, 'Temporária');
    await excluir(antiga, 'Temporária');
    assert.match(await corpo(antiga), /lista mudou/);
    assert.equal(sql("select count(*) from conta where descricaoConta='Reserva'"), '1');
    await registrar(await pagina(), 'alice');
    await registrar(await pagina(), 'bruno');
    for (const aba of [p, antiga]) {
        await enviar(aba, 'Administrativo');
        await ajax(aba, aba.locator('.ui-paginator-next').first());
        await texto(aba, 'alice').waitFor();
    }
    await excluir(p, 'alice');
    await excluir(antiga, 'alice');
    assert.match(await corpo(antiga), /lista mudou/);
    assert.equal(sql("select loginUsuario from usuario where loginUsuario in ('alice','bruno')"), 'bruno');
});

test('limites', async () => {
    const p = await sessao('bruno');
    await enviar(p, 'Conta');
    await preencher(p, 'edicao', {descricao:'Valor impreciso', saldoInicial:'99.999.999,99'});
    await enviar(p, 'Salvar');
    assert.match(await corpo(p), /excede a precisão/);
    for (let i = 1; i <= 5; i++) {
        await preencher(p, 'edicao', {descricao:'Caixa ' + i, saldoInicial:'0,00'});
        await enviar(p, 'Salvar');
    }
    await ajax(p, p.locator('#listagem .ui-paginator-next').first());
    await icone(p, 'Caixa 5', 'editar').waitFor();
    await ajax(p, icone(p, 'Caixa 5', 'editar'));
    assert.equal(await campo(p, 'edicao:descricao').inputValue(), 'Caixa 5');
    await trocarConta(p, 'Caixa 5');
    await enviar(p, 'Lançamento');
    await lancar(p, 'Limite', '99.999.999,99', 'Salário');
    assert.match(await linha(p, 'Limite').innerText(), /99\.999\.999,99\s+99\.999\.999,99/);
    await lancar(p, 'Centavo', '0,01', 'Moradia');
    assert.match(await linha(p, 'Centavo').innerText(), /99\.999\.999,98/);
    await periodo(p, dia(), dia());
    const extrato = await baixar(p, texto(p,'Imprimir'), 'bruno_extrato.pdf');
    assert.match(extrato, /Saldo final.*99\.999\.999,98/);
});

test('simultaneos', async () => {
    const abas = await Promise.all([pagina(), pagina()]);
    await Promise.all(abas.map(p => preencherCadastro(p, 'igual')));
    await Promise.all(abas.map(p => enviar(p, 'Salvar')));
    const respostas = await Promise.all(abas.map(corpo));
    assert.equal(respostas.filter(txt => txt.includes('cadastrado com sucesso')).length, 1);
    assert.equal(respostas.filter(txt => txt.includes('login já está em uso')).length, 1);
    assert.equal(sql("select count(*) from usuario where loginUsuario='igual'"), '1');
    assert.equal(sql("select count(*) from conta join usuario using(codigoUsuario) where loginUsuario='igual'"), '1');
    assert.equal(sql("select count(*) from categoria c join usuario u on c.usuario=u.codigoUsuario where loginUsuario='igual'"), '14');
    assert.equal(emails().messages.filter(m => m.To[0].Address === 'igual@example.test').length, 1);
});

async function conferirResumo(p, ...valores) {
    const resumo = await p.locator('.pfc-resumo strong').allInnerTexts();
    assert.deepEqual(resumo.map(v => v.replace(/\s/g, '')), valores);
}

test('gráficos por categoria, virada do ano e troca de conta', async () => {
    const visitante = await pagina();
    await abrir(visitante, 'graficos');
    assert.match(visitante.url(), /login.jsf/);
    await registrar(visitante, 'grafico');
    const p = await sessao('grafico');
    await enviar(p, 'Conta');
    await preencher(p, 'edicao', {descricao:'Reserva', saldoInicial:'60,00'});
    await enviar(p, 'Salvar');
    await enviar(p, 'Lançamento');
    await lancar(p, 'Antes dos seis meses', '700,00', 'Salário', '31/08/2023');
    await lancar(p, 'Centavo', '0,01', 'Lazer', '01/09/2023');
    await lancar(p, 'Mês anterior', '500,00', 'Salário', '31/01/2024');
    await lancar(p, 'Crédito', '100,10', 'Salário', '01/02/2024');
    await lancar(p, 'Padaria', '25,50', 'Alimentação', '01/02/2024');
    await lancar(p, 'Mercado', '49,50', 'Alimentação', '29/02/2024');
    await lancar(p, 'Cinema', '25,00', 'Lazer', '29/02/2024');
    await lancar(p, 'Mês seguinte', '5,10', 'Saúde', '01/03/2024');

    await enviar(p, 'Gráficos');
    const consultar = p.getByRole('button', {name:'Consultar'});
    await preencher(p, 'periodo', {mes:'13/2024'});
    await enviar(p, consultar);
    assert.match(await corpo(p), /Use MM\/AAAA/);
    await preencher(p, 'periodo', {mes:'02/2024'});
    await enviar(p, consultar);
    await conferirResumo(p, 'R$100,10', 'R$100,00', 'R$0,10', 'R$2.200,09');
    const parcelas = p.locator('.pfc-despesa .pfc-parcela');
    assert.equal(await parcelas.count(), 2);
    assert.match(await parcelas.first().innerText(), /Alimentação\s+R\$\s*75,00\s+75%/);
    assert.match(await parcelas.last().innerText(), /Lazer\s+R\$\s*25,00\s+25%/);
    const barras = p.locator('.pfc-despesa.pfc-categorias .pfc-trilho span');
    assert.deepEqual(await barras.evaluateAll(bs => bs.map(b => b.style.width)), ['75%', '25%']);
    const larguras = await barras.evaluateAll(bs => bs.map(b => b.getBoundingClientRect().width));
    assert.ok(larguras[1] > 0 && Math.abs(larguras[0] - 3 * larguras[1]) < 1);
    const meses = p.locator('.pfc-historico tbody tr');
    assert.equal(await meses.count(), 6);
    assert.match(await meses.first().innerText(), /set\/23[\s\S]*-R\$\s*0,01/i);
    assert.match(await meses.last().innerText(), /fev\/24[\s\S]*100,10/i);
    assert.equal(await meses.last().locator('.pfc-despesa span').first().evaluate(b => b.style.width), '20%');

    await enviar(p, p.getByTitle('Mês anterior'));
    assert.equal(await campo(p, 'periodo:mes').inputValue(), '01/2024');
    await conferirResumo(p, 'R$500,00', 'R$0,00', 'R$500,00', 'R$2.199,99');
    await enviar(p, p.getByTitle('Próximo mês'));
    await trocarConta(p, 'Reserva');
    assert.equal(await campo(p, 'periodo:mes').inputValue(), '02/2024');
    await conferirResumo(p, 'R$0,00', 'R$0,00', 'R$0,00', 'R$60,00');
    assert.match(await corpo(p), /Sem despesas no período/);
    assert.equal(await p.locator('.pfc-parcela').count(), 0);
    assert.ok(await meses.locator('.pfc-trilho span').evaluateAll(bs => bs.length === 12 &&
        bs.every(b => b.style.width === '0%')));
});

test('resumo de hoje e projeção de lançamentos futuros', async () => {
    await registrar(await pagina(), 'projecao');
    const p = await sessao('projecao');
    const proximo = new Date();
    proximo.setMonth(proximo.getMonth() + 1, 1);
    await enviar(p, 'Lançamento');
    await lancar(p, 'Almoço', '10,05', 'Alimentação');
    await lancar(p, 'Curso', '30,00', 'Educação', proximo.toLocaleDateString('pt-BR'));
    await enviar(p, 'Principal');
    await conferirResumo(p, 'R$0,00', 'R$10,05', '-R$10,05', 'R$989,95');
    await enviar(p, 'Ver gráficos');
    await conferirResumo(p, 'R$0,00', 'R$10,05', '-R$10,05', 'R$989,95');
    await enviar(p, p.getByTitle('Próximo mês'));
    assert.match(await corpo(p), /Para ver a projeção/);
    assert.equal(await p.locator('.pfc-resumo').count(), 0);
    await campo(p, 'periodo:futuros').check();
    await enviar(p, p.getByRole('button', {name:'Consultar'}));
    assert.match(await corpo(p), /Saldo projetado/);
    await conferirResumo(p, 'R$0,00', 'R$30,00', '-R$30,00', 'R$959,95');
    await enviar(p, 'Mês atual');
    assert.equal(await campo(p, 'periodo:futuros').isChecked(), false);
    await conferirResumo(p, 'R$0,00', 'R$10,05', '-R$10,05', 'R$989,95');
});

async function usuarioNovo(login) {
    const cadastro = await pagina();
    await registrar(cadastro, login);
    assert.match(await corpo(cadastro), /cadastrado com sucesso/);
    return sessao(login);
}

const botao = (p, name) => p.getByRole('button', {name, exact:true});
const salvarPerfil = p => enviar(p, botao(p, 'Salvar perfil'));

test('perfil', async () => {
    const p = await usuarioNovo('aline');
    const outro = await sessao('aline');
    const boasVindas = mensagem(emails().messages.find(m => m.To[0].Address === 'aline@example.test').ID);
    assert.doesNotMatch(boasVindas.Text, /senha|teste/i);
    assert.match(sql("select senhaUsuario from usuario where loginUsuario='aline'"), /^\$2a\$/);
    await enviar(p, 'Meu perfil');
    await preencher(p,'perfil',{atual:'errada',nome:'Outro nome'});
    await salvarPerfil(p);
    assert.match(await corpo(p),/Senha atual incorreta/);
    assert.equal(sql("select nomeUsuario from usuario where loginUsuario='aline'"),'Usuário aline');
    await preencher(p,'perfil',{atual:'teste',senha:'segredo1',confirmar:'diferente'});
    await salvarPerfil(p);
    assert.match(await corpo(p), /não foi confirmada/);
    await preencher(p,'perfil',{nome:'Aline',celular:'11987654321',nascimento:'07/05/1990',email:'nova@example.test',
        atual:'teste',senha:'novaSenha2015',confirmar:'novaSenha2015'});
    await salvarPerfil(p);
    assert.match(await corpo(p),/Perfil atualizado/);
    assert.equal(sql("select concat_ws(',',nomeUsuario,celularUsuario,date(nascimentoUsuario),emailUsuario) from usuario where loginUsuario='aline'"),
        'Aline,11987654321,1990-05-07,nova@example.test');
    await abrir(outro,'principal');
    assert.match(outro.url(), /login.jsf/);
    await enviar(p,'Logoff');
    await entrar(p,'aline');
    assert.match(await corpo(p), /Erro ao efetuar/);
    await entrar(p,'aline','novaSenha2015');
    assert.match(await corpo(p),/Conectado: aline/);
});

test('recuperacao', async () => {
    const p = await pagina();
    await registrar(p,'leila');
    await enviar(p,'aqui');
    await enviar(p,'Esqueceu sua senha?');
    const quantidade = emails().total;
    async function solicitar(email) {
        await preencher(p,'recuperar',{login:'leila',email});
        await enviar(p,botao(p,'Enviar link'));
        assert.match(await corpo(p), /Se os dados conferirem/);
    }
    await solicitar('outra@example.test');
    assert.equal(emails().total,quantidade);
    async function link() {
        await solicitar('leila@example.test');
        const m = mensagem(emails().messages.find(m => m.Subject === 'Redefinir senha do PFC').ID);
        assert.equal(m.To[0].Address,'leila@example.test');
        const destino = m.Text.match(/http:\S+/)[0];
        assert.ok(destino.startsWith(url+'publico/redefinir.jsf?chave='));
        assert.notEqual(sql("select chaveRecuperacao from usuario where loginUsuario='leila'"), new URL(destino).searchParams.get('chave'));
        return destino;
    }
    const expirado = await link();
    const aba = await pagina();
    async function redefinir(endereco,senha,confirmar=senha) {
        await aba.goto(endereco);
        await preencher(aba,'redefinir',{senha,confirmar});
        await enviar(aba,botao(aba,'Redefinir senha'));
        return corpo(aba);
    }
    sql("update usuario set validadeChave='2014-01-01' where loginUsuario='leila'");
    assert.match(await redefinir(expirado,'outra'),/Link inválido/);
    const primeiro = await link();
    const segundo = await link();
    assert.match(await redefinir(primeiro,'outra'),/Link inválido/);
    assert.match(await redefinir(segundo,'alterada','diferente'),/não foi confirmada/);
    assert.match(await redefinir(segundo,'alterada'),/Senha atualizada/);
    assert.match(await redefinir(segundo,'outra'),/Link inválido/);
    await entrar(aba,'leila');
    assert.match(await corpo(aba),/Erro ao efetuar/);
    await entrar(aba,'leila','alterada');
    assert.match(await corpo(aba),/Conectado: leila/);
});

async function segundaConta(p) {
    await enviar(p,'Conta');
    await preencher(p,'edicao',{descricao:'Reserva',saldoInicial:'50,00'});
    await enviar(p,'Salvar');
}

test('transferencia', async () => {
    const p = await usuarioNovo('celia');
    await enviar(p,'Transferência');
    assert.match(await corpo(p),/Cadastre uma segunda/);
    await segundaConta(p);
    const consolidado = p.locator('.pfc-consolidado strong');
    assert.match(await consolidado.innerText(),/1.050,00/);
    await enviar(p,'Transferência');
    await selecionar(p,'#transferir select','Reserva');
    await preencher(p,'transferir',{valor:'0,00'});
    await enviar(p,botao(p,'Transferir'));
    assert.match(await corpo(p),/maior que zero/);
    await preencher(p,'transferir',{valor:'100,10',nota:'Guardar'});
    await enviar(p,botao(p,'Transferir'));
    assert.match(await corpo(p), /registrada nas duas contas/);
    await p.reload();
    assert.match(await corpo(p), /já enviado/);
    const pares = "select count(*),count(distinct transferencia) from lancamento where transferencia is not null";
    assert.equal(sql(pares),'2\t1');
    await enviar(p,'Conta');
    assert.match(await consolidado.innerText(),/1.050,00/);
    assert.match(await linha(p,'Corrente').innerText(),/899,90/);
    assert.match(await linha(p,'Reserva').innerText(),/150,10/);
    await enviar(p,'Gráficos');
    await conferirResumo(p,'R$0,00','R$0,00','R$0,00','R$899,90');
    await trocarConta(p,'Reserva');
    await conferirResumo(p,'R$0,00','R$0,00','R$0,00','R$150,10');
    await enviar(p,'Lançamento');
    assert.equal(await icone(p,'De Corrente - Guardar','editar').count(),0);
    p.once('dialog',d=>d.accept());
    await ajax(p,icone(p,'De Corrente - Guardar','excluir'));
    assert.equal(sql(pares),'0\t0');
    await enviar(p,'Conta');
    assert.match(await linha(p,'Reserva').innerText(),/50,00\s+R\$\s*50,00/);
    assert.match(await linha(p,'Corrente').innerText(),/1.000,00\s+R\$\s*1.000,00/);
});

async function serie(p,tipo,quantidade,descricao,valor) {
    await p.locator('#edicao input[value="'+tipo+'"]').check();
    await preencher(p,'edicao',{quantidade:String(quantidade)});
    await lancar(p,descricao,valor,'Moradia','31/01/2024');
}

test('series', async () => {
    const p = await usuarioNovo('series');
    await enviar(p,'Lançamento');
    await serie(p,'mensal',1,'Aluguel','200,00');
    assert.match(await corpo(p),/2 a 120/);
    await serie(p,'parcelado',121,'Compra','10,00');
    assert.match(await corpo(p),/2 a 120/);
    await serie(p,'parcelado',3,'Compra','0,02');
    assert.match(await corpo(p),/um centavo/);
    const consulta = "select data,valor from lancamento l join usuario u on u.codigoUsuario=l.usuario where u.loginUsuario='series' order by l.codigo";
    assert.equal(sql(consulta),'');
    await serie(p,'mensal',3,'Aluguel','200,00');
    await p.reload();
    assert.match(await corpo(p),/já enviado/);
    await abrir(p,'lancamento');
    await serie(p,'parcelado',3,'Compra','10,00');
    assert.deepEqual(sql(consulta).split('\n'), [
        '2024-01-31\t200.00','2024-02-29\t200.00','2024-03-31\t200.00',
        '2024-01-31\t3.34','2024-02-29\t3.33','2024-03-31\t3.33'
    ]);
    await enviar(p,botao(p,'Filtrar'));
    await texto(p,'Compra (1/3)').waitFor();
    await enviar(p,icone(p,'Compra (1/3)','editar'));
    await lancar(p,'Compra ajustada','4,00','Moradia','31/01/2024');
    assert.equal(sql(consulta).split('\n')[3],'2024-01-31\t4.00');
    assert.equal(sql(consulta).split('\n')[4],'2024-02-29\t3.33');
});

test('filtros', async () => {
    const p = await usuarioNovo('filtro');
    await enviar(p,'Lançamento');
    await lancar(p,'Luz','50,23','Moradia','01/02/2024');
    await lancar(p,'Cinema','35,00','Lazer','02/02/2024');
    await lancar(p,'Cinema novo','36,00','Lazer','03/02/2024');
    await lancar(p,'Cinema em casa','35,00','Moradia','03/02/2024');
    const filtrar = async dados => { await preencher(p,'filtro',dados); await enviar(p,botao(p,'Filtrar')); };
    await filtrar({inicio:'03/02/2024',fim:'02/02/2024'});
    assert.match(await corpo(p),/início do filtro/);
    await filtrar({inicio:'01/02/2024',fim:'03/02/2024',minimo:'35,00',maximo:'30,00'});
    assert.match(await corpo(p),/intervalo de valores/);
    await selecionar(p,'#filtro select','Lazer');
    await filtrar({texto:'CINEMA',maximo:'35,00'});
    const tabela = p.locator('#listagem');
    assert.match(await tabela.innerText(),/Cinema\s+Lazer[\s\S]*914,77/);
    assert.doesNotMatch(await tabela.innerText(),/Luz|Cinema novo|em casa/);
    await filtrar({texto:'novo',maximo:'36,00',fim:'02/02/2024'});
    assert.match(await tabela.innerText(),/Nenhum registro/);
    await enviar(p,'Limpar');
    await filtrar({});
    assert.match(await tabela.innerText(),/Luz[\s\S]*Cinema novo[\s\S]*em casa/);
});

async function agendar(p, descricao, valor, categoria, data = dia()) {
    await campo(p,'edicao:pendente').check();
    await lancar(p,descricao,valor,categoria,data);
}

test('agenda', async () => {
    const p = await usuarioNovo('agenda');
    await enviar(p,'Lançamento');
    await agendar(p,'Cinema pendente','12,45','Lazer','12/01/2024');
    await agendar(p,'Crédito pendente','50,10','Rendimento');
    await agendar(p,'Boleto','100,00','Moradia');
    await enviar(p,'Principal');
    await conferirResumo(p,'R$0,00','R$0,00','R$0,00','R$1.000,00');
    assert.match(await p.locator('.pfc-link-agenda').innerText(),/Em aberto na conta 3.*Em atraso 1/s);
    await enviar(p,'Gráficos');
    await conferirResumo(p,'R$0,00','R$0,00','R$0,00','R$1.000,00');
    await campo(p,'periodo:futuros').check();
    await enviar(p,botao(p,'Consultar'));
    await conferirResumo(p,'R$50,10','R$100,00','-R$49,90','R$937,65');
    await enviar(p,'Principal');
    await enviar(p,'Ver pendências');
    assert.match(await corpo(p),/em atraso/);
    await enviar(p,botao(p,'Voltar ao calendário'));
    assert.match(await corpo(p),/A pagar R\$\s*100,00[\s\S]*A receber R\$\s*50,10/);
    const hoje = new Date().getDate();
    assert.match(await p.locator('.pfc-calendario .hoje').innerText(),/2 mov.[\s\S]*2 em aberto/);
    await enviar(p,p.getByTitle('Ver dia '+hoje,{exact:true}));
    assert.match(await corpo(p),/Movimentos do dia/);
    await enviar(p,'Mostrar mês inteiro');
    await preencher(p,'agenda',{baixa:dia(1)});
    await enviar(p,'Pagar');
    assert.match(await corpo(p),/até hoje/);
    await preencher(p,'agenda',{baixa:dia()});
    await enviar(p,'Pagar');
    assert.match(await linha(p,'Boleto').innerText(),/Pago/);
    await enviar(p,'Receber');
    assert.match(await linha(p,'Crédito pendente').innerText(),/Recebido/);
    await enviar(p,'Principal');
    await conferirResumo(p,'R$50,10','R$100,00','-R$49,90','R$950,10');
    await enviar(p,'Agenda');
    await enviar(p,botao(p,'Todas as pendências'));
    assert.match(await linha(p,'Cinema pendente').innerText(),/A pagar em atraso/);
    assert.doesNotMatch(await corpo(p),/Boleto/);
    await enviar(p,'Pagar');
    assert.match(await corpo(p),/Nenhum lançamento para exibir/);
    await enviar(p,botao(p,'Voltar ao calendário'));
    await preencher(p,'mes',{periodo:'01/2024'});
    await enviar(p,botao(p,'Consultar'));
    assert.match(await linha(p,'Cinema pendente').innerText(),/Pago/);
    assert.ok((await linha(p,'Cinema pendente').innerText()).includes(dia()));
    await enviar(p,'Reabrir');
    assert.match(await linha(p,'Cinema pendente').innerText(),/em atraso/);
    await enviar(p,'Principal');
    await conferirResumo(p,'R$50,10','R$100,00','-R$49,90','R$950,10');
});

test('orcamento', async () => {
    const p = await usuarioNovo('orcamento');
    await segundaConta(p);
    await enviar(p,'Lançamento');
    await lancar(p,'Cinema','75,00','Lazer');
    await agendar(p,'Teatro','40,00','Lazer');
    await enviar(p,'Orçamento');
    await selecionar(p,'#orcamento select','Lazer');
    assert.doesNotMatch(await p.locator('#orcamento select').innerText(), /Salário/);
    async function limite(valor) {
        await preencher(p,'orcamento',{limite:valor});
        await enviar(p,botao(p,'Salvar limite'));
    }
    await limite('0,00');
    assert.match(await corpo(p),/maior que zero/);
    await limite('100,00');
    assert.match(await linha(p,'Lazer').innerText(),/75%.*Dentro do limite/);
    await limite('75,00');
    assert.match(await linha(p,'Lazer').innerText(),/100%.*No limite/);
    assert.equal(await p.locator('.pfc-uso.limite').count(),1);
    assert.equal(await p.locator('#limites tbody tr').count(),1);
    await enviar(p,'Agenda');
    await enviar(p,'Pagar');
    await enviar(p,'Orçamento');
    assert.match(await linha(p,'Lazer').innerText(),/115,00\s+-R\$\s*40,00\s+153,33%.*Excedido/);
    await enviar(p,p.getByTitle('Mês anterior'));
    assert.match(await corpo(p),/Nenhum limite/);
    await enviar(p,p.getByTitle('Próximo mês'));
    await trocarConta(p,'Reserva');
    assert.match(await corpo(p),/Nenhum limite/);
    await trocarConta(p,'Corrente');
    assert.match(await corpo(p),/Excedido/);
    p.once('dialog',d=>d.accept());
    await enviar(p,'Remover');
    assert.match(await corpo(p),/Nenhum limite/);
    await enviar(p,'Principal');
    await conferirResumo(p,'R$0,00','R$115,00','-R$115,00','R$885,00');
});

test('exportacoes', async () => {
    const p = await usuarioNovo('exportar');
    await enviar(p,'Lançamento');
    await lancar(p,'Mercado','23,40','Alimentação');
    await lancar(p,'Padaria','1,60','Alimentação');
    await lancar(p,'Depósito','50,00','Salário');
    await agendar(p,'Curso','85,00','Educação');
    await periodo(p,dia(),dia());
    for (const [modelo,nome,esperado] of [
        ['Extrato','extrato','Mercado'],['Por categoria','categorias','Salário'],['Em aberto','pendencias','Curso']
    ]) {
        await selecionar(p,'#relatorio select',modelo);
        const pdf = await baixar(p, texto(p,'Imprimir'), 'exportar_'+nome+'.pdf');
        const xls = await baixar(p, texto(p,'Excel'), 'exportar_'+nome+'.xls');
        assert.equal(xls.subarray(0,8).toString('hex'),'d0cf11e0a1b11ae1');
        assert.ok(xls.includes(Buffer.from(esperado,'latin1')) || xls.includes(Buffer.from(esperado,'utf16le')));
        if (nome === 'extrato') {
            assert.match(pdf,/Saldo final.*1.025,00/);
            assert.doesNotMatch(pdf,/Curso/);
        } else if (nome === 'categorias') {
            assert.match(pdf,/Salário.*50,00/);
            assert.match(pdf,/Alimentação.*-25,00/);
            assert.match(pdf,/Resultado do período.*25,00/);
            assert.doesNotMatch(pdf,/Educação/);
        } else {
            assert.match(pdf,/Curso.*Educação.*-85,00/);
            assert.doesNotMatch(pdf,/Mercado/);
        }
    }
});

test('entre abas', async () => {
    const p = await usuarioNovo('duasabas');
    await segundaConta(p);
    const antiga = await pagina(p.context());
    await abrir(antiga,'transferencia');
    await selecionar(antiga,'#transferir select','Reserva');
    await preencher(antiga,'transferir',{valor:'25,00',nota:'Aba de origem'});
    await trocarConta(p,'Reserva');
    await enviar(antiga,botao(antiga,'Transferir'));
    assert.match(await corpo(antiga),/conta mudou|valor.*válido|Validation Error/i);
    assert.equal(sql("select count(*) from lancamento where descricao like '%Aba de origem%'"),'0');
    await abrir(antiga,'orcamento');
    await selecionar(antiga,'#orcamento select','Moradia');
    await preencher(antiga,'orcamento',{limite:'200,00'});
    await trocarConta(p,'Corrente');
    await enviar(antiga,botao(antiga,'Salvar limite'));
    assert.match(await corpo(antiga),/conta mudou/);
    assert.equal(sql("select count(*) from orcamento o join conta c on c.codigoConta=o.conta join usuario u using(codigoUsuario) where loginUsuario='duasabas'"),'0');
});

test('migracao', async () => {
    const p = await usuarioNovo('legado');
    await enviar(p,'Lançamento');
    await lancar(p,'Antigo','75,50','Alimentação');
    const consulta = "select senhaUsuario from usuario where loginUsuario='legado'";
    const antes = sql("select senhaUsuario from usuario where loginUsuario='joana'");
    sql("update usuario set senhaUsuario='senha2014',versaoSenha=null where loginUsuario='legado'");
    await reiniciar();
    assert.match(sql(consulta),/^\$2a\$/);
    assert.equal(sql("select senhaUsuario from usuario where loginUsuario='joana'"),antes);
    const atual = await pagina();
    await entrar(atual,'legado','senha2014');
    await conferirResumo(atual,'R$0,00','R$75,50','-R$75,50','R$924,50');
    assert.match(await corpo(atual),/Antigo/);
});

test('sem conta', async () => {
    await registrar(await pagina(),'semconta');
    sql("delete from conta where codigoUsuario=(select codigoUsuario from usuario where loginUsuario='semconta')");
    const p = await sessao('semconta');
    for (const tela of ['agenda','orcamento']) {
        await abrir(p,tela);
        assert.match(await corpo(p),/Cadastre a primeira conta/);
    }
    await enviar(p,'Cadastrar conta');
    await preencher(p,'edicao',{descricao:'Primeira',saldoInicial:'42,00'});
    await enviar(p,'Salvar');
    await enviar(p,'Agenda');
    assert.match(await corpo(p),/Nenhum lançamento para exibir/);
    await enviar(p,'Orçamento');
    assert.match(await corpo(p),/Nenhum limite/);
});
