package service;

import exception.PersistenciaException;
import repository.DadosIniciais;
import repository.PedidoRepository;
import repository.ProdutoRepository;
import repository.UsuarioRepository;

// Fachada central que inicializa e conecta todos os repositórios e serviços da loja.
public class LojaSistema {
    private final UsuarioRepository usuarioRepository;
    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    private final AutenticacaoService autenticacaoService;
    private final ProdutoService produtoService;
    private final PedidoService pedidoService;
    private final RelatorioService relatorioService;

    public LojaSistema() throws PersistenciaException {
        this.usuarioRepository = new UsuarioRepository();
        this.produtoRepository = new ProdutoRepository();
        this.pedidoRepository = new PedidoRepository();

        // Carrega arquivos .txt existentes ou popula os dados iniciais
        DadosIniciais.inicializar(usuarioRepository, produtoRepository, pedidoRepository);

        this.autenticacaoService = new AutenticacaoService(usuarioRepository);
        this.produtoService = new ProdutoService(produtoRepository);
        this.pedidoService = new PedidoService(pedidoRepository, produtoRepository);
        this.relatorioService = new RelatorioService(usuarioRepository, produtoRepository, pedidoRepository);
    }

    public AutenticacaoService getAutenticacaoService() {
        return autenticacaoService;
    }

    public ProdutoService getProdutoService() {
        return produtoService;
    }

    public PedidoService getPedidoService() {
        return pedidoService;
    }

    public RelatorioService getRelatorioService() {
        return relatorioService;
    }
}
