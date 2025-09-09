/*
 Navicat MySQL Dump SQL

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80037 (8.0.37)
 Source Host           : localhost:3306
 Source Schema         : study

 Target Server Type    : MySQL
 Target Server Version : 80037 (8.0.37)
 File Encoding         : 65001

 Date: 07/08/2025 17:32:38
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for bookings
-- ----------------------------
DROP TABLE IF EXISTS `bookings`;
CREATE TABLE `bookings`  (
  `bookingId` int NOT NULL AUTO_INCREMENT COMMENT '预约编号',
  `courtId` int NOT NULL COMMENT '场地编号',
  `memberId` int NOT NULL COMMENT '会员编号',
  `startTime` datetime NOT NULL COMMENT '预约开始时间',
  `endTime` datetime NOT NULL COMMENT '预约结束时间',
  `estimatedPeople` int NULL DEFAULT 1 COMMENT '预计使用人数',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'upcoming' COMMENT '预约状态（upcoming-即将开始、ongoing-进行中、completed-已完成、cancelled-已取消）',
  `totalAmount` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '预约总费用',
  `paymentStatus` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'unpaid' COMMENT '支付状态（unpaid-未支付、paid-已支付、refunded-已退款）',
  `bookingTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
  `remarks` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '备注',
  `cancelTime` datetime NULL DEFAULT NULL COMMENT '取消时间',
  `cancelReason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '取消原因',
  PRIMARY KEY (`bookingId`) USING BTREE,
  INDEX `idx_court_id`(`courtId` ASC) USING BTREE,
  INDEX `idx_member_id`(`memberId` ASC) USING BTREE,
  INDEX `idx_start_time`(`startTime` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_booking_time`(`bookingTime` ASC) USING BTREE,
  CONSTRAINT `bookings_ibfk_1` FOREIGN KEY (`courtId`) REFERENCES `courts` (`courtId`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `bookings_ibfk_2` FOREIGN KEY (`memberId`) REFERENCES `members` (`memberId`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '预约表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bookings
-- ----------------------------
INSERT INTO `bookings` VALUES (1, 1, 1, '2025-01-28 09:00:00', '2025-01-28 11:00:00', 2, 'upcoming', 160.00, 'paid', '2025-01-27 15:30:00', '周末羽毛球活动', NULL, NULL);
INSERT INTO `bookings` VALUES (2, 4, 1, '2025-01-28 14:00:00', '2025-01-28 16:00:00', 6, 'upcoming', 240.00, 'paid', '2025-01-27 16:00:00', '篮球训练', NULL, NULL);
INSERT INTO `bookings` VALUES (3, 6, 1, '2025-01-29 10:00:00', '2025-01-29 12:00:00', 2, 'upcoming', 200.00, 'paid', '2025-01-27 17:00:00', '网球练习', NULL, NULL);
INSERT INTO `bookings` VALUES (4, 1, 1, '2025-07-28 10:00:00', '2025-07-28 12:00:00', 2, 'upcoming', 160.00, 'unpaid', '2025-07-27 16:50:22', 'Test booking', NULL, NULL);
INSERT INTO `bookings` VALUES (6, 2, 4, '2025-07-30 14:00:00', '2025-07-30 16:00:00', 1, '已取消', 160.00, 'unpaid', '2025-07-29 14:50:40', '', '2025-07-29 15:02:45', '太贵了');
INSERT INTO `bookings` VALUES (7, 3, 4, '2025-07-31 14:00:00', '2025-07-31 16:00:00', 1, '已取消', 160.00, 'paid', '2025-07-29 14:54:16', '', '2025-08-06 14:06:06', '不想打了');
INSERT INTO `bookings` VALUES (8, 4, 4, '2025-07-30 15:30:00', '2025-07-30 16:30:00', 1, 'upcoming', 120.00, 'unpaid', '2025-07-29 15:15:23', '', NULL, NULL);

-- ----------------------------
-- Table structure for course_enrollments
-- ----------------------------
DROP TABLE IF EXISTS `course_enrollments`;
CREATE TABLE `course_enrollments`  (
  `enrollment_id` bigint NOT NULL AUTO_INCREMENT COMMENT '报名编号（主键）',
  `schedule_id` bigint NOT NULL COMMENT '排课编号',
  `member_id` bigint NOT NULL COMMENT '会员编号',
  `member_username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '会员用户名',
  `course_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程名称',
  `instructor_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '教练姓名',
  `enrollment_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'enrolled' COMMENT '报名状态（enrolled-已报名，checked_in-已签到，completed-已完成，cancelled-已取消）',
  `enrollment_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `checkin_time` datetime NULL DEFAULT NULL COMMENT '签到时间',
  `completion_time` datetime NULL DEFAULT NULL COMMENT '完成时间',
  `cancellation_time` datetime NULL DEFAULT NULL COMMENT '取消时间',
  `cancellation_reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '取消原因',
  `notes` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`enrollment_id`) USING BTREE,
  INDEX `idx_schedule_id`(`schedule_id` ASC) USING BTREE,
  INDEX `idx_member_id`(`member_id` ASC) USING BTREE,
  INDEX `idx_enrollment_status`(`enrollment_status` ASC) USING BTREE,
  INDEX `idx_enrollment_time`(`enrollment_time` ASC) USING BTREE,
  CONSTRAINT `fk_enrollments_schedule_id` FOREIGN KEY (`schedule_id`) REFERENCES `schedules` (`schedule_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '课程报名表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of course_enrollments
-- ----------------------------
INSERT INTO `course_enrollments` VALUES (1, 5, 1, '会员1', '游泳技能提升', '刘游泳', 'cancelled', '2025-08-04 14:18:08', NULL, NULL, '2025-08-05 15:44:32', NULL, NULL, '2025-08-04 14:18:08', '2025-08-05 15:44:32');
INSERT INTO `course_enrollments` VALUES (2, 6, 1, '会员1', '太极拳养生', '陈太极', 'enrolled', '2025-08-05 14:35:26', NULL, NULL, NULL, NULL, NULL, '2025-08-05 14:35:26', '2025-08-05 14:35:26');
INSERT INTO `course_enrollments` VALUES (3, 4, 1, '会员1', '拉丁舞入门', '张舞蹈', 'enrolled', '2025-08-05 14:39:38', NULL, NULL, NULL, NULL, NULL, '2025-08-05 14:39:38', '2025-08-05 14:39:38');
INSERT INTO `course_enrollments` VALUES (4, 1, 1, '会员1', '瑜伽基础课', '李瑜伽', 'enrolled', '2025-08-05 15:15:00', NULL, NULL, NULL, NULL, NULL, '2025-08-05 15:15:00', '2025-08-05 15:15:00');

-- ----------------------------
-- Table structure for course_reviews
-- ----------------------------
DROP TABLE IF EXISTS `course_reviews`;
CREATE TABLE `course_reviews`  (
  `review_id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价编号（主键）',
  `enrollment_id` bigint NOT NULL COMMENT '报名编号',
  `member_id` bigint NOT NULL COMMENT '会员编号',
  `course_id` bigint NOT NULL COMMENT '课程编号',
  `rating` int NOT NULL COMMENT '评分（1-5分）',
  `review_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '评价内容',
  `tags` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '评价标签',
  `is_anonymous` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否匿名（0-不匿名，1-匿名）',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'published' COMMENT '评价状态（published-已发布，pending-待审核，rejected-已拒绝）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`review_id`) USING BTREE,
  INDEX `idx_enrollment_id`(`enrollment_id` ASC) USING BTREE,
  INDEX `idx_member_id`(`member_id` ASC) USING BTREE,
  INDEX `idx_course_id`(`course_id` ASC) USING BTREE,
  INDEX `idx_rating`(`rating` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `fk_reviews_course_id` FOREIGN KEY (`course_id`) REFERENCES `courses` (`course_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_reviews_enrollment_id` FOREIGN KEY (`enrollment_id`) REFERENCES `course_enrollments` (`enrollment_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '课程评价表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of course_reviews
-- ----------------------------

-- ----------------------------
-- Table structure for courses
-- ----------------------------
DROP TABLE IF EXISTS `courses`;
CREATE TABLE `courses`  (
  `course_id` bigint NOT NULL AUTO_INCREMENT COMMENT '课程编号（主键）',
  `course_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '课程描述',
  `instructor_id` bigint NOT NULL COMMENT '教练ID',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '上课地点',
  `capacity` int NOT NULL DEFAULT 0 COMMENT '课程容量',
  `price` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '课程价格',
  `course_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程类型（fitness-健身，yoga-瑜伽，dance-舞蹈，martial_arts-武术，swimming-游泳，other-其他）',
  `difficulty_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'beginner' COMMENT '难度等级（beginner-初级，intermediate-中级，advanced-高级）',
  `duration` int NOT NULL DEFAULT 60 COMMENT '课程时长（分钟）',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'active' COMMENT '课程状态（active-激活，inactive-停用，deleted-已删除）',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '课程图片URL',
  `requirements` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '课程要求',
  `points_reward` int NULL DEFAULT 0 COMMENT '完成课程奖励积分',
  `creator_id` bigint NOT NULL COMMENT '创建者ID（管理员ID）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`course_id`) USING BTREE,
  INDEX `idx_course_type`(`course_type` ASC) USING BTREE,
  INDEX `idx_difficulty_level`(`difficulty_level` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_instructor_id`(`instructor_id` ASC) USING BTREE,
  INDEX `idx_creator_id`(`creator_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '课程表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of courses
-- ----------------------------
INSERT INTO `courses` VALUES (1, '瑜伽基础课', '适合初学者的瑜伽基础课程，学习基本体式和呼吸法', 1, '瑜伽室A', 15, 80.00, 'yoga', 'beginner', 60, 'active', '/api/upload/course-images/fitness.svg', '请穿着舒适的运动服装，自备瑜伽垫', 10, 1, '2025-08-08 10:00:00', '2025-08-04 16:15:45');
INSERT INTO `courses` VALUES (2, '高强度间歇训练', 'HIIT高强度间歇训练，快速燃脂塑形', 2, '健身房B', 12, 100.00, 'fitness', 'intermediate', 45, 'active', '/api/upload/course-images/fitness.svg', '具备一定运动基础，身体健康', 15, 1, '2025-08-07 10:30:00', '2025-08-04 16:15:45');
INSERT INTO `courses` VALUES (3, '拉丁舞入门', '热情奔放的拉丁舞入门课程，学习基本舞步', 3, '舞蹈室C', 20, 120.00, 'dance', 'beginner', 90, 'active', '/api/upload/course-images/fitness.svg', '无舞蹈基础要求，穿着舒适的运动鞋', 12, 1, '2025-08-09 11:00:00', '2025-08-04 16:15:45');
INSERT INTO `courses` VALUES (4, '游泳技能提升', '专业游泳教练指导，提升游泳技能', 4, '游泳池', 8, 150.00, 'swimming', 'intermediate', 60, 'active', '/api/upload/course-images/fitness.svg', '会基本游泳，身体健康无皮肤病', 20, 1, '2025-08-10 11:30:00', '2025-08-04 16:15:45');
INSERT INTO `courses` VALUES (5, '太极拳养生', '传统太极拳养生课程，强身健体', 5, '太极练习场', 25, 60.00, 'martial_arts', 'beginner', 75, 'active', '/api/upload/course-images/fitness.svg', '适合各年龄段，无特殊要求', 8, 1, '2025-08-08 12:00:00', '2025-08-04 16:15:45');

-- ----------------------------
-- Table structure for courts
-- ----------------------------
DROP TABLE IF EXISTS `courts`;
CREATE TABLE `courts`  (
  `courtId` int NOT NULL AUTO_INCREMENT COMMENT '场地编号',
  `courtName` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '场地名称',
  `courtType` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '场地类型（如badminton、basketball、tennis等）',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'available' COMMENT '场地状态（available-可用、underMaintenance-维护中、disabled-禁用）',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '场地描述',
  `hourlyRate` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '每小时费用',
  `capacity` int NULL DEFAULT 0 COMMENT '场地容量（最大人数）',
  `facilities` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '场地设施描述',
  `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`courtId`) USING BTREE,
  INDEX `idx_court_type`(`courtType` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '场地表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of courts
-- ----------------------------
INSERT INTO `courts` VALUES (1, '羽毛球场A1', 'badminton', 'available', '标准羽毛球场，配备专业地胶和照明设备', 80.00, 4, '专业羽毛球地胶、LED照明、空调', '2025-01-01 00:00:00', '2025-01-01 00:00:00');
INSERT INTO `courts` VALUES (2, '羽毛球场A2', 'badminton', 'available', '标准羽毛球场，配备专业地胶和照明设备', 80.00, 4, '专业羽毛球地胶、LED照明、空调', '2025-01-01 00:00:00', '2025-01-01 00:00:00');
INSERT INTO `courts` VALUES (3, '羽毛球场A3', 'badminton', 'available', '标准羽毛球场，配备专业地胶和照明设备', 80.00, 4, '专业羽毛球地胶、LED照明、空调', '2025-01-01 00:00:00', '2025-01-01 00:00:00');
INSERT INTO `courts` VALUES (4, '篮球场B1', 'basketball', 'available', '标准篮球场，室内木地板', 120.00, 10, '木地板、专业篮球架、LED照明、空调', '2025-01-01 00:00:00', '2025-01-01 00:00:00');
INSERT INTO `courts` VALUES (5, '篮球场B2', 'basketball', 'available', '标准篮球场，室内木地板', 120.00, 10, '木地板、专业篮球架、LED照明、空调', '2025-01-01 00:00:00', '2025-01-01 00:00:00');
INSERT INTO `courts` VALUES (6, '网球场C1', 'tennis', 'available', '标准网球场，硬地场地', 100.00, 4, '硬地场地、专业网球网、LED照明', '2025-01-01 00:00:00', '2025-01-01 00:00:00');
INSERT INTO `courts` VALUES (7, '网球场C2', 'tennis', 'available', '标准网球场，硬地场地', 100.00, 4, '硬地场地、专业网球网、LED照明', '2025-01-01 00:00:00', '2025-01-01 00:00:00');
INSERT INTO `courts` VALUES (8, '乒乓球场D1', 'pingpong', 'available', '标准乒乓球场，专业球台', 40.00, 4, '专业乒乓球台、LED照明、空调', '2025-01-01 00:00:00', '2025-01-01 00:00:00');
INSERT INTO `courts` VALUES (9, '乒乓球场D2', 'pingpong', 'available', '标准乒乓球场，专业球台', 40.00, 4, '专业乒乓球台、LED照明、空调', '2025-01-01 00:00:00', '2025-01-01 00:00:00');
INSERT INTO `courts` VALUES (10, '乒乓球场D3', 'pingpong', 'available', '标准乒乓球场，专业球台', 40.00, 4, '专业乒乓球台、LED照明、空调', '2025-01-01 00:00:00', '2025-01-01 00:00:00');

-- ----------------------------
-- Table structure for db_account
-- ----------------------------
DROP TABLE IF EXISTS `db_account`;
CREATE TABLE `db_account`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `unique_name`(`username` ASC) USING BTREE,
  UNIQUE INDEX `unique_email`(`email` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of db_account
-- ----------------------------
INSERT INTO `db_account` VALUES (1, NULL, 'admin', '$2a$10$6Q4t2d.v.E16CSloXuvsGui3fF30JNdSLMJnv72Fpsxp2uvsNKQuC');

-- ----------------------------
-- Table structure for event_enrollments
-- ----------------------------
DROP TABLE IF EXISTS `event_enrollments`;
CREATE TABLE `event_enrollments`  (
  `enrollment_id` bigint NOT NULL AUTO_INCREMENT COMMENT '报名编号（主键）',
  `event_id` bigint NOT NULL COMMENT '活动编号（外键）',
  `memberId` bigint NOT NULL COMMENT '会员编号（外键）',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'enrolled' COMMENT '报名状态（enrolled-已报名，checkedIn-已签到，completed-已完成，cancelled-已取消）',
  `enrollment_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `check_in_time` datetime NULL DEFAULT NULL COMMENT '签到时间',
  `completion_time` datetime NULL DEFAULT NULL COMMENT '完成时间',
  `cancellation_time` datetime NULL DEFAULT NULL COMMENT '取消时间',
  `cancellation_reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '取消原因',
  `approval_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'approved' COMMENT '审核状态（pending-待审核，approved-已通过，rejected-已拒绝）',
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `approval_remarks` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '审核备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `points_earned` int NULL DEFAULT 0 COMMENT '获得积分数',
  `attendance_time` datetime NULL DEFAULT NULL COMMENT '签到时间',
  `rating` int NULL DEFAULT NULL COMMENT '评分（1-5分）',
  `feedback` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '参与反馈',
  PRIMARY KEY (`enrollment_id`) USING BTREE,
  INDEX `idx_event_id`(`event_id` ASC) USING BTREE,
  INDEX `idx_member_id`(`memberId` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_enrollment_time`(`enrollment_time` ASC) USING BTREE,
  INDEX `idx_approval_status`(`approval_status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '活动报名表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of event_enrollments
-- ----------------------------
INSERT INTO `event_enrollments` VALUES (7, 14, 4, 'enrolled', '2025-08-06 16:29:51', NULL, NULL, NULL, NULL, 'approved', NULL, NULL, '2025-08-06 16:29:51', '2025-08-06 16:29:51', 0, NULL, NULL, NULL);
INSERT INTO `event_enrollments` VALUES (8, 17, 4, 'completed', '2025-08-07 14:21:12', '2025-08-07 14:47:10', '2025-08-07 14:51:37', NULL, NULL, 'approved', NULL, NULL, '2025-08-07 14:21:12', '2025-08-07 16:50:07', 0, NULL, 5, '1');
INSERT INTO `event_enrollments` VALUES (9, 16, 4, 'completed', '2025-08-07 15:11:43', '2025-08-07 16:24:32', '2025-08-07 16:34:22', NULL, NULL, 'pending', NULL, NULL, '2025-08-07 15:11:43', '2025-08-07 17:20:19', 0, NULL, 5, '好');

-- ----------------------------
-- Table structure for event_reviews
-- ----------------------------
DROP TABLE IF EXISTS `event_reviews`;
CREATE TABLE `event_reviews`  (
  `review_id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价编号（主键）',
  `enrollment_id` bigint NOT NULL COMMENT '报名编号（外键）',
  `event_id` bigint NOT NULL COMMENT '活动编号（外键，冗余字段便于查询）',
  `memberId` int NOT NULL COMMENT '会员编号（外键，冗余字段便于查询）',
  `rating` int NOT NULL COMMENT '评分（1-5分）',
  `review_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '评价内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_anonymous` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否匿名评价',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'published' COMMENT '评价状态（published-已发布，hidden-已隐藏，deleted-已删除）',
  `admin_reply` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '管理员回复',
  `admin_reply_time` datetime NULL DEFAULT NULL COMMENT '管理员回复时间',
  `like_count` int NOT NULL DEFAULT 0 COMMENT '点赞数',
  `helpful_count` int NOT NULL DEFAULT 0 COMMENT '有用数',
  PRIMARY KEY (`review_id`) USING BTREE,
  UNIQUE INDEX `unique_enrollment_review`(`enrollment_id` ASC) USING BTREE,
  INDEX `idx_event_id`(`event_id` ASC) USING BTREE,
  INDEX `idx_member_id`(`memberId` ASC) USING BTREE,
  INDEX `idx_rating`(`rating` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `event_reviews_ibfk_1` FOREIGN KEY (`enrollment_id`) REFERENCES `event_enrollments` (`enrollment_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `event_reviews_ibfk_2` FOREIGN KEY (`event_id`) REFERENCES `events` (`event_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `event_reviews_ibfk_3` FOREIGN KEY (`memberId`) REFERENCES `members` (`memberId`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '活动评价表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of event_reviews
-- ----------------------------

-- ----------------------------
-- Table structure for events
-- ----------------------------
DROP TABLE IF EXISTS `events`;
CREATE TABLE `events`  (
  `event_id` bigint NOT NULL AUTO_INCREMENT COMMENT '活动编号（主键）',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '活动名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '活动描述',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '活动地点',
  `start_time` datetime NOT NULL COMMENT '活动开始时间',
  `end_time` datetime NOT NULL COMMENT '活动结束时间',
  `capacity` int NOT NULL DEFAULT 0 COMMENT '参与人数限制',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '报名费用',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'draft' COMMENT '活动状态（draft-草稿，published-已发布，ongoing-进行中，completed-已完成，cancelled-已取消）',
  `current_enrollments` int NOT NULL DEFAULT 0 COMMENT '当前报名人数',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `creator_id` bigint NOT NULL COMMENT '创建者ID（管理员ID）',
  `event_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '活动类型（competition-比赛，training-培训，lecture-讲座，social-社交活动）',
  `registration_deadline` datetime NULL DEFAULT NULL COMMENT '报名截止时间',
  `requirements` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '参与要求',
  `contact_info` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系方式',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '活动图片URL',
  `tags` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '活动标签',
  `cancellation_reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '取消原因',
  `points_reward` int NULL DEFAULT 0 COMMENT '参与奖励积分',
  `organizer_id` bigint NULL DEFAULT NULL COMMENT '组织者ID',
  `max_participants` int NULL DEFAULT NULL COMMENT '最大参与人数（NULL表示不限制）',
  `requires_approval` tinyint(1) NULL DEFAULT 0 COMMENT '是否需要审核（0-不需要，1-需要）',
  PRIMARY KEY (`event_id`) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_event_type`(`event_type` ASC) USING BTREE,
  INDEX `idx_start_time`(`start_time` ASC) USING BTREE,
  INDEX `idx_creator_id`(`creator_id` ASC) USING BTREE,
  INDEX `idx_registration_deadline`(`registration_deadline` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '活动表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of events
-- ----------------------------
INSERT INTO `events` VALUES (14, '篮球友谊赛', '欢迎所有篮球爱好者参加的友谊比赛，提高球技，结交朋友', '篮球场A', '2025-09-01 06:00:00', '2025-09-08 08:00:00', 20, 0.00, 'published', 2, '2025-07-26 10:54:01', '2025-08-06 16:29:51', 1, 'competition', '2025-08-30 13:21:00', '身体健康，无心脏病等疾病', '联系人：张教练 13800138001', NULL, '篮球,友谊赛,运动', NULL, 0, 1, 20, 0);
INSERT INTO `events` VALUES (15, '羽毛球技能培训', '专业教练指导的羽毛球技能提升培训课程', '羽毛球场B', '2025-09-05 01:00:00', '2025-09-05 03:00:00', 15, 50.00, 'published', 1, '2025-07-26 10:54:01', '2025-08-06 14:36:07', 1, 'training', '2025-08-30 15:59:59', '适合初学者和中级选手', '联系人：李教练 13800138002', NULL, '羽毛球,培训,技能提升', NULL, 0, 1, 15, 0);
INSERT INTO `events` VALUES (16, '会员联谊活动', '会员之间的交流联谊活动，增进友谊', '休闲区', '2025-08-07 15:50:00', '2025-08-07 17:50:00', 30, 20.00, 'ongoing', 2, '2025-07-26 10:54:01', '2025-08-07 15:50:10', 1, 'social', '2025-08-07 07:25:59', '仅限会员参加', '联系人：赵经理 13800138004', NULL, '联谊,社交,会员活动', NULL, 0, 1, 30, 1);
INSERT INTO `events` VALUES (17, '瑜伽体验课', '专业瑜伽老师带领的瑜伽体验课程', '瑜伽室', '2025-08-07 14:30:00', '2025-08-07 16:30:00', 15, 0.00, 'completed', 1, '2025-07-26 10:54:01', '2025-08-07 16:30:19', 1, 'training', '2025-08-07 14:25:00', '请穿着舒适的运动服装', '联系人：刘老师 13800138005', NULL, '瑜伽,体验课,放松', NULL, 25, 1, 15, 0);
INSERT INTO `events` VALUES (18, '游泳比赛', '年度游泳比赛，欢迎各级别选手参加', '游泳馆', '2025-09-15 08:00:00', '2025-09-15 10:00:00', 25, 30.00, 'published', 0, '2025-07-26 10:54:01', '2025-08-05 14:24:11', 1, 'competition', '2025-08-30 15:59:59', '会游泳，身体健康', '联系人：王教练 13800138006', NULL, '游泳,比赛,竞技', NULL, 50, 1, 25, 1);

-- ----------------------------
-- Table structure for member_benefits
-- ----------------------------
DROP TABLE IF EXISTS `member_benefits`;
CREATE TABLE `member_benefits`  (
  `benefitId` int NOT NULL AUTO_INCREMENT COMMENT '权益编号',
  `benefitName` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权益名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '权益描述',
  `benefitType` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权益类型',
  `targetLevel` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '适用会员等级',
  `benefitValue` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '权益值',
  `startTime` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `endTime` datetime NULL DEFAULT NULL COMMENT '失效时间',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'active' COMMENT '状态',
  `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`benefitId`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '会员权益表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of member_benefits
-- ----------------------------
INSERT INTO `member_benefits` VALUES (1, '积分双倍', '消费获得双倍积分', '积分规则', 'VIP会员', '2.0', '2025-01-01 00:00:00', '2025-12-31 23:59:59', 'active', '2025-01-01 00:00:00');
INSERT INTO `member_benefits` VALUES (2, '场地预约优先', '享受场地预约优先权', '预约特权', 'VIP会员', 'priority', '2025-01-01 00:00:00', '2025-12-31 23:59:59', 'active', '2025-01-01 00:00:00');
INSERT INTO `member_benefits` VALUES (3, '课程9折优惠', '所有课程享受9折优惠', '优惠折扣', '黄金会员', '0.9', '2025-01-01 00:00:00', '2025-12-31 23:59:59', 'active', '2025-01-01 00:00:00');
INSERT INTO `member_benefits` VALUES (4, '免费生日场地', '生日当月免费使用场地1小时', '专属活动', '普通会员', 'birthday_free', '2025-01-01 00:00:00', '2025-12-31 23:59:59', 'active', '2025-01-01 00:00:00');

-- ----------------------------
-- Table structure for member_level_history
-- ----------------------------
DROP TABLE IF EXISTS `member_level_history`;
CREATE TABLE `member_level_history`  (
  `historyId` int NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `memberId` int NOT NULL COMMENT '会员ID',
  `fromLevel` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '原等级',
  `toLevel` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '新等级',
  `upgradeReason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '升级原因',
  `pointsAtUpgrade` int NULL DEFAULT NULL COMMENT '升级时的积分',
  `upgradeTime` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '升级时间',
  PRIMARY KEY (`historyId`) USING BTREE,
  INDEX `idx_member_id`(`memberId` ASC) USING BTREE,
  INDEX `idx_upgrade_time`(`upgradeTime` ASC) USING BTREE,
  CONSTRAINT `member_level_history_ibfk_1` FOREIGN KEY (`memberId`) REFERENCES `members` (`memberId`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '会员等级升级记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of member_level_history
-- ----------------------------
INSERT INTO `member_level_history` VALUES (1, 1, '普通会员', '银卡会员', '积分达到1000分', 1000, '2025-07-24 15:35:53');
INSERT INTO `member_level_history` VALUES (2, 4, '普通会员', '银卡会员', '积分达到1000分', 1000, '2025-07-24 17:56:54');

-- ----------------------------
-- Table structure for member_levels
-- ----------------------------
DROP TABLE IF EXISTS `member_levels`;
CREATE TABLE `member_levels`  (
  `levelId` int NOT NULL AUTO_INCREMENT COMMENT '等级ID',
  `levelName` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '等级名称',
  `levelDescription` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '等级描述',
  `minPoints` int NOT NULL DEFAULT 0 COMMENT '升级所需最低积分',
  `maxPoints` int NULL DEFAULT NULL COMMENT '等级积分上限（可选）',
  `discountRate` decimal(3, 2) NULL DEFAULT 0.00 COMMENT '折扣率（0.1表示9折）',
  `priorityBooking` int NULL DEFAULT 0 COMMENT '提前预约天数',
  `freeBookingTimes` int NULL DEFAULT 0 COMMENT '每月免费预约次数',
  `specialPrivileges` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '特殊权益描述',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'active' COMMENT '状态：active(启用)、inactive(禁用)',
  `sortOrder` int NULL DEFAULT 0 COMMENT '排序顺序',
  `createTime` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`levelId`) USING BTREE,
  UNIQUE INDEX `levelName`(`levelName` ASC) USING BTREE,
  INDEX `idx_level_name`(`levelName` ASC) USING BTREE,
  INDEX `idx_min_points`(`minPoints` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_sort_order`(`sortOrder` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '会员等级表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of member_levels
-- ----------------------------
INSERT INTO `member_levels` VALUES (1, '普通会员', '注册即可获得的基础会员等级', 0, 999, 0.00, 0, 0, '基础预约权限', 'active', 1, '2025-07-24 15:35:53', '2025-07-24 15:35:53');
INSERT INTO `member_levels` VALUES (2, '银卡会员', '消费满1000积分可升级', 1000, 2999, 0.05, 1, 1, '95折优惠，提前1天预约，每月1次免费预约', 'active', 2, '2025-07-24 15:35:53', '2025-07-24 15:35:53');
INSERT INTO `member_levels` VALUES (3, '金卡会员', '消费满3000积分可升级', 3000, 4999, 0.10, 3, 2, '9折优惠，提前3天预约，每月2次免费预约', 'active', 3, '2025-07-24 15:35:53', '2025-07-24 15:35:53');
INSERT INTO `member_levels` VALUES (4, '白金会员', '消费满5000积分可升级', 5000, 9999, 0.15, 7, 3, '85折优惠，提前7天预约，每月3次免费预约，专属客服', 'active', 4, '2025-07-24 15:35:53', '2025-07-24 15:35:53');
INSERT INTO `member_levels` VALUES (5, '钻石会员', '消费满10000积分可升级', 10000, NULL, 0.20, 14, 5, '8折优惠，提前14天预约，每月5次免费预约，专属客服，生日特权', 'active', 5, '2025-07-24 15:35:53', '2025-07-24 15:35:53');

-- ----------------------------
-- Table structure for member_points_records
-- ----------------------------
DROP TABLE IF EXISTS `member_points_records`;
CREATE TABLE `member_points_records`  (
  `recordId` int NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `memberId` int NOT NULL COMMENT '会员ID',
  `changeType` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '变动类型：earn(获得)、spend(消费)、expire(过期)',
  `pointsChange` int NOT NULL COMMENT '积分变动数量（正数为增加，负数为减少）',
  `pointsBefore` int NOT NULL DEFAULT 0 COMMENT '变动前积分',
  `pointsAfter` int NOT NULL DEFAULT 0 COMMENT '变动后积分',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '变动描述',
  `relatedOrderId` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '关联订单ID（可选）',
  `createTime` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
  PRIMARY KEY (`recordId`) USING BTREE,
  INDEX `idx_member_id`(`memberId` ASC) USING BTREE,
  INDEX `idx_change_type`(`changeType` ASC) USING BTREE,
  INDEX `idx_create_time`(`createTime` ASC) USING BTREE,
  CONSTRAINT `member_points_records_ibfk_1` FOREIGN KEY (`memberId`) REFERENCES `members` (`memberId`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '会员积分记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of member_points_records
-- ----------------------------
INSERT INTO `member_points_records` VALUES (1, 1, 'earn', 100, 0, 100, '注册奖励积分', NULL, '2025-07-24 15:36:06');
INSERT INTO `member_points_records` VALUES (2, 1, 'earn', 50, 100, 150, '完成首次预约', NULL, '2025-07-24 15:36:06');
INSERT INTO `member_points_records` VALUES (3, 1, 'spend', -20, 150, 130, '兑换优惠券', NULL, '2025-07-24 15:36:06');
INSERT INTO `member_points_records` VALUES (4, 1, 'earn', 30, 130, 160, '场馆消费积分', NULL, '2025-07-24 15:36:06');
INSERT INTO `member_points_records` VALUES (5, 4, 'earn', 1000, 0, 1000, '管理员手动增加积分', NULL, '2025-07-24 17:56:54');
INSERT INTO `member_points_records` VALUES (6, 4, 'earn', 3, 1000, 1003, '购买套餐：标准套餐', 'PKG202507261634224939', '2025-07-26 16:34:22');
INSERT INTO `member_points_records` VALUES (7, 4, 'earn', 3, 1003, 1006, '购买套餐：标准套餐', 'PKG202507261635445708', '2025-07-26 16:35:45');

-- ----------------------------
-- Table structure for members
-- ----------------------------
DROP TABLE IF EXISTS `members`;
CREATE TABLE `members`  (
  `memberId` int NOT NULL AUTO_INCREMENT COMMENT '会员编号',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码，加密存储',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号码',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `registerTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '普通会员' COMMENT '会员等级',
  `points` int NOT NULL DEFAULT 0 COMMENT '积分',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像文件路径',
  PRIMARY KEY (`memberId`) USING BTREE,
  UNIQUE INDEX `unique_username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `unique_email`(`email` ASC) USING BTREE,
  UNIQUE INDEX `unique_phone`(`phone` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '会员表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of members
-- ----------------------------
INSERT INTO `members` VALUES (1, 'admin', '$2a$10$6Q4t2d.v.E16CSloXuvsGui3fF30JNdSLMJnv72Fpsxp2uvsNKQuC', '13800138000', 'admin@example.com', '2025-01-01 00:00:00', '钻石会员', 15000, '/api/upload/avatar/avatar_1_6a4c104c-5807-419b-be65-3a92e37756ba.jpg');
INSERT INTO `members` VALUES (4, 'user', '$2a$10$QokmVM47NVsSdg1QgmB9oOvnva1.5DwTGiNSNYJeBglgj8H85Z89e', '18869452630', '3100573719@qq.com', '2025-07-24 14:25:57', '银卡会员', 1006, '/api/upload/avatar/avatar_4_cd1e9fc5-92ec-4366-becf-53cf371cf0b1.jpg');

-- ----------------------------
-- Table structure for package_purchase_records
-- ----------------------------
DROP TABLE IF EXISTS `package_purchase_records`;
CREATE TABLE `package_purchase_records`  (
  `purchaseRecordId` int NOT NULL AUTO_INCREMENT COMMENT '购买记录编号',
  `packageId` int NOT NULL COMMENT '套餐编号',
  `memberId` int NOT NULL COMMENT '会员编号',
  `purchaseTime` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '购买时间',
  `expirationTime` timestamp NOT NULL COMMENT '到期时间',
  `usedDuration` int NULL DEFAULT 0 COMMENT '已使用时长（小时）',
  `totalDuration` int NOT NULL COMMENT '总时长（小时）',
  `actualPrice` decimal(10, 2) NOT NULL COMMENT '实际支付价格',
  `originalPrice` decimal(10, 2) NOT NULL COMMENT '原价',
  `discountRate` decimal(3, 2) NULL DEFAULT 1.00 COMMENT '折扣率（1.00表示无折扣）',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'active' COMMENT '状态：active(有效)、expired(已过期)、used(已用完)',
  `paymentMethod` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'online' COMMENT '支付方式',
  `orderNumber` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '订单号',
  `remarks` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '备注',
  PRIMARY KEY (`purchaseRecordId`) USING BTREE,
  UNIQUE INDEX `orderNumber`(`orderNumber` ASC) USING BTREE,
  INDEX `idx_package_id`(`packageId` ASC) USING BTREE,
  INDEX `idx_member_id`(`memberId` ASC) USING BTREE,
  INDEX `idx_purchase_time`(`purchaseTime` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_expiration_time`(`expirationTime` ASC) USING BTREE,
  CONSTRAINT `package_purchase_records_ibfk_1` FOREIGN KEY (`packageId`) REFERENCES `packages` (`packageId`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `package_purchase_records_ibfk_2` FOREIGN KEY (`memberId`) REFERENCES `members` (`memberId`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '套餐购买记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of package_purchase_records
-- ----------------------------
INSERT INTO `package_purchase_records` VALUES (1, 2, 4, '2025-07-26 16:34:22', '2025-09-24 16:34:22', 4, 20, 332.50, 350.00, 0.95, 'active', '????', 'PKG202507261634224939', '????');
INSERT INTO `package_purchase_records` VALUES (2, 2, 4, '2025-07-26 16:35:44', '2025-09-24 16:35:45', 0, 20, 332.50, 350.00, 0.95, 'active', '微信支付', 'PKG202507261635445708', '');

-- ----------------------------
-- Table structure for package_usage_records
-- ----------------------------
DROP TABLE IF EXISTS `package_usage_records`;
CREATE TABLE `package_usage_records`  (
  `usageRecordId` int NOT NULL AUTO_INCREMENT COMMENT '使用记录编号',
  `purchaseRecordId` int NOT NULL COMMENT '购买记录编号',
  `bookingId` int NULL DEFAULT NULL COMMENT '预约编号（关联预约表）',
  `usedTime` int NOT NULL COMMENT '使用时长（小时）',
  `startTime` timestamp NOT NULL COMMENT '使用开始时间',
  `endTime` timestamp NOT NULL COMMENT '使用结束时间',
  `courtName` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '使用场地名称',
  `courtType` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '使用场地类型',
  `createTime` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'completed' COMMENT '使用状态：pending(待使用)、using(使用中)、completed(已完成)、cancelled(已取消)',
  `remarks` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '备注',
  PRIMARY KEY (`usageRecordId`) USING BTREE,
  INDEX `idx_purchase_record_id`(`purchaseRecordId` ASC) USING BTREE,
  INDEX `idx_booking_id`(`bookingId` ASC) USING BTREE,
  INDEX `idx_start_time`(`startTime` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `package_usage_records_ibfk_1` FOREIGN KEY (`purchaseRecordId`) REFERENCES `package_purchase_records` (`purchaseRecordId`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '套餐使用记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of package_usage_records
-- ----------------------------
INSERT INTO `package_usage_records` VALUES (1, 1, 7, 2, '2025-07-31 14:00:00', '2025-07-31 16:00:00', '羽毛球场A3', 'badminton', '2025-07-29 14:54:16', '待使用', '');

-- ----------------------------
-- Table structure for packages
-- ----------------------------
DROP TABLE IF EXISTS `packages`;
CREATE TABLE `packages`  (
  `packageId` int NOT NULL AUTO_INCREMENT COMMENT '套餐编号',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '套餐名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '套餐描述',
  `price` decimal(10, 2) NOT NULL COMMENT '套餐价格',
  `duration` int NOT NULL COMMENT '包含的场地使用时长（小时）',
  `validityPeriod` int NOT NULL COMMENT '有效期（天）',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'onSale' COMMENT '套餐状态：onSale(在售)、offSale(下架)',
  `createTime` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `creatorId` int NULL DEFAULT NULL COMMENT '创建者ID（管理员ID）',
  `sortOrder` int NULL DEFAULT 0 COMMENT '排序顺序',
  `memberDiscountEnabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否支持会员折扣',
  `minMemberLevel` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '普通会员' COMMENT '最低会员等级要求',
  PRIMARY KEY (`packageId`) USING BTREE,
  INDEX `idx_name`(`name` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_price`(`price` ASC) USING BTREE,
  INDEX `idx_sort_order`(`sortOrder` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '套餐表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of packages
-- ----------------------------
INSERT INTO `packages` VALUES (2, '标准套餐', '适合经常运动的用户，包含20小时场地使用时间，性价比高', 350.00, 20, 60, 'onSale', '2025-07-26 12:01:05', '2025-07-26 12:01:05', NULL, 2, 1, '普通会员');
INSERT INTO `packages` VALUES (3, '高级套餐', '适合运动爱好者，包含40小时场地使用时间', 600.00, 40, 90, 'onSale', '2025-07-26 12:01:05', '2025-07-26 12:01:05', NULL, 3, 1, '银卡会员');
INSERT INTO `packages` VALUES (4, 'VIP套餐', '适合专业运动员和重度用户，包含80小时场地使用时间', 1000.00, 80, 120, 'onSale', '2025-07-26 12:01:05', '2025-07-26 12:01:05', NULL, 4, 1, '金卡会员');
INSERT INTO `packages` VALUES (5, '年度套餐', '全年无限制使用，适合场馆常客', 2000.00, 365, 365, 'onSale', '2025-07-26 12:01:05', '2025-07-26 12:01:05', NULL, 5, 1, '钻石会员');

-- ----------------------------
-- Table structure for persistent_logins
-- ----------------------------
DROP TABLE IF EXISTS `persistent_logins`;
CREATE TABLE `persistent_logins`  (
  `username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `series` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `token` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `last_used` timestamp NOT NULL,
  PRIMARY KEY (`series`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of persistent_logins
-- ----------------------------

-- ----------------------------
-- Table structure for schedules
-- ----------------------------
DROP TABLE IF EXISTS `schedules`;
CREATE TABLE `schedules`  (
  `schedule_id` bigint NOT NULL AUTO_INCREMENT COMMENT '排课编号（主键）',
  `course_id` bigint NOT NULL COMMENT '课程编号',
  `course_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程名称',
  `instructor_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '教练姓名',
  `schedule_date` date NOT NULL COMMENT '排课日期',
  `start_time` time NOT NULL COMMENT '开始时间',
  `end_time` time NOT NULL COMMENT '结束时间',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '上课地点',
  `capacity` int NOT NULL DEFAULT 0 COMMENT '课程容量',
  `current_enrollments` int NOT NULL DEFAULT 0 COMMENT '当前报名人数',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'scheduled' COMMENT '排课状态（scheduled-已排课，ongoing-进行中，completed-已完成，cancelled-已取消）',
  `cancellation_reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '取消原因',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`schedule_id`) USING BTREE,
  INDEX `idx_course_id`(`course_id` ASC) USING BTREE,
  INDEX `idx_schedule_date`(`schedule_date` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_start_time`(`start_time` ASC) USING BTREE,
  CONSTRAINT `fk_schedules_course_id` FOREIGN KEY (`course_id`) REFERENCES `courses` (`course_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '排课表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of schedules
-- ----------------------------
INSERT INTO `schedules` VALUES (1, 1, '瑜伽基础课', '李瑜伽', '2025-08-16', '09:00:00', '10:00:00', '瑜伽室A', 15, 1, 'scheduled', NULL, '2025-01-15 10:00:00', '2025-08-05 15:15:00');
INSERT INTO `schedules` VALUES (2, 1, '瑜伽基础课', '李瑜伽', '2025-02-03', '09:00:00', '10:00:00', '瑜伽室A', 15, 0, 'scheduled', NULL, '2025-01-15 10:00:00', '2025-01-15 10:00:00');
INSERT INTO `schedules` VALUES (3, 2, '高强度间歇训练', '王健身', '2025-08-16', '19:00:00', '19:45:00', '健身房B', 12, 0, 'scheduled', NULL, '2025-01-15 10:30:00', '2025-08-01 16:50:07');
INSERT INTO `schedules` VALUES (4, 3, '拉丁舞入门', '张舞蹈', '2025-08-16', '14:00:00', '15:30:00', '舞蹈室C', 20, 1, 'scheduled', NULL, '2025-01-15 11:00:00', '2025-08-05 14:39:38');
INSERT INTO `schedules` VALUES (5, 4, '游泳技能提升', '刘游泳', '2025-08-16', '16:00:00', '17:00:00', '游泳池', 8, 0, 'scheduled', NULL, '2025-01-15 11:30:00', '2025-08-05 15:44:32');
INSERT INTO `schedules` VALUES (6, 5, '太极拳养生', '陈太极', '2025-08-16', '07:00:00', '08:15:00', '太极练习场', 25, 1, 'scheduled', NULL, '2025-01-15 12:00:00', '2025-08-05 14:35:26');

-- ----------------------------
-- View structure for member_level_benefits_view
-- ----------------------------
DROP VIEW IF EXISTS `member_level_benefits_view`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `member_level_benefits_view` AS select `ml`.`levelId` AS `levelId`,`ml`.`levelName` AS `levelName`,`ml`.`levelDescription` AS `levelDescription`,`ml`.`minPoints` AS `minPoints`,`ml`.`maxPoints` AS `maxPoints`,concat(round(((1 - `ml`.`discountRate`) * 100),0),'折') AS `discount`,`ml`.`priorityBooking` AS `priorityBooking`,`ml`.`freeBookingTimes` AS `freeBookingTimes`,`ml`.`specialPrivileges` AS `specialPrivileges`,count(`m`.`memberId`) AS `memberCount` from (`member_levels` `ml` left join `members` `m` on((`ml`.`levelName` = `m`.`level`))) where (`ml`.`status` = 'active') group by `ml`.`levelId`,`ml`.`levelName`,`ml`.`levelDescription`,`ml`.`minPoints`,`ml`.`maxPoints`,`ml`.`discountRate`,`ml`.`priorityBooking`,`ml`.`freeBookingTimes`,`ml`.`specialPrivileges` order by `ml`.`sortOrder`;

-- ----------------------------
-- View structure for member_package_usage
-- ----------------------------
DROP VIEW IF EXISTS `member_package_usage`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `member_package_usage` AS select `m`.`memberId` AS `memberId`,`m`.`username` AS `username`,`m`.`level` AS `memberLevel`,count(`ppr`.`purchaseRecordId`) AS `totalPackagesPurchased`,coalesce(sum(`ppr`.`actualPrice`),0) AS `totalSpent`,coalesce(sum(`ppr`.`usedDuration`),0) AS `totalUsedHours`,coalesce(sum(`ppr`.`totalDuration`),0) AS `totalAvailableHours`,count((case when (`ppr`.`status` = 'active') then 1 end)) AS `activePackages`,count((case when (`ppr`.`status` = 'expired') then 1 end)) AS `expiredPackages` from (`members` `m` left join `package_purchase_records` `ppr` on((`m`.`memberId` = `ppr`.`memberId`))) group by `m`.`memberId`,`m`.`username`,`m`.`level`;

-- ----------------------------
-- View structure for member_points_summary
-- ----------------------------
DROP VIEW IF EXISTS `member_points_summary`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `member_points_summary` AS select `m`.`memberId` AS `memberId`,`m`.`username` AS `username`,`m`.`points` AS `currentPoints`,count(`mpr`.`recordId`) AS `totalRecords`,sum((case when (`mpr`.`changeType` = 'earn') then `mpr`.`pointsChange` else 0 end)) AS `totalEarned`,sum((case when (`mpr`.`changeType` = 'spend') then abs(`mpr`.`pointsChange`) else 0 end)) AS `totalSpent` from (`members` `m` left join `member_points_records` `mpr` on((`m`.`memberId` = `mpr`.`memberId`))) group by `m`.`memberId`,`m`.`username`,`m`.`points`;

-- ----------------------------
-- View structure for package_statistics
-- ----------------------------
DROP VIEW IF EXISTS `package_statistics`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `package_statistics` AS select `p`.`packageId` AS `packageId`,`p`.`name` AS `packageName`,`p`.`price` AS `price`,`p`.`duration` AS `duration`,`p`.`status` AS `status`,count(`ppr`.`purchaseRecordId`) AS `totalPurchases`,coalesce(sum(`ppr`.`actualPrice`),0) AS `totalRevenue`,coalesce(avg(`ppr`.`actualPrice`),0) AS `avgPrice`,coalesce(sum(`ppr`.`usedDuration`),0) AS `totalUsedDuration`,coalesce(sum(`ppr`.`totalDuration`),0) AS `totalDuration`,(case when (sum(`ppr`.`totalDuration`) > 0) then round(((sum(`ppr`.`usedDuration`) * 100.0) / sum(`ppr`.`totalDuration`)),2) else 0 end) AS `usageRate` from (`packages` `p` left join `package_purchase_records` `ppr` on((`p`.`packageId` = `ppr`.`packageId`))) group by `p`.`packageId`,`p`.`name`,`p`.`price`,`p`.`duration`,`p`.`status`;

SET FOREIGN_KEY_CHECKS = 1;
