package br.edu.ads.nexus.service;
import br.edu.ads.nexus.dto.*;
import br.edu.ads.nexus.exception.*;
import br.edu.ads.nexus.model.*;
import br.edu.ads.nexus.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
@Service
public class VendaService {
    @Autowired private VendaRepository vendaRepo;
    @Autowired private ProdutoRepository produtoRepo;
    @Autowired private ClienteRepository clienteRepo;
    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private ItemVendaRepository itemVendaRepo;

    public List<Venda> listarTodas() { return vendaRepo.findAll(); }
    public Venda buscarPorId(Long id) {
        return vendaRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Venda", id));
    }
    public List<Venda> listarPorCliente(Long clienteId) { return vendaRepo.findByClienteId(clienteId); }

    @Transactional
    public Venda registrar(VendaDTO dto) {
        Cliente cliente = clienteRepo.findById(dto.getClienteId())
            .orElseThrow(() -> new ResourceNotFoundException("Cliente", dto.getClienteId()));

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario usuario = usuarioRepo.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        // Valida estoque antes de tudo
        for (ItemVendaDTO itemDto : dto.getItens()) {
            Produto p = produtoRepo.findById(itemDto.getProdutoId())
                .orElseThrow(() -> new ResourceNotFoundException("Produto", itemDto.getProdutoId()));
            if (p.getQuantidade() < itemDto.getQuantidade())
                throw new BusinessException("Estoque insuficiente para: " + p.getNome()
                    + " (disponível: " + p.getQuantidade() + ", solicitado: " + itemDto.getQuantidade() + ")");
        }

        Venda venda = new Venda();
        venda.setCliente(cliente);
        venda.setUsuario(usuario);
        venda = vendaRepo.save(venda);

        BigDecimal total = BigDecimal.ZERO;
        List<ItemVenda> itens = new ArrayList<>();

        for (ItemVendaDTO itemDto : dto.getItens()) {
            Produto p = produtoRepo.findById(itemDto.getProdutoId()).get();
            BigDecimal subtotal = p.getPreco().multiply(new BigDecimal(itemDto.getQuantidade()));

            ItemVenda item = new ItemVenda();
            item.setProduto(p);
            item.setVenda(venda);
            item.setQuantidade(itemDto.getQuantidade());
            item.setPrecoUnitario(p.getPreco());
            item.setSubtotal(subtotal);
            itemVendaRepo.save(item);
            itens.add(item);

            // Deduz estoque
            p.setQuantidade(p.getQuantidade() - itemDto.getQuantidade());
            produtoRepo.save(p);

            total = total.add(subtotal);
        }

        venda.setValorTotal(total);
        venda.setItens(itens);
        return vendaRepo.save(venda);
    }

    @Transactional
    public void excluir(Long id) {
        Venda venda = vendaRepo.findById(id)
            .orElseThrow(() -> new br.edu.ads.nexus.exception.ResourceNotFoundException("Venda", id));
        // Estorna o estoque
        for (ItemVenda item : venda.getItens()) {
            Produto p = item.getProduto();
            p.setQuantidade(p.getQuantidade() + item.getQuantidade());
            produtoRepo.save(p);
        }
        vendaRepo.deleteById(id);
    }
}