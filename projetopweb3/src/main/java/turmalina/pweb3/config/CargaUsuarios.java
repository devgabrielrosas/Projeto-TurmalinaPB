package turmalina.pweb3.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import turmalina.pweb3.model.entity.Usuario;
import turmalina.pweb3.model.enums.PerfilUsuario;
import turmalina.pweb3.repository.UsuarioRepository;

@Component
@Profile("carga-inicial")
public class CargaUsuarios implements ApplicationRunner {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String senhaDemo;

    public CargaUsuarios(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${APP_DEMO_PASSWORD}") String senhaDemo) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.senhaDemo = senhaDemo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        criarUsuario("admin", PerfilUsuario.ADMINISTRADOR);
        criarUsuario("pesquisador", PerfilUsuario.PESQUISADOR);
        criarUsuario("consulta", PerfilUsuario.CONSULTA);
    }

    private void criarUsuario(String login, PerfilUsuario perfil) {

        if (repository.findByLogin(login).isPresent()) {
            return;
        }

        Usuario usuario = new Usuario();

        usuario.setLogin(login);
        usuario.setSenha(passwordEncoder.encode(senhaDemo));
        usuario.setPerfil(perfil);

        repository.save(usuario);
    }
}