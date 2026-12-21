package br.com.padua;

import br.com.padua.exception.DadoInvalidoException;
import br.com.padua.exception.RecursoNaoEncontradoException;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/*
 * REPOSITÓRIO GENÉRICO: Repositorio<T extends Identificavel>
 *
 * Um "armário" em memória que guarda objetos de UM tipo T:
 *
 *   Repositorio<Produto>  -> só guarda produtos
 *   Repositorio<Cliente>  -> só guarda clientes
 *
 * "T extends Identificavel" é um LIMITE (bounded type): T pode ser
 * qualquer classe, desde que tenha getId(). Por isso podemos chamar
 * item.getId() aqui dentro sem saber qual é o T de verdade.
 *
 * Mais adiante no curso: o Spring Data JPA oferece exatamente esta ideia
 * pronta, com JpaRepository<Produto, Integer>. Hoje construímos a versão
 * didática para entender o que existe por baixo.
 *
 * Os métodos usam LAMBDAS e STREAMS (segunda metade da aula); na primeira
 * metade da aula os mesmos métodos foram escritos com for.
 */
public class Repositorio<T extends Identificavel> {

    private final String nomeRecurso;
    private final List<T> itens = new ArrayList<>();

    public Repositorio(String nomeRecurso) {
        this.nomeRecurso = nomeRecurso;
    }

    public void salvar(T item) {
        if (item == null) {
            throw new DadoInvalidoException("Não é possível salvar " + nomeRecurso + " nulo(a).");
        }
        // anyMatch: "existe ALGUM item que...?" (lambda: e -> condição)
        boolean idRepetido = itens.stream().anyMatch(existente -> existente.getId().equals(item.getId()));
        if (idRepetido) {
            throw new DadoInvalidoException(nomeRecurso + " com id " + item.getId() + " já existe.");
        }
        itens.add(item);
    }

    // Cópia da lista: de fora dá para ler, mas não para burlar o salvar.
    public List<T> listarTodos() {
        return new ArrayList<>(itens);
    }

    public T buscarPorId(Integer id) {
        return itens.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException(nomeRecurso, id));
    }

    // Quem chama diz O QUE filtrar; o repositório sabe COMO percorrer.
    public List<T> filtrar(Predicate<T> criterio) {
        return itens.stream().filter(criterio).toList();
    }

    public Integer quantidade() {
        return itens.size();
    }
}
