# Guia do PFC

Os exemplos da [demonstração](../README.md) usam 15 de dezembro de 2015 como referência. Na instalação comum, o PFC usa a data de hoje.

## Docker Compose com Podman

Se você usa o Podman Desktop e o comando `docker context ls` mostra o contexto `podman-Podman`, pode executar o Compose nesse contexto. No terminal em que vai iniciar o PFC ou rodar os testes, use

```sh
export DOCKER_CONTEXT=podman-Podman DOCKER_BUILDKIT=0
```

## Versão 1.1

### Acesso e perfil

Em **Meu perfil**, confirme a senha atual para atualizar seus dados. O login continua fixo. Preencha os dois campos de nova senha apenas para alterá-la. A troca de senha exige novo login nas outras sessões.

Use **Esqueceu sua senha?** com o login e o e-mail do cadastro. A resposta da tela é a mesma para dados válidos e inválidos. No ambiente local, o Mailpit captura as mensagens. Para ler a última mensagem de recuperação da Marina, execute este comando com Python 3 na pasta do projeto.

```sh
python3 docker/ultimo-email.py --demo marina@example.test
```

Abra no navegador o endereço que aparecer no terminal. Cada link vale por 30 minutos e só pode ser usado uma vez. Um novo pedido substitui o anterior. Para consultar outra conta na instalação comum, omita `--demo` e substitua o e-mail. O endereço de retorno vem de `PFC_URL` no Compose.

### Transferências e séries

- Para transferir dinheiro, selecione a origem no menu lateral e abra **Transferência**. As duas contas precisam pertencer ao mesmo usuário. A saída e a entrada são gravadas na mesma transação e alteram os saldos individuais. Ficam fora dos totais de receitas, despesas e orçamentos. Para corrigir uma transferência, exclua o par pelo extrato de uma das contas e cadastre novamente.
- Em **Lançamento**, a modalidade **Único** preserva o lançamento de 2014. **Repetir valor mensal** gera o mesmo valor a cada mês. **Parcelar total** divide o valor informado e distribui os centavos restantes nas primeiras parcelas. Uma compra de R$ 10,00 em três vezes gera R$ 3,34, R$ 3,33 e R$ 3,33.
- A quantidade vai de 2 a 120 meses, incluindo o primeiro. O dia original volta a valer depois dos meses curtos. As ocorrências são geradas de uma vez e ficam independentes para edição ou exclusão.
- Filtre a lista por datas inclusivas, categoria, parte da descrição e valores mínimo e máximo. Informe valores positivos, tanto para receitas quanto para despesas. **Filtrar** com todos os campos vazios exibe o histórico completo. **Limpar** volta ao intervalo padrão. O saldo de cada linha inclui os movimentos anteriores ocultos pelo filtro.

## Versão 1.2

### Agenda e orçamento

- Para acompanhar um vencimento, marque **Em aberto até confirmar na Agenda** ao criar o lançamento ou a série. A data informada é o vencimento. Itens em aberto não alteram o saldo realizado. Sem a marcação, o lançamento entra no saldo automaticamente na data informada, como na versão original.
- Em **Agenda**, clique na quantidade de movimentos de um dia para ver seus detalhes. **Todas as pendências** reúne vencimentos de todos os meses da conta ativa. Para confirmar a baixa, informe a data efetiva até hoje e clique em **Pagar** ou **Receber**. O extrato considera a data efetiva e o calendário preserva o vencimento. **Reabrir** desfaz a baixa.
- Em **Orçamento**, escolha o mês e defina o limite por categoria de despesa da conta ativa. Salvar outra vez substitui o limite daquela categoria. A comparação considera os gastos realizados diretamente na categoria. Cada subcategoria pode ter um limite próprio. Remover o limite preserva os lançamentos.
- **Conta** mostra o saldo inicial e o saldo de hoje de cada conta. O consolidado soma todas as contas do usuário e exclui pendências e movimentos futuros.
- Em **Lançamento**, use **Parâmetros do Relatório** para gerar PDF ou Excel XLS. O intervalo do relatório é independente do filtro da lista. **Extrato** inclui transferências e lançamentos automáticos do período. **Por categoria** agrupa receitas e despesas e exclui transferências. **Em aberto** lista pendências por vencimento. Os dois primeiros excluem pendências.

