package develop.x.http_audit.model;

import develop.x.http_audit.extractor.BodyExtractor;
import develop.x.http_audit.extractor.ClientIpExtractor;
import develop.x.http_audit.extractor.RequestHeaderExtractor;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@RequiredArgsConstructor
public class HttpAuditFactory {

    private final RequestHeaderExtractor headerExtractor;
    private final BodyExtractor bodyExtractor;

    public HttpAudit create(ContentCachingRequestWrapper request, HttpServletResponse response) throws IOException {
        LocalDateTime startTime = getStartMs(request);
        LocalDateTime endTime = LocalDateTime.now();
        String requestId = Optional.ofNullable((String) request.getAttribute("requestId"))
                .orElse("");
        String requestBody = bodyExtractor.requestBody(request);
        ResponseInfo responseInfo = getResponseInfo(response);

        return HttpAudit.builder()
                .requestUri(request.getRequestURI())
                .httpMethod(request.getMethod())
                .queryString(request.getQueryString())
                .clientIp(ClientIpExtractor.extractIp(request))
                .requestId(requestId)
                .requestContentType(request.getContentType())
                .requestHeader(headerExtractor.extract(request))
                .requestBody(requestBody)
                .statusCode(responseInfo.statusCode())
                .responseContentType(responseInfo.responseContentType())
                .responseBody(responseInfo.responseBody())
                .startTime(startTime)
                .endTime(endTime)
                .elapsedMs(java.time.Duration.between(startTime, endTime).toMillis())
                .build();
    }

    private static LocalDateTime getStartMs(ContentCachingRequestWrapper request) {
        return Optional.ofNullable(request.getAttribute("startMs"))
                .filter(Long.class::isInstance)                       // Long 타입인지 확인
                .map(Long.class::cast)                                // Long으로 캐스팅
                .map(ms -> LocalDateTime.ofInstant(Instant.ofEpochMilli(ms), ZoneId.systemDefault())) // LocalDateTime 변환
                .orElse(LocalDateTime.now());
    }

    private ResponseInfo getResponseInfo(HttpServletResponse response) throws IOException {
        if (response instanceof ContentCachingResponseWrapper crw) {
            ResponseInfo responseInfo = ResponseInfo.from(bodyExtractor, crw);
            crw.copyBodyToResponse(); // 원본 스트림에 복사
            return responseInfo;
        } else if (response instanceof StreamingResponseWrapper srw) {
            ResponseInfo responseInfo = ResponseInfo.from(srw);
            srw.flushBuffer();
            return responseInfo;
        } else {
            return ResponseInfo.empty(response);
        }
    }

    private record ResponseInfo(String responseBody, String responseContentType, int statusCode) {
        private static ResponseInfo from(BodyExtractor bodyExtractor, ContentCachingResponseWrapper crw) {
            return new ResponseInfo(bodyExtractor.responseBody(crw), crw.getContentType(), crw.getStatus());
        }

        private static ResponseInfo empty(HttpServletResponse response) {
            return new ResponseInfo(null, response.getContentType(), response.getStatus());
        }

        private static ResponseInfo from(StreamingResponseWrapper srw) {
            return new ResponseInfo(new String(srw.toByteArray(), StandardCharsets.UTF_8), srw.getContentType(), srw.getStatus());

        }

    }
}