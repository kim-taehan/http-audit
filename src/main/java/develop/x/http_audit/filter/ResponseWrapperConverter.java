package develop.x.http_audit.filter;

import jakarta.servlet.http.HttpServletResponse;

public interface ResponseWrapperConverter {
    HttpServletResponse convert(HttpServletResponse response);
}
