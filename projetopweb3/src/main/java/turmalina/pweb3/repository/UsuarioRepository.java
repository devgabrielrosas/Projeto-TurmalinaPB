package turmalina.pweb3.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import turmalina.pweb3.model.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByLogin(String login);
}