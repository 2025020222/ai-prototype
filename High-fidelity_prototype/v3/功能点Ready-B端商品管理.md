# 功能点 Ready 文档：B端-商品管理

> **PRD 来源**：`02-产品PRD.md` § 5.7「B端-商品管理」  
> **原型来源**：`High-fidelity_prototype/v3/admin-v3.html`  
> **文档版本**：v1.0  
> **创建日期**：2026-07-17

---

## 1. 功能标题 / 功能说明

### 1.1 功能标题

**B端-商品管理**（Admin Product Management）

### 1.2 功能说明

商家管理员（陈姐及兼职）在后台管理系统中对商品执行**新增、编辑、上架/下架切换、排序调整、虚拟销量维护、删除**操作。这是 C 端所有商品展示的**唯一数据源头**，管理员在此维护上千 SKU，确保 C 端消费者看到的商品信息准确、价格正确、展示有序。

### 1.3 与已有功能的关系

| 依赖方 | 说明 |
|--------|------|
| 依赖「B端-登录」（PRD §5.10） | 管理后台需要先登录才能进入，后续可单独实现或先以占位方式绕过 |
| 被「C端-首页与分类」（PRD §5.2）依赖 | 上下架状态实时控制 C 端可见性 |
| 被「C端-商品详情」（PRD §5.3）依赖 | 商品名称、价格、描述、配图数据来源 |
| 关联「B端-分类管理」（PRD §5.8） | 商品表单中的"分类"下拉列表来源于分类管理模块 |

---

## 2. 功能归属

| 维度 | 结论 |
|------|------|
| **前台/后台** | **纯后台功能（B端管理后台）** |
| **前端子应用** | `frontend/admin/`（独立管理端 SPA，端口 5174） |
| **后端包** | 需新建 admin 相关 Controller/Service |

---

## 3. 功能流程与页面路由

### 3.1 整体路由规划

```
/admin/login          → 登录页（暂可占位，正式登录在 §5.10 实现）
/admin/products       → 商品管理列表页（默认首页）
/admin/categories     → 分类管理（§5.8）
/admin/orders         → 订单管理（§5.9）
/admin/account        → 修改密码（§5.10）
```

> **注意**：本 Ready 文档仅涵盖商品管理部分，其余页面由对应功能点各自覆盖。

### 3.2 商品管理的四个核心流程

#### 流程 A：查看商品列表（最频繁操作）

```
管理后台登录成功 → 侧边栏「📦 商品管理」（默认激活）
  → GET /admin/product/list 拉取商品数据
  → 表格展示：ID / 商品名称（缩略图+文案）/ 价格 / 上架开关 / 排序输入框 / 虚拟销量输入框 / 库存 / 操作（修改/删除）
  → 顶部筛选栏：商品名称输入框 + 分类下拉 + 「搜索」按钮
  → 输入关键字/选分类 → 点击搜索或实时过滤 → 表格刷新
```

#### 流程 B：新增商品

```
「添加商品」按钮 → 弹窗打开（标题"添加商品"）
  → 填写表单：商品名称* / 分类* / 简介 / 价格* / 库存* / 重量+单位 / 预警阈值 / 排序值 / 虚拟销量 / 商家备注 / 商品详情
  → 点击「确定」
  → 前端校验必填项和价格格式
  → POST /admin/product/create
  → 成功后弹窗关闭、列表刷新、toast"添加成功"
  → 失败后弹窗保持打开、对应字段标红提示
```

#### 流程 C：编辑商品

```
列表行「修改」按钮 → 弹窗打开（标题"修改商品"，表单预填当前值）
  → 修改字段 → 点击「确定」
  → PUT /admin/product/update
  → 成功后弹窗关闭、列表刷新、toast"修改成功"
```

#### 流程 D：上下架 / 排序 / 虚拟销量（行内即时操作）

```
上架开关：列表中点击 toggle → POST /admin/product/toggle → 即时生效 + toast"已上架/已下架"
排序值：  输入框中修改数值 → 失焦自动保存 → PUT /admin/product/sort → 即时生效
虚拟销量：输入框中修改数值 → 失焦自动保存 → PUT /admin/product/virtual-sales → 即时生效
```

#### 流程 E：删除商品

```
列表行「删除」按钮
  → 前端调用 GET /admin/product/check-deletable?productId=xxx
  → 如果存在未完成订单（pending/paid/verifying）：
      阻止删除，toast"该商品存在未完成订单，无法删除"
  → 否则：弹出二次确认"确认删除"XXX"？"
  → 确定 → POST /admin/product/delete
  → 成功后列表刷新、toast"已删除"
```

