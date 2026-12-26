const {execFileSync} = require('node:child_process');
const {test, before, after, afterEach} = require('node:test');
const assert = require('node:assert/strict');
const {chromium} = require('playwright');
const {url, iniciar, parar, reiniciar, sql} = require('./ambiente.cjs');

let browser;
const erros = [];
before(async () => {
    await iniciar(true);
    browser = await chromium.launch(process.env.PFC_CHROME ? {channel:'chrome'} : {});
});
afterEach(async () => {
    for (const contexto of browser.contexts()) await contexto.close();
    assert.deepEqual(erros.splice(0), []);
});
after(async () => {
    await browser?.close();
    parar();
});

const abrir = (p, tela) => p.goto(url + 'restrito/' + tela + '.jsf');
const linha = (p, descricao) => p.locator('tr').filter({has:p.getByText(descricao, {exact:true})}).last();
const saldo = async p => (await p.locator('.pfc-resumo strong').last().innerText()).replace(/\s/g,'');
const dataBaixa = p => p.locator('[id="agenda:baixa"]');

async function entrar() {
    const p = await browser.newPage({locale:'pt-BR', timezoneId:'America/Sao_Paulo'});
    p.setDefaultTimeout(7000);
    p.on('pageerror', e => erros.push(e.message));
    p.on('response', r => { if (r.status() >= 400) erros.push(r.status() + ' ' + r.url()); });
    await p.goto(url+'publico/login.jsf');
    await p.locator('.pfc-demo').waitFor();
    assert.match(await p.locator('.pfc-demo').innerText(), /15\/12\/2015/);
    assert.match(await p.locator('.pfc-acesso-demo').innerText(), /marina.*pfc2015/);
    await p.fill('[name=j_username]', 'marina');
    await p.fill('[name=j_password]', 'pfc2015');
    await p.locator('[value=Acessar]').click();
    await p.waitForSelector('.pfc-resumo');
    return p;
}

test('demo historico', async () => {
    const p = await entrar();
    assert.equal(sql('select count(*), count(distinct date_format(data,"%Y-%m")), min(data), max(data) from lancamento'),
        '748\t24\t2014-01-02\t2015-12-28');
    assert.equal(sql('select count(*) from orcamento'), '144');
    assert.equal(sql('select count(*),count(distinct transferencia) from lancamento where transferencia is not null'), '96\t48');
    assert.equal(sql('select count(*) from (select transferencia from lancamento join categoria on categoria.codigo=lancamento.categoria where transferencia is not null group by transferencia having sum(valor*fator)<>0 or count(distinct conta)<>2) t'), '0');
    const resumo = await p.locator('.pfc-resumo strong').allInnerTexts();
    assert.deepEqual(resumo.map(s=>s.replace(/\s/g,'')), ['R$3.250,00','R$2.366,98','R$883,02','R$6.740,60']);
    const tabelas = p.locator('.pfc-extratos fieldset');
    for (const tabela of await tabelas.all()) assert.equal(await tabela.locator('tbody tr').count(), 8);
    assert.match(await tabelas.first().innerText(), /Notebook \(10\/10\)[\s\S]*15\/12\/2015/);
    assert.match(await tabelas.last().innerText(), /16\/12\/2015[\s\S]*13º salário/);
    assert.match(await p.locator('.pfc-link-agenda').innerText(), /conta 4.*atraso 1/s);
    await abrir(p,'conta');
    assert.match(await p.locator('.pfc-consolidado').innerText(), /20\.229,33/);
    assert.match(await linha(p,'Carteira').innerText(), /136,51/);
    assert.match(await linha(p,'Poupança').innerText(), /13\.352,22/);
});

