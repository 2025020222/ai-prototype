# 功能点 Ready 文档：B端-账号管理

> **PRD 来源**：`02-产品PRD.md` § 5.10「B端-账号管理」  
> **原型来源**：`High-fidelity_prototype/v3/admin-v3.html`  
> **技术方案**：`03-技术方案-老师.md`（Spring Boot 2.7 + JWT + BCrypt）  
> **文档版本**：v1.0  
> **创建日期**：2026-07-17

---

## 1. 功能标题 / 功能说明

### 1.1 功能标题

**B端-账号管理**（Admin Account Management）

### 1.2 功能说明

商家管理员（陈姐及兼职）通过账号密码登录后台管理系统，并可在系统内自助修改登录密码。该模块是 B 端所有管理操作的**安全入口和认证基础**：

- **登录**：管理员使用预设账号密码登录，连续输错 5 次后账号锁定 15 分钟，保障后台不被暴力破解。
- **修改密码**：管理员可在登录态下自助修改密码，需校验原密码、新密码强度、两次输入一致性，修改成功后强制重新登录。
- **认证基础设施**：为 B 端所有接口提供统一的 JWT 认证 + 角色校验能力，成为 §5.7 商品管理、§5.8 分类管理、§5.9 订单管理的安全底座。

### 1.3 与已有功能的关系

| 依赖方 | 说明 |
|--------|------|
| 被「B端-商品管理」（PRD §5.7）依赖 | 商品管理所有接口需要 admin JWT + ADMIN 角色校验 |
| 被「B端-分类管理」（PRD §5.8）依赖 | 分类管理所有接口需要 admin JWT + ADMIN 角色校验 |
| 被「B端-订单管理」（PRD §5.9）依赖 | 订单管理所有接口需要 admin JWT + ADMIN 角色校验 |
| 依赖已有「t_user 表」 | 管理员账号复用 t_user 表，通过 `role='ADMIN'` 区分 |
| 依赖已有「JwtUtil」 | 需增强 JWT 签发逻辑，加入 role claim |
| 关联已有「AuthInterceptor」 | 需扩展拦截路径到 `/admin/**` 并增加角色校验 |

> **当前状态**：B端商品管理、分类管理、订单管理的接口暂未启用权限拦截，前端无登录页。本模块实现后需**回填**到已有三个功能点的接口上。

---

## 2. 功能归属

| 维度 | 结论 |
|------|------|
| **前台/后台** | **纯后台功能（B端管理后台）** |
| **前端子应用** | `frontend/admin/`（独立管理端 SPA，端口 5174） |
| **后端包** | 新建 `AdminUserController` + `AdminUserService`，增强 `JwtUtil` + `AuthInterceptor` |

---

## 3. 功能流程与页面路由

### 3.1 整体路由规划（含已有页面）

```
/login                 → 登录页（本期新增，未登录时强制跳转）
/products              → 商品管理列表页（已有）
/categories            → 分类管理（已有）
/orders                → 订单管理（已有）
/order/:id             → 订单详情（已有）
/account               → 修改密码页（本期新增，从 disabled 变为可用）
```

> 登录页路由 `/login` 独立于主布局（侧边栏+顶栏），仅显示居中卡片。

### 3.2 三个核心流程

#### 流程 A：管理员登录（首次访问 / 登出后重新登录）

```
管理员访问后台任意 URL
  → 路由守卫检查 localStorage 中是否有 adminToken
  → 无 token 或 token 过期 → 跳转 /login
  → /login 页面渲染"欢迎登录/后台管理中心"居中卡片
  → 输入账号、密码
  → 点击「登录」
  → 前端 POST /api/admin/user/login { account, password }
  → 后端校验：
      1. 账号是否存在且 role='ADMIN'
      2. 账号是否被锁定（lockedUntil > now）
      3. 账号是否被禁用（status=0）
      4. 密码是否匹配（BCrypt.checkpw）
  → 成功：
      - 返回 { token, adminInfo: { nickname, account } }
      - 前端存储 token 到 localStorage，存储管理员信息到 store
      - 跳转 /products（默认首页）
      - 登录失败计数归零
  → 失败：
      - loginFailCount +1
      - 如果 loginFailCount >= 5：设置 lockedUntil = now + 15分钟，返回"账号已锁定，请15分钟后再试"
      - 否则返回"账号或密码错误，还剩 N 次尝试机会"
```

