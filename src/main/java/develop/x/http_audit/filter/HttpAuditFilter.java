package develop.x.http_audit.filter;

import develop.x.http_audit.matcher.RequestLogExclusionMatcher;
import develop.x.http_audit.service.HttpAuditService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public class HttpAuditFilter extends OncePerRequestFilter {
    private final RequestLogExclusionMatcher matcher;
    private final HttpAuditService service;
    private final HttpAuditWrapperInitializer initializer;


    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return matcher.exclude(
                request.getRequestURI()
        );
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        ContentCachingRequestWrapper reqWrapper = initializer.initOrReuseRequestWrapper(request, isAsyncDispatch(request));
        HttpServletResponse resWrapper = initializer.initOrReuseResponseWrapper(response, isAsyncDispatch(reqWrapper), isStreaming(request));

        try {
            filterChain.doFilter(reqWrapper, resWrapper);
        } finally {
            if (!isAsyncStarted(reqWrapper)) {
                service.record(reqWrapper, resWrapper);
            }
        }
    }

    private boolean isStreaming(HttpServletRequest req) {
        return Optional.ofNullable(req.getHeader("Accept"))
                .map(a -> a.contains("text/event-stream"))
                .orElse(false);
    }
}
