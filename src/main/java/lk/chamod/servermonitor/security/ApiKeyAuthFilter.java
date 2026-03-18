package lk.chamod.servermonitor.security;

import lk.chamod.servermonitor.entity.Client;
import lk.chamod.servermonitor.service.ApiKeyService;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApiKeyAuthFilter implements Filter {

    public static final String CLIENT_ATTRIBUTE = "authenticatedClient";
    private static final String API_KEY_HEADER = "X-API-Key";

    private final ApiKeyService apiKeyService;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpRes = (HttpServletResponse) response;

        String path = httpReq.getRequestURI();

        if (isPublicPath(path) || !path.startsWith("/api/")) {
            chain.doFilter(request, response);
            return;
        }

        String apiKey = httpReq.getHeader(API_KEY_HEADER);
        if (apiKey == null || apiKey.isBlank()) {
            sendUnauthorized(httpRes, "Missing API key. Provide X-API-Key header.");
            return;
        }

        Optional<Client> client = apiKeyService.authenticate(apiKey);
        if (client.isEmpty()) {
            log.warn("Invalid API key attempt from {}", httpReq.getRemoteAddr());
            sendUnauthorized(httpRes, "Invalid or inactive API key.");
            return;
        }

        httpReq.setAttribute(CLIENT_ATTRIBUTE, client.get());
        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        return path.equals("/health")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/actuator");
    }

    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(
                "{\"status\":\"error\",\"message\":\"" + message + "\"}"
        );
    }
}
