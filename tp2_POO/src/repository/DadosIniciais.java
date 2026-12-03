package repository;

import exception.PersistenciaException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import model.Administrador;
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


//Responsável por carregar os dados dos arquivos .txt e, caso ainda não existam, popular o sistema com um conjunto inicial de administrador, clientes, produtos e pedido.
public final class DadosIniciais {

    private DadosIniciais() {
    }

    
    //Inicializa os repositórios: lê os arquivos .txt existentes ou cria a carga inicial
     
    public static void inicializar(UsuarioRepository usuarioRepo,
                                   ProdutoRepository produtoRepo,
                                   PedidoRepository pedidoRepo) throws PersistenciaException {
        boolean precisaPopularUsuarios = !usuarioRepo.arquivoExiste();
        boolean precisaPopularProdutos = !produtoRepo.arquivoExiste();
        boolean precisaPopularPedidos = !pedidoRepo.arquivoExiste();

        // Carrega o que já existir
        usuarioRepo.carregar();
        produtoRepo.carregar();

        if (precisaPopularUsuarios || usuarioRepo.estaVazio()) {
            popularUsuarios(usuarioRepo);
        } else if (!usuarioRepo.existeLogin("admin")) {
            // Garante que sempre exista o administrador pré-cadastrado
            usuarioRepo.adicionar(new Administrador("Administrador do Sistema", "admin", "admin123"));
        }

        if (precisaPopularProdutos || produtoRepo.estaVazio()) {
            popularProdutos(produtoRepo);
        }

        pedidoRepo.carregar(usuarioRepo, produtoRepo);
        if (precisaPopularPedidos && pedidoRepo.estaVazio()) {
            popularPedidos(usuarioRepo, produtoRepo, pedidoRepo);
        }
    }

    private static void popularUsuarios(UsuarioRepository usuarioRepo) throws PersistenciaException {
        usuarioRepo.adicionar(new Administrador("Administrador do Sistema", "admin", "admin123"));
        usuarioRepo.adicionar(new Cliente("Maria Silva", "maria", "1234"));
        usuarioRepo.adicionar(new Cliente("João Pereira", "joao", "1234"));
        usuarioRepo.adicionar(new Cliente("Ana Oliveira", "ana", "1234"));
    }

    private static void popularProdutos(ProdutoRepository produtoRepo) throws PersistenciaException {
        // Produtos Físicos
        produtoRepo.adicionar(new ProdutoFisico(
                "Notebook Ultrafino 15\"", 3499.90, 101,
                "Notebook com 16GB RAM, SSD 512GB e tela Full HD.",
                "Informática", 8, 1.8));

        produtoRepo.adicionar(new ProdutoFisico(
                "Mouse Sem Fio Ergonômico", 89.90, 102,
                "Mouse óptico recarregável com 6 botões e sensor de alta precisão.",
                "Periféricos", 25, 0.25));

        produtoRepo.adicionar(new ProdutoFisico(
                "Teclado Mecânico RGB", 249.90, 103,
                "Teclado mecânico ABNT2 com switches táteis e iluminação RGB.",
                "Periféricos", 12, 0.95));

        produtoRepo.adicionar(new ProdutoFisico(
                "Livro: POO em Java", 119.50, 104,
                "Guia completo de Programação Orientada a Objetos com exemplos práticos em Java.",
                "Livros", 15, 0.70));

        produtoRepo.adicionar(new ProdutoFisico(
                "Headset Gamer Surround", 279.00, 105,
                "Fone com áudio 7.1, microfone com cancelamento de ruído e almofadas macias.",
                "Áudio", 6, 0.45));

        // Produtos Digitais
        produtoRepo.adicionar(new ProdutoDigital(
                "E-book: Padrões de Projeto", 49.90, 201,
                "Livro digital em PDF sobre os principais padrões de projeto em Java.",
                "Livros Digitais", 18.5, "https://loja.ufop.br/downloads/padroes-projeto.pdf"));

        produtoRepo.adicionar(new ProdutoDigital(
                "Curso Completo de Java e Swing", 199.00, 202,
                "Curso em vídeo com mais de 40 horas sobre desenvolvimento desktop com Java Swing.",
                "Cursos", 1450.0, "https://loja.ufop.br/downloads/curso-java-swing.zip"));

        produtoRepo.adicionar(new ProdutoDigital(
                "Licença Antivírus Pro (1 ano)", 79.90, 203,
                "Proteção completa para 1 computador com atualizações automáticas por 12 meses.",
                "Softwares", 85.0, "https://loja.ufop.br/downloads/antivirus-pro-key"));
    }

