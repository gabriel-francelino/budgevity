# Planejamento da reformulação

Decisões difíceis de reverter ficam em `.specs/STATE.md` (`AD-NNN`). Aqui entram as demais, em uma linha, e as adiadas.

## Etapas

- [x] Etapa 0. Diagnóstico — concluída
- [x] Etapa 1. Produto e escopo — concluída
- [x] Etapa 2. Arquitetura — concluída
- [x] Etapa 3. Backend — concluída
- [x] Etapa 4. Dados — concluída
- [ ] Etapa 5. Segurança — em andamento
- [ ] Etapa 6. API — pendente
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
- 4.9 (2026-12-24): exclusão de verdade (`DELETE`) para lançamentos e orçamentos (categorias são inativadas, ver 4.10), sempre com confirmação que mostra o item exato, inclusive quando pedida à IA. Marcar como excluído (`deleted_at`) e tabela de histórico descartados; lixeira pode entrar depois por migration. Exclusão da conta: etapa 5.
- 4.10 (2026-12-24): chaves estrangeiras compostas com `user_id`, também entre módulos (como `(user_id, category_id, kind)`), para o banco recusar mistura de dados entre usuários; o código também confere o dono. Chaves só dentro do módulo e chaves simples descartadas. Categoria não é apagada, só inativada, com mover lançamentos opcional: ver AD-010. Row Level Security: avaliar na etapa 5.

## Adiadas

- Repositório único ou separados para back-end e front-end, e fluxo de branches: etapa 9. A direção de front-end separado já foi declarada e entra na etapa 8.

- Metas de economia (a meta mensal de gastos entrou na 4.8), gastos e receitas recorrentes, importação de extrato, alertas e famílias ou grupos: ficam fora da v1 (as receitas entraram na 4.7), mas fazem parte da visão final. Retomar ao montar as fases posteriores do roadmap (etapa 10). Na etapa 4, modelar o banco para recebê-los sem refazer.

## Direções declaradas, ainda sem decisão

- Backend como microsserviço com arquitetura bem definida (etapa 2).
- Front-end separado do backend (etapa 8).
- Tela própria de orçamento, com o orçamento atual e a relação de gastos; em mês sem orçamento, botões para cadastrar um novo ou usar o do mês anterior (etapa 8).
- Preferência por `UUID` como identificador (etapa 4).
- Avaliar MCPs e skills de apoio, como Context7 e Chrome DevTools (etapas 3, 8 e 11).
