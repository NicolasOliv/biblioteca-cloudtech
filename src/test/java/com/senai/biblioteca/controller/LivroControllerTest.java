package com.senai.biblioteca.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Testes automatizados dos endpoints da biblioteca (JUnit 5 + MockMvc).
 *
 * @WebMvcTest(LivroController.class) sobe apenas a camada web e apenas este
 * controller — nao sobe um servidor Tomcat de verdade nem o resto da
 * aplicacao. Por isso os testes rodam em segundos, o que os torna viaveis de
 * executar a cada push no pipeline de Integracao Continua.
 *
 * Os testes nao dependem da ordem de execucao, e isso e proposital: o
 * controller guarda os livros em memoria e o JUnit nao garante a ordem dos
 * metodos. Cada teste que precisa alterar ou excluir um livro cadastra o seu
 * proprio antes, em vez de mexer nos tres livros da carga inicial.
 */
@WebMvcTest(LivroController.class)
class LivroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Teste 1 — a pagina inicial responde 200 com a mensagem de boas-vindas. */
    @Test
    @DisplayName("GET / deve responder 200 com a mensagem de boas-vindas")
    void paginaInicial() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value(
                        "Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions"));
    }

    /** Teste 2 — a listagem responde 200 e devolve os livros do acervo. */
    @Test
    @DisplayName("GET /livros deve responder 200 com a lista de livros")
    void listarLivros() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Introducao a Programacao"))
                .andExpect(jsonPath("$[0].autor").value("Joao Silva"));
    }

    /** Teste 3 — o cadastro aceita o JSON e responde 201 Created. */
    @Test
    @DisplayName("POST /livros/cadastrar deve responder 201 e devolver o livro com id")
    void cadastrarLivro() throws Exception {
        String livro = """
                {
                  "titulo": "Engenharia de Software",
                  "autor": "Ana Pereira",
                  "editora": "Dev Books",
                  "ano": 2024,
                  "categoria": "Engenharia",
                  "status": "Disponivel"
                }
                """;

        mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(livro))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.titulo").value("Engenharia de Software"))
                .andExpect(jsonPath("$.ano").value(2024))
                .andExpect(jsonPath("$.status").value("Disponivel"));
    }

    /** Teste 4 — a consulta por id devolve os dados daquele livro. */
    @Test
    @DisplayName("GET /livros/{id} deve responder 200 com os dados do livro")
    void consultarLivroPorId() throws Exception {
        mockMvc.perform(get("/livros/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.titulo").value("Redes de Computadores"))
                .andExpect(jsonPath("$.categoria").value("Redes"));
    }

    /**
     * Teste 5 — a alteracao atualiza os dados e responde 200.
     *
     * Cadastra o proprio livro antes de alterar, para nao depender da carga
     * inicial nem interferir nos outros testes.
     */
    @Test
    @DisplayName("PUT /livros/alterar/{id} deve responder 200 com os dados atualizados")
    void alterarLivro() throws Exception {
        String novo = """
                {
                  "titulo": "Banco de Dados para Iniciantes",
                  "autor": "Maria Souza",
                  "editora": "EduTech",
                  "ano": 2023,
                  "categoria": "Informatica",
                  "status": "Disponivel"
                }
                """;

        String resposta = mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(novo))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = extrairId(resposta);

        String alterado = """
                {
                  "titulo": "Banco de Dados Essencial",
                  "autor": "Maria Souza",
                  "editora": "EduTech",
                  "ano": 2024,
                  "categoria": "Banco de Dados",
                  "status": "Emprestado"
                }
                """;

        mockMvc.perform(put("/livros/alterar/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(alterado))
                .andExpect(status().isOk())
                // (int) e necessario: o JsonPath devolve Integer para numeros
                // pequenos, e comparar Integer com Long falharia.
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"))
                .andExpect(jsonPath("$.ano").value(2024))
                .andExpect(jsonPath("$.categoria").value("Banco de Dados"))
                .andExpect(jsonPath("$.status").value("Emprestado"));
    }

    /** Teste 6 — consultar um id que nao existe responde 404 Not Found. */
    @Test
    @DisplayName("GET /livros/{id} inexistente deve responder 404")
    void consultarLivroInexistente() throws Exception {
        mockMvc.perform(get("/livros/9999"))
                .andExpect(status().isNotFound());
    }

    /** Teste 7 — a documentacao responde 200 e lista os endpoints. */
    @Test
    @DisplayName("GET /documentacao deve responder 200 com a lista de endpoints")
    void documentacao() throws Exception {
        mockMvc.perform(get("/documentacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endpoints").isArray())
                .andExpect(jsonPath("$.endpoints[0]").value("GET /"))
                .andExpect(jsonPath("$.endpoints[1]").value("GET /livros"));
    }

    /**
     * Teste 8 — a exclusao responde 204 e o livro deixa de existir.
     *
     * Cadastra o proprio livro antes de excluir, para nao remover nada da
     * carga inicial que os outros testes usam.
     */
    @Test
    @DisplayName("DELETE /livros/{id} deve responder 204 e remover o livro")
    void removerLivro() throws Exception {
        String descartavel = """
                {
                  "titulo": "Livro de Teste",
                  "autor": "Equipe CloudTech",
                  "editora": "Teste",
                  "ano": 2026,
                  "categoria": "Teste",
                  "status": "Disponivel"
                }
                """;

        String resposta = mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(descartavel))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = extrairId(resposta);

        mockMvc.perform(delete("/livros/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/livros/" + id))
                .andExpect(status().isNotFound());
    }

    /** Teste 9 — excluir um id que nao existe responde 404. */
    @Test
    @DisplayName("DELETE /livros/{id} inexistente deve responder 404")
    void removerLivroInexistente() throws Exception {
        mockMvc.perform(delete("/livros/9999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Le o campo "id" do JSON devolvido pelo cadastro.
     *
     * Feito com manipulacao de texto para o teste nao depender de nenhuma
     * biblioteca alem do que o starter de teste ja traz.
     */
    private long extrairId(String json) {
        int inicio = json.indexOf("\"id\"");
        int doisPontos = json.indexOf(':', inicio);
        int fim = doisPontos + 1;
        while (fim < json.length() && !Character.isDigit(json.charAt(fim))) {
            fim++;
        }
        int comeco = fim;
        while (fim < json.length() && Character.isDigit(json.charAt(fim))) {
            fim++;
        }
        return Long.parseLong(json.substring(comeco, fim));
    }
}
