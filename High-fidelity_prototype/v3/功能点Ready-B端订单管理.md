# 功能点 Ready 文档：B端-订单管理

> **PRD 来源**：`02-产品PRD.md` § 5.9「B端-订单管理」  
> **原型来源**：`High-fidelity_prototype/v3/admin-v3.html`  
> **文档版本**：v2.0（精细化修订版）  
> **修订日期**：2026-07-17  
> **修订说明**：增加状态机精确流转图、乐观锁并发控制、previousStatus 回退机制、前端组件 props/emits 精确规范、API 响应字段完整映射

---

## 1. 功能标题 / 功能说明

### 1.1 功能标题

**B端-订单管理**（Admin Order Management）

### 1.2 功能说明

商家管理员（陈姐及兼职）在后台管理系统中对所有订单执行**状态筛选查看、订单详情查阅、自提核销、标记发货、退款审核**操作。这是订单履约的**核心操作入口**——管理员在此完成从"用户下单"到"货款两清"的完整闭环。日均处理量预估 50-200 单，需确保状态流转清晰、防重复操作、操作可追溯。

### 1.3 与已有功能的关系

| 依赖方 | 说明 |
|--------|------|
| 依赖「C端-下单支付」（PRD §5.4） | 订单数据来源于 C 端用户的购买行为，B 端仅做审核与履约 |
| 依赖「C端-我的订单」（PRD §5.5） | 发货/核销/退款操作后，C 端订单状态需同步更新 |
| 依赖「B端-登录」（PRD §5.10） | 管理后台需要先登录才能进入，核销操作需记录操作人身份 |
| 关联「B端-商品管理」（PRD §5.7） | 订单列表展示商品信息（名称、图片、价格），数据来源于商品管理模块 |
| 被「B端-核销员」（二期）依赖 | 二期引入自提门店核销员角色后，核销权限需按门店维度隔离 |

---

## 2. 功能归属

| 维度 | 结论 |
|------|------|
| **前台/后台** | **纯后台功能（B端管理后台）** |
| **前端子应用** | `frontend/admin/`（独立管理端 SPA，端口 5174） |
| **后端包** | 需新建 Admin 订单 Controller/Service，复用已有 OrderService 能力 |

---

## 3. 功能流程与页面路由

### 3.1 整体路由规划

```
/admin/products       → 商品管理列表页（默认首页，已实现）
/admin/categories     → 分类管理（已实现）
/admin/orders         → 订单管理列表页（本期新建）
/admin/order/:id      → 订单详情与操作页（本期新建）
/admin/account        → 修改密码（§5.10）
```

> **注意**：本 Ready 文档仅涵盖订单管理部分，商品管理、分类管理由对应功能点各自覆盖。

### 3.2 订单管理的五个核心流程

#### 流程 A：订单列表查看与筛选（最频繁操作）

```
管理后台 → 侧边栏点击「📋 订单管理」
  → GET /admin/order/list 拉取订单数据（含分页、状态筛选、关键词搜索）
  → 顶部筛选栏：订单号输入框 + 收货人输入框 + 「搜索」按钮
  → 筛选栏下方状态 Tab：全部 | 待付款 | 待发货 | 待核销 | 已删除
  → 主体：纵向订单卡片列表（非表格），每张卡片展示关键信息
  → 点击卡片「查看」链接 → 跳转订单详情页
```

#### 流程 B：订单详情查看

```
列表页点击「查看」→ GET /admin/order/detail?orderId=xxx
  → 页面顶部：订单编号大标题 + 彩色状态标签
  → 信息条（两列布局）：下单时间 / 付款时间 / 购买用户 / 订单状态 / 支付方式 / 配送方式
  → 商品明细表：商品名称 / 单价 / 数量 / 小计
  → 收货信息卡：收货人姓名 / 手机号 / 配送地址（或取货门店）
  → 费用信息卡片组：商品总额 / 配送费 / 已付款 / 优惠券
  → 右下角"应付款金额"汇总
  → 底部操作区（按状态动态展示不同按钮组合）
```

#### 流程 C：自提核销

```
订单详情页 → 订单状态为"待核销"时显示「核销」按钮
  → 点击「核销」→ 二次确认弹窗："确认核销该订单？核销后订单将变为已完成"
  → 确定 → POST /admin/order/verify?orderId=xxx
  → 后端校验：status 必须为 paid 且 delivery_type 为 pickup
  → 成功后订单状态变为 completed，记录核销操作人与核销时间
  → 页面刷新展示最新状态，toast"核销成功"
  → 状态不是"待核销"时，「核销」按钮隐藏或置灰
```

#### 流程 D：标记发货

```
订单详情页 → 订单状态为"待发货"时显示「标记发货」按钮
  → 点击「标记发货」→ 弹窗填写物流信息：物流公司（下拉）+ 物流单号（文本输入）
  → 确认 → PUT /admin/order/ship?orderId=xxx
  → 后端校验：status 必须为 paid 且 delivery_type 为 delivery
  → 订单状态变为 shipped，记录物流信息
  → C 端"我的订单"同步展示"查看物流/确认收货"
  → toast"发货成功"
```

#### 流程 E：退款审核

```
订单详情页 → 订单状态为"退款中"时显示「同意退款」和「驳回退款」按钮

  同意退款路径：
  → 点击「同意退款」→ 二次确认弹窗："同意退款将原路退回，确认操作？"
  → 确定 → POST /admin/order/refund/approve?orderId=xxx
  → 后端：status 变为 refunded，退款金额原路退回
  → toast"退款成功"

  驳回退款路径：
  → 点击「驳回退款」→ 弹窗：必填驳回原因（文本域）
  → 原因不能为空 → 确认
  → POST /admin/order/refund/reject?orderId=xxx&reason=xxx
  → 后端：订单状态回退至发起退款前的原状态
  → C 端用户可见驳回原因
  → toast"已驳回退款"
```

#### 流程 F：订单软删除

```
订单详情页 → 「删除订单」按钮（对所有已完成/已取消/已退款订单显示）
  → 点击 → 二次确认："确认删除该订单？删除后可在「已删除」Tab 中查看"
  → 确定 → PUT /admin/order/delete?orderId=xxx
  → 后端：设置 deleted=1，订单从正常列表中移除但不出现在 Tab 过滤中
  → 返回列表页，toast"已删除"
```

