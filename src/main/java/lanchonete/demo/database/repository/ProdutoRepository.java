package lanchonete.demo.database.repository;

import lanchonete.demo.database.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findByAtivoTrue();
    Optional<Produto> findByIdAndAtivoTrue(Long id);
    Optional<Produto> findByNomeIgnoreCaseAndAtivoTrue(String nome);
    List<Produto> findByNomeContainingIgnoreCaseAndAtivoTrue(String nome);
    boolean existsByNomeIgnoreCaseAndAtivoTrue(String nome);
}