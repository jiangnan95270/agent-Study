# Spring AI Alibaba ZhiPuAI Chat Example

使用 Spring AI Alibaba 接入智谱开放平台（GLM）的聊天示例。

包含：

- `ChatModel` / `ChatClient` 基础调用
- 流式输出
- 多轮对话记忆
- 浏览器聊天页面
- 自定义模型参数

## 目录

- [快速开始](#快速开始)
- [接口说明](#接口说明)
- [开发指南](#开发指南)
- [常见错误](#常见错误)
- [重要结论](#重要结论)

## 快速开始

### 环境要求

- Java 17+
- Maven 3.6+
- 智谱开放平台 API Key

### 配置 API Key

从智谱开放平台获取 API Key：

```text
https://open.bigmodel.cn
```

Key 格式通常为：

```text
id.secret
```

包含一个英文点号，完整长度约 65 个字符。如果长度只有 32 位，通常只复制了其中一半。

在启动应用的同一个终端设置：

```bash
export ZHIPUAI_API_KEY="你的完整id.secret"
```

也可以使用 `.env` 或 IDE 启动配置，但不要把真实 Key 提交到 Git。

### 模型配置

配置文件：

```text
src/main/resources/application.yml
```

当前配置：

```yaml
server:
  port: 10003

spring:
  ai:
    zhipuai:
      api-key: ${ZHIPUAI_API_KEY}
      base-url: "https://open.bigmodel.cn/api/paas"
      chat:
        options:
          model: glm-5.3-flash
      embedding:
        enabled: false
```

如果 `glm-5.3-flash` 没有权限或额度，可以改回：

```yaml
model: glm-4-flash
```

### 启动应用

建议直接进入模块目录启动：

```bash
cd /Users/g/AiFile/CODE/spring-ai-alibaba/examples/spring-ai-alibaba-chat-example/zhipuai-chat

export ZHIPUAI_API_KEY="你的完整id.secret"

mvn spring-boot:run
```

端口：

```text
http://localhost:10003
```

说明：从仓库根目录使用 `mvn -pl spring-ai-alibaba-chat-example/zhipuai-chat spring-boot:run` 时，Maven 仍会解析根聚合 POM 下的其他模块。如果其他示例模块引用了不可用的 SNAPSHOT BOM，可能导致启动失败。直接进入本模块目录启动可以避开这个问题。

### 打开浏览器页面

启动后打开：

```text
http://localhost:10003/
```

页面特性：

- 流式输出
- 多轮对话
- 新对话按钮
- Enter 发送，Shift+Enter 换行
- 错误提示

页面文件：

```text
src/main/resources/static/index.html
```

## 接口说明

### 接口列表

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/zhipuai/chat-model/simple/chat` | ChatModel 固定提示词 |
| GET | `/zhipuai/chat-model/stream/chat` | ChatModel 流式输出 |
| GET | `/zhipuai/chat-model/custom/chat` | 自定义参数，代码内写死 `glm-4-flash` |
| GET | `/zhipuai/chat-client/simple/chat` | ChatClient 固定提示词 |
| GET | `/zhipuai/chat-client/stream/chat` | ChatClient 流式输出 |
| POST | `/zhipuai/chat-client/chat` | 浏览器页面使用，多轮非流式 |
| POST | `/zhipuai/chat-client/chat/stream` | 浏览器页面使用，多轮流式 |

### 基础调用

```bash
curl "http://localhost:10003/zhipuai/chat-model/simple/chat"
```

流式：

```bash
curl -N "http://localhost:10003/zhipuai/chat-model/stream/chat"
```

### 多轮对话

请求体：

```json
{
  "message": "你好",
  "conversationId": "demo-1"
}
```

非流式：

```bash
curl -X POST "http://localhost:10003/zhipuai/chat-client/chat" \
  -H "Content-Type: application/json" \
  -d '{"message":"你好","conversationId":"demo-1"}'
```

流式：

```bash
curl -N -X POST "http://localhost:10003/zhipuai/chat-client/chat/stream" \
  -H "Content-Type: application/json" \
  -d '{"message":"你好","conversationId":"demo-1"}'
```

同一个 `conversationId` 会保留上下文；换一个新的 `conversationId` 相当于新对话。

也可以直接使用 IDE 的 HTTP 请求文件：

```text
zhipuai-chat.http
```

## 开发指南

### 修改 HTML / CSS

如果运行时读取的是 `target/classes`，需要重新同步静态资源：

```bash
mvn process-resources
```

或者配置为直接读取源码目录：

```yaml
spring:
  web:
    resources:
      static-locations: file:src/main/resources/static/
```

浏览器页面不会自动刷新，需要手动刷新。

### 修改 Java 后如何重启

推荐组合：

- Java 改动：`spring-boot-devtools` + IDE 自动编译，保存后自动重启
- 备用方式：Spring Boot Dashboard 的 Restart 按钮
- 最快方式：终端 `Ctrl+C` 后按 `↑` 再回车
- Dashboard 只重启后端，不会自动刷新浏览器

`devtools` 依赖：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

VS Code 需要开启自动编译：

```json
{
  "java.autobuild.enabled": true
}
```

### 前后端分离参考

后续做前后端分离时，建议：

- 后端：Spring Boot，端口 `10003`
- 前端：Vite，端口 `5173`
- 前端通过 Vite proxy 调后端，避免 CORS

`frontend/vite.config.js`：

```js
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:10003',
        changeOrigin: true,
        rewrite: path => path.replace(/^\/api/, '')
      }
    }
  }
})
```

前端请求：

```text
/api/zhipuai/chat-client/chat/stream
```

代理后实际请求：

```text
http://localhost:10003/zhipuai/chat-client/chat/stream
```

前端保存由 Vite HMR 处理，不需要 Dashboard；后端仍用 devtools 或 Dashboard 重启。

## 常见错误

### 401 `令牌已过期或验证不正确`

Key 无效、过期、复制不完整或格式错误。

优先检查：

- 是否以 `id.secret` 格式包含英文点号
- 完整长度是否约 65 个字符
- 是否只复制了 32 位的一半
- 是否在启动应用的同一个终端设置了 `ZHIPUAI_API_KEY`
- 修改环境变量后是否重启了应用

### 403 `AllocationQuota.FreeTierOnly`

Key 有效，但对应模型的免费额度已用完或不可用。

### `AccessDenied.Unpurchased`

Key 有效，但当前账号没有开通该模型，或没有该模型的使用权限。

### 免费额度页面显示 0

免费额度是账号级资源，不是 Key 级资源。常见原因：

- 当前地域没有免费额度
- 账号不是首次开通，或同一实名主体已经领取过
- 额度已过期或已耗尽
- 该模型本身不参与免费额度
- 刚开通，额度尚未生效

免费额度页面显示 `0/0` 且“不支持开通”时，说明该模型本身没有可用免费额度，需要换模型或按量付费。

## 重要结论

- **API Key 与免费额度是两回事。** 免费额度绑定账号，不绑定 Key；重新创建 Key 不会丢失账号额度。
- **智谱 API Key 通常是 `id.secret`。** 只有 32 位通常是残缺的 Key。
- **`glm-5.3-flash` 和 `glm-5.3-flashx` 模型能力相同。** FlashX 是更快的高性能服务档位，不是更聪明的模型；免费资源包通常对应 `glm-5.3-flash`，不是 FlashX。
- **`/zhipuai/chat-model/custom/chat` 在代码里写死了 `glm-4-flash`。** 它会覆盖 `application.yml` 中的模型配置；要使用 5.3 需要同时修改代码或不要使用该接口。
- **多轮记忆由 `conversationId` 和 `ChatMemory` 管理。** 记忆默认保存在 JVM 内存中，应用重启后会清空。
- **每轮对话都会带上历史消息。** 对话越长，Token 消耗越大；“新对话”会重置上下文。
- **浏览器页面只是前端。** 真正的模型请求由 Spring Boot 后端携带 API Key 发往智谱，页面本身看不到 Key。
- **不要在命令行、截图或 Git 中暴露真实 Key。** 如果 Key 已经泄露，应立即到智谱控制台删除并重新生成。
- **Dashboard / devtools 只负责重启后端。** 当前项目的静态页面由 Spring Boot 一起提供；如果使用独立 Vite 前端，前端热更新由 Vite 自己负责。
