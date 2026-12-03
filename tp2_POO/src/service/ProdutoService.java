package service;

import exception.PersistenciaException;
import exception.ProdutoNaoEncontradoException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import model.Produto;
import model.ProdutoDigital;
import model.ProdutoFisico;
import repository.ProdutoRepository;

// Serviço responsável pelo gerenciamento (CRUD) e consulta do catálogo de produtos.
public class ProdutoService {
    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    // Cadastra um novo produto no catálogo garantindo código único.
    public void cadastrarProduto(Produto produto) throws PersistenciaException {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        if (produto.getCodigo() <= 0) {
            produto.setCodigo(produtoRepository.gerarProximoCodigo());
        } else if (produtoRepository.existeCodigo(produto.getCodigo())) {
            throw new IllegalArgumentException(
                    "Já existe um produto cadastrado com o código " + produto.getCodigo() + ".");
        }
        produtoRepository.adicionar(produto);
    }

    // Atualiza um produto existente no catálogo.
    public void atualizarProduto(Produto produto) throws ProdutoNaoEncontradoException, PersistenciaException {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        if (!produtoRepository.existeCodigo(produto.getCodigo())) {
            throw new ProdutoNaoEncontradoException(
                    "Produto com código " + produto.getCodigo() + " não encontrado para atualização.");
        }
        produtoRepository.atualizar(produto);
    }

    // Remove um produto do catálogo pelo código.
    public void removerProduto(int codigo) throws ProdutoNaoEncontradoException, PersistenciaException {
        boolean removido = produtoRepository.remover(codigo);
        if (!removido) {
            throw new ProdutoNaoEncontradoException(
                    "Produto com código " + codigo + " não encontrado para remoção.");
        }
    }

    // Busca um produto pelo código, lançando exceção se não existir.
    public Produto buscarPorCodigo(int codigo) throws ProdutoNaoEncontradoException {
        Produto produto = produtoRepository.buscarPorCodigo(codigo);
        if (produto == null) {
            throw new ProdutoNaoEncontradoException("Produto com código " + codigo + " não encontrado.");
        }
        return produto;
    }

    public List<Produto> listarTodos() {
        return produtoRepository.listarTodos();
    }

    // Filtra produtos por termo de busca (nome, descrição ou código), categoria e tipo.
    public List<Produto> filtrarProdutos(String termo, String categoria, String tipo) {
        List<Produto> resultado = new ArrayList<>();
        String termoNorm = (termo == null) ? "" : termo.trim().toLowerCase();

        for (Produto p : produtoRepository.listarTodos()) {
            boolean bateTermo = termoNorm.isEmpty()
                    || p.getNome().toLowerCase().contains(termoNorm)
                    || p.getDescricao().toLowerCase().contains(termoNorm)
                    || String.valueOf(p.getCodigo()).contains(termoNorm);

            boolean bateCategoria = (categoria == null || categoria.isEmpty() || "Todas".equalsIgnoreCase(categoria))
                    || p.getCategoria().equalsIgnoreCase(categoria);

            boolean bateTipo;
            if (tipo == null || tipo.isEmpty() || "Todos".equalsIgnoreCase(tipo)) {
                bateTipo = true;
            } else if ("Físico".equalsIgnoreCase(tipo)) {
                bateTipo = (p instanceof ProdutoFisico);
            } else if ("Digital".equalsIgnoreCase(tipo)) {
                bateTipo = (p instanceof ProdutoDigital);
            } else {
                bateTipo = true;
            }

            if (bateTermo && bateCategoria && bateTipo) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    // Retorna todas as categorias cadastradas em ordem alfabética.
    public List<String> listarCategorias() {
        Set<String> categorias = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Produto p : produtoRepository.listarTodos()) {
            categorias.add(p.getCategoria());
        }
        return new ArrayList<>(categorias);
    }

    public int gerarProximoCodigo() {
        return produtoRepository.gerarProximoCodigo();
    }
}
