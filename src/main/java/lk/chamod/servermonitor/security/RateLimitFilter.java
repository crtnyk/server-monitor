package lk.chamod.servermonitor.security;

import lk.chamod.servermonitor.entity.Client;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class RateLimitFilter implements Filter {

    private final Map<UUID, Bucket> buckets = new ConcurrentHashMap<>();

    @Value("${server-monitor.rate-limit.requests-per-minute:120}")
    private int requestsPerMinute;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpRes = (HttpServletResponse) response;

        if (!httpReq.getRequestURI().startsWith("/api/")) {
            chain.doFilter(request, response);
            return;
        }

        Client client = (Client) httpReq.getAttribute(ApiKeyAuthFilter.CLIENT_ATTRIBUTE);
        if (client == null) {
            chain.doFilter(request, response);
            return;
        }

        Bucket bucket = buckets.computeIfAbsent(client.getId(), id -> createBucket());

        if (bucket.tryConsume(1)) {
            chain.doFilter(request, response);
        } else {
            log.warn("Rate limit exceeded for client: {} ({})", client.getName(), client.getId());
            httpRes.setStatus(429);
            httpRes.setContentType(MediaType.APPLICATION_JSON_VALUE);
            httpRes.setHeader("Retry-After", "60");
            httpRes.getWriter().write(
                    "{\"status\":\"error\",\"message\":\"Rate limit exceeded. Try again later.\"}"
            );
        }
    }

    private Bucket createBucket() {
        return Bucket.builder()
                .addLimit(Bandwidth.simple(requestsPerMinute, Duration.ofMinutes(1)))
                .build();
    }
}
