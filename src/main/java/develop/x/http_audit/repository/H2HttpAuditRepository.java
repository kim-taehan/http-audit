package develop.x.http_audit.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import develop.x.http_audit.model.HttpAudit;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.Collection;
import java.util.Map;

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
                    :requestHeader,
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
        String sql = """
        SELECT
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
        FROM http_audit
        ORDER BY start_time DESC
        """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new HttpAudit(
                rs.getString("request_uri"),
                rs.getString("http_method"),
                rs.getString("query_string"),
                rs.getString("client_ip"),
                rs.getString("request_id"),
                rs.getString("request_content_type"),
                fromJson(rs.getString("request_header")),
                rs.getString("request_body"),
                rs.getInt("status_code"),
                rs.getString("response_content_type"),
                rs.getString("response_body"),
                rs.getTimestamp("start_time").toLocalDateTime(),
                rs.getTimestamp("end_time").toLocalDateTime(),
                rs.getLong("elapsed_ms")
        ));
    }

    private Map fromJson(String json) {
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            return null;
        }
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}"; // fallback
        }
    }
}
