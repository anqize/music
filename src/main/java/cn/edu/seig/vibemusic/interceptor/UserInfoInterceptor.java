package cn.edu.seig.vibemusic.interceptor;

import cn.edu.seig.vibemusic.constant.JwtClaimsConstant;
import cn.edu.seig.vibemusic.util.JwtTokenUtil;
import cn.edu.seig.vibemusic.util.JwtUtil;
import cn.edu.seig.vibemusic.util.TypeConversionUtil;
import cn.edu.seig.vibemusic.util.UserContext;
import cn.hutool.core.util.StrUtil;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

@Component
@RequiredArgsConstructor
//拦截动作在网关已做，该拦截器不需要做拦截，对请求一律放行
public class UserInfoInterceptor implements HandlerInterceptor {
    private final JwtTokenUtil jwtTokenUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // 去掉 "Bearer " 前缀
        }
        if(StrUtil.isNotBlank(token)){
            //非空非null，则存入ThreadLocal
//            Map<String, Object> claims = JwtUtil.parseToken(token);
            Claims claims = jwtTokenUtil.getClaimsFromToken(token);
            Long userId = TypeConversionUtil.toLong(claims.get(JwtClaimsConstant.USER_ID));
            String userName = (String) claims.get(JwtClaimsConstant.USERNAME);
            String role = (String) claims.get(JwtClaimsConstant.ROLE);
            UserContext.setUser(new UserContext.UserInfo(userId, userName, role));
        }
        return true;
    }//springMVC的拦截器要生效需要经过配置 MvcConfig

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        //执行完后删除ThreadLocal中的用户
        UserContext.removeUser();
    }
}