---

## 4. 页面、交互、状态、异常提示

### 4.1 订单列表页布局

```
┌─────────────────────────────────────────────────────┐
│ 左侧导航 (210px)              │ 右侧内容区             │
│                                │                       │
│ 🍃 邻鲜优选                    │ 面包屑：📋 | 订单管理    │
│ 后台管理 V3.0                  │                       │
│                                │ [订单号输入框] [收货人输入框] [🔍 搜索] │
│ 📦 商品管理                    │                       │
│ 📂 分类管理                    │ ┌─ 状态Tab ──────────┐ │
│ 📋 订单管理 ← active          │ │全部│待付款│待发货│待核销│已删除│ │
│ 🔐 修改密码                    │ └────────────────────┘ │
│                                │                       │
│ [陈] 陈姐 · 管理员  退出        │ ┌─ 订单卡片1 ────────┐ │
│                                │ │ [图] 商品名        │ │
│                                │ │ ¥原价 ×数量 实付金额  │ │
│                                │ │     [待核销]  [查看] │ │
│                                │ │ 订单号/时间/收货人...  │ │
│                                │ └────────────────────┘ │
│                                │ ┌─ 订单卡片2 ────────┐ │
│                                │ │ ...                │ │
│                                │ └────────────────────┘ │
│                                │ ── 分页器 ──────────── │
└─────────────────────────────────────┘
```

### 4.2 订单卡片内容定义

| 区域 | 数据源 | 说明 |
|------|--------|------|
| **缩略图** | `productImage` | 38×38 px 圆角缩略图，加载失败显示商品名首字 |
| **商品名称** | `productName` | 单行截断省略 |
| **原价** | `amount / quantity` | 灰色小字展示，格式 `¥29.90` |
| **购买数量** | `quantity` | `×2` 格式 |
| **实付金额** | `amount` | 红色加粗，格式 `¥59.80` |
| **状态标签** | `status` + `deliveryType` | 彩色 tag（详见 4.4 状态表现） |
| **"查看"链接** | - | 蓝色文字链接，跳转详情页 |
| **订单号** | `orderNo` | 灰色小字（下半部第一行） |
| **下单时间** | `createTime` | 灰色小字，格式 `2026-07-17 14:30` |
| **收货人** | `receiverName` | 灰色小字 |
| **手机号** | `receiverPhone` | 灰色小字，脱敏展示 `138****0000` |
| **取货门店** | `pickupStore` | 仅自提订单显示 |

### 4.3 订单详情页布局

```
┌──────────────────────────────────────────────────────────┐
│ 左侧导航 (210px)                    │ 右侧内容区           │
│                                      │                     │
│ ... (不变)                           │ ← 返回订单列表      │
│                                      │                     │
│                                      │ 订单号：LX20260717140001  [待核销] │
│                                      │                     │
│                                      │ ┌─ 订单信息 ──────┐ │
│                                      │ │ 下单时间：...    │支付方式：微信│ │
│                                      │ │ 付款时间：...    │配送方式：自提│ │
│                                      │ │ 购买用户：138... │订单状态：待核销││
│                                      │ └────────────────┘ │
│                                      │                     │
│                                      │ ┌─ 商品明细表格 ──┐│
│                                      │ │ 名称│单价│数量│小计││
│                                      │ │ 苹果│29.9│ 2 │59.8││
│                                      │ └────────────────┘ │
│                                      │                     │
│                                      │ ┌─ 收货信息 ──────┐│
│                                      │ │ 收货人：张三      ││
│                                      │ │ 手机号：138****0000││
│                                      │ │ 取货门店：邻鲜便利店(XX店)││
│                                      │ └────────────────┘ │
│                                      │                     │
│                                      │ ┌费用┐┌配送┐┌实付┐┌优惠│
│                                      │ │59.8││0.00││59.8││0.00││
│                                      │ └────┘└────┘└────┘└────┘│
│                                      │          应付款：¥59.80  │
│                                      │                          │
│                                      │ [核销]  [删除订单]        │
└──────────────────────────────────────────┘
```

### 4.4 各状态表现

| 状态 | 识别条件 | 标签颜色 | 详情页底部按钮 |
|------|----------|----------|---------------|
| **待付款** | `status=pending` | 黄色/橙色 | 无操作按钮（等待用户支付） |
| **待发货** | `status=paid` + `deliveryType=delivery` | 蓝色 | `[标记发货]` `[删除订单]` |
| **待核销** | `status=paid` + `deliveryType=pickup` | 橙色 | `[核销]` `[删除订单]` |
| **待收货** | `status=shipped` | 绿色 | `[查看物流]` `[删除订单]` |
| **已完成** | `status=completed` | 灰色 | `[删除订单]` |
| **已取消** | `status=cancelled` | 红色 | `[删除订单]` |
| **退款中** | `status=refunding` | 红色闪烁 | `[同意退款]` `[驳回退款]` |
| **已退款** | `status=refunded` | 灰色深色 | `[删除订单]` |

### 4.5 筛选与搜索行为

| 场景 | 行为 |
|------|------|
| **默认加载** | Tab 选中"全部"，分页第1页，每页20条 |
| **切换 Tab** | 重新请求第1页，保留搜索框值 |
| **输入订单号搜索** | 模糊匹配 order_no（LIKE %keyword%） |
| **输入收货人搜索** | 模糊匹配 receiver_name（LIKE %keyword%） |
| **组合搜索** | 订单号+收货人+状态Tab 三者 AND 条件 |
| **列表为空** | 展示"暂无订单"空状态图 |
| **搜索无结果** | 展示"未找到匹配的订单，请调整筛选条件" |

### 4.6 异常提示

| 异常场景 | 提示文案 | 处理方式 |
|----------|----------|----------|
| 核销时状态已变更 | "当前订单状态不支持核销" | 刷新页面，更新按钮状态 |
| 发货时物流单号为空 | "请输入物流单号" | 阻止提交，标红输入框 |
| 驳回退款时原因为空 | "请填写驳回原因" | 阻止提交，标红输入框 |
| 重复核销（并发） | "该订单已被核销，请勿重复操作" | toast 提示，刷新页面 |
| 网络异常 | "网络异常，请稍后重试" | toast，不跳转页面 |
| 服务器 500 | "服务器错误，请稍后重试" | toast |
| 订单不存在 | "订单不存在或已被删除" | 返回列表页 |
| 重复提交（连点） | 按钮 loading + 禁用 | 防止重复操作 |

