package br.com.padua.service;

import br.com.padua.exception.DadoInvalidoException;
import br.com.padua.model.Administrador;
import br.com.padua.model.Produto;
import br.com.padua.model.ResumoProduto;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/*
 * CAMADA DE SERVIÇO: regras de catálogo e armazenamento em memória.
 *
 * Hoje a lista fica em memória (ArrayList). Mais adiante, nas aulas de
 * banco de dados e Spring Boot, só este serviço muda para usar um repositório
 * de banco — os controllers quase não sentem a diferença.
 */
public class ProdutoService {

    private final List<Produto> catalogo = new ArrayList<>();

    public void cadastrar(Produto produto) {
        if (produto == null) {
            throw new DadoInvalidoException("Produto não pode ser nulo.");
        }
        if (buscarPorId(produto.getId()).isPresent()) {
            throw new DadoInvalidoException("Já existe produto com id " + produto.getId() + ".");
        }
        catalogo.add(produto);
    }

    // Devolve cópia para ninguém alterar a lista interna por fora.
    public List<Produto> listarTodos() {
        return new ArrayList<>(catalogo);
    }

    public Optional<Produto> buscarPorId(Integer id) {
        return catalogo.stream()
                .filter(p -> p.getId() != null && p.getId().equals(id))
                .findFirst();
    }

    // Recebe o critério como lambda (Predicate): o serviço percorre a lista.
    public List<Produto> filtrar(Predicate<Produto> criterio) {
        return catalogo.stream()
                .filter(criterio)
                .toList();
    }

    public List<Produto> listarDisponiveis() {
        return filtrar(p -> p.temEstoque(1));
    }

    public List<Produto> listarSemEstoque() {
        return filtrar(p -> !p.temEstoque(1));
    }

    public List<Produto> listarOrdenadosPorPreco() {
        return catalogo.stream()
                .sorted(Comparator.comparing(Produto::getPreco))
                .toList();
    }

    public Map<String, List<Produto>> agruparPorCategoria() {
        return new TreeMap<>(
                catalogo.stream().collect(Collectors.groupingBy(p -> p.getCategoria().getNome())));
    }

    public double calcularValorTotalEstoque() {
        return catalogo.stream()
                .mapToDouble(p -> p.getPreco() * p.getEstoque())
                .sum();
    }

    public double calcularPrecoMedio() {
        return catalogo.stream()
                .mapToDouble(Produto::getPreco)
                .average()
                .orElse(0.0);
    }

    public List<ResumoProduto> gerarResumos() {
        return catalogo.stream()
                .map(p -> new ResumoProduto(p.getNome(), p.getCategoria().getNome(), p.getPreco()))
                .toList();
    }

    public Produto reajustarPreco(Administrador admin, Integer produtoId, Double novoPreco) {
        Produto produto = buscarPorId(produtoId)
                .orElseThrow(() -> new DadoInvalidoException("Produto não encontrado: id " + produtoId));
        admin.reajustarPreco(produto, novoPreco);
        return produto;
    }

    public Produto reporEstoque(Administrador admin, Integer produtoId, Integer quantidade) {
        Produto produto = buscarPorId(produtoId)
                .orElseThrow(() -> new DadoInvalidoException("Produto não encontrado: id " + produtoId));
        admin.reporEstoque(produto, quantidade);
        return produto;
    }
}
