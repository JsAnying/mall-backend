# 拾光闲置（Market）后端服务

当前技术栈：Java 17、Spring Boot 3.5.16、Spring Security + JWT（JJWT 0.12.6）、MyBatis-Plus 3.5.17、MySQL、Bean Validation、Lombok、TwelveMonkeys WebP。根包名为 `com.zhf.mall`，启动类为 `AiSpingbootApplication`。

## 目录结构

```text
src/main/java/com/zhf/mall/
├── AiSpingbootApplication.java
├── common/                 # GlobalExceptionHandler、Result、ResultCode
├── config/                 # SecurityConfig、JwtAuthenticationFilter、JwtConfig、JsonConfig、MybatisPlusConfig
├── controller/             # User、Home、Category、Goods、ImageUpload、Profile、Cart
├── dto/
│   ├── command/            # 写操作入参 DTO
│   ├── query/              # 查询入参 DTO
│   └── response/           # 响应 DTO
├── entity/                 # 数据库实体（user、goods、categories、cart_item 等）
├── exception/              # BusinessException
├── mapper/                 # MyBatis-Plus Mapper 接口
├── service/
│   ├── convert/            # Entity → DTO 转换器
│   └── impl/               # 业务逻辑实现
└── util/                   # JwtUtil、ValidationUtil、ExceptionUtil
```

调用方向为 `Controller → Service → Mapper`（由 `LayeringTests` 守护）。Controller 只依赖 Service；依赖字段统一通过 `jakarta.annotation.Resource` 或构造器注入，入参校验使用 `jakarta.validation`。

## 已实现接口概览

| 模块 | 接口 | 说明 |
| --- | --- | --- |
| 认证 | `POST /api/auth/register`、`POST /api/auth/login`、`POST /api/auth/logout` | 注册、JWT 登录、Token 撤销登出 |
| 首页与分类 | `GET /api/home/recommendations`、`GET /api/categories` | 热搜、Banner、三级分类目录 |
| 商品 | `GET /api/goods`、`GET /api/goods/{id}`、`POST /api/goods` | 分页筛选、详情、发布闲置 |
| 图片媒体 | `POST /api/uploads/images`、`GET /api/media/images/{fileId}` | 通用商品图片上传与读取 |
| 个人中心 | `GET/PATCH /api/users/me`、`GET /api/users/me/overview`、`POST /api/users/me/avatar`、`GET /api/media/avatars/{id}`、`GET /api/users/{id}` | 资料读写、概览统计、头像上传、公开卖家资料 |
| 购物车 | `PUT /api/users/me/cart/items/{goodsId}` | 将在售商品加入当前用户购物车 |

## 先验证工程

本机已安装的 Java 17 路径如下。其他机器请替换为实际 JDK 17 路径，此设置只影响当前终端：

```powershell
cd E:\shiguang-server\market
$env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-17.0.14.7-hotspot'
mvn.cmd -version
mvn.cmd clean test
```

测试使用 H2 内存库，不需要 MySQL 凭据。测试清理前会检查数据库产品名必须为 H2。正常运行不激活 test profile，测试表结构不会用于开发 MySQL。

## MySQL 初始化与旧账号兼容

当前实体明确映射到带引号的 `user` 表。旧工程使用 `users`；切换实体名不会自动迁移旧数据，也不会自动更新商品、订单等旧表外键。

1. 确认开发库 `shiguang_market_dev` 已存在。如果使用其他库，同步调整 SQL 的 USE 和环境变量 DB_URL。
2. 在数据库客户端手动执行 [01-user-schema.sql](sql/01-user-schema.sql)，仅创建新 user 表。若已有同名表，先核对结构；IF NOT EXISTS 不是自动升级工具。
3. 若要沿用旧注册账号，确认新 user 表为空，再手动执行 [02-copy-legacy-users.sql](sql/02-copy-legacy-users.sql)。ID 和 BCrypt 哈希会原样复制；旧 users 表保持不变。该可选脚本不要重复执行。
4. `shiguang_market_dev` 已于 2026-11-08 使用 [07-migrate-legacy-users.sql](sql/07-migrate-legacy-users.sql) 把商品、订单等 6 张表的 7 条账号外键统一到 `user.id`，并删除空的旧 `users` 表。该迁移只适用于仍有旧结构且旧账号表为空的开发库。旧表有记录时，需先核对账号和引用的 ID，再执行相应的数据迁移。

