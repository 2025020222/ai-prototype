# 功能点 Ready 文档：C端-我的收藏与个人中心

> 对应 PRD §5.6 | 原型参考：`consumer-v3.html` #mine / #favlist / #profile 页面  
> 编写日期：2026-07-17 | 版本：V1.0

---

## 一、功能标题 / 功能说明

**功能标题**：C端「我的收藏与个人中心」

**功能说明**：
本模块承载消费者在「我的」页聚合查看个人信息与余额、快捷跳转高频入口（待付款订单 / 我的收藏），以及在独立子页中管理收藏商品、维护个人资料（头像、昵称、性别、姓名绑定、手机号绑定）。它是 C 端用户个人资产的统一入口。

本模块包含 **3 个子页面**：
- **「我的」主页**（底部 Tab 导航第三项）：信息卡片 + 快捷入口 + 个人资料/登录入口
- **「我的收藏」列表页**：已收藏商品的列表、取消收藏、去购买
- **「个人资料」页**：头像、昵称、性别、姓名绑定状态、手机号绑定状态、更新信息

---

## 二、功能归属

| 归属 | 说明 |
|------|------|
| **前台功能（C端）** | ✅ 全部页面、交互、状态均由 C 端小程序/Web 承载 |

后台管理系统不涉及此模块的任何配置或管理操作。

---

## 三、功能流程

### 3.1 「我的」主页入口与快捷跳转

```
用户点击底部 Tab [我的]
  → 系统加载「我的」页
  → 顶部展示：头像（首字） + 昵称 + 账户余额
  → 中部 2 宫格快捷入口：
      [待付款] ← 点击跳转「我的订单」页（默认筛选"待付款"Tab）
      [我的收藏] ← 点击跳转「我的收藏」列表页
  → 底部按钮：
      [个人资料] ← 点击跳转「个人资料」页
      [登录/注册]（未登录）/ [切换账号]（已登录）← 点击跳转登录页
```

### 3.2 收藏全流程

```
【收藏商品】
用户进入商品详情页 → 点击底部栏 [☆] 收藏图标
  → 系统 POST /favorite/add，写入 t_favorite
  → 成功：图标变为实心 ★（金色），Toast "已加入收藏"
  → 失败：图标不变，Toast 错误原因（如"请先登录"/网络异常）

【取消收藏（列表页）】
用户进入「我的收藏」页 → 点击某商品的 ★ 星标
  → 系统 POST /favorite/remove，删除 t_favorite 记录
  → 成功：该商品从列表移除（列表实时刷新），Toast "已取消收藏"
  → 失败：商品不移除，Toast 错误原因

【取消收藏（详情页）】
用户进入商品详情页 → 点击已高亮的 ★ 图标
  → 同上述取消逻辑，图标恢复空心 ☆

【收藏列表】
用户进入「我的收藏」页 → 系统 GET /favorite/list 获取当前用户所有收藏
  → 成功：渲染商品卡片列表（图、标题、价格、去购买按钮、★星标）
  → 列表为空：展示空状态"暂无收藏商品，去逛逛吧"

【去购买】
用户点击收藏列表中的 [去购买] 按钮
  → 系统跳转该商品的商品详情页（复用 navigateTo('detail', id)）
```

### 3.3 个人资料管理流程

```
【查看个人资料】
用户点击「我的」页 [个人资料] → GET /user/profile
  → 成功：渲染列表——头像、昵称、性别、姓名（已绑定值/未绑定→箭头）、手机号（脱敏/未绑定→箭头）
  → 失败：Toast "加载失败，请重试"

【修改昵称】
用户点击 [昵称] 行 → 弹出输入框（预填当前值）→ 确认
  → PUT /user/profile { nickname }
  → 成功：列表刷新，Toast "信息更新成功"
  → 失败：Toast 错误原因

【修改性别】
用户点击 [性别] 行 → 弹出 ActionSheet（男/女/未知）→ 选择
  → PUT /user/profile { gender }
  → 成功：列表刷新，Toast "信息更新成功"

【绑定姓名】
用户点击 [姓名] 行（状态："未绑定"）→ 弹出输入框 → 输入姓名 → 确认
  → PUT /user/bind { type: "realName", value }
  → 成功：列表刷新为"已绑定：张三"，Toast "绑定成功"
  → 失败：Toast 错误原因
  （已绑定时不可再次点击，不展示箭头）

【绑定手机号】
用户点击 [手机号] 行（状态："未绑定"）→ 弹出输入框 → 输入11位手机号 → 确认
  → PUT /user/bind { type: "phone", value }
  → 前端先校验正则 ^1[3-9]\d{9}$
  → 成功：列表刷新为"已绑定：138****5678"，Toast "绑定成功"
  → 失败：Toast 错误原因

【一键更新信息】
用户点击底部 [更新信息] 按钮（暂不独立请求，仅作为 Profile 中修改字段后的保存确认）
  → 前端行为：若有修改中字段，统一提交；若无修改，直接 Toast "信息已是最新"
  （具体实现可由前端决定是否拆为逐字段保存或统一提交）
```

