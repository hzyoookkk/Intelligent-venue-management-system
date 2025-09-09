package com.example.mapper;

import com.example.entity.RechargeRecord;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Mapper
public interface RechargeRecordMapper {
    
    /**
     * 插入充值记录
     */
    @Insert("INSERT INTO recharge_records (member_id, amount, points_earned, points_rate, " +
            "payment_method, payment_status, transaction_id, description, remark, " +
            "recharge_time, payment_time, create_time, update_time) " +
            "VALUES (#{memberId}, #{amount}, #{pointsEarned}, #{pointsRate}, " +
            "#{paymentMethod}, #{paymentStatus}, #{transactionId}, #{description}, #{remark}, " +
            "#{rechargeTime}, #{paymentTime}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "rechargeId")
    int insertRechargeRecord(RechargeRecord record);
    
    /**
     * 根据ID查询充值记录
     */
    @Select("SELECT * FROM recharge_records WHERE recharge_id = #{rechargeId}")
    RechargeRecord findById(Integer rechargeId);
    
    /**
     * 根据交易流水号查询充值记录
     */
    @Select("SELECT * FROM recharge_records WHERE transaction_id = #{transactionId}")
    RechargeRecord findByTransactionId(String transactionId);
    
    /**
     * 更新支付状态
     */
    @Update("UPDATE recharge_records SET payment_status = #{paymentStatus}, " +
            "payment_time = #{paymentTime}, update_time = #{updateTime} " +
            "WHERE recharge_id = #{rechargeId}")
    int updatePaymentStatus(@Param("rechargeId") Integer rechargeId, 
                          @Param("paymentStatus") String paymentStatus,
                          @Param("paymentTime") Date paymentTime,
                          @Param("updateTime") Date updateTime);
    
    /**
     * 更新充值记录
     */
    @Update("UPDATE recharge_records SET amount = #{amount}, points_earned = #{pointsEarned}, " +
            "points_rate = #{pointsRate}, payment_method = #{paymentMethod}, " +
            "description = #{description}, remark = #{remark}, update_time = #{updateTime} " +
            "WHERE recharge_id = #{rechargeId}")
    int updateRechargeRecord(RechargeRecord record);
    
    /**
     * 根据会员ID查询充值记录
     */
    @Select("SELECT * FROM recharge_records WHERE member_id = #{memberId} " +
            "ORDER BY recharge_time DESC LIMIT #{limit} OFFSET #{offset}")
    List<RechargeRecord> findByMemberId(@Param("memberId") Integer memberId,
                                      @Param("offset") Integer offset,
                                      @Param("limit") Integer limit);
    
    /**
     * 根据支付状态查询充值记录
     */
    @Select("SELECT * FROM recharge_records WHERE payment_status = #{paymentStatus} " +
            "ORDER BY recharge_time DESC LIMIT #{limit} OFFSET #{offset}")
    List<RechargeRecord> findByPaymentStatus(@Param("paymentStatus") String paymentStatus,
                                           @Param("offset") Integer offset,
                                           @Param("limit") Integer limit);
    
    /**
     * 获取所有充值记录
     */
    @Select("SELECT * FROM recharge_records ORDER BY recharge_time DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<RechargeRecord> findAllRecords(@Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 统计会员充值总金额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM recharge_records " +
            "WHERE member_id = #{memberId} AND payment_status = 'paid'")
    BigDecimal getTotalAmountByMemberId(Integer memberId);
    
    /**
     * 统计会员充值获得的总积分
     */
    @Select("SELECT COALESCE(SUM(points_earned), 0) FROM recharge_records " +
            "WHERE member_id = #{memberId} AND payment_status = 'paid'")
    Integer getTotalPointsByMemberId(Integer memberId);
    
    /**
     * 统计会员充值次数
     */
    @Select("SELECT COUNT(*) FROM recharge_records " +
            "WHERE member_id = #{memberId} AND payment_status = 'paid'")
    Integer countByMemberId(Integer memberId);
    
    /**
     * 统计总充值记录数
     */
    @Select("SELECT COUNT(*) FROM recharge_records")
    Integer countAllRecords();
    
    /**
     * 根据支付状态统计记录数
     */
    @Select("SELECT COUNT(*) FROM recharge_records WHERE payment_status = #{paymentStatus}")
    Integer countByPaymentStatus(String paymentStatus);
    
    /**
     * 统计今日充值总金额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM recharge_records " +
            "WHERE DATE(recharge_time) = CURDATE() AND payment_status = 'paid'")
    BigDecimal getTodayTotalAmount();
    
    /**
     * 统计本月充值总金额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM recharge_records " +
            "WHERE YEAR(recharge_time) = YEAR(CURDATE()) " +
            "AND MONTH(recharge_time) = MONTH(CURDATE()) AND payment_status = 'paid'")
    BigDecimal getThisMonthTotalAmount();
}