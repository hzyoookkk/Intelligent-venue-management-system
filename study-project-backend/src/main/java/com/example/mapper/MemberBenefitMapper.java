package com.example.mapper;

import com.example.entity.MemberBenefit;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface MemberBenefitMapper {
    
    /**
     * 创建会员权益
     */
    @Insert("INSERT INTO member_benefits (benefitName, description, benefitType, targetLevel, benefitValue, startTime, endTime, status) " +
            "VALUES (#{benefitName}, #{description}, #{benefitType}, #{targetLevel}, #{benefitValue}, #{startTime}, #{endTime}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "benefitId")
    int insertMemberBenefit(MemberBenefit memberBenefit);
    
    /**
     * 根据ID获取权益信息
     */
    @Select("SELECT * FROM member_benefits WHERE benefitId = #{benefitId}")
    MemberBenefit findMemberBenefitById(Integer benefitId);
    
    /**
     * 根据会员等级获取权益列表
     */
    @Select("SELECT * FROM member_benefits WHERE targetLevel = #{level} AND status = 'active' " +
            "AND (startTime IS NULL OR startTime <= NOW()) " +
            "AND (endTime IS NULL OR endTime >= NOW())")
    List<MemberBenefit> findMemberBenefitsByLevel(String level);
    
    /**
     * 获取所有权益列表
     */
    @Select("SELECT * FROM member_benefits ORDER BY createTime DESC")
    List<MemberBenefit> findAllMemberBenefits();
    
    /**
     * 更新权益信息
     */
    @Update("UPDATE member_benefits SET benefitName = #{benefitName}, description = #{description}, " +
            "benefitType = #{benefitType}, targetLevel = #{targetLevel}, benefitValue = #{benefitValue}, " +
            "startTime = #{startTime}, endTime = #{endTime}, status = #{status} " +
            "WHERE benefitId = #{benefitId}")
    int updateMemberBenefit(MemberBenefit memberBenefit);
    
    /**
     * 删除权益
     */
    @Delete("DELETE FROM member_benefits WHERE benefitId = #{benefitId}")
    int deleteMemberBenefit(Integer benefitId);
    
    /**
     * 更新权益状态
     */
    @Update("UPDATE member_benefits SET status = #{status} WHERE benefitId = #{benefitId}")
    int updateMemberBenefitStatus(Integer benefitId, String status);
}