#### 流程 B：修改密码

```
已登录管理员点击侧边栏「🔐 修改密码」
  → 路由 /account
  → 渲染居中卡片页面"修改密码"
  → 三个输入框：原密码 / 新密码 / 确认新密码
  → 输入并点击「确认修改」
  → 前端校验：
      1. 原密码不能为空
      2. 新密码长度 6-20 位，含字母+数字
      3. 两次新密码一致
  → POST /api/admin/user/change-password { oldPassword, newPassword, confirmPassword }
  → 成功：
      - 后端通过 JWT 获取当前登录管理员 ID
      - 校验原密码正确
      - 新密码 BCrypt 加密后更新
      - 更新 passwordUpdatedAt 时间
      - 返回"密码修改成功，请重新登录"
      - 前端清除 token，跳转 /login
  → 失败：
      - 原密码不正确 → "原密码不正确"
      - 新密码与确认密码不一致 → "两次输入的新密码不一致"
      - 新密码不符合强度要求 → 对应提示
```

#### 流程 C：退出登录

```
点击右侧顶部栏或侧边栏底部的「退出」按钮
  → 前端清除 localStorage 中的 token
  → 跳转 /login
  → 后端无需特殊处理（JWT 无状态）
```

---

## 4. 页面、交互、状态、异常提示

### 4.1 登录页布局（独立于主布局）

```
┌──────────────────────────────────────────────────────┐
│                                                      │
│         ┌─────────────────────────────────────┐      │
│         │                                     │      │
│         │   🍃                                │      │
│         │   欢迎登录                           │      │
│         │   后台管理中心                       │      │
│         │                                     │      │
│         │   ┌─────────────────────────┐       │      │
│         │   │ 👤 账号                  │       │      │
│         │   └─────────────────────────┘       │      │
│         │   ┌─────────────────────────┐       │      │
│         │   │ 🔒 密码                  │       │      │
│         │   └─────────────────────────┘       │      │
│         │                                     │      │
│         │   ┌─────────────────────────┐       │      │
│         │   │       登  录              │       │      │
│         │   └─────────────────────────┘       │      │
│         │                                     │      │
│         └─────────────────────────────────────┘      │
│                                                      │
│              邻鲜优选后台管理系统 V4.0                  │
└──────────────────────────────────────────────────────┘
```

- 整体：全屏居中布局，背景为 `#f0f5f8` 浅灰蓝。
- 登录卡片：白色圆角卡片 420×380px，居中。顶部品牌图标+标题文案；中间两行输入框（账号人形图标、密码锁形图标）；底部绿色主按钮「登录」全宽。
- 卡片底部：灰色小字版本号。

### 4.2 修改密码页布局（侧边栏布局内）

```
┌──────────────────────────────────────────────┐
│ 左侧导航 (220px)           │ 右侧内容区        │
│                            │                   │
│ 📦 商品管理                │ 面包屑：🔐 | 修改密码  │
│ 📂 分类管理                │                   │
│ 📋 订单管理                │    ┌─────────────────┐  │
│ 🔐 修改密码 ← active       │    │  修改密码        │  │
│                            │    │                 │  │
│                            │    │ 原密码 [      ] │  │
│                            │    │ 新密码 [      ] │  │
│                            │    │ 确认密码 [    ] │  │
│                            │    │                 │  │
│                            │    │  [确认修改]     │  │
│                            │    └─────────────────┘  │
│ [陈] 陈姐 · 管理员  退出    │                   │
└──────────────────────────────────────────────┘
```

- 密码卡片：白色圆角卡片 480px 宽，页面内居中。卡片标题「修改密码」；纵向排列三个输入框（均为 type="password"）；底部「确认修改」主按钮。
- 增加「退出登录」入口：侧边栏底部用户信息区域旁增加退出按钮。

### 4.3 输入框与校验规则

#### 登录表单

| 字段 | 类型 | 必填 | 校验规则 | 异常提示 |
|------|------|------|----------|----------|
| 账号 | 文本 | ✅ | 不能为空 | "请输入账号" |
| 密码 | 密码 | ✅ | 不能为空 | "请输入密码" |

#### 修改密码表单

