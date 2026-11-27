# InteriShopping: passo a passo da evolução do aplicativo

Equipe E: Gabriela de Alencar Marin e Nathalia Dourado Luz. Disciplina Sistemas para Dispositivos Móveis (PI5), Prof. Me. Ozias G. Santos. Tema: ODS 8, trabalho decente e crescimento econômico (microempreendedores que vendem pelo WhatsApp).

Este documento conta, em ordem, como o app saiu da ideia até a versão atual (v2), o que mudou em cada fase, em quais arquivos e como conferir. Onde algo não foi executado, está dito.

## Visão geral das fases

| Fase | Foco | Resultado |
|---|---|---|
| Etapa 1 | Ideia, público, guia de estilo | Problema, personas, cores, fontes, telas planejadas |
| Etapa 2 | Protótipo, validações, modelo de dados | Telas, regras de validação, modelo de 5 tabelas |
| Etapa 3 | Código real: API, banco, CRUD, i18n, acessibilidade | Login, cadastro, catálogo (CRUD) com API PHP e MySQL |
| v2, fase A | Back-end completo de pedidos | Pedidos, clientes, painel, status, baixa de estoque |
| v2, fase B | Integração com WhatsApp | Mensagem pronta por status, abertura por link `wa.me` |
| v2, fase C | Novo design e gráficos | Início com gráficos, navegação inferior, cartões, detalhe do pedido |
| v2, fase D | Configuração e entrega | `config.local.php`, `ping.php`, dados de exemplo, documentação |

## Etapa 1: ideia e identidade

- **Problema:** quem vende por WhatsApp (doces, artesanato, serviços) anota pedido em caderno ou em conversas soltas, perde controle de estoque e de quem já pagou.
- **Solução:** app simples para registrar pedido, acompanhar o status e avisar o cliente.
- **Guia de estilo** (vira `colors.xml`): verde-pinheiro `#14503F`, açafrão `#F4B23E`, menta `#DDF3E6`, névoa `#F6F8F5`, tinta `#1B2420`. Fontes planejadas: Bricolage Grotesque (títulos) e Figtree (texto).
- **Por que importa depois:** todas as telas da v2 reutilizam essas cores; mudar uma cor em um lugar muda o app inteiro.

## Etapa 2: protótipo, regras e dados

- **Validações definidas** (viraram o objeto `Validar` em `Api.kt` e as mesmas regras em PHP): telefone = DDD + 9 dígitos; valor monetário >= 0, aceitando vírgula ou ponto; campos obrigatórios com mensagem clara.
- **Modelo de dados:** `usuario`, `cliente`, `produto`, `pedido`, `item_pedido` (arquivo `schema.sql`). Decisões: senha só como hash; `ativo` para exclusão lógica; `status` como ENUM de 4 valores; `preco_unitario` copiado para `item_pedido` (se o preço do produto mudar depois, pedidos antigos não mudam).
- **Como conferir:** abrir `schema.sql` no Beekeeper e ver o diagrama de tabelas.

## Etapa 3: primeira versão funcional

1. **Back-end:** `config.php` (conexão PDO), `cadastro.php`, `login.php`, `produtos.php`, `incluir_produto.php`, `editar_produto.php`, `deletar_produto.php`.
2. **App:** `LoginActivity`, `CadastroActivity`, `ProdutosActivity` (lista), `ProdutoFormActivity` (incluir/editar), `ProdutoAdapter`, tudo ligado por Retrofit em `Api.kt`.
3. **Internacionalização:** textos em `values` (português), `values-en`, `values-es`.
4. **Acessibilidade:** modo escuro (`values-night`), áreas de toque de 44 dp, erro em cada campo, `contentDescription`, contrastes calculados (WCAG).
5. **Segurança básica:** consultas preparadas (PDO) contra injeção de SQL; senha com `password_hash`; cada consulta filtra por `usuario_id`.
6. **Limitação conhecida:** a API confia no `usuario_id` enviado pelo app. Em produção seria trocado por token (JWT).

