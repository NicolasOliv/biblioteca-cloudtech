# API da Biblioteca CloudTech Solutions

API REST em **Java 21 + Spring Boot** para o gerenciamento do acervo de uma biblioteca. Permite
consultar, cadastrar, alterar e excluir livros por requisições HTTP, substituindo o controle
manual do acervo.

Situação de Aprendizagem de **Backend, DevOps e Computação em Nuvem** — SENAI, 2º semestre de ADS.

| | Endereço |
|---|---|
| Produção (Railway) | `COLAR-URL-RAILWAY` |
| Desenvolvimento | <http://localhost:8080> |

---

## Sumário

1. [Stack](#stack)
2. [Endpoints](#endpoints)
3. [Estrutura do projeto](#estrutura-do-projeto)
4. [Como executar](#como-executar)
5. [Testes automatizados](#testes-automatizados)
6. [Testes manuais com Thunder Client](#testes-manuais-com-thunder-client)
7. [Integração Contínua](#integração-contínua)
8. [Deploy na Railway](#deploy-na-railway)
9. [Decisões de implementação](#decisões-de-implementação)

---

## Stack

| Tecnologia | Versão | Para que serve |
|---|---|---|
| Java | 21 | Linguagem |
| Spring Boot | 4.1.2 | Base da aplicação, com Tomcat embutido |
| Spring Web MVC | via Boot | Controllers REST e conversão automática para JSON |
| JUnit 5 | via Boot | Execução dos testes automatizados |
| MockMvc | via Boot | Simula requisições HTTP sem subir um servidor real |
| Maven (wrapper) | 3.9 | Build e empacotamento, sem precisar instalar o Maven |
| Docker | — | Imagem multi-stage usada no deploy |
| GitHub Actions | — | Pipeline de Integração Contínua |
| Railway | — | Hospedagem da aplicação na nuvem |

## Endpoints

| Método | Rota | Resposta | Descrição |
|---|---|---|---|
| `GET` | `/` | 200 | Mensagem de boas-vindas |
| `GET` | `/livros` | 200 | Lista os livros do acervo |
| `GET` | `/livros/{id}` | 200 / **404** | Um livro específico |
| `POST` | `/livros/cadastrar` | **201** | Cadastra um livro novo |
| `PUT` | `/livros/alterar/{id}` | 200 / 404 | Atualiza os dados de um livro |
| `DELETE` | `/livros/{id}` | **204** / 404 | Remove um livro do acervo |
| `GET` | `/documentacao` | 200 | Lista os endpoints disponíveis |

### Atributos do livro

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | número | Identificação do livro — **gerada pela API** |
| `titulo` | texto | Título do livro |
| `autor` | texto | Nome do autor |
| `editora` | texto | Editora responsável pela publicação |
| `ano` | número | Ano de publicação |
| `categoria` | texto | Categoria do livro |
| `status` | texto | `Disponivel` ou `Emprestado` |

**Corpo do POST e do PUT** (o `id` é gerado pela API e pode ser omitido):

```json
{
  "titulo": "Banco de Dados para Iniciantes",
  "autor": "Maria Souza",
  "editora": "EduTech",
  "ano": 2023,
  "categoria": "Informatica",
  "status": "Disponivel"
}
```

**Resposta do `GET /livros`:**

```json
[
  {
    "id": 1,
    "titulo": "Introducao a Programacao",
    "autor": "Joao Silva",
    "editora": "Tech Books",
    "ano": 2022,
    "categoria": "Tecnologia",
    "status": "Disponivel"
  }
]
```

### Códigos HTTP usados

| Código | Quando |
|---|---|
| `200 OK` | Consulta ou alteração bem-sucedida |
| `201 Created` | Cadastro bem-sucedido — o recurso passou a existir |
| `204 No Content` | Exclusão bem-sucedida — não há corpo a devolver |
| `404 Not Found` | O `id` informado não existe |

## Estrutura do projeto

```
biblioteca-cloudtech/
├── src/
│   ├── main/java/com/senai/biblioteca/
│   │   ├── BibliotecaApplication.java   # ponto de entrada
│   │   ├── model/Livro.java
│   │   └── controller/LivroController.java
│   ├── main/resources/application.properties
│   └── test/java/com/senai/biblioteca/  # testes JUnit 5 + MockMvc
├── .github/workflows/pipeline.yml       # pipeline de CI
├── Dockerfile                           # imagem usada no deploy
├── .dockerignore
├── .gitignore
├── pom.xml
└── README.md
```

## Como executar

**Pré-requisito:** Java 21 (o Maven vem junto, pelo wrapper).

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

A aplicação sobe em <http://localhost:8080>. Confira com:

```bash
curl http://localhost:8080/
# {"mensagem":"Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions"}
```

### Empacotar

```bash
.\mvnw.cmd clean package
java -jar target/biblioteca-cloudtech-0.0.1-SNAPSHOT.jar
```

### Rodar com Docker

```bash
docker build -t biblioteca-cloudtech .
docker run -p 8080:8080 biblioteca-cloudtech
```

## Testes automatizados

```bash
.\mvnw.cmd test
```

São **10 testes** em duas classes, escritos com **JUnit 5 + MockMvc**:

| # | Teste | Verifica |
|---|---|---|
| 1 | `paginaInicial` | `GET /` responde 200 com a mensagem de boas-vindas |
| 2 | `listarLivros` | `GET /livros` responde 200 com a lista de livros |
| 3 | `cadastrarLivro` | `POST /livros/cadastrar` responde **201** e devolve o livro com `id` |
| 4 | `consultarLivroPorId` | `GET /livros/{id}` devolve os dados do livro |
| 5 | `alterarLivro` | `PUT /livros/alterar/{id}` atualiza os dados corretamente |
| 6 | `consultarLivroInexistente` | `GET /livros/9999` responde **404** |
| 7 | `documentacao` | `GET /documentacao` lista os endpoints |
| 8 | `removerLivro` | `DELETE /livros/{id}` responde 204 e o livro deixa de existir |
| 9 | `removerLivroInexistente` | `DELETE` em id inexistente responde 404 |
| 10 | `contextLoads` | A aplicação inicia sem erro de configuração |

O `MockMvc` simula a requisição HTTP e verifica **o código de status e o JSON da resposta** sem
subir um servidor Tomcat de verdade — por isso a suíte roda em segundos e cabe no pipeline a cada
push.

Os testes **não dependem da ordem de execução**: os dados ficam em memória e o JUnit não garante
a ordem dos métodos, então cada teste que altera ou exclui algo cadastra o seu próprio livro
antes, em vez de mexer nos três livros da carga inicial.

## Testes manuais com Thunder Client

Extensão do VS Code. Em requisições com corpo, use a aba **Body → JSON** e o header
`Content-Type: application/json`.

| # | Método | URL | Esperado |
|---|---|---|---|
| 1 | `GET` | `/` | 200, mensagem de boas-vindas |
| 2 | `GET` | `/livros` | 200, os 3 livros da carga inicial |
| 3 | `POST` | `/livros/cadastrar` | **201**, o livro com o `id` gerado |
| 4 | `GET` | `/livros/4` | 200, o livro recém-cadastrado |
| 5 | `PUT` | `/livros/alterar/4` | 200, os dados atualizados |
| 6 | `GET` | `/livros/9999` | **404**, id inexistente |
| 7 | `GET` | `/documentacao` | 200, a lista de endpoints |
| 8 | `DELETE` | `/livros/4` | **204**, sem corpo |

> **Na aplicação publicada, use sempre `https://`.** Chamar por `http://` pode fazer o POST se
> comportar como GET, sem criar nada.

## Integração Contínua

`.github/workflows/pipeline.yml` roda automaticamente em cada `push` e `pull request` para `main`
e `develop`:

```mermaid
flowchart LR
    A["push / pull request"] --> B["Baixar o codigo<br/>actions/checkout"]
    B --> C["Configurar Java 21<br/>actions/setup-java"]
    C --> D["mvn clean package<br/>dependencias + compilacao + testes"]
    D -->|"algum teste falhou"| E["Workflow vermelho<br/>sem artefato"]
    D -->|"tudo passou"| F["Publicar o JAR<br/>upload-artifact"]
```

Os três passos centrais acontecem em um comando só: `mvn clean package` baixa as dependências,
compila e **executa os testes antes de empacotar**. Teste falhando significa build falhando — o
erro aparece no push, não na apresentação.

O `.jar` gerado fica disponível para download na própria página da execução do workflow.

## Deploy na Railway

1. Suba o repositório no GitHub.
2. Em <https://railway.com>, **New Project → Deploy from GitHub repo** e selecione o repositório.
3. A Railway detecta o `Dockerfile` e constrói a imagem. Nos *Build Logs* deve aparecer
   `Using detected Dockerfile!`.
4. **Settings → Networking → Generate Domain** gera a URL pública.
5. Se o build falhar por não achar o `pom.xml`, aponte **Settings → Source → Root Directory**
   para a pasta do projeto.

Nada precisa ser configurado além disso: a aplicação lê a porta de `server.port=${PORT:8080}`, e
`PORT` é injetada pela Railway. **É o ajuste que faz o deploy funcionar** — com a porta fixa, a
aplicação sobe em uma porta diferente da publicada e o domínio gerado não responde.

Depois de publicar, repita os testes do Thunder Client contra a URL da Railway.

## Decisões de implementação

| Decisão | Por quê |
|---|---|
| **Dados em memória**, sem banco | O enunciado não pede persistência. A consequência precisa ser dita: reiniciar a aplicação (ou publicar um novo deploy) devolve o acervo ao estado inicial |
| **Carga inicial** de 3 livros | O `GET /livros` já responde com conteúdo na primeira chamada, em vez de uma lista vazia nos prints de evidência |
| **`CopyOnWriteArrayList` e `AtomicLong`** | Um servidor web atende várias requisições em paralelo. Com `ArrayList` e um `long` comum, dois cadastros simultâneos poderiam receber o mesmo id |
| **O `id` é sempre gerado pela API** | Ignorar o `id` que venha no corpo impede que dois cadastros disputem o mesmo número |
| **404 em vez de 200 com corpo vazio** | Exigência explícita do enunciado, e o comportamento correto: quem consome precisa distinguir "não encontrei" de "encontrei e está vazio" |
| **201 no cadastro, 204 na exclusão** | Códigos corretos para cada operação, como o enunciado pede |
| **Uma única classe com `@SpringBootApplication`** | A anotação marca a raiz da aplicação. Repeti-la no `Livro` transformaria o model em uma segunda configuração da aplicação |