---

## 5. 概念、数据变化、接口草案、前后端协作边界

### 5.1 核心概念

| 概念 | 说明 |
|------|------|
| **订单状态** | 订单生命周期标识。B 端关注的状态：`pending`(待付款) → `paid`(已支付，对应 待发货/待核销 两种子场景) → `shipped`(待收货) → `completed`(已完成)；异常分支：`cancelled`(已取消)、`refunding`(退款中)、`refunded`(已退款) |
| **配送方式** | `delivery`(配送) 决定了 待发货→待收货 流程；`pickup`(自提) 决定了 待核销→已完成 流程 |
| **软删除** | B 端删除订单不是物理删除，而是设置 `deleted=1`，被删除订单在"已删除"Tab 可见 |
| **核销** | 仅自提订单特有操作。管理员确认用户已到店取货，点击核销后订单完成 |
| **标记发货** | 仅配送订单特有操作。管理员录入物流单号后，订单进入待收货状态 |
| **退款审核** | 用户在 C 端发起退款申请 → 订单进入 `refunding` 状态 → 管理员审核（同意/驳回） |
| **操作日志** | 核销、发货、退款审核等关键操作需记录操作人、操作时间、操作类型。本期可用 `t_order` 新增字段方式记录，二期可独立 `t_operation_log` 表 |
| **previousStatus** | 退款发起时将当前状态存入 `previous_status` 字段，驳回退款时从此字段恢复。杜绝"推断原状态"的不确定性 |
| **乐观锁版本号** | 使用 `update_time` 作为乐观锁条件，防止并发操作（如两人同时核销同一订单）导致数据错乱 |

### 5.1a 订单状态机（精确流转图）

```
                           ┌──────────────────────────────────────┐
                           │          C端发起退款申请              │
                           │   status→refunding                   │
                           │   previousStatus←当前status          │
                           └──────────┬───────────────────────────┘
                                      │
                    ┌─────────────────┼─────────────────┐
                    ▼                 │                  ▼
             ┌──────────┐            │           ┌──────────┐
             │同意退款   │            │           │驳回退款   │
             │→refunded │            │           │→previous │
             └──────────┘            │           │ Status   │
                                     │           └──────────┘
                                     │
  ┌──────────┐   支付成功    ┌───────┴──────┐                      ┌──────────┐
  │ pending  │──────────────▶│    paid      │                      │cancelled │
  │ (待付款)  │              │  (已支付)     │                      │ (已取消)  │
  └────┬─────┘              └──┬────────┬──┘                      └──────────┘
       │       超时/取消       │        │
       └──────────────────────┼────────┼──────────────────────────────┐
                              │        │                              │
                    delivery  │        │ pickup                       │
                              ▼        ▼                              │
                      ┌──────────┐ ┌──────────┐                       │
                      │ 标记发货  │ │  核销    │                       │
                      │→shipped  │ │→completed│                      │
                      └────┬─────┘ └──────────┘                       │
                           │                                          │
                     C端确认收货                                       │
                           ▼                                          │
                      ┌──────────┐                                    │
                      │completed │◄───────────────────────────────────┘
                      │ (已完成)  │    B端删除（软删除 deleted=1）
                      └──────────┘
                           ▲
      ┌────────────────────┘
      │ (refunded→completed归入终结态)
```

> **说明**：仅 `completed` / `cancelled` / `refunded` 三种"终结态"订单允许软删除。`pending` / `paid` / `shipped` / `refunding` 四种"进行态"订单不允许删除。

### 5.1b 并发控制策略

| 场景 | 策略 | 实现方式 |
|------|------|----------|
| 两人同时核销 | 乐观锁 `WHERE update_time = #{oldUpdateTime}` | Service 层 UPDATE 后判断 affected rows==0 则抛异常 |
| 核销时用户发起退款 | 状态机互斥：核销要求 `status=paid`，退款发起后 status 已变为 `refunding`，核销自动失败 |
| 退款审核时订单已变更 | 审核前重新 `SELECT` 订单，确认 `status==refunding` |
| 前端连点防重 | 按钮点击后立即 `disabled + loading`，直至后端响应 |

### 5.2 数据变化（数据库变更）

#### 5.2.1 t_order 表新增列（迁移脚本 V7）

```sql
-- ============================================
-- 迁移脚本：init_v7.sql
-- 说明：B端订单管理所需新增字段
-- ============================================

ALTER TABLE t_order
  -- 收货人信息（C端下单时写入）
  ADD COLUMN receiver_name    VARCHAR(32)   NOT NULL DEFAULT ''    COMMENT '收货人姓名' AFTER user_id,
  ADD COLUMN receiver_phone   VARCHAR(32)   NOT NULL DEFAULT ''    COMMENT '收货人手机号' AFTER receiver_name,
  ADD COLUMN address          VARCHAR(255)  NOT NULL DEFAULT ''    COMMENT '收货地址' AFTER receiver_phone,
  ADD COLUMN pickup_store     VARCHAR(128)  NOT NULL DEFAULT ''    COMMENT '取货门店（自提场景）' AFTER address,

  -- 发货信息（B端标记发货时写入）
  ADD COLUMN logistics_no        VARCHAR(64)   NOT NULL DEFAULT '' COMMENT '物流单号' AFTER delivery_type,
  ADD COLUMN logistics_company   VARCHAR(64)   NOT NULL DEFAULT '' COMMENT '物流公司' AFTER logistics_no,
  ADD COLUMN ship_time           DATETIME      DEFAULT NULL        COMMENT '发货时间' AFTER logistics_company,

  -- 核销信息（B端核销时写入）
  ADD COLUMN verifier_id         BIGINT        DEFAULT NULL        COMMENT '核销人ID' AFTER ship_time,
  ADD COLUMN verify_time         DATETIME      DEFAULT NULL        COMMENT '核销时间' AFTER verifier_id,

  -- 退款信息（C端发起退款 + B端审核时写入）
  ADD COLUMN refund_reason         VARCHAR(255)  NOT NULL DEFAULT '' COMMENT '退款原因（用户填写）' AFTER verify_time,
  ADD COLUMN refund_reject_reason  VARCHAR(255)  NOT NULL DEFAULT '' COMMENT '驳回退款原因（管理员填写）' AFTER refund_reason,
  ADD COLUMN refund_time           DATETIME      DEFAULT NULL        COMMENT '退款处理时间' AFTER refund_reject_reason,
  ADD COLUMN refund_operator_id    BIGINT        DEFAULT NULL        COMMENT '退款审核人ID' AFTER refund_time,

  -- 退款前状态（驳回退款时恢复到该状态）
  ADD COLUMN previous_status       VARCHAR(20)   NOT NULL DEFAULT '' COMMENT '退款前状态（驳回时恢复）' AFTER refund_operator_id,

  -- 软删除标记
  ADD COLUMN deleted               TINYINT       NOT NULL DEFAULT 0  COMMENT '软删除标记：0正常 1已删除' AFTER previous_status,

  -- 新增索引
  ADD INDEX idx_deleted_status (deleted, status),
  ADD INDEX idx_receiver_name (receiver_name);
```