### 3.4 未登录访问保护

```
未登录用户访问「我的收藏」或「个人资料」：
  → 系统检测无有效 token（AuthStore.isLoggedIn === false）
  → 路由守卫拦截，redirect 到登录页
  → 登录成功后回跳原目标页
```

---

## 四、页面、交互、状态、异常提示

### 4.1 「我的」主页

| 元素 | 描述 |
|------|------|
| 顶部导航栏 | 绿色渐变背景，居中标题「我的」 |
| 个人信息卡片 | 白色圆角卡片：左侧圆形头像（显示昵称首字，默认 👤）、中间昵称 + "账户余额: ¥xx.xx"、预留右侧联系图标位 |
| 快捷入口 | 2 宫格：📋「待付款」、⭐「我的收藏」，白色圆角卡片，hover 上浮阴影 |
| 底部按钮 | 绿色实心 [个人资料]、白色描边 [登录/注册]（已登录→"切换账号"） |

**交互行为**：
- 进入页面时调用 `updateMinePage()` 刷新头像/昵称/余额
- 余额数值从 `AuthStore.balance` 读取（登录时存入）
- 未登录时昵称显示"邻鲜用户"，头像显示"👤"

### 4.2 「我的收藏」列表页

| 元素 | 描述 |
|------|------|
| 导航栏 | 绿色渐变 + 左侧 ← 返回箭头（回到「我的」页）+ 标题「我的收藏」 |
| 列表项 | 左图（70×70 圆角）+ 中间商品名（14px 加粗）+ 价格（16px 红色加粗）+ 右侧绿色 [去购买] 按钮 + 金色 ★ 星标 |
| 空状态 | 居中展示 ⭐ 图标 + "暂无收藏商品，去逛逛吧" |

**交互行为**：
- 点击整个商品行 → 无跳转（仅按钮区域可操作）
- 点击 [去购买] → 跳转商品详情页
- 点击 ★ 星标 → 取消收藏（无二次确认，直接移除+Toast）

**异常状态**：
- 网络请求失败 → 保留上一次成功渲染的列表，Toast "网络异常，请稍后重试"
- 商品已下架/库存为 0 → [去购买] 按钮仍可跳转，由商品详情页处理售罄逻辑

### 4.3 「个人资料」页

| 元素 | 描述 |
|------|------|
| 导航栏 | 绿色渐变 + 左侧 ← 返回箭头（回到「我的」页）+ 标题「个人资料」 |
| 列表 | 白色圆角列表容器，每行：15px 左侧标签 + 右侧值/状态 + › 箭头 |
| 字段 | 头像（圆形缩略图 40px）、昵称、性别、姓名、手机号 |
| 底部按钮 | 绿色圆角 [更新信息] |

**字段状态矩阵**：

| 字段 | 未绑定/未设置 | 已绑定/已设置 | 可否点击 |
|------|-------------|-------------|---------|
| 头像 | 显示默认首字头像 | 显示用户头像图片 | ✅ 点击弹图片选择 |
| 昵称 | 显示"邻鲜用户" | 显示当前昵称值 | ✅ 点击弹输入框 |
| 性别 | 显示"未设置" | 显示"男"/"女"/"未知" | ✅ 点击弹 ActionSheet |
| 姓名 | 显示"未绑定" + ›箭头 | 显示"已绑定：张三"（无箭头） | ✅ 未绑定时可点 |
| 手机号 | 显示"未绑定" + ›箭头 | 显示"已绑定：138****5678"（无箭头） | ✅ 未绑定时可点 |

