package develop.x.http_audit.service.accessor;

import develop.x.http_audit.properties.HttpAuditProperties;
import org.slf4j.MDC;

import java.util.Optional;

public class MdcRequestIdAccessor implements RequestIdAccessor{

    private final String requestIdKey;

    public MdcRequestIdAccessor(HttpAuditProperties prop) {
        this.requestIdKey = prop.transactionIdExtractor().mdcKey();
    }

    @Override
    public Optional<String> get() {
        return Optional.ofNullable(MDC.get(requestIdKey));
    }
}
