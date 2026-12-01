package lanchonete.demo.controller;

import lanchonete.demo.database.model.ItemPedido;
import lanchonete.demo.dto.ContaMesaDTO;
import lanchonete.demo.dto.ItemPedidoDTO;
import lanchonete.demo.service.MesaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mesas")
public class MesaController {
    private final MesaService mesaService;

    public MesaController(MesaService mesaService) {
        this.mesaService = mesaService;
    }

    @PostMapping("/{numeroMesa}/abrir")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public ResponseEntity<ContaMesaDTO> abrirMesa(@PathVariable("numeroMesa") Integer numeroMesa) {
        return ResponseEntity.ok(mesaService.abrirMesa(numeroMesa));
    }

    @GetMapping("/{numeroMesa}/itens")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public ResponseEntity<List<ItemPedido>> listarItens(@PathVariable("numeroMesa") Integer numeroMesa) {
        return ResponseEntity.ok(mesaService.listarProdutosDaConta(numeroMesa));
    }

    @PostMapping("/{numeroMesa}/pedidos")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public ResponseEntity<ContaMesaDTO> adicionarItem(
            @PathVariable("numeroMesa") Integer numeroMesa,
            @RequestBody ItemPedidoDTO dto) {
        return ResponseEntity.ok(mesaService.adicionarItem(numeroMesa, dto));
    }

    @PutMapping("/{numeroMesa}/pedidos")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public ResponseEntity<ContaMesaDTO> atualizarItem(
            @PathVariable("numeroMesa") Integer numeroMesa,
            @RequestBody ItemPedidoDTO dto) {
        return ResponseEntity.ok(mesaService.atualizarQuantidadeItem(numeroMesa, dto));
    }

    @DeleteMapping("/{numeroMesa}/pedidos")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public ResponseEntity<ContaMesaDTO> removerItem(
            @PathVariable("numeroMesa") Integer numeroMesa,
            @RequestParam(value = "produtoId", required = false) Long produtoId,
            @RequestParam(value = "nomeProduto", required = false) String nomeProduto) {
        return ResponseEntity.ok(mesaService.removerItem(numeroMesa, produtoId, nomeProduto));
    }

    @GetMapping("/{numeroMesa}/conta")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public ResponseEntity<ContaMesaDTO> consultarContaAberta(@PathVariable("numeroMesa") Integer numeroMesa) {
        return ResponseEntity.ok(mesaService.consultarContaAberta(numeroMesa));
    }

    @GetMapping("/contas/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public ResponseEntity<ContaMesaDTO> buscarContaPorId(@PathVariable("id") Long id) {
        return ResponseEntity.ok(mesaService.buscarContaPorId(id));
    }

    @PostMapping("/{numeroMesa}/fechar")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public ResponseEntity<ContaMesaDTO> fecharMesa(@PathVariable("numeroMesa") Integer numeroMesa) {
        return ResponseEntity.ok(mesaService.fecharMesa(numeroMesa));
    }

    @DeleteMapping("/{numeroMesa}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletarContaAberta(@PathVariable("numeroMesa") Integer numeroMesa) {
        mesaService.deletarContaAberta(numeroMesa);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/contas/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletarContaPorId(@PathVariable("id") Long id) {
        mesaService.deletarContaPorId(id);
        return ResponseEntity.noContent().build();
    }
}