**异常与边界**：

| 场景 | 处理 |
|------|------|
| 头像上传过大（>2MB） | Toast "图片大小不能超过 2MB" |
| 昵称输入为空/全空格 | Toast "昵称不能为空" |
| 昵称超长（>20 字符） | 输入框 maxlength 20，超长提示 |
| 姓名输入非法字符（数字/符号） | Toast "请输入有效的姓名" |
| 手机号格式不符 | 前端正则拦截，Toast "请输入正确的手机号码" |
| 手机号已被其他账号绑定 | 后端返回 409，前端 Toast "该手机号已被其他账号绑定" |
| 网络异常（任意请求失败） | Toast "网络异常，请稍后重试"，页面不回退 |

### 4.4 通用交互组件

| 组件 | 样式 | 用途 |
|------|------|------|
| Toast | 顶部居中，黑底白字，2s 自动消失 | 操作成功/失败/异常提示 |
| 二次确认浮层 | 居中白色圆角卡片 + 标题 + 文案 + [取消]/[确认] 双按钮 | 取消收藏（可选无确认）、敏感绑定操作 |
| 输入框弹窗 | prompt 弹窗 / 或使用 Vant Dialog | 昵称修改、姓名绑定、手机号绑定 |
| ActionSheet | 底部弹出选择面板 | 性别选择 |

---

## 五、概念、数据变化、接口草案、前后端协作边界

### 5.1 核心数据概念

| 概念 | 定义 | 存储 |
|------|------|------|
| 收藏关系 | 用户（user_id）与商品（product_id）的多对多关系，一条记录表示一个用户的单次收藏行为 | `t_favorite` 表 |
| 用户信息 | 用户基本资料：昵称、头像、性别、真实姓名、手机号 | `t_user` 表（复用） |
| 登录态 | JWT Token 控制，token 存储于 localStorage（key: `linxian_token`），附带 expire 时间 | localStorage + AuthStore |

### 5.2 数据变化（状态流转）

**收藏操作**：
```
收藏前：t_favorite 无记录，详情页 ☆ 空心
  → POST /favorite/add → t_favorite INSERT 一条
  → 收藏后：t_favorite 有记录，列表页展示该商品，详情页 ★ 实心金色

取消收藏：t_favorite 有记录，详情页 ★ 实心
  → POST /favorite/remove → t_favorite DELETE 该条
  → 取消后：t_favorite 无记录，列表页移除该商品，详情页 ☆ 空心
```

**个人信息修改**：
```
修改昵称/性别 → PUT /user/profile → t_user UPDATE nickname/gender
  → AuthStore 同步更新 → 「我的」页和「个人资料」页刷新

绑定姓名/手机 → PUT /user/bind → t_user UPDATE real_name/phone
  → AuthStore 同步更新 → 列表状态从"未绑定"变为"已绑定"
```

### 5.3 接口草案

#### 已有接口（可直接使用）

| 方法 | 路径 | 认证 | 说明 |
|------|------|------|------|
| POST | /favorite/add | ✅ | 添加收藏，body: `{ productId }` |
| POST | /favorite/remove | ✅ | 取消收藏，body: `{ productId }` |
| GET | /favorite/check | ✅ | 检查收藏状态，query: `?productId=`，返回 `{ favorited: true/false }` |
| GET | /user/profile | ✅ | 获取个人资料，返回 UserVO |
| PUT | /user/profile | ✅ | 更新昵称/性别，body: `{ nickname?, gender? }` |
| PUT | /user/bind | ✅ | 绑定姓名/手机，body: `{ type: "realName"\|"phone", value }` |
| GET | /user/check | ✅ | 校验登录态 |

#### 待新增接口

| 方法 | 路径 | 认证 | 说明 | 响应结构 |
|------|------|------|------|---------|
| **GET** | **/favorite/list** | ✅ | 获取当前用户的收藏列表 | `{ list: FavoriteItem[] }` |

**`FavoriteItem` 结构草案**：
```json
{
  "favoriteId": 1,
  "productId": 3,
  "productName": "海南小台农芒果 5斤装",
  "productPrice": 19.90,
  "productImg": "https://...",
  "productStock": 200,
  "favoriteTime": "2026-07-15T10:30:00"
}
```

