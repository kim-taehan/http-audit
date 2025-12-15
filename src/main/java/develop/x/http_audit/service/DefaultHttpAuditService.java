package develop.x.http_audit.service;

import develop.x.http_audit.bloackingqueue.HttpAuditBlockingQueue;
import develop.x.http_audit.model.HttpAudit;
import develop.x.http_audit.model.HttpAuditFactory;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;


@Slf4j
@RequiredArgsConstructor
public class DefaultHttpAuditService implements HttpAuditService {

    private final HttpAuditBlockingQueue blockingQueue;

    private final HttpAuditFactory httpAuditFactory;

    @Override
    public void record(ContentCachingRequestWrapper request, HttpServletResponse response) {

        try {
            HttpAudit httpAudit = httpAuditFactory.create(request, response);
            blockingQueue.add(httpAudit); // 용량 초과 시 IllegalStateException 발생
        } catch (IllegalStateException e) {
            log.warn("HttpAuditBlockingQueue is full {}", e.getMessage());
        } catch (IOException e) {
            log.error("Failed to create HttpAudit = {}", e.getMessage());
        }
    }


}