Veja exemplos com dados fictícios nas telas de [lançamentos](telas/lancamento.png), [agenda](telas/agenda.png) e [orçamento](telas/orcamento.png).

## Gráficos

A tela **Principal** exibe os oito movimentos mais recentes e os oito próximos. O resumo considera o mês inteiro até a data de referência e mostra as receitas e as despesas desse período. O resultado é a diferença entre os dois valores. O saldo inclui o saldo inicial e todos os movimentos da conta até a data indicada, inclusive os de meses anteriores.

Em **Ver gráficos** ou no menu **Gráficos**, use as setas para mudar de mês ou digite `MM/AAAA` e clique em **Consultar**. O seletor de conta mantém o mês consultado. Cada barra de categoria indica a participação no total de receitas ou no total de despesas. O histórico usa uma escala comum para comparar os valores dos seis meses que terminam no mês escolhido.

Marque **Incluir lançamentos futuros** e clique em **Consultar** para projetar o saldo até o fim do mês atual ou de um mês futuro. A projeção inclui os lançamentos previstos e todas as pendências até a data de corte, inclusive as vencidas. O resultado do mês inclui só os movimentos daquele mês. **Mês atual** retorna ao período de hoje e desmarca essa opção.

## Regras de uso

- No cadastro, o login deve ter de 5 a 15 caracteres. Use letras minúsculas, números, ponto ou sublinhado. Na edição administrativa, o login é fixo. Deixe os dois campos de senha vazios para manter a atual.
- Para desativar ou reativar um usuário, use a coluna **Ativo**. O administrador não pode excluir, desativar ou retirar as permissões da própria conta. Um usuário desativado perde o acesso na próxima requisição.
- A conta favorita é a primeira a abrir no próximo login. O seletor lateral troca a conta em uso. Se você mudar de conta em outra aba, confira a seleção antes de salvar.
- O PFC mantém pelo menos uma conta por usuário. Para excluir uma categoria, primeiro mova ou exclua as subcategorias. Usuários, contas e categorias com lançamentos ficam protegidos contra exclusão.
- Informe um valor positivo com até duas casas decimais. A categoria determina o sinal. Ao mover uma categoria entre despesas e receitas, confira os saldos, pois as subcategorias e os lançamentos existentes também passam a usar o novo sinal.
- Por padrão, a tela **Lançamento** exibe a partir de um mês atrás. Os movimentos anteriores já compõem o saldo. Para consultá-los, use o filtro ou o relatório.
- Os cálculos usam valores decimais. A coluna de saldo inicial continua em `FLOAT` por compatibilidade com a base de 2014. O formulário recusa saldos que perderiam centavos nessa conversão.

## Atualizar uma base da versão 1.0

Antes de atualizar uma instalação existente, guarde uma cópia dos fontes e um dump do banco em local privado. O dump antigo pode conter senhas em texto simples. Com o MySQL em execução, use um arquivo novo para cada backup.

```sh
umask 077
docker compose exec -T db sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysqldump --single-transaction --no-tablespaces --skip-lock-tables -u pfc pfc' > "$HOME/pfc-$(date +%Y%m%d-%H%M%S).sql"
docker compose up -d --build --no-deps web
```

Na inicialização, o Hibernate adiciona os campos de recuperação, a versão da senha, os campos de vencimento, pendência e transferência e a tabela de orçamentos. O PFC converte as senhas antigas com jBCrypt 0.4 e marca os usuários migrados. Os logins e as senhas de acesso continuam os mesmos. A versão de 2014 não entende esses hashes. Para voltar à versão original, restaure juntos o código e o banco anteriores em um ambiente separado.

## Acesso administrativo

O usuário `marina` da demonstração já possui o menu **Administrativo**. Na instalação comum, novos cadastros recebem somente a permissão de usuário. Para tornar administrador um usuário local de teste, substitua o login e o e-mail abaixo pelos do cadastro. Depois, entre novamente.

```sh
docker compose exec -T db sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -u pfc pfc' <<'SQL'
INSERT IGNORE INTO usuario_permissao (usuario, permissao)
SELECT codigoUsuario, 'ROLE_ADMINISTRADOR' FROM usuario
WHERE loginUsuario = 'admin' AND emailUsuario = 'admin@example.test';
SQL
```