**待扩展（可选，本 MVP 不做）**：
- `PUT /user/avatar` — 头像上传接口（目前后端不支持头像修改）
- `GET /favorite/list?page=&size=` — 分页列表（当前数据量小可不做）

### 5.4 前后端协作边界

| 能力 | 前端负责 | 后端负责 |
|------|---------|---------|
| 收藏添加/取消 | 调用 API，更新 UI 状态（☆↔★），显示 Toast | 校验登录态、校验商品存在、写入/删除 t_favorite、返回结果 |
| 收藏列表 | 调用 `GET /favorite/list`，渲染列表，处理空状态 | 关联查询 t_favorite + t_product，返回当前用户收藏的商品列表 |
| 收藏去重 | 点击前本地判断（Set 或 isFavorited 字段） | 数据库层面唯一索引 `UNIQUE(user_id, product_id)` |
| 昵称/性别修改 | 表单校验 + 调用 `PUT /user/profile`，成功更新 AuthStore | 校验登录态、更新 t_user、返回最新 UserVO |
| 绑定姓名 | 前端输入框校验（非空、不含非法字符）+ 调用 `PUT /user/bind` | 校验 type/value、更新 t_user.real_name |
| 绑定手机号 | 前端正则 `^1[3-9]\d{9}$` 拦截 + 调用 `PUT /user/bind` | 校验格式、唯一性（同一手机号不可绑多个账号）、更新 t_user.phone |
| 登录态校验 | AuthStore.restoreAuth() 从 localStorage 恢复 token | AuthInterceptor 校验 Authorization Bearer Token |
| 未登录跳转 | 路由守卫 `meta.requiresAuth` 拦截 | 接口返回 401，前端统一拦截器处理 |
| 头像展示 | 首字截取渲染（未上传头像时） | UserVO.avatar 字段（null 时前端用默认） |

**防重复点击约定**：
- 收藏/取消收藏按钮在请求未完成期间 disabled，防止快速双击发送多次请求
- 绑定/修改按钮同理，请求中显示 loading 态

---

## 六、验收条件

### 6.1 成功路径

#### AC-01：「我的」页正常加载
> Given 用户已登录  
> When 点击底部 Tab [我的]  
> Then 页面展示头像（昵称首字）、昵称、账户余额（¥128.50）  
> And 展示 [待付款] 和 [我的收藏] 两个快捷入口  
> And 底部展示 [个人资料] 按钮和 [切换账号] 按钮

#### AC-02：收藏商品成功
> Given 用户在商品详情页，该商品未被收藏  
> When 点击底部栏 [☆] 收藏图标  
> Then 图标变为实心金色 ★  
> And Toast 显示"已加入收藏"  
> And 进入「我的收藏」页可看到该商品

#### AC-03：取消收藏成功
> Given 用户进入「我的收藏」页，列表中有已收藏商品  
> When 点击某商品的 ★ 星标  
> Then 该商品从列表中移除  
> And Toast 显示"已取消收藏"  
> And 回到详情页后图标恢复空心 ☆

#### AC-04：收藏列表为空
> Given 用户没有任何收藏商品  
> When 进入「我的收藏」页  
> Then 展示空状态：⭐ 图标 + "暂无收藏商品，去逛逛吧"

#### AC-05：从收藏列表跳转购买
> Given 用户在「我的收藏」页查看收藏商品  
> When 点击某商品的 [去购买] 按钮  
> Then 跳转至该商品的商品详情页

#### AC-06：查看个人资料
> Given 用户已登录  
> When 点击 [个人资料] 进入资料页  
> Then 展示头像、昵称、性别、姓名（已绑定值/未绑定→箭头）、手机号（脱敏/未绑定→箭头）

#### AC-07：修改昵称成功
> Given 用户在个人资料页  
> When 点击 [昵称] 行 → 弹出输入框 → 输入新昵称 → 确认  
> Then PUT /user/profile 调用成功  
> And 列表刷新为最新昵称  
> And Toast "信息更新成功"

