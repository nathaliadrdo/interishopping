# InteriShopping: manual do usuário

Equipe E: Gabriela de Alencar Marin e Nathalia Dourado Luz · Sistemas para Dispositivos Móveis (PI5) · Prof. Me. Ozias G. Santos

O InteriShopping é um aplicativo Android para quem vende pelo WhatsApp (doces, artesanato, roupas, serviços). Ele reúne em um só lugar o catálogo de produtos, os pedidos, os clientes e o faturamento, e avisa o cliente pelo WhatsApp com a mensagem já escrita.

**Parte 1** explica como instalar e rodar no computador (servidor, banco, Android Studio e emulador). **Parte 2** explica tudo o que dá para fazer no aplicativo.

---

# Parte 1: instalar e rodar

## 1. O que é preciso

| Programa | Para quê |
|---|---|
| **XAMPP** | Apache (roda a API em PHP) e, se quiser, MySQL local |
| **Beekeeper Studio** | Conectar no banco e criar as tabelas |
| **Android Studio** | Compilar o app e rodar no emulador ou no celular |
| Banco MySQL | O da universidade (credenciais do professor) ou o MySQL do XAMPP |

O projeto no seu computador já está atualizado com o código final, em `Documentos\PI5\InteriShopping`:
- `app\` é o aplicativo Android.
- `backend\interishopping_api\` é a API em PHP com os arquivos `.sql`.
- `_versao_antiga_etapa3\` guarda a cópia de segurança da versão anterior. Não precisa abrir.

## 2. Servidor (XAMPP)

1. Abra o **XAMPP Control Panel** e clique em **Start** no **Apache**. Se for usar banco local, clique também em **Start** no **MySQL**.
2. Copie a pasta `backend\interishopping_api` para `C:\xampp\htdocs\`. O caminho final deve ser `C:\xampp\htdocs\interishopping_api\config.php`.
3. Dentro de `C:\xampp\htdocs\interishopping_api\`, copie `config.local.php.exemplo` e renomeie a cópia para `config.local.php`.
4. Abra `config.local.php` no Bloco de Notas e troque os valores `COLOQUE_...` pelos dados do banco:
   - **Banco da universidade:** host, porta, nome do banco, usuário e senha que o professor passou.
   - **Banco local do XAMPP:** host `127.0.0.1`, porta `3306`, banco `interishopping`, usuário `root`, senha vazia (`''`).

> O `config.local.php` tem a senha do banco. Não coloque esse arquivo no zip da entrega, em prints nem no GitHub.

## 3. Banco de dados (Beekeeper Studio)

1. Abra o Beekeeper e clique em **New Connection** > **MySQL**.
2. Preencha host, porta, usuário e senha (os mesmos do `config.local.php`) e clique em **Test** e depois em **Connect**.
3. **Só no banco local:** crie o banco, rodando `CREATE DATABASE interishopping CHARACTER SET utf8mb4;` e depois selecione-o.
4. **File > Open** > `schema.sql` > **Run** (ou Ctrl+Enter). Isso cria as tabelas `usuario`, `cliente`, `produto`, `pedido` e `item_pedido`.
   - **Se as tabelas já existiam antes desta versão:** rode também `migracao_etapa4.sql` uma única vez. Ele cria a coluna `token` usada no login; sem ela, nenhum login funciona.
5. **Opcional, para a demonstração:** depois de criar sua conta no app, rode `dados_exemplo.sql`. Ele cria produtos, clientes e pedidos de exemplo. Se o `id` da sua conta na tabela `usuario` não for 1, troque `SET @uid = 1;` no início do arquivo.

## 4. Testar a API no navegador

Abra `http://localhost/interishopping_api/ping.php`. Deve aparecer `"status":"ok"` com a lista de tabelas.

Se aparecer erro, o problema está no banco (credenciais, host ou tabelas). Resolva isso antes de abrir o app.

## 5. Android Studio

