## BizQuery

基于 Semantic Layer 的业务查询运行时框架，为传统应用和 AI Agent 提供业务数据查询能力。

--------------------------------------------------------------------

## 一、什么是 BizQuery？
BizQuery 是一个面向业务系统的 Semantic Query Runtime（语义查询运行时）框架。

它通过：
```text
Business DSL
      |
      v
 Semantic Layer
      |
      v
 Database Query
```
将业务查询需求与数据库实现进行解耦。

开发者只需要描述：

查什么业务数据

而不是：

如何编写 SQL 查询数据库

--------------------------------------------------------------------
## 二、为什么需要 BizQuery？

### 1. 传统业务系统无法应对不断变化的查询需求

传统 Java 企业应用通常采用：
```text
Controller
    |
Service
    |
Mapper
    |
Database
```
每增加一个查询需求，通常需要：

- 新增接口
- 编写 Service
- 编写 Mapper
- 编写 SQL
- 发布版本

例如：

用户提出：

查询各个区域产业园区总面积

传统实现：
```java
@GetMapping("/park/statistics")
public Result statistics(){

    return service.statistics();

}
```
Mapper:
```sql
SELECT
    town_name,
    SUM(total_area)
FROM
    agriculture_park
GROUP BY
    town_name
```
--------------------------------------------------------------------
这种模式的问题是：

系统提供的查询能力，取决于开发人员提前设计了哪些接口。

但是现实业务中：

- 管理人员的问题不断变化
- 临时统计需求大量存在
- 不可能提前开发所有查询接口
--------------------------------------------------------------------
### 2. AI 时代，用户查询需求从固定变为动态

随着大模型和 AI Agent 技术的发展，未来用户访问业务系统的方式正在发生变化。

过去：
```text
用户
 |
菜单
 |
固定功能
 |
固定接口
```
未来：
```text
用户
 |
自然语言
 |
AI Agent
 |
动态查询业务数据
```

用户可能提出：

查询今年各区域产业园区产值增长情况

也可能提出：

找出近三年产值增长最快的五个园区

或者：

哪些园区今年没有完成建设目标？

这些问题具有：

不确定性
多样性
临时性

传统系统中的固定 API 很难覆盖。

--------------------------------------------------------------------

### 3. 让 AI 能够安全访问业务数据库

很多 AI 数据查询方案直接采用：
```text
自然语言
      |
      |
    Text2SQL
      |
      |
   Database
```

但是企业数据库通常存在：

- 表结构复杂
- 字段名称不具备业务含义
- 多表关联复杂
- 存在 SQL 安全风险

例如：

数据库字段：
```text
park_area_total
```

业务人员理解的是：
```text
园区总面积
``` 

AI 需要理解：
```text
园区总面积
        |
        |
park_area_total
```
这需要一个业务语义层。

--------------------------------------------------------------------

### 4. BizQuery 提供 Semantic Layer，让业务语义与数据库解耦

BizQuery 引入 Semantic Layer：

```text
业务概念

    |
    |
Metadata

    |
    |
数据库字段
```
例如：

业务字段：
```text
totalArea
```

映射：
```text
column:

total_area
``` 

AI 或业务系统只需要理解：
```text
园区面积
``` 

BizQuery 负责转换：
```text
园区面积

↓

totalArea

↓

total_area

↓

SQL
```
--------------------------------------------------------------------

### 5. BizQuery 的目标

BizQuery 希望实现：

让已有业务系统无需重新设计接口，新的业务徐彤，也无需为各种查询场景一一对应开发接口。通过 Semantic Layer 将业务语义转换为动态查询能力，使 AI 能够理解并访问企业数据。

最终：
```text
用户问题

    |
    |
AI / Agent

    |
    |
Business DSL

    |
    |
BizQuery

    |
    |
SQL

    |
    |
Database    
```
开发人员不再为每一种查询场景开发接口，而是通过：

- Metadata
- Semantic Layer
- Business DSL

提供统一的数据查询能力。

--------------------------------------------------------------------
## 三、核心设计理念
Describe What, Not How

BizQuery 关注：
```text
查询什么
```

