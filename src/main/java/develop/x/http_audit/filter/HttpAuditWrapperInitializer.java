package develop.x.http_audit.filter;

import develop.x.http_audit.service.accessor.RequestIdAccessor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.WebUtils;

import java.util.Optional;

public class HttpAuditWrapperInitializer {

    private final RequestIdAccessor requestIdAccessor;

    public HttpAuditWrapperInitializer(RequestIdAccessor requestIdAccessor) {
        this.requestIdAccessor = requestIdAccessor;
    }

    public ContentCachingRequestWrapper initOrReuseRequestWrapper(
            HttpServletRequest request,
            boolean asyncDispatch
    ) {
        if (!asyncDispatch) {
            return initInitialRequestWrapper(request);
        }
        return reuseOrCreateRequestWrapper(request);
    }

    private ContentCachingRequestWrapper initInitialRequestWrapper(HttpServletRequest request) {
        request.setAttribute("startMs", System.currentTimeMillis());
        request.setAttribute("requestId", requestIdAccessor.get().orElse(""));
        return new ContentCachingRequestWrapper(request, 2048);
    }

    private ContentCachingRequestWrapper reuseOrCreateRequestWrapper(HttpServletRequest request) {
        return Optional.ofNullable(
                    WebUtils.getNativeRequest(request, ContentCachingRequestWrapper.class)
                ).orElseGet(() -> new ContentCachingRequestWrapper(request, 2048));
    }

    public HttpServletResponse initOrReuseResponseWrapper(
            HttpServletResponse response,
            boolean asyncDispatch,
            boolean streaming
    ) {
        return ResponseWrapperType.of(asyncDispatch, streaming)
                .convert(response);
    }
}
