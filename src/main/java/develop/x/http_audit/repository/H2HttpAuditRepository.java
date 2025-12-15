package develop.x.http_audit.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import develop.x.http_audit.model.HttpAudit;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class H2HttpAuditRepository implements HttpAuditRepository{
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    public void save(HttpAudit httpAudit) {

        String sql = """
                INSERT INTO http_audit (
                    request_uri,
                    http_method,
                    query_string,
                    client_ip,
                    request_id,
                    request_content_type,
                    request_header,
                    request_body,
                    status_code,
                    response_content_type,
                    response_body,
                    start_time,
                    end_time,
                    elapsed_ms
                )
                VALUES (
                    :requestUri,
                    :httpMethod,
                    :queryString,
                    :clientIp,
                    :request_id,
                    :requestContentType,
                    CAST(:requestHeader AS JSONB),
                    :requestBody,
                    :statusCode,
                    :responseContentType,
                    :responseBody,
                    :startTime,
                    :endTime,
                    :elapsedMs
                )
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("requestUri", httpAudit.requestUri())
                .addValue("httpMethod", httpAudit.httpMethod())
                .addValue("queryString", httpAudit.queryString())
                .addValue("clientIp", httpAudit.clientIp())
                .addValue("request_id", httpAudit.requestId())
                .addValue("requestContentType", httpAudit.requestContentType())
                .addValue("requestHeader", toJson(httpAudit.requestHeader()))
                .addValue("requestBody", httpAudit.requestBody())
                .addValue("statusCode", httpAudit.statusCode())
                .addValue("responseContentType", httpAudit.responseContentType())
                .addValue("responseBody", httpAudit.responseBody())
                .addValue("startTime", httpAudit.startTime())
                .addValue("endTime", httpAudit.endTime())
                .addValue("elapsedMs", httpAudit.elapsedMs());

        jdbcTemplate.update(sql, params);
    }

    @Override
    public Collection<HttpAudit> findAll() {
        return List.of();
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}"; // fallback
        }
    }
}
