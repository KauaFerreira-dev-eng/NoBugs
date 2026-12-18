package br.uepb.nobugs.repository;

import br.uepb.nobugs.model.Bairro;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BairroRepository extends JpaRepository<Bairro, Long> {

    /** Só os bairros que o morador pode escolher, em ordem de cidade e nome. */
    List<Bairro> findByAtivoTrueOrderByCidadeAscNomeAsc();

    /** Todos (inclusive desativados), para a tela do administrador. */
    List<Bairro> findAllByOrderByCidadeAscNomeAsc();
}
