package cn.edu.xmu.javaee.productdemo.config;

import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class OperatorResolver {

    private static final Pattern JSON_NAME = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");
    private static final String DEFAULT_OPERATOR = "system";

    public String resolve(ServerWebExchange exchange) {
        String explicit = exchange.getRequest().getHeaders().getFirst("X-User-Name");
        if (explicit != null && !explicit.isBlank()) {
            return explicit;
        }
        String authorization = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (authorization != null) {
            Matcher matcher = JSON_NAME.matcher(authorization);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }
        return DEFAULT_OPERATOR;
    }
}