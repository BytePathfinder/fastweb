package com.company.fastweb.core.security.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * 登录数据传输对象
 *
 * @author FastWeb
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginDTO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 验证码
     */
    private String captcha;

    /**
     * 验证码UUID
     */
    private String captchaUuid;

    /**
     * 登录类型：password-密码登录，sms-短信登录，wechat-微信登录
     */
    private String loginType = "password";

    /**
     * 登录设备
     */
    private String device;

    /**
     * 登录IP
     */
    private String loginIp;

    /**
     * 用户代理
     */
    private String userAgent;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 是否记住我
     */
    private Boolean rememberMe = false;

    // === 响应字段 ===

    /**
     * 访问令牌
     */
    private String token;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 令牌类型
     */
    private String tokenType = "Bearer";

    /**
     * 过期时间（秒）
     */
    private Long expiresIn;

    /**
     * 登录时间
     */
    private LocalDateTime loginTime;

    /**
     * 用户信息
     */
    private UserInfoDTO userInfo;
}