---

## 4. 页面、交互、状态、异常提示

### 4.1 页面布局（admin-v3 原型还原）

```
┌──────────────────────────────────────────────┐
│ 左侧导航 (210px)           │ 右侧内容区        │
│                            │                   │
│ 🍃 邻鲜优选                │ 面包屑：📦 | 商品管理 │
│ 后台管理 V3.0              │                   │
│                            │ [筛选栏]          │
│ 📦 商品管理 ← active       │ [分类下拉] [🔍]   │
│ 📂 分类管理                │        [+ 添加商品]│
│ 📋 订单管理                │                   │
│ 🔐 修改密码                │ ┌─ 商品表格 ────┐  │
│                            │ │ ID│名称│价格...│  │
│                            │ │   │   │   │   │  │
│                            │ └───────────────┘  │
│ [陈] 陈姐 · 管理员  退出    │                   │
└──────────────────────────────────────────────┘
```

### 4.2 商品表格列定义

| 列 | 数据源 | 交互方式 | 说明 |
|----|--------|---------|------|
| ID | `product.id` | 纯文本展示 | 自增主键 |
| 商品名称 | `product.name` + `product.mainImage` | 缩略图（38×38）+ 商品名（单行截断省略） | 图片加载失败时隐藏 |
| 价格 | `product.price` | 红色加粗 `¥29.90` | - |
| 上架 | `product.status` | **Toggle 开关组件**，1=绿色已上架，0=灰色已下架 | 即时切换，不需要二次确认 |
| 排序 | `product.sortOrder` | **内联数字输入框**（宽 50px） | 失焦即保存 |
| 虚拟销量 | `product.virtualSales` | **内联数字输入框**（宽 60px） | 失焦即保存 |
| 库存 | `product.stock` + `product.warning` | 数字展示，`stock ≤ warning` 时显示 ⚠️ 图标 | 仅在列表展示，不在此处编辑 |
| 操作 | - | 「修改」（描边按钮）+「删除」（红字描边按钮） | - |

### 4.3 新增/编辑弹窗（居中 550px 宽）

表单字段自上而下排列：

| # | 字段 | 类型 | 必填 | 默认值 | 校验规则 |
|----|------|------|------|--------|----------|
| 1 | 商品名称 | 文本输入 | ✅ 是 | 空 | 不能为空 |
| 2 | 商品分类 | 下拉选择 | ✅ 是 | "请选择" | 不能为 "请选择" |
| 3 | 商品简介 | 多行文本 | 否 | 空 | - |
| 4 | 价格 | 数字输入 | ✅ 是 | 空 | 必须 > 0，最多 2 位小数 |
| 5 | 库存 | 数字输入 | ✅ 是 | 0 | 必须 ≥ 0，整数 |
| 6 | 重量 | 数字输入 | 否 | 0 | ≥ 0 |
| 7 | 单位 | 下拉选择 | 否 | "kg" | 选项：kg / g / 斤 |
| 8 | 预警阈值 | 数字输入 | 否 | 10 | ≥ 0，整数 |
| 9 | 排序值 | 数字输入 | 否 | 0 | ≥ 0，整数 |
| 10 | 虚拟销量 | 数字输入 | 否 | 0 | ≥ 0，整数 |
| 11 | 商家备注 | 多行文本 | 否 | 空 | 仅管理员可见 |
| 12 | 商品详情 | 多行文本 | 否 | 空 | 富文本图文介绍 |

底部操作：`[取消]` `[确定]`

### 4.4 各状态表现

| 状态 / 场景 | 表现 |
|-------------|------|
| **加载中** | 表格区域显示 Loading 遮罩 / Skeleton |
| **商品列表为空** | 表格显示空状态"暂无商品，点击「添加商品」开始" |
| **筛选无结果** | 表格显示"未找到匹配的商品，请调整筛选条件" |
| **图片加载失败** | 缩略图位置展示商品名称首字代替 |
| **库存低于预警值** | 库存数字旁显示黄色 ⚠️ 图标 |
| **库存为 0** | 库存显示 0，但商品仍可出现在列表（管理员可能需处理） |
| **商品已下架** | 上架 toggle 为灰色关闭态，C 端不可见 |
| **删除有未完成订单的商品** | toast 提示"该商品存在未完成订单，无法删除"，不弹确认窗 |

