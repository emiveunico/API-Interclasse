# API Interclasse ETEC

API REST do interclasse de final de ano (Java 17, Servlets, Gson e SQLite). Estrutura MVC: **controller → dao → model**.

## 1. Como rodar

Requisitos: JDK 17+ e Maven 3.8+.

```
mvn tomcat7:run
```

- API em `http://localhost:8082/api/` (teste rápido: `GET http://localhost:8082/api/`).
- O banco `interclasse.db` (SQLite) é criado sozinho na primeira requisição, com tabelas e dados iniciais.
- Para começar do zero: pare o servidor, apague o `interclasse.db` e suba de novo.
- Mensagens `GRAVE ... module-info.class` no terminal do Tomcat 7 são inofensivas.

## 2. Estrutura

```
src/main/java/com/example/
├── controller/   Servlets (rotas). BaseController = classe-mãe (trata erros e despacha GET/POST/PUT/PATCH/DELETE)
│                 CrudController = esqueleto genérico de CRUD (Time, Turma e Modalidade usam)
├── dao/          SQL (PreparedStatement). Interface Dao<T, ID> com os 5 métodos CRUD
├── model/        Entidades (POJOs) = tabelas
├── service/      ClassificacaoService (cálculo da tabela de classificação)
├── filter/       CorsFilter, AutenticacaoFilter, OrganizadorFilter
├── exception/    ApiException (erro com status HTTP)
└── util/         Conexao, JsonUtil, SessaoUtil, SenhaUtil, Validador, RotaUtil, CsvUtil
src/main/webapp/WEB-INF/web.xml   mapeia URL -> controller e define a ordem dos filtros
```

Fluxo: `Request → CorsFilter → AutenticacaoFilter → OrganizadorFilter → Controller → DAO → banco` e a resposta volta em JSON.

> **Novo controller?** Declare `<servlet>` e `<servlet-mapping>` no `web.xml` (o projeto não usa anotações).

## 3. Login e permissões

Login por **sessão** (cookie `JSESSIONID`). Senha guardada como hash (PBKDF2 com sal). A chave mestra padrão é `ETEC-INTERCLASSE-2026`.

| Quem | Pode |
| --- | --- |
| Sem login | só `GET /api/` e `/api/auth/*` (demais rotas: `401`) |
| `PARTICIPANTE` | ler (GET) tudo e inscrever time (`POST /inscricoes`) |
| `ORGANIZADOR` | tudo: criar, alterar, apagar, confirmar inscrição, atualizar placar, finalizar partida |

Toda rota de escrita (POST/PUT/PATCH/DELETE) é só de organizador, exceto `/auth/*` e `POST /inscricoes`.
Cada recurso também responde em `/api/admin/<recurso>` (só organizador): ex. `POST /api/admin/times`.
Participante tentando escrever: `403 {"erro":"acesso restrito a organizadores"}`.

## 4. Rotas

Todas em `/api`. "L" = qualquer usuário logado, "O" = organizador.

| Método | Rota | Acesso | Corpo / parâmetros |
| --- | --- | --- | --- |
| GET | `/` | livre | teste rápido |
| POST | `/auth/registrar` | livre | `{nome, email, senha}` (senha: mínimo 6 caracteres) |
| POST | `/auth/registrar-organizador` | chave mestra | `{nome, email, senha, chaveMestra}` |
| POST | `/auth/login` | livre | `{email, senha}` |
| POST | `/auth/logout` | L | – |
| GET | `/auth/me` | L | – |
| GET | `/times` | L | `?id=` opcional |
| POST / PUT / DELETE | `/times` | O | `{nome, cor, responsavel, contato}` · `?id=` em PUT e DELETE |
| GET | `/turmas` | L | `?id=` opcional |
| POST / PUT / DELETE | `/turmas` | O | `{nome, curso, ano}` · `?id=` em PUT e DELETE |
| GET | `/modalidades` | L | `?id=` opcional |
| POST / PUT / DELETE | `/modalidades` | O | `{nome, ativo}` (ativo 1/0 ativa/desativa) · `?id=` |
| GET | `/inscricoes` | L | `?id=` `?modalidadeId=` `?timeId=` `?status=` |
| POST | `/inscricoes` | L | `{timeId, modalidadeId}` → nasce `PENDENTE` |
| PUT | `/inscricoes?id=1` | O | `{status: "CONFIRMADA" ou "NEGADA"}` |
| DELETE | `/inscricoes?id=1` | O | cancela (se o time não tiver partidas) |
| GET | `/partidas` | L | `?id=` `?modalidadeId=` `?status=` `?data=yyyy-MM-dd` |
| POST | `/partidas` | O | `{modalidadeId, timeAId, timeBId, data?, hora?, local?, fase?}` |
| PUT / PATCH | `/partidas?id=1` | O | `{placarA, placarB, data, hora, local, fase, status}` (só o que enviar muda) |
| POST | `/partidas?id=1&acao=finalizar` | O | finaliza (também aceita `?id=1/finalizar`) |
| DELETE | `/partidas?id=1` | O | só se não estiver finalizada |
| GET | `/configuracao` | L | `?chave=` opcional |
| PUT | `/configuracao?chave=PONTOS_VITORIA` | O | `{valor: "2"}` |
| GET | `/classificacao?modalidadeId=1` | L | `&formato=csv` baixa em CSV (bônus 17) |

