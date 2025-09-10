# 智能体育场馆管理系统

## 项目简介

智能体育场馆管理系统是一个基于前后端分离架构的现代化体育场馆综合管理平台。系统集成了会员管理、场地预约、活动管理、设备管理、财务管理等多个核心模块，为体育场馆提供一站式的数字化管理解决方案。

## 技术栈

### 前端技术栈
- **框架**: Vue 3.5.17
- **构建工具**: Vite 7.0.0
- **UI组件库**: Element Plus 2.10.4
- **状态管理**: Pinia 3.0.3
- **路由管理**: Vue Router 4.5.1
- **HTTP客户端**: Axios 1.10.0
- **图标库**: @element-plus/icons-vue 2.3.1
- **开发工具**: Vue DevTools 7.7.7
- **自动导入**: unplugin-auto-import, unplugin-vue-components

### 后端技术栈
- **框架**: Spring Boot 3.4.7
- **安全框架**: Spring Security
- **数据访问**: Spring Data JDBC + MyBatis 3.0.4
- **数据库**: MySQL
- **缓存**: Redis
- **Java版本**: JDK 17
- **JSON处理**: FastJSON2 2.0.57
- **数据验证**: Spring Boot Validation
- **邮件服务**: Spring Boot Mail
- **工具库**: Lombok 1.18.24

### 开发工具
- **IDE**: IntelliJ IDEA
- **版本控制**: Git
- **项目管理**: Maven
- **API测试**: 支持RESTful API

## 核心功能模块

### 1. 用户认证与授权
- ✅ 用户注册（支持邮箱注册，手机号可选）
- ✅ 用户登录（支持用户名、邮箱登录）
- ✅ 密码重置（通过邮箱重置）
- ✅ 基于Session的验证
- ✅ 角色权限管理

### 2. 会员管理系统
- ✅ 会员注册与信息管理
- ✅ 会员等级体系（普通会员、银卡会员、金卡会员、钻石会员）
- ✅ 积分系统（积分获取、消费、记录查询）
- ✅ 会员权益管理（折扣率、提前预约天数、免费预约次数）
- ✅ 会员数据统计与分析

### 3. 场地管理系统
- ✅ 场地信息管理（羽毛球场、篮球场、网球场、乒乓球场等）
- ✅ 场地状态监控（可用、使用中、维护中、停用）
- ✅ 场地预约管理
- ✅ 场地使用统计
- ✅ 场地可视化大屏（实时状态监控）

### 4. 预约管理系统
- ✅ 在线预约功能
- ✅ 预约时间段管理
- ✅ 预约冲突检测
- ✅ 预约状态跟踪
- ✅ 预约历史记录

### 5. 活动管理系统
- ✅ 活动创建与发布
- ✅ 活动报名管理
- ✅ 活动审核机制
- ✅ 活动费用管理
- ✅ 积分奖励机制
- ✅ 活动统计分析

### 6. 设备管理系统
- ✅ 设备信息管理
- ✅ 设备状态监控
- ✅ 设备维护记录
- ✅ 设备使用统计

### 7. 财务管理系统
- ✅ 收费标准管理
- ✅ 收入统计分析
- ✅ 财务报表生成
- ✅ 支付记录管理

### 8. 教练管理系统
- ✅ 教练信息管理
- ✅ 教练课程安排
- ✅ 教练评价系统
- ✅ 教练收入统计

### 9. 课程管理系统
- ✅ 课程信息管理
- ✅ 课程预约功能
- ✅ 课程评价反馈
- ✅ 课程统计分析

### 10. 系统管理
- ✅ 用户权限管理
- ✅ 系统配置管理
- ✅ 数据备份与恢复
- ✅ 系统日志管理

## 特色功能

### 场地可视化大屏
- 🎯 实时场地状态监控
- 🎯 SVG绘制的场地布局图
- 🎯 场地使用率统计
- 🎯 今日预约和收入数据
- 🎯 系统状态监控

### 智能积分系统
- 🎯 多种积分获取方式
- 🎯 积分消费记录
- 🎯 自动等级升级
- 🎯 积分统计分析

### 会员等级体系
- 🎯 四级会员等级
- 🎯 差异化权益设置
- 🎯 自动升级机制
- 🎯 特殊权益管理

## 项目结构

```
study-project/
├── study-project-frontend/          # 前端项目
│   ├── src/
│   │   ├── components/              # 公共组件
│   │   ├── views/                   # 页面组件
│   │   ├── router/                  # 路由配置
│   │   ├── stores/                  # 状态管理
│   │   └── utils/                   # 工具函数
│   ├── public/                      # 静态资源
│   ├── package.json                 # 前端依赖配置
│   └── vite.config.js              # Vite配置
├── study-project-backend/           # 后端项目
│   ├── src/main/java/com/example/
│   │   ├── controller/              # 控制器层
│   │   ├── service/                 # 服务层
│   │   ├── mapper/                  # 数据访问层
│   │   ├── entity/                  # 实体类
│   │   ├── config/                  # 配置类
│   │   └── utils/                   # 工具类
│   ├── src/main/resources/
│   │   ├── mapper/                  # MyBatis映射文件
│   │   ├── application.yml          # 应用配置
│   │   └── *.sql                    # 数据库脚本
│   └── pom.xml                      # Maven依赖配置
├── uploads/                         # 文件上传目录
└── README.md                        # 项目说明文档
```

## 快速开始

### 环境要求
- Node.js 16+
- Java 17+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

### 后端启动
1. 配置数据库连接信息（application.yml）
2. 导入数据库脚本
3. 启动Redis服务
4. 运行后端服务：
```bash
cd study-project-backend
mvn spring-boot:run
```

### 前端启动
1. 安装依赖：
```bash
cd study-project-frontend
npm install
```
2. 启动开发服务器：
```bash
npm run dev
```

### 访问地址
- 前端应用：http://localhost:5173
- 后端API：http://localhost:8080
- 场地可视化大屏：http://localhost:5173/court-visualization

## 数据库设计

系统包含以下主要数据表：
- `account` - 用户账户表
- `members` - 会员信息表
- `member_levels` - 会员等级表
- `member_points_records` - 积分记录表
- `venues` - 场地信息表
- `bookings` - 预约记录表
- `events` - 活动信息表
- `event_enrollments` - 活动报名表
- `equipment` - 设备信息表
- `coaches` - 教练信息表
- `courses` - 课程信息表
- `financial_records` - 财务记录表

## API文档

系统提供完整的RESTful API接口，主要包括：
- 认证授权接口：`/api/auth/*`
- 会员管理接口：`/api/members/*`
- 场地管理接口：`/api/venues/*`
- 预约管理接口：`/api/bookings/*`
- 活动管理接口：`/api/events/*`
- 设备管理接口：`/api/equipment/*`
- 教练管理接口：`/api/coaches/*`
- 课程管理接口：`/api/courses/*`
- 财务管理接口：`/api/financial/*`

## 开发团队

本项目采用现代化的开发流程和最佳实践：
- 前后端分离架构
- RESTful API设计
- 响应式UI设计
- 模块化代码组织
- 完善的错误处理
- 安全的用户认证

## 许可证

本项目仅供学习和研究使用。进行邮箱验证是用你自己的163邮箱生成的Token，请自行在yml文件中进行修改。

---

**注意**: 这是一个学习项目，包含了完整的体育场馆管理系统功能。如需商业使用，请确保遵循相关法律法规。