#### 5.2.2 t_order 表最终完整 Schema（合并后）

| 字段 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `id` | BIGINT PK AUTO_INCREMENT | - | 主键 |
| `order_no` | VARCHAR(32) UNIQUE | - | 订单号（LX开头） |
| `user_id` | BIGINT | - | 下单用户ID |
| `receiver_name` | VARCHAR(32) | '' | **新增**：收货人姓名 |
| `receiver_phone` | VARCHAR(32) | '' | **新增**：收货人手机号 |
| `address` | VARCHAR(255) | '' | **新增**：收货地址（配送场景） |
| `pickup_store` | VARCHAR(128) | '' | **新增**：取货门店（自提场景） |
| `product_id` | BIGINT | - | 商品ID |
| `product_name` | VARCHAR(128) | - | 商品名称（快照） |
| `product_image` | VARCHAR(255) | - | 商品主图（快照） |
| `quantity` | INT | - | 购买数量 |
| `amount` | DECIMAL(12,2) | - | 订单金额 |
| `pay_method` | VARCHAR(20) | '' | 支付方式：balance/wechat |
| `status` | VARCHAR(20) | - | 状态（含 refunding, refunded） |
| `previous_status` | VARCHAR(20) | '' | **新增**：退款前状态（驳回恢复用） |
| `deleted` | TINYINT | 0 | **新增**：软删除标记 0正常 1已删除 |
| `delivery_type` | VARCHAR(16) | - | 配送方式：delivery/pickup |
| `logistics_no` | VARCHAR(64) | '' | **新增**：物流单号 |
| `logistics_company` | VARCHAR(64) | '' | **新增**：物流公司 |
| `ship_time` | DATETIME | NULL | **新增**：发货时间 |
| `verifier_id` | BIGINT | NULL | **新增**：核销人ID |
| `verify_time` | DATETIME | NULL | **新增**：核销时间 |
| `refund_reason` | VARCHAR(255) | '' | **新增**：退款原因（用户填写） |
| `refund_reject_reason` | VARCHAR(255) | '' | **新增**：驳回原因（管理员填写） |
| `refund_time` | DATETIME | NULL | **新增**：退款处理时间 |
| `refund_operator_id` | BIGINT | NULL | **新增**：退款审核人ID |
| `expire_time` | DATETIME | - | 支付截止时间 |
| `pay_time` | DATETIME | NULL | 支付时间 |
| `cancel_time` | DATETIME | NULL | 取消时间 |
| `create_time` | DATETIME | NOW | 创建时间 |
| `update_time` | DATETIME | NOW ON UPDATE | 更新时间 |

#### 5.2.3 OrderEntity 新增字段

```java
// 收货人信息
private String receiverName;
private String receiverPhone;
private String address;
private String pickupStore;

// 发货信息
private String logisticsNo;
private String logisticsCompany;
private LocalDateTime shipTime;

// 核销信息
private Long verifierId;
private LocalDateTime verifyTime;

// 退款信息
private String refundReason;
private String refundRejectReason;
private LocalDateTime refundTime;
private Long refundOperatorId;

// 退款前状态（驳回退款时恢复）
private String previousStatus;

// 软删除
private Integer deleted;
```

#### 5.2.4 AdminOrderVO 完整字段映射（前后端契约）

```java
// AdminOrderVO.java — B端专用视图，一次查询返回所有字段，避免N+1
@Data @Builder
public class AdminOrderVO {
    private Long id;
    private String orderNo;
    // 用户信息（LEFT JOIN t_user 获取）
    private Long userId;
    private String userName;        // t_user.nickname，用于"购买用户"展示
    // 收货人信息
    private String receiverName;
    private String receiverPhone;    // 后端脱敏：138****0000
    private String address;
    private String pickupStore;
    // 商品信息（快照）
    private Long productId;
    private String productName;
    private String productImage;
    private Integer quantity;
    private BigDecimal amount;
    // 支付信息
    private String payMethod;        // balance / wechat
    private String status;
    private String previousStatus;
    private Integer deleted;
    private String deliveryType;     // delivery / pickup
    // 物流信息
    private String logisticsNo;
    private String logisticsCompany;
    private LocalDateTime shipTime;
    // 核销信息
    private Long verifierId;
    private String verifierName;     // LEFT JOIN t_user 获取核销人昵称
    private LocalDateTime verifyTime;
    // 退款信息
    private String refundReason;
    private String refundRejectReason;
    private LocalDateTime refundTime;
    private Long refundOperatorId;
    private String refundOperatorName; // LEFT JOIN t_user 获取审核人昵称
    // 时间信息
    private LocalDateTime expireTime;
    private LocalDateTime payTime;
    private LocalDateTime cancelTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
```

> **注意**：`userName`、`verifierName`、`refundOperatorName` 需通过 LEFT JOIN `t_user` 获取。列表查询只 JOIN 一次 `t_user u ON o.user_id = u.id`；详情查询需额外 JOIN 核销人和审核人。

#### 5.2.5 OrderStatus 新增常量

