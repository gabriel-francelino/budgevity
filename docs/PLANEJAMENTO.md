# Planejamento da reformulação

Decisões difíceis de reverter ficam em `.specs/STATE.md` (`AD-NNN`). Aqui entram as demais, em uma linha, e as adiadas.

## Etapas

- [x] Etapa 0. Diagnóstico — concluída
- [x] Etapa 1. Produto e escopo — concluída
- [x] Etapa 2. Arquitetura — concluída
- [x] Etapa 3. Backend — concluída
- [x] Etapa 4. Dados — concluída
- [x] Etapa 5. Segurança — concluída
- [ ] Etapa 6. API — em andamento
- [ ] Etapa 7. Inteligência artificial — pendente
- [ ] Etapa 8. Front-end — pendente
- [ ] Etapa 9. Qualidade, entrega e forma de trabalho — pendente
- [ ] Etapa 10. Roadmap — pendente
- [ ] Etapa 11. Configuração do Claude Code — pendente
- [ ] Etapa 12. Desenvolvimento (tlc-spec-driven) — pendente

## Decisões menores

- 0.1 (2026-12-23): versão atual congelada, sem manter funcionando. Tag local `v0-bootcamp` no commit 029acdf. Os modelos da OpenAI não serão trocados agora (TTS desliga em 06/01/2027, chat em 14/01, transcrição em 26/02).
- 0.2 (2026-12-23): recomeçar a base do zero neste repositório. Ver AD-001.
- 1.1 (2026-12-23): produto multiusuário com dados isolados. Ver AD-002.
- 1.2 (2026-12-23): foco do produto é registrar gastos sem atrito, com voz. Orçamento por categoria e entendimento dos gastos são evolução, e a v1 pode combinar o melhor das três ideias. O recorte exato sai na decisão 1.3.
- 1.3 (2026-12-23): v1 = cadastro e login; registrar gasto por voz ou texto com confirmação antes de gravar; editar e excluir; listar com filtros por data e categoria; categorias; resumo mensal por categoria; orçamento mensal ("gastou X de Y", sem alertas; forma na 4.8); perguntas em linguagem natural sobre os gastos, com números calculados pelo código. A visão final do produto é a versão completa (opção C).
- 1.5 (2026-12-23): público inicial são pessoas no Brasil, com produto em português do Brasil. Internacionalização é objetivo futuro: preparar o terreno sem implementar. Ver AD-003.
- 1.4 (2026-12-23): nome do produto é **Budgevity**, em inglês e usado em repositório, pacote e interface. TalkBudget e Budgetly foram descartados por já existirem como apps. A busca na web não achou nenhum produto chamado Budgevity, mas ela não cobre registro de marca: antes de publicar, fazer a busca no INPI e checar domínio e lojas. Se houver conflito, o nome é trocado.

