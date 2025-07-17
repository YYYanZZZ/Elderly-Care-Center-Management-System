<p align="center">
  <img src="https://img.shields.io/badge/Platform-多端通用-blueviolet?style=for-the-badge" />
  <img src="https://img.shields.io/badge/License-MIT-brightgreen?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Spring%20Cloud-3.2.4-ff69b4?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Vue-3.x-42b883?style=for-the-badge&logo=vue.js" />
  <img src="https://img.shields.io/badge/uni--app-支持重要小程序-orange?style=for-the-badge" />
</p>

<h1 align="center">颐养中心智慧管理平台</h1>
<p align="center">
  <b>🚀 专业 · 高效 · 多端 · 微服务 · 云原生</b>
</p>

---

<div align="center">
  <img src="https://img.shields.io/badge/Java-17-red?style=flat-square&logo=java" />
  <img src="https://img.shields.io/badge/MySQL-8.0-blue?style=flat-square&logo=mysql" />
  <img src="https://img.shields.io/badge/Redis-缓存-ff0000?style=flat-square&logo=redis" />
  <img src="https://img.shields.io/badge/Nacos-注册中心-00c2aa?style=flat-square&logo=alibaba-cloud" />
</div>

---

## ✨ 项目亮点

- 🌈 **多端融合**：支持 Web、App、微信/支付宝/百度/头条小程序，一套代码多端运行
- 🏗️ **微服务架构**：Spring Cloud Alibaba + Nacos + Gateway，弹性扩展，云原生友好
- 🛡️ **高安全性**：JWT 认证、权限分层、数据加密
- 📊 **数据可视化**：ECharts、Three.js，丰富的可视化大屏
- ⚡ **极速开发**：Vite + Vue3 + TypeScript，开发体验极致流畅
- 🧩 **模块化设计**：前后端分离，业务解耦，易于维护和二次开发

---

## 🏗️ 系统架构

```mermaid
flowchart TD
    A[前端 front<br/>Vue3 + Vite + TS] --API/HTTP--> C[后端 back/demo2<br/>Spring Boot 微服务]
    B[移动端/小程序 uniapp<br/>uni-app + uView] --API/HTTP--> C
    C --数据库连接--> D[(MySQL)]
    C --Redis缓存--> E[(Redis)]
    C --注册/配置中心--> F[Nacos]
    C --API网关--> G[Gateway]
    subgraph "后端微服务集群"
      C
      G
    end
```

---

## 🛠️ 技术栈

| 层级         | 技术选型                                                                 |
| ------------ | ------------------------------------------------------------------------ |
| 前端 Web     | ![Vue3](https://img.shields.io/badge/Vue3-3.x-42b883?logo=vue.js) Vite, TypeScript, Element Plus, Pinia, ECharts, Three.js |
| 移动/小程序  | ![uni-app](https://img.shields.io/badge/uni--app-多端支持-orange) uView UI, uni-ui, dayjs |
| 后端         | ![Spring Boot](https://img.shields.io/badge/SpringBoot-3.2.4-6db33f?logo=spring) Spring Cloud Alibaba, Nacos, OpenFeign, MyBatis-Plus, Redis, JWT, Knife4j, Gateway |
| 数据库       | ![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?logo=mysql)         |
| 注册/配置中心| ![Nacos](https://img.shields.io/badge/Nacos-2.x-00c2aa?logo=alibaba-cloud) |
| 缓存         | ![Redis](https://img.shields.io/badge/Redis-缓存-ff0000?logo=redis)      |

---

## 📁 目录结构

```text
/uniapp      # 多端移动应用（App/小程序/H5）
/front       # Web 前端（Vue3 + Vite）
/back        # 后端微服务（Spring Boot + Cloud）
  └─ demo2   # 微服务主工程
      ├─ Service   # 业务微服务模块
      ├─ Model     # 实体/数据层模块
      ├─ Gateway   # API 网关模块
  └─ SQL      # 数据库脚本
```

---

## 🚀 快速启动

<details>
<summary>数据库初始化</summary>

1. 安装 MySQL，导入 `back/SQL/abs.sql` 等脚本。
2. 配置数据库连接信息于后端服务配置文件。
</details>

<details>
<summary>启动后端服务</summary>

```bash
cd back/demo2
# 依次启动各微服务模块（需先启动 Nacos、Redis）
mvn clean install
cd Service/UserService && mvn spring-boot:run
# ... 其他 Service 同理
cd ../Gateway && mvn spring-boot:run
```
</details>

<details>
<summary>启动前端 Web</summary>

```bash
cd front
npm install
npm run dev
```
</details>

<details>
<summary>启动移动端/小程序</summary>

```bash
cd uniapp
# 使用 HBuilderX 或 cli 工具运行/打包
```
</details>

---

## 🗄️ 数据库说明

- 所有 SQL 脚本位于 `back/SQL/` 目录。
- 支持 MySQL 8.0+，请根据实际环境调整配置。

---

## 📸 项目演示



---

## 🤝 贡献指南

1. Fork 本仓库，创建新分支进行开发。
2. 提交 PR 前请确保代码规范、测试通过。
3. 欢迎 issue、建议与贡献！

---