| 字段 | 类型 | 必填 | 校验规则 | 异常提示 |
|------|------|------|----------|----------|
| 原密码 | 密码 | ✅ | 不能为空 | "请输入原密码" |
| 新密码 | 密码 | ✅ | 6-20 位，必须同时包含字母和数字 | "密码长度 6-20 位，需包含字母和数字" |
| 确认新密码 | 密码 | ✅ | 必须与新密码一致 | "两次输入的新密码不一致" |

> **密码强度规则说明**：长度 6-20 位，必须同时包含大写或小写字母 + 数字。不允许纯数字或纯字母，不强制要求特殊字符（降低管理员记忆负担）。

### 4.4 各状态表现

| 状态 / 场景 | 表现 |
|-------------|------|
| **未登录** | 访问任意 `/products`、`/orders` 等路由 → 跳转 `/login` |
| **登录成功** | token 写入 localStorage → 跳转 `/products` → 侧边栏底部显示管理员昵称 |
| **登录中（按钮 loading）** | 按钮显示 loading 图标 + "登录中..."，输入框 disabled |
| **登录失败（账号或密码错误）** | 按钮上方显示红色提示"账号或密码错误，还剩 N 次机会"，输入框清空密码 |
| **账号被锁定** | 红色提示"账号已被锁定，请 14 分 32 秒后再试"（倒计时） |
| **账号被禁用** | 红色提示"该账号已被禁用，请联系系统管理员" |
| **Token 过期（操作中）** | 任一 admin 接口返回 401 → 清除 token → 跳转 /login → toast"登录已过期，请重新登录" |
| **修改密码成功** | toast"密码修改成功，请重新登录" → 清除 token → 1 秒后跳转 /login |
| **修改密码-原密码错误** | 原密码输入框下方红字提示"原密码不正确" |
| **修改密码-两次不一致** | 确认密码输入框下方红字提示"两次输入的新密码不一致" |

### 4.5 异常提示

| 异常场景 | 提示文案 | 处理方式 |
|----------|----------|----------|
| 账号为空 | "请输入账号" | 阻止提交，输入框标红 |
| 密码为空（登录） | "请输入密码" | 阻止提交，输入框标红 |
| 账号或密码错误 | "账号或密码错误，还剩 4 次尝试机会" | 不跳转，输入框清空密码 |
| 第 5 次失败 | "账号已被锁定，请 15 分钟后再试" | 不跳转，按钮保持 disabled 15 分钟 |
| 锁定中尝试登录 | "账号已被锁定，请 X 分 X 秒后再试" | 阻止提交，显示剩余时间倒计时 |
| 账号被禁用 | "该账号已被禁用，请联系系统管理员" | 阻止提交 |
| 账号不存在 / 非管理员 | "账号或密码错误"（与密码错误同提示，不区分以增强安全性） | 阻止提交 |
| 原密码为空（改密） | "请输入原密码" | 阻止提交，标红 |
| 新密码不符合强度 | "密码长度 6-20 位，需包含字母和数字" | 阻止提交，标红 |
| 新密码与确认不一致 | "两次输入的新密码不一致" | 阻止提交，标红确认密码框 |
| 原密码错误（改密） | "原密码不正确" | 阻止提交，标红原密码框 |
| 网络异常 | "网络异常，请稍后重试" | 不跳转，保留已输入内容 |
| 服务器 500 | "服务器错误，请稍后重试" | 同上 |
| 连续点击登录/修改按钮 | 按钮 loading 态 + disabled | 防重复提交 |
| 新密码与旧密码相同 | "新密码不能与旧密码相同" | 阻止提交 |

---

## 5. 概念、数据变化、接口草案、前后端协作边界

### 5.1 核心概念

| 概念 | 说明 |
|------|------|
| **管理员角色** | `t_user.role = 'ADMIN'` 标识管理员，与 C 端 CONSUMER、核销端 VERIFIER 区分。预设管理员通过 SQL 脚本初始化。 |
| **JWT Token** | 无状态认证凭证，签发时包含 `userId`、`account`、`role` 三个 claim。B 端有效期 2 小时（C 端 7 天），超时后需重新登录。 |
| **登录失败锁定** | `loginFailCount` 记录连续失败次数，登录成功后归零。达到 5 次时设置 `lockedUntil = now + 15分钟`，期间不可登录。锁定到期后自动解除（不归零计数，但用户再次尝试失败时若已过期则重新计数）。 |
| **密码强度规则** | 长度 6-20 位，必须同时包含字母和数字。不强制要求大小写和特殊字符。 |
| **退出登录** | 前端清除 token 即为退出，后端不做服务端 session 记录。JWT 本身的过期时间由签发时的 `exp` 控制。 |

