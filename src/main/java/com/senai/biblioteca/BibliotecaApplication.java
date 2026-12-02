package com.senai.biblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da API de gerenciamento da Biblioteca CloudTech Solutions.
 *
 * Esta e a UNICA classe do projeto que leva @SpringBootApplication. A anotacao
 * marca a raiz da aplicacao: e a partir deste pacote que o Spring procura os
 * controllers. Repetir a anotacao em um model, por exemplo, transformaria o
 * model em uma segunda configuracao da aplicacao.
 */
@SpringBootApplication
public class BibliotecaApplication {

    public static void main(String[] args) {
        SpringApplication.run(BibliotecaApplication.class, args);
    }
}