#### AC-08：绑定手机号成功
> Given 用户手机号状态为"未绑定"  
> When 点击 [手机号] 行 → 输入 13812345678 → 确认  
> Then PUT /user/bind { type: "phone", value: "13812345678" } 调用成功  
> And 列表手机号行变为"已绑定：138****5678"，箭头消失

### 6.2 失败路径

#### AC-09：未登录访问收藏列表
> Given 用户未登录  
> When 尝试访问「我的收藏」页面（路由 `/favorites`）  
> Then 路由守卫拦截，跳转至登录页  
> And 登录成功后回跳至「我的收藏」页

#### AC-10：取消收藏网络异常
> Given 用户在收藏列表点击 ★ 取消收藏  
> When 网络异常导致请求失败  
> Then Toast "网络异常，请稍后重试"  
> And 该商品保留在列表中（不消失）

#### AC-11：绑定手机号格式错误
> Given 用户在绑定手机号弹窗输入 "12345"  
> When 点击确认  
> Then 前端正则拦截，Toast "请输入正确的手机号码"  
> And 不发起后端请求

#### AC-12：昵称为空
> Given 用户修改昵称时清空输入框  
> When 点击确认  
> Then Toast "昵称不能为空"  
> And 不允许提交

#### AC-13：手机号已被占用
> Given 用户尝试绑定手机号 "13812345678"  
> When PUT /user/bind 接口返回 409  
> Then Toast "该手机号已被其他账号绑定"  
> And 绑定状态不变（仍为"未绑定"）

#### AC-14：重复收藏同一商品
> Given 用户已收藏商品 A  
> When 再次在详情页点击收藏图标 ☆（理论上此时应为 ★ 已高亮）  
> Then 若因同步延迟出现 ☆ 状态，后端唯一索引拦截  
> And 返回友好提示"已收藏该商品"  
> （前端应维护 isFavorited 状态避免此场景）

### 6.3 边界情况

#### AC-15：收藏商品后商品被下架
> Given 用户收藏了商品 A  
> When 后台管理员下架商品 A（status=0）  
> Then 「我的收藏」列表中该商品仍展示，[去购买] 按钮可跳转详情页  
> And 详情页展示"该商品已下架"提示（由详情页模块处理）

#### AC-16：收藏列表长度边界
> Given 用户收藏了 50+ 商品  
> When 进入「我的收藏」页  
> Then 列表正确渲染所有商品，无截断或性能问题  
> （MVP 阶段不强制分页，但前端需考虑长列表滚动性能）

#### AC-17：快速双击收藏/取消收藏
> Given 用户快速双击详情页收藏图标  
> When 第一次请求未返回时触发第二次点击  
> Then 按钮 disabled 阻止第二次请求  
> And 最终状态与最后一次有效操作一致

#### AC-18：余额精度展示
> Given 用户余额为 128.5  
> When 渲染「我的」页  
> Then 余额展示为"¥128.50"（保留两位小数）

#### AC-19：JWT Token 过期
> Given 用户上次登录超过 token 有效期  
> When 进入「我的收藏」或「个人资料」页  
> Then 接口返回 401  
> And 前端清除 localStorage token  
> And 跳转至登录页，Toast "登录已过期，请重新登录"

#### AC-20：并发绑定同一手机号
> Given 两个不同账号同时绑定同一个手机号 "13900001111"  
> When 并发请求到达  
> Then 数据库层面保证唯一性（UNIQUE 索引）  
> And 仅第一个成功保存，其他账号收到 409 错误

---

## 附录：文件清单与工作量参照

### 已有后端文件（无需新建）
| 文件 | 状态 |
|------|------|
| `FavoriteEntity.java` | ✅ 已有 |
| `FavoriteMapper.java` | ✅ 已有 |
| `FavoriteService.java` + `Impl` | ✅ 已有 |
| `FavoriteController.java` | ✅ 已有（需新增 list 接口） |
| `UserEntity.java` | ✅ 已有 |
| `UserMapper.java` | ✅ 已有 |
| `UserService.java` + `Impl` | ✅ 已有 |
| `UserController.java` | ✅ 已有 |
| `UpdateProfileRequest.java` | ✅ 已有 |
| `BindRequest.java` | ✅ 已有 |