### 5.2 数据变化（数据库变更）

#### 5.2.1 t_user 表新增 3 列

```sql
ALTER TABLE t_user
  ADD COLUMN login_fail_count  INT       NOT NULL DEFAULT 0  COMMENT '登录失败计数，成功后归零' AFTER login_ip,
  ADD COLUMN locked_until      DATETIME  DEFAULT NULL        COMMENT '锁定截止时间，NULL 表示未锁定' AFTER login_fail_count,
  ADD COLUMN password_updated_at DATETIME DEFAULT NULL       COMMENT '密码最近修改时间' AFTER locked_until;
```

#### 5.2.2 UserEntity 新增 3 个字段

```java
private Integer loginFailCount;    // 登录失败计数
private LocalDateTime lockedUntil; // 锁定截止时间
private LocalDateTime passwordUpdatedAt; // 密码最近修改时间
```

#### 5.2.3 预设管理员账号 SQL

```sql
-- 预设管理员：admin / admin123
INSERT INTO t_user (account, password, nickname, role, status, create_time)
VALUES ('admin', '$2a$10$...', '陈姐', 'ADMIN', 1, NOW())
ON DUPLICATE KEY UPDATE role = 'ADMIN';
```

> `$2a$10$...` 为 BCrypt 加密后的 `admin123`，实际部署时通过初始化脚本或数据库种子工具生成。

### 5.3 接口草案

> 基础路径：`/api/admin/user`

| # | Method | 路径 | 说明 | 是否需要认证 | Request | Response |
|---|--------|------|------|-------------|---------|----------|
| 1 | `POST` | `/admin/user/login` | 管理员登录 | ❌ 否（公开） | JSON Body: `AdminLoginRequest` | `Result<AdminLoginVO>` |
| 2 | `POST` | `/admin/user/change-password` | 修改密码 | ✅ 是（需 JWT + ADMIN role） | JSON Body: `ChangePasswordRequest` | `Result<Void>` |
| 3 | `GET` | `/admin/user/current` | 获取当前管理员信息 | ✅ 是（需 JWT + ADMIN role） | - | `Result<AdminInfoVO>` |

#### 接口 1：管理员登录

**请求**：`POST /api/admin/user/login`

```json
{
  "account": "admin",
  "password": "admin123"
}
```

**成功响应**：
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "adminInfo": {
      "userId": 1,
      "account": "admin",
      "nickname": "陈姐"
    },
    "expireAt": "2026-07-17T16:00:00"
  }
}
```

**失败响应-账号或密码错误**：
```json
{
  "code": 400,
  "message": "账号或密码错误，还剩 4 次尝试机会"
}
```

**失败响应-账号已锁定**：
```json
{
  "code": 400,
  "message": "账号已被锁定，请 14 分 32 秒后再试",
  "data": {
    "lockedUntil": "2026-07-17T15:14:32"
  }
}
```

**失败响应-账号被禁用**：
```json
{
  "code": 400,
  "message": "该账号已被禁用，请联系系统管理员"
}
```

#### 接口 2：修改密码

**请求**：`POST /api/admin/user/change-password`  
**Header**：`Authorization: Bearer <admin_token>`

```json
{
  "oldPassword": "admin123",
  "newPassword": "newPass456",
  "confirmPassword": "newPass456"
}
```

**成功响应**：
```json
{
  "code": 200,
  "message": "密码修改成功，请重新登录"
}
```

**失败响应-原密码不正确**：
```json
{
  "code": 400,
  "message": "原密码不正确"
}
```

**失败响应-新密码与旧密码相同**：
```json
{
  "code": 400,
  "message": "新密码不能与旧密码相同"
}
```

#### 接口 3：获取当前管理员信息

**请求**：`GET /api/admin/user/current`  
**Header**：`Authorization: Bearer <admin_token>`

**成功响应**：
```json
{
  "code": 200,
  "data": {
    "userId": 1,
    "account": "admin",
    "nickname": "陈姐",
    "role": "ADMIN"
  }
}
```

### 5.4 认证基础设施扩展

#### 5.4.1 JwtUtil 增强（签发时加入 role claim）

```java
// 原有签名（仅用于 C 端）
public String generateToken(Long userId, String account) {
    // 保持不变，默认 role=CONSUMER
}

