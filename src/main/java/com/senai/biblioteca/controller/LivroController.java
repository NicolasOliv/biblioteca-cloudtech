package com.senai.biblioteca.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.senai.biblioteca.model.Livro;

/**
 * Gerenciamento do acervo da biblioteca.
 *
 * Os livros ficam em memoria, em uma lista dentro do proprio controller. Isso
 * atende ao enunciado, que nao pede banco de dados, mas tem uma consequencia
 * que precisa ser dita: reiniciar a aplicacao devolve o acervo ao estado
 * inicial. Na nuvem, um novo deploy tem o mesmo efeito.
 *
 * A lista e uma CopyOnWriteArrayList e o contador um AtomicLong porque um
 * servidor web atende varias requisicoes ao mesmo tempo, em threads
 * diferentes. Com ArrayList e um long comum, dois cadastros simultaneos
 * poderiam receber o mesmo id ou corromper a lista.
 */
@RestController
public class LivroController {

    private final List<Livro> livros = new CopyOnWriteArrayList<>();
    private final AtomicLong proximoId = new AtomicLong(1);

    /**
     * Carga inicial do acervo, com os livros usados como exemplo no enunciado.
     * Assim o GET /livros ja responde com conteudo na primeira chamada, em vez
     * de uma lista vazia nos prints de evidencia.
     */
    public LivroController() {
        cadastrarInterno(new Livro(null, "Introducao a Programacao", "Joao Silva",
                "Tech Books", 2022, "Tecnologia", "Disponivel"));
        cadastrarInterno(new Livro(null, "Redes de Computadores", "Carlos Mendes",
                "Net Books", 2021, "Redes", "Disponivel"));
        cadastrarInterno(new Livro(null, "Banco de Dados para Iniciantes", "Maria Souza",
                "EduTech", 2023, "Informatica", "Emprestado"));
    }

    /** GET / — pagina inicial, com a mensagem de boas-vindas. */
    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of("mensagem",
                "Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions");
    }

    /** GET /livros — lista todos os livros do acervo. */
    @GetMapping("/livros")
    public List<Livro> listar() {
        return livros;
    }

    /**
     * GET /livros/{id} — um livro especifico.
     *
     * Devolve 404 Not Found quando o id nao existe, como o enunciado pede. Sem
     * isso a API responderia 200 com corpo vazio, e quem a consome nao
     * conseguiria distinguir "nao encontrei" de "encontrei e esta vazio".
     */
    @GetMapping("/livros/{id}")
    public ResponseEntity<Livro> buscarPorId(@PathVariable Long id) {
        return buscar(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * POST /livros/cadastrar — cadastra um livro novo.
     *
     * Responde 201 Created, e nao 200 OK: o recurso passou a existir por causa
     * desta requisicao. O id e sempre gerado pela API, ignorando o que venha
     * no corpo, para dois cadastros nunca disputarem o mesmo numero.
     */
    @PostMapping("/livros/cadastrar")
    @ResponseStatus(HttpStatus.CREATED)
    public Livro cadastrar(@RequestBody Livro livro) {
        return cadastrarInterno(livro);
    }

    /** PUT /livros/alterar/{id} — atualiza os dados de um livro existente. */
    @PutMapping("/livros/alterar/{id}")
    public ResponseEntity<Livro> alterar(@PathVariable Long id, @RequestBody Livro dados) {
        Optional<Livro> encontrado = buscar(id);
        if (encontrado.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Livro livro = encontrado.get();
        livro.setTitulo(dados.getTitulo());
        livro.setAutor(dados.getAutor());
        livro.setEditora(dados.getEditora());
        livro.setAno(dados.getAno());
        livro.setCategoria(dados.getCategoria());
        livro.setStatus(dados.getStatus());
        return ResponseEntity.ok(livro);
    }

    /**
     * DELETE /livros/{id} — remove um livro do acervo.
     *
     * 204 No Content quando remove: a operacao deu certo e nao ha corpo a
     * devolver. 404 quando o id nao existe.
     */
    @DeleteMapping("/livros/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        boolean removido = livros.removeIf(l -> l.getId().equals(id));
        return removido ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    /** GET /documentacao — lista os endpoints disponiveis na aplicacao. */
    @GetMapping("/documentacao")
    public Map<String, Object> documentacao() {
        return Map.of(
                "aplicacao", "Biblioteca CloudTech Solutions",
                "endpoints", List.of(
                        "GET /",
                        "GET /livros",
                        "POST /livros/cadastrar",
                        "GET /livros/{id}",
                        "PUT /livros/alterar/{id}",
                        "DELETE /livros/{id}",
                        "GET /documentacao"));
    }

    /** Usado pelo POST e pela carga inicial: o id e sempre gerado pela API. */
    private Livro cadastrarInterno(Livro livro) {
        livro.setId(proximoId.getAndIncrement());
        livros.add(livro);
        return livro;
    }

    private Optional<Livro> buscar(Long id) {
        return livros.stream()
                .filter(l -> l.getId().equals(id))
                .findFirst();
    }
}