```java
public static final String REFUNDING = "refunding";  // 退款中（新增）
public static final String REFUNDED  = "refunded";   // 已退款（新增）
```

完整状态常量表（含已有 + 新增）：

| 常量 | 值 | 生命周期定位 | 来源 |
|------|-----|-------------|------|
| `PENDING` | `pending` | 待付款 | 已有 |
| `PAID` | `paid` | 已支付（待发货/待核销） | 已有 |
| `SHIPPED` | `shipped` | 已发货/待收货 | 已有 |
| `COMPLETED` | `completed` | 已完成 | 已有 |
| `CANCELLED` | `cancelled` | 已取消 | 已有 |
| `REFUNDING` | `refunding` | 退款中 | **新增** |
| `REFUNDED` | `refunded` | 已退款 | **新增** |

---

### 5.3 接口草案

> 基础路径：`/api/admin/order`

| # | Method | 路径 | 说明 | Request | Response |
|---|--------|------|------|---------|----------|
| 1 | `GET` | `/admin/order/list` | 订单列表（筛选+分页） | `?keyword=&receiver=&status=&page=&size=` | `Result<PageResult<AdminOrderVO>>` |
| 2 | `GET` | `/admin/order/detail` | 订单详情 | `?orderId=` | `Result<AdminOrderVO>` |
| 3 | `POST` | `/admin/order/verify` | 核销自提订单 | `?orderId=` | `Result<Void>` |
| 4 | `PUT` | `/admin/order/ship` | 标记发货 | `?orderId=&logisticsCompany=&logisticsNo=` | `Result<Void>` |
| 5 | `POST` | `/admin/order/refund/approve` | 同意退款 | `?orderId=` | `Result<Void>` |
| 6 | `POST` | `/admin/order/refund/reject` | 驳回退款 | `?orderId=&reason=` | `Result<Void>` |
| 7 | `PUT` | `/admin/order/delete` | 软删除订单 | `?orderId=` | `Result<Void>` |
| 8 | `GET` | `/admin/order/status-options` | 获取状态选项（给 Tab 用） | 无 | `Result<List<StatusOption>>` |

#### 接口 1：订单列表

**请求**：`GET /api/admin/order/list?keyword=LX2026&receiver=张三&status=paid&page=1&size=20`

