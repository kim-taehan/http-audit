package develop.x.http_audit.repository;

import develop.x.http_audit.model.HttpAudit;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
public class MemoryHttpAuditRepository implements HttpAuditRepository {

    Collection<HttpAudit> auditList = new CopyOnWriteArrayList<>();

    @Override
    public void save(HttpAudit httpAudit) {
        boolean add = auditList.add(httpAudit);
        log.debug("add: {}", add);
    }

    @Override
    public Collection<HttpAudit> findAll() {
        return Collections.unmodifiableCollection(auditList);
    }
}
