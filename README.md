# Spring Boot + Vue 电商平台

基于 Spring Boot、Vue2、Element UI、MyBatis-Plus、MySQL 开发的前后端分离电商平台。

## 功能模块

- 前台：商品浏览、商品详情、收藏、下单、支付、我的订单、个人中心
- 后台：用户管理、商品分类管理、商品管理、轮播图管理、公告管理、订单管理
- 通用：JWT 登录认证、角色权限控制、图片上传、分页查询

## 技术栈

- 后端：Spring Boot、MyBatis-Plus、MySQL、JWT
- 前端：Vue2、Element UI、Axios、Vue Router

## 项目亮点

- 使用 JWT + 自定义 `@RequireRole` 注解 + 拦截器实现接口权限控制。
- 使用 `@Transactional` 保证下单、库存扣减、销量更新的一致性。
- 通过数据库条件更新扣减库存，降低并发下单场景中的超卖风险。
- 使用 MyBatis-Plus 完成通用 CRUD、分页查询和条件查询。

## 启动方式

### 后端

1. 创建 MySQL 数据库并导入 `sql` 目录下的脚本。
2. 修改 `springboot/src/main/resources/application.yml` 中的数据库账号和密码。
3. 启动 Spring Boot 服务，默认端口为 `9999`。

### 前端

```bash
cd vue
npm install
npm run serve
```

前端默认访问地址为 `http://localhost:8080`。

## 注意

上传到公开仓库前，请不要提交真实数据库密码、上传文件目录、`node_modules`、`target`、`dist` 等生成文件。