### 已有前端文件（无需新建）
| 文件 | 状态 |
|------|------|
| `api/product.ts`（收藏 API） | ✅ 已有 |
| `api/user.ts`（用户 API） | ✅ 已有 |
| `stores/auth.ts`（AuthStore） | ✅ 已有 |
| `types/product.ts`（类型定义） | ✅ 已有 |

### 待开发清单

| # | 类型 | 描述 | 预估工时 |
|---|------|------|---------|
| 1 | 后端 | `FavoriteController` 新增 `GET /favorite/list` 接口 | 0.5d |
| 2 | 后端 | `FavoriteService` 新增 `listFavorites(userId)` 方法（关联 t_product 查询） | 0.5d |
| 3 | 后端 | 新增 `FavoriteItemVO` 返回对象 | 0.25d |
| 4 | 前端 | 新建 `FavoritesPage.vue`（「我的收藏」列表页） | 1d |
| 5 | 前端 | `api/product.ts` 新增 `getFavoriteList()` 方法 | 0.25d |
| 6 | 前端 | `router` 新增 `/favorites` 路由配置（requiresAuth: true） | 0.25d |
| 7 | 前端 | `MinePage.vue`（「我的」页）增加快捷入口跳转、余额刷新、交互完善 | 1d |
| 8 | 前端 | `ProfilePage.vue`（「个人资料」页）优化绑定/修改交互，联调已有 API | 1d |
| 9 | 测试 | 全链路验收测试（按第六节验收条件逐条执行） | 0.5d |

**总计预估：约 5.25 人天**

---

## 附录 B：实际实现记录（2026-07-17）

### 实现决策

相比原方案的重大调整：**不再新建独立 MinePage.vue**。当前 `TabBar` 的「我的」Tab 跳转 `/profile`，鉴于 Profile 页本就是该 Tab 的落地面，决定直接在 `Profile.vue` 上增强，将其同时承担"我的主页"和"个人资料"两种角色，避免路由碎片化。

### 后端变更清单（4 个文件）

| 文件 | 操作 | 说明 |
|------|------|------|
| `vo/FavoriteItemVO.java` | **新建** | 收藏列表项 VO，含 favoriteId/productId/productName/productPrice/productImg/productStock/productStatus/favoriteTime |
| `mapper/FavoriteMapper.java` | **修改** | 新增 `selectFavoriteList(userId)` 方法，@Select 注解直接 LEFT JOIN t_product |
| `service/FavoriteService.java` | **修改** | 新增 `List<FavoriteItemVO> listFavorites(Long userId)` 方法签名 |
| `service/impl/FavoriteServiceImpl.java` | **修改** | 实现 `listFavorites`，直接委托 Mapper |
| `controller/FavoriteController.java` | **修改** | 新增 `GET /favorite/list` 端点，返回 `Result<List<FavoriteItemVO>>` |

### 前端变更清单（4 个文件）

| 文件 | 操作 | 说明 |
|------|------|------|
| `types/product.ts` | **修改** | 新增 `FavoriteItem` 接口 |
| `api/product.ts` | **修改** | 新增 `getFavoriteList()` 方法，调用 `GET /favorite/list` |
| `router/index.ts` | **修改** | 新增 `/favorites` 路由，`meta.requiresAuth: true` |
| `views/FavoritesPage.vue` | **新建** | 收藏列表页：商品卡片列表 + 去购买 + 取消收藏 + 空状态 + 售罄/下架标签 |
| `views/Profile.vue` | **重构** | 新增用户信息卡片（头像首字/昵称/余额）、2 宫格快捷入口（待付款+角标/我的收藏）、"更多"功能入口、退出登录按钮；保留原有个人资料编辑功能 |

### 接口对照

| 接口 | 实现前 | 实现后 |
|------|--------|--------|
| `GET /favorite/list` | ❌ 缺失 | ✅ `FavoriteController.list()` |
| `FavoriteItemVO` | ❌ 缺失 | ✅ 新建完成 |
| `FavoriteMapper.selectFavoriteList` | ❌ 缺失 | ✅ @Select + LEFT JOIN |
| 前端 FavoritesPage | ❌ 缺失 | ✅ 完整实现 |
| 前端 Profile 快捷入口 | ⚠️ 无收藏入口 | ✅ 2 宫格含收藏入口 |
