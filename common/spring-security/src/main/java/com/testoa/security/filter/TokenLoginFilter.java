package com.testoa.security.filter;

import com.alibaba.fastjson.JSON;
import com.testoa.common.jwt.JwtHelper;
import com.testoa.common.result.Result;
import com.testoa.common.result.ResultCodeEnum;
import com.testoa.common.utils.ResponseUtil;
import com.testoa.security.custom.CustomUser;
import com.testoa.vo.system.LoginVo;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class TokenLoginFilter extends UsernamePasswordAuthenticationFilter {
    private RedisTemplate redisTemplate;
    //构造方法
    public TokenLoginFilter(AuthenticationManager authenticationManager,
                            RedisTemplate redisTemplate) {
        this.setAuthenticationManager(authenticationManager);
        this.setPostOnly(false);
        this.setRequiresAuthenticationRequestMatcher(new AntPathRequestMatcher("/admin/system/index/login", "POST"));
        this.redisTemplate = redisTemplate;
    }

    //登录方法
    //获取输入的用户名，调用方法认证
    public Authentication attemptAuthentication(HttpServletRequest request,
                                                HttpServletResponse response)
            throws AuthenticationException {
        //获取用户名和密码
        //调用方法认证
        //返回一个token
        try {
            //获取用户信息
            LoginVo loginVo = new ObjectMapper().readValue(request.getInputStream(), LoginVo.class);
            //封装对象
            Authentication authentication =new UsernamePasswordAuthenticationToken(loginVo.getUsername(), loginVo.getPassword());
            return this.getAuthenticationManager().authenticate(authentication);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    //认证成功后，返回一个token
    protected void successfulAuthentication(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain chain,
                                            Authentication authResult)
            throws IOException, ServletException {
        //获取认证成功后的用户信息
        CustomUser customUser = (CustomUser) authResult.getPrincipal();
        //生成token
        String token = JwtHelper.createToken(customUser.getSysUser().getId(),
                customUser.getSysUser().getUsername());
        //存储到redis
        redisTemplate.opsForValue().set(customUser.getUsername(),
                JSON.toJSONString(customUser.getAuthorities()));
        //返回token
        Map<String,Object> map = new HashMap<>();
        map.put("token",token);
        ResponseUtil.out(response, Result.ok(map));
    }
    //认证失败
    protected void unsuccessfulAuthentication(HttpServletRequest request,
                                             HttpServletResponse response,
                                             AuthenticationException failed)
            throws IOException, ServletException  {
        String message = failed.getMessage();
        // 分析失败原因并返回对应的错误信息
        if (message.contains("Bad credentials")){
            // 用户名或密码错误
            ResponseUtil.out(response, Result.build(null, ResultCodeEnum.FAIL));
        } else if (message.equals("账号已停用")) {
            // 账户被禁用
            ResponseUtil.out(response, Result.build(null, ResultCodeEnum.BAN));
        } else if (failed instanceof CredentialsExpiredException) {
            // 密码过期
            ResponseUtil.out(response, Result.build(null, ResultCodeEnum.DATA_ERROR));
        } else {
            // 其他未知错误
            ResponseUtil.out(response, Result.build(null, ResultCodeEnum.LOGIN_ERROR));
        }
    }
}
