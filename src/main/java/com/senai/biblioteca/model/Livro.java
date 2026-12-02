package com.senai.biblioteca.model;

/**
 * Um livro do acervo da biblioteca.
 *
 * E uma classe de dados simples (POJO): guarda os campos e expoe getters e
 * setters. O Jackson usa os getters para gerar o JSON da resposta e os setters
 * para preencher o objeto a partir do JSON que chega no corpo da requisicao.
 *
 * Esta classe NAO leva @SpringBootApplication: essa anotacao marca a raiz da
 * aplicacao e pertence a uma unica classe do projeto, a BibliotecaApplication.
 */
public class Livro {

    private Long id;
    private String titulo;
    private String autor;
    private String editora;
    private Integer ano;
    private String categoria;
    private String status;

    /** Construtor vazio: exigido pelo Jackson para desserializar o JSON. */
    public Livro() {
    }

    public Livro(Long id, String titulo, String autor, String editora,
                 Integer ano, String categoria, String status) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.editora = editora;
        this.ano = ano;
        this.categoria = categoria;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getEditora() {
        return editora;
    }

    public void setEditora(String editora) {
        this.editora = editora;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
