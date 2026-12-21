package br.com.padua;

/*
 * IDENTIFICÁVEL: quem tem um id.
 *
 * Produto e Usuario já tinham getId(). Agora assinam este contrato
 * (interface, aula 09) e o Repositorio<T> passa a conseguir
 * trabalhar com qualquer um deles.
 */
public interface Identificavel {

    Integer getId();
}
