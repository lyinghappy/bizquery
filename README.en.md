## BizQuery

A Semantic Layer based Business Query Runtime Framework that enables traditional applications and AI Agents to access business data through semantic queries.

--------------------------------------------------------------------

## 1. What is BizQuery?

BizQuery is a Semantic Query Runtime Framework designed for business applications.

It decouples business query requirements from database implementation through:
```text
Business DSL
      |
      v
 Semantic Layer
      |
      v
 Database Query
```
With BizQuery, developers only need to describe:

What business data to query

instead of:

How to write SQL to query the database

--------------------------------------------------------------------

## 2. Why BizQuery?

### 2.1 Traditional Business Applications Cannot Handle Continuously Changing Query Requirements

Traditional Java enterprise applications usually follow this architecture:
```text
Controller
    |
Service
    |
Mapper
    |
Database
```
Whenever a new query requirement appears, developers usually need to:

- Add a new API
- Implement Service logic
- Create Mapper methods
- Write SQL statements
- Release a new application version

For example:

User request:

Query the total area of industrial parks by region.

Traditional implementation:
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
The problem with this approach is:

The query capabilities of a system are limited by the APIs that developers have designed in advance.

However, in real-world business scenarios:

- Management users ask constantly changing questions
- Temporary and uncertain analysis requirements are common
- It is impossible to develop APIs for every possible query scenario in advance

--------------------------------------------------------------------

### 2.2 In the AI Era, User Queries Are Becoming Dynamic

With the rapid development of Large Language Models and AI Agents, the way users interact with business systems is changing.

Previously:
```text
User
 |
Menu
 |
Fixed Features
 |
Fixed APIs
```
Future:
```text
User
 |
Natural Language
 |
AI Agent
 |
Dynamic Business Data Query
```

Users may ask:

```text
Analyze the growth of industrial park output value across regions this year.
```
Or:
```text
Find the five parks with the fastest growth over the past three years.
```
Or:
```text
Which parks failed to achieve their annual development goals?
```

These queries are:

- Uncertain
- Diverse
- Temporary

Traditional fixed APIs are difficult to cover these scenarios.

--------------------------------------------------------------------

### 2.3 Enable AI to Safely Access Business Databases

Many AI-based data query solutions directly adopt:

```text
Natural Language
      |
      |
    Text2SQL
      |
      |
   Database
```
However, enterprise databases usually have challenges:

- Complex database structures
- Field names without business meaning
- Complex relationships between tables
- Potential SQL security risks

For example:

Database field:

total_area

Business users understand it as:

Total Industrial Park Area

AI needs to understand:

```text
Total Industrial Park Area
        |
        |
total_area
```
This requires a Business Semantic Layer.

--------------------------------------------------------------------

### 2.4 BizQuery Provides a Semantic Layer to Decouple Business Semantics from Databases

BizQuery introduces a Semantic Layer:

```text
Business Concepts

    |
    |
Metadata

    |
    |
Database Fields
```

For example:

Business field:
```text
totalArea
```

Mapping:

```text
column:

total_area
```
AI or business applications only need to understand:

```text
Industrial Park Area
```

BizQuery handles the transformation:

```text
Industrial Park Area

↓

totalArea

↓

total_area

↓

SQL
```
--------------------------------------------------------------------

### 2.5 The Goal of BizQuery

BizQuery aims to achieve:

Enable existing business systems without redesigning APIs, and allow new applications to avoid creating dedicated APIs for every query scenario. Through a Semantic Layer, BizQuery transforms business semantics into dynamic query capabilities, enabling AI systems to understand and access enterprise data.

The overall workflow:

```text
User Question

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
Developers no longer need to build APIs for every query scenario.

Instead, BizQuery provides unified data query capabilities through:

- Metadata
- Semantic Layer
- Business DSL
--------------------------------------------------------------------
## 3. Core Design Philosophy
Describe What, Not How

BizQuery focuses on:

```text
What to query
```

rather than:

```text
How to query
```

For example:

Business DSL:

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
This represents:

```text
Calculate the total industrial park area grouped by region.
```

Instead of directly writing SQL:

```sql
SELECT
    scope_name,
    SUM(total_area)
