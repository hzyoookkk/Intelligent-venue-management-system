package com.example.controller;

import com.example.entity.RestBean;
import com.example.entity.Account;
import com.example.entity.Member;
import com.example.service.AuthorizeService;
import com.example.service.MemberService;
import com.example.mapper.UserMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.Length;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@RestController
@Validated
@RequestMapping("/api/auth")
public class AuthorizeController {
    private final String EMAIL_REGEX = "^[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\\.[a-zA-Z0-9-.]+$";
    private final String USERNAME_REGEX = "^[\\u4e00-\\u9fa5a-zA-Z0-9]+$";
    @Resource
    AuthorizeService authorizeService;
    
    @Resource
    MemberService memberService;
    
    @Resource
    UserMapper userMapper;
    @PostMapping("/valid-register-email")
    public RestBean<String> validateRegisterEmail(@Pattern (regexp = EMAIL_REGEX) @RequestParam("email") String email,
                                          HttpSession  session){
        String sendValidateEmail = authorizeService.sendValidateEmail(email, session.getId(), false);
        if(sendValidateEmail == null)
            return RestBean.success("邮件已发送，请注意查收");
        else
            return RestBean.failure(400,sendValidateEmail);
    }

    @PostMapping("/valid-reset-email")
    public RestBean<String> validateResetEmail(@Pattern (regexp = EMAIL_REGEX) @RequestParam("email") String email,
                                                  HttpSession  session){
        String sendValidateEmail = authorizeService.sendValidateEmail(email, session.getId(), true);
        if(sendValidateEmail == null)
            return RestBean.success("邮件已发送，请注意查收");
        else
            return RestBean.failure(400,sendValidateEmail);
    }

    @PostMapping("/register")
    public RestBean<String> registerUser(@Pattern (regexp = EMAIL_REGEX) @RequestParam("email") String email,
                                     @Pattern(regexp = USERNAME_REGEX) @Length (min = 2, max = 8) @RequestParam("username") String username,
                                     @RequestParam("password") @Length (min = 6, max = 16) String password,
                                     @RequestParam("code") @Length (min = 6, max = 6)  String code,
                                     HttpSession session){
        String s = authorizeService.validateAndRegister(email, username, password, null, code,session.getId());
        if(s ==  null)
            return RestBean.success("注册成功");
        else
            return RestBean.failure(400,s);
    }

    /**
     * 1、验证邮件
     * 2、验证验证码是否正确，正确就在Session中存一个标记
     * 3、用户发起重置密码请求，如果存在标记，就成功重置
     */
    @PostMapping("/start-reset")
    public RestBean<String> startReset(@Pattern (regexp = EMAIL_REGEX) @RequestParam("email") String email,
                                       @RequestParam("code") @Length (min = 6, max = 6)  String code,
                                       HttpSession session){
        String s = authorizeService.validateOnly(email,code,session.getId());
        if(s == null){
            session.setAttribute("reset-password","email");
            return RestBean.success("验证成功");
        }
        else
            return RestBean.failure(400,s);
    }

    @PostMapping("/do-password")
    public RestBean<String> resetPassword(@RequestParam("password") @Length (min = 6, max = 16) String password,
                                      HttpSession session) {
        String email = (String) session.getAttribute("reset-password");
        if (email == null){
            return RestBean.failure(400,"请先验证邮箱");
        } else if(authorizeService.resetPassword(password,email)){
            session.removeAttribute("reset-password");
            return RestBean.success("密码重置成功");
        } else {
            return RestBean.failure(500,"内部错误，请联系管理员");
        }
    }
    
    /**
     * 重置密码接口（用于会员直接重置密码，无需邮箱验证）
     */
    @PostMapping("/reset-password")
    public RestBean<String> resetPasswordDirect(@RequestParam("email") String email,
                                               @RequestParam("password") String password,
                                               Principal principal) {
        if (principal == null) {
            return RestBean.failure(401, "未登录");
        }
        
        if (email == null || password == null) {
            return RestBean.failure(400, "邮箱和密码不能为空");
        }
        
        if (password.length() < 6 || password.length() > 16) {
            return RestBean.failure(400, "密码长度应为6-16位");
        }
        
        // 验证当前用户是否有权限修改该邮箱的密码
        Member currentMember = memberService.getMemberByNameOrEmail(principal.getName());
        if (currentMember == null || !currentMember.getEmail().equals(email)) {
            return RestBean.failure(403, "无权限修改该邮箱的密码");
        }
        
        if (authorizeService.resetPassword(password, email)) {
            return RestBean.success("密码重置成功");
        } else {
            return RestBean.failure(500, "密码重置失败，请联系管理员");
        }
    }
    
    /**
     * 获取当前登录用户的基本信息
     */
    @GetMapping("/user-info")
    public RestBean<Object> getCurrentUserInfo(Principal principal, HttpSession session) {
        System.out.println("=== 用户信息请求调试 ===");
        System.out.println("Principal: " + principal);
        System.out.println("Session ID: " + (session != null ? session.getId() : "null"));
        System.out.println("Session isNew: " + (session != null ? session.isNew() : "null"));
        
        if (principal == null) {
            System.out.println("Principal为null，返回未登录");
            return RestBean.failure(401, "未登录");
        }
        
        System.out.println("Principal name: " + principal.getName());
        
        Map<String, Object> userInfo = new HashMap<>();
        
        // 首先尝试从会员表获取信息
        Member member = memberService.getMemberByNameOrEmail(principal.getName());
        if (member != null) {
            userInfo.put("username", member.getUsername());
            userInfo.put("email", member.getEmail());
            userInfo.put("memberId", member.getMemberId());
            userInfo.put("isMember", true);
            userInfo.put("level", member.getLevel());
            userInfo.put("points", member.getPoints());
            // 添加角色信息
            String role = "admin".equals(member.getUsername()) ? "ADMIN" : "USER";
            userInfo.put("role", role);
        } else {
            // 如果不是会员，从原账户表获取信息
            Account account = userMapper.findAccountByNameOrEmail(principal.getName());
            if (account != null) {
                userInfo.put("username", account.getUsername());
                userInfo.put("email", account.getEmail());
                userInfo.put("memberId", account.getId()); // 使用账户ID作为memberId
                userInfo.put("isMember", false);
                // 添加角色信息
                String role = "admin".equals(account.getUsername()) ? "ADMIN" : "USER";
                userInfo.put("role", role);
            } else {
                return RestBean.failure(404, "用户信息不存在");
            }
        }
        
        return RestBean.success(userInfo);
    }
}
