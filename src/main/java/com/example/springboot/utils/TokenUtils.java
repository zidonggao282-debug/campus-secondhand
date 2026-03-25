package com.example.springboot.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.example.springboot.entity.Account;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.example.springboot.service.IUserService;
import com.example.springboot.service.IAdminService;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Date;

@Component
public class TokenUtils {

    @Value("${app.jwt.secret}")
    private String secretKey;

    @Value("${app.jwt.expire}")
    private Integer expireHours;

    private static String SECRET_KEY;
    private static Integer EXPIRE_HOURS;

    private static IUserService staticUserService;
    private static IAdminService staticAdminService;

    @Resource
    private IUserService userService;
    @Resource
    private IAdminService adminService;

    // 初始化方法，在类被实例化后执行
    @PostConstruct
    public void initService() {
        SECRET_KEY = secretKey;
        EXPIRE_HOURS = expireHours;
        staticUserService = userService;
        staticAdminService = adminService;
    }

    /**
     * 生成token
     */
    public static String createToken(String data) {
        return JWT.create().withAudience(data)
                .withExpiresAt(DateUtil.offsetHour(new Date(), EXPIRE_HOURS))
                .sign(Algorithm.HMAC256(SECRET_KEY));
    }

    /**
     * 获取JWT密钥
     */
    public static String getSecretKey() {
        return SECRET_KEY;
    }

    /**
     * 获取当前登录的用户信息
     */
    public static Account getCurrentUser() {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String token = request.getHeader("token");
            if (StrUtil.isNotEmpty(token)) {

                String accountInfo = JWT.decode(token).getAudience().get(0);
                String accountId = accountInfo.split("-")[0];
                String accountRole = accountInfo.split("-")[1];

                Account account = null;

                if (StrUtil.equals(accountRole,"ROLE_USER")) {
                    account = staticUserService.getById(Integer.valueOf(accountId));
                }
                if (StrUtil.equals(accountRole,"ROLE_ADMIN")) {
                    account = staticAdminService.getById(Integer.valueOf(accountId));
                }

                // 如果成功获取到用户信息，设置角色
                if (account != null) {
                    account.setRole(accountRole);  // 设置父类中的角色字段
                }
                return account; // 返回用户信息
            }
        } catch (Exception e) {
            return null; // 异常时返回 null
        }
        return new Account(); // 返回空的账号对象
    }
}

