# Core API Design

> BizQuery 核心开发者 API 设计

---

# 1. 概述（Overview）

BizQuery 为 Java 应用提供统一的 Business Query 执行接口。

它的核心目标是：

> 开发者只需要提交 Business Query，即可获得标准化的 Java 查询结果。

核心执行流程：

```
Business DSL

      │

      ▼

BizQueryTemplate

      │

      ▼

QueryResult<T>
```

`BizQueryTemplate` 是 BizQuery 面向 Java 应用暴露的核心入口。

---

# 2. API 设计目标（Design Goals）

BizQuery API 遵循以下设计原则。

---

## 2.1 极简入口（Simple Entry Point）

BizQuery 只提供少量核心 API。

开发者不需要了解内部执行过程，例如：

- DSL Parser
- Query Planner
- SQL Generator
- Query Executor

开发者只需要完成：

```
提交业务查询

↓

获取查询结果
```

---

## 2.2 面向业务查询（Business Query First）

BizQuery 接收的是业务查询，而不是数据库操作。

开发者无需直接操作：

- SQL
- 数据表
- JDBC Statement

输入的是：

```
Business DSL
```

而不是：

```
SQL
```

---

## 2.3 统一结果模型（Unified Result Model）

所有查询结果统一返回：

```java
QueryResult<T>
```

应用无需针对不同查询设计不同返回结构。

---

# 3. 核心 API

## 3.1 BizQueryTemplate

`BizQueryTemplate` 是 BizQuery 的核心执行接口。

定义：

```java
public interface BizQueryTemplate {

    QueryResult execute(String dsl);

}
```

---

它负责：

- 接收 Business DSL
- 执行业务查询
- 返回查询结果

---

它不负责：

- 生成 DSL
- 理解自然语言
- 业务逻辑判断
- 数据可视化

---

# 4. 基础使用方式

## 4.1 执行 JSON DSL

示例：

```java
@Autowired
private BizQueryTemplate bizQueryTemplate;


String dsl = """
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
""";


QueryResult result =
        bizQueryTemplate.execute(dsl);
```

---

执行流程：

```
JSON DSL

    ↓

Business Query Model

    ↓

Query Runtime

    ↓

QueryResult
```

---

# 5. BusinessQuery API

除了直接执行 JSON DSL，BizQuery 同时支持 Java 对象形式的 Business Query。

适用于：

- Java 内部调用
- 单元测试
- 程序动态构建查询

示例：

```java
BusinessQuery query =
        new BusinessQuery();

query.setDataset("park");

query.addDimension("town");

query.addMetric(
    "area",
    "sum"
);


QueryResult result =
        bizQueryTemplate.execute(query);
```

---

该方式避免开发者手动拼接 DSL 字符串。

---

# 6. QueryResult

BizQuery 所有查询统一返回：

```java
QueryResult<T>
```

示例：

```java
public class QueryResult<T> {

    private List<T> data;

    private long total;

}
```

---

返回示例：

```json
{
  "data": [
    {
      "town": "A镇",
      "area": 12000
    }
  ],

  "total": 1
}
```

---

`QueryResult` 与具体实现无关。

它不依赖：

- 数据库类型
- SQL
- 查询引擎

---

# 7. Spring Boot 集成

BizQuery 提供：

```
bizquery-spring-boot-starter
```

进行 Spring Boot 集成。

添加依赖：

```xml
<dependency>
    <groupId>io.bizquery</groupId>
    <artifactId>bizquery-spring-boot-starter</artifactId>
</dependency>
```

---

之后可以直接注入：

```java
@Autowired
private BizQueryTemplate bizQueryTemplate;
```

---

业务代码只需要：

```java
QueryResult result =
        bizQueryTemplate.execute(dsl);
```

---

# 8. 异常处理（Error Handling）

BizQuery 提供统一异常模型。

示例：

```java
try {

    QueryResult result =
        bizQueryTemplate.execute(dsl);

}
catch(BizQueryException e){

}
```

---

典型异常：

---

## DSL 参数错误

例如：

- dataset 不存在
- metric 不存在
- field 不存在

---

## 查询执行错误

例如：

- 数据库连接失败
- SQL 执行失败

---

## 元数据错误

例如：

- 数据集映射不存在
- 字段映射不存在

---

# 9. API 边界（API Boundary）

BizQuery 有意保持公开 API 简洁。

公开 API：

```
BizQueryTemplate

        ↓

BusinessQuery

        ↓

QueryResult
```

---

内部实现不属于公开 API：

```
Parser

Validator

Planner

SQL Generator

Executor
```

这些属于 BizQuery Runtime 内部实现。

---

# 10. 未来扩展（Future Extension）

MVP 阶段保持 API 简洁。

未来可以扩展：

---

## 10.1 DSL Builder

提供 Java DSL 构建能力。

例如：

```java
BizQueryBuilder
```

用于：

- Java 动态生成查询
- 类型安全查询


---

## 10.2 多执行引擎

未来支持：

- JDBC
- REST API
- Elasticsearch
- ClickHouse


---

## 10.3 异步查询

未来可能支持：

```java
CompletableFuture<QueryResult>
```

---

以上能力不属于 MVP 范围。

---

# 11. 设计理念（Design Philosophy）

BizQueryTemplate 采用 Java 社区常见的 Template 设计模式。

类似：

- JdbcTemplate
- RedisTemplate
- RestTemplate


框架隐藏复杂执行细节。

开发者只需要关注业务查询。

---

# 一句话总结

> BizQueryTemplate 是 BizQuery 面向 Java 应用提供的统一 Business DSL 执行入口，用于执行动态业务查询并返回标准 Java 查询结果。