- 2.1 (2026-12-23): monólito modular, com ferramentas da IA como adaptador e MCP como adaptador futuro. Ver AD-004.
- 2.2 (2026-12-23): hexagonal por módulo com DDD pragmático. Ver AD-005.
- 2.3 (2026-12-23): quatro módulos (`identity`, `spending`, `budgeting`, `assistant`). Ver AD-006.
- 3.1 (2026-12-23): Java 25, Spring Boot 4.2.x e Spring AI 2.1.x. Ver AD-007.
- 3.2 (2026-12-23): build com Gradle e Kotlin DSL (`build.gradle.kts`). Maven e Groovy DSL descartados. Versões do Gradle e dos plugins: confirmar nas docs atuais ao criar o esqueleto.
- 3.3 (2026-12-23): fronteiras verificadas com Spring Modulith (entre módulos: ciclos, acesso a tipo interno, `allowedDependencies`) mais ArchUnit (regras internas, como domínio sem Spring nem JPA). Só Modulith, só ArchUnit e revisão manual descartados. O ArchUnit pode entrar só na primeira fatia com domínio de verdade. Convenção: módulo = pacote logo abaixo do pacote raiz, API pública no pacote base.
- 3.4 (2026-12-23): Lombok mantido só em `infrastructure/persistence` (entidades JPA), sem `@Data` em entidade. Domínio sem Lombok. `record` para DTOs e onde fizer sentido (como `Money`). Sem Lombok em todo o código e sem Lombok nenhum descartados.
- 3.5 (2026-12-23): mapeamento manual entre entidade, domínio e DTO, com um teste por mapper. MapStruct descartado; reavaliar se os mappers passarem de uns 10 e virarem repetição pura.
- 3.6 (2026-12-23): `groupId` e pacote raiz `com.budgevity` (módulos em `com.budgevity.identity`, `spending`, `budgeting` e `assistant`). Se o nome do produto mudar (1.4), o rename é mecânico e o Modulith acusa o que ficar para trás.
- 3.7 (2026-12-23): esqueleto enxuto. Entram agora: web, validation, data-jpa (sem banco nem driver), Modulith (core e testes), ArchUnit, Lombok (só persistência) e starter-test. Cada biblioteca restante entra com a decisão da sua etapa: banco, driver, Flyway e `docker-compose` (4), Security (5), springdoc e formato de erro (6), Spring AI e starter da OpenAI (7), Testcontainers e Actuator (9). Obs.: o `data-jpa` sem driver não sobe a aplicação; o primeiro esqueleto pode adiar o starter até a etapa 4.
- 4.1 (2026-12-23): PostgreSQL em container no desenvolvimento. Ver AD-008.
- 4.2 (2026-12-23): schema versionado com Flyway em SQL puro (`db/migration`, `V<n>__nome.sql`), com `spring.jpa.hibernate.ddl-auto=validate`. Liquibase e `ddl-auto=update` descartados. Dependências: `spring-boot-starter-flyway` e `flyway-database-postgresql` (entram com o banco, na primeira fatia).
- 4.3 (2026-12-23): dinheiro como `BIGINT` em unidade menor mais `CHAR(3)` de moeda ISO. O `Money` do núcleo compartilhado é `record Money(long amountMinor, Currency currency)` e oferece cálculo em `BigDecimal` (percentuais, divisões) com arredondamento explícito. Detalha a AD-003. `NUMERIC` com `BigDecimal` em tudo descartado (contradiria a AD-003); pesquisado em Stripe, PostgreSQL e JSR 354.
- 4.4 (2026-12-23): dia do gasto como `DATE` (`occurred_on`, `LocalDate`, no calendário do usuário); criação e alteração como `TIMESTAMPTZ` (`created_at`, `updated_at`, `Instant`). `TIMESTAMPTZ` para tudo descartado; hora do gasto pode entrar depois por migration. `Clock` injetado para os testes fixarem a data. Detalha a AD-003.
- 4.5 (2026-12-23): `UUID` v7 com tipos fortes no domínio. Ver AD-009.
- 4.6 (2026-12-23): categorias sempre do usuário, copiadas da lista padrão no cadastro; v1 com criar, renomear, inativar e mover lançamentos (revisto na 4.10). Ver AD-010. Acrescenta o CRUD de categorias ao escopo da 1.3.
- 4.7 (2026-12-23): receitas entram na v1, com tabela `transactions` e `kind`. Ver AD-011. Atualiza a 1.3 (a v1 passa a incluir receitas e saldo no resumo mensal) e renomeia o módulo `spending` para `transactions`. Receitas recorrentes, metas e importação de extrato seguem fora.
- 4.8 (2026-12-24): orçamento do mês com total, meta de gastos opcional e divisão opcional por categoria. Ver AD-012. Atualiza a 1.3.
- 4.9 (2026-12-24): exclusão de verdade (`DELETE`) para lançamentos e orçamentos (categorias são inativadas, ver 4.10), sempre com confirmação que mostra o item exato, inclusive quando pedida à IA (que só exclui lançamentos, ver 5.8). Marcar como excluído (`deleted_at`) e tabela de histórico descartados; lixeira pode entrar depois por migration. Exclusão da conta: etapa 5.
- 4.10 (2026-12-24): chaves estrangeiras compostas com `user_id`, também entre módulos (como `(user_id, category_id, kind)`), para o banco recusar mistura de dados entre usuários; o código também confere o dono. Chaves só dentro do módulo e chaves simples descartadas. Categoria não é apagada, só inativada, com mover lançamentos opcional: ver AD-010. Row Level Security: avaliar na etapa 5.
- 5.1 (2026-12-24): sessão no PostgreSQL com cookie `HttpOnly`, sem JWT na v1. Ver AD-013.
- 5.2 (2026-12-24): entrada na v1 por e-mail e senha, com confirmação de e-mail para ativar a conta e recuperação de senha por link de uso único e curta duração (trocar a senha encerra todas as sessões). A credencial fica separada dos dados do usuário, para aceitar senha, provedor externo ou ambos; contas nunca são unidas só pelo e-mail sem confirmação. Google já na v1 e só Google descartados. Acrescenta confirmação e recuperação ao escopo da 1.3. No desenvolvimento, caixa de e-mail falsa local.
- 5.3 (2026-12-24): senha com hash Argon2id (algoritmo gravado junto do hash, para poder trocar depois), de 15 a 128 caracteres, com espaços e acentos, sem regras de composição nem troca periódica. No cadastro e na troca, bloqueio de senhas vazadas via Have I Been Pwned (só os 5 primeiros caracteres de um hash da senha saem do sistema), com lista local de senhas comuns se o serviço cair. A tela permite colar, usar gerenciador e mostrar a senha. Mínimo de 8 e bcrypt com regras de composição descartados (NIST SP 800-63B-4 e OWASP). Biblioteca do Argon2id: escolher na fatia, após consultar as docs.
- 5.4 (2026-12-24): isolamento por `UserId` obrigatório no código mais Row Level Security nas tabelas financeiras; sem perfil de administrador na v1. Ver AD-014.
- 5.5 (2026-12-24): segredos em variáveis de ambiente, com `.env` local fora do Git e `.env.example` versionado só com nomes e valores fictícios. Sem valor padrão: faltando um segredo, a aplicação não sobe e diz o nome. Chaves diferentes para desenvolvimento e produção, com limite de gasto na OpenAI se a conta permitir. Logs nunca registram segredos, senhas, cookies, áudio nem o texto falado. Se vazar, trocar a chave primeiro. Cofre de segredos e segredos criptografados no repositório descartados.
- 5.6 (2026-12-24): limites de abuso com contadores no PostgreSQL, atrás de uma interface para permitir a troca por Redis no futuro. Valores iniciais, em configuração: login com 5 falhas seguidas por conta gera espera de 1 minuto, que dobra até 15, sem bloqueio permanente; 3 e-mails por hora por endereço em cadastro, confirmação e recuperação; limite por IP em ambos (valor a definir na fatia); IA e voz com 50 pedidos por dia por usuário, áudio de até 60 segundos e texto de até 500 caracteres; teto diário de gasto com IA no sistema, que pausa a IA e mantém o registro manual. Excesso responde 429 com o tempo de espera. Login, cadastro e recuperação não revelam se o e-mail existe. Sem CAPTCHA na v1. Contadores em memória e Redis já na v1 descartados. Candidato: Bucket4j (suporte ao Boot 4.2 a confirmar na fatia; senão, tabela própria).
- 5.7 (2026-12-24): exclusão da conta imediata e definitiva, com senha pedida de novo, oferta de baixar os dados antes, encerramento das sessões e e-mail de confirmação. Exportação de lançamentos, categorias e orçamentos entra na v1 (acrescenta à 1.3). Áudio nunca é gravado, e a transcrição não é guardada, só o lançamento confirmado. À OpenAI vai o mínimo, sem nome nem e-mail, com `store=false`. Aviso de privacidade no cadastro e consentimento antes do primeiro uso de voz ou IA; quem recusa usa o registro manual. Desativar com prazo de 7 dias e anonimizar descartados.
- 5.8 (2026-12-24): a IA serve só para operações financeiras. Pode registrar, alterar e excluir lançamentos, sempre com confirmação; resumir e responder perguntas, com números calculados pelo código; consultar categorias e orçamentos; e criar uma categoria quando não existir uma adequada, também com confirmação. Só pela tela: renomear, inativar e reativar categorias, mover lançamentos em lote, criar, alterar e excluir orçamentos, conta, senha, perfil, privacidade e exportação. O bloqueio é no código: a IA não recebe ferramentas de configuração. Restringe o alcance da IA na AD-010, na AD-012 e na 4.9. IA alterando orçamento e IA sem acesso a categorias e orçamentos descartados.

