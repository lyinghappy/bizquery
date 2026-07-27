# BizQuery Core Implementation Design

BizQuery 核心运行时实现设计

# 1. 概述（Overview）

BizQuery 的核心目标是：

接收 Business DSL，根据 Metadata 定义，将业务查询意图转换为可执行查询，并返回标准 Java 查询结果。

BizQuery Core 不负责：

- 生成 Business DSL
- 理解自然语言
- AI 推理
- 业务流程编排
- 数据可视化

BizQuery Core 只负责：

```text
Business DSL

        ↓

Query Runtime

        ↓

QueryResult
```
# 2. 核心执行流程（Execution Flow）

BizQuery Runtime 内部执行流程：

```text
                Business DSL

                     |
                     v

              DSL Parser

                     |
                     v

          Business Query Model

                     |
                     v

          Metadata Resolver

                     |
                     v

              Query Planner

                     |
                     v

             SQL Generator

                     |
                     v

             Query Executor

                     |
                     v

              Result Mapper

                     |
                     v

              QueryResult
```
# 3. Core Module Design

BizQuery Core 采用模块化设计：

```text
bizquery-core

│
├── model
│
├── parser
│
├── metadata
│
├── resolver
│
├── planner
│
├── executor
│
├── result
│
└── runtime
```
# 4. Model Layer

Model Layer 定义 BizQuery 内部查询模型。

它是：

Business DSL 与 Runtime 执行之间的中间模型。

## 4.1 QueryRequest

表示一次业务查询请求。

```java
public class QueryRequest {


    private String dataset;


    private List<String> fields;


    private List<Dimension> dimensions;


    private List<Metric> metrics;


    private List<Filter> filters;

}
```
示例：

```json
{
  "dataset":"park",

  "dimensions":[
    "town"
  ],

  "metrics":[

    {
      "name":"area",
      "aggregation":"sum"
    }

  ]
}
```
## 4.2 Dimension

表示查询维度。

```java
public class Dimension {


    private String name;

}
```
例如：

```json
{
 "name":"town"
}
```
## 4.3 Metric

表示业务指标。

```java
public class Metric {


    private String name;


    private String aggregation;

}
```
例如：

```json
{
 "name":"area",

 "aggregation":"sum"
}
```
## 4.4 Filter

表示过滤条件。

```java
public class Filter {


    private String field;


    private String operator;


    private Object value;

}
```
例如：

```json
{
 "field":"status",

 "operator":"=",

 "value":"active"
}
```
# 5. DSL Parser
## 5.1 职责

DSL Parser 负责：
```text
JSON DSL

    ↓

QueryRequest
```
转换。

## 5.2 接口设计

```java
public interface DSLParser {


    QueryRequest parse(String dsl);


}
```
## 5.3 默认实现

```java
public class JsonDSLParser 
        implements DSLParser {


    @Override
    public QueryRequest parse(String dsl){

        return objectMapper.readValue(
            dsl,
            QueryRequest.class
        );

    }

}
```
# 6. Metadata Layer

Metadata Layer 提供业务语义映射。

职责：

```text
Business Name

       ↓

Physical Mapping
```
## 6.1 DatasetMetadata

描述业务数据集。

```java
public class DatasetMetadata {


    private String name;


    private String table;


    private Map<String,FieldMetadata> fields;


    private Map<String,MetricMetadata> metrics;

}
```
## 6.2 FieldMetadata

描述业务字段。

```java
public class FieldMetadata {


    private String name;


    private String column;


}
```
例如：

```yaml
name:

  column:
    total_area
```
6.3 MetricMetadata

描述业务指标。
```java
public class MetricMetadata {


    private String name;


    private String column;


    private String aggregation;

}
```
# 7. Metadata Resolver
## 7.1 职责

Metadata Resolver 将：
```text
Business Query Model

        ↓

Executable Query Model
```
例如：

DSL：
```json
{
 "metrics":[
   {
    "name":"area",
    "aggregation":"sum"
   }
 ]
}
```