### 4.5 异常提示

| 异常场景 | 提示文案 | 处理方式 |
|----------|----------|----------|
| 必填项为空 | 对应字段下方红字"该项为必填" | 阻止提交，标红输入框 |
| 价格 ≤ 0 或非数字 | "价格需为大于 0 的数字" | 阻止提交 |
| 库存为负数 | "库存不能为负数" | 阻止提交 |
| 网络异常 | "网络异常，请稍后重试" | 不关闭弹窗，不丢失已填数据 |
| 服务器 500 | "服务器错误，请稍后重试" | 同上 |
| Token 过期（如有登录） | "登录已过期，请重新登录" | 跳转登录页 |
| 删除有未完成订单的商品 | "该商品存在未完成订单，无法删除" | 阻止操作 |
| 重复提交（连点确定） | 按钮 loading 态 + 禁用 | 防止重复创建 |

---

## 5. 概念、数据变化、接口草案、前后端协作边界

### 5.1 核心概念

| 概念 | 说明 |
|------|------|
| **上架/下架** | `status = 1` 时 C 端可见，`status = 0` 时 C 端不可见。不影响历史订单数据。 |
| **排序值** | `sortOrder` 越小越靠前。C 端商品列表按此值升序排列。 |
| **虚拟销量** | `virtualSales` 是运营维护的展示销量，不等于真实成交量 `sales`。C 端展示 `max(sales + virtualSales)` 或直接展示二者之和。 |
| **库存预警** | `warning` 是管理员设定的阈值，当 `stock ≤ warning` 时在后台展示 ⚠️ 图标提醒补货。 |
| **分类** | 商品关联 `categoryId`，下拉选项来源于「分类管理」（§5.8）。 |

### 5.2 数据变化（数据库变更）

#### 5.2.1 t_product 表新增 4 列

```sql
ALTER TABLE t_product
  ADD COLUMN weight        DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '商品重量' AFTER stock,
  ADD COLUMN unit          VARCHAR(16)    NOT NULL DEFAULT 'kg' COMMENT '单位(kg/g/斤)' AFTER weight,
  ADD COLUMN virtual_sales INT            NOT NULL DEFAULT 0    COMMENT '虚拟销量' AFTER sales,
  ADD COLUMN warning       INT            NOT NULL DEFAULT 0    COMMENT '库存预警阈值' AFTER stock;
```

#### 5.2.2 ProductEntity 新增 4 个字段

```java
private BigDecimal weight;       // 重量
private String unit;             // 单位
private Integer virtualSales;    // 虚拟销量
private Integer warning;         // 库存预警阈值
```

---

### 5.3 接口草案

> 基础路径：`/api/admin/product`

| # | Method | 路径 | 说明 | Request | Response |
|---|--------|------|------|---------|----------|
| 1 | `GET` | `/admin/product/list` | 商品列表（支持筛选+分页） | `?keyword=&categoryId=&page=&size=` | `Result<PageResult<AdminProductVO>>` |
| 2 | `POST` | `/admin/product/create` | 新增商品 | JSON Body: `CreateProductRequest` | `Result<AdminProductVO>` |
| 3 | `PUT` | `/admin/product/update` | 编辑商品 | JSON Body: `UpdateProductRequest` | `Result<AdminProductVO>` |
| 4 | `PUT` | `/admin/product/toggle` | 上下架切换 | `?productId=&status=` | `Result<Void>` |
| 5 | `PUT` | `/admin/product/sort` | 更新排序值 | `?productId=&sortOrder=` | `Result<Void>` |
| 6 | `PUT` | `/admin/product/virtual-sales` | 更新虚拟销量 | `?productId=&virtualSales=` | `Result<Void>` |
| 7 | `POST` | `/admin/product/delete` | 删除商品 | `?productId=` | `Result<Void>` |
| 8 | `GET` | `/admin/product/check-deletable` | 检查是否可删除 | `?productId=` | `Result<{deletable:bool, reason:string}>` |

#### 接口 1：商品列表

**请求**：`GET /api/admin/product/list?keyword=苹果&categoryId=1&page=1&size=20`

