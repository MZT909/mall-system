# 新蜂商城（mall-system）

基于开源电商项目 newbee-mall 的后端学习实践，使用 Spring Boot + MyBatis + MySQL + Redis 实现一个完整的电商交易闭环。

> 说明：本项目为个人学习实践，参考 newbee-mall 开源项目完成，用于巩固 Java 后端开发流程。

## 技术栈

- 后端：Spring Boot、Spring MVC、MyBatis / MyBatis-Plus
- 数据库：MySQL
- 缓存：Redis
- 部署：Docker、Docker Compose
- 工具：Maven、IDEA、Postman、Knife4j / Swagger

## 功能模块

- 商品模块：首页轮播、商品分类、商品列表分页检索、商品详情
- 购物车模块：添加商品、修改数量、删除商品
- 订单模块：确认订单、提交订单、订单列表与详情
- 后台管理：商品管理、订单管理、后台登录校验

## 实现要点

- 使用 MyBatis 分页插件完成商品列表的分页检索
- 接入 Redis 缓存首页轮播与热门商品，降低数据库访问压力
- 通过拦截器完成后台登录校验，统一参数校验与全局异常处理
- 使用 Docker 部署 MySQL、Redis 与应用，打通商品浏览 → 加入购物车 → 下单的完整链路

## 本地运行

1. 克隆仓库

   ```bash
   git clone https://github.com/MZT909/mall-system.git
   cd mall-system
   ```

2. 创建数据库并导入 SQL

3. 修改 `application.yml` 中的 MySQL、Redis 连接配置

4. 启动项目

   ```bash
   mvn spring-boot:run
   ```

5. 浏览器访问 `http://localhost:8080`

## 学习收获

- 熟悉 Spring Boot + MyBatis 的分层开发方式与 RESTful 接口设计
- 理解 Redis 缓存在电商场景中的作用与缓存更新思路
- 掌握 Docker 基本操作，能够独立部署依赖服务与应用
                                        
