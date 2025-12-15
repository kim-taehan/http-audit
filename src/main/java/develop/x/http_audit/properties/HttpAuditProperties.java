package develop.x.http_audit.properties;


import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Builder
@ConfigurationProperties(prefix = "http-audit")
public record HttpAuditProperties (
        boolean enabled,
        TransactionIdExtractor transactionIdExtractor,
        List<String> excludesUrl,
        BlockingQueueInfo blockingQueue, 
        List<String> requestHeaders,
        Integer maxBodySize
) {

    public HttpAuditProperties {
        if(excludesUrl == null) excludesUrl = List.of();
        if(requestHeaders == null) requestHeaders = List.of();
        if(maxBodySize == null) maxBodySize = 4096;
    }

    public record TransactionIdExtractor(
            String method,   // mdc, new
            String mdcKey
    ) {

        public TransactionIdExtractor {
            if (method == null) method = "mdc";
            if (mdcKey == null) mdcKey = "requestId";
        }
    }

    public record BlockingQueueInfo(
            int queueCapacity,
            String threadNamePrefix,
            int threadPoolSize
    ) {
        public BlockingQueueInfo {
            if (threadNamePrefix == null) threadNamePrefix = "http-audit-queue";
            if (queueCapacity <= 0) queueCapacity = 1000;
            if (threadPoolSize <= 0) threadPoolSize = 1;
        }
    }
}