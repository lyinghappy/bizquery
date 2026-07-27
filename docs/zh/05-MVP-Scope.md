# MVP Scope

> BizQuery v0.1.0 最小可行版本范围定义

---

# 1. 概述（Overview）

BizQuery v0.1.0 是 Business Query Runtime 的第一个验证版本。

该版本的目标不是构建一个完整的数据分析平台，也不是替代现有 ORM 或 SQL 框架。

MVP 的核心目标是验证：

> Java 应用是否可以通过 Business DSL，在运行时执行动态业务查询，并返回标准 Java 查询结果。

核心流程：

```
Business DSL

      │

      ▼

 BizQuery Runtime

      │

      ▼

 QueryResult<T>
```

---

# 2. MVP 目标（Goal）

BizQuery v0.1.0 需要证明以下核心价值：

## 2.1 动态查询能力

业务查询不再依赖提前定义的：

- Controller
- Service
- Mapper
- SQL

而是通过 Business DSL 描述查询需求。

---

## 2.2 业务语义与数据访问分离

业务系统描述：

```
查询什么
```

而不是：

```
如何查询数据库
```

例如：

业务语义：

```
查询各乡镇园区面积
```

转换为：

Business DSL

而不是直接编写 SQL。

---

## 2.3 统一 Java 输出

无论底层如何执行，最终返回统一 Java 查询结果：

```java
QueryResult<T>
```

应用无需关心底层查询实现。

---

# 3. MVP 使用场景（Use Case）

v0.1.0 选择一个典型企业查询场景进行验证。

## 农业园区业务查询

数据库：

```
park
```

数据：

|字段|说明|
|-|-|
|id|编号|
|name|园区名称|
|town|所属乡镇|
|area|园区面积|
|year|年份|

---

用户需求：

> 查询 2025 年各乡镇农业园区总面积


Business DSL：

```json
{
  "dataset": "park",

  "dimensions": [
    "town"
  ],

  "metrics": [
    {
      "name": "area",
      "aggregation": "sum"
    }
  ],

  "filters": [
    {
      "field": "year",
      "operator": "eq",
      "value": 2025
    }
  ]
}
```

执行后返回：

```json
{
  "data": [
    {
      "town": "A镇",
      "area": 12000
    },
    {
      "town": "B镇",
      "area": 8000
    }
  ]
}
```

---

# 4. MVP 支持范围（In Scope）

## 4.1 DSL 输入

支持：

- JSON Business DSL

例如：

```json
{
  "dataset": "park",
  "dimensions": [
    "town"
  ],
  "metrics": [
    {
      "name": "area",
      "aggregation": "sum"
    }
  ]
}
```

---

## 4.2 数据源

v0.1.0 支持：

- JDBC 数据源

目标数据库：

- PostgreSQL
- MySQL

---

## 4.3 查询能力

支持：

### Dataset

指定业务数据集。

例如：

```
park
```

---

### Dimension

支持业务维度。

例如：

```
town
year
```

---

### Metric

支持指标计算。

例如：

```
sum(area)

count(id)

avg(value)
```

---

### Filter

支持基础过滤条件。

例如：

```json
{
 "field":"year",
 "operator":"eq",
 "value":2025
}
```

支持：

- eq
- ne
- gt
- ge
- lt
- le

---

### Group Query

支持基于 Dimension 的分组统计。

例如：

```
按乡镇统计面积
```

---

# 5. MVP API 目标（API Goal）

BizQuery 对开发者提供简单调用方式。

示例：

```java
@Autowired
BizQueryClient client;


QueryResult result =
        client.execute(dsl);
```

开发者只需要：

1. 提供 Business DSL
2. 调用 BizQuery
3. 获取 QueryResult

---

# 6. MVP 模块范围（Modules）

v0.1.0 计划包含：

```
bizquery

├── bizquery-core

├── bizquery-json

├── bizquery-jdbc

└── bizquery-spring-boot-starter
```

---

## bizquery-core

核心模型模块。

负责：

- Business Query Model
- QueryResult
- 基础接口


不依赖：

- Spring
- JSON
- JDBC

---

## bizquery-json

JSON 解析模块。

负责：

```
JSON DSL

    ↓

Business Query Model
```

---

## bizquery-jdbc

JDBC 执行模块。

负责：

```
Business Query Model

        ↓

SQL

        ↓

Database

        ↓

Result
```

---

## bizquery-spring-boot-starter

Spring Boot 集成模块。

提供：

自动配置。

---

# 7. 明确不支持范围（Out of Scope）

为了保持 MVP 简洁，以下能力暂不支持。

---

## AI 能力

不支持：

- Prompt
- LLM 调用
- Agent
- DSL 自动生成


原因：

AI 属于 Business DSL Producer。

不是 BizQuery Runtime 的职责。

---

## BI 能力

不支持：

- Dashboard
- 图表
- 报表设计器
- 数据可视化


---

## 复杂查询

暂不支持：

- Join
- Nested Query
- Window Function
- 多层聚合


---

## 多数据源

暂不支持：

- Elasticsearch
- ClickHouse
- REST API
- 图数据库


---

## Metadata 平台

暂不支持：

- 元数据管理系统
- 可视化配置
- 本体论平台


MVP 阶段只需要简单配置。

---

# 8. MVP 成功标准（Success Criteria）

BizQuery v0.1.0 是否成功，不以代码规模衡量。

核心验证指标：

---

## 开发体验

一个 Java 开发者能够在：

```
30 分钟以内
```

完成：

- 引入依赖
- 配置数据库
- 定义数据模型
- 提交 Business DSL
- 获取查询结果

---

## 技术验证

能够完成：

```
Business DSL

        ↓

BizQuery

        ↓

SQL

        ↓

Database

        ↓

QueryResult
```

完整闭环。

---

## 价值验证

证明：

对于动态业务查询场景：

BizQuery 可以减少：

- 重复接口开发
- 重复 SQL 编写
- 查询逻辑散落


---

# 9. MVP 设计原则

## 小核心

v0.1.0 保持核心简单。

优先验证：

```
Business DSL

↓

QueryResult
```

---

## 不追求完整

MVP 不试图成为：

- BI 平台
- ORM 框架
- AI 平台

---

## 为未来扩展保留接口

未来可以扩展：

- AI DSL Generator
- Metadata Engine
- Multiple Data Source
- Query Optimizer

但这些不进入 MVP。

---

# 一句话总结

> BizQuery v0.1.0 的目标，是用最小实现证明：Java 后端可以通过 Business DSL 执行动态业务查询，并返回标准 Java 查询结果。