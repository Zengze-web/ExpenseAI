# RAG 模块部署与面试说明

## 1. 这套服务是干什么的

这套 RAG 服务是项目里的“制度知识问答模块”。

它不是让大模型凭空回答，而是先去制度文档里检索相关内容，再基于检索结果生成答案。这样做的目的有两个：

- 回答尽量基于企业制度，不脱离业务场景
- 让答案更可控，也更方便解释来源

一句话理解：

“先查制度，再回答问题。”
    
---

## 2. 当前项目里的调用结构

当前采用的是 `Java 网关 + Python RAG 服务` 的双服务结构。

### 2.1 Java 侧负责什么

Java 后端主要负责：

- 统一鉴权
- 获取当前登录用户信息
- 获取用户角色和部门
- 把问答请求转发给 Python RAG 服务

关键位置：

- [RagController.java](/D:/zzk/Java/trae_Test/intelligentaudi_project/src/main/java/com/intelligentaudi/project/controller/RagController.java)
- [RagGatewayService.java](/D:/zzk/Java/trae_Test/intelligentaudi_project/src/main/java/com/intelligentaudi/project/service/RagGatewayService.java)

### 2.2 Python 侧负责什么

Python 服务负责真正的 RAG 能力：

- 文档上传入库
- 文本抽取
- 文本切块
- 向量化
- 向量检索
- 结合检索结果生成答案

关键位置：

- `D:/zzk/Java/trae_Test/Rag_Demo/app/main.py`
- `D:/zzk/Java/trae_Test/Rag_Demo/app/text_extractor.py`
- `D:/zzk/Java/trae_Test/Rag_Demo/app/chunker.py`
- `D:/zzk/Java/trae_Test/Rag_Demo/app/model_api_client.py`
- `D:/zzk/Java/trae_Test/Rag_Demo/app/qdrant_store.py`

---

## 3. 这次报错的根因

前端调试时出现：

- `rag service failed: Internal Server Error`

这次实际排查出的根因是 Python RAG 服务不可用，不是前端页面本身的问题。

具体有 4 个原因：

1. Python 服务当时没有运行在 `18081` 端口
2. `main.py` 存在导入问题，导致 `uvicorn` 启动失败
3. Python 虚拟环境里缺少 `uvicorn` 等依赖
4. 原先依赖独立 Qdrant 服务，但当前机器没有 Docker，也没有单独运行的 Qdrant 进程

所以前端调用链路实际上变成了：

- 前端调 `/intelligentaudi/api/rag/query`
- Java 网关调 `http://127.0.0.1:18081/rag/query`
- Python 服务没起来
- Java 捕获异常后返回失败信息

另外，这次还补了一类“文档上传入库时前端看起来像无响应”的问题：

- 前端原先给 RAG 问答和文档入库共用默认 `10s` 超时
- 文档入库会经过“文件解析 + 文本切块 + SiliconFlow 向量化 + 写入 Qdrant”
- 对于较大的文档或网络较慢时，`10s` 很容易超时
- 浏览器超时后，前端通常拿不到后端正常的 HTTP 响应，只会看到请求失败

因此这次把上传接口超时单独调大，并去掉了前端手动设置的 `multipart/form-data` 请求头，改为交给浏览器自动生成 boundary。

---

## 4. 我这次做了哪些修复

### 4.1 修复 Python RAG 服务启动问题

处理内容：

- 修复 `main.py` 的导入问题
- 给 `.venv` 补齐依赖
- 确保 `uvicorn` 可以正常启动

### 4.2 把向量库改成当前环境可运行的方式

由于当前机器没有独立 Qdrant 服务，所以我把 Qdrant 改成了“本地嵌入式持久化模式”。

也就是：

- Python 服务内部直接通过 `qdrant-client` 读写本地数据目录
- 不再强依赖 `127.0.0.1:6333` 这个 HTTP Qdrant 服务

当前本地持久化目录：

- `D:/zzk/Java/trae_Test/Rag_Demo/data/qdrant`

配置位置：

- `D:/zzk/Java/trae_Test/Rag_Demo/.env`

关键配置：

```env
QDRANT_PATH=./data/qdrant
```

### 4.3 接入 SiliconFlow

当前模型调用已经切到 SiliconFlow 的 OpenAI 兼容接口。

关键配置：

```env
MODEL_API_BASE_URL=https://api.siliconflow.cn/v1
MODEL_EMBED_MODEL=BAAI/bge-large-zh-v1.5
MODEL_CHAT_MODEL=Qwen/Qwen2.5-72B-Instruct
```

这意味着：

- 向量化走 SiliconFlow 的 embedding 接口
- 问答生成走 SiliconFlow 的 chat 接口

### 4.4 改造健康检查和异常兜底

之前健康检查是“假健康”，服务挂了也可能看不出来。

现在 `/rag/health` 会真实检查：

- Qdrant 是否可用
- 模型 API Key 是否已配置

另外还补了运行时兜底：

- 如果向量库还没有文档，不再直接报 500
- 会返回“未检索到可用制度依据，请联系管理员上传相关制度文件”

### 4.5 改造文档入库异常提示

之前文档入库如果在 Python 侧抛出未处理异常，Java 网关只能收到一个笼统的 `Internal Server Error`。

现在已经补成更明确的分阶段报错：

- 文档解析失败
- 文档没有有效文本
- 文档切块失败
- 向量化失败
- 初始化向量集合失败
- 写入向量库失败

同时 Java 网关会优先读取 Python 返回的 `detail` 字段并透传给前端，不再只展示空泛的 500 文案。

---

## 5. 当前已经验证通过的内容

我已经实际验证了下面这几项：

1. Python 健康检查可访问  
地址：
`http://127.0.0.1:18081/rag/health`

