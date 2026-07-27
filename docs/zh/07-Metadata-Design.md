# BizQuery Metadata Design

业务语义模型设计

# 1. 概述（Overview）

BizQuery 的核心目标是：

将业务查询意图转换为可执行的数据查询。

Business DSL 描述：

用户想查询什么。

Metadata 描述：

这些业务概念是什么，以及如何被执行。

整体执行流程：

```
Business DSL
        |
        v
Metadata Layer
        |
        v
Query Plan
        |
        v
SQL / Data Source Query
```

Metadata 是连接：

- Business DSL
- 业务语义
- 数据模型
- 查询执行

之间的核心桥梁。

# 2. Metadata 设计原则

## 2.1 Metadata 不是 Entity 替代品

BizQuery 不重新定义 ORM。

Entity 负责：

数据库结构

例如：
```java
public class AgriculturePark {

    private String name;

    private Double totalArea;

    private String townName;

}
```
表示：

数据有什么。
__________________________________________________________________
Metadata 负责：

业务如何理解和使用这些数据。

例如：
```yaml
metric:

  name:
    park_area

  label:
    园区面积

  aggregation:
    - sum
```
表示：

这个字段在业务中的含义。
__________________________________________________________________
# 3. Metadata 分层设计

BizQuery Metadata 分为三个层次：
```text
                 Metadata

                     |
                     
        +------------+------------+
        |            |            |
        v            v            v

 Physical      Semantic      Business
 Mapping       Model         Rules
 ```
 __________________________________________________________________
 ## 3.1 Physical Mapping Layer

物理映射层。

描述：

业务语义如何映射到实际数据。

例如：

mapping:
```yaml
  table:
    agriculture_park

  column:
    total_area
```

包含：

- 数据表
- 字段
- 数据类型
- SQL 表达式
- 数据源信息

来源可以是：

- Entity
- JPA Mapping
- MyBatis Mapping
- Database Schema
 __________________________________________________________________
 ## 3.2 Semantic Model Layer

业务语义层。

描述：

数据在业务中的含义。

例如：
```yaml
field:

  name:
    park_area

  label:
    园区面积

  description:
    农业园区占地总面积

  synonyms:

    - 面积

    - 占地面积

    - 园区规模

```

该层服务：

- Business DSL
- AI 意图理解
- 查询语义解析
 __________________________________________________________________
 ## 3.3 Business Rules Layer

业务规则层。

描述：

业务指标计算规则。

例如：
```yaml
metric:

  valid_park_area:

    formula:
      SUM(total_area)

    filter:
      status = 'approved'
```
用于表达：

- 指标计算
- 默认过滤条件
- 业务规则
 __________________________________________________________________
 # 4. Business Dataset
## 4.1 Dataset 概念

BizQuery 不直接面向数据库表。

而面向：

Business Dataset

Dataset 表示：

一个业务领域的数据集合。

例如：
```yaml
dataset:

  name:
    park

  label:
    农业园区

  description:
    农业园区业务数据
```
对应：

农业园区业务对象

而不是：

agriculture_park 数据库表
 __________________________________________________________________
 # 5. Dataset View
## 5.1 为什么需要 View

同一个 Dataset，在不同业务场景下可能存在不同的数据使用方式。

例如农业园区：

用户可能需要：

查询基础信息
查询统计指标
查询空间信息

因此 Dataset 支持多个业务 View。
 __________________________________________________________________
 ## 5.2 View 示例
```yaml
dataset:

  park:

    views:


      baseInfo:

        label:
          基础信息

        fields:

          - name

          - town

          - area

          - manager



      summary:

        label:
          汇总统计

        metrics:

          - park_count

          - park_area



      map:

        label:
          空间展示

        fields:

          - geometry
```
 __________________________________________________________________
 ## 5.3 BaseInfo View

BaseInfo 表示：

业务实体基础信息查询。

例如：

用户：

查询所有农业园区信息

Business DSL：

```json
{
  "dataset": "park",
  "view": "baseInfo"
}
```
Runtime 根据 Metadata：

