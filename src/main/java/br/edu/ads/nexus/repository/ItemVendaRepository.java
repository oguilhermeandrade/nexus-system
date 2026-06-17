package br.edu.ads.nexus.repository;
import br.edu.ads.nexus.model.ItemVenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface ItemVendaRepository extends JpaRepository<ItemVenda, Long> {}