## 5. Regras de negócio

- Time em **no máximo 1 modalidade por vez** (inscrição `PENDENTE` ou `CONFIRMADA`; `NEGADA` libera o time). O banco também garante isso (índice único parcial).
- Inscrição nasce `PENDENTE`; só o organizador decide, e só uma vez (`PENDENTE → CONFIRMADA/NEGADA`).
- Modalidade inativa (`ativo = 0`) não recebe inscrições nem partidas novas.
- Partida só entre **dois times diferentes, confirmados na mesma modalidade**.
- Placar só muda enquanto a partida **não** está `FINALIZADA`.
- Se `PERMITE_EMPATE = 0`, partida empatada **não** pode ser finalizada (`409`).
- Classificação (só partidas `FINALIZADAS`): pontos (`PONTOS_VITORIA`/`PONTOS_EMPATE`/`PONTOS_DERROTA`) → vitórias → saldo de gols → nome (ordem alfabética). Todos os times confirmados aparecem, mesmo sem jogos.

## 6. Respostas e erros

- Sucesso: o objeto/lista em JSON, status `200`.
- Erro: `{"erro": "mensagem"}` com `400` (dado inválido), `401` (sem login), `403` (sem permissão), `404` (não existe), `405` (método não permitido), `409` (conflito com as regras).
- Datas `yyyy-MM-dd`; hora `HH:mm`. Mensagens sem acento de propósito (evita caracteres quebrados no terminal do Windows).

## 7. Exemplos (PowerShell do Windows)

No PowerShell use `curl.exe --%` (o `--%` protege as aspas do JSON). No Linux/Mac: `curl` sem o `--%`.
`-c cookies.txt` salva a sessão e `-b cookies.txt` usa a sessão salva.

```
# cadastra organizador e faz login
curl.exe --% -X POST http://localhost:8082/api/auth/registrar-organizador -H "Content-Type: application/json" -d "{\"nome\":\"Prof Carlos\",\"email\":\"carlos@etec.sp.gov.br\",\"senha\":\"123456\",\"chaveMestra\":\"ETEC-INTERCLASSE-2026\"}"
curl.exe --% -X POST http://localhost:8082/api/auth/login -H "Content-Type: application/json" -c cookies.txt -d "{\"email\":\"carlos@etec.sp.gov.br\",\"senha\":\"123456\"}"

# modalidade e dois times
curl.exe --% -X POST http://localhost:8082/api/modalidades -H "Content-Type: application/json" -b cookies.txt -d "{\"nome\":\"FUTSAL\"}"
curl.exe --% -X POST http://localhost:8082/api/times -H "Content-Type: application/json" -b cookies.txt -d "{\"nome\":\"Time A\"}"
curl.exe --% -X POST http://localhost:8082/api/times -H "Content-Type: application/json" -b cookies.txt -d "{\"nome\":\"Time B\"}"

# inscreve os dois (PENDENTE) e o organizador confirma
curl.exe --% -X POST http://localhost:8082/api/inscricoes -H "Content-Type: application/json" -b cookies.txt -d "{\"timeId\":1,\"modalidadeId\":1}"
curl.exe --% -X POST http://localhost:8082/api/inscricoes -H "Content-Type: application/json" -b cookies.txt -d "{\"timeId\":2,\"modalidadeId\":1}"
curl.exe --% -X PUT "http://localhost:8082/api/inscricoes?id=1" -H "Content-Type: application/json" -b cookies.txt -d "{\"status\":\"CONFIRMADA\"}"
curl.exe --% -X PUT "http://localhost:8082/api/inscricoes?id=2" -H "Content-Type: application/json" -b cookies.txt -d "{\"status\":\"CONFIRMADA\"}"

# agenda, atualiza o placar, finaliza e vê a classificação
curl.exe --% -X POST http://localhost:8082/api/partidas -H "Content-Type: application/json" -b cookies.txt -d "{\"modalidadeId\":1,\"timeAId\":1,\"timeBId\":2,\"data\":\"2026-11-30\",\"hora\":\"10:00\",\"local\":\"Quadra\"}"
curl.exe --% -X PUT "http://localhost:8082/api/partidas?id=1" -H "Content-Type: application/json" -b cookies.txt -d "{\"placarA\":2,\"placarB\":1}"
curl.exe --% -X POST "http://localhost:8082/api/partidas?id=1&acao=finalizar" -b cookies.txt
curl.exe --% "http://localhost:8082/api/classificacao?modalidadeId=1" -b cookies.txt
```

