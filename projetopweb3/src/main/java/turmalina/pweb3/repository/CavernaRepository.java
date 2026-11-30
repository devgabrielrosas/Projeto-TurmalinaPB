package turmalina.pweb3.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import turmalina.pweb3.model.entity.Caverna;

public interface CavernaRepository extends JpaRepository<Caverna, Long> {

    boolean existsByCodigoAmbiental(String codigoAmbiental);

    boolean existsByCodigoAmbientalAndIdNot(String codigoAmbiental, Long id);
}
