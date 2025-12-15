package develop.x.http_audit.extractor;

import develop.x.http_audit.properties.HttpAuditProperties;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.nio.charset.StandardCharsets;

public class BodyExtractor {

    private final Integer maxBodySize;

    public BodyExtractor(HttpAuditProperties prop) {
        this.maxBodySize = prop.maxBodySize();
    }

    public String requestBody(ContentCachingRequestWrapper request) {
        byte[] content = request.getContentAsByteArray();
        if (content.length == 0) {
            return null;
        }
        return toLimitedString(content);
    }

    public String responseBody(ContentCachingResponseWrapper response) {
        byte[] content = response.getContentAsByteArray();
        if (content.length == 0) {
            return null;
        }
        return toLimitedString(content);
    }

    private String toLimitedString(byte[] content) {
        if (content.length > maxBodySize) {
            return new String(content, 0, maxBodySize, StandardCharsets.UTF_8) + "...(truncated)";
        }
        return new String(content, StandardCharsets.UTF_8);
    }
}
