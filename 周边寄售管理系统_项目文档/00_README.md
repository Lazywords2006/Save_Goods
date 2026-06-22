# 周边寄售管理系统 · 项目文档

本目录是周边寄售管理系统的交付文档。文档已在 2026-06-22 按当前 `zhoubian-consignment` 代码重新整理，重点修正了“已实现功能”和“后续规划功能”的边界，并补充了从真实运行页面自动生成的截图。

## 项目概况

| 项目 | 内容 |
|------|------|
| 系统名称 | 周边寄售管理系统 |
| 项目路径 | `zhoubian-consignment` |
| 技术栈 | JSP + Servlet + JDBC + MySQL，Maven 构建，Tomcat 部署 |
| 当前完成范围 | 会员发布寄售、首页浏览、商品详情、线上下单、后台线下收银、订单出库、分类管理、结算管理、图片上传、OCR 失败人工兜底 |
| 后续规划 | 粗分入库、入库认领、退回登记、统计报表、密码加密、认领校验加强 |

## 文档目录

```text
周边寄售管理系统_项目文档/
├── 00_README.md
├── 01_需求分析/
│   └── 周边寄售管理系统_需求分析.docx
├── 02_设计文档/
│   ├── 01_概要设计/
│   │   └── 周边寄售管理系统_概要设计.docx
│   ├── 02_数据库设计/
│   │   └── 周边寄售管理系统_数据库设计说明书.docx
│   └── 03_详细设计/
│       └── 周边寄售管理系统_详细设计说明书.docx
├── 03_项目计划/
│   └── 周边寄售管理系统_项目计划.docx
├── 05_安装部署/
│   └── 周边寄售管理系统_安装部署说明手册.docx
├── 06_会议纪要/
│   ├── 周边寄售管理系统_会议记录_20260615.docx
│   ├── 周边寄售管理系统_会议记录_20260616.docx
│   └── 周边寄售管理系统_会议记录_20260620.docx
├── 08_项目截图/
│   ├── 周边寄售管理系统_项目截图说明.docx
│   ├── 00_screenshot_contact_sheet.png
│   ├── 01_login.png
│   ├── 02_home.png
│   ├── 03_goods_detail.png
│   ├── 04_member_publish.png
│   ├── 05_member_goods.png
│   ├── 06_member_orders.png
│   ├── 07_admin_dashboard.png
│   ├── 08_admin_categories.png
│   ├── 09_admin_orders.png
│   └── 10_admin_settlements.png
└── 10_工作日志/
    ├── 周边寄售管理系统_工作周报_20260616.docx
    └── 周边寄售管理系统_工作周报_20260620.docx
```

## 与代码的对应关系

| 文档内容 | 代码来源 |
|----------|----------|
| 数据库表结构 | `zhoubian-consignment/db/zhoubian.sql` |
| 页面入口 | `src/main/java/com/zhoubian/servlet/*.java` |
| 业务处理 | `src/main/java/com/zhoubian/service/*.java` |
| 数据访问 | `src/main/java/com/zhoubian/dao/*.java` |
| 页面展示 | `src/main/webapp/**/*.jsp` 和 `src/main/webapp/css/app.css` |
| 配置与部署 | `pom.xml`、`WEB-INF/web.xml`、`src/main/resources/db.properties.example` |

## 截图说明

截图已从本机实际运行页面自动生成，保存于 `08_项目截图/`。其中 `00_screenshot_contact_sheet.png` 是总览图，便于快速检查全部页面是否正常。

## 验证记录

- 已执行 `mvn -q -DskipTests package`，打包通过。
- 已连接本机 MySQL，确认 `zhoubian_db` 可访问。
- 已启动项目页面并通过浏览器自动化生成 10 张页面截图。
- 已打开截图总览图检查，页面不是空白，也没有跳到错误页面。
