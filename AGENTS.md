# AGENTS.md — 本机运行约定

> 跨编辑器入口。正文见 `项目记忆.md` 与 `注意事项.md`。
> 模块用法见 `README.md` 的 Quickstart Matrix；模块细节见各模块 `README.md`。

## 必读

- `项目记忆.md`：目标、当前进度、阻塞项、决策
- `注意事项.md`：本机与环境坑（网络、额度、端口、维度、执行习惯）

## 硬约束

1. 禁止把真实 API Key / 凭证写进任何文件，一律用环境变量（如 `ZHIPUAI_API_KEY`）。
2. 预计超过 30 秒的命令不同步等待：`nohup` 后台跑 + 短轮询或看日志。
3. 改完代码顺手更新 `项目记忆.md` 的进度；发现新坑写 `注意事项.md`。
4. 不擅自改 git 历史、不 force push；提交前先 `git status`。
5. 本文件与代码冲突时以代码为准，并回写上述文件。

## 环境

- macOS + zsh，Java 17 + Maven 3.6+
- 在项目根目录启动（不要从父目录或子模块打开）
- 版本：Spring Boot 3.5.7 / Spring AI 1.1.0 / Spring AI Alibaba 1.1.0.0（extensions 1.1.2.1）

## 常用命令

```bash
make build          # mvn -B package -DskipTests=true
make test
make format-fix
cd <module> && mvn spring-boot:run
```

## 当前状态（2026-12-04）

- 焦点模块：`spring-ai-alibaba-chat-example/zhipuai-chat`（智谱 GLM）
- 下一步：前后端分离（Vite + Spring Boot），Vite 代理 `/api` → `http://localhost:10003`