// 新增重载（用于 B 端 / 核销端）
public String generateToken(Long userId, String account, String role) {
    return Jwts.builder()
            .setSubject(String.valueOf(userId))
            .claim("account", account)
            .claim("role", role)          // ← 新增
            .setIssuedAt(new Date())
            .setExpiration(new Date(now.getTime() + 2 * 3600 * 1000)) // B端 2 小时
            .signWith(getKey())
            .compact();
}
```

#### 5.4.2 AuthInterceptor 增强（角色校验）

```java
// 新增：从 JWT 中提取 role
String role = (String) claims.get("role");

// 对 /admin/** 路径校验 role == "ADMIN"
if (requestURI.startsWith("/admin/")) {
    if (!"ADMIN".equals(role)) {
        response.setStatus(403);
        return false;
    }
}
```

#### 5.4.3 WebMvcConfig 拦截路径扩展

```java
registry.addInterceptor(authInterceptor)
    // C 端路径（已有）
    .addPathPatterns("/user/profile", "/user/bind", "/user/check",
            "/favorite/**", "/order/**")
    // B 端路径（新增）
    .addPathPatterns("/admin/**")
    // 排除公开接口
    .excludePathPatterns("/user/register", "/user/login",
            "/admin/user/login");  // ← 管理员登录不需认证
