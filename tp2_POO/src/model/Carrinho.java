package model;

import exception.EstoqueInsuficienteException;
import java.util.ArrayList;

// Gerencia os itens selecionados pelo cliente antes da finalização do pedido.
public class Carrinho {
    private ArrayList<ItemCarrinho> itens;

    public Carrinho() {
        this.itens = new ArrayList<>();
    }

    public double calcularSubTotal() {
        double total = 0;
        for (ItemCarrinho item : this.itens) {
            total += item.getSubTotal();
        }
        return total;
    }

    public double calcularFreteTotal() {
        double subtotal = this.calcularSubTotal();
        if (subtotal >= 300.0) {
            return 0.0;
        }

        double totalFrete = 0;
        for (ItemCarrinho item : this.itens) {
            totalFrete += item.getProduto().calcularFrete(subtotal) * item.getQuantidade();
        }
        return totalFrete;
    }

    public double calcularValorFinal(FormaPagamento pagamento) {
        if (pagamento == null) {
            throw new IllegalArgumentException("Nenhuma forma de pagamento selecionada.");
        }
        double totalBase = this.calcularSubTotal() + this.calcularFreteTotal();
        return pagamento.calcularTotalPagamento(totalBase);
    }

    public void adicionarProduto(Produto produto, int quantidade) throws EstoqueInsuficienteException {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que 0.");
        }

        for (ItemCarrinho item : this.itens) {
            if (item.getProduto().getCodigo() == produto.getCodigo()) {
                item.setQuantidade(item.getQuantidade() + quantidade);
                return;
            }
        }
        this.itens.add(new ItemCarrinho(produto, quantidade));
    }

    public boolean removerProduto(int codigo) {
        for (int i = 0; i < this.itens.size(); i++) {
            if (this.itens.get(i).getProduto().getCodigo() == codigo) {
                this.itens.remove(i);
                return true;
            }
        }
        return false;
    }

    public void alterarQuantidade(int codigo, int quantidade) throws EstoqueInsuficienteException {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }
        if (quantidade == 0) {
            this.removerProduto(codigo);
            return;
        }

        for (ItemCarrinho item : this.itens) {
            if (item.getProduto().getCodigo() == codigo) {
                item.setQuantidade(quantidade);
                return;
            }
        }
        throw new IllegalArgumentException("Produto não encontrado no carrinho.");
    }

    public ArrayList<ItemCarrinho> getItens() {
        return this.itens;
    }

    public boolean estaVazio() {
        return this.itens.isEmpty();
    }

    public void limpar() {
        this.itens.clear();
    }
}
