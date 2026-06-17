package br.edu.ads.nexus.repository;
import br.edu.ads.nexus.model.Setup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface SetupRepository extends JpaRepository<Setup, Long> {}
