# BizQuery AI

BizQuery AI 是 BizQuery 体系中的 AI 能力模块。

它负责将用户的自然语言问题转换为结构化的 BizQuery DSL，使 AI 能够理解业务数据并生成标准化的查询请求。

BizQuery AI 不直接生成 SQL，也不负责数据库访问。

---

## 一、为什么需要 BizQuery AI？

传统的 Text2SQL 通常采用：

```text
用户问题
   ↓
LLM
   ↓
SQL
   ↓
数据库
```
这种方式简单直接，但也存在一些问题：

- LLM 需要直接理解数据库结构
- LLM 需要生成具体 SQL
- 不同数据库的 SQL 方言存在差异
- SQL 生成与业务语义耦合
- SQL 的安全性、可控性和验证比较困难

BizQuery AI 采用另一种方式：
```text
用户问题
↓
LLM
↓
BizQuery DSL
↓
BizQuery Runtime
↓
SQL
↓
数据库
```
LLM 不直接操作数据库，也不需要生成 SQL。

它只负责：

理解用户问题，并生成结构化的业务查询 DSL。

SQL 的生成和执行交给 BizQuery Runtime。

-----------------------------------------
## 二、核心思想

BizQuery AI 的核心思想是：

让 LLM 理解业务查询，而不是直接生成数据库查询语言。

例如用户提出：

查询 A 级园区数量最多的乡镇，按照数量降序排列，取前 10 个。

LLM 不需要生成：

```sql
SELECT ...
FROM ...
GROUP BY ...
ORDER BY ...
LIMIT ...
```
而是生成 BizQuery DSL：
```json
{
  "dataset": "mvParkQuery",
  "dimensions": [
    "townName"
  ],
  "metrics": [
    {
      "name": "parkCount",
      "field": "parkBSM",
      "aggregation": "COUNT"
   }
  ],
  "filters": [
    {
      "field": "level",
      "operator": "EQ",
      "value": "A"
    }
  ],
  "sorts": [
    {
      "field": "parkCount",
      "direction": "DESC"
    }
  ],
  "limit": 10
}
```
然后由 BizQuery Runtime 将 DSL 转换为 QueryPlan，再生成 SQL。

-----------------------------------------
## 三、整体架构

BizQuery AI 当前采用简单的两阶段查询流程：
```text
                    用户问题
                       │
                       ↓
              ┌─────────────────┐
              │  DatasetRouter  │
              └────────┬────────┘
                       │
                  Dataset
                       │
                       ↓
             ┌──────────────────┐
             │ DSLPromptBuilder │
             └────────┬─────────┘
                      │
                      ↓
                     LLM
                      │
                      ↓
                 BizQuery DSL
                      │
                      ↓
               BizQuery Runtime
                      │
                      ↓
                     SQL
```
第一阶段：Dataset 意图识别

首先根据用户问题，从可用数据集中选择最合适的数据集。

例如：

用户：

查询园区数量最多的乡镇

可能得到：

mvParkQuery

DatasetRouter 负责完成这一过程。

第二阶段：生成 BizQuery DSL

确定 Dataset 后，再根据该 Dataset 的 Metadata 和 Projection 信息生成 DSL。

例如：
```text
DatasetMetadata
+
ProjectionMetadata
+
用户问题
↓
Prompt
↓
LLM
↓
BizQuery DSL
```
这样可以避免一次性将所有数据库结构交给 LLM。

--------------------------------------
## 四、Schema 自动发现

BizQuery AI 不要求开发人员手工配置：
```text
dimension
metric
filter
```

而是尽可能从数据库自动发现 Metadata。

例如数据库中存在：
```text
mv_park_query

BSM
ZLDWMC
LEVEL
ADDRESS
```

数据库字段注释：
```text
BSM     → 园区标识码
ZLDWMC   → 所属单位
LEVEL    → 园区等级
ADDRESS  → 园区地址
```

