package com.example.mapper;

import com.example.entity.Member;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface MemberMapper {
    
    // 根据用户名或邮箱查找会员
    @Select("select * from members where username = #{text} or email = #{text}")
    Member findMemberByNameOrEmail(String text);
    
    // 根据会员ID查找会员
    @Select("select * from members where memberId = #{memberId}")
    Member findMemberById(Integer memberId);
    
    // 创建新会员
    @Insert("insert into members(username, password, email, phone, registerTime, level, points, avatar) " +
            "values(#{username}, #{password}, #{email}, #{phone}, #{registerTime}, #{level}, #{points}, #{avatar})")
    @Options(useGeneratedKeys = true, keyProperty = "memberId")
    int createMember(Member member);
    
    // 更新会员信息
    @Update("update members set username = #{username}, phone = #{phone}, email = #{email}, " +
            "level = #{level}, points = #{points}, avatar = #{avatar} where memberId = #{memberId}")
    int updateMember(Member member);
    
    // 重置密码
    @Update("update members set password = #{password} where email = #{email}")
    int resetMemberPassword(String password, String email);
    
    // 更新会员等级
    @Update("update members set level = #{level} where memberId = #{memberId}")
    int updateMemberLevel(Integer memberId, String level);
    
    // 更新会员积分
    @Update("update members set points = #{points} where memberId = #{memberId}")
    int updateMemberPoints(Integer memberId, Integer points);
    
    // 获取所有会员列表（管理员功能）
    @Select("select * from members order by registerTime desc")
    List<Member> getAllMembers();
    
    // 根据会员等级查询会员
    @Select("select * from members where level = #{level}")
    List<Member> getMembersByLevel(String level);
    
    // 检查用户名是否存在
    @Select("select count(*) from members where username = #{username}")
    int checkUsernameExists(String username);
    
    // 检查邮箱是否存在
    @Select("select count(*) from members where email = #{email}")
    int checkEmailExists(String email);
    
    // 检查手机号是否存在
    @Select("select count(*) from members where phone = #{phone}")
    int checkPhoneExists(String phone);
}