    private static void popularPedidos(UsuarioRepository usuarioRepo,
                                       ProdutoRepository produtoRepo,
                                       PedidoRepository pedidoRepo) throws PersistenciaException {
        Cliente maria = (Cliente) usuarioRepo.buscarPorLogin("maria");
        Cliente joao = (Cliente) usuarioRepo.buscarPorLogin("joao");
        Cliente ana = (Cliente) usuarioRepo.buscarPorLogin("ana");

        Produto notebook = produtoRepo.buscarPorCodigo(101);
        Produto mouse = produtoRepo.buscarPorCodigo(102);
        Produto teclado = produtoRepo.buscarPorCodigo(103);
        Produto livro = produtoRepo.buscarPorCodigo(104);
        Produto ebook = produtoRepo.buscarPorCodigo(201);
        Produto curso = produtoRepo.buscarPorCodigo(202);
        Produto antivirus = produtoRepo.buscarPorCodigo(203);

        // Pedido #1: Maria - Notebook + E-book (frete grátis >= 300), Cartão 4x (com juros), ENVIADO
        criarPedidoInicial(pedidoRepo, 1, maria,
                Arrays.asList(
                        ItemCarrinho.criarParaHistorico(notebook, 1, notebook.getPreco()),
                        ItemCarrinho.criarParaHistorico(ebook, 1, ebook.getPreco())),
                new PagamentoCartao(4),
                StatusPedido.ENVIADO,
                LocalDateTime.now().minusDays(3));

        // Pedido #2: João - 2x Mouse + 1x Livro (subtotal < 300, com frete), Pix (5% desc.), PAGO
        criarPedidoInicial(pedidoRepo, 2, joao,
                Arrays.asList(
                        ItemCarrinho.criarParaHistorico(mouse, 2, mouse.getPreco()),
                        ItemCarrinho.criarParaHistorico(livro, 1, livro.getPreco())),
                new PagamentoPix(),
                StatusPedido.PAGO,
                LocalDateTime.now().minusDays(2));

        // Pedido #3: Ana - 1x Teclado Mecânico, Boleto, AGUARDANDO_PAGAMENTO
        criarPedidoInicial(pedidoRepo, 3, ana,
                Collections.singletonList(
                        ItemCarrinho.criarParaHistorico(teclado, 1, teclado.getPreco())),
                new PagamentoBoleto(),
                StatusPedido.AGUARDANDO_PAGAMENTO,
                LocalDateTime.now().minusDays(1));

        // Pedido #4: Maria - Curso + Antivírus (somente digitais, frete grátis), Cartão 2x (sem juros), PAGO
        criarPedidoInicial(pedidoRepo, 4, maria,
                Arrays.asList(
                        ItemCarrinho.criarParaHistorico(curso, 1, curso.getPreco()),
                        ItemCarrinho.criarParaHistorico(antivirus, 1, antivirus.getPreco())),
                new PagamentoCartao(2),
                StatusPedido.PAGO,
                LocalDateTime.now().minusHours(5));
    }

    private static void criarPedidoInicial(PedidoRepository pedidoRepo, int id, Cliente cliente,
                                           List<ItemCarrinho> itens, FormaPagamento pagamento,
                                           StatusPedido status, LocalDateTime dataHora)
            throws PersistenciaException {
        double subtotal = 0.0;
        for (ItemCarrinho item : itens) {
            subtotal += item.getSubTotal();
        }
        double frete = 0.0;
        if (subtotal < 300.0) {
            for (ItemCarrinho item : itens) {
                frete += item.getProduto().calcularFrete(subtotal) * item.getQuantidade();
            }
        }
        double valorFinal = pagamento.calcularTotalPagamento(subtotal + frete);

        Pedido pedido = new Pedido(id, cliente, itens, pagamento, status, dataHora, subtotal, frete, valorFinal);
        pedidoRepo.adicionar(pedido);
    }
}
