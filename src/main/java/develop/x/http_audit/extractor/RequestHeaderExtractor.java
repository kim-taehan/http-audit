package develop.x.http_audit.extractor;

import develop.x.http_audit.properties.HttpAuditProperties;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class RequestHeaderExtractor {

    private final HttpAuditProperties prop;

    public Map<String, Object> extract(HttpServletRequest request) {
        return prop.requestHeaders().stream()
                .collect(Collectors.toMap(
                        key -> key,
                        key -> Optional.ofNullable(request.getHeader(key)).orElse("")
                ));
    }
}
