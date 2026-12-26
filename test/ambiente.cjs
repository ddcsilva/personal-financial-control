// A suíte sempre cria seu próprio projeto, sem acesso ao volume da demonstração.
const {execFileSync} = require('node:child_process');
const {randomUUID} = require('node:crypto');
const {mkdtempSync, writeFileSync, rmSync} = require('node:fs');
const {tmpdir} = require('node:os');
const {join, resolve} = require('node:path');
const {setTimeout: aguardar} = require('node:timers/promises');

const pasta = mkdtempSync(join(tmpdir(), 'pfc-'));
const projeto = 'pfcteste' + randomUUID().slice(0, 8);
const arquivo = join(pasta, 'compose.json');
const url = 'http://127.0.0.1:12015/PFC/';
function docker(...args) {
    return execFileSync('docker', ['compose', '-p', projeto, ...args], {
        encoding: 'utf8', cwd: resolve(__dirname, '..'),
        env: {...process.env, PFC_DB_PASSWORD: 'somente-teste'}
    });
}
const compose = (...args) => docker('-f', arquivo, ...args);

async function esperar() {
    for (let i = 0; i < 90; i++) {
        try {
            const resposta = await fetch(url + 'publico/login.jsf', {signal: AbortSignal.timeout(3000)});
            if (resposta.ok && (await resposta.text()).includes('j_username')) return;
        } catch {}
        await aguardar(1000);
    }
    throw Error('Tomcat não iniciou');
}

async function iniciar(demo = false) {
    const opcoes = demo ? ['--env-file', 'demo.env'] : [];
    const config = JSON.parse(docker(...opcoes, '-f', 'compose.yaml', 'config', '--format', 'json'));
    if (demo && config.services.web.environment.PFC_DEMO !== '2015') throw Error('Ambiente sem data de referência');
    if (!demo) config.services.web.environment.PFC_DEMO = '';
    delete config.volumes;
    delete config.services.db.volumes;
    config.services.db.tmpfs = ['/var/lib/mysql'];
    config.services.web.environment.PFC_URL = url.slice(0, -1);
    config.services.web.ports = ['127.0.0.1:12015:8080'];
    for (const servico of Object.values(config.services)) servico.restart = 'no';
    writeFileSync(arquivo, JSON.stringify(config));
    compose('up', '-d', '--build');
    await esperar();
}

function parar() {
    compose('down', '--rmi', 'local');
    rmSync(pasta, {recursive: true});
}

async function reiniciar() {
    compose('restart', 'web');
    await esperar();
}

function sql(consulta) {
    return compose('exec', '-T', 'db', 'sh', '-c',
        'MYSQL_PWD="$MYSQL_PASSWORD" mysql -N --default-character-set=utf8 -u pfc pfc -e "$1"',
        'mysql', consulta).trim();
}

function emails() {
    return JSON.parse(compose('exec', '-T', 'web', 'curl', '-fsS', 'http://mail:8025/api/v1/messages'));
}
module.exports = {url, iniciar, parar, reiniciar, sql, emails};

module.exports.mensagem = function mensagem(id) {
    return JSON.parse(compose('exec', '-T', 'web', 'curl', '-fsS', 'http://mail:8025/api/v1/message/' + id));
};
