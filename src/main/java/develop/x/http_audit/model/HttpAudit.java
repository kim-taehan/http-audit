package develop.x.http_audit.model;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;

@Builder(toBuilder = true)
public record HttpAudit (
        String requestUri,
        String httpMethod,
        String queryString,
        String clientIp,
        String requestId,

        String requestContentType,
        Map<String, Object> requestHeader,
        String requestBody,

        int statusCode,
        String responseContentType,
        String responseBody,
        LocalDateTime startTime,
        LocalDateTime endTime,
        long elapsedMs
) {
}
