# 周边寄售管理系统

本目录是 Maven Web 项目，按实训文档流程实现“周边寄售管理系统”的基础版本。

当前已完成一条可演示业务闭环：

会员自助发布寄售商品 -> 首页浏览商品 -> 模拟付款下单 -> 后台核销到店取货 -> 管理员确认结算并更新卖家余额。

线下场景也已接入：到店顾客拿实物到收银台 -> 店员在线下收银中确认商品 -> 系统生成线下订单、核销出库并生成待结算记录。

## 运行环境

- JDK 8
- Maven 3.6+
- Tomcat 9.x
- MySQL 8.x
- Chrome / Edge

## 数据库初始化

1. 启动 MySQL。
2. 执行 `db/zhoubian.sql`。
3. 复制 `src/main/resources/db.properties.example` 为 `db.properties`，按本机 MySQL 账号修改。

> `db.properties` 含数据库密码，已加入 `.gitignore` 不纳入版本控制；请基于 `db.properties.example` 自行创建。

默认配置：

```properties
jdbc.url=jdbc:mysql://localhost:3306/zhoubian_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=1234
```

初始账号：

- 管理员：`admin / admin123`
- 会员：`user1 / 123456`
- 线下散客：`offline_guest`（仅用于记录线下成交，无需登录）

## 图片上传与 OCR 配置

- **图片上传**：入库 / 认领的实物照片、出库核销的价签照片均为真实文件上传（Servlet 3.0 `Part`）。文件保存在 `upload.dir`（缺省 `用户主目录/zhoubian-uploads`），通过 `/image/相对路径` 访问；可在 `db.properties` 的 `upload.dir` 指定目录。
- **出库 OCR**：出库时上传价签照片，后台调用智谱 AI（GLM）视觉模型识别价签文本。在 `db.properties` 配置：

  ```properties
  ocr.glm.api-key=你的智谱APIKey
  ocr.glm.model=        # 留空默认 glm-4v-flash（免费），可改 glm-4v-plus 等
  ```

  免费申请：<https://open.bigmodel.cn/> → API Keys（视觉模型 glm-4v-flash 免费）。**留空则自动跳过 OCR，改由店员手工录入价签文本**，不影响出库流程。

## 打包部署

```bash
mvn clean package
```

将 `target/zhoubian.war` 部署到 Tomcat 9 的 `webapps` 目录，启动 Tomcat 后访问：

```text
http://localhost:8080/zhoubian/
```

## 已完成模块

- 数据库建库建表脚本：`db/zhoubian.sql`
- 数据库连接配置：`src/main/resources/db.properties`
- 登录 / 注册 / 退出
- UTF-8 编码过滤器
- 登录权限过滤器与管理员权限过滤
- 分类、商品、订单、结算实体与 DAO / Service 主干
- 首页商品列表：`/home`
- 商品详情：`/goods/detail?id=商品ID`
- 管理员后台首页：`/admin/dashboard`
- 分类管理：`/admin/categories`
- 线下收银与出库核销：`/admin/orders`
- 结算管理：`/admin/settlements`
- 会员自助发布寄售：`/member/publish`
- 我的寄售品：`/member/goods`
- 模拟下单：`/order/create`
- 我的订单：`/member/orders`
- 真实图片上传与图片服务：`/image/*`（入库、认领、出库照片，存盘 + 防目录穿越）
- 出库价签 OCR 识别（智谱 GLM-4V 视觉模型；未配置密钥时回退人工录入）
- JSP 输出统一 HTML 转义，防 XSS
- 登录密码 BCrypt 加密存储（注册即哈希，登录用哈希校验）
- HikariCP 数据库连接池（连接复用，应用停止时释放）
- 前台、登录页、注册页、商品详情页、会员端和后台端基础页面

## 后续可接入模块

- 退回登记
- 管理员粗分入库
- 会员待认领与入库认领
- 数据统计报表
- 认领归属校验（按价签姓名匹配或管理员审核）
