package br.uepb.nobugs.controller;

import br.uepb.nobugs.dto.BairroRequest;
import br.uepb.nobugs.dto.BairroResponse;
import br.uepb.nobugs.service.BairroService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bairros")
public class BairroController {

    private final BairroService service;

    public BairroController(BairroService service) {
        this.service = service;
    }

    /** GET /bairros: os bairros ativos, para o filtro de órgão e admin. Só ORGAO e ADMIN (regra em SecurityConfig). */
    @GetMapping
    public List<BairroResponse> ativos() {
        return service.listarAtivos().stream().map(BairroResponse::from).toList();
    }

    /** GET /bairros/todos: inclui os desativados. Só ADMIN (regra em SecurityConfig). */
    @GetMapping("/todos")
    public List<BairroResponse> todos(Authentication autenticacao) {
        return service.listarTodos(autenticacao.getName()).stream().map(BairroResponse::from).toList();
    }

    /** POST /bairros: cadastra um bairro. Só ADMIN. 201 se cadastrou, 409 se já existe o mesmo nome na cidade. */
    @PostMapping
    public ResponseEntity<BairroResponse> cadastrar(@Valid @RequestBody BairroRequest request,
                                                    Authentication autenticacao) {
        BairroResponse corpo = BairroResponse.from(service.cadastrar(request, autenticacao.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(corpo);
    }

    /** PATCH /bairros/{id}/desativar: some da escolha, mas as ocorrências antigas continuam ligadas. Só ADMIN. */
    @PatchMapping("/{id}/desativar")
    public BairroResponse desativar(@PathVariable Long id, Authentication autenticacao) {
        return BairroResponse.from(service.alterarAtivo(id, false, autenticacao.getName()));
    }

    /** PATCH /bairros/{id}/reativar: volta a aparecer na escolha. Só ADMIN. */
    @PatchMapping("/{id}/reativar")
    public BairroResponse reativar(@PathVariable Long id, Authentication autenticacao) {
        return BairroResponse.from(service.alterarAtivo(id, true, autenticacao.getName()));
    }
}