而不是：
```text
如何查询
```

例如：

业务 DSL：
```json
{
  "dataset": "park",

  "dimensions": [
    "scopeName"
  ],

  "metrics": [
    {
      "field": "totalArea",
      "aggregation": "SUM"
    }
  ]
}
```

表达：

按区域统计产业园区总面积

而不是：
```sql
SELECT
    scope_name,
    SUM(total_area)
FROM park
GROUP BY scope_name
```
--------------------------------------------------------------------
## 四、整体架构
```text
                 Business System
                       |
                       |
                 BizQueryRuntime
                       |
        +--------------+--------------+
        |                             |
   DSL Parser                  Query Planner
                                      |
                                      |
                              Semantic Layer
                                      |
                                      |
                              SQL Builder
                                      |
                                      |
                              SQLStatement
```
--------------------------------------------------------------------

## 五、核心模块

bizquery-core

核心运行时。

包含：

- DSL模型
- QueryRequest
- QueryPlan
- Metadata模型
- QueryPlanner
- SQLBuilder
- Runtime接口

--------------------------------------------------------------------
bizquery-spring-boot-starter

Spring Boot 自动配置模块。

提供：

- DataSource 自动接入
- Metadata 自动初始化
- Runtime 自动创建

--------------------------------------------------------------------
## 六、快速开始

### 1. 获取源码

目前 BizQuery 尚处于 MVP 开发阶段，需要从源码构建。

git clone https://github.com/lyinghappy/bizquery.git

cd bizquery

mvn clean install

安装完成后，BizQuery 会被安装到本地 Maven 仓库：

~/.m2/repository/com/bizquery/

--------------------------------------------------------------------

### 2. 配置数据库
```yaml
application.yml:

spring:

  datasource:

    url: jdbc:postgresql://localhost:5432/demo

    username: postgres

    password: postgres


bizquery:

  datasets:

    - agriculture_park
```

BizQuery 会自动：

- 读取数据库 Schema
- 生成 Metadata
- 创建查询运行环境

--------------------------------------------------------------------

## 七、执行查询

业务代码只需要：

```java
@Autowired
private BizQueryRuntime runtime;
```
执行：

```java
QueryRequest request = QueryRequest.builder()
                .dataset("park")
                .dimensions(Arrays.asList("scopeNme"))
                .metrics(Arrays.asList(new Metric("total_area","SUM")))
                .filters(Arrays.asList(new Filter("scopeNme","keyword","信息")))
                .build();
SQLStatement result = runtime.execute(request);
```

生成：
```sql
SELECT
    scope_name,
    SUM(total_area)
FROM park
WHERE scope_name LIKE '%信息%'
GROUP BY scope_name
```

--------------------------------------------------------------------

## 八、安全设计

BizQuery 不直接拼接用户输入。

例如：

DSL:

```json
{
 "field":"year",
 "value":2025
}
```

生成：
```sql
WHERE year = #{filters.year}
```

参数：
```json
{
 "filters.year":2025
}
```
避免 SQL Injection。

--------------------------------------------------------------------

## 九、当前支持能力

目前 MVP：

✅ Spring Boot Starter

✅ 自动读取数据库 Schema

✅ Metadata 自动生成

✅ DSL解析

✅ DSL → QueryPlan

✅ QueryPlan → SQL（PostgreSQL）

备注：目前需要MyBatis支持后续的查询执行。

--------------------------------------------------------------------

## 十二、未来规划
### 1. 更多数据库支持

计划支持：

- MySQL
- PostgreSQL
- Oracle
- SQL Server

### 2. 完善 Semantic Layer

支持：

- 字段业务描述
- 指标定义
- 维度定义
- 数据权限

### 3. AI Query Layer

未来：
```text
自然语言

    |

LLM

    |

Business DSL

    |

BizQuery

    |

Database
```

实现：

用自然语言查询已有业务系统数据。

--------------------------------------------------------------------

## 十四、项目状态

当前版本：

v0.0.1 MVP

目标：

让传统 Java 企业系统，以最小改造成本获得动态业务查询能力。

--------------------------------------------------------------------

## License

Apache License 2.0