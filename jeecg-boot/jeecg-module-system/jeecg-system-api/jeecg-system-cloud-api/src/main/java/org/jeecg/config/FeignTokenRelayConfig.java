package org.jeecg.config;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignTokenRelayConfig {

    @Bean
    public RequestInterceptor relayAuthorizationToken() {
        return template -> {
            if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
                return;
            }

            HttpServletRequest request = attributes.getRequest();
            String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (StringUtils.hasText(authorization)) {
                // CopyTokenFilter 在本服务加 Bearer；系统服务收到原始 token 后会再加一次。
                String token = authorization.replaceFirst("(?i)^Bearer\\s+", "");
                template.header(HttpHeaders.AUTHORIZATION, token);
            }
        };
    }
}