**响应**：
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "orderNo": "LX20260717140001",
        "userId": 1001,
        "userName": "张三",
        "receiverName": "张三",
        "receiverPhone": "138****0000",
        "address": "XX小区3栋501",
        "pickupStore": "",
        "productId": 5,
        "productName": "新疆阿克苏冰糖心苹果",
        "productImage": "https://...",
        "quantity": 2,
        "amount": 59.80,
        "payMethod": "wechat",
        "status": "paid",
        "deliveryType": "delivery",
        "deleted": 0,
        "logisticsNo": "",
        "logisticsCompany": "",
        "shipTime": null,
        "verifierId": null,
        "verifyTime": null,
        "refundReason": "",
        "refundTime": null,
        "payTime": "2026-07-17T14:01:00",
        "createTime": "2026-07-17T14:00:00"
      }
    ],
    "total": 25,
    "current": 1,
    "size": 20
  }
}
```

#### 接口 2：订单详情

**响应字段与列表相同，额外包含**：
```json
{
  "refundRejectReason": "",
  "refundOperatorId": null,
  "expireTime": "2026-07-17T14:15:00",
  "cancelTime": null,
  "updateTime": "2026-07-17T14:01:00",
  "operatorName": null
}
```

#### 接口 3：核销

**请求**：`POST /api/admin/order/verify?orderId=1`

**业务校验规则**：
- `status` 必须为 `paid`，`deliveryType` 必须为 `pickup`
- 如状态不是 `paid` → 返回 `Result.error("当前订单状态不支持核销")`
- 如配送方式不是 `pickup` → 返回 `Result.error("仅自提订单支持核销")`
- 成功后写入 `verifier_id`、`verify_time`，status 变更为 `completed`

#### 接口 4：标记发货

**请求**：`PUT /api/admin/order/ship?orderId=1&logisticsCompany=顺丰速运&logisticsNo=SF1234567890`

**业务校验规则**：
- `status` 必须为 `paid`，`deliveryType` 必须为 `delivery`
- `logisticsCompany` 和 `logisticsNo` 不能为空
- 成功后写入 `logistics_company`、`logistics_no`、`ship_time`，status 变更为 `shipped`

#### 接口 5/6：退款审核

**同意退款**：`POST /api/admin/order/refund/approve?orderId=1`
- 校验 `status == refunding`
- status 变更为 `refunded`，写入 `refund_time`、`refund_operator_id`
- 如原支付方式为 `balance` → 余额退回用户账户

**驳回退款**：`POST /api/admin/order/refund/reject?orderId=1&reason=商品已发出`
- 校验 `status == refunding`
- status 回退至进入 refunding 之前的状态（需保存 `previousStatus` 或在 service 层判断）
- 写入 `refund_reject_reason`

#### 接口 7：软删除

**请求**：`PUT /api/admin/order/delete?orderId=1`
- 校验 `deleted == 0`
- 设置 `deleted = 1`
- 只有 `status` 为 `completed` / `cancelled` / `refunded` 时可删除
- 处于 `pending` / `paid` / `shipped` / `refunding` 状态时 → 返回 "该订单尚未完结，无法删除"

#### 接口 8：状态选项

```json
{
  "code": 200,
  "data": [
    { "key": "",        "label": "全部",   "count": 25 },
    { "key": "pending",  "label": "待付款",  "count": 3 },
    { "key": "paid",     "label": "已支付",  "count": 15 },
    { "key": "shipped",  "label": "待收货",  "count": 2 },
    { "key": "refunding","label": "退款中",  "count": 1 },
    { "key": "deleted",  "label": "已删除",  "count": 5 }
  ]
}
```

> **注意**：API 层的 status 筛选与前端 Tab 展示需区分"待发货"（paid+delivery）和"待核销"（paid+pickup），后端提供通用的 `status` 筛选参数，前端根据 Tab 组合 status + deliveryType 调用。详见 5.5 前后端分工。

---

### 5.4 前后端协作边界

| 层 | 负责内容 | 本项目现状 |
|----|----------|-----------|
| **前端 admin 页面** | 订单列表卡片页、订单详情页、筛选 Tab、分页、操作按钮与弹窗、物流信息填写弹窗、驳回原因弹窗 | ❌ 完全不存在的功能，需新建 |
| **前端 admin 路由** | `/admin/orders` 和 `/admin/order/:id` | ⚠️ 已被注释，需激活 |
| **前端 admin 菜单** | App.vue 中订单管理菜单 `disabled: true` | ⚠️ 需移除 disabled |
| **前端 API 层** | `api/order.ts`（8个 API 方法） | ❌ 不存在，需新建 |
| **前端类型定义** | `types/order.ts`（AdminOrderVO, AdminOrderListParams） | ❌ 不存在，需新建 |
| **后端 Controller** | `AdminOrderController` 8 个接口 | ❌ 完全不存在，需新建 |
| **后端 Service** | `AdminOrderService` / `AdminOrderServiceImpl` | ❌ 不存在，需新建。可复用已有 `OrderMapper` 和 `OrderEntity` |
| **后端 VO** | `AdminOrderVO`（B端专用视图，含收货人/物流/核销/退款完整字段） | ❌ 不存在，需新建 |
| **后端 Entity** | `OrderEntity` 新增 16 字段 | ⚠️ 缺少 16 个字段 |
| **后端 Mapper** | `OrderMapper` 新增 B 端分页查询方法 | ⚠️ 需补充分页查询 + 多条件筛选 |
| **数据库** | `t_order` 新增 16 列 | ⚠️ 需执行 ALTER TABLE |
| **C 端适配** | C 端「我的订单」需适配 `refunding`/`refunded` 新状态展示 | ⚠️ 需同步调整 |

### 5.5 前后端分工说明

#### 5.5.1 状态 Tab 的筛选映射

| 前端 Tab | 后端 status 参数 | 后端 deliveryType 参数 |
|----------|-----------------|----------------------|
| 全部 | 空（不传） | 空（不传） |
| 待付款 | `pending` | 空 |
| 待发货 | `paid` | `delivery` |
| 待核销 | `paid` | `pickup` |
| 已删除 | 空 | 空（`deleted=1`，单独参数） |

前端负责将 Tab 选择映射为对应的 API 请求参数组合。

#### 5.5.2 操作按钮的显示逻辑（前端）

前端根据订单的 `status` 和 `deliveryType` 字段决定展示哪些操作按钮：

```
if status == 'paid' && deliveryType == 'pickup'  → 显示「核销」
if status == 'paid' && deliveryType == 'delivery' → 显示「标记发货」
if status == 'refunding'                          → 显示「同意退款」+「驳回退款」
if status in ('completed','cancelled','refunded') → 显示「删除订单」
if status == 'shipped'                            → 显示「查看物流」+「删除订单」
```

#### 5.5.3 退款状态回退逻辑（后端）

由于 PRD 要求驳回退款后"订单状态回退至发起退款前的原状态"，后端需要保存前一个状态。方案二选一：

- **方案 A（推荐）**：在 `t_order` 表中新增 `previous_status VARCHAR(20)` 列，退款发起时写入原状态，驳回时恢复
- **方案 B**：根据订单数据推断原状态（已支付配送→paid，已支付自提→paid），但不够精确

本期推荐**方案 A**，简洁可靠。

#### 5.5.4 认证策略（同商品管理）

由于「B端-登录」（PRD §5.10）尚未实现，本期采用以下简化方案：
1. **后端**：`AdminOrderController` 所有接口暂不校验 admin 角色
2. **前端**：admin 启动后可直接进入订单管理页
3. **操作人记录**：核销/发货/退款审核时，`verifier_id` / `refund_operator_id` 暂写入固定 admin 用户 ID（如 userId=1），后续 §5.10 实现后从 JWT 中提取

### 5.6 前端组件精确规范

#### 5.6.1 组件树

```
App.vue
└── router-view
    ├── OrderListPage.vue          → 路由 /admin/orders
    │   └── el-pagination           → Element Plus 分页器
    │
    └── OrderDetailPage.vue         → 路由 /admin/order/:id
        ├── ShipDialog.vue          → 子组件：发货弹窗
        └── RejectRefundDialog.vue  → 子组件：驳回退款弹窗
```

#### 5.6.2 OrderListPage.vue 精确规范

| 项目 | 值 |
|------|-----|
| **路由** | `/admin/orders` |
| **状态管理** | 组件内 `ref`：`orders[]`, `loading`, `activeTab`, `keyword`, `receiver`, `pagination{page,size,total}` |
| **API 调用** | `onMounted` → `fetchOrders()`；Tab切换/搜索/翻页均调用 `fetchOrders()` |
| **Tab 映射** | `全部→''`, `待付款→pending,deleted=0`, `待发货→paid+deliveryType=delivery,deleted=0`, `待核销→paid+deliveryType=pickup,deleted=0`, `已删除→deleted=1` |
| **手机号脱敏** | 模板中 `phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')` |
| **空状态** | `orders.length===0 && !loading` 时展示 el-empty |
| **图片失败** | `@error` 事件替换为渐变背景 + 商品名首字 |

#### 5.6.3 OrderDetailPage.vue 精确规范

| 项目 | 值 |
|------|-----|
| **路由** | `/admin/order/:id` |
| **状态管理** | `ref`：`order`, `loading`, `shipDialogVisible`, `rejectDialogVisible`, `actionLoading` |
| **数据获取** | `onMounted` → `fetchOrderDetail(route.params.id)` |
| **动态按钮区** | 根据 §4.4 状态表，用 `v-if` 条件渲染各按钮 |
| **操作后行为** | 核销/发货/退款审核成功后 → 重新 `fetchOrderDetail()` 刷新数据，toast 提示成功 |
| **返回列表** | `router.push('/orders')`，路由状态由浏览器 history 维护（列表页状态自动保留） |

#### 5.6.4 ShipDialog.vue（props/emits）

