package develop.x.http_audit.matcher;

import develop.x.http_audit.properties.HttpAuditProperties;
import org.springframework.util.AntPathMatcher;

import java.util.HashSet;
import java.util.Set;

public class RequestLogExclusionMatcher {

    private static final Set<String> DEFAULT_EXCLUDES = Set.of(
            "/api/ch/**"
    );

    private final Set<String> excludes;
    private final AntPathMatcher matcher = new AntPathMatcher();

    public RequestLogExclusionMatcher(HttpAuditProperties prop) {
        this.excludes = new HashSet<>(prop.excludesUrl());
        this.excludes.addAll(DEFAULT_EXCLUDES);
    }

    public boolean exclude(String path) {
        return excludes.stream()
                .anyMatch(pattern -> matcher.match(pattern, path));
    }
}

