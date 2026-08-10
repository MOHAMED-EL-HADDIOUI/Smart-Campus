package fr.smartcampus.infrastructure.idempotency;

import fr.smartcampus.domain.entity.IdempotencyKey;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
@Order(3)
@RequiredArgsConstructor
public class IdempotencyFilter extends OncePerRequestFilter {

    private static final String IDEMPOTENCY_HEADER = "Idempotency-Key";
    private final IdempotencyService idempotencyService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String idempotencyKey = request.getHeader(IDEMPOTENCY_HEADER);
        String method = request.getMethod();

        if ("POST".equalsIgnoreCase(method) && idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<IdempotencyKey> existing = idempotencyService.getExistingResponse(idempotencyKey);
            if (existing.isPresent()) {
                IdempotencyKey cached = existing.get();
                response.setStatus(cached.getResponseStatus());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                if (cached.getResponseBody() != null) {
                    response.getWriter().write(cached.getResponseBody()); // nosemgrep: java.lang.security.audit.xss.no-direct-response-writer.no-direct-response-writer,java.servlets.security.servletresponse-writer-xss.servletresponse-writer-xss,java.servlets.security.servletresponse-writer-xss-deepsemgrep.servletresponse-writer-xss-deepsemgrep
                    // Replays a previously serialized JSON response (Content-Type: application/json),
                    // not HTML: the stored body is generated server-side, so HTML-encoding here would
                    // corrupt the API payload rather than prevent XSS.
                }
                response.setHeader("X-Idempotency-Replayed", "true");
                return;
            }

            BufferingResponseWrapper wrappedResponse = new BufferingResponseWrapper(response);
            filterChain.doFilter(request, wrappedResponse);

            String body = wrappedResponse.getBodyAsString();
            idempotencyService.storeResponse(
                    idempotencyKey,
                    method,
                    request.getRequestURI(),
                    wrappedResponse.getStatus(),
                    body,
                    ""
            );

            wrappedResponse.copyBodyToResponse();
            return;
        }

        filterChain.doFilter(request, response);
    }

    private static class BufferingResponseWrapper extends jakarta.servlet.http.HttpServletResponseWrapper {
        private final java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        private int status = 200;

        BufferingResponseWrapper(HttpServletResponse response) {
            super(response);
        }

        @Override
        public void setStatus(int sc) {
            super.setStatus(sc);
            this.status = sc;
        }

        @Override
        public int getStatus() {
            return status;
        }

        @Override
        public java.io.PrintWriter getWriter() {
            return new java.io.PrintWriter(buffer);
        }

        @Override
        public ServletOutputStream getOutputStream() {
            return new DelegatingServletOutputStream(buffer);
        }

        String getBodyAsString() {
            return buffer.toString();
        }

        void copyBodyToResponse() throws IOException {
            if (buffer.size() > 0) {
                getResponse().getOutputStream().write(buffer.toByteArray());
                getResponse().getOutputStream().flush();
            }
        }
    }
}
