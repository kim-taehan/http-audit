package develop.x.http_audit.repository;

import develop.x.http_audit.model.HttpAudit;

import java.util.Collection;

public interface HttpAuditRepository {

    void save(HttpAudit httpAudit);

    Collection<HttpAudit> findAll();
}
