package develop.x.http_audit.service.accessor;

import java.util.Optional;

public interface RequestIdAccessor {
    Optional<String> get();
}
