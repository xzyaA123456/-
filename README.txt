============================================
TTMS 剧院票务管理系统
============================================

一、项目简介
----------------------------------------
TTMS (Theatre Ticket Management System) 是一个用于剧院演出的票务管理系统，
支持演出厅管理、剧目管理、演出计划安排、在线购票、订单管理等功能。

技术栈：
- 前端：HTML + CSS + JavaScript
- 后端：Spring Boot 2.7.14 + MyBatis-Plus
- 数据库：MySQL
- JDK：Java 8

二、项目结构
----------------------------------------
E:\ttms\
├── backend/           # Spring Boot 后端项目
│   ├── src/         # Java 源码
│   └── pom.xml      # Maven 配置
├── frontend/         # 前端页面
│   └── public/      # 静态页面
├── sql/
│   └── init.sql     # 数据库初始化脚本
├── start_all.bat    # 启动脚本（自动启动全部服务）
└── README.txt        # 说明文档

三、准备工作
----------------------------------------
1. 安装 JDK 8+
2. 安装 MySQL（端口 3306）
3. 安装 Maven（已配置在 E:\maven\apache-maven-3.9.14）
4. 安装 Python（用于前端服务器，可选）
5. 修改脚本
需要修改以下几处：

init_db.bat（数据库初始化）：
  行号    内容                          说明
  10      MYSQL_USER=root               改成你的 MySQL 用户名
  11      MYSQL_PASS=aA@123456         改成你的 MySQL 密码

start_all.bat（启动后端和前端）：
  行号    内容                                          说明
  10      MAVEN_HOME=D:\java\apache-maven-3.6.3      改成你的 Maven 安装路径
  11      JAVA_HOME=C:\Program Files (x86)\Java\jdk1.8.0_202                        改成你的 JDK 安装路径

四、启动方式
---------------------------------------
方式一：使用启动脚本（推荐）
1. 首次使用：双击 init_db.bat 初始化数据库（若数据库存在则会覆盖）
2. 日常启动：双击 start_all.bat，将自动：
   - 启动后端（端口 8080）
   - 启动前端服务器（端口 8081）

方式二：手动启动
1. 启动 MySQL 服务

2. 启动后端：
   cd E:\ttms\backend
   E:\maven\apache-maven-3.9.14\bin\mvn.cmd spring-boot:run

3. 启动前端：
   cd E:\ttms\frontend\public
   python -m http.server 8081

ps：目前存在的bug有用户登录会自动返回，管理员剧目增加无效？

若想修改可以使用https://github.com/anomalyco/opencode(推荐,本项目由此ai全部写得) 或者使用字节的trae
到时候课设周修复一下就行了
还有git版本控制中由此前ai用的tomcat版本

五、访问地址
----------------------------------------
前端首页：http://localhost:8081/
管理员登录：http://localhost:8081/admin/login.html
客户登录：http://localhost:8081/customer/login.html
客户注册：http://localhost:8081/customer/register.html

六、测试账号
----------------------------------------
管理员：工号 ADMIN001 / 密码 admin123
客户：自行注册

七、配置说明
----------------------------------------
数据库配置（backend/src/main/resources/application.yml）：
  username: root
  password: root
  url: jdbc:mysql://localhost:3306/ttms

如需修改数据库账号，请编辑该文件。

八、功能说明
----------------------------------------
管理员功能：
- 演出厅管理（增删改查）
- 剧目管理（增删改查）
- 演出计划管理
- 销售订单查看
- 员工管理
- 验票

客户功能：
- 注册/登录
- 查看剧目信息
- 选择座位购票
- 查看订单
- 申请退款

九、数据库表结构
----------------------------------------
studio     - 演出厅表
play       - 剧目表
schedule   - 演出计划表
seat       - 座位表
employee   - 员工表
customer   - 客户表
ticket     - 票表
sale       - 销售订单表
sale_item  - 销售明细表

============================================