解析：
```yaml
Metadata：

area:

 column:
   total_area
```
转换：
```sql
SUM(total_area)
```
## 7.2 接口设计
```java
public interface MetadataResolver {
    DatasetMetadata resolve(
        String dataset
    );
}
```
# 8. Query Planner
## 8.1 职责

Query Planner 负责：

根据查询需求生成执行计划。

输入：
```text
QueryRequest

+

Metadata
```
输出：
```text
QueryPlan
```
## 8.2 QueryPlan
```java
public class QueryPlan {


    private String table;


    private List<String> selectFields;


    private List<String> groupFields;


    private List<String> conditions;

}
```
# 9. SQL Generator
## 9.1 职责

将：
```text
QueryPlan

       ↓

SQL
```
# 9.2 接口
```java
public interface SQLGenerator {
    String generate(
        QueryPlan plan
    );
}
```
示例：
```text
QueryPlan:

table:

 agriculture_park


select:

 town_name

 sum(total_area)


group:

 town_name
```
生成：
```sql
SELECT

town_name,

SUM(total_area)

FROM agriculture_park

GROUP BY town_name;
```
# 10. Query Executor
## 10.1 职责

执行 SQL。

接口：
```java
public interface QueryExecutor {


    List<Map<String,Object>> execute(
        String sql
    );

}
```
默认实现：

```java
public class JdbcQueryExecutor
        implements QueryExecutor {


}
```
# 11. QueryResult

BizQuery 统一输出模型。

## 11.1 设计目标

不要返回：

- Entity
- DTO
- Map

而返回统一查询结果。

# 11.2 QueryResult
```java
public class QueryResult {


    private List<String> columns;


    private List<Map<String,Object>> rows;

}
```
示例：
```json
{
 "columns":[
    "town",
    "area"
 ],

 "rows":[

    {
      "town":"A镇",
      "area":12000
    }

 ]
}
```
# 12. BizQueryRuntime

Runtime 是核心入口。

## 12.1 API 设计
```java
public interface BizQueryRuntime {


    QueryResult execute(
        QueryRequest request
    );


}
```
调用：
```java
QueryResult result =
    runtime.execute(request);
```
# 13. Runtime 内部实现

核心流程：
```java
public QueryResult execute(
        QueryRequest request){


    DatasetMetadata metadata =
        metadataResolver.resolve(
            request.getDataset()
        );


    QueryPlan plan =
        planner.build(
            request,
            metadata
        );


    String sql =
        sqlGenerator.generate(
            plan
        );


    List<Map<String,Object>> data =
        executor.execute(sql);


    return resultMapper.map(data);

}
```
# 14. MVP 实现范围
第一版本支持：
Dataset

支持：

- 单表查询
Fields

支持：

- 普通字段
Metrics

支持：

- SUM
- COUNT
- AVG
Dimension

支持：

- GROUP BY
Filter

支持：

- =
- <
- IN
Database

支持：

- PostgreSQL
- MySQL
# 15. MVP 不实现内容

第一版本不支持：

- AI DSL生成
- 多表Join
- 自动Metadata生成
- 分布式查询
- 查询缓存
- 权限系统
- 可视化
- Workflow
# 16. 核心设计原则
原则一：Runtime Only

BizQuery 不生产 DSL。

只执行 DSL。

原则二：Metadata 驱动

业务查询逻辑来自：
```text
Business DSL

+

Metadata
```
而不是：
```text
Java代码

+

SQL
```
原则三：输出统一

无论查询什么业务：

最终返回：

QueryResult
原则四：核心保持简单

核心目标：
```text
DSL

↓

QueryResult
```
不要引入无关能力。

# 17. 总结

BizQuery Core 是一个：

面向 Java 的 Business DSL 查询执行运行时。

核心组件：
```text
DSL Parser

      ↓

Query Model

      ↓

Metadata Resolver

      ↓

Query Planner

      ↓

SQL Generator

      ↓

Query Executor

      ↓

QueryResult
```
最终目标：

让 Java 应用从：

接口驱动查询

演进到：

语义驱动查询