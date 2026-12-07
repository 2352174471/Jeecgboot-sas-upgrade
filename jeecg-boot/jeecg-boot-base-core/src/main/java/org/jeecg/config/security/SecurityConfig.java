package org.jeecg.config.security;

import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.ECKey;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.config.security.app.AppGrantAuthenticationConvert;
import org.jeecg.config.security.app.AppGrantAuthenticationProvider;
import org.jeecg.config.security.password.PasswordGrantAuthenticationConvert;
import org.jeecg.config.security.password.PasswordGrantAuthenticationProvider;
import org.jeecg.config.security.phone.PhoneGrantAuthenticationConvert;
import org.jeecg.config.security.phone.PhoneGrantAuthenticationProvider;
import org.jeecg.config.security.social.SocialGrantAuthenticationConvert;
import org.jeecg.config.security.social.SocialGrantAuthenticationProvider;
import org.jeecg.config.shiro.ignore.InMemoryIgnoreAuth;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.CollectionUtils;
import org.springframework.web.cors.CorsConfiguration;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * spring authorization server核心配置
 * @author eightmonth@qq.com
 * @date 2024/1/2 9:29
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@AllArgsConstructor
@Slf4j
public class SecurityConfig {

    private static final AntPathMatcher ANT_PATH_MATCHER = new AntPathMatcher();

    // Preserve the existing Ant patterns, including wildcards in the middle of a path.
    private static RequestMatcher antRequestMatcher(String pattern) {
        Assert.hasText(pattern, "Request path pattern must not be empty");
        if ("/**".equals(pattern) || "**".equals(pattern)) {
            return request -> true;
        }
        if (pattern.endsWith("/**") && pattern.indexOf('*') == pattern.length() - 2
                && pattern.indexOf('?') < 0 && pattern.indexOf('{') < 0 && pattern.indexOf('}') < 0) {
            String prefix = pattern.substring(0, pattern.length() - 3);
            return request -> {
                String path = requestPath(request);
                return prefix.equals(path) || path != null && path.startsWith(prefix + "/");
            };
        }
        return request -> ANT_PATH_MATCHER.match(pattern, requestPath(request));
    }

