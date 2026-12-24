# STATE

## Decisions

### AD-001
- **Decision**: Recomeçar a base do projeto do zero no mesmo repositório; o código atual fica preservado na tag `v0-bootcamp`.
- **Reason**: O código atual é uma demonstração do Spring AI com domínio de 4 campos, e as decisões das etapas 1 a 9 vão substituir quase tudo. Um esqueleto limpo nasce das decisões em vez de herdar problemas já conhecidos.
- **Trade-off**: Descartadas "evoluir o código atual" (refatoração constante, histórico misturado) e "repositório novo" (perde o histórico de commits). Custo aceito: cerca de uma fatia a mais antes de ter algo rodando. Reaproveitáveis: `compose.yml`, o prompt de transcrição em português e o desenho do fluxo de voz.
- **Scope**: Todo o projeto. O repositório do front-end será decidido nas etapas 8 e 9.
- **Date**: 2026-12-23
- **Status**: active

### AD-002
- **Decision**: Produto multiusuário: cada usuário tem conta própria e acessa apenas os seus dados. O dono do dado é sempre uma entidade (não um texto solto), para permitir grupos ou famílias no futuro.
- **Reason**: Autenticação, autorização e isolamento de dados são o diferencial esperado de um portfólio backend, e a LGPD passa a ser relevante de verdade.
- **Trade-off**: Descartados "usuário único sem login" (muda todos os dados e consultas depois) e "famílias desde o início" (papéis, convites e visibilidade ampliam demais a primeira versão). Custo aceito: mais trabalho na v1 (cadastro, login, isolamento).
- **Scope**: Dados, segurança, API e IA (as tools do LLM também respeitam o usuário).
- **Date**: 2026-12-23
- **Status**: active

### AD-003
- **Decision**: Preparar o terreno para internacionalização sem implementá-la na v1: dinheiro guardado em unidade menor com código de moeda ISO; datas em UTC com fuso e idioma (`pt-BR`) no perfil do usuário; erros da API como códigos estáveis, sem texto traduzido; categorias identificadas por chave; textos do front-end sempre via biblioteca de i18n; idioma de transcrição, prompts e respostas da IA como parâmetros.
- **Reason**: O público inicial é o Brasil, mas a visão final inclui outros países. Essas escolhas custam pouco agora e evitam migração de dados e reescrita de textos e prompts depois.
- **Trade-off**: Descartado "ignorar internacionalização por enquanto", que é mais simples agora, mas obriga a migrar todos os valores e a refazer textos e prompts. Custo aceito: um campo de moeda e de idioma a mais, e disciplina nos textos. Multi-idioma, multi-moeda e regras legais por país ficam fora da v1.
- **Scope**: Dados (etapa 4), API (etapa 6), IA (etapa 7) e front-end (etapa 8).
- **Date**: 2026-12-23
- **Status**: active

### AD-004
- **Decision**: Monólito modular: um serviço e um deploy, com módulos de fronteira rígida (usuários, gastos, orçamento, IA e voz). Cada módulo só usa a interface pública dos outros, verificada por teste automático. As ferramentas do LLM são um adaptador fino sobre os use cases, nunca anotações neles, e o módulo de IA e voz chama o núcleo por uma interface. Um servidor MCP será acrescentado depois como mais um adaptador de entrada, sem mexer nos use cases.
- **Reason**: Uma pessoa desenvolve, a v1 é pequena e registrar um gasto precisa de uma transação única no banco. Fronteiras rígidas deixam a extração do módulo de IA como um serviço separado, ou como servidor MCP, barata quando houver motivo.
- **Trade-off**: Descartados "dois serviços desde já" (autenticação entre serviços, dois deploys e gravação atravessando a rede, cedo demais) e "microsserviços completos" (infraestrutura excessiva e risco de não terminar). Custo aceito: o portfólio mostra distribuição só como possibilidade, e as fronteiras dependem de disciplina e de testes.
- **Scope**: Todos os módulos e a estrutura de pacotes. Um servidor MCP e a extração do módulo de IA entram no roadmap como fatias futuras.
- **Date**: 2026-12-23
- **Status**: active

### AD-005
- **Decision**: Cada módulo segue arquitetura hexagonal com DDD pragmático: `domain`, `application` e `infrastructure`. O domínio é rico só onde há regra de negócio (como `Money` e o orçamento) e não conhece Spring nem JPA. Só ganha porta (interface) o que o domínio precisa, como repositórios. Módulos que são só CRUD ficam simples.
- **Reason**: Mantém o que o código atual tinha de bom (domínio isolado, repositório como porta) e acrescenta o que faltava, que é regra no domínio, testável sem Spring nem banco. Encaixa com o adaptador de ferramentas da IA e com a extração futura (`AD-004`).
- **Trade-off**: Descartados fatias verticais (a regra se mistura com acesso a dados), DDD completo (cerimônia sem retorno num domínio pequeno) e camadas clássicas (regra espalhada em services, o problema do código atual). Custo aceito: mais classes que o necessário em módulos simples.
- **Scope**: Todos os módulos. Identificadores (`UUID` ou tipos fortes) ficam para a etapa 4.
- **Date**: 2026-12-23
- **Status**: active