```typescript
// Props
defineProps<{
  visible: boolean        // 弹窗是否可见
}>()

// Emits
defineEmits<{
  (e: 'update:visible', v: boolean): void
  (e: 'confirm', data: { logisticsCompany: string; logisticsNo: string }): void
}>()

// 内部状态
const logisticsCompany = ref('')   // 物流公司，默认下拉选项：顺丰速运/中通快递/圆通速递/韵达快递/京东物流
const logisticsNo = ref('')        // 物流单号，maxlength=64
const submitting = ref(false)

// 确认逻辑
// 1. 校验 logisticsNo 非空 → 否则标红
// 2. emit('confirm', { logisticsCompany, logisticsNo })
// 3. submitting=true 防止连点
```

#### 5.6.5 RejectRefundDialog.vue（props/emits）

```typescript
// Props
defineProps<{
  visible: boolean
}>()

// Emits
defineEmits<{
  (e: 'update:visible', v: boolean): void
  (e: 'confirm', reason: string): void
}>()

// 内部状态
const reason = ref('')
const submitting = ref(false)

// 确认逻辑
// 1. 校验 reason 非空（去空格后长度>0）→ 否则标红
// 2. emit('confirm', reason.trim())
// 3. submitting=true 防止连点
```

---

## 6. 验收条件

### 6.1 成功路径（Happy Path）

| # | 场景 | Given | When | Then |
|---|------|-------|------|------|
| AC-1 | 查看全部订单 | 管理员进入订单管理页 | 页面加载完成 | 默认 Tab"全部"，分页展示所有未删除订单（按创建时间倒序），卡片含缩略图/商品名/数量/金额/状态标签/订单号/收货人 |
| AC-2 | 切换状态 Tab | 当前"全部"Tab | 点击"待发货"Tab | 列表仅展示 status=paid 且 deliveryType=delivery 的订单 |
| AC-3 | 搜索订单号 | 输入部分订单号 "LX0717" | 点击"搜索" | 列表仅展示订单号含"LX0717"的订单 |
| AC-4 | 搜索收货人 | 输入"张三" | 点击"搜索" | 列表仅展示收货人含"张三"的订单 |
| AC-5 | 组合筛选 | 选"待核销"Tab + 搜索"张三" | 点击"搜索" | 列表展示同时满足两个条件的订单 |
| AC-6 | 查看订单详情 | 列表页点击某订单"查看" | 页面跳转 | 详情页展示完整订单信息：两列信息条 + 商品明细表 + 收货信息 + 费用卡片 |
| AC-7 | 核销自提订单 | 订单 status=paid、deliveryType=pickup | 点击"核销"→确认 | status 变为 completed，记录 verifier_id 和 verify_time，toast"核销成功" |
| AC-8 | 标记发货 | 订单 status=paid、deliveryType=delivery | 填写物流信息→确认 | status 变为 shipped，写入 logistics_no/company/ship_time，toast"发货成功" |
| AC-9 | 同意退款 | 订单 status=refunding | 点击"同意退款"→确认 | status 变为 refunded，记录 refund_time/operator_id，toast"退款成功" |
| AC-10 | 驳回退款 | 订单 status=refunding | 填写驳回原因→确认 | status 回退至原状态，写入 refund_reject_reason，toast"已驳回退款" |
| AC-11 | 删除已完成订单 | 订单 status=completed | 点击"删除"→确认 | deleted=1，订单从正常列表移除，可在"已删除"Tab 查看 |
| AC-12 | 查看已删除订单 | 切换"已删除"Tab | 页面加载 | 展示所有 deleted=1 的订单 |

### 6.2 失败路径（Error Path）

| # | 场景 | Given | When | Then |
|---|------|-------|------|------|
| AC-13 | 核销非待核销订单 | 订单 status=completed | 尝试核销 | toast"当前订单状态不支持核销"，操作被拒绝 |
| AC-14 | 核销配送订单 | 订单 deliveryType=delivery | 尝试核销 | toast"仅自提订单支持核销" |
| AC-15 | 发货时物流单号为空 | 表单物流单号留空 | 点击"确认" | 输入框标红，提示"请输入物流单号" |
| AC-16 | 发货非待发货订单 | 订单 status=completed | 尝试发货 | toast"当前订单状态不支持发货" |
| AC-17 | 驳回退款原因为空 | 驳回弹窗未填原因 | 点击"确认" | 文本域标红，提示"请填写驳回原因" |
| AC-18 | 删除未完结订单 | 订单 status=pending | 点击"删除" | toast"该订单尚未完结，无法删除" |
| AC-19 | 网络异常 | 任何操作 | 请求超时 | toast"网络异常，请稍后重试"，页面状态不变 |
| AC-20 | 订单不存在 | 直接访问不存在的 orderId | 页面加载 | 详情页提示"订单不存在或已被删除"，提供返回列表链接 |

### 6.3 边界情况（Edge Cases）

| # | 场景 | 预期行为 |
|---|------|----------|
| AC-21 | 订单列表为空（0 条数据） | 展示空状态，文案"暂无订单" |
| AC-22 | 搜索无任何结果 | 展示"未找到匹配的订单，请调整筛选条件" |
| AC-23 | 连续点击核销按钮 | 第一次点击后按钮进入 loading + 禁用，防止重复核销 |
| AC-24 | 并发核销同一订单 | 后端乐观锁或状态校验拒绝第二次操作，toast"该订单已被核销，请勿重复操作" |
| AC-25 | 物流单号超长 | 前端限制 maxlength=64，后端截断或拒绝 |
| AC-26 | 订单金额为 0 | 正常展示 ¥0.00 |
| AC-27 | 商品图片加载失败 | 展示商品名首字作为占位符 |
| AC-28 | 收货人姓名为空 | 展示"未知"作为占位 |
| AC-29 | 分页切换时筛选条件保留 | 切换到第 2 页后，Tab 和搜索条件保持不变 |
| AC-30 | 从详情页返回列表 | 列表状态恢复（Tab 选中态 + 搜索条件 + 页码保留） |

---

## 7. 实现清单与预估

### 7.1 数据库实现清单（1 个变更）

| # | 文件 | 操作 | 说明 |
|---|------|------|------|
| 1 | `env/init_v7.sql` | **新建** | ALTER TABLE t_order 新增 17 列（含 previous_status）+ 2 索引 + 数据迁移（为已有 paid/shipped/completed 订单填充默认值） |

### 7.2 后端实现清单（13 个变更）