## 启动应用

在实际启动进程的环境变量或 IDE Run Configuration 中配置：

| 变量 | 用途 |
| --- | --- |
| DB_USERNAME | 当前环境的数据库账号，必须配置 |
| DB_PASSWORD | 数据库密码，必须配置，不写入源码 |
| JWT_SECRET | 当前环境的 HS256 签名密钥，必须配置。可将 32 个安全随机字节编码成 Base64，将所得文本作为密钥。所有应用实例使用同一值 |
| DB_URL | 可选，默认连接 localhost:3306/shiguang_market_dev |
| UPLOAD_DIR | 通用图片的持久化目录，默认工作目录下的 `uploads`。部署时指定可写的持久目录，多实例应共享同一目录 |

通用图片接口需要数据库中的 `uploaded_files` 表，结构见 [市场建表脚本](../../shop/docs/sql/01-schema.sql)。文件内容存入上传目录，数据库保存归属、用途、相对文件名及访问地址。备份或迁移时需同时保留两者。

选择 JDK 17 后运行 `com.zhf.mall.AiSpingbootApplication`，或在上述终端执行：

```powershell
mvn.cmd spring-boot:run
```

也可以先执行 `mvn.cmd -DskipTests package`，再通过 JDK 17 的 `java -jar target/aispingboot-0.0.1-SNAPSHOT.jar` 启动。两种方式都需要先完成 MySQL 建表并配置数据库环境变量。

## 注册接口

接口保持 `POST http://localhost:8080/api/auth/register`，前端现有调用路径不变。

```json
{"username":"xiaolin","password":"Example123!"}
```

- username：去除首尾空白后，3～32 位字母、数字或下划线。
- password：必须非空白、6～64 位、UTF-8 编码不超过 72 字节；不自动 trim。
- 用户名不区分大小写唯一，由数据库排序规则和唯一索引保证。
- 输入不接受用户 ID，响应不返回实体或密码字段。

成功返回 HTTP 200：

```json
{"code":200,"msg":"操作成功","data":{"id":"10001","username":"xiaolin"}}
```

重复用户名返回 HTTP 409：

```json
{"code":409,"msg":"用户名已存在，请前往登录或更换用户名","data":null}
```

非法输入返回 400；内部错误返回 500；数据库资源不可用返回 503。所有返回体只包含 code、msg、data。业务层不返回 Result，也不吞异常，错误由 common.GlobalExceptionHandler 统一包装。

## 关键实现

注册查重使用 `new LambdaQueryWrapper<User>().eq(User::getUsername, command.getUsername())`。MyBatis-Plus 自动生成查询和插入 SQL，不再使用旧 Mapper XML。实体通过 `@TableId(type = IdType.AUTO)` 接收数据库生成的 ID，再转换成响应 DTO 的字符串 ID。

查重和插入之间仍可能发生竞争，因此 Service 同时捕获用户名唯一约束冲突。密码以 BCrypt 哈希保存，注册后由前端转到登录页，不在注册接口自动登录。

## 完整源码与维护记录

- [所有文件的完整代码](docs/refactor-complete-source.md)：根据当前实际文件生成，包括生产代码、配置、SQL 和测试，不使用省略号。
- [开发建议与修错记录](docs/development-lessons.md)：持续追加本轮及之后的修复经验。

版本集成参考 [Spring Boot 3.5 系统要求](https://docs.spring.io/spring-boot/3.5/system-requirements.html) 和 [MyBatis-Plus 官方安装说明](https://baomidou.com/getting-started/install/)。Plus 使用 Boot 3 专用 starter，不同时引入原生 MyBatis starter。
