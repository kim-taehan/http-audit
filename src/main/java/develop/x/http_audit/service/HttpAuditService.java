package develop.x.http_audit.service;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.util.ContentCachingRequestWrapper;

public interface HttpAuditService {
    void record(ContentCachingRequestWrapper request, HttpServletResponse responseWrapper);
}