| # | 文件 | 操作 | 说明 |
|---|------|------|------|
| 1 | `entity/OrderEntity.java` | **修改** | 新增 17 字段（收货人/物流/核销/退款/previousStatus/软删除） |
| 2 | `entity/OrderStatus.java` | **修改** | 新增 `REFUNDING` / `REFUNDED` 两个状态常量 |
| 3 | `vo/AdminOrderVO.java` | **新建** | B 端订单视图（完整 27 字段，含 userName/verifierName/refundOperatorName） |
| 4 | `dto/AdminOrderListRequest.java` | **新建** | B 端列表请求（keyword/receiver/status/deliveryType/deleted/page/size） |
| 5 | `dto/ShipOrderRequest.java` | **新建** | 发货请求（orderId + logisticsCompany + logisticsNo） |
| 6 | `controller/AdminOrderController.java` | **新建** | 8 个 B 端订单管理接口 |
| 7 | `service/AdminOrderService.java` | **新建** | 接口定义（6 个方法） |
| 8 | `service/impl/AdminOrderServiceImpl.java` | **新建** | B 端业务逻辑（含乐观锁核销/发货/退款审核/previousStatus 回退） |
| 9 | `mapper/OrderMapper.java` | **修改** | 新增 `selectAdminOrderPage`（含 LEFT JOIN t_user、动态条件、deleted 筛选） |
| 10 | `service/OrderService.java` | **修改** | 新增 `requestRefund(Long userId, Long orderId, String reason)` 方法 |
| 11 | `service/impl/OrderServiceImpl.java` | **修改** | 实现退款发起：status→refunding + previousStatus 保存 + refundReason 写入 |
| 12 | `vo/OrderVO.java` | **修改** | 新增 `refundReason`/`refundRejectReason`/`refundTime`/`logisticsNo`/`logisticsCompany`/`shipTime`/`verifyTime` 字段供 C 端展示 |
| 13 | `controller/OrderController.java` | **修改** | 新增 POST `/order/{orderId}/refund` 退款申请端点 |

### 7.3 前端 admin 实现清单（8 个变更）

| # | 文件 | 操作 | 说明 |
|---|------|------|------|
| 1 | `frontend/admin/src/api/order.ts` | **新建** | 管理端 8 个 API 方法 |
| 2 | `frontend/admin/src/types/order.ts` | **新建** | 管理端订单类型定义（AdminOrderVO, OrderFilterParams, ShipFormData） |
| 3 | `frontend/admin/src/views/OrderListPage.vue` | **新建** | 订单管理列表页（筛选栏 + 状态Tab + 订单卡片列表 + 分页器） |
| 4 | `frontend/admin/src/views/OrderDetailPage.vue` | **新建** | 订单详情与操作页（信息条 + 商品表格 + 收货信息 + 费用卡片 + 动态操作按钮区） |
| 5 | `frontend/admin/src/components/ShipDialog.vue` | **新建** | 标记发货弹窗（物流公司下拉 + 物流单号输入） |
| 6 | `frontend/admin/src/components/RejectRefundDialog.vue` | **新建** | 驳回退款弹窗（驳回原因文本域） |
| 7 | `frontend/admin/src/router/index.ts` | **修改** | 激活 `/orders` 和 `/order/:id` 路由 |
| 8 | `frontend/admin/src/App.vue` | **修改** | 移除订单管理菜单 `disabled: true`，启用菜单项 |

### 7.4 预估工时

| 模块 | 内容 | 预估 |
|------|------|------|
| 数据库 | ALTER TABLE 16 列 + 迁移脚本 | 0.25 人天 |
| 后端 Entity + DTO + VO | 数据模型扩展（3 个新建 + 2 个修改） | 0.5 人天 |
| 后端 Service + Controller | 业务逻辑 + 8 个接口 | 2 人天 |
| 后端退款/状态流转 | 退款发起（C端）+ 审核（B端）+ 状态回退逻辑 | 0.75 人天 |
| 前端 API + 类型 | `order.ts` + `types/order.ts` | 0.25 人天 |
| 前端订单列表页 | 筛选栏 + Tab + 卡片列表 + 分页 | 1.5 人天 |
| 前端订单详情页 | 信息展示 + 动态按钮区 + 物流/驳回弹窗 | 1.5 人天 |
| 联调 | 前后端联调 + 异常处理 + 边界测试 | 1 人天 |
| **总计** | | **约 7.75 人天** |

---

## 附录 A：与 v3 原型的差异对齐

| 原型中有但 PRD 明确的功能 | 实现策略 |
|--------------------------|----------|
| 订单卡片列表布局（非表格） | **本期实现**：PRD 明确要求"纵向订单卡片列表"，与商品管理的表格展示不同 |
| 费用信息卡片组（四个彩色卡片） | **本期实现**：商品总额/配送费/已付款/优惠券，当前无优惠券数据则展示 0.00 |
| 查看物流 | **本期部分实现**：详情页展示物流公司和单号，"查看物流"链接暂用占位（实际物流查询 API 二期对接） |
| 优惠券金额 | **本期展示占位**：V1.0 无优惠券系统，费用卡片中优惠券固定显示 ¥0.00，字段预留 |
| 订单导出 | **本期不做**：PRD 未提及批量导出功能，二期按需新增 |

---

## 附录 B：与其他功能点的接口约定

| 被依赖功能 | 对订单管理的接口要求 |
|-----------|---------------------|
| 「B端-商品管理」§5.7 | 订单列表中的商品缩略图、商品名、原价来源于 `t_product`，已是冗余快照无需 JOIN，若商品被删除仍可展示快照数据 |
| 「C端-下单支付」§5.4 | C 端发起退款时需在后端写入 `status=refunding`、`refund_reason`，B 端审核后流转状态 |
| 「C端-我的订单」§5.5 | B 端操作后 C 端订单状态需同步：已发货→待收货、已核销→已完成、退款中→已退款/已驳回 |
| 「B端-登录」§5.10 | 认证拦截器和 JWT role 字段由 §5.10 统一提供，核销/操作人 ID 暂用固定 admin 用户 ID 占位 |
| 「B端-核销员」（二期） | 核销员角色引入后，`verifier_id` 的数据隔离按门店维度过滤，V1.0 预留字段但暂不启用数据隔离 |
