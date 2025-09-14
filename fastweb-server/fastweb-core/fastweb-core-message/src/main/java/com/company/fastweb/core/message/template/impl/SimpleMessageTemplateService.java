package com.company.fastweb.core.message.template.impl;

import com.company.fastweb.core.message.template.MessageTemplateService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 简单消息模板服务实现
 * 使用简单的变量替换模板引擎
 *
 * @author FastWeb
 */
@Service
public class SimpleMessageTemplateService implements MessageTemplateService {

    private final Map<String, String> templates = new ConcurrentHashMap<>();
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\$\\{([^}]+)}");

    public SimpleMessageTemplateService() {
        // 初始化一些默认模板
        initDefaultTemplates();
    }

    @Override
    public String renderTemplate(String template, Map<String, Object> params) {
        if (template == null || params == null) {
            return template;
        }

        String result = template;
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        
        while (matcher.find()) {
            String placeholder = matcher.group(0); // ${变量名}
            String variableName = matcher.group(1); // 变量名
            
            Object value = params.get(variableName);
            if (value != null) {
                result = result.replace(placeholder, value.toString());
            }
        }
        
        return result;
    }

    @Override
    public String getTemplate(String templateName) {
        return templates.get(templateName);
    }

    @Override
    public void saveTemplate(String templateName, String content) {
        templates.put(templateName, content);
    }

    @Override
    public void deleteTemplate(String templateName) {
        templates.remove(templateName);
    }

    @Override
    public boolean templateExists(String templateName) {
        return templates.containsKey(templateName);
    }

    /**
     * 初始化默认模板
     */
    private void initDefaultTemplates() {
        // 用户注册欢迎模板
        templates.put("user.welcome", 
            "尊敬的 ${userName}，欢迎您注册 ${appName}！您的账号已经创建成功，登录后即可享受我们的服务。");
        
        // 密码重置模板
        templates.put("user.password.reset", 
            "您好 ${userName}，您的密码重置验证码是：${verifyCode}，请在 ${expireMinutes} 分钟内使用。");
        
        // 订单确认模板
        templates.put("order.confirm", 
            "您好 ${userName}，您的订单 ${orderNo} 已确认，订单金额：${amount} 元，预计 ${deliveryDays} 个工作日内送达。");
        
        // 系统通知模板
        templates.put("system.notification", 
            "系统通知：${title}\n内容：${content}\n时间：${notifyTime}");
        
        // 邮件验证模板
        templates.put("email.verify", 
            "请点击以下链接验证您的邮箱：${verifyUrl}\n如果您没有注册过账号，请忽略此邮件。");
    }
}