Resposta da inscrição: `{"id":1,"timeId":1,"modalidadeId":1,"dataInscricao":"2026-11-26","status":"PENDENTE","timeNome":"Time A","modalidadeNome":"FUTSAL"}`

Resposta da classificação (Time A em 1º com 3 pontos, Time B em 2º com 0):

```
[{"posicao":1,"timeId":1,"timeNome":"Time A","jogos":1,"vitorias":1,"empates":0,"derrotas":0,"golsPro":2,"golsContra":1,"saldoGols":1,"pontos":3},
 {"posicao":2,"timeId":2,"timeNome":"Time B","jogos":1,"vitorias":0,"empates":0,"derrotas":1,"golsPro":1,"golsContra":2,"saldoGols":-1,"pontos":0}]
```

## 8. Integração com o frontend

O `CorsFilter` já libera origens locais (`localhost` e `127.0.0.1`, qualquer porta). No JavaScript, envie o cookie da sessão:

```js
fetch("http://localhost:8082/api/times", { credentials: "include" })
```

Para liberar outra origem, defina a variável de ambiente `INTERCLASSE_CORS_ORIGINS` (endereços separados por vírgula).

## 9. Testes manuais (checklist)

Marque cada linha depois de testar. Ids valem para um banco novo.

| Rota | Entrada válida | Entrada inválida | Sem permissão | Inexistente |
| --- | --- | --- | --- | --- |
| `/auth/registrar` | 200 | `{}` → 400 · e-mail repetido → 409 | – | – |
| `/auth/registrar-organizador` | 200 | chave errada → 403 | – | – |
| `/auth/login` | 200 + cookie | senha errada → 401 | – | – |
| `/times` `/turmas` `/modalidades` | POST 200 · GET 200 | POST `{}` → 400 · `?id=abc` → 400 | participante POST/PUT/DELETE → 403 · sem login → 401 | `?id=999` → 404 |
| `/inscricoes` | POST 200 `PENDENTE` · PUT confirma 200 | time repetido → 409 · status `XPTO` → 400 | participante PUT → 403 | time/modalidade/id 999 → 404 |
| `/partidas` | POST 200 · PUT placar 200 · finalizar 200 | times iguais → 400 · time não confirmado → 409 · placar negativo → 400 | participante POST → 403 | `?id=999` → 404 |
| após finalizar | – | finalizar de novo → 409 · alterar placar → 409 | – | – |
| `/configuracao` | PUT `{"valor":"2"}` 200 | `abc` → 400 · `-1` → 400 · `PERMITE_EMPATE`=5 → 400 | participante PUT → 403 | `?chave=XYZ` → 404 |
| `/classificacao` | `?modalidadeId=1` 200 | sem `modalidadeId` → 400 | sem login → 401 | `?modalidadeId=999` → 404 |

Teste do empate: `PUT /configuracao?chave=PERMITE_EMPATE` com `{"valor":"0"}` e tente finalizar uma partida 1 x 1 → `409`.

## 10. Atividades

- [x] 1–3 Tabelas, models e DAOs (turma, modalidade, inscricao, partida, configuracao)
- [x] 4–7 Controllers de turma, modalidade, inscrição e partida
- [x] 8–11 Configuração, classificação, validação de empate e proteção das rotas de escrita
- [x] 12–14 Validações, documentação (este README) e checklist de testes
- [ ] 15 Chaveamento (grupos + mata-mata)
- [ ] 16 Ranking individual
- [x] 17 Exportar a classificação em CSV