经过 Schema Discovery 后，可以形成：
```text
parkBSM     → 园区标识码
organization → 所属单位
level       → 园区等级
address     → 园区地址
```
LLM 看到的是业务字段，而不是单纯的数据库字段。

--------------------------------------------

## 五、Projection

BizQuery AI 支持使用 BizQuery 中定义的 Projection。

例如：

```yaml
datasets:
- name: mvParkQuery
  projections:
    - name: baseInformation
      fields:
        - parkBSM
        - parkName
        - level
        - address
        - previewUrl
```

Projection 可以用于描述：

一个业务场景下允许使用的数据字段集合。

因此 AI 可以根据 Projection 理解当前 Dataset 可以提供哪些业务数据。

--------------------------------------------------------

## 六、LLM Client

BizQuery AI 不绑定具体的大模型。

目前采用 OpenAI Compatible API 作为统一接口。

因此只要模型服务支持类似：

```text
POST /chat/completions
```

即可接入。

例如：
```text
OpenAI Compatible API
Ollama
vLLM
Qwen
DeepSeek
其他兼容 Chat Completions 协议的模型服务
```

核心接口：

```java
public interface LLMClient {

    String chat(ChatRequest request);
}
```

BizQuery AI 不通过 switch-case 判断具体模型。

而是通过统一的 HTTP API 接入模型服务。

----------------------------------------------------

## 七、配置

BizQuery AI 本身是一个纯 Java 模块，不依赖 Spring。

例如：

```yaml
bizquery:
  ai:
    endpoint: http://localhost:11434/v1
    model: qwen3
    api-key:
    temperature: 0
```

如果使用 Ollama 等本地模型服务，可以不配置 API Key。

如果使用 OpenAI Compatible API，则可以配置：

```yaml
bizquery:
ai:
llm:
endpoint: https://api.xxx.com/v1
model: xxx
api-key: xxx
```

-----------------------------------------------------

## 八、模块关系

BizQuery AI 不依赖 bizquery-spring-boot-starter。

模块关系：

```text
bizquery-core
↑
│
bizquery-ai
↑
│
bizquery-spring-boot-starter
```

其中：

#### bizquery-core

负责：

- BizQuery DSL
- Metadata
- QueryPlan
- SQL Builder
- 查询运行时

#### bizquery-ai

负责：

- LLM Client
- Dataset Router
- Prompt Builder
- DSL Generator
- AI 查询流程
- 
#### bizquery-spring-boot-starter

负责：

- Spring Boot 自动配置
- Bean 注册
- 配置文件绑定
- 将 BizQuery 集成到 Spring Boot 应用

因此：

bizquery-ai 可以脱离 Spring Boot 独立使用。

-----------------------------------------------------

## 九、当前定位

BizQuery AI 目前仍处于早期阶段。

当前重点是验证：

```text
Database Schema
↓
Metadata
↓
Prompt
↓
LLM
↓
BizQuery DSL
```

这一技术路线是否能够稳定工作。

当前已经具备：

- OpenAI Compatible LLM Client
- Ollama 等兼容服务接入
- Dataset 自动发现
- Dataset 意图识别
- Dataset Prompt
- DSL Prompt
- DSL Generator
- Projection Metadata
- BizQuery DSL 生成

正在完善：

- LLM 输出容错
- 多轮查询
- 查询结果解释
- AI 查询工作流
- Text2SQL 能力
- AI Database Query Skill

------------------------------------------------------------------------
## 十二、未来方向

BizQuery AI 不仅仅希望实现：

Text → DSL

未来可以进一步扩展为：
```text
                    用户问题
                       │
                       ↓
                  Intent Router
                       │
          ┌────────────┼────────────┐
          ↓            ↓            ↓
       业务查询       知识问答      联网搜索
          │
          ↓
      Dataset Router
          │
          ↓
       DSL Generator
          │
          ↓
     BizQuery Runtime
          │
          ↓
        Database
```

最终形成一个简单的 AI 查询工作流。