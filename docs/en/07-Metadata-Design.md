# BizQuery Metadata Design

Business Semantic Model Design

# 1. Overview

The core goal of BizQuery is:

Transform business query intentions into executable data queries.

Business DSL describes:

What users want to query.

Metadata describes:

What these business concepts mean and how they can be executed.

The overall execution flow:
```text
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
Metadata is the core bridge connecting:

- Business DSL
- Business semantics
- Data models
- Query execution
# 2. Metadata Design Principles
## 2.1 Metadata Is Not a Replacement for Entity

BizQuery does not redefine ORM.

Entity is responsible for:

Database Structure

Example:

```java
public class AgriculturePark {

    private String name;

    private Double totalArea;

    private String townName;

}
```
It represents:

What data exists.

Metadata is responsible for:

How business understands and uses the data.

Example:

```yaml
metric:

  name:
    park_area

  label:
    Park Area

  aggregation:
    - sum
```
It represents:

The business meaning of this field.

# 3. Metadata Layer Design

BizQuery Metadata consists of three layers:

```text
                 Metadata

                     |
                     
        +------------+------------+
        |            |            |
        v            v            v

 Physical      Semantic      Business
 Mapping       Model         Rules
```
## 3.1 Physical Mapping Layer

Physical Mapping Layer describes:

How business concepts are mapped to actual data.

Example:

```yaml
mapping:

  table:
    agriculture_park

  column:
    total_area
```
It contains:

- Database tables
- Columns
- Data types
- SQL expressions
- Data source information

Possible sources:

- Entity
- JPA Mapping
- MyBatis Mapping
- Database Schema
## 3.2 Semantic Model Layer

Semantic Model Layer describes:

The business meaning of data.

Example:

```yaml
field:

  name:
    park_area

  label:
    Park Area

  description:
    Total area of agricultural parks

  synonyms:

    - Area

    - Land Area

    - Park Scale
```
This layer supports:

- Business DSL
- AI intent understanding
- Query semantic analysis
## 3.3 Business Rules Layer

Business Rules Layer describes:

Business metric calculation rules.

Example:

```yaml
metric:

  valid_park_area:

    formula:
      SUM(total_area)

    filter:
      status = 'approved'
```
It is used to define:

- Metric calculation
- Default filters
- Business rules
# 4. Business Dataset
## 4.1 Dataset Concept

BizQuery does not directly expose database tables.

Instead, it works with:

Business Dataset

A Dataset represents:

A collection of data within a business domain.

Example:

```yaml
dataset:

  name:
    park

  label:
    Agricultural Park

  description:
    Agricultural park business data
```
It represents:

Agricultural Park Business Object

Not:

agriculture_park database table
# 5. Dataset View
## 5.1 Why Do We Need Views?

The same Dataset may have different usage scenarios.

For example, an agricultural park system may require:

Basic information query
Statistical analysis
Spatial visualization

Therefore, a Dataset supports multiple business Views.

## 5.2 View Example

```yaml
dataset:

  park:

    views:


      baseInfo:

        label:
          Basic Information

        fields:

          - name

          - town

          - area

          - manager



      summary:

        label:
          Summary Statistics

        metrics:

          - park_count

          - park_area



      map:

        label:
          Spatial Information

        fields:

          - geometry
```
## 5.3 BaseInfo View

BaseInfo represents:

Basic information query of business entities.

Example:

User request:

Query all agricultural park information

Business DSL:

```json
{
  "dataset": "park",
  "view": "baseInfo"
}
```

Runtime resolves Metadata:

```yaml
baseInfo:

  fields:

    - name

    - town

    - area
```

Then generates:
```sql
SELECT

name,

town_name,

total_area

FROM agriculture_park;
```
# 6. Dimension Definition

Dimension represents:

A business dimension used for analysis and grouping.

Example:

```yaml
dimension:

  town:

    label:
      Town


    mapping:

      column:
        town_name
```


DSL:
```json
{
  "dimensions": [
    "town"
  ]
}
```
Generated SQL:
```sql
GROUP BY town_name
```
# 7. Metric Definition

Metric represents:

A measurable business indicator.

Example:

```yaml
metric:

  park_area:

    label:
      Park Area


    aggregation:

      supported:

        - sum

        - avg


    mapping:

      column:
        total_area
```
DSL:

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
Generated SQL:

```sql
SUM(total_area)
```
# 8. Relationship Design
## 8.1 Relationship Definition

Relationship describes:

The relationship between business objects.

Example:

```yaml
Agricultural Park

        contains

Enterprise
```
## 8.2 Relationship Does Not Belong to DSL

BizQuery follows the principle:

DSL describes What, not How.

Incorrect:
```json
{
  "join": "park.id = enterprise.park_id"
}
```

Because it exposes database implementation details.

Correct:
```json
{
  "dataset": "park",

  "metrics": [

    "enterprise_count"

  ]
}
```

Runtime automatically discovers:

```text
enterprise_count

        |

        v

Enterprise Dataset

        |

        v

park_enterprise Relationship

        |

        v

JOIN
```
## 8.3 Relationship Example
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
# 9. Complete Metadata Example
```yaml
dataset:


  name:

    park


  label:

    Agricultural Park



views:


  baseInfo:


    fields:


      - name

      - town

      - area



fields:


  town:


    label:

      Town


    mapping:


      column:

        town_name



metrics:


  park_area:


    label:

      Park Area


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
# 10. Metadata Runtime Resolution

Execution flow:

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
# 11. Relationship Between Metadata and AI

AI does not need to understand:
```text
agriculture_park

total_area

enterprise.park_id
```

AI only needs to understand:
```text
Park Area

Enterprise Count

Town
```

Metadata provides the conversion capability:

```text
Business Language

        |

        v

Data Execution
```
# 12. Difference Between Metadata and MyBatis
|                  | MyBatis              | BizQuery             |
| ---------------- | -------------------- | -------------------- |
| Core Object      | Entity               | Business Dataset     |
| Focus            | Data Access          | Business Query       |
| Input            | Method Parameters    | Business DSL         |
| SQL              | Written by Developer | Generated by Runtime |
| Relationship     | Mapper Configuration | Relationship Model   |
| Semantic Ability | Weak                 | Strong               |

# 13. Summary

The core idea of BizQuery Metadata:

```text
Entity

Describes:

What data is


Metadata

Describes:

How business understands and uses data


Relationship

Describes:

How business objects are connected


Runtime

Responsible for:

Executing queries based on business semantics
```

The complete architecture:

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