# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Visão geral

API Spring Boot 4.1 (Java 25, Gradle) de controle financeiro por voz: recebe áudio, transcreve (Whisper), usa um LLM com *tool calling* para registrar/consultar transações e pode devolver a resposta em áudio (TTS). Usa Spring AI `2.0.0-M4` (milestone) com OpenAI, Spring Data JPA + MySQL e Lombok.

## Comandos

- Rodar a aplicação: `./gradlew bootRun` — o `spring-boot-docker-compose` (`developmentOnly`) sobe automaticamente o MySQL definido em `compose.yml` (porta 3306, db `transaction`, user/senha `app`/`app`). Requer Docker em execução.
- Build: `./gradlew build`
- Todos os testes: `./gradlew test`
- Um teste: `./gradlew test --tests "dio.budgeting.ToolCallingIT"` (ou `...ToolCallingIT.nomeDoMetodo`)
- Variável obrigatória: `OPENAI_API_KEY` (lida em `application.properties`). Os testes `*IT` chamam a OpenAI de verdade e só rodam se `OPENAI_API_KEY` estiver definida (`@EnabledIfEnvironmentVariable`); os áudios de teste estão em `src/test/resources/audio/`.

## Arquitetura

Pacote raiz `dio.budgeting`, com camadas estilo hexagonal em `domain` / `application` / `infrastructure`:

- `domain`: `Transaction`, `Category`, `TransactionId` e a porta `TransactionRepository` (sem dependência de JPA).
- `application`: casos de uso (`PersistTransactionUseCase`, `ListTransactionsByCategoryUseCase`) com `input`/`output` próprios. Esses use cases são `@Service` **e também expostos ao LLM** via `@Tool` do Spring AI — a mesma classe serve de tool para o modelo e de serviço para o controller HTTP. Ao mudar a assinatura ou o `description` de um `@Tool`, o comportamento do modelo muda.
- `infrastructure/http`: `TransactionController` + DTOs `request`/`response`.
- `infrastructure/persistence`: `TransactionEntity` (com `from`/`toDomain`), `TransactionEntityRepository` (Spring Data) e `JpaTransactionRepository`, que implementa a porta do domínio convertendo entidade ↔ domínio.

Fora dessas camadas, direto em `dio.budgeting`, ficam controllers "de laboratório" sob `/api` que expõem os modelos do Spring AI: `/chat` (`ChatClient`), `ChatModelController`, `/transcribe` (`TranscriptionModel`, multipart `file`) e `/sinthesize` (`TextToSpeechModel`, retorna `audio/mp3`). O fluxo voz → transação → resposta em áudio é composto a partir deles.

Configuração de IA em `src/main/resources/application.properties` (chat `gpt-4o-mini`, transcrição `whisper-1` em pt com prompt de contexto financeiro, TTS `gpt-4o-mini-tts`). O prompt de sistema do assistente fica em `src/main/resources/prompts/system-message.st`. Schema do banco é gerado por `spring.jpa.hibernate.ddl-auto=update` (sem migrations).

## Notas

- Código, prompts e mensagens de commit são em português (commits no estilo `feat: ...`).
- O diretório `Claude outputs/` e `build/`, `.gradle/` não fazem parte do código-fonte.