### AD-006
- **Decision**: Quatro módulos: `identity` (usuários, cadastro, login, perfil com idioma e fuso), `transactions` (gastos, receitas e categorias; chamava-se `spending` até a `AD-011`), `budgeting` (orçamento mensal por categoria e resumo mensal) e `assistant` (voz, IA, perguntas em linguagem natural e adaptador de ferramentas). Dependências permitidas: `budgeting` usa `transactions`; `assistant` usa `transactions` e `budgeting`; todos usam `identity` apenas para saber quem é o usuário. Existe um núcleo compartilhado mínimo (`Money`, identificador de usuário), sem regra de negócio. Ninguém depende de `assistant`.
- **Reason**: O corte segue os conceitos do produto e deixa o `assistant` como folha da árvore de dependências, o formato que a extração futura como serviço ou servidor MCP pede (`AD-004`).
- **Trade-off**: Descartados três módulos (`finance` juntando gastos e orçamento cresce demais e é caro de dividir depois) e corte mais fino com categorias e resumos separados (cerimônia sem retorno na v1). Custo aceito: o resumo mensal em `budgeting` depende de `transactions`, e essa fronteira precisa ser bem definida.
- **Scope**: Estrutura de pacotes, testes de fronteira, API, modelo de dados e IA. As categorias ficam em `transactions` (decidido na etapa 4, `AD-010`).
- **Date**: 2026-12-23
- **Status**: active

