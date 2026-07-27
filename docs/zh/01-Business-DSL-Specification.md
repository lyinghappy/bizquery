# Business DSL Specification

> Business DSL 协议规范

Business DSL 是业务系统与 Semantic Query 之间的统一查询协议。

它用于描述**业务想查询什么（What）**，而不是**如何查询（How）**。

本规范定义了 Business DSL 应遵循的基本原则，而不是规定具体的 DSL 结构。

任何符合本规范的 Business DSL，都可以被 Semantic Query 执行。

---

# 设计目标（Goals）

Business DSL 应具备以下特性：

- 面向业务（Business-oriented）
- 独立于存储（Storage-independent）
- 独立于编程语言（Language-independent）
- 易于扩展（Extensible）
- 支持版本演进（Versionable）
- 可序列化（Serializable）
- 易于生成（Easy to Generate）
- 易于校验（Easy to Validate）

---

# 核心思想（Core Principle）

Business DSL 描述的是**业务意图（Business Intention）**。

它永远不描述具体实现。

例如：

正确的是：

```
统计各乡镇农业园区总面积
```

而不是：

```sql
SELECT town, SUM(total_area)
FROM tb_park
GROUP BY town
```

Business DSL 表达的是业务语义。

至于如何执行，由 Semantic Query 决定。

---

# 设计原则（Design Principles）

## 原则一：业务优先（Business First）

Business DSL 应描述业务概念，而不是技术概念。

例如：

- 园区
- 企业
- 巡查
- 面积
- 乡镇

而不是：

- 数据表
- 字段名
- SQL 函数
- 数据库对象

业务语义始终高于数据库结构。

---

## 原则二：独立于存储（Storage Independent）

Business DSL 不应依赖任何存储实现。

DSL 中不应出现：

- SQL
- 数据库类型
- JDBC
- ORM
- 索引
- 分区
- 存储优化

无论底层使用 PostgreSQL、MySQL、ClickHouse 或其他数据源，Business DSL 都应保持一致。

---

## 原则三：独立于执行（Execution Independent）

Business DSL 只描述希望得到的业务结果。

不描述查询计划。

不描述执行策略。

执行过程由 BizQuery Runtime 自行决定。

---

## 原则四：声明式（Declarative）

Business DSL 应声明：

> 查询什么（What）

而不是：

> 如何查询（How）

DSL 不应包含任何过程式描述。

---

## 原则五：协议稳定（Stable Protocol）

Business DSL 是业务系统之间的通信协议。

协议应保持长期稳定。

新增能力应优先采用向后兼容的方式扩展。

破坏性修改应通过新的主版本进行演进。

---

## 原则六：可序列化（Serializable）

Business DSL 应支持标准序列化格式。

例如：

- JSON
- YAML

BizQuery 不依赖具体序列化格式。

---

## 原则七：跨语言（Language Neutral）

Business DSL 不属于任何编程语言。

同一份 Business DSL 应能够被不同 Runtime 执行。

例如：

- Java Runtime
- Python Runtime（未来）
- Go Runtime（未来）

语言可以不同。

DSL 保持一致。

---

## 原则八：易于生成（Generator Friendly）

Business DSL 应尽可能保持简单、明确、无歧义。

它应便于各种系统自动生成。

例如：

- AI 应用
- Workflow
- Rule Engine
- Low-code
- 人工编写

BizQuery 不关心 DSL 的来源。

---

# DSL 生产者（Producers）

Business DSL 可以由任何系统生成。

例如：

- AI 应用
- Workflow 引擎
- Rule Engine
- 低代码平台
- 前端应用
- 人工编写

对于 Semantic Query 而言：

所有生产者都是平等的。

---

# DSL 消费者（Consumers）

Business DSL 可以被多个系统消费。

例如：

- BizQuery Runtime
- DSL 校验工具
- 测试工具
- Playground
- 未来其他 Runtime

消费者不应依赖 DSL 的生成方式。

而应仅依赖 DSL 本身。

---

# 版本管理（Versioning）

Business DSL 应支持明确的版本管理机制。

新增能力应保持向后兼容。

只有在协议发生破坏性变化时，才提升主版本号。

---

# 兼容性（Compatibility）

一个合法的 Business DSL，应独立于：

- 数据库类型
- SQL 方言
- ORM 框架
- 编程语言
- 部署环境

底层实现可以变化。

业务语义保持一致。

---

# 核心哲学（Philosophy）

Business DSL 不是 SQL。

Business DSL 不是 API。

Business DSL 不是 ORM。

Business DSL 是**业务语义的表达方式**。

它建立了业务系统与查询运行时之间的统一协议。

---

# 一句话描述

> **Business DSL 定义"查什么"，BizQuery 决定"怎么查"。**