**响应**：
```json
{
  "code": 200,
  "message": null,
  "data": {
    "records": [
      {
        "id": 1,
        "name": "新疆阿克苏冰糖心苹果",
        "price": 29.90,
        "description": "脆甜多汁·产地直发",
        "stock": 120,
        "weight": 5.0,
        "unit": "斤",
        "warning": 10,
        "virtualSales": 1560,
        "sales": 1200,
        "mainImage": "https://...",
        "images": "[...]",
        "categoryId": 1,
        "categoryName": "水果生鲜",
        "sortOrder": 1,
        "status": 1,
        "createTime": "2026-07-15T10:00:00",
        "updateTime": "2026-07-16T14:30:00"
      }
    ],
    "total": 5,
    "current": 1,
    "size": 20
  },
  "count": 5
}
```

#### 接口 2/3：新增/编辑商品

**Request Body (CreateProductRequest / UpdateProductRequest)**：
```json
{
  "name": "新疆阿克苏冰糖心苹果",
  "categoryId": 1,
  "description": "脆甜多汁·产地直发",
  "price": 29.90,
  "stock": 120,
  "weight": 5.0,
  "unit": "斤",
  "warning": 10,
  "virtualSales": 1560,
  "sortOrder": 1,
  "mainImage": "https://...",
  "images": "[\"url1\",\"url2\"]",
  "detail": "商品详情富文本"
}
```

更新时额外需要 `productId` 字段。

#### 接口 8：检查可删除性

**响应**：
```json
{
  "code": 200,
  "data": {
    "deletable": false,
    "reason": "该商品存在 3 笔未完成订单"
  }
}
```

---

### 5.4 前后端协作边界

| 层 | 负责内容 | 本项目现状 |
|----|----------|-----------|
| **前端 admin** | 页面布局（侧边栏+内容区）、商品表单、表格交互、筛选/分页、弹窗校验 | ⚠️ admin 子应用几乎空白（仅一个 Dashboard.vue），需新建 router、页面、API 层 |
| **前端路由** | `/admin/products` 等页面路由 | ⚠️ `vue-router` 未安装，需 `npm install vue-router` |
| **前端 API 层** | `fetchProductList()`, `createProduct()`, `updateProduct()` 等 | ⚠️ 需新建 `api/product.ts`、`api/request.ts` |
| **后端 Controller** | `AdminProductController` 7 个接口 | ❌ 完全不存在，需新建 |
| **后端 Service** | `AdminProductService` / `AdminProductServiceImpl` 业务逻辑 | ❌ 不存在 |
| **后端 Mapper** | 基于 MyBatis-Plus BaseMapper 的查询/筛选方法 | ⚠️ 需补充分页查询方法和 check-deletable |
| **后端 Entity** | `ProductEntity` 新增 4 字段 | ⚠️ 字段缺失 |
| **后端认证** | Admin 管理员登录 + JWT（带 role） | ⚠️ 本期可简化——先以固定 admin token 方式绕过登录，完整登录在 §5.10 中实现 |
| **数据库** | `t_product` 新增 4 列 | ⚠️ 需执行 ALTER TABLE |
| **分类数据** | 下拉列表数据源 | ⚠️ `CategoryMapper` 已有，可直接查询，但完整分类管理在 §5.8 |

---

### 5.5 认证策略（本期简化方案）

由于「B端-登录」（PRD §5.10）尚未实现，本期采用以下简化方案：

1. **后端**：`AdminProductController` 的所有接口暂不校验 admin 角色（或使用一个固定的 admin JWT token 进行硬编码校验）
2. **前端**：admin 启动后直接进入商品管理页，暂不展示登录页
3. **后续**：§5.10 实现后，通过路由守卫 + 后端 `@RequireRole("ADMIN")` 注解替换掉临时方案

> 备注：已有 `AuthInterceptor` 校验 token 有效性但不校验 role；已有 `UserEntity.role` 字段（CONSUMER/ADMIN/VERIFIER）。后续只需在 JWT 中加入 role claim，在拦截器中增加 role 校验逻辑即可。

---

## 6. 验收条件

### 6.1 成功路径（Happy Path）

