# JSON Mapping

> Business Query Model 的 JSON 映射规范

---

# 概述（Overview）

Business Query Model 是 BizQuery 的核心业务模型。

为了便于系统之间传输和存储，Business Query Model 可以采用多种序列化方式进行表达，例如：

- JSON
- YAML
- Protocol Buffers
- Java Object

其中，JSON 是 BizQuery 默认推荐的序列化格式。

本规范定义 **Business Query Model 与 JSON 之间的映射关系**。

---

# 设计目标（Goals）

JSON Mapping 应满足以下目标：

- 保持与 Business Query Model 一一对应
- 保持业务语义完整
- 独立于数据库实现
- 易于 AI 生成
- 易于程序解析
- 易于版本演进

JSON Mapping 不定义新的业务概念。

它只是 Business Query Model 的一种表示方式。

---

# 映射关系（Mapping Relationship）

Business Query Model 与 JSON 的关系如下：

```
Business Query Model

        │

        ▼

 JSON Mapping

        │

        ▼

 Business DSL JSON
```

BizQuery Runtime 接收到 JSON 后，应首先恢复为 Business Query Model，再进入后续执行流程。

因此，BizQuery 执行的是 Business Query Model，而不是 JSON 本身。

---

# Mapping Rules

## Dataset

Business Query Model

```
Dataset
```

JSON

```json
{
  "dataset": "park"
}
```

一个 Dataset 对应一个 JSON 字段。

Dataset 使用业务名称表示业务对象。

不得使用数据库表名。

---

## Dimensions

Business Query Model

```
Dimension[]
```

JSON

```json
{
  "dimensions": [
    "town",
    "year"
  ]
}
```

多个 Dimension 按数组表示。

数组顺序表示业务维度顺序。

---

## Metrics

Business Query Model

```
Metric[]
```

JSON

```json
{
  "metrics": [
    {
      "name": "area",
      "aggregation": "sum"
    }
  ]
}
```

每个 Metric 对应一个对象。

Metric 至少包含：

- 指标名称
- 聚合方式

未来允许增加更多属性。

---

## Filters

Business Query Model

```
Filter[]
```

JSON

```json
{
  "filters": [
    {
      "field": "year",
      "operator": "eq",
      "value": 2025
    }
  ]
}
```

Filter 使用对象表示。

每一个 Filter 对应一个业务条件。

多个 Filter 使用数组表示。

---

## Orders

Business Query Model

```
Order[]
```

JSON

```json
{
  "orders": [
    {
      "field": "area",
      "direction": "desc"
    }
  ]
}
```

Order 描述结果排序方式。

排序规则保持数组顺序。

---

## Limit

Business Query Model

```
Limit
```

JSON

```json
{
  "limit": 10
}
```

Limit 使用数值表示返回记录数量。

---

## Options

Business Query Model

```
Options
```

JSON

```json
{
  "options": {
    "returnTotal": true
  }
}
```

Options 表示 Runtime 配置。

它不影响业务语义。

---

# 完整 Mapping 示例

业务需求：

> 查询 2025 年各乡镇农业园区总面积。

对应的 Business DSL JSON：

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

BizQuery Runtime 的处理流程：

```
Business DSL JSON

        │

        ▼

JSON Parser

        │

        ▼

Business Query Model

        │

        ▼

Validator

        │

        ▼

Query Planner

        │

        ▼

Executor

        │

        ▼

QueryResult
```

JSON 在整个执行过程中仅作为数据交换格式。

Business Query Model 始终是 BizQuery Runtime 的核心对象。

---

# 向后兼容（Backward Compatibility）

Business DSL JSON 应保持向后兼容。

新增能力应优先采用新增字段的方式扩展。

避免修改已有字段的语义。

当协议发生破坏性变更时，应提升主版本号。

推荐在 DSL 中显式声明版本：

```json
{
  "version": "1.0"
}
```

---

# 扩展原则（Extensibility）

未来新增模型元素时，应遵循相同的 Mapping 规则。

例如：

- Join
- Having
- Window
- Nested Query
- Calculated Metric

新增能力应保持：

- 结构一致
- 命名一致
- 向后兼容

避免影响已有 DSL 的解析。

---

# Philosophy

Business Query Model 是业务查询的抽象模型。

JSON 是 Business Query Model 的一种序列化表示。

BizQuery Runtime 解析 JSON，恢复 Business Query Model，并完成后续查询执行。

因此：

Business Query Model 是核心。

JSON 只是载体。

---

# 一句话描述

> **JSON 用于表示 Business Query Model，BizQuery Runtime 负责执行 Business Query Model。**