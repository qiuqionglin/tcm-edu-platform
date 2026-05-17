package org.clzql.spring_admin.util;

import com.alibaba.fastjson.JSON;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.TokenExpiredException;
import jakarta.servlet.http.HttpServletRequest;
import org.clzql.spring_admin.exception.TokenException;
import org.clzql.spring_admin.exception.UnLoginException;
import org.clzql.spring_admin.dto.UserToken;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;

@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtUtil {

    // 存进客户端的token的key名
    public static final String TOKEN_KEY = "TOKEN";

    private static String header;       // 配置项通过Spring注入
    private static String tokenPrefix;
    private static String secret;
    private static long expireTime;

    public static String createToken(String sub) {
        return tokenPrefix + JWT.create()
                .withSubject(sub)
                .withExpiresAt(new Date(System.currentTimeMillis() + expireTime))
                .sign(Algorithm.HMAC512(secret));
    }

    public static String validateToken(String token) throws TokenException {
        try {
            return JWT.require(Algorithm.HMAC512(secret))
                    .build()
                    .verify(token.replace(tokenPrefix, ""))
                    .getSubject();
        } catch (TokenExpiredException e) {
            throw new TokenException("token已经过期");
        } catch (Exception e) {
            throw new TokenException("token验证失败");
        }
    }

    public static boolean isNeedUpdate(String token) throws TokenException {
        try {
            Date expiresAt = JWT.require(Algorithm.HMAC512(secret))
                    .build()
                    .verify(token.replace(tokenPrefix, ""))
                    .getExpiresAt();
            return (expiresAt.getTime() - System.currentTimeMillis()) < (expireTime >> 1);
        } catch (TokenExpiredException e) {
            return true;
        }
    }

    public UserToken getUserToken(String token) {
        if (!StringUtils.hasText(token)) {
            throw new UnLoginException();
        }
        try {
            String userJSON = this.validateToken(token);
            return JSON.parseObject(userJSON, UserToken.class);
        } catch (TokenException e) {
            return null;
        }
    }

    public UserToken getUserTokenFromRequest() {
        String token = getTokenFromRequest();
        return this.getUserToken(token);
    }

    private String getTokenFromRequest() {
        HttpServletRequest request = getRequest();
        return request.getHeader(TOKEN_KEY);
    }
    public void setHeader(String header) {
        JwtUtil.header = header;
    }

    public void setTokenPrefix(String tokenPrefix) {
        JwtUtil.tokenPrefix = tokenPrefix;
    }

    public void setSecret(String secret) {
        JwtUtil.secret = secret;
    }

    public void setExpireTime(long expireTime) {
        JwtUtil.expireTime = expireTime;
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            return attributes.getRequest();
        }
        throw new IllegalStateException("当前线程中没有绑定 HttpServletRequest");
    }
}
