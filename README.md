# 静舍自习室 · 预约与会员管理平台

![Java](https://img.shields.io/badge/Java-17-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3-42b883)
![Vant](https://img.shields.io/badge/Vant-4-1989fa)
![MySQL](https://img.shields.io/badge/MySQL-8-4479a1)
![Redis](https://img.shields.io/badge/Redis-7-dc382d)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ed)

面向共享自习室的垂直场景预约系统，包含 **商家管理后台**、**用户端 H5** 与 **Spring Boot 后端**，覆盖「选门店 → 选时段 → 选座位 → 下单支付 → 到店核销 → 营业报表」的完整业务闭环。

> 项目定位：Java 后端校招 / 实习作品，重点展示 **并发防超卖、Redis 延时队列、WebSocket 实时推送、报表统计** 等工程能力。

仓库地址：<https://github.com/cfkjy/Platform>

---

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.2.5、MyBatis-Plus 3.5.5 |
| 数据库 | MySQL 8（本地兼容 5.5） |
| 缓存 | Redis（分布式锁、延时队列） |
| 实时通信 | WebSocket |
| 鉴权 | JWT（管理端 / 用户端双密钥） |
| 接口文档 | SpringDoc OpenAPI（Swagger UI） |
| 管理端 | Vue 3、Vite 5、Element Plus、ECharts、Axios |
| 用户端 | Vue 3、Vite 5、Vant 4、Axios |
| 部署 | Docker Compose、Nginx |

---

## 功能概览

### 管理端

- 员工登录（JWT）
- 门店、区域、座位的增删改查
- 批量生成座位、座位图实时查看
- 预约分页查询、扫码核销
- 会员卡发放
- 营业趋势图（营业额柱状 + 预约量折线，双 Y 轴）
- 营业额 / 有效订单 / 完成率 / 客单价汇总

### 用户端 H5

- 微信模拟登录
- 门店列表、按天 / 时段选座
- 座位图三色状态（可约 / 占用 / 停用）
- 下单、微信模拟支付 / 会员次卡支付
- 我的预约、取消预约、出示核销码
- 我的会员卡

---

## 界面预览

### 管理端

<p align="center">
  <img src="docs/images/admin-dashboard.jpg" width="440" alt="工作台" />
  <img src="docs/images/admin-seat-map.jpg" width="440" alt="座位图" />
</p>
<p align="center">
  <img src="docs/images/admin-reservation.jpg" width="880" alt="预约管理" />
</p>

### 用户端 H5

<p align="center">
  <img src="docs/images/h5-booking.jpg" width="300" alt="选座预约" />
  &nbsp;&nbsp;
  <img src="docs/images/h5-orders.jpg" width="300" alt="我的预约" />
</p>

---

## 系统架构

```mermaid
flowchart LR
    H5[用户端 H5<br/>Vue 3 + Vant] --> N[Nginx]
    WEB[管理后台<br/>Vue 3 + Element Plus] --> N
    N -->|/api| B[Spring Boot 3]
    N -->|/ws| B
    B --> M[(MySQL 8)]
    B --> R[(Redis)]
    B -. 座位变更广播 .-> N
```

---

## 核心设计

### 1. 时间片 + 唯一索引防超卖

将营业时间按 30 分钟切分为时间片，预约时批量写入 `reservation_slot`：

```sql
CREATE TABLE reservation_slot (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_id BIGINT   NOT NULL,
    seat_id        BIGINT   NOT NULL,
    biz_date       DATE     NOT NULL,
    slot_index     SMALLINT NOT NULL,
    UNIQUE KEY uk_seat_date_slot (seat_id, biz_date, slot_index)
);
```

- **Redis 锁**只做前置快速失败，减少无效请求；
- **数据库唯一索引**保证最终正确性：并发抢同一座位同一时段时，只有一个事务能够提交成功；
- 捕获 `DuplicateKeyException` 后转为业务异常，事务自动回滚。

### 2. Redis ZSet 延时队列

下单时写入 `reservation:timeout`，score 为支付截止时间戳；定时任务每分钟取到期任务，取消超时未支付订单并释放座位。

相比定时全表扫描，ZSet 只取到期数据，避免无效查询。

### 3. WebSocket 实时座位

- 按门店维度维护 Session，预约创建 / 取消 / 超时释放时广播 `SEAT_CHANGED`；
- 基于 `TransactionSynchronization.afterCommit` **事务提交后推送**，避免客户端刷新读不到最新数据；
- 同一 Session 写入串行化，并在 `afterCommit` 中隔离推送异常，保证推送失败不影响已提交事务；
- 前端防抖重拉座位图，断线 3 秒自动重连。

### 4. 会员次卡并发扣减

使用条件更新代替悲观锁：

```sql
UPDATE member_card
SET remain_count = remain_count - 1
WHERE id = ? AND remain_count > 0 AND status = 1;
```

通过影响行数判断是否扣减成功，避免并发超扣。

### 5. 双端 JWT + ThreadLocal

- 管理端 `/admin/**` 与用户端 `/user/**` 使用不同密钥和拦截器；
- 解析出的用户 ID 存入 `BaseContext`（ThreadLocal），Service 层无需重复取参；
- 请求结束后统一清理，避免线程池复用导致数据串号。

### 6. 公共字段自动填充

基于 MyBatis-Plus `MetaObjectHandler` 自动填充 `create_time / update_time / create_user / update_user`，减少样板代码。

---

## 快速开始

### 环境要求

- JDK 17
- Maven 3.8+
- MySQL 8（本地 5.5 也可）
- Redis 6+
- Node.js 20+
- Docker（可选）

### 1. 初始化数据库

```bash
mysql -uroot -p --default-character-set=utf8mb4 < study-room/sql/init.sql
mysql -uroot -p --default-character-set=utf8mb4 < study-room/sql/demo-data.sql
```

`init.sql` 创建库表与基础数据；`demo-data.sql` 生成近 14 天营业演示数据。

### 2. 启动后端

修改 `study-room/src/main/resources/application-dev.yml` 中的 MySQL / Redis 连接信息，然后：

```bash
cd study-room
mvn spring-boot:run
```

- 接口地址：<http://localhost:8080>
- Swagger UI：<http://localhost:8080/swagger-ui.html>
- 健康检查：<http://localhost:8080/health>

### 3. 启动管理端

```bash
cd study-room-web
npm install
npm run dev
```

访问 <http://localhost:5173>

### 4. 启动用户端 H5

```bash
cd study-room-h5
npm install
npm run dev
```

访问 <http://localhost:5174>

### Docker Compose

```bash
docker compose up -d --build
```

| 服务 | 地址 |
| --- | --- |
| 管理端 | <http://localhost:8081> |
| 用户端 H5 | <http://localhost:8082> |
| 后端 / Swagger | <http://localhost:8080/swagger-ui.html> |
| MySQL | localhost:3307 |
| Redis | localhost:6380 |

> 首次启动会自动执行 `init.sql` 与 `demo-data.sql`；执行 `docker compose down -v` 可重置数据。

---

## 默认账号

| 端 | 账号 |
| --- | --- |
| 管理端 | `admin / 123456` |
| 用户端 H5 | 登录码 `test`（种子用户，自带 10 次会员卡） |

用户端输入其他任意登录码会创建新用户。微信登录与支付均为本地模拟实现。

---

## 接口概览

### 管理端

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/admin/employee/login` | 员工登录 |
| GET | `/admin/store/list` | 门店列表 |
| POST / PUT | `/admin/store` | 新增 / 修改门店 |
| GET | `/admin/area/list` | 区域列表 |
| POST / PUT / DELETE | `/admin/area` | 区域增删改 |
| GET | `/admin/seat/list` | 座位列表 |
| POST | `/admin/seat/batch` | 批量生成座位 |
| PUT | `/admin/seat/status/{status}` | 启用 / 停用座位 |
| GET | `/admin/reservation/page` | 预约分页 |
| POST | `/admin/reservation/verify` | 扫码核销 |
| GET | `/admin/report/trend` | 营业趋势 |
| GET | `/admin/report/summary` | 营业汇总 |

### 用户端

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/user/user/login` | 微信模拟登录 |
| GET | `/user/store/list` | 门店列表 |
| GET | `/user/seat/map` | 座位图（含占用状态） |
| POST | `/user/reservation` | 创建预约 |
| POST | `/user/reservation/{id}/pay` | 支付（微信模拟 / 次卡） |
| POST | `/user/reservation/{id}/cancel` | 取消预约 |
| GET | `/user/reservation/page` | 我的预约 |
| GET | `/user/member-card` | 我的会员卡 |

---

## 测试与压测

### 单元测试

```bash
cd study-room
mvn test
```

覆盖预约创建 / 冲突拒绝 / 取消 / 核销 / 超时任务、座位图状态映射、报表统计等 **10 个用例**。

### 接口压测

```bash
cd study-room
node scripts/stress-test.js
```

本地开发环境（开启 SQL DEBUG、MySQL 5.5）实测结果：

- **并发防超卖**：20 个并发请求抢同一座位时段，成功 1 单，失败 19 单；
- **吞吐**：100 请求 / 20 并发，成功 100，QPS **92.6**；
- **延迟**：平均 203.9 ms，P50 141.3 ms，P95 551.5 ms，最大 937.6 ms。

压测过程中发现并修复了 WebSocket 并发广播导致的 `TEXT_FULL_WRITING` 异常，避免推送失败影响已提交事务。

---

## 目录结构

```text
.
├── study-room/              # Spring Boot 后端
│   ├── sql/                 # 建表与演示数据
│   ├── scripts/             # 压测脚本
│   ├── docker/              # Maven 镜像配置
│   └── src/
├── study-room-web/          # 管理后台 Vue 3
├── study-room-h5/           # 用户端 H5 Vue 3 + Vant
├── docker-compose.yml       # 一键部署
└── README.md
```

---

## 说明

- 微信登录、微信支付为本地模拟实现，未接入真实商户号；
- `demo-data.sql` 仅用于图表与演示，可随时重新生成；
- 本项目仅用于学习交流。