test('demo calendario', async () => {
    const p = await entrar();
    await abrir(p,'lancamento');
    assert.equal(await p.locator('[id="edicao:data_input"]').inputValue(), '15/12/2015');
    await abrir(p,'agenda');
    assert.match(await p.locator('.pfc-calendario .hoje').innerText(), /^15\b/);
    assert.equal(await dataBaixa(p).inputValue(), '15/12/2015');
    assert.match(await linha(p,'Internet').innerText(), /A pagar em atraso/);
    assert.match(await linha(p,'Combustível').innerText(), /Realizado/);
    assert.doesNotMatch(await linha(p,'Energia elétrica').innerText(), /em atraso/);
    assert.match(await linha(p,'Supermercado').innerText(), /Previsto/);
    await dataBaixa(p).fill('16/12/2015');
    await linha(p,'Internet').getByText('Pagar',{exact:true}).click();
    await p.getByText(/até hoje/).first().waitFor();
    assert.match(await linha(p,'Internet').innerText(), /A pagar em atraso/);
    await abrir(p,'orcamento');
    assert.match(await linha(p,'Educação').innerText(), /407,99.*Excedido/s);
    assert.match(await linha(p,'Alimentação').innerText(), /382,69.*Dentro do limite/s);
    await abrir(p,'graficos');
    assert.equal(await p.locator('.pfc-historico tbody tr').count(),6);
    assert.match(await p.locator('.pfc-corte').innerText(), /15\/12\/2015/);
    assert.equal(await saldo(p),'R$6.740,60');
});

async function conferirProjecao(p) {
    await abrir(p,'graficos');
    await p.locator('[id="periodo:futuros"]').check();
    await p.getByRole('button',{name:'Consultar'}).click();
    await p.getByText(/31\/12\/2015/).first().waitFor();
    assert.equal(await saldo(p),'R$8.271,46');
}

test('demo baixa', async () => {
    let p = await entrar();
    await conferirProjecao(p);
    await abrir(p,'agenda');
    await linha(p,'Internet').getByText('Pagar',{exact:true}).click();
    await linha(p,'Internet').getByText('Reabrir').waitFor();
    assert.match(await linha(p,'Internet').innerText(), /Pago/);
    await abrir(p,'principal');
    assert.equal(await saldo(p),'R$6.651,60');
    assert.match(await p.locator('.pfc-link-agenda').innerText(), /conta 3.*atraso 0/s);
    await conferirProjecao(p);
    await p.close();
    await reiniciar();
    p = await entrar();
    assert.equal(sql('select count(*) from usuario'), '1');
    assert.equal(sql('select count(*) from lancamento'), '748');
    assert.equal(await saldo(p),'R$6.651,60');
    await abrir(p,'agenda');
    await linha(p,'Internet').getByText('Reabrir').click();
    await linha(p,'Internet').getByText('Pagar',{exact:true}).waitFor();
    assert.match(await linha(p,'Internet').innerText(), /em atraso/);
    await abrir(p,'principal');
    assert.equal(await saldo(p),'R$6.740,60');
    await conferirProjecao(p);
});

test('demo extrato', async () => {
    const p = await entrar();
    await abrir(p,'lancamento');
    assert.equal(await p.locator('[id="relatorio:inicio_input"]').inputValue(), '01/12/2015');
    assert.equal(await p.locator('[id="relatorio:fim_input"]').inputValue(), '31/12/2015');
    const [download] = await Promise.all([
        p.waitForEvent('download', {timeout:15000}),
        p.getByText('Imprimir', {exact:true}).click()
    ]);
    assert.equal(download.suggestedFilename(), 'marina_extrato.pdf');
    const texto = execFileSync('pdftotext', ['-layout', await download.path(), '-'], {encoding:'utf8'});
    assert.match(texto, /PFC/);
    assert.match(texto, /Saldo anterior:.*6\.307,58/);
    assert.match(texto, /Notebook \(10\/10\).*\-179,99/);
    assert.doesNotMatch(texto, /Internet|Energia elétrica|Fotos da formatura/);
    assert.match(texto, /Saldo final.*8\.055,40/);
});
