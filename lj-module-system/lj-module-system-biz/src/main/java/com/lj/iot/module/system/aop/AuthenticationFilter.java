package com.lj.iot.module.system.aop;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.lj.iot.framework.common.exception.ServiceException;
import com.lj.iot.framework.common.exception.enums.GlobalErrorCodeConstants;
import com.lj.iot.framework.common.util.json.JsonUtils;
import com.lj.iot.framework.security.core.LoginUser;
import com.lj.iot.framework.security.core.util.SecurityFrameworkUtils;
import com.lj.iot.module.system.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import com.lj.iot.module.system.service.oauth2.OAuth2TokenService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;
import com.lj.iot.framework.security.config.SecurityProperties;

import javax.annotation.Resource;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter(filterName = "AuthenticationFilter")
@Order(1)
@Component
@Slf4j
public class AuthenticationFilter implements Filter {

    @Resource
    private OAuth2TokenService oAuth2TokenService;
    @Resource
    private SecurityProperties securityProperties;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        if (httpRequest.getMethod().equals(RequestMethod.OPTIONS.name())) {
            return;
        }
        String token = SecurityFrameworkUtils.obtainAuthorization(httpRequest,"Authorization");
        log.info("doFilter url = {} token = {}",httpRequest.getRequestURI(),token);
        if(httpRequest.getRequestURI().matches("/rpc-api/.*")){
            chain.doFilter(httpRequest, httpResponse);
            return;
        }
        log.info("doFilter securityProperties.getPermitAllUrls() = {}",securityProperties.getPermitAllUrls());
        for(String url:securityProperties.getPermitAllUrls()){
            if(httpRequest.getRequestURI().matches(url)){
                log.info("doFilter matches permit url..{} ",url);
                chain.doFilter(httpRequest, httpResponse);
                return;
            }
        }
        LoginUser loginUser = buildLoginUserByHeader(httpRequest);
        if (loginUser == null) {
            loginUser = buildLoginUserByToken(token);
        }

        if (loginUser == null) {
            httpResponse.setStatus(HttpStatus.UNAUTHORIZED.value());
            httpResponse.setContentType("application/json; charset=UTF-8");
            httpResponse.getWriter()
                    .write(JSONObject.toJSONString(GlobalErrorCodeConstants.UNAUTHORIZED));
            return;
        }
        SecurityFrameworkUtils.setLoginUser(loginUser, httpRequest);
        chain.doFilter(httpRequest, httpResponse);

    }

    private LoginUser buildLoginUserByToken(String token) {
        try {
            if(StringUtils.isBlank(token)){
                return null;
            }
            // 校验访问令牌
            OAuth2AccessTokenDO accessToken = oAuth2TokenService.getAccessToken(token);
            if (accessToken == null) {
                return null;
            }
            // 构建登录用户
            return new LoginUser().setId(accessToken.getUserId()).setUserType(accessToken.getUserType())
                    .setTenantId(accessToken.getTenantId()).setScopes(accessToken.getScopes());
        } catch (ServiceException serviceException) {
            // 校验 Token 不通过时，考虑到一些接口是无需登录的，所以直接返回 null 即可
            return null;
        }
    }

    private LoginUser buildLoginUserByHeader(HttpServletRequest request) {
        String loginUserStr = request.getHeader(SecurityFrameworkUtils.LOGIN_USER_HEADER);
        return StrUtil.isNotEmpty(loginUserStr) ? JsonUtils.parseObject(loginUserStr, LoginUser.class) : null;
    }


    @Override
    public void destroy() {
        Filter.super.destroy();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(securityProperties.getPasswordEncoderLength());
    }
}