| # | 场景 | Given | When | Then |
|---|------|-------|------|------|
| AC-1 | 查看商品列表 | 管理员进入商品管理页 | 页面加载完成 | 表格展示所有商品（含上下架状态），列完整，分页正确 |
| AC-2 | 按名称搜索 | 输入"苹果"关键词 | 点击"搜索" | 列表仅展示名称包含"苹果"的商品 |
| AC-3 | 按分类筛选 | 选择"水果生鲜"分类 | 点击"搜索" | 列表仅展示该分类下的商品 |
| AC-4 | 组合筛选 | 同时输入关键词 + 选分类 | 点击"搜索" | 列表展示同时满足两个条件的商品 |
| AC-5 | 搜索无结果 | 输入不存在的关键词 | 点击"搜索" | 展示"未找到匹配的商品"提示 |
| AC-6 | 重置筛选 | 筛选后清空搜索条件 | 再次搜索 | 展示全部商品 |
| AC-7 | 新增商品 | 打开弹窗，填写所有必填项，格式正确 | 点击"确定" | 弹窗关闭，列表刷新，新商品出现在列表中，toast"添加成功" |
| AC-8 | 编辑商品 | 点击"修改"，修改名称和价格 | 点击"确定" | 弹窗关闭，列表中该商品信息更新，toast"修改成功" |
| AC-9 | 上架商品 | 商品当前状态为下架（toggle 灰色） | 点击 toggle 开启 | toggle 变绿，C 端可搜索到该商品，toast"已上架" |
| AC-10 | 下架商品 | 商品当前状态为上架（toggle 绿色） | 点击 toggle 关闭 | toggle 变灰，C 端不再展示该商品，toast"已下架" |
| AC-11 | 修改排序值 | 列表中修改排序值 | 输入新数值后失焦 | 数值保存成功，C 端商品顺序按新值排列 |
| AC-12 | 修改虚拟销量 | 列表中修改虚拟销量 | 输入新数值后失焦 | 数值保存成功 |
| AC-13 | 成功删除商品 | 商品无关联的未完成订单 | 点击"删除"→二次确认→确定 | 商品从列表移除，toast"已删除" |
| AC-14 | 库存预警显示 | 商品库存 5，预警阈值 10 | 查看列表 | 库存数字旁显示 ⚠️ 图标 |

### 6.2 失败路径（Error Path）

| # | 场景 | Given | When | Then |
|---|------|-------|------|------|
| AC-15 | 新增时名称为空 | 弹窗打开，名称为空 | 点击"确定" | 名称输入框标红，下方提示"该项为必填"，阻止提交 |
| AC-16 | 新增时未选分类 | 分类下拉为"请选择" | 点击"确定" | 分类下拉标红，下方提示"该项为必填"，阻止提交 |
| AC-17 | 新增时价格为负数 | 价格输入 -10 | 点击"确定" | 价格输入框标红，提示"价格需为大于 0 的数字"，阻止提交 |
| AC-18 | 新增时价格为 0 | 价格输入 0 | 点击"确定" | 价格输入框标红，提示"价格需为大于 0 的数字"，阻止提交 |
| AC-19 | 新增时库存为负数 | 库存输入 -5 | 点击"确定" | 库存输入框标红，提示"库存不能为负数"，阻止提交 |
| AC-20 | 删除有未完成订单的商品 | 该商品有 2 笔 pending 状态的订单 | 点击"删除" | 不弹出确认窗，直接 toast"该商品存在未完成订单，无法删除" |
| AC-21 | 新增时网络断开 | 弹窗已填好数据 | 点击"确定" | toast"网络异常，请稍后重试"，弹窗**不关闭**，已填数据**不丢失** |
| AC-22 | 编辑时后端报 500 | 表单数据正确 | 点击"确定" | toast"服务器错误，请稍后重试"，弹窗不关闭 |

### 6.3 边界情况（Edge Cases）

| # | 场景 | 预期行为 |
|---|------|----------|
| AC-23 | 商品列表为空（0 条数据） | 展示空状态文案"暂无商品，点击「添加商品」开始" |
| AC-24 | 价格精度 | 输入 `29.999` → 系统保留 2 位小数，存储为 `29.99`（或四舍五入为 `30.00`） |
| AC-25 | 排序值相同 | 相同排序值时，按创建时间倒序排列（越新的在前） |
| AC-26 | 虚拟销量极大值 | 输入 `999999` → 正常存储和展示，不溢出 |
| AC-27 | 权重为小数 | 输入 `1.25` kg → 正常存储和展示 |
| AC-28 | 并发上下架 | 两个管理员同时对同一商品切换上架 → 最后一次操作生效，无数据错乱 |
| AC-29 | 连续点击"确定" | 第一次点击后按钮进入 loading 态并禁用，防止重复提交 |
| AC-30 | 筛选条件保留 | 从其他页面（分类管理/订单管理）切回商品管理时，筛选条件建议清空重置（或保持，需产品确认） |
| AC-31 | 长商品名称 | 名称超过 128 字符时，展示截断省略号 |
| AC-32 | 删除已删除的商品 | 如果商品在两次请求间已被删除 → 后端返回 404 → toast"商品不存在或已被删除"，列表刷新 |