FROM park
GROUP BY scope_name
```
BizQuery separates business requirements from database implementation details.

--------------------------------------------------------------------

## 4. Architecture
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
The execution flow:

```text
Business Request

        |
        v

Business DSL

        |
        v

Query Planning

        |
        v

Semantic Mapping

        |
        v

SQL Generation

        |
        v

Database Query
```
--------------------------------------------------------------------
## 5. Core Modules
bizquery-core

The core runtime module.

It contains:

- DSL models
- QueryRequest
- QueryPlan
- Metadata models
- QueryPlanner
- SQLBuilder
- Runtime interfaces

--------------------------------------------------------------------

bizquery-spring-boot-starter

Spring Boot auto-configuration module.

It provides:

- Automatic DataSource integration
- Metadata initialization
- Runtime bean creation

--------------------------------------------------------------------
## 6. Quick Start
### 6.1 Get Source Code

BizQuery is currently in the MVP development stage and needs to be built from source.

--------------------------------------------------------------------
```text
git clone https://github.com/lyinghappy/bizquery.git

cd bizquery

mvn clean install
```

After installation, BizQuery will be installed into the local Maven repository:
```text
~/.m2/repository/com/bizquery/
```
--------------------------------------------------------------------
### 6.2 Configure Database

application.yml
```yaml
spring:

  datasource:

    url: jdbc:postgresql://localhost:5432/demo

    username: postgres

    password: postgres


bizquery:

  datasets:

    - park
```
--------------------------------------------------------------------

BizQuery will automatically:

- Discover database schema
- Generate Metadata
- Initialize the query runtime environment

--------------------------------------------------------------------
## 7. Execute Query

Business applications only need:

```java
@Autowired
private BizQueryRuntime runtime;
```
Execute a query:

```java
QueryRequest request = QueryRequest.builder()
                .dataset("park")
                .dimensions(Arrays.asList("scopeNme"))
                .metrics(Arrays.asList(
                    new Metric("total_area","SUM")
                ))
                .filters(Arrays.asList(
                    new Filter(
                        "scopeNme",
                        "keyword",
                        "Information"
                    )
                ))
                .build();


SQLStatement result =
        runtime.execute(request);
```
Generated SQL:

```sql
SELECT
    scope_name,
    SUM(total_area)
FROM park
WHERE scope_name LIKE '%Information%'
GROUP BY scope_name
```
--------------------------------------------------------------------
## 8. Security Design
```
BizQuery does not directly concatenate user input into SQL statements.

For example:

Business Query:

```json
{
 "field":"year",
 "value":2025
}
```
Generated SQL:

```sql
WHERE year = #{filters.year}
```
Parameters:

```json
{
 "filters.year":2025
}
```

By using parameterized queries, BizQuery prevents SQL Injection risks.

--------------------------------------------------------------------
## 9. Current Features

Current MVP supports:

✅ Spring Boot Starter

✅ Automatic database schema discovery

✅ Automatic Metadata generation

✅ DSL parsing

✅ DSL → QueryPlan

✅ QueryPlan → SQL generation (PostgreSQL)

Note:

The current version focuses on query planning and SQL generation. Database execution requires MyBatis integration support.

--------------------------------------------------------------------
## 10. Roadmap
### 10.1 More Database Support

Planned support:

- MySQL
- PostgreSQL
- Oracle
- SQL Server
--------------------------------------------------------------------
### 10.2 Enhanced Semantic Layer

Future support:

- Business field descriptions
- Metric definitions
- Dimension definitions
- Data permission management
--------------------------------------------------------------------
### 10.3 AI Query Layer

Future architecture:
```text
Natural Language

        |

       LLM

        |

 Business DSL

        |

    BizQuery

        |

    Database
``` 
Goal:

Enable users to query business data using natural language.

--------------------------------------------------------------------
## 11. Project Status

Current version:

v0.0.1 MVP

Goal:

Enable enterprise applications and AI Agents to access business data dynamically through a semantic layer.

--------------------------------------------------------------------
## License

Apache License 2.0