### AD-007
- **Decision**: Stack em Java 25 (LTS mais recente), Spring Boot 4.2.x e Spring AI 2.1.x, com o Spring Modulith 2.2.x como candidato às fronteiras (ainda a confirmar). Os patches exatos serão verificados nas docs atuais via Context7 antes de entrarem no build.
- **Reason**: Projeto novo, sem migração a pagar. A linha mais recente evita migrar logo no início, o Spring AI 2.1 exige o Boot 4.2 e traz o suporte MCP mais novo, útil ao adaptador planejado em `AD-004`.
- **Trade-off**: Descartados Boot 4.1 com Spring AI 2.0 (uma linha atrás, suporte termina antes e a migração depois mexe na API de IA) e Java 21 (sem ganho, já que o Boot 4.2 aceita o 25). Custo aceito: versões lançadas em novembro de 2026, com menos material publicado e risco de bugs iniciais.
- **Scope**: Todo o back-end. Ferramenta de build e bibliotecas ficam nas decisões 3.2 e 3.3.
- **Date**: 2026-12-23
- **Status**: active
### AD-008
- **Decision**: Banco de dados PostgreSQL, rodando em container no desenvolvimento via `compose.yml`.
- **Reason**: Tipo `uuid` nativo (preferência declarada por `UUID`), Row Level Security como camada opcional de isolamento por usuário (`AD-002`), tipos de data com fuso (`AD-003`) e mais opções de hospedagem gratuita ou barata para portfólio.
- **Trade-off**: Descartados MySQL (já conhecido e com compose pronto, mas sem `uuid` nativo, sem Row Level Security e com menos hospedagem) e H2 ou SQLite embarcado (não servem para multiusuário real, e testar em banco diferente do real esconde bugs). Custo aceito: ajustar o `compose.yml` e sair do banco já conhecido.
- **Scope**: Persistência de todos os módulos, versionamento do schema, testes de integração e deploy.
- **Date**: 2026-12-23
- **Status**: active
### AD-009
- **Decision**: Identificadores como `UUID` versão 7 (coluna `uuid` no PostgreSQL), gerados pela aplicação para o domínio já nascer com o id (o `DEFAULT uuidv7()` do banco fica só como reserva). No Java, tipos fortes por entidade (`UserId`, `TransactionId`, `CategoryId`), como `record` que envolve o `UUID`.
- **Reason**: O `UUID` não é adivinhável, o que importa num sistema multiusuário (`AD-002`), e o v7 mantém o índice da chave primária eficiente. Os tipos fortes fazem o compilador acusar ids trocados, risco real nas ferramentas do LLM, que recebem vários ids. Completa a `AD-005`.
- **Trade-off**: Descartados `UUID` v4 (índice fragmenta, sem ganho), `UUID` cru no Java (aceita ids trocados sem erro) e id sequencial (adivinhável, contra a preferência declarada). Custo aceito: um `record` por entidade, conversão nos mappers e uma biblioteca pequena para gerar o v7 (a escolher no esqueleto, após consultar a documentação), já que o Java 25 não traz gerador.
- **Scope**: Todas as entidades, o schema, a API e as ferramentas da IA.
- **Date**: 2026-12-23
- **Status**: active
### AD-010
- **Decision**: Categorias são sempre do usuário. Ao criar a conta, ele recebe uma cópia da lista padrão do sistema, e cada categoria guarda a chave de origem (como `groceries`, ou nula se criada por ele) para tradução (`AD-003`) e para o LLM reconhecê-la mesmo renomeada. Na v1 o usuário pode criar, renomear, inativar e reativar categorias, e mover lançamentos entre elas. Categoria nunca é apagada (exceto na exclusão da conta, etapa 5). Inativar (`inactivated_at`) vale daqui em diante: ela sai das opções para novos lançamentos, inclusive na IA, e os antigos continuam nela. Mover é opcional, só para categoria ativa do mesmo tipo, com confirmação que mostra a quantidade. O tipo da categoria não muda. No orçamento (`AD-012`), a parte da categoria inativa vale até o fim do mês da inativação e depois aparece como "não distribuído". As categorias ficam no módulo `transactions` (`AD-006`, renomeado na `AD-011`). Cada categoria tem um tipo (gasto ou receita), e a lista padrão copiada no cadastro traz as duas (`AD-011`).
- **Reason**: Atende o pedido de editar as categorias existentes sem alterar o que outros usuários veem, mantém o isolamento da `AD-002` e dá ao LLM sempre a lista do próprio usuário. Um único CRUD cobre o que o sistema entrega e o que o usuário cria.
- **Trade-off**: Descartadas linhas compartilhadas com tabela de ajustes por usuário (toda consulta combina duas tabelas, complexidade sem ganho na v1), categorias fixas do sistema (não atendem o pedido), apagar categorias (perde histórico) e exigir mover os lançamentos antes de inativar (reescreve o passado e é difícil de desfazer). Custo aceito: categoria padrão nova no futuro exige migration que a copie para os usuários existentes, e categorias inativas continuam aparecendo nos meses antigos. Ciclo de vida revisto em 2026-12-24 (decisão 4.10).
- **Scope**: Módulos `transactions` e `identity` (cópia no cadastro), banco, API, ferramentas da IA e roadmap (CRUD de categorias entra na v1).
- **Date**: 2026-12-23
- **Status**: active
### AD-011
- **Decision**: Receitas entram na v1. Uma tabela `transactions` guarda gastos e receitas, com coluna `kind` (`EXPENSE` ou `INCOME`); `amount_minor` é sempre positivo e o `kind` dá o sinal. Cada categoria tem um tipo (`kind`), e o banco garante que a transação use categoria do mesmo tipo, com chave estrangeira composta `(category_id, kind)`. Orçamento mensal só considera gastos (forma definida na `AD-012`). O resumo mensal traz receitas, gastos e saldo. O módulo `spending` passa a se chamar `transactions`, e a data do lançamento é `occurred_on` (`DATE`). Receitas recorrentes, metas e importação de extrato continuam fora da v1.
- **Reason**: Com receitas na v1, tabelas separadas teriam quase as mesmas colunas e o saldo exigiria juntar as duas. Uma tabela com `kind` evita a duplicação, e a chave composta impede no banco um gasto em categoria de receita.
- **Trade-off**: Descartadas tabela só de gastos com receitas em outra tabela ou módulo (duplicação e saldo entre módulos) e adiar receitas (o usuário pediu na v1). Custo aceito: escopo maior da v1 (cadastro, resumo e voz com os dois tipos), regras exclusivas de gasto (orçamento) filtram por `kind`, e o rename do módulo mexe nas decisões `AD-006` e `AD-010`.
- **Scope**: Escopo da v1 (1.3), módulos, schema, API, IA (etapa 7) e roadmap.
- **Date**: 2026-12-23
- **Status**: active
- **Amends**: `AD-006` (nome do módulo) e `AD-010` (categorias com tipo); atualiza a decisão 1.3 de `docs/PLANEJAMENTO.md`.