```

### 5.5 前后端协作边界

| 层 | 负责内容 | 本项目现状 |
|----|----------|-----------|
| **前端 admin 路由** | 路由守卫（beforeEach 检查 token）、/login、/account 路由注册 | ⚠️ 路由已建，但登录页不存在、account 路由被注释、无守卫 |
| **前端 admin 页面** | 登录页（`LoginPage.vue`）、修改密码页（`AccountPage.vue`） | ❌ 完全不存在 |
| **前端 admin store** | `stores/adminAuth.ts` 管理 token + 管理员信息 + 登录/退出 action | ❌ 不存在，C 端有 `auth.ts` 可参考 |
| **前端 admin API 层** | `api/adminUser.ts` 封装 3 个接口请求 | ❌ 不存在 |
| **前端 admin App.vue** | 侧边栏「🔐 修改密码」移除 `disabled: true`；底部增加退出按钮 | ⚠️ 菜单项已存在但 disabled |
| **前端 request.ts** | Axios 拦截器自动携带 `Authorization: Bearer <token>`，401 时跳转 /login | ⚠️ request.ts 已存在但无 token 逻辑 |
| **后端 Controller** | `AdminUserController` 3 个接口 | ❌ 完全不存在 |
| **后端 Service** | `AdminUserService` / `AdminUserServiceImpl` 登录+改密业务逻辑 | ❌ 不存在 |
| **后端 JwtUtil** | 增加 `generateToken(userId, account, role)` 重载 + `getRole(token)` 方法 | ⚠️ 缺少 role claim |
| **后端 AuthInterceptor** | 增加 `/admin/**` 路径 + ADMIN 角色校验逻辑 | ⚠️ 不支持 role 校验 |
| **后端 WebMvcConfig** | 拦截路径新增 `/admin/**`，排除 `/admin/user/login` | ⚠️ 未配置 admin 路径 |
| **后端 Entity** | `UserEntity` 新增 3 字段 | ⚠️ 字段缺失 |
| **数据库** | `t_user` 新增 3 列 + 预设管理员种子数据 | ⚠️ 需执行 ALTER TABLE + INSERT |

---

## 6. 验收条件

### 6.1 成功路径（Happy Path）

| # | 场景 | Given | When | Then |
|---|------|-------|------|------|
| AC-1 | 首次访问后台 | 管理员未登录，浏览器无 token | 访问 `/products` | 自动跳转 `/login`，显示登录页卡片 |
| AC-2 | 管理员登录成功 | 在登录页输入正确账号 `admin` 和密码 `admin123` | 点击「登录」 | 跳转 `/products`，侧边栏底部显示"陈姐 · 管理员"，loginFailCount 归零 |
| AC-3 | 登录后各页面可访问 | 已登录，localStorage 有有效 token | 依次访问 `/products`、`/categories`、`/orders`、`/account` | 每个页面正常渲染，接口正常返回数据 |
| AC-4 | 修改密码成功 | 已登录，进入 `/account` 页，填写正确原密码 + 符合规则的新密码 + 确认密码一致 | 点击「确认修改」 | toast"密码修改成功，请重新登录"，清除 token，跳转 `/login` |
| AC-5 | 退出登录 | 已登录 | 点击侧边栏「退出」按钮 | 清除 token，跳转 `/login` |
| AC-6 | Token 过期后重新登录 | 已登录，token 过期 | 操作任意 admin 接口（如查看商品列表） | 接口返回 401，跳转 `/login`，toast"登录已过期，请重新登录" |
| AC-7 | 登录失败后再次成功 | 之前失败了 3 次 | 第 4 次输入正确密码 | 登录成功，failCount 归零 |
| AC-8 | 锁定到期后登录 | 账号被锁定 15 分钟后 | 锁定时间已过，输入正确密码 | 登录成功（需确认：锁定到期后 failCount 应重置为 0，还是保留？——建议重置为 0） |

### 6.2 失败路径（Error Path）

| # | 场景 | Given | When | Then |
|---|------|-------|------|------|
| AC-9 | 账号为空 | 登录页 | 账号为空，点击「登录」 | 账号框标红，提示"请输入账号"，阻止提交 |
| AC-10 | 密码为空 | 登录页 | 密码为空，点击「登录」 | 密码框标红，提示"请输入密码"，阻止提交 |
| AC-11 | 账号密码错误（第 1-4 次） | 账号正确但密码错误 | 点击「登录」 | 提示"账号或密码错误，还剩 N 次尝试机会"，failCount +1 |
| AC-12 | 第 5 次登录失败 | 已连续失败 4 次 | 再次输入错误密码 | 提示"账号已被锁定，请 15 分钟后再试"，lockedUntil 设置为 now+15分钟 |
| AC-13 | 锁定中尝试登录 | 账号已锁定，lockedUntil 未到 | 输入正确密码，点击「登录」 | 提示"账号已被锁定，请 X 分 X 秒后再试"，阻止提交 |
| AC-14 | 账号被禁用 | 管理员 status=0 | 输入正确密码，点击「登录」 | 提示"该账号已被禁用，请联系系统管理员" |
| AC-15 | 非管理员账号登录 | C 端用户账号 role=CONSUMER | 在登录页输入消费者账号 | 提示"账号或密码错误"（不区分角色以增强安全性） |
| AC-16 | 原密码为空（改密） | 已登录 /account 页 | 原密码为空，点击「确认修改」 | 原密码框标红，提示"请输入原密码"，阻止提交 |
| AC-17 | 原密码错误（改密） | 已登录 /account 页 | 输入错误的原密码 | 提示"原密码不正确"，阻止提交 |
| AC-18 | 新密码不符合强度 | 已登录 /account 页 | 新密码为纯数字"123456" | 提示"密码长度 6-20 位，需包含字母和数字"，阻止提交 |
| AC-19 | 两次新密码不一致 | 已登录 /account 页 | 新密码"pass123"，确认密码"pass456" | 确认密码框标红，提示"两次输入的新密码不一致"，阻止提交 |
| AC-20 | 新密码与旧密码相同 | 已登录 /account 页 | 新密码与旧密码完全一致 | 提示"新密码不能与旧密码相同"，阻止提交 |
| AC-21 | 修改密码时 token 过期 | 已登录但 token 已过期 | 点击「确认修改」 | 接口返回 401，跳转 /login |
| AC-22 | 网络异常 | 点击登录/修改 | 网络断开 | toast"网络异常，请稍后重试"，按钮恢复可点击态 |

### 6.3 边界情况（Edge Cases）

| # | 场景 | 预期行为 |
|---|------|----------|
| AC-23 | 登录中关闭浏览器再打开 | localStorage token 有效 → 直接进入后台；token 过期 → 跳转 /login |
| AC-24 | 登录失败计数跨天 | 即使过了一天，失败计数不清零（仍锁定等到期后才重置），以 lockedUntil 为准 |
| AC-25 | 多个 Tab 同时登录 | 各自独立持有 token，互不影响 |
| AC-26 | 密码含特殊字符 | `!@#$%^&*()` 等需正常支持，用于 BCrypt 加密和校验 |
| AC-27 | 修改密码时浏览器回退 | 返回后仍在 /account 页面，按钮不处于 loading 态 |
| AC-28 | 登录按钮连点 | 第一次点击后按钮进入 loading 态并 disabled，防止重复提交 |
| AC-29 | 账号含前后空格 | 前端 `trim()` 处理后再发送 |
| AC-30 | 锁定剩余时间倒计时 | 登录页锁定提示中显示动态倒计时（X 分 X 秒），过期后自动允许再次提交 |
| AC-31 | BCrypt 密码升级 | 初始密码用 BCrypt 存储，后续如果 BCrypt cost 因子调整，登录成功后自动 rehash |

---

## 7. 实现清单与预估

### 7.1 数据库变更（1 项）

| # | 文件 | 操作 | 说明 |
|---|------|------|------|
| 1 | `env/migration/add_admin_account_fields.sql` | **新建** | ALTER TABLE t_user 新增 3 列 + INSERT 预设管理员 |

### 7.2 后端实现清单（10 个变更）

| # | 文件 | 操作 | 说明 |
|---|------|------|------|
| 1 | `entity/UserEntity.java` | **修改** | 新增 loginFailCount / lockedUntil / passwordUpdatedAt 字段 |
| 2 | `util/JwtUtil.java` | **修改** | 新增 `generateToken(userId, account, role)` 重载 + `getRole(token)` 方法；B 端 token 有效期 2 小时 |
| 3 | `dto/AdminLoginRequest.java` | **新建** | 登录请求体 `{ account, password }`，含 `@NotBlank` 校验 |
| 4 | `dto/ChangePasswordRequest.java` | **新建** | 改密请求体 `{ oldPassword, newPassword, confirmPassword }`，含校验 |
| 5 | `vo/AdminLoginVO.java` | **新建** | 登录响应 `{ token, adminInfo: {userId, account, nickname}, expireAt }` |
| 6 | `vo/AdminInfoVO.java` | **新建** | 管理员信息 `{ userId, account, nickname, role }` |
| 7 | `service/AdminUserService.java` | **新建** | 接口定义：login / changePassword / getCurrentAdmin |
| 8 | `service/impl/AdminUserServiceImpl.java` | **新建** | 登录（含失败计数+锁定逻辑）+改密（原密码校验+强度规则+BCrypt更新） |
| 9 | `controller/AdminUserController.java` | **新建** | 3 个管理接口 |
| 10 | `interceptor/AuthInterceptor.java` | **修改** | 增加 `/admin/**` 路径 + ADMIN 角色校验逻辑 |
| 11 | `config/WebMvcConfig.java` | **修改** | 拦截路径新增 `/admin/**`，排除 `/admin/user/login` |

### 7.3 前端 admin 实现清单（8 个变更）

| # | 文件 | 操作 | 说明 |
|---|------|------|------|
| 1 | `src/stores/adminAuth.ts` | **新建** | Pinia store：token 持久化到 localStorage、login/logout/getCurrentAdmin action、isLoggedIn getter |
| 2 | `src/api/adminUser.ts` | **新建** | `adminLogin()`、`changePassword()`、`getCurrentAdmin()` 3 个 API 方法 |
| 3 | `src/types/adminUser.ts` | **新建** | `AdminLoginRequest`、`ChangePasswordRequest`、`AdminLoginVO`、`AdminInfo` 等类型定义 |
| 4 | `src/views/LoginPage.vue` | **新建** | 登录页（独立布局，不含侧边栏），居中卡片 + 表单 + 错误提示 + 锁定倒计时 |
| 5 | `src/views/AccountPage.vue` | **新建** | 修改密码页（侧边栏内），居中卡片 + 三个密码输入框 + 前端校验 |
| 6 | `src/router/index.ts` | **修改** | 新增 `/login` 路由 + 取消 `/account` 注释；新增 `beforeEach` 路由守卫 |
| 7 | `src/App.vue` | **修改** | 侧边栏「🔐 修改密码」移除 `disabled: true`；底部增加退出按钮（调用 store.logout） |
| 8 | `src/api/request.ts` | **修改** | Axios 请求拦截器自动携带 `Authorization: Bearer <token>`；响应拦截器 401 → 清除 token → 跳转 /login |

### 7.4 已有功能点回填（3 项）

| # | 影响范围 | 操作 | 说明 |
|---|------|------|------|
| 1 | B端-商品管理所有接口 | **已有**，无需修改 | 拦截器生效后自动受 admin 角色保护 |
| 2 | B端-分类管理所有接口 | **已有**，无需修改 | 同上 |
| 3 | B端-订单管理所有接口 | **已有**，无需修改 | 同上 |

> 注意：WebMvcConfig 中 `/admin/**` 路径拦截生效后，已有三个功能点的接口（路径均为 `/admin/product/**`、`/admin/category/**`、`/admin/order/**`）将自动需要 JWT + ADMIN 角色。前端只要在 request.ts 拦截器中正确携带 token，无需修改各页面的 API 调用代码。

### 7.5 预估工时

| 模块 | 内容 | 预估 |
|------|------|------|
| 数据库 | ALTER TABLE + 种子数据 | 0.25 人天 |
| 后端 | Entity/DTO/VO + Service + Controller + JWT增强 + 拦截器扩展 | 2 人天 |
| 前端 | Store + API层 + 登录页 + 修改密码页 + 路由守卫 + App.vue调整 + request.ts增强 | 2 人天 |
| 已有功能回填验证 | 确认三个已有功能的接口在新拦截器下正常工作 | 0.25 人天 |
| 联调 | 前后端联调 + 异常场景 + 锁定倒计时 + 边界测试 | 0.5 人天 |
| **总计** | | **约 5 人天** |

---

## 附录 A：与 v3 原型的差异对齐

| 原型中有但 PRD 明确的功能 | 实现策略 |
|--------------------------|----------|
| 登录页左侧大幅插画背景 | **本期不做**：原型中登录页左侧有插画区域，简化为纯色背景+居中卡片，降低实现成本 |
| 后台顶部标题栏（系统名称+版本号+设置入口+退出） | **简化**：侧边栏顶部已有品牌信息；设置入口本期省略；退出改为侧边栏底部按钮 |
| 二级菜单展开收起 | **本期不做**：B 端菜单目前 4 项（商品/分类/订单/账号），无需二级菜单 |
| 登录页"记住我"功能 | **本期不做**：PRD 未提及，后续如有需求再加 |

---

## 附录 B：与其他功能点的接口约定

| 被依赖功能 | 对账号管理的接口要求 |
|-----------|---------------------|
| 「B端-商品管理」§5.7 | 所有商品管理接口需要 `Authorization: Bearer <admin_token>` 头，角色必须为 ADMIN |
| 「B端-分类管理」§5.8 | 所有分类管理接口需要同上认证 |
| 「B端-订单管理」§5.9 | 所有订单管理接口需要同上认证 |
| 「C端-注册登录」§5.1 | 与 C 端共享 `t_user` 表，通过 `role` 字段区分。C 端登录失败计数和锁定逻辑保持独立（C 端锁定逻辑后续可复用 B 端实现） |

### 接口认证约定（供其他功能点开发者参考）

```
请求头：Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

后端 `AuthInterceptor` 会自动：
1. 校验 token 有效性（签名+过期）
2. 对 `/admin/**` 路径校验 token 中 `role` claim 必须为 `"ADMIN"`
3. 将 `userId` 注入 `request.setAttribute("userId", ...)`

前端仅需在 `api/request.ts` 请求拦截器中添加：
```typescript
config.headers.Authorization = `Bearer ${localStorage.getItem('adminToken')}`
```

---

## 附录 C：安全设计说明

| 安全措施 | 实现方式 |
|----------|----------|
| 密码存储 | BCrypt 不可逆加密，同一密码每次产生不同密文 |
| 登录锁定 | 5 次失败 → 15 分钟锁定，防止暴力破解 |
| 锁定计数器 | 成功登录后归零；锁定到期后归零；不跨攻击者 |
| 错误信息模糊 | 不区分"账号不存在"和"密码错误"，统一提示"账号或密码错误" |
| 密码传输 | 前端明文传输（依赖 HTTPS），后端 BCrypt 校验 |
| Token 有效期 | B 端 2 小时（考虑安全性 > 便利性），C 端 7 天 |
| 改密后强制重登 | 修改密码成功后清除 token，防止旧 token 继续使用 |
| 防止新密码与旧密码相同 | 后端校验，防止管理员"换回"旧密码 |