1. Abra o Android Studio e clique em **Open**. Escolha a pasta `Documentos\PI5\InteriShopping` (a que tem `settings.gradle.kts`).
2. Espere a barra de baixo terminar o **Gradle Sync**. Se aparecer a faixa amarela **Sync Now**, clique nela.
3. Confira o endereço da API em `app\src\main\java\com\example\interishopping\Api.kt`, procurando `BASE_URL`:
   - **Emulador:** `http://10.0.2.2/interishopping_api/` (já está assim; `10.0.2.2` é o seu PC visto de dentro do emulador).
   - **Celular de verdade:** `http://IP-DO-SEU-PC/interishopping_api/`. Descubra o IP com `ipconfig` no Prompt de Comando, na linha "Endereço IPv4". O celular precisa estar no mesmo Wi-Fi.

## 6. Emulador

### 6.1 Ligar a virtualização (uma vez só)

O emulador precisa da virtualização do processador.

1. Aperte a tecla Windows, digite **"Ativar ou desativar recursos do Windows"** e abra.
2. Marque **Plataforma do Hipervisor do Windows** e **Plataforma de Máquina Virtual** e clique em OK.
3. **Reinicie** o computador.
4. Se o emulador ainda disser que a virtualização está desligada, ative-a na **BIOS**. Ao ligar o PC, aperte a tecla da BIOS (geralmente F2, F10, F12 ou Del, conforme a marca). Procure **Intel Virtualization Technology (VT-x)** ou **SVM Mode / AMD-V**, deixe em **Enabled** e salve (F10).

Para conferir: Gerenciador de Tarefas > Desempenho > CPU deve mostrar **"Virtualização: Habilitado"**.

### 6.2 Criar o aparelho virtual

1. No Android Studio: **Tools > Device Manager** (ou o ícone de celular na lateral direita).
2. Clique em **+ > Create Virtual Device**, escolha **Pixel 6** e clique em **Next**.
3. Escolha uma imagem de sistema recente, por exemplo **Android 14** (clique na setinha de download se for preciso). Depois **Next > Finish**.
4. Clique no ▶ ao lado do aparelho e espere o Android ligar.

### 6.3 Rodar o app

1. Na barra de cima do Android Studio, deixe selecionados o módulo **app** e o aparelho **Pixel 6**.
2. Clique no botão verde **Run ▶** (ou Shift+F10).
3. O app abre na tela de **Login**.

Se a compilação falhar, a mensagem aparece na aba **Build**, embaixo. Copie o primeiro erro em vermelho e corrija a partir dele. Erros durante o uso aparecem na aba **Logcat**.

### 6.4 Rodar no celular (alternativa ao emulador)

1. No celular: **Configurações > Sobre o telefone** > toque 7 vezes em **Número da versão**.
2. Em **Opções do desenvolvedor**, ative **Depuração USB**.
3. Ligue o cabo no PC e aceite o aviso no celular.
4. Troque o `BASE_URL` pelo IP do PC (veja o passo 5), escolha o celular na barra de cima e clique em **Run ▶**.

Se o celular não alcançar o PC, libere o Apache no **Firewall do Windows** (Permitir um aplicativo > Apache HTTP Server, rede privada).

---

# Parte 2: usando o aplicativo

## 7. Mapa das telas

```
Login ──► Cadastro
  │
  ▼
Início (painel) ◄──────────── barra de navegação ────────────►
  │        Pedidos ──► Novo pedido ──► Revisar pedido
  │           └──► Detalhe do pedido ──► WhatsApp
  │        Catálogo ──► Novo / Editar produto
  │        Clientes ──► WhatsApp
  │        Perfil ──► Sair
```

A **barra de navegação** fica embaixo nas telas principais: **Início, Pedidos, Catálogo, Clientes e Perfil**. A aba em que você está aparece em verde. O botão "voltar" do celular sempre leva de volta ao Início.

## 8. Criar conta e entrar

**Cadastro** (na tela de login, toque em **Criar conta**):

| Campo | Regra |
|---|---|
| Nome | Obrigatório |
| E-mail | Formato válido, sem repetir outra conta |
| Telefone | DDD + 9 dígitos, começando com 9 (ex.: 11 98888-1111), sem repetir |
| Senha | Mínimo de 6 caracteres |

Cada campo com problema mostra o erro logo abaixo dele. Se o e-mail ou o telefone já estiverem cadastrados, o app avisa.

**Login:** entre com **e-mail ou telefone** e a senha. Se errar, aparece "e-mail/telefone ou senha inválidos". Por segurança, o app não diz qual dos dois está errado.