### AD-012
- **Decision**: O orçamento é do mês, com um valor total (limite), uma meta de gastos opcional (alvo, nunca maior que o total) e divisão opcional entre categorias de gasto. Tabelas `monthly_budgets` (usuário, mês, total, meta, repetir) e `budget_allocations` (parte de cada categoria). A soma das partes não passa do total, e a sobra aparece como "não distribuído". Vale o orçamento cadastrado para o mês; sem ele, o mais recente anterior marcado como "repetir"; sem nenhum, o usuário cadastra um novo ou copia o do mês anterior. Ao alterar um orçamento que se repete, o usuário escolhe entre "só este mês" (o padrão volta a valer no mês seguinte) e "este mês e os próximos" (passa a ser o novo padrão); nos dois casos os meses passados não mudam.
- **Reason**: É o fluxo pedido pelo dono do produto: quem quer simplicidade informa só o total. A regra de vigência preserva o histórico, dispensa tarefa agendada e permite um mês diferente sem afetar o que se repete.
- **Trade-off**: Descartados um valor fixo por categoria (alterar reescreve o passado), uma linha por categoria e mês (exige cópia mensal), valor por categoria com mês de início (não tem total do mês) e tratar o orçamento como dinheiro disponível (repetiria as receitas). Custo aceito: duas tabelas, a regra de vigência no domínio e escopo um pouco maior na v1.
- **Scope**: Módulo `budgeting`, schema, API, ferramentas da IA e tela de orçamento (etapa 8).
- **Date**: 2026-12-24
- **Status**: active
- **Amends**: `AD-011` (orçamento só por categoria) e a decisão 1.3 de `docs/PLANEJAMENTO.md`.

### AD-013
- **Decision**: Autenticação por sessão guardada no PostgreSQL (Spring Session JDBC), com cookie `HttpOnly`, `Secure` e `SameSite` que leva só um código aleatório. Nenhum JWT na v1. Com proteção CSRF, troca do código no login e encerramento de uma ou de todas as sessões do usuário. Qualquer forma de entrar termina na mesma sessão e no mesmo `UserId` interno, que nunca é o e-mail nem o id de um provedor externo.
- **Reason**: O dono do produto não quer token de acesso visível nas requisições do navegador e quer a autenticação bem estruturada já na v1. Com um só backend (`AD-004`), a sessão dá ao navegador a mesma proteção de um BFF, com revogação imediata e menos código próprio. Deixa aberta a entrada futura de um provedor de identidade ao lado do login direto.
- **Trade-off**: Descartados JWT curto com refresh token, com o access token em memória ou em cookie (o JWT aparece no inspecionar, e emissão, rotação e revogação seriam código próprio), BFF separado com JWT (mais um componente, contra a `AD-004`) e provedor de identidade já na v1 (mais um serviço para operar). Custo aceito: proteção CSRF, uma consulta ao banco por pedido, e front-end e API no mesmo domínio principal ou atrás de um proxy. JWT pode entrar depois só para app móvel ou servidor MCP.
- **Scope**: Módulo `identity`, schema, API (etapa 6), front-end (etapa 8) e deploy (etapa 9).
- **Date**: 2026-12-24
- **Status**: active

### AD-014
- **Decision**: Isolamento em duas barreiras. No código, todo acesso a dados financeiros exige `UserId`, que vem sempre da sessão (`AD-013`), nunca da URL, do corpo do pedido ou do LLM. No banco, Row Level Security nas tabelas dos módulos `transactions` e `budgeting`, com o usuário informado por configuração local da transação; sem usuário informado, nenhuma linha aparece. As tabelas de `identity` ficam fora do RLS. Dois usuários de banco: um só para migrations e outro, sem privilégios especiais, para a aplicação. Item de outro usuário responde 404. A v1 tem um só papel, sem administrador.
- **Reason**: São dados financeiros de vários usuários (`AD-002`), e um `where` esquecido vazaria dados. As chaves compostas (4.10) impedem gravar dados misturados, mas não ler dados alheios. Ativar o RLS com o banco vazio custa menos do que depois.
- **Trade-off**: Descartados isolamento só no código (um esquecimento vira vazamento) e filtro automático do Hibernate com `@TenantId` (pouco visível; cobertura de SQL nativo não confirmada na documentação). Custo aceito: dois usuários de banco, configuração a cada transação e risco de dados "sumirem" por erro de configuração. Superusuário e, por padrão, o dono da tabela ignoram o RLS, por isso a aplicação não pode usar nenhum dos dois.
- **Scope**: Schema e migrations, repositórios, API, ferramentas da IA, `compose.yml`, deploy e testes (dois usuários tentando ler, alterar e excluir dados um do outro, e um teste que prova o RLS sem `where`).
- **Date**: 2026-12-24
- **Status**: active

## Handoff

- **Feature**: nenhuma (etapas 0 a 11 de decisões do projeto)
- **Phase / Slice**: Etapa 6 - API, a iniciar (etapas 0 a 5 concluídas)
- **Completed**: skill tlc-spec-driven instalada, `docs/PLANEJAMENTO.md`, `.specs/STATE.md`, `/continuar`, decisões até a 5.8 registradas em `docs/PLANEJAMENTO.md`
- **In-progress** (file:line): none
- **Next step**: etapa 6 (API), decisão 6.1: convenções e versionamento; depois formato de erro, paginação, documentação (OpenAPI) e endpoints
- **Blockers**: none
- **Uncommitted files**: `.agents/`, `.claude/` e `Claude outputs/` não versionados. Etapas 0 a 5 commitadas, sem push
- **Branch**: main