## Adiadas

- Repositório único ou separados para back-end e front-end, e fluxo de branches: etapa 9. A direção de front-end separado já foi declarada e entra na etapa 8.

- Metas de economia (a meta mensal de gastos entrou na 4.8), gastos e receitas recorrentes, importação de extrato, alertas e famílias ou grupos: ficam fora da v1 (as receitas entraram na 4.7), mas fazem parte da visão final. Retomar ao montar as fases posteriores do roadmap (etapa 10). Na etapa 4, modelar o banco para recebê-los sem refazer.
- Login com Google (primeiro candidato após a v1): retomar no roadmap (etapa 10).
- Serviço de envio de e-mail em produção: etapa 9.
- Ferramenta que procura segredos antes do commit e no CI: etapas 9 e 11. Local dos segredos em produção (painel da hospedagem): etapa 9.
- Redis para os contadores de limite (e, se fizer sentido, sessões e cache): retomar quando houver mais de uma instância ou o PostgreSQL pesar; entra como fase posterior no roadmap (etapa 10).
- Cota de IA e valor do teto diário: revisar com o custo real dos modelos na etapa 7.
- Revisão jurídica do aviso de privacidade e da transferência internacional de dados (LGPD): antes de abrir ao público.
- Prazo de expiração dos backups, que define quando os dados de uma conta excluída somem de vez: etapa 9.

## Direções declaradas, ainda sem decisão

- Backend como microsserviço com arquitetura bem definida (etapa 2).
- Front-end separado do backend (etapa 8).
- Tela própria de orçamento, com o orçamento atual e a relação de gastos; em mês sem orçamento, botões para cadastrar um novo ou usar o do mês anterior (etapa 8).
- Preferência por `UUID` como identificador (etapa 4).
- Avaliar MCPs e skills de apoio, como Context7 e Chrome DevTools (etapas 3, 8 e 11).