## 9. Início (painel)

Mostra como está o seu negócio:

- **Saudação** com seu nome. A bolinha com sua inicial leva ao Perfil.
- **Faturamento do mês**, somando **só os pedidos concluídos**, com a variação em relação ao mês anterior (ex.: "+12% vs. mês anterior").
- **Gráfico de barras dos últimos 7 dias:** faturamento por dia (só pedidos concluídos), com o valor em reais em cima de cada barra. A barra mais escura é o melhor dia.
- **Três cartões:** pedidos de hoje, pedidos a caminho e produtos com **estoque baixo** (menos de 5 unidades).
- **Gráfico de rosca:** quantos pedidos há em cada etapa (Pendente, Em produção, A caminho, Concluído), com quantidade e porcentagem na legenda. O número no centro é o total.

Os números se atualizam sempre que você volta para o Início.

## 10. Catálogo (produtos)

- **Grade de produtos** com nome, preço e **barra de estoque**. A barra fica verde normalmente e **vermelha quando restam menos de 5 unidades**.
- **Resumo no topo:** quantidade de produtos, total de itens em estoque e quantos estão com estoque baixo.
- **Buscar:** digite o nome e toque em pesquisar no teclado.
- **+ Novo produto:** nome (obrigatório), categoria (opcional), preço (aceita vírgula, ex.: 12,50) e estoque (número inteiro, 0 ou mais).
- **Editar:** abre o mesmo formulário já preenchido.
- **Excluir:** pede confirmação. O produto sai do catálogo, mas os pedidos antigos continuam com os dados dele.
- Se você tocar em voltar com o formulário alterado e sem salvar, o app pergunta **"Sair sem salvar?"**.

## 11. Pedidos

- **Lista em cartões:** número do pedido, cliente, resumo dos itens, total e o **selo de status** colorido (amarelo para Pendente, azul para Em produção, verde para A caminho e Concluído).
- **Filtros:** Todos, Pendente, Produção, A caminho e Concluído.
- **Busca** por nome do cliente ou número do pedido.
- **Avisar no WhatsApp** (no cartão): abre o WhatsApp do cliente com a mensagem do status atual pronta.
- **Tocar no cartão** abre o detalhe do pedido.
- **+ Novo pedido** fica no botão do canto inferior.

## 12. Novo pedido

1. Informe o **nome do cliente** e o **WhatsApp** (DDD + 9 dígitos). Se o telefone já existir, o cliente é reaproveitado; se não, é criado automaticamente.
2. Toque em **+ Adicionar item**, escolha o produto (só aparecem os que têm estoque) e informe a quantidade. Repetir o mesmo produto soma as quantidades. O **✕** remove um item.
3. Preencha **entrega** e **desconto** (opcionais) e escolha o **pagamento**: Pix, Dinheiro ou Cartão.
4. O **subtotal** e o **total** aparecem e se atualizam enquanto você preenche.
5. Toque em **Salvar pedido**. Abre a tela **"Revise o pedido"** com cliente, itens, entrega, desconto, pagamento e total.
   - **Confirmar e salvar** grava o pedido.
   - **Corrigir** volta para editar.

Ao salvar:
- o pedido entra como **Pendente**;
- o **estoque baixa sozinho**;
- o total oficial é calculado pelo servidor com os preços do cadastro.

Se não houver estoque suficiente, o app diz exatamente o problema, por exemplo: *"Estoque insuficiente de Bolo de cenoura: restam 2 unidade(s). Diminua a quantidade."* Nesse caso nada é gravado. Se você tentar sair com dados preenchidos, o app pergunta **"Sair sem salvar?"**.

## 13. Detalhe do pedido e WhatsApp

- **Cabeçalho:** cliente, telefone e número do pedido.
- **Andamento:** quatro etapas ligadas por uma linha. As concluídas têm um ✓ verde, a atual fica amarela e as próximas ficam vazias.
- **Itens** com quantidade e valor, além de entrega, desconto, pagamento e **total**.
- **Escolher status:** toque em Pendente, Em produção, A caminho ou Concluído.
  - A **mensagem para o cliente** logo abaixo muda na hora conforme o status escolhido.
  - **Atualizar status** grava a mudança, e o andamento avança.
