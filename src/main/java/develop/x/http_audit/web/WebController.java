package develop.x.http_audit.web;

import develop.x.http_audit.model.HttpAudit;
import develop.x.http_audit.repository.HttpAuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@RequiredArgsConstructor
public class WebController {

    private final HttpAuditRepository httpAuditRepository;

    @GetMapping
    public Collection<HttpAudit> index() {
        return httpAuditRepository.findAll();
    }
}
