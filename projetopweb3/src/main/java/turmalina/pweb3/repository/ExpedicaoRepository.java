package turmalina.pweb3.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import turmalina.pweb3.model.entity.Expedicao;

public interface ExpedicaoRepository extends JpaRepository<Expedicao, Long>, ExpedicaoRepositoryCustom {
    
    boolean existsByCodigo(String codigo);
    boolean existsByCodigoAndIdNot(String codigo, Long id);

}
