package lanchonete.demo.service;

import lanchonete.demo.dto.ContaMesaDTO;
import lanchonete.demo.dto.ItemPedidoDTO;
import lanchonete.demo.database.model.*;
import lanchonete.demo.database.repository.MesaRepository;
import lanchonete.demo.database.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MesaService {

    private final MesaRepository mesaRepository;
    private final ProdutoRepository produtoRepository;

    public MesaService(MesaRepository mesaRepository, ProdutoRepository produtoRepository) {
        this.mesaRepository = mesaRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public ContaMesaDTO abrirMesa(Integer numeroMesa) {
        if (mesaRepository.existsByNumeroMesaAndStatus(numeroMesa, StatusMesa.ABERTA)) {
            throw new RuntimeException("A mesa " + numeroMesa + " já possui uma conta aberta.");
        }

        Mesa novaMesa = mesaRepository.save(new Mesa(numeroMesa));
        return toDTO(novaMesa);
    }

    public List<ItemPedido> listarProdutosDaConta(Integer numeroMesa) {
        return buscarMesaAberta(numeroMesa).getItens();
    }

    @Transactional
    public ContaMesaDTO adicionarItem(Integer numeroMesa, ItemPedidoDTO dto) {
        Mesa mesa = buscarMesaAberta(numeroMesa);
        Produto produto = resolverProdutoAtivo(dto.getProdutoId(), dto.getNomeProduto());

        if (dto.getQuantidade() == null || dto.getQuantidade() <= 0) {
            throw new RuntimeException("A quantidade deve ser maior que zero.");
        }

        Optional<ItemPedido> itemExistente = mesa.getItens().stream()
                .filter(i -> i.getProduto().getId().equals(produto.getId()))
                .findFirst();

        if (itemExistente.isPresent()) {
            ItemPedido item = itemExistente.get();
            item.setQuantidade(item.getQuantidade() + dto.getQuantidade());
        } else {
            ItemPedido novoItem = new ItemPedido(produto, dto.getQuantidade(), produto.getPreco());
            mesa.getItens().add(novoItem);
        }

        return toDTO(mesaRepository.save(mesa));
    }

    @Transactional
    public ContaMesaDTO atualizarQuantidadeItem(Integer numeroMesa, ItemPedidoDTO dto) {
        Mesa mesa = buscarMesaAberta(numeroMesa);
        ItemPedido item = localizarItemNaMesa(mesa, dto.getProdutoId(), dto.getNomeProduto());

        if (dto.getQuantidade() == null || dto.getQuantidade() <= 0) {
            mesa.getItens().remove(item);
        } else {
            item.setQuantidade(dto.getQuantidade());
        }

        return toDTO(mesaRepository.save(mesa));
    }

    @Transactional
    public ContaMesaDTO removerItem(Integer numeroMesa, Long produtoId, String nomeProduto) {
        Mesa mesa = buscarMesaAberta(numeroMesa);
        ItemPedido item = localizarItemNaMesa(mesa, produtoId, nomeProduto);

        mesa.getItens().remove(item);
        return toDTO(mesaRepository.save(mesa));
    }

    public ContaMesaDTO consultarContaAberta(Integer numeroMesa) {
        Mesa mesa = buscarMesaAberta(numeroMesa);
        return toDTO(mesa);
    }

    public ContaMesaDTO buscarContaPorId(Long id) {
        Mesa mesa = mesaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada com ID: " + id));
        return toDTO(mesa);
    }

    @Transactional
    public ContaMesaDTO fecharMesa(Integer numeroMesa) {
        Mesa mesa = buscarMesaAberta(numeroMesa);
        mesa.setStatus(StatusMesa.FECHADA);
        return toDTO(mesaRepository.save(mesa));
    }

    @Transactional
    public void deletarContaAberta(Integer numeroMesa) {
        Mesa mesa = buscarMesaAberta(numeroMesa);
        mesaRepository.delete(mesa);
    }

    @Transactional
    public void deletarContaPorId(Long id) {
        Mesa mesa = mesaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada com ID: " + id));
        mesaRepository.delete(mesa);
    }

    private Mesa buscarMesaAberta(Integer numeroMesa) {
        return mesaRepository.findByNumeroMesaAndStatus(numeroMesa, StatusMesa.ABERTA)
                .orElseThrow(() -> new RuntimeException("Não há conta ABERTA para a mesa " + numeroMesa));
    }

    private ContaMesaDTO toDTO(Mesa mesa) {
        return new ContaMesaDTO(
                mesa.getId(),
                mesa.getNumeroMesa(),
                mesa.getStatus(),
                mesa.getItens(),
                mesa.calcularTotal()
        );
    }

    private Produto resolverProdutoAtivo(Long produtoId, String nomeProduto) {
        if (produtoId != null) {
            return produtoRepository.findByIdAndAtivoTrue(produtoId)
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado ou indisponível com ID: " + produtoId));
        }
        if (nomeProduto != null && !nomeProduto.isBlank()) {
            return produtoRepository.findByNomeIgnoreCaseAndAtivoTrue(nomeProduto)
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado ou indisponível com nome: " + nomeProduto));
        }
        throw new RuntimeException("Informe o produtoId ou o nomeProduto.");
    }

    private ItemPedido localizarItemNaMesa(Mesa mesa, Long produtoId, String nomeProduto) {
        if (produtoId != null) {
            return mesa.getItens().stream()
                    .filter(i -> i.getProduto().getId().equals(produtoId))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Produto com ID " + produtoId + " não está lançado nesta mesa."));
        }
        if (nomeProduto != null && !nomeProduto.isBlank()) {
            return mesa.getItens().stream()
                    .filter(i -> i.getProduto().getNome().equalsIgnoreCase(nomeProduto))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Produto '" + nomeProduto + "' não está lançado nesta mesa."));
        }
        throw new RuntimeException("Informe o produtoId ou o nomeProduto.");
    }
}