package br.com.padua.service;

import br.com.padua.exception.DadoInvalidoException;
import br.com.padua.exception.EstoqueInsuficienteException;
import br.com.padua.model.Administrador;
import br.com.padua.model.Categoria;
import br.com.padua.model.Produto;
import br.com.padua.model.ProdutoDigital;
import br.com.padua.model.ProdutoFisico;
import br.com.padua.records.ResumoProduto;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/*
 * CAMADA DE SERVIÇO: regras de catálogo, preço, estoque e frete.
 *
 * Como os models agora são entidades puras (apenas atributos, construtores,
 * getters e setters — prontos para o Hibernate), todas as validações e regras
 * que antes estavam em Produto, ProdutoFisico e ProdutoDigital moram aqui.
 */
public class ProdutoService {

    private final List<Produto> catalogo = new ArrayList<>();

    public void cadastrar(Produto produto) {
        if (produto == null) {
            throw new DadoInvalidoException("Produto não pode ser nulo.");
        }
        validarPreco(produto.getNome(), produto.getPreco());
        if (buscarPorId(produto.getId()).isPresent()) {
            throw new DadoInvalidoException("Já existe produto com id " + produto.getId() + ".");
        }
        catalogo.add(produto);
    }

    public void validarPreco(String nomeProduto, Double preco) {
        if (preco == null || preco < 0) {
            throw new DadoInvalidoException("Preço inválido para " + nomeProduto + ": " + preco);
        }
    }

    public void validarNomeCategoria(Categoria categoria, String novoNome) {
        if (categoria == null || novoNome == null || novoNome.isBlank()) {
            throw new DadoInvalidoException("Nome de categoria inválido.");
        }
        categoria.setNome(novoNome);
    }

    public List<Produto> listarTodos() {
        return new ArrayList<>(catalogo);
    }

    public Optional<Produto> buscarPorId(Integer id) {
        return catalogo.stream()
                .filter(p -> p.getId() != null && p.getId().equals(id))
                .findFirst();
    }

    public boolean temEstoque(Produto produto, Integer quantidade) {
        if (produto == null || quantidade == null || quantidade <= 0) {
            return false;
        }
        if (produto instanceof ProdutoDigital) {
            return true;
        }
        return produto.getEstoque() != null && quantidade <= produto.getEstoque();
    }

    public void baixarEstoque(Produto produto, Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new DadoInvalidoException("Quantidade para baixa de estoque inválida: " + quantidade);
        }
        if (produto instanceof ProdutoDigital) {
            // Produto digital não reduz estoque físico; links são devolvidos pelo PedidoService.
            return;
        }
        if (!temEstoque(produto, quantidade)) {
            int disponivel = produto.getEstoque() == null ? 0 : produto.getEstoque();
            throw new EstoqueInsuficienteException(produto.getNome(), quantidade, disponivel);
        }
        produto.setEstoque(produto.getEstoque() - quantidade);
    }

    public void reporEstoque(Produto produto, Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new DadoInvalidoException("Quantidade de reposição inválida: " + quantidade);
        }
        int atual = produto.getEstoque() == null ? 0 : produto.getEstoque();
        produto.setEstoque(atual + quantidade);
    }

    // Regra didática: produto físico paga R$ 10,00 + R$ 2,00 por kg; demais têm frete zero.
    public double calcularFrete(Produto produto) {
        if (produto instanceof ProdutoFisico fisico && fisico.getPesoKg() != null) {
            return 10.0 + 2.0 * fisico.getPesoKg();
        }
        return 0.0;
    }

    public void aplicarDesconto(Produto produto, Double percentual) {
        if (percentual == null || percentual < 0 || percentual > 100 || produto.getPreco() == null) {
            throw new DadoInvalidoException("Desconto inválido para " + produto.getNome() + ": " + percentual + "%");
        }
        produto.setPreco(produto.getPreco() * (1 - percentual / 100.0));
    }

    public List<Produto> filtrar(Predicate<Produto> criterio) {
        return catalogo.stream()
                .filter(criterio)
                .toList();
    }

    public List<Produto> listarDisponiveis() {
        return filtrar(p -> temEstoque(p, 1));
    }

    public List<Produto> listarSemEstoque() {
        return filtrar(p -> !temEstoque(p, 1));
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
        validarPreco(produto.getNome(), novoPreco);
        produto.setPreco(novoPreco);
        return produto;
    }

    public Produto reporEstoque(Administrador admin, Integer produtoId, Integer quantidade) {
        Produto produto = buscarPorId(produtoId)
                .orElseThrow(() -> new DadoInvalidoException("Produto não encontrado: id " + produtoId));
        reporEstoque(produto, quantidade);
        return produto;
    }
}
