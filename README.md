# dio-budgeting-ai

Projeto final do módulo **05 - Spring AI** do Bootcamp Santander / DIO:
uma API de orçamento que processa comandos de voz usando Spring AI.

## Arquitetura (DDD em camadas)

```
src/main/java/dio/budgeting/
├── domain/            -> regras de negócio puras (Transaction, TransactionType, TransactionId, TransactionRepository)
├── application/        -> use cases usados tanto pelo REST quanto pelas Tools de IA
└── infrastructure/
    ├── persistence/     -> adapters JPA (implementa a porta TransactionRepository)
    ├── web/             -> controllers REST
    └── ai/               -> BudgetingTools (@Tool) e VoiceCommandService (transcrição, chat, TTS)
```

## Fluxo principal

1. Cliente envia um arquivo de áudio para `POST /api/voice-commands`.
2. `OpenAiAudioTranscriptionModel` transcreve o áudio em texto.
3. O `ChatClient` interpreta o texto e decide qual `@Tool` de `BudgetingTools` chamar
   (registrar transação, listar transações, consultar saldo).
4. O use case correspondente executa a regra de negócio e persiste/consulta via JPA.
5. A resposta final em texto é convertida em áudio (`OpenAiAudioSpeechModel`) e devolvida ao cliente.

## Como rodar no IntelliJ

1. **File > Open** e selecione a pasta `dio-budgeting-ai` (o `build.gradle` na raiz).
2. Aguarde o Gradle baixar as dependências.
3. Configure a variável de ambiente com sua chave da OpenAI antes de rodar:
   - Run/Debug Configurations > Environment variables > `OPENAI_API_KEY=sua_chave_aqui`
   - Ou, no terminal: `export OPENAI_API_KEY="sua_chave_aqui"`
4. Rode a classe `BudgetingApplication` (botão verde ▶) ou `./gradlew bootRun`.
5. A API sobe em `http://localhost:8080`.

## Endpoints

- `POST /api/transactions` — cria uma transação manualmente (JSON: description, amount, type)
- `GET /api/transactions` — lista transações (filtro opcional `?type=INCOME|EXPENSE`)
- `GET /api/transactions/balance` — saldo atual
- `POST /api/voice-commands` — envia um arquivo de áudio (`multipart/form-data`, campo `audio`) e recebe um MP3 de resposta

## Rodando os testes

```
./gradlew test
```

## Observação

Sem uma `OPENAI_API_KEY` válida configurada, a aplicação sobe normalmente e os
endpoints REST tradicionais (`/api/transactions`) funcionam; apenas o endpoint
`/api/voice-commands` (que depende dos modelos da OpenAI) vai falhar.