---

## 7. 实现清单与预估

### 7.1 后端实现清单（6 个变更）

| # | 文件 | 操作 | 说明 |
|---|------|------|------|
| 1 | `db/migration/add_product_admin_fields.sql` | **新建** | ALTER TABLE t_product 新增 4 列 |
| 2 | `entity/ProductEntity.java` | **修改** | 新增 weight/unit/virtualSales/warning 4 字段 |
| 3 | `dto/CreateProductRequest.java` | **新建** | 新增商品请求体，含 `@NotBlank`/`@NotNull` 校验 |
| 4 | `dto/UpdateProductRequest.java` | **新建** | 编辑商品请求体 |
| 5 | `vo/AdminProductVO.java` | **新建** | B 端商品视图（含 categoryName + 完整字段） |
| 6 | `controller/AdminProductController.java` | **新建** | 7 个管理接口 |
| 7 | `service/AdminProductService.java` + `impl` | **新建** | 业务逻辑（CRUD + toggle/sort/virtualSales/checkDeletable） |
| 8 | `mapper/ProductMapper.java` | **修改** | 新增分页查询方法 `selectAdminProductPage` |

### 7.2 前端 admin 实现清单（8 个变更）

| # | 文件 | 操作 | 说明 |
|---|------|------|------|
| 1 | `frontend/admin/package.json` | **修改** | `npm install vue-router` |
| 2 | `frontend/admin/src/router/index.ts` | **新建** | 路由配置（/products 默认首页） |
| 3 | `frontend/admin/src/api/request.ts` | **新建** | Axios 实例 + 拦截器（baseURL /api） |
| 4 | `frontend/admin/src/api/product.ts` | **新建** | 管理端 8 个 API 方法 |
| 5 | `frontend/admin/src/types/product.ts` | **新建** | 管理端商品类型定义 |
| 6 | `frontend/admin/src/views/ProductListPage.vue` | **新建** | 商品管理列表页（Element Plus Table + 筛选栏） |
| 7 | `frontend/admin/src/views/ProductFormDialog.vue` | **新建** | 新增/编辑弹窗组件（Element Plus Dialog + Form） |
| 8 | `frontend/admin/src/App.vue` | **重构** | 改为侧边栏布局 + `<router-view>` |

### 7.3 预估工时

| 模块 | 内容 | 预估 |
|------|------|------|
| 数据库 | ALTER TABLE + 迁移脚本 | 0.25 人天 |
| 后端 | Entity/DTO/VO + Service + Controller + Mapper | 2 人天 |
| 前端 | 路由 + API 层 + 列表页 + 表单弹窗 + App.vue 重构 | 2.5 人天 |
| 联调 | 前后端联调 + 异常处理 + 边界测试 | 0.5 人天 |
| **总计** | | **约 5.25 人天** |

---

## 附录 A：与 v3 原型的差异对齐

| 原型中有但 PRD 明确的功能 | 实现策略 |
|--------------------------|----------|
| 商品主图/相册上传 | **本期不做**：原型中是静态占位 SVG，PRD 中提到"商品图片（主图）""商品相册（多图）"但未详细定义上传交互。本期以 URL 文本输入代替，后续在文件上传模块统一实现。 |
| 重量 + 单位 | **本期实现**：原型中有且 PRD 中有明确字段定义 |
| 商品详情文本域 | **本期实现**：原型中为两个文本域（商品详情 + 商家备注） |
| 库存预警 | **本期实现**：原型中列表有 ⚠️ 图标、表单中有预警阈值字段 |
| 分页 | **本期实现**：原型中有翻页元素（首页/上一页/下一页/尾页） |
| 管理员登录 | **本期简化**：暂以无鉴权方式直接进入管理页，正式登录在 §5.10 实现 |

---

## 附录 B：与其他功能点的接口约定

| 被依赖功能 | 对商品管理的接口要求 |
|-----------|---------------------|
| 「B端-分类管理」§5.8 | 商品表单中分类下拉列表需从 `GET /admin/category/all` 获取数据（该接口由 §5.8 提供） |
| 「B端-订单管理」§5.9 | 删除商品时的"可删除性检查"需调用 `OrderMapper` 查询关联未完成订单 |
| 「B端-登录」§5.10 | 认证拦截器和 JWT role 字段由 §5.10 统一提供 |
