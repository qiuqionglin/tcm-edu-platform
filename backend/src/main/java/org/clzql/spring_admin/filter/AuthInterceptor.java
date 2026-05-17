package org.clzql.spring_admin.filter;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.clzql.spring_admin.exception.TokenException;
import org.clzql.spring_admin.exception.UnLoginException;
import org.clzql.spring_admin.dto.Result;
import org.clzql.spring_admin.dto.UserToken;
import org.clzql.spring_admin.util.JwtUtil;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import static org.clzql.spring_admin.util.JwtUtil.*;

/**
 * 请求拦截器：通过检查请求头中的Token字段，查看用户是否登录
 */
@Order(1)
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

	@Override
	public boolean preHandle(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response, Object handler) throws Exception {
		if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
			log.warn("OPTIONS 请求发送");
			return true;
		}
		try {
			String token = request.getHeader(TOKEN_KEY);
			response.setCharacterEncoding("utf-8");
			response.setContentType("text/html;charset=utf-8");
			if (!StringUtils.hasText(token)) {
				response.getWriter().write(
						JSON.toJSONString(Result.error("请先登录"))
				);
				return false;
			}
			String userJSON = validateToken(token);
			UserToken user = JSON.parseObject(userJSON, UserToken.class);
			if (isNeedUpdate(token)) {
				String newToken = JwtUtil.createToken(token);
				response.setHeader(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, TOKEN_KEY);
				response.setHeader(TOKEN_KEY, newToken);
			}
		} catch (TokenException e) {
			throw new UnLoginException("登录信息过期，请重新登录");
		}
		return true;
	}
}
