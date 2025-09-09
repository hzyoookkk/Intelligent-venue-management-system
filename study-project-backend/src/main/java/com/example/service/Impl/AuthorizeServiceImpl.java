package com.example.service.Impl;

import com.example.entity.Account;
import com.example.entity.Member;
import com.example.mapper.UserMapper;
import com.example.mapper.MemberMapper;
import com.example.service.AuthorizeService;
import com.example.service.MemberService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class AuthorizeServiceImpl implements AuthorizeService {

    @Value("${spring.mail.username}")
    String from;
    @Resource
    UserMapper mapper;
    
    @Resource
    MemberMapper memberMapper;
    
    @Resource
    MemberService memberService;

    @Resource
    MailSender mailSender;

    @Resource
    RedisTemplate<String, Object> redisTemplate;

    @Lazy
    @Resource
    PasswordEncoder encoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if(username ==  null)
            throw new UsernameNotFoundException("用户名不能为空");
        
        // 首先尝试从会员表中查找
        Member member = memberMapper.findMemberByNameOrEmail(username);
        if(member != null) {
            // 根据用户名判断是否为管理员
            String role = "admin".equals(member.getUsername()) ? "ADMIN" : "USER";
            return User
                    .withUsername(member.getUsername())
                    .password(member.getPassword())
                    .roles(role)
                    .build();
        }
        
        // 如果会员表中没有，再从原有的账户表中查找（向后兼容）
        Account account = mapper.findAccountByNameOrEmail(username);
        if(account == null)
            throw new UsernameNotFoundException("用户名或密码错误");
        // 根据用户名判断是否为管理员
        String role = "admin".equals(account.getUsername()) ? "ADMIN" : "USER";
        return User
                .withUsername(account.getUsername())
                .password(account.getPassword())
                .roles(role)
                .build();
    }
    @Override
    public String sendValidateEmail(String email,String sessionId,boolean hasAccount) {
        /*
        1. 先生成对应的验证码
        2. 把邮箱和对应的验证码直接放到Redis里面（过期时间3分钟，如果此时重新要求发邮件，60秒后可重新发送一次）
        3. 发送验证码到制定邮箱
        4. 如果发送失败，把Redis里面刚刚插入的键值对删除
        5. 成功，用户再从Redis中取出键值对，进行验证，然后看验证码是否一致
         */
        String key ="email:"+ sessionId + ":" + email + ":" + hasAccount;
        if(Boolean.TRUE.equals(redisTemplate.hasKey(key))){
            Long expire = Optional.ofNullable(redisTemplate.getExpire(key,TimeUnit.SECONDS)).orElse(0L);
            if(expire>120)
                return "请求频繁，请稍后再试";
        }
        // 检查邮箱是否存在（同时检查会员表和账户表）
        Member member = memberMapper.findMemberByNameOrEmail(email);
        Account account = mapper.findAccountByNameOrEmail(email);
        boolean emailExists = (member != null || account != null);
        
        if(hasAccount && !emailExists){
            return "此邮箱未注册";
        }
        if(!hasAccount && emailExists){
            return "此邮箱已被注册";
        }
        Random random = new Random();
        int code = random.nextInt(899999) + 100000;/*6位验证码*/
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("您的验证邮件");
        message.setText("您的验证码是：" + code);
        try {
            mailSender.send(message);
            redisTemplate.opsForValue().set(key,String.valueOf(code),3, TimeUnit.MINUTES);//在redis数据库存**3分钟*/
            return null;
        }catch (MailException e){
            e.printStackTrace();
            return "邮件发送失败，请检查邮件是否有效";
        }
    }

    @Override
    public String validateAndRegister(String email, String username, String password, String phone, String code, String sessionId) {
        String key = "email:" + sessionId + ":" + email + ":false";
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            String s = (String) redisTemplate.opsForValue().get(key);
            if(s == null) return "验证码已过期,请重新请求";
            if(s.equals(code)){
                redisTemplate.delete(key);
                // 使用会员服务进行注册（包含手机号）
                String result = memberService.registerMember(username, password, email, phone);
                if(result == null) {
                    return null;
                } else {
                    return result;
                }
            } else return "验证码错误";
        } else {
            return "请先请求一封验证码邮件";
        }
    }

    @Override
    public String validateOnly(String email, String code, String sessionId) {
        String key = "email:" + sessionId + ":" + email + ":true";
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            String s = (String) redisTemplate.opsForValue().get(key);
            if(s == null) return "验证码已过期,请重新请求";
            if(s.equals(code)){
                redisTemplate.delete(key);
                return null;
            }
               else return "验证码错误";
        } else {
            return "请先请求一封验证码邮件";
        }
    }

    @Override
    public boolean resetPassword(String password, String email) {
        // 首先尝试重置会员密码
        boolean memberReset = memberService.resetMemberPassword(email, password);
        if (memberReset) {
            return true;
        }
        
        // 如果会员表中没有，尝试重置原有账户表的密码（向后兼容）
        String encodedPassword = encoder.encode(password);
        return mapper.resetPassword(encodedPassword, email) > 0;
    }
}