```yaml
baseInfo:

  fields:

    - name

    - town

    - area
```
生成：
```sql
SELECT

name,

town_name,

total_area

FROM agriculture_park;
```
 __________________________________________________________________
 # 6. Dimension 定义

Dimension 表示：

用于业务分析和分组统计的维度。

例如：

```yaml
dimension:

  town:

    label:
      所属乡镇


    mapping:

      column:
        town_name
```
DSL：

```json
{
  "dimensions": [
    "town"
  ]
}
```

生成：

```sql
GROUP BY town_name
```
 __________________________________________________________________
 # 7. Metric 定义

Metric 表示：

可计算的业务指标。

例如：

```yaml
metric:

  park_area:

    label:
      园区面积


    aggregation:

      supported:

        - sum

        - avg


    mapping:

      column:
        total_area
```
DSL：

```json
{
  "metrics": [

    {
      "name": "park_area",
      "aggregation": "sum"
    }

  ]
}
```

生成：

```sql
SUM(total_area)
```
 __________________________________________________________________
 # 8. Relationship Design
## 8.1 Relationship 定义

Relationship 描述：

业务对象之间的关系。

例如：
```text
农业园区

    包含

企业
```
 __________________________________________________________________
 ## 8.2 Relationship 不属于 DSL

BizQuery 遵循：

DSL 描述 What，不描述 How。

错误：

```json
{
  "join": "park.id = enterprise.park_id"
}
```
因为它暴露了数据库实现。

正确：

```json
{
  "dataset": "park",

  "metrics": [

    "enterprise_count"

  ]
}
```

Runtime 根据 Metadata 自动发现：
```text
enterprise_count

        |

        v

enterprise Dataset

        |

        v

park_enterprise Relationship

        |

        v

JOIN
```
 __________________________________________________________________
 # 8.3 Relationship 示例
 ```yaml
relationships:


  park_enterprise:


    source:

      park


    target:

      enterprise


    type:

      one_to_many


    mapping:


      sourceField:

        id


      targetField:

        park_id
```
 __________________________________________________________________
 # 9. Metadata 完整示例
 ```yaml
dataset:


  name:

    park


  label:

    农业园区



views:


  baseInfo:


    fields:


      - name

      - town

      - area



fields:


  town:


    label:

      所属乡镇


    mapping:


      column:

        town_name



metrics:


  park_area:


    label:

      园区面积


    aggregation:


      supported:


        - sum

        - avg


    mapping:


      column:

        total_area



relationships:


  park_enterprise:


    source:

      park


    target:

      enterprise


    type:

      one_to_many
```
 __________________________________________________________________
# 10. Metadata Runtime Resolution

执行流程：

```text
Business DSL

        |
        v

Dataset Resolver

        |
        v

Semantic Resolver

        |
        v

Metric / Dimension Resolver

        |
        v

Relationship Resolver

        |
        v

Query Plan

        |
        v

SQL Generator
```
 __________________________________________________________________
# 11. Metadata 与 AI 的关系

AI 不需要理解：
```text
agriculture_park

total_area

enterprise.park_id
```

AI 只需要理解：
```text
园区面积

企业数量

所属乡镇

Metadata 提供：

```text
业务语言

      |

      v

数据执行
```
之间的转换能力。
 __________________________________________________________________
# 12. Metadata 与 MyBatis 的区别
|      | MyBatis  | BizQuery         |
| ---- | -------- | ---------------- |
| 核心对象 | Entity   | Business Dataset |
| 关注   | 数据访问     | 业务查询             |
| 输入   | 方法参数     | Business DSL     |
| SQL  | 开发者编写    | Runtime生成        |
| 关联   | Mapper配置 | Relationship     |
| 语义   | 弱        | 强                |
 __________________________________________________________________
# 13. 总结

BizQuery Metadata 的核心思想：
```text
Entity

描述：

数据是什么


Metadata

描述：

业务如何理解和使用数据


Relationship

描述：

业务对象如何关联


Runtime

负责：

根据业务语义执行查询
```
最终形成：

```text
Business DSL

        |

        v

Metadata Layer

        |

        v

Query Runtime

        |

        v

Query Result
```