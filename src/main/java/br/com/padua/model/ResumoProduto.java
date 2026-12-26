package br.com.padua.model;

/*
 * RECORD (Java moderno): uma classe de dados em UMA linha.
 *
 * O Java cria sozinho: construtor, getters (nome(), preco()...),
 * equals, hashCode e toString. Os campos são final (não mudam).
 *
 * Perfeito para "uma foto" dos dados que vamos mostrar ou enviar,
 * como o resumo de um produto no catálogo. Mais adiante, no Spring,
 * records são ótimos DTOs.
 */
public record ResumoProduto(String nome, String categoria, Double preco) {
}
