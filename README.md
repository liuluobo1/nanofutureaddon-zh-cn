# NanoFutureAddon 汉化

NanoFutureAddon 的独立简体中文显示补丁，适用于 **Minecraft 26.3 · Fabric · Meteor Client 26.3-60 · NanoFutureAddon 0.1.0+26.3**。

原模组无需修改，只需额外放入这一个汉化 JAR。补丁不切换游戏语言；即使游戏语言是英文，NanoFutureAddon 的模块和设置界面也会显示中文。

![AutoChunkMiner 设置页中文界面](docs/screenshots/01-nanofuture-auto-chunk-miner.png)

## 下载与安装

从 [Releases](https://github.com/liuluobo1/nanofutureaddon-zh-cn/releases) 下载 `nanofuture-zh-cn-0.1.0-zh.1+26.3.jar`，放进：

```text
<游戏目录>/versions/26.3-Fabric/mods/
```

同时需要：

- `nanofutureaddon-0.1.0+26.3.jar`（原拓展）
- `meteor-client-26.3-60.jar`
- Fabric API / Fabric Loader 0.19.5+、Java 25

这是客户端模组，服务器不需要安装。

### 中文字形

Meteor 默认字体不含中文字形。本补丁沿用实例里由 Meteor I18n Support 提供的 `WenQuanWeiMiHei` 字体，不重复打包字体文件；请保持 Meteor 的 `custom-font` 设置开启并存在中文字体支持，否则中文会显示为空白。

## 汉化范围

| 内容 | 数量 |
| --- | ---: |
| 模块名 / 简介 | 13 个模块，13 条简介 |
| 设置项标题 | 73 个不同设置 ID，覆盖 90 个设置项 |
| 设置说明 | 90 条 |
| 设置分组 | 7 个（`通用`、`服务提供方`、`提示词`、`工具`、`过滤`、`渲染`、`生命恢复`） |
| 枚举下拉选项 | 24 个显示值，覆盖 10 个模块内枚举 |
| 聊天 / 命令消息 | 21 条模板，含 `ai`、`aitool`、`contextclear` 三个命令的说明与提示 |
| 其他界面 | Reminder 通知标题与默认文本、SpawnOverlay 的 `N spawns` HUD 文本 |

保留英文的部分：

- AI 模型的系统提示、工具名、工具 JSON Schema、工具返回值，以及 `.aitool` 列出的工具说明——这些是模型/服务端协议内容，误翻可能改变 `.ai` 行为。
- Meteor Client 自身的通用界面文字（如 `Bind`、`Toggle on bind release`、`From:` 等），不属于本拓展。
- `futureads` 独立子模组没有包含在原拓展构建中，也没有单独的汉化包。

覆盖与校验的机器可读摘要：`coverage.json`。内部模块 ID、设置 ID、枚举持久化值和配置分组键都未改变。

## 实现方式

- Fabric 客户端入口 + 目标拓展 `onInitialize` 末尾钩子，在模块注册完成后应用译文。
- 模块、设置的显示字段通过 Mixin `@Mutable @Accessor` 替换；内部 `name` 保持原样。
- 分组只在 Meteor 创建设置控件时临时换成中文，结束后恢复；枚举只在下拉框测量/绘制时翻译，不修改 `Enum.toString()` 或配置值。
- 聊天消息由 `Module`/`Command` Mixin 接管，命令列表说明由 `getDescription` 钩子翻译。
- 本补丁没有 `@Redirect`；与 Wurstmeteor、MeteorX、Orbiter、TrouserStreak 汉化及 Meteor I18n Support 共存通过联测。

## 从源码构建

需要 Python 3.10+、JDK 25，以及一个装好 Meteor Client 26.3-60 的 Minecraft 26.3 Fabric 实例。

```powershell
$env:MC_GAME_DIR = 'C:\Path\to\.minecraft'
$env:JAVA_HOME = 'C:\Path\to\jdk-25'
$env:MC_VERSION_ID = '26.3-Fabric'

python build.py
```

`build.py` 会先用可编辑的 `translation_data.py` 和 `source_pairs.json` 重新生成 `src/main/resources/assets/nanofuture-zh-cn/translations.json`，再编译 Java 源码并打包到 `dist/nanofuture-zh-cn-0.1.0-zh.1+26.3.jar`。

## 验收记录

本发布 JAR 在完整 mods 环境（37 个既有模组 + 5 个汉化 + 2 个原拓展）中通过 31 条游戏内断言，0 条失败；无 Mixin 注入错误。相关断言包括模块名、简介、设置名、设置说明、`target-y` 内部 ID 未变、SpawnOverlay HUD 文本、命令说明/提示和枚举下拉显示。完整联测日志在 [docs/selftest.log](docs/selftest.log)，第二张截图为 [AI 助手设置页](docs/screenshots/02-nanofuture-ai-assistant.png)。

## 许可与来源

- 本仓库原创的封装代码、构建脚本及文档：**MITNC-1.1**（见 [LICENSE](LICENSE)）。
- 上游 [NanoFutureAddon](https://github.com/nanomangotrkmnia/NanoFutureAddon)（作者 nanomango）为 **All Rights Reserved**，其许可全文保存在 [LICENSES/NanoFutureAddon-ARR.txt](LICENSES/NanoFutureAddon-ARR.txt)。本仓库不包含上游源码或原 JAR，也不代表上游作者认可；译文依据用户提供的 0.1.0+26.3 源码界面文本制作，若权利人要求会配合调整或下架。

见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