- **Enviar pelo WhatsApp:** abre o WhatsApp na conversa do cliente com a mensagem escrita. Você confere e toca em enviar.
  - Só é possível enviar a mensagem de um status **já salvo**. Se você escolher outro status e ainda não tocou em **Atualizar status**, o botão fica desativado e o app avisa para salvar primeiro. Assim o cliente nunca recebe um aviso diferente do que está registrado.

Mensagens automáticas, uma por status:

| Status | Mensagem (exemplo) |
|---|---|
| Pendente | Olá, Carla! Recebemos seu pedido #12: Bolo de cenoura × 1. Total: R$ 78,00. Em breve avisamos o andamento. |
| Em produção | Olá, Carla! Seu pedido #12 já está em produção: … |
| A caminho | Olá, Carla! Seu pedido #12 saiu para entrega: … Agradecemos a compra! |
| Concluído | Olá, Carla! Seu pedido #12 foi concluído: … Agradecemos a preferência! |

> O app não envia a mensagem sozinho: ele abre o WhatsApp com o texto pronto, e quem envia é você. Não precisa de conta comercial. No emulador, que não tem WhatsApp, o link abre no navegador.

## 14. Clientes

- Lista de quem já comprou, com **número de pedidos** e **total gasto**.
- **Busca** por nome ou telefone.
- O botão **WhatsApp** abre a conversa com o cliente.
- Os clientes são criados automaticamente pelos pedidos, então não é preciso cadastrar antes.

## 15. Perfil

- Seu nome e o endereço do servidor que o app está usando, útil para conferir o `BASE_URL`.
- **Sair da conta:** volta para o login. Depois disso, o botão "voltar" não reabre o app logado.

## 16. Idiomas, modo escuro e acessibilidade

- **Idiomas:** o app segue o idioma do celular. Para trocar, vá em Configurações > Sistema > Idiomas e escolha **Português**, **English** ou **Español**. Todos os textos mudam, inclusive as mensagens do WhatsApp.
- **Modo escuro:** ative o tema escuro do celular, e o app troca as cores mantendo o contraste.
- **Fonte maior:** o app respeita o tamanho de fonte do celular (Configurações > Tela > Tamanho da fonte).
- **Leitor de tela (TalkBack):** gráficos e botões de ícone têm descrição falada.
- **Toque:** botões e itens têm área de toque de pelo menos 44 dp.
- **Erros:** cada campo mostra o próprio erro e como corrigir.

## 17. Melhorias feitas a partir dos testes com usuários

| Pedido dos usuários | O que mudou |
|---|---|
| Gráficos mais claros | Legenda explicativa nos dois gráficos, valor em cima das barras, porcentagem na rosca |
| Mensagens de erro mais específicas | Erro de estoque diz qual produto e quanto resta; mensagem própria para item não encontrado |
| Revisar o pedido antes de confirmar | Tela "Revise o pedido" antes de salvar |
| Voltar sem perder o que preencheu | Aviso "Sair sem salvar?" no novo pedido e no formulário de produto |
| Mais destaque em textos e ícones | Textos pequenos e barra de navegação maiores |

## 18. Problemas comuns

| O que aparece | Causa provável | Solução |
|---|---|---|
| "Sem conexão com o servidor" | Apache desligado, `BASE_URL` errado ou firewall | Ligue o Apache; teste `ping.php` no navegador do próprio aparelho; confira o IP |
| "Erro no servidor" | Credenciais do banco erradas ou tabelas não criadas | Abra `ping.php`; rode `schema.sql`; veja `C:\xampp\apache\logs\error.log` |
| Emulador não liga | Virtualização desligada | Siga o item 6.1 |
| WhatsApp não abre | Aparelho sem WhatsApp | Instale o WhatsApp ou teste no celular |
| Painel vazio | Ainda não há pedidos | Crie pedidos ou rode `dados_exemplo.sql` |
| Login não funciona logo após o cadastro | Conta criada em outro banco | Confira se o app e o Beekeeper usam o mesmo banco |

## 19. Limites desta versão

O WhatsApp abre com o texto pronto, mas o envio é manual (a API oficial do WhatsApp Business fica para uma versão futura). Também fica para uma versão futura a recuperação de senha. A conexão usa HTTP local (XAMPP); em produção seria HTTPS.
