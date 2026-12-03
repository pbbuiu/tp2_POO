package service;

import exception.EstoqueInsuficienteException;
import exception.PedidoInvalidoException;
import exception.PersistenciaException;
import java.util.List;
import model.Administrador;
import model.Carrinho;
import model.Cliente;
import model.FormaPagamento;
import model.ItemCarrinho;
import model.Pedido;
import model.StatusPedido;
import model.Usuario;
import repository.PedidoRepository;
import repository.ProdutoRepository;

// Serviço responsável pela finalização, consulta, atualização de status e cancelamento de pedidos, garantindo consistência de estoque e permissões.
public class PedidoService {
    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoService(PedidoRepository pedidoRepository, ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
    }

    // Finaliza a compra a partir do carrinho do cliente: 1. Valida carrinho, forma de pagamento e estoque de todos os itens. 2. Realiza a baixa de estoque (polimorficamente: apenas produtos físicos descontam). 3. Cria e persiste o pedido, atualiza o arquivo de produtos e limpa o carrinho.
    public Pedido finalizarPedido(Cliente cliente, FormaPagamento formaPagamento)
            throws PedidoInvalidoException, EstoqueInsuficienteException, PersistenciaException {
        if (cliente == null) {
            throw new PedidoInvalidoException("Cliente inválido.");
        }
        Carrinho carrinho = cliente.getCarrinho();
        if (carrinho == null || carrinho.estaVazio()) {
            throw new PedidoInvalidoException("O carrinho está vazio. Adicione produtos antes de finalizar.");
        }
        if (formaPagamento == null) {
            throw new PedidoInvalidoException("Selecione uma forma de pagamento.");
        }

        // Validação prévia atômica: verifica estoque de todos os itens antes de efetuar qualquer baixa
        for (ItemCarrinho item : carrinho.getItens()) {
            if (!item.getProduto().temEstoqueDisponivel(item.getQuantidade())) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente para '" + item.getProduto().getNome()
                                + "'. Disponível: " + item.getProduto().getEstoque()
                                + ", solicitado: " + item.getQuantidade() + ".");
            }
        }

        // Cria o pedido (capturando subtotal, frete, valor final e status inicial)
        int novoId = pedidoRepository.gerarProximoId();
        Pedido pedido = new Pedido(novoId, cliente, carrinho, formaPagamento);

        // Efetua a baixa de estoque polimorficamente
        for (ItemCarrinho item : carrinho.getItens()) {
            item.getProduto().baixarEstoque(item.getQuantidade());
        }

        // Persiste alterações em disco e limpa o carrinho
        produtoRepository.salvar();
        pedidoRepository.adicionar(pedido);
        carrinho.limpar();

        return pedido;
    }

    // Cancela um pedido respeitando permissões e regras de status, devolvendo ao estoque as quantidades de produtos físicos.
    public void cancelarPedido(int pedidoId, Usuario solicitante)
            throws PedidoInvalidoException, PersistenciaException {
        Pedido pedido = buscarPorId(pedidoId);

        if (solicitante instanceof Cliente) {
            Cliente cliente = (Cliente) solicitante;
            if (!pedido.getCliente().getLogin().equalsIgnoreCase(cliente.getLogin())) {
                throw new PedidoInvalidoException("Você não tem permissão para cancelar pedidos de outro cliente.");
            }
        } else if (!(solicitante instanceof Administrador)) {
            throw new PedidoInvalidoException("Perfil sem permissão para cancelar pedidos.");
        }

        pedido.cancelar();
        produtoRepository.salvar();
        pedidoRepository.salvar();
    }

    // Atualiza a situação de um pedido (operação exclusiva de Administrador).
    public void atualizarStatusPedido(int pedidoId, StatusPedido novoStatus, Usuario solicitante)
            throws PedidoInvalidoException, PersistenciaException {
        if (!(solicitante instanceof Administrador)) {
            throw new PedidoInvalidoException("Apenas administradores podem atualizar o status dos pedidos.");
        }

        Pedido pedido = buscarPorId(pedidoId);
        pedido.atualizarStatus(novoStatus);

        // Salva também produtos caso o novo status seja CANCELADO (devolução de estoque)
        produtoRepository.salvar();
        pedidoRepository.salvar();
    }

    public Pedido buscarPorId(int id) throws PedidoInvalidoException {
        Pedido pedido = pedidoRepository.buscarPorId(id);
        if (pedido == null) {
            throw new PedidoInvalidoException("Pedido #" + id + " não encontrado.");
        }
        return pedido;
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.listarTodos();
    }

    public List<Pedido> listarPorCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo.");
        }
        return pedidoRepository.listarPorCliente(cliente.getLogin());
    }
}