2. Java 网关可访问  
地址：
`http://127.0.0.1:8080/rag/query`

3. Nginx 子路径可访问  
地址：
`http://127.0.0.1/intelligentaudi/api/rag/query`

4. 文档入库可成功执行

5. 问答接口可成功返回答案，不再是 `Internal Server Error`

6. 文档入库接口可成功返回结果，且前端上传超时阈值已放宽

当前测试样例文档：

- [rag测试制度样例.txt](/D:/zzk/Java/trae_Test/intelligentaudi_project/docs/rag测试制度样例.txt)

---

## 6. 现在这套服务怎么用

### 6.1 启动 Python RAG 服务

在 `PowerShell` 或 `cmd` 中执行：

```powershell
cd D:\zzk\Java\trae_Test\Rag_Demo
.\.venv\Scripts\python.exe -m uvicorn app.main:app --host 127.0.0.1 --port 18081
```

### 6.2 检查 Python 服务是否正常

在 `PowerShell` 或 `cmd` 中执行：

```powershell
curl http://127.0.0.1:18081/rag/health
```

正常时至少应看到：

- `ok: true`
- `qdrant_ok: true`
- `model_api_configured: true`

### 6.3 启动 Java 后端

在 `PowerShell` 或 `cmd` 中执行：

```powershell
cd D:\zzk\Java\trae_Test\intelligentaudi_project
mvn spring-boot:run
```

### 6.4 前端页面访问

如果前端已经部署到 Nginx，访问：

```text
http://localhost/intelligentaudi/
```

前端会通过：

- `/intelligentaudi/api/rag/query`

去调用 Java 网关，再由 Java 转发给 Python。

---

## 7. 这套服务的完整调用链

### 7.1 问答链路

1. 前端调用 `/rag/query`
2. Java 在 `RagController` 中拿到当前登录用户
3. Java 把用户 `role` 和 `departmentId` 一起传给 Python
4. Python 先把问题向量化
5. Python 到 Qdrant 里检索相关制度片段
6. Python 把命中的制度片段拼成上下文
7. Python 调用模型生成最终答案
8. Java 再把结果回给前端

### 7.2 文档入库链路

1. 管理员上传制度文件
2. Python 抽取文本内容
3. 对文本进行切块
4. 调用 embedding 模型生成向量
5. 把向量和文本片段一起写入 Qdrant

---

## 8. 你自己能看懂的版本

可以把这套东西理解成：

- Java 只是网关
- Python 才是真正干活的 RAG 服务

更直白一点：

1. 用户提问题
2. 前端把问题发给 Java
3. Java 带着用户身份去问 Python
4. Python 先去制度文档里找答案依据
5. 找到依据后，再让模型生成答案
6. 最后把答案回给前端

它的价值就是：

- 不是让模型乱答
- 而是先查制度，再答问题
- 所以更适合报销制度、审批制度这种企业场景

---

## 9. 面试官可讲版本

可以这样说：

“我在项目中实现了一套基于 RAG 的制度知识问答模块，主要用于企业报销制度和审批知识的智能问答。整体采用 Java + Python 的双服务架构：Java 作为业务网关，负责统一鉴权、获取当前用户角色和部门信息，并将请求转发给 Python 侧的 RAG 服务；Python 侧基于 FastAPI 实现文档入库、文本切块、向量化、向量检索和答案生成。模型接口使用的是 SiliconFlow 提供的 OpenAI 兼容能力，向量存储使用 Qdrant。用户提问时，系统不会直接让大模型自由回答，而是先将问题向量化，再到知识库中检索与当前用户权限匹配的制度片段，最后把检索结果作为上下文交给模型生成答案。这样做可以提升回答的可控性、可解释性，也更贴近真实企业制度问答场景。” 

如果面试官追问“你这次修了什么问题”，可以这样答：

“这次我处理的故障现象是前端调用 RAG 时出现 Internal Server Error。排查后确认问题不在前端，而在 Python RAG 服务侧：一是 `main.py` 存在导入问题，导致 `uvicorn` 启动失败；二是虚拟环境里缺少 `uvicorn` 等依赖；三是原方案依赖独立 Qdrant 服务，但当前机器没有 Docker 和外部 Qdrant 进程，所以向量库不可用。针对这些问题，我修复了启动错误，补齐了依赖，并把 Qdrant 改成本地嵌入式持久化模式，使服务不再依赖独立容器。同时，我把模型能力切换到 SiliconFlow 的 OpenAI 兼容接口，并把健康检查从固定成功改成真实依赖检查，确保能明确发现 Qdrant 或模型配置异常。最后还补了空知识库场景的兜底返回，避免接口再次直接抛 500。” 

---

## 10. 如果后面再次报错，优先检查什么

按下面顺序排查最快：

1. 先查 Python 服务是否启动  
检查：
`http://127.0.0.1:18081/rag/health`

2. 再查健康状态里这两个字段  
- `qdrant_ok`
- `model_api_configured`

3. 再查 Java 网关是否能访问  
检查：
`http://127.0.0.1:8080/rag/health`

4. 如果前端走 Nginx，再查 Nginx 子路径代理  
检查：
`http://127.0.0.1/intelligentaudi/api/rag/health`

5. 如果服务都正常，但答不出内容  
优先检查是否已经调用过 `/rag/ingest` 上传制度文档

6. 如果是“上传文档一直转圈或前端看不到状态码”  
优先检查：
- 文档是否过大
- Python 服务是否仍在运行
- SiliconFlow 接口是否可用
- 前端是否已经更新到最新构建版本

---

## 11. 一句话总结

这套 RAG 模块的本质是：

“先检索制度，再基于制度回答，而不是让模型自由发挥。”
