# Love Prediction

一个基于 Spring Boot 的恋爱/表白成功概率预测网站。用户可以输入双方基本信息、对目标对象的评分、偏好权重和兴趣相似性，系统会结合 Speed Dating 数据集风格的关键特征，通过内置决策树模型输出预测概率，并记录查询关系用于判断“互相喜欢”。

## 功能特性

- 输入双方姓名、年龄、文化背景等基础信息。
- 输入吸引力、真诚度、聪明程度、幽默感、上进心、共同兴趣等评分。
- 输入用户对各项品质的偏好权重。
- 根据评分和权重计算加权综合评分。
- 使用内置决策树模型替代随机数输出，生成稳定的预测概率。
- 使用数据库保存查询记录，支持反向查询时提示“匹配成功”。
- 提供热门查询对象统计接口。
- 支持本地开发和微信云托管部署两套 profile。

## 技术栈

- Java 8
- Spring Boot 2.7.14
- Spring Web
- Spring Data JPA
- MySQL
- Docker
- 微信云托管 / Tencent CloudBase Run

## 项目结构

```text
src/main/java/com/example/love_prediction
├── controller      # REST API 和 Web 入口
├── dao             # JPA Entity 与 Repository
├── dto             # 数据传输对象
├── service         # 业务逻辑与预测逻辑
├── converter       # Entity/DTO 转换
└── util            # 加密、微信消息工具

src/main/resources
├── static/index.html              # 前端页面
├── application.properties         # 通用配置
├── application-local.properties   # 本地开发配置
└── application-cloud.properties   # 云端部署配置
```

## 预测逻辑

系统预测分为两层：

1. 互选匹配判断  
   当用户 A 查询用户 B 时，系统会先检查数据库中是否存在 `B -> A` 的历史记录。如果存在，则认为双方互相查询/喜欢，直接返回匹配成功提示。

2. 决策树概率预测  
   如果没有反向记录，系统会把输入转换为 18 个模型特征，然后使用内置决策树数组进行推理。

主要特征包括：

- `age_gap`：双方年龄差
- `samerace`：文化背景是否相近
- `attractive_o`：吸引力评分
- `sincere_o`：真诚度评分
- `intelligence_o`：聪明程度评分
- `funny_o`：幽默感评分
- `ambition_o`：上进心评分
- `shared_interests_o`：共同兴趣评分
- `interests_correlate`：兴趣相似性
- `like`：整体喜欢程度
- `guess_prob_liked`：用户判断对方喜欢自己的可能性
- `weighted_rating`：按偏好权重计算的综合评分

说明：当前项目内置了基础决策树模型参数，未在运行时读取 `speeddating.csv` 重新训练。课程汇报时建议表述为“参考 Speed Dating 数据集特征设计并内置基础预测模型”。

## 环境变量

项目不会在仓库中保存真实数据库账号密码。运行前需要配置以下环境变量：

```text
DB_URL=jdbc:mysql://localhost:3306/springboot_demo?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
LOVE_ENCRYPTION_KEY=loveconsult-2026
```

`LOVE_ENCRYPTION_KEY` 需要是 16 字节字符串，用于 AES 加密姓名字段。

可以参考 [.env.example](./.env.example)。

## 本地运行

确保本地已经准备好 MySQL 数据库，并设置环境变量。

PowerShell 示例：

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/springboot_demo?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8"
$env:DB_USERNAME="your_mysql_username"
$env:DB_PASSWORD="your_mysql_password"
$env:LOVE_ENCRYPTION_KEY="loveconsult-2026"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

启动后访问：

```text
http://localhost:8080
```

接口测试：

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/popular"
```

## 云端部署

项目包含 Dockerfile，可用于微信云托管部署。

云端默认 profile 为 `cloud`，数据库连接信息建议在云托管环境变量中配置：

```text
DB_URL=jdbc:mysql://your-cloud-db-host:3306/springboot_demo?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8
DB_USERNAME=your_cloud_db_username
DB_PASSWORD=your_cloud_db_password
LOVE_ENCRYPTION_KEY=your_16_byte_key
```

构建方式：

```bash
docker build -t love-prediction .
```

容器端口：

```text
8080
```

## 常用接口

| 方法 | 路径 | 说明 |
|---|---|---|
| `POST` | `/api/love` | 提交双方信息并返回预测结果 |
| `GET` | `/api/popular` | 查询当前最热门的被查询对象 |
| `GET` | `/love_record/{id}` | 根据 ID 查询记录 |
| `POST` | `/love_record` | 新增记录 |
| `DELETE` | `/love_record/{id}` | 删除记录 |

## 费用控制提醒

如果部署在微信云托管，课程展示结束后建议：

- 将实例副本数最小值设置为 `0`。
- 关闭公网访问，避免公网请求唤醒实例。
- 确认 MySQL 已开启自动暂停。
- 若使用轻量应用服务器，关闭自动续费；包月服务器仅关机通常不会停止续费。

展示前再打开公网访问，并将最小实例数临时设置为 `1` 以减少冷启动等待。

## 后续改进方向

- 增加从 `speeddating.csv` 读取、清洗、训练和导出模型的脚本。
- 增加模型评估指标，例如准确率、召回率、AUC。
- 修复历史文件中的中文乱码。
- 增加单元测试和接口测试。
- 使用环境变量或密钥管理服务托管所有敏感配置。
