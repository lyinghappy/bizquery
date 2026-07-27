# BizQuery

> ** Business DSL 运行时（Business DSL Runtime）**

BizQuery 是一个轻量级开源框架。

它接收 Business DSL，执行业务查询，并返回标准查询结果。

BizQuery **不负责生成 DSL**。

它唯一的职责，就是**执行 DSL**。

---

# 愿景（Vision）

## 设计理念

业务系统应该描述"查什么"，而不是"怎么查"。

## 背景

企业应用正在从**固定接口**逐步演进到**动态业务查询**。

传统 Java 后端通常采用如下架构：

```
Controller
      │
      ▼
Service
      │
      ▼
Mapper
      │
      ▼
Database
```

每新增一个业务查询，通常都意味着需要新增：

- 一个接口（Controller）
- 一个 Service 方法
- 一个 Mapper 方法
- 一段 SQL

随着业务不断发展，查询接口越来越多，系统维护成本持续增加。

与此同时，AI、大模型、工作流、规则引擎、低代码平台等技术的发展，使得**动态生成业务查询**成为一种越来越普遍的能力。

例如：

AI 可以根据用户提问：

> 查询今年各乡镇农业园区总面积

生成如下 Business DSL：

```json
{
    "dataset": "park",
    "dimensions": ["town"],
    "metrics": [
        {
            "field": "area",
            "aggregation": "sum"
        }
    ]
}
```

当然，Business DSL 并不仅仅来自 AI。

它也可以来自：

- AI 应用
- 工作流引擎
- 规则引擎
- 低代码平台
- 前端页面
- 人工编写

因此，企业应用真正需要解决的问题已经不是：

> **如何生成业务查询？**

而是：

> **如何在 Java 后端统一、安全、稳定地执行业务查询？**

Semantic Query 正是为了解决这个问题而设计。

---

# 使命（Mission）

为 Java 应用提供统一的 Business DSL 执行运行时。

让开发者无需为每一种业务统计编写新的 Service、Mapper 和 SQL，而是通过统一运行时完成业务查询。

整个执行流程如下：

```
Business DSL
       │
       ▼
    BizQuery
       │
       ▼
QueryResult<T>
```

BizQuery 只关注执行。

仅此而已。

---

# 框架职责（Scope）

BizQuery 负责：   

- 解析 Business DSL
- 校验 DSL 合法性
- 解析业务元数据（Business Metadata）
- 构建查询执行计划（Query Plan）
- 执行查询
- 映射查询结果
- 返回统一 Java 查询对象

除此之外，不属于框架职责。

---

# 不负责什么（Out of Scope）

BizQuery **不是**：

- AI 框架
- Agent 框架
- Workflow 引擎
- Prompt 框架
- Text2SQL 框架
- BI 平台
- Dashboard
- ORM 框架
- CRUD 框架
- Metadata 管理平台
- 可视化建模工具

这些系统都可以生成 Business DSL。

而 BizQuery 只负责消费并执行 Business DSL。

---

# 核心概念

## Business DSL

Business DSL 描述的是**业务意图（Business Intention）**。

它独立于：

- SQL
- 数据库
- ORM
- 存储实现

Business DSL 是一种业务查询协议。

它属于业务系统，而不是 BizQuery。

---

## Business Metadata

Business Metadata 描述的是**业务语义**。

开发者描述的是：

```
园区
企业
巡查
乡镇
面积
```

而不是：

```
tb_park
enterprise_info
inspection_record
total_area
```

BizQuery 负责将业务语义解析为可执行的数据查询。

---

## Query Runtime

BizQuery 是 Business DSL 的执行运行时。

它负责把 Business DSL 转换为具体的数据访问操作。

当返回统一的 Java 查询结果后，它的职责即结束。

---

# 设计原则（Design Principles）

## 原则一：只负责执行（Execution Only）

BizQuery 只执行 Business DSL。

它不生成 DSL。

不理解自然语言。

不参与业务决策。

---

## 原则二：业务优先（Business First）

开发者描述的是业务概念。

数据库结构只是实现细节。

应用应该围绕业务语义构建，而不是围绕数据库表结构构建。

---

## 原则三：DSL 是协议（DSL Is A Protocol）

Business DSL 属于业务系统。

不属于框架。

任何能够产生 Business DSL 的系统，都可以使用 BizQuery。

---

## 原则四：Java 是唯一输出（Java Is The Output）

BizQuery 的输出永远是 Java 查询结果。

而不是：

- Dashboard
- 图表
- HTML
- SQL 脚本

统一输出：

```java
QueryResult<T>
```

---

## 原则五：执行方式可扩展（Pluggable Execution）

SQL 只是其中一种执行方式。

未来可以支持：

- PostgreSQL
- MySQL
- Oracle
- ClickHouse
- Elasticsearch
- REST API
- 图数据库
- 其他数据源

执行方式可以变化。

BizQuery 保持不变。

---

## 原则六：保持核心简单（Keep The Core Small）

核心框架只负责：

Business DSL → QueryResult

任何与此无关的能力，都应该作为扩展，而不是进入核心。

一个小而稳定的核心，比一个功能庞杂的框架更具有生命力。

---

# 生态定位（Ecosystem）

BizQuery 是整个业务语义生态中的**执行层（Execution Layer）**。

```
              自然语言
                  │
                  ▼
     Semantic DSL Generator（可选）
                  │
                  ▼
            Business DSL
                  │
                  ▼
=================================   
                BizQuery  
=================================
                  │
                  ▼
          QueryResult<T>
                  │
                  ▼
      Spring Boot 应用
```

BizQuery 只有一个输入：

Business DSL。

DSL 如何产生，不属于 BizQuery 的职责。    

---

# 核心思想（Philosophy）

将：

**业务意图** 与 **查询执行** 分离。

将：

**DSL 生成** 与 **DSL 执行** 分离。

将：

**业务语义** 与 **数据库实现** 分离。

通过统一运行时，为 Java 应用提供一致、安全、可扩展的业务查询能力。

---

# 一句话描述

> **执行 Business DSL，返回 Java 查询结果。**

仅此而已。

---

# 长期愿景（Long-term Vision）

未来的企业应用，不应该不断增加新的查询接口。

而应该通过统一的 Business DSL Runtime 执行业务查询。

BizQuery 希望成为 Java 世界中连接**业务语义**与**数据访问**之间的基础运行时。