## v2, fase A: pedidos, clientes e painel (back-end)

Objetivo: o pedido deixar de ser só tela e passar a ser gravado no banco.

| Passo | O que foi feito | Arquivo |
|---|---|---|
| A1 | Ajustes no banco: telefone único por vendedor no cliente; índices por data e status no pedido | `schema.sql` |
| A2 | Funções de apoio: `usuario_id_get`, `STATUS_PEDIDO`, `so_digitos`, `telefone_ok` | `config.php` |
| A3 | **Criar pedido em transação:** reaproveita ou cria o cliente pelo telefone; trava as linhas de produto (`FOR UPDATE`); recusa estoque insuficiente (409); calcula o total no servidor; grava pedido e itens; baixa o estoque; se algo falhar, desfaz tudo (rollback) | `criar_pedido.php` |
| A4 | Listar pedidos com filtro por status e busca por cliente/código | `pedidos.php` |
| A5 | Detalhe do pedido com itens (404 se o pedido não for do usuário) | `pedido.php` |
| A6 | Atualizar status (só valores do ENUM) | `atualizar_status.php` |
| A7 | Listar clientes com nº de pedidos e total gasto | `clientes.php` |
| A8 | Painel: faturamento do mês e do anterior, pedidos de hoje, a caminho, estoque baixo, pedidos por status, vendas dos últimos 7 dias | `dashboard.php` |

**Decisão de projeto:** o app **não envia o total**. Ele envia ids e quantidades; o servidor consulta os preços no banco. Assim, ninguém altera o preço adulterando a requisição.

## v2, fase B: integração com o WhatsApp

- **Escolha:** link `https://wa.me/55<telefone>?text=<mensagem>` aberto com `Intent.ACTION_VIEW`.
- **Vantagens:** não exige conta comercial nem chave de API nem permissão extra no manifesto; o vendedor revisa a mensagem e toca em enviar (o envio é feito por ele, não pelo app).
- **Limite:** o app não sabe se a mensagem foi realmente enviada nem recebe respostas. A **API oficial do WhatsApp Business (Meta Cloud API)** permitiria envio automático e recebimento, mas exige conta Business verificada, número dedicado, modelos de mensagem aprovados e um servidor com HTTPS. Fica como evolução futura, não está implementada.
- **Código:** `Whatsapp.kt` (`Whats.abrir`, `StatusPedido`, `montarMensagem`). Os 4 modelos de mensagem ficam em `strings.xml` (`msgw_*`), nos 3 idiomas, com os campos nome, número do pedido, itens e total.

## v2, fase C: novo design e gráficos

Primeiro foi feita uma **prévia de design** (Início, Pedidos, Catálogo, Detalhe) para aprovar o visual. Depois ela foi traduzida para Android.

| Passo | O que foi feito | Arquivos |
|---|---|---|
| C1 | Cores novas (verde-médio, azuis, âmbar de texto), com versão escura | `colors.xml` (claro e night) |
| C2 | Ícones vetoriais e formas: cabeçalho de base arredondada, selos de status, avatar, bolinha de legenda | `res/drawable/*` |
| C3 | Estilos reutilizáveis: item da barra inferior, título de cabeçalho, linha de legenda | `themes.xml` |
| C4 | Barra de navegação inferior compartilhada | `include_nav.xml`, `Nav.kt` |
| C5 | Gráficos desenhados em Canvas: barras, rosca, andamento do pedido | `ChartViews.kt` |
| C6 | Tela **Início** com faturamento, barras da semana, 3 cartões e rosca | `activity_inicio.xml`, `InicioActivity.kt` |
| C7 | **Pedidos** com chips de filtro, busca, cards e botão "Avisar no WhatsApp" | `activity_pedidos.xml`, `item_pedido.xml`, `PedidosActivity.kt`, `PedidoAdapter.kt` |
| C8 | **Novo pedido** com itens dinâmicos, entrega, desconto, pagamento e total estimado | `activity_novo_pedido.xml`, `NovoPedidoActivity.kt` |
| C9 | **Detalhe do pedido** com andamento, itens, escolha de status e prévia da mensagem | `activity_pedido_detalhe.xml`, `PedidoDetalheActivity.kt` |
| C10 | **Clientes** e **Perfil** | `ClientesActivity.kt`, `PerfilActivity.kt` e layouts |
| C11 | **Catálogo** em grade com barra de estoque | `ProdutosActivity.kt`, `ProdutoAdapter.kt`, `item_produto.xml` |
| C12 | Após o login o app abre o Início; novas telas registradas no manifesto | `LoginActivity.kt`, `AndroidManifest.xml` |
| C13 | Textos novos (66 chaves) em português, inglês e espanhol | `strings.xml` x3 |

**Por que Canvas e não uma biblioteca de gráficos:** menos dependência, menos tamanho de app e o aluno entende cada linha. A desvantagem é não ter animação nem toque nos gráficos.

## v2, fase D: configuração e entrega

- `config.local.php` (copiado de `config.local.php.exemplo`) guarda as credenciais reais fora do código versionado. Ordem de prioridade: `config.local.php`, depois variáveis de ambiente `IS_DB_*`, depois os valores de exemplo.
- `ping.php` testa a conexão com o banco pelo navegador.
- `dados_exemplo.sql` (opcional) cria dados fictícios para a demonstração.
- `README_INSTALACAO.md` traz o passo a passo com XAMPP e Beekeeper e uma tabela de testes.

## Como conferir cada fase (resumo)

| Fase | Verificação |
|---|---|
| Banco | Beekeeper: 5 tabelas existem; `ping.php` lista as tabelas |
| API | Abrir as URLs de teste do README no navegador |
| Pedido | Salvar pedido e ver `pedido`, `item_pedido` e o `estoque` mudarem no Beekeeper |
| WhatsApp | Tocar em "Enviar pelo WhatsApp": o app abre com o texto pronto |
| Design | Comparar as telas do app com a prévia de design |

## O que ainda não está feito

Bloqueio após tentativas de login erradas; recuperação de senha; envio automático pela API oficial do WhatsApp; fontes Bricolage Grotesque e Figtree dentro do app (usa a fonte padrão do Android); logotipo; testes automatizados; execução e prints reais das telas novas (dependem de rodar o app).

## Etapa 4: melhorias a partir dos testes com usuários

Os testes (3 stakeholders com SUS e 10 pessoas com escala Likert) apontaram cinco pontos. Cada um virou uma mudança no código:

| O que os usuários disseram | O que foi feito | Arquivos |
|---|---|---|
| "Os gráficos precisariam de legenda mais clara" / "não explicaram os totais" | Texto explicativo abaixo do gráfico de barras e da rosca; valor em reais em cima de cada barra; porcentagem em cada item da legenda | `activity_inicio.xml`, `ChartViews.kt`, `InicioActivity.kt` |
| "Gostaria de mensagens mais específicas ao errar" | A API informa o produto e o estoque disponível; o app mostra "Estoque insuficiente de Bolo: restam 2 unidade(s)"; erro 404 ganhou mensagem própria | `criar_pedido.php`, `Api.kt` |
| "Queria revisar um pedido antes de confirmar" | Antes de salvar, abre a tela "Revise o pedido" com cliente, itens, entrega, desconto, pagamento e total; botões "Confirmar e salvar" e "Corrigir" | `NovoPedidoActivity.kt` |
| "Queria voltar sem perder o que preenchi" | Ao voltar (seta ou botão do aparelho) com dados preenchidos, o app pergunta "Sair sem salvar?" | `NovoPedidoActivity.kt`, `ProdutoFormActivity.kt` |
| "Textos e ícones poderiam ter mais destaque" | Textos pequenos passaram de 12sp para 13sp, inclusive na barra de navegação | layouts e `themes.xml` |

Todos os textos novos existem em português, inglês e espanhol.

## Etapa 4: correções da revisão de qualidade (QA)

