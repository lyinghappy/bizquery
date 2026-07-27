# Business Query Model

> Business Query 的抽象模型

Business Query Model 定义了 Business DSL 的核心组成。

它描述的是**业务查询由哪些概念构成**，而不是 DSL 如何序列化。

JSON、YAML、Java 对象等，都只是 Business Query Model 的不同表达形式。

Semantic Query 始终围绕 Business Query Model 进行解析、校验与执行。

---

# 设计目标（Goals）

Business Query Model 应具备以下特点：

- 面向业务，而非数据库
- 面向模型，而非序列化格式
- 易于理解
- 易于扩展
- 易于映射到不同数据源
- 易于 AI、规则引擎等系统生成

---

# 核心思想（Core Idea）

一次业务查询，本质上是对业务对象的一次描述。

例如：

> 统计今年各乡镇农业园区总面积。

从业务角度来看，它包含了几个基本问题：

- 查询哪个业务对象？
- 查询哪些业务属性？
- 是否需要统计？
- 是否需要分组？
- 是否需要过滤？
- 是否需要排序？
- 是否需要限制返回数量？

Business Query Model 正是对这些业务要素进行统一抽象。

---

# 整体结构（Overview）

一个 Business Query 由以下几个部分组成：

```
Business Query
│
├── Dataset
├── Dimensions
├── Metrics
├── Filters
├── Orders
├── Limit
└── Options
```

所有业务查询都可以表示为这些基础元素的组合。

---

# 核心组成（Core Components）

## Dataset

Dataset 表示本次查询的业务对象。

例如：

- 园区
- 企业
- 巡查
- 项目
- 地块

Dataset 描述的是业务实体。

它不是数据库。

不是数据表。

也不是 Schema。

一个 Business Query 应至少包含一个 Dataset。

---

## Dimension

Dimension（维度）表示业务分析的观察角度。

例如：

- 年份
- 月份
- 乡镇
- 园区类型
- 企业类别

Dimension 通常用于：

- 分类
- 分组
- 统计分析

一个查询可以包含多个 Dimension。

---

## Metric

Metric（指标）表示需要统计或计算的业务指标。

例如：

- 面积
- 数量
- 金额
- 长度
- 人数

Metric 可以采用不同的聚合方式，例如：

- 求和（Sum）
- 平均值（Average）
- 最大值（Maximum）
- 最小值（Minimum）
- 计数（Count）

Metric 描述的是业务指标，而不是数据库字段。

---

## Filter

Filter（过滤条件）用于限定查询范围。

例如：

- 年份 = 2025
- 状态 = 正常
- 面积 > 1000
- 企业类型 = 龙头企业

Filter 描述的是业务约束。

而不是数据库 WHERE 子句。

---

## Order

Order（排序）用于定义查询结果的排序规则。

例如：

- 按面积降序
- 按名称升序
- 按时间倒序

排序属于查询行为，而不是业务语义。

因此，它独立于 Dataset、Dimension 和 Metric。

---

## Limit

Limit 用于限制返回结果数量。

例如：

- Top 10
- 前 100 条
- 分页查询

Limit 不影响业务含义。

它只影响最终返回的数据规模。

---

## Options

Options 表示查询执行时的一些可选配置。

例如：

- 是否返回总数
- 是否返回空值
- 是否启用缓存
- 是否开启调试模式

Options 不属于业务语义。

而属于查询运行时配置。

因此，它与业务模型保持解耦。

---

# Business Query 的组成关系

Business Query 可以理解为：

```
Business Query
        │
        ▼
  查询哪个业务对象（Dataset）
        │
        ▼
 查询哪些业务指标（Metrics）
        │
        ▼
 从哪些角度分析（Dimensions）
        │
        ▼
 满足哪些业务条件（Filters）
        │
        ▼
 如何组织结果（Order / Limit）
```

这是 Business Query 最基本的组成方式。

---

# 模型特点（Characteristics）

## 面向业务

Business Query Model 描述业务，而不是数据库。

业务对象保持长期稳定。

数据库实现可以不断变化。

---

## 独立于存储

无论底层采用：

- PostgreSQL
- MySQL
- Oracle
- ClickHouse
- Elasticsearch
- REST API

Business Query Model 保持一致。

---

## 独立于序列化格式

Business Query 可以表示为：

- JSON
- YAML
- Java 对象
- Python 对象
- Protocol Buffers

序列化格式不会影响模型本身。

---

## 易于扩展

未来可以增加更多业务能力，例如：

- Join
- Having
- Window
- Union
- Calculated Metric
- Nested Query

扩展新的模型元素，不应破坏已有模型。

---

# 与 SQL 的关系

Business Query Model 并不是 SQL 的抽象。

SQL 描述的是：

> 如何访问数据。

Business Query 描述的是：

> 希望得到什么业务结果。

SQL 是执行语言。

Business Query 是业务语义模型。

Semantic Query Runtime 负责完成：

```
Business Query
        │
        ▼
Execution Plan
        │
        ▼
Data Source
        │
        ▼
QueryResult
```

应用无需关心具体执行过程。

---

# Philosophy

Business Query Model 是整个 Semantic Query 的核心抽象。

它统一描述业务查询。

DSL、JSON、YAML、Java 对象等，都只是这一模型的不同表达方式。

Semantic Query 始终围绕 Business Query Model 构建统一的查询运行时。

---

# 一句话描述

> **Business Query Model 定义"业务查询是什么"，而不是"业务查询如何表示"。**