    private static String requestPath(jakarta.servlet.http.HttpServletRequest request) {
        String servletPath = request.getServletPath();
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            return servletPath;
        }
        return StringUtils.hasLength(servletPath) ? servletPath + pathInfo : pathInfo;
    }

    private JdbcTemplate jdbcTemplate;
    private OAuth2AuthorizationService authorizationService;
    private JeecgAuthenticationConvert jeecgAuthenticationConvert;

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http)
            throws Exception {
        // 使用新的配置方式替代弃用的applyDefaultSecurity
        http.securityMatcher(antRequestMatcher("/oauth2/**"))
                .authorizeHttpRequests(authorize ->
                        authorize.anyRequest().authenticated()
                )
                .csrf(csrf -> csrf.disable())
                .with(new OAuth2AuthorizationServerConfigurer(), oauth2 -> {
                    oauth2
                            .tokenEndpoint(tokenEndpoint -> tokenEndpoint
                                    .accessTokenRequestConverter(new PasswordGrantAuthenticationConvert())
                                    .authenticationProvider(new PasswordGrantAuthenticationProvider(authorizationService, tokenGenerator()))
                            )
                            .tokenEndpoint(tokenEndpoint -> tokenEndpoint
                                    .accessTokenRequestConverter(new PhoneGrantAuthenticationConvert())
                                    .authenticationProvider(new PhoneGrantAuthenticationProvider(authorizationService, tokenGenerator()))
                            )
                            .tokenEndpoint(tokenEndpoint -> tokenEndpoint
                                    .accessTokenRequestConverter(new AppGrantAuthenticationConvert())
                                    .authenticationProvider(new AppGrantAuthenticationProvider(authorizationService, tokenGenerator()))
                            )
                            .tokenEndpoint(tokenEndpoint -> tokenEndpoint
                                    .accessTokenRequestConverter(new SocialGrantAuthenticationConvert())
                                    .authenticationProvider(new SocialGrantAuthenticationProvider(authorizationService, tokenGenerator()))
                            )
                            //开启OpenID Connect 1.0（其中oidc为OpenID Connect的缩写）。 访问 /.well-known/openid-configuration即可获取认证信息
                            .oidc(Customizer.withDefaults());
                });

        //请求接口异常处理：无Token和Token无效的情况
        http.exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, authException) -> {
                    // 记录详细的异常信息 - 未认证
                    log.error("接口访问失败(未认证)，请求路径：{}，错误信息：{}", request.getRequestURI(), authException.getMessage(), authException);
                    JwtUtil.responseError(response, 401, "Token无效或已过期");
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    // 记录详细的异常信息 - token无效或权限不足
                    log.error("接口访问失败(token无效或权限不足)，请求路径：{}，错误信息：{}", request.getRequestURI(), accessDeniedException.getMessage(), accessDeniedException);
                    JwtUtil.responseError(response, 403, "权限不足");
                })
        );

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http)
            throws Exception {
        http
                //设置所有请求都需要认证，未认证的请求都被重定向到login页面进行登录
                .authorizeHttpRequests((authorize) -> authorize
                        .requestMatchers(InMemoryIgnoreAuth.get().stream().map(SecurityConfig::antRequestMatcher).toArray(RequestMatcher[]::new)).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/cas/client/validateLogin")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/randomImage/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/checkCaptcha")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/login")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/mLogin")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/logout")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/thirdLogin/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/getEncryptedString")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/sms")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/phoneLogin")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/user/checkOnlyUser")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/user/register")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/user/phoneVerification")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/user/passwordChange")).permitAll()
                        .requestMatchers(antRequestMatcher("/auth/2step-code")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/common/static/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/common/pdf/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/generic/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/getLoginQrcode/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/getQrcodeToken/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/checkAuth")).permitAll()
                        .requestMatchers(antRequestMatcher("/")).permitAll()
                        .requestMatchers(antRequestMatcher("/doc.html")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.js")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.css")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.html")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.svg")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.pdf")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.jpg")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.png")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.gif")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.ico")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.ttf")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.woff")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.woff2")).permitAll()
                        .requestMatchers(antRequestMatcher("/druid/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/swagger-ui.html")).permitAll()
                        .requestMatchers(antRequestMatcher("/swagger**/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/webjars/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/v3/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/WW_verify*")).permitAll()
                        .requestMatchers(antRequestMatcher("/sys/annountCement/show/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/api/getUserInfo")).permitAll()

                        .requestMatchers(antRequestMatcher("/**/*.js.map")).permitAll()
                        .requestMatchers(antRequestMatcher("/**/*.css.map")).permitAll()
                        //大屏模板例子
                        .requestMatchers(antRequestMatcher("/test/bigScreen/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/bigscreen/template1/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/bigscreen/template1/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/websocket/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/newsWebsocket/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/vxeSocket/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/test/seata/**")).permitAll()
                        .requestMatchers(antRequestMatcher("/error")).permitAll()
                        .requestMatchers(antRequestMatcher("/openapi/call/**")).permitAll()
                        // APP版本信息
                        .requestMatchers(antRequestMatcher("/sys/version/app3version")).permitAll()
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
                .cors(cors -> cors
                        .configurationSource(req -> {
                            CorsConfiguration config = new CorsConfiguration();
                            config.applyPermitDefaultValues();
                            config.setAllowedMethods(Arrays.asList("HEAD", "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
                            return config;
                        }))
                .csrf(AbstractHttpConfigurer::disable)
                // 配置OAuth2资源服务器，并添加JWT异常处理
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jeecgAuthenticationConvert))
                        .authenticationEntryPoint((request, response, authException) -> {
                            // 处理JWT解析失败的情况
                            log.error("JWT验证失败，请求路径：{}，错误信息：{}", request.getRequestURI(), authException.getMessage(), authException);
                            JwtUtil.responseError(response, 401, "Token无效或已过期");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            // 处理权限不足的情况
                            log.error("权限验证失败，请求路径：{}，错误信息：{}", request.getRequestURI(), accessDeniedException.getMessage(), accessDeniedException);
                            JwtUtil.responseError(response, 403, "权限不足");
                        })
                )
                // 全局异常处理
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            // 记录详细的异常信息 - 未认证
                            log.error("接口访问失败(未认证)，请求路径：{}，错误信息：{}", request.getRequestURI(), authException.getMessage(), authException);
                            JwtUtil.responseError(response, 401, "Token无效或已过期");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            // 记录详细的异常信息 - token无效或权限不足
                            log.error("接口访问失败(token无效或权限不足)，请求路径：{}，错误信息：{}", request.getRequestURI(), accessDeniedException.getMessage(), accessDeniedException);
                            JwtUtil.responseError(response, 403, "权限不足");
                        })
                );
        return http.build();
    }

    /**
     * 数据库保存注册客户端信息
     */
    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        return new JdbcRegisteredClientRepository(jdbcTemplate);
    }

    /**
     *配置 JWK，为JWT(id_token)提供加密密钥，用于加密/解密或签名/验签
     * JWK详细见：https://datatracker.ietf.org/doc/html/draft-ietf-jose-json-web-key-41
     */
    @Bean
    @SneakyThrows
    public JWKSource<SecurityContext> jwkSource() {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("EC");
        // 如果不设置secureRandom，会存在一个问题，当应用重启后，原有的token将会全部失效，因为重启的keyPair与之前已经不同
        SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
        // 重要！生产环境需要修改！
        secureRandom.setSeed("jeecg".getBytes());
        keyPairGenerator.initialize(256, secureRandom);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        ECPublicKey publicKey = (ECPublicKey) keyPair.getPublic();
        ECPrivateKey privateKey = (ECPrivateKey) keyPair.getPrivate();

        ECKey jwk = new ECKey.Builder(Curve.P_256, publicKey)
                .privateKey(privateKey)
                .keyID("jeecg")
                .build();
        JWKSet jwkSet = new JWKSet(jwk);
        return new ImmutableJWKSet<>(jwkSet);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }

    /**
     * 配置jwt解析器
     */
    @Bean
    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
    }

    /**
     *配置token生成器
     */
    @Bean
    OAuth2TokenGenerator<?> tokenGenerator() {
        JwtGenerator jwtGenerator = new JwtGenerator(new NimbusJwtEncoder(jwkSource()));
        OAuth2AccessTokenGenerator accessTokenGenerator = new OAuth2AccessTokenGenerator();
        OAuth2RefreshTokenGenerator refreshTokenGenerator = new OAuth2RefreshTokenGenerator();
        return new DelegatingOAuth2TokenGenerator(
                new JeecgOAuth2AccessTokenGenerator(new NimbusJwtEncoder(jwkSource())),
                new OAuth2RefreshTokenGenerator()
        );
    }
}