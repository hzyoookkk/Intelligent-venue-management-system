package com.example.util;

import com.example.entity.Account;
import com.example.entity.Member;
import com.example.mapper.MemberMapper;
import com.example.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据迁移工具类
 * 用于将现有的db_account表数据迁移到members表
 */
@Component
public class DataMigrationUtil {
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private MemberMapper memberMapper;
    
    /**
     * 将Account数据迁移到Member表
     * 注意：这个方法应该在系统初始化时谨慎使用
     */
    public void migrateAccountsToMembers() {
        try {
            // 这里需要手动实现获取所有账户的方法，因为原UserMapper没有这个方法
            // 可以通过直接SQL查询或者扩展UserMapper来实现
            System.out.println("开始数据迁移...");
            
            // 示例：假设我们有一个方法可以获取所有账户
            // List<Account> accounts = userMapper.getAllAccounts();
            
            // 由于原始UserMapper没有getAllAccounts方法，这里提供迁移指导
            System.out.println("数据迁移指导：");
            System.out.println("1. 请在UserMapper中添加 @Select(\"select * from db_account\") List<Account> getAllAccounts(); 方法");
            System.out.println("2. 然后调用此迁移方法");
            System.out.println("3. 或者直接使用SQL语句进行数据迁移：");
            System.out.println("   INSERT INTO members (username, password, email, registerTime, level, points)");
            System.out.println("   SELECT username, password, email, NOW(), '普通会员', 0 FROM db_account;");
            
        } catch (Exception e) {
            System.err.println("数据迁移失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 将单个Account转换为Member
     */
    private Member convertAccountToMember(Account account) {
        Member member = new Member();
        member.setUsername(account.getUsername());
        member.setPassword(account.getPassword());
        member.setEmail(null); // Account表中可能没有email字段，需要根据实际情况调整
        member.setPhone(null); // Account表中没有phone字段
        member.setRegisterTime(LocalDateTime.now());
        member.setLevel("普通会员");
        member.setPoints(0);
        return member;
    }
    
    /**
     * 检查是否需要进行数据迁移
     */
    public boolean needMigration() {
        try {
            // 检查members表是否为空
            // 这里需要在MemberMapper中添加计数方法
            // return memberMapper.countMembers() == 0;
            return false; // 暂时返回false，避免意外迁移
        } catch (Exception e) {
            return false;
        }
    }
}