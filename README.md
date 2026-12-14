# bootBlooog

在原博客实验工程上扩展文章管理、阅读互动和后台统计。前端位于 [myblog](myblog)，后端位于 [blog_server](blog_server)。

## 报告与截图

- [在线阅读功能扩展报告（PDF）](docs/功能扩展报告.pdf) 或 [下载 Word 版](docs/功能扩展报告.docx)
- [运行截图](docs/screens) 、[代码截图](docs/code) 和 [功能流程图](docs/flows)

公开版的用户管理截图已遮盖邮箱。

## 功能入口

| 入口 | 功能 |
| --- | --- |
| 首页与查询 | 按标题或正文、分类、标签、日期、浏览量和评论数筛选 |
| 文章详情 | 收藏文章、记录阅读进度、评论和楼中楼回复 |
| 登录后的用户名菜单 | 个人资料、头像裁剪、收藏夹、阅读历史、消息中心 |
| 后台文章管理 | 分类与标签、草稿自动保存、预览、定时发布、上下架、版本对比和恢复 |
| 后台管理菜单 | 评论筛选与批量删除、账号与角色管理、公告、访问与互动统计 |

## 环境

- 前端使用 Vue 3、Vue Router、Pinia、Axios、Element Plus、TinyMCE、vue-cropper 和 Vite。建议使用 Node.js 22 或 24。
- 后端使用 Java 21、Maven、Spring Boot 3.4.1、Spring Security 6、MyBatis-Plus 3.5.17、Druid 和 Spring Cache。
- 本地运行需要 MySQL 8 和 Redis。默认端口分别为 3306 和 6379。

## 数据库

已有实验库时，先备份并复制原来的六张业务表到独立数据库。选中副本后执行一次 [database/extend.sql](database/extend.sql)，为旧表增加字段并创建扩展表。

首次安装时，可在空白 MySQL 实例中先运行 [database/my_blog_system.sql](database/my_blog_system.sql)，再对同一库运行增量脚本。**原初始化脚本会选择 my_blog_system 并删除重建同名表，请勿在已有数据的实例上直接执行。**

以下命令假定已迁移的数据库名为 bootbloog_check，请按实际库名调整。切换数据库时使用独立的 Redis 逻辑库，避免复用其他实验的文章缓存。

## 本地运行

在仓库根目录打开 PowerShell。先通过 SPRING_DATASOURCE_USERNAME 和 SPRING_DATASOURCE_PASSWORD 环境变量设置本机数据库连接信息。

```powershell
$env:SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/bootbloog_check?allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&useSSL=false&characterEncoding=utf8'
$env:SPRING_DATA_REDIS_DATABASE='12'
$env:SERVER_ADDRESS='127.0.0.1'
Set-Location blog_server
mvn.cmd spring-boot:run
```

另开一个 PowerShell 窗口，从仓库根目录启动前端。

```powershell
Set-Location myblog
npm.cmd ci
node node_modules/vite/bin/vite.js --host 127.0.0.1 --strictPort
```

访问 [博客首页](http://127.0.0.1:5173/)。Vite 将 /api 请求转发到本机 8080 端口。定时发布需要后台服务保持运行。

## 构建与测试

在 blog_server 目录运行 `mvn.cmd package`，在 myblog 目录运行 `npm.cmd run build`。

[tests](tests) 中的联调脚本使用本机 Edge 和独立安装的 playwright-core。脚本会在本机 5173 对应的数据库中写入文章、评论、资料并测试账号状态和改密。仅在可还原的独立测试库运行，确认 admin、tom、李四和东方不败四个实验账号可用，并通过 BLOG_TEST_PASSWORD 提供共用测试口令。

```powershell
New-Item -ItemType Directory -Force .work,docs/screens
npm.cmd install --prefix .work/qa playwright-core
$env:NODE_PATH=(Resolve-Path .work/qa/node_modules).Path
$env:BLOG_TEST_COPY='yes'
node tests/verify.cjs
node tests/boundaries.cjs
node tests/screens.cjs
```

按上面的顺序运行。页面测试依赖接口测试生成的文章编号，测试会重新生成截图，公开分享前请检查是否含有个人信息。
