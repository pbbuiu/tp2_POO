package repository;

import exception.PersistenciaException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import model.Produto;
import model.ProdutoDigital;
import model.ProdutoFisico;

// Repositório responsável pela persistência do catálogo de produtos (físicos e digitais) em arquivo texto (dados/produtos.txt).
public class ProdutoRepository {
    private static final String NOME_ARQUIVO = "produtos.txt";

    // Mapa indexado pelo código do produto
    private final Map<Integer, Produto> produtos;

    public ProdutoRepository() {
        this.produtos = new LinkedHashMap<>();
    }

    public Path getCaminhoArquivo() throws IOException {
        return ArquivoUtil.obterDiretorioDados().resolve(NOME_ARQUIVO);
    }

    public boolean arquivoExiste() {
        try {
            return Files.exists(getCaminhoArquivo());
        } catch (IOException e) {
            return false;
        }
    }

    // Carrega os produtos a partir do arquivo dados/produtos.txt.
    public void carregar() throws PersistenciaException {
        this.produtos.clear();
        try {
            Path arquivo = getCaminhoArquivo();
            if (!Files.exists(arquivo)) {
                return;
            }

            try (BufferedReader br = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
                String linha;
                while ((linha = br.readLine()) != null) {
                    linha = linha.trim();
                    if (linha.isEmpty() || linha.startsWith("#")) {
                        continue;
                    }
                    String[] campos = ArquivoUtil.dividirCampos(linha);
                    if (campos.length < 8) {
                        continue;
                    }

                    String tipo = campos[0];
                    int codigo = Integer.parseInt(campos[1]);
                    String nome = campos[2];
                    double preco = Double.parseDouble(campos[3]);
                    String descricao = campos[4];
                    String categoria = campos[5];

                    Produto produto;
                    if ("FISICO".equalsIgnoreCase(tipo)) {
                        int estoque = Integer.parseInt(campos[6]);
                        double peso = Double.parseDouble(campos[7]);
                        produto = new ProdutoFisico(nome, preco, codigo, descricao, categoria, estoque, peso);
                    } else if ("DIGITAL".equalsIgnoreCase(tipo)) {
                        double tamMB = Double.parseDouble(campos[6]);
                        String link = campos[7];
                        produto = new ProdutoDigital(nome, preco, codigo, descricao, categoria, tamMB, link);
                    } else {
                        continue;
                    }

                    this.produtos.put(produto.getCodigo(), produto);
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            throw new PersistenciaException("Erro ao carregar produtos do arquivo: " + e.getMessage(), e);
        }
    }

    // Salva todos os produtos em dados/produtos.txt utilizando downcasting para gravar os atributos específicos de cada subclasse.
    public void salvar() throws PersistenciaException {
        try {
            Path arquivo = getCaminhoArquivo();
            try (BufferedWriter bw = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
                bw.write("# FISICO;CODIGO;NOME;PRECO;DESCRICAO;CATEGORIA;ESTOQUE;PESO");
                bw.newLine();
                bw.write("# DIGITAL;CODIGO;NOME;PRECO;DESCRICAO;CATEGORIA;TAM_MB;LINK");
                bw.newLine();

                for (Produto p : this.produtos.values()) {
                    if (p instanceof ProdutoFisico) {
                        ProdutoFisico pf = (ProdutoFisico) p;
                        bw.write(String.format(Locale.US, "FISICO;%d;%s;%.2f;%s;%s;%d;%.3f",
                                pf.getCodigo(),
                                ArquivoUtil.escapar(pf.getNome()),
                                pf.getPreco(),
                                ArquivoUtil.escapar(pf.getDescricao()),
                                ArquivoUtil.escapar(pf.getCategoria()),
                                pf.getEstoque(),
                                pf.getPeso()));
                        bw.newLine();
                    } else if (p instanceof ProdutoDigital) {
                        ProdutoDigital pd = (ProdutoDigital) p;
                        bw.write(String.format(Locale.US, "DIGITAL;%d;%s;%.2f;%s;%s;%.2f;%s",
                                pd.getCodigo(),
                                ArquivoUtil.escapar(pd.getNome()),
                                pd.getPreco(),
                                ArquivoUtil.escapar(pd.getDescricao()),
                                ArquivoUtil.escapar(pd.getCategoria()),
                                pd.getTamArquivoMB(),
                                ArquivoUtil.escapar(pd.getLink())));
                        bw.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao salvar produtos no arquivo: " + e.getMessage(), e);
        }
    }

    public void adicionar(Produto produto) throws PersistenciaException {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        this.produtos.put(produto.getCodigo(), produto);
        salvar();
    }

    public void atualizar(Produto produto) throws PersistenciaException {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        this.produtos.put(produto.getCodigo(), produto);
        salvar();
    }

    public boolean remover(int codigo) throws PersistenciaException {
        Produto removido = this.produtos.remove(codigo);
        if (removido != null) {
            salvar();
            return true;
        }
        return false;
    }

    public Produto buscarPorCodigo(int codigo) {
        return this.produtos.get(codigo);
    }

    public boolean existeCodigo(int codigo) {
        return this.produtos.containsKey(codigo);
    }

    public List<Produto> listarTodos() {
        return new ArrayList<>(this.produtos.values());
    }

    public int gerarProximoCodigo() {
        int max = 100;
        for (int codigo : this.produtos.keySet()) {
            if (codigo > max) {
                max = codigo;
            }
        }
        return max + 1;
    }

    public boolean estaVazio() {
        return this.produtos.isEmpty();
    }
}