| Defeito encontrado | Correção | Arquivos |
|---|---|---|
| A API confiava no `usuario_id` enviado: qualquer um lia ou alterava dados de outro usuário | Login gera um token aleatório; o banco guarda só o hash; todas as rotas identificam o usuário pelo cabeçalho `X-Auth-Token` e respondem 401 se ele for inválido; o app envia o token automaticamente e volta ao login se a sessão expirar | `config.php`, `login.php`, `produtos.php`, `schema.sql`, `migracao_etapa4.sql`, `Api.kt`, `LoginActivity.kt` |
| O mesmo produto repetido no pedido burlava a checagem de estoque | Quantidades do mesmo produto são somadas antes de validar | `criar_pedido.php` |
| Toque duplo em "Salvar pedido" podia gravar o pedido duas vezes | Botão desativado enquanto a revisão está aberta | `NovoPedidoActivity.kt` |
| Gráfico da semana dependia do fuso do PHP | Os dias são calculados a partir da data do banco | `dashboard.php` |
| Android 15+ desenha por baixo das barras do sistema | Todas as telas aplicam o espaço das barras (`ajustarBarrasDoSistema`) | `Nav.kt` e Activities |
| "Cadastre produtos" aparecia antes de o catálogo carregar | O catálogo é carregado (ou recarregado) antes de abrir a lista | `NovoPedidoActivity.kt` |
| "← Pedidos" fixo, sem tradução | Texto movido para `strings.xml` nos 3 idiomas | `activity_pedido_detalhe.xml`, `strings.xml` |
| Resposta fora do formato aparecia como "Sem conexão" | Mensagem própria; avisos do PHP não são mais impressos na resposta | `Api.kt`, `config.php` |
| Valores acima do limite do banco davam "Erro no servidor" | Limites validados (preço/entrega/desconto até 99.999.999,99; estoque até 1.000.000; categoria até 60 letras) | `config.php`, `incluir_produto.php`, `editar_produto.php`, `criar_pedido.php`, `Api.kt`, `ProdutoFormActivity.kt` |

### Regras de negócio confirmadas pela equipe
| Regra | Implementação |
|---|---|
| O WhatsApp só envia a mensagem de um status já salvo | "Enviar pelo WhatsApp" fica desativado enquanto o status escolhido difere do salvo, com aviso para tocar em "Atualizar status" (`PedidoDetalheActivity.kt`, `activity_pedido_detalhe.xml`) |
| O faturamento conta só pedidos concluídos | Faturamento do mês, do mês anterior e o gráfico dos 7 dias filtram `status = 'finalizado'` (`dashboard.php`); textos do Início ajustados nos 3 idiomas |

### Correção N1 (2ª revisão de QA)
| Defeito | Correção | Arquivo |
|---|---|---|
| Girar a tela, trocar o tema ou o idioma durante um novo pedido apagava os itens adicionados | Os itens (produto, preço e quantidade) são guardados em `onSaveInstanceState` e restaurados quando a tela é recriada; os totais são recalculados | `NovoPedidoActivity.kt` |

### Correções após rodar no emulador (Android 17)

Ao executar o app no emulador com a API local, a equipe encontrou e corrigiu:

1. **Telefone sem formatação** no detalhe e na revisão do pedido: novo `Validar.telefoneFormatado`, que mostra `(11) 98888-1111`.
2. **Rótulos do andamento cortados** ("Pendente" e "Concluído"): o `StatusStepperView` agora calcula a margem lateral pela largura do maior rótulo.
3. **Botões lilás**: o tema passou a definir `colorSecondaryContainer` (menta) e `colorOnSecondaryContainer` (verde), deixando botões tonais e chips na cor da marca.
4. **Preço como "6.00"** ao editar produto: novo `Validar.valorEdicao`, que mostra `6,00`.
5. **"Entrega: R$: R$ 0,00"** duplicado na revisão do pedido: as linhas de entrega, desconto e pagamento usam as strings de recurso corretas.
6. **App sem acesso à API no Android 17**: com `targetSdk 37` o sistema bloqueia a rede local (10.0.2.2). O `targetSdk` voltou para 36.
