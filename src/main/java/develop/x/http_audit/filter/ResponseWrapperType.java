package develop.x.http_audit.filter;

import develop.x.http_audit.model.StreamingResponseWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.util.ContentCachingResponseWrapper;

import static org.springframework.web.util.WebUtils.getNativeResponse;

public enum ResponseWrapperType implements ResponseWrapperConverter{
    INITIAL_STREAMING(false, true) {
        @Override
        public HttpServletResponse convert(HttpServletResponse response) {
            return new StreamingResponseWrapper(response);
        }
    },

    INITIAL_NORMAL(false, false) {
        @Override
        public HttpServletResponse convert(HttpServletResponse response) {
            return new ContentCachingResponseWrapper(response);
        }
    },

    REUSE_STREAMING(true, true) {
        @Override
        public HttpServletResponse convert(HttpServletResponse response) {
            return java.util.Optional.ofNullable(
                    getNativeResponse(response, StreamingResponseWrapper.class)
            ).orElseGet(() -> new StreamingResponseWrapper(response));
        }
    },

    REUSE_NORMAL(true, false) {
        @Override
        public HttpServletResponse convert(HttpServletResponse response) {
            return java.util.Optional.ofNullable(
                    getNativeResponse(response, ContentCachingResponseWrapper.class)
            ).orElseGet(() -> new ContentCachingResponseWrapper(response));
        }
    };
    ;
    private final boolean asyncDispatch;
    private final boolean streaming;

    ResponseWrapperType(boolean asyncDispatch, boolean streaming) {
        this.asyncDispatch = asyncDispatch;
        this.streaming = streaming;
    }

    public static ResponseWrapperType of(boolean asyncDispatch, boolean streaming) {
        for (ResponseWrapperType type : values()) {
            if (type.asyncDispatch == asyncDispatch && type.streaming == streaming) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown combination: async=" + asyncDispatch + ", streaming=" + streaming);
    }
}
