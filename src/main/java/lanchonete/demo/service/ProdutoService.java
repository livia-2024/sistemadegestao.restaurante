package lanchonete.demo.service;

import lanchonete.demo.database.model.Produto;
import lanchonete.demo.database.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public List<Produto> listarTodos() {
        return repository.findByAtivoTrue();
    }

    public Produto buscarPorId(Long id) {
        return repository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado ou inativo com ID: " + id));
    }

    public Produto buscarPorNomeExato(String nome) {
        return repository.findByNomeIgnoreCaseAndAtivoTrue(nome)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado ou inativo com nome: " + nome));
    }

    public List<Produto> buscarPorNomeParcial(String nome) {
        return repository.findByNomeContainingIgnoreCaseAndAtivoTrue(nome);
    }

    public Produto cadastrar(Produto produto) {
        if (produto.getId() == null) {
            throw new RuntimeException("É necessário informar um ID para o produto.");
        }
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            throw new RuntimeException("O nome do produto é obrigatório.");
        }
        if (repository.existsByNomeIgnoreCaseAndAtivoTrue(produto.getNome())) {
            throw new RuntimeException("Já existe um produto ativo cadastrado com o nome: " + produto.getNome());
        }

        Optional<Produto> existente = repository.findById(produto.getId());
        if (existente.isPresent()) {
            Produto prodBanco = existente.get();
            if (prodBanco.isAtivo()) {
                throw new RuntimeException("Já existe um produto ativo cadastrado com o ID: " + produto.getId());
            }
            prodBanco.setNome(produto.getNome());
            prodBanco.setDescricao(produto.getDescricao());
            prodBanco.setPreco(produto.getPreco());
            prodBanco.setAtivo(true);
            return repository.save(prodBanco);
        }

        produto.setAtivo(true);
        return repository.save(produto);
    }

    public Produto atualizarPorId(Long id, Produto produtoAtualizado) {
        Produto produtoExistente = buscarPorId(id);
        produtoExistente.setNome(produtoAtualizado.getNome());
        produtoExistente.setDescricao(produtoAtualizado.getDescricao());
        produtoExistente.setPreco(produtoAtualizado.getPreco());
        return repository.save(produtoExistente);
    }

    public Produto atualizarPorNome(String nome, Produto produtoAtualizado) {
        Produto produtoExistente = buscarPorNomeExato(nome);
        produtoExistente.setNome(produtoAtualizado.getNome());
        produtoExistente.setDescricao(produtoAtualizado.getDescricao());
        produtoExistente.setPreco(produtoAtualizado.getPreco());
        return repository.save(produtoExistente);
    }

    public void deletarPorId(Long id) {
        Produto produto = buscarPorId(id);
        produto.setAtivo(false);
        repository.save(produto);
    }

    public void deletarPorNome(String nome) {
        Produto produto = buscarPorNomeExato(nome);
        produto.setAtivo(false);
        repository.save(produto);
    }
}