package repository;

import exception.PersistenciaException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import model.Cliente;
import model.FormaPagamento;
import model.ItemCarrinho;
import model.PagamentoBoleto;
import model.PagamentoCartao;
import model.PagamentoPix;
import model.Pedido;
import model.Produto;
import model.ProdutoDigital;
import model.ProdutoFisico;
import model.StatusPedido;
import model.Usuario;

// Repositório responsável pela persistência de pedidos em arquivo texto (dados/pedidos.txt).
public class PedidoRepository {
    private static final String NOME_ARQUIVO = "pedidos.txt";

    private final Map<Integer, Pedido> pedidos;

    public PedidoRepository() {
        this.pedidos = new LinkedHashMap<>();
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

    // Carrega os pedidos de dados/pedidos.txt vinculando clientes e produtos já carregados.
    public void carregar(UsuarioRepository usuarioRepo, ProdutoRepository produtoRepo)
            throws PersistenciaException {
        this.pedidos.clear();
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
                    if (campos.length < 10) {
                        continue;
                    }

                    int id = Integer.parseInt(campos[0]);
                    String loginCliente = campos[1];
                    LocalDateTime dataHora = LocalDateTime.parse(campos[2]);
                    StatusPedido status = StatusPedido.valueOf(campos[3]);
                    String tipoPagamento = campos[4];
                    int parcelas = Integer.parseInt(campos[5]);
                    double subtotal = Double.parseDouble(campos[6]);
                    double frete = Double.parseDouble(campos[7]);
                    double valorFinal = Double.parseDouble(campos[8]);
                    String itensStr = campos[9];

                    // Recupera cliente (ou cria referência de histórico se não existir)
                    Cliente cliente;
                    Usuario usuario = usuarioRepo.buscarPorLogin(loginCliente);
                    if (usuario instanceof Cliente) {
                        cliente = (Cliente) usuario;
                    } else {
                        cliente = new Cliente(loginCliente, loginCliente, "0000");
                    }

                    // Reconstrói forma de pagamento
                    FormaPagamento formaPagamento = reconstruirFormaPagamento(tipoPagamento, parcelas);

                    // Reconstrói lista de itens do pedido
                    List<ItemCarrinho> itens = reconstruirItens(itensStr, produtoRepo);
                    if (itens.isEmpty()) {
                        continue;
                    }

                    Pedido pedido = new Pedido(id, cliente, itens, formaPagamento,
                            status, dataHora, subtotal, frete, valorFinal);
                    this.pedidos.put(pedido.getId(), pedido);
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            throw new PersistenciaException("Erro ao carregar pedidos do arquivo: " + e.getMessage(), e);
        }
    }

    private FormaPagamento reconstruirFormaPagamento(String tipo, int parcelas) {
        if ("PIX".equalsIgnoreCase(tipo)) {
            return new PagamentoPix();
        } else if ("CARTAO".equalsIgnoreCase(tipo)) {
            return new PagamentoCartao(parcelas);
        } else {
            return new PagamentoBoleto();
        }
    }

    private List<ItemCarrinho> reconstruirItens(String itensStr, ProdutoRepository produtoRepo) {
        List<ItemCarrinho> itens = new ArrayList<>();
        if (itensStr == null || itensStr.trim().isEmpty()) {
            return itens;
        }

        // Cada item é gravado como codigo|qtd|precoUnit|tipo|nome
        String[] entradas = itensStr.split(",");
        for (String entrada : entradas) {
            if (entrada.trim().isEmpty()) {
                continue;
            }
            String[] partes = entrada.split("\\|", 5);
            if (partes.length < 3) {
                continue;
            }
            int codigo = Integer.parseInt(partes[0]);
            int quantidade = Integer.parseInt(partes[1]);
            double precoUnitario = Double.parseDouble(partes[2]);
            String tipo = (partes.length >= 4) ? partes[3] : "FISICO";
            String nomeSnapshot = (partes.length >= 5) ? partes[4] : ("Produto #" + codigo);

            Produto produto = produtoRepo.buscarPorCodigo(codigo);
            if (produto == null) {
                // Caso o produto tenha sido removido do catálogo posteriormente, mantém snapshot no histórico
                if ("DIGITAL".equalsIgnoreCase(tipo)) {
                    produto = new ProdutoDigital(nomeSnapshot, precoUnitario, codigo,
                            "Produto removido do catálogo", "Arquivado", 0.0, "Indisponível");
                } else {
                    produto = new ProdutoFisico(nomeSnapshot, precoUnitario, codigo,
                            "Produto removido do catálogo", "Arquivado", 0, 0.0);
                }
            }
            itens.add(ItemCarrinho.criarParaHistorico(produto, quantidade, precoUnitario));
        }
        return itens;
    }

    // Salva todos os pedidos em dados/pedidos.txt.
    public void salvar() throws PersistenciaException {
        try {
            Path arquivo = getCaminhoArquivo();
            try (BufferedWriter bw = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
                bw.write("# ID;LOGIN_CLIENTE;DATA_HORA;STATUS;PAGAMENTO;PARCELAS;SUBTOTAL;FRETE;VALOR_FINAL;ITENS");
                bw.newLine();

                for (Pedido pedido : this.pedidos.values()) {
                    String tipoPagamento;
                    int parcelas = 1;

                    // Downcasting para identificar detalhes específicos da forma de pagamento
                    FormaPagamento fp = pedido.getFormaPagamento();
                    if (fp instanceof PagamentoPix) {
                        tipoPagamento = "PIX";
                    } else if (fp instanceof PagamentoCartao) {
                        tipoPagamento = "CARTAO";
                        parcelas = ((PagamentoCartao) fp).getParcelas();
                    } else {
                        tipoPagamento = "BOLETO";
                    }

                    StringBuilder itensSb = new StringBuilder();
                    List<ItemCarrinho> itens = pedido.getItens();
                    for (int i = 0; i < itens.size(); i++) {
                        ItemCarrinho item = itens.get(i);
                        Produto p = item.getProduto();
                        String tipoProd = (p instanceof ProdutoDigital) ? "DIGITAL" : "FISICO";
                        String nomeLimpo = p.getNome()
                                .replace("|", " ")
                                .replace(",", " ")
                                .replace(";", " ");

                        if (i > 0) {
                            itensSb.append(",");
                        }
                        itensSb.append(String.format(Locale.US, "%d|%d|%.2f|%s|%s",
                                p.getCodigo(), item.getQuantidade(), item.getPrecoUnitario(),
                                tipoProd, nomeLimpo));
                    }

                    bw.write(String.format(Locale.US, "%d;%s;%s;%s;%s;%d;%.2f;%.2f;%.2f;%s",
                            pedido.getId(),
                            ArquivoUtil.escapar(pedido.getCliente().getLogin()),
                            pedido.getDataHora().toString(),
                            pedido.getStatus().name(),
                            tipoPagamento,
                            parcelas,
                            pedido.getSubtotal(),
                            pedido.getFrete(),
                            pedido.getValorFinal(),
                            ArquivoUtil.escapar(itensSb.toString())));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao salvar pedidos no arquivo: " + e.getMessage(), e);
        }
    }

    public void adicionar(Pedido pedido) throws PersistenciaException {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não pode ser nulo.");
        }
        this.pedidos.put(pedido.getId(), pedido);
        salvar();
    }

    public Pedido buscarPorId(int id) {
        return this.pedidos.get(id);
    }

    public List<Pedido> listarTodos() {
        return new ArrayList<>(this.pedidos.values());
    }

    public List<Pedido> listarPorCliente(String loginCliente) {
        List<Pedido> resultado = new ArrayList<>();
        if (loginCliente == null) {
            return resultado;
        }
        for (Pedido p : this.pedidos.values()) {
            if (p.getCliente().getLogin().equalsIgnoreCase(loginCliente)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public int gerarProximoId() {
        int max = 0;
        for (int id : this.pedidos.keySet()) {
            if (id > max) {
                max = id;
            }
        }
        return max + 1;
    }

    public boolean estaVazio() {
        return this.pedidos.isEmpty();
    }
}
