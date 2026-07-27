# BizQuery Module Architecture

BizQuery 模块化架构设计

# 1. 概述（Overview）

BizQuery 的核心定位：

面向 Java 的 Business DSL 查询执行运行时。

BizQuery 不应该是一个功能耦合的单体框架。

它应该采用模块化设计，将：

- 查询执行能力
- 数据访问能力
- Metadata 管理能力
- Spring 集成能力

进行拆分。

整体架构：

```text
                    BizQuery Ecosystem


                         Application


                              |
                              v


              bizquery-spring-boot-starter


                              |
                              v


                    bizquery-core


              +---------------+---------------+

              |                               |

              v                               v


       bizquery-jdbc              bizquery-metadata


                                              |

                                              v


                                   Metadata Source

                                   - YAML

                                   - JSON

                                   - Database

                                   - Java Config
```
# 2. 模块设计原则
## 2.1 Core First

核心能力必须保持独立。

bizquery-core 不依赖：

- Spring
- JDBC
- YAML
- Database

只定义：

Business DSL 执行模型。

2.2 Extension Based

所有外部能力通过扩展模块实现。

例如：

数据库：

- bizquery-jdbc

Metadata：

- bizquery-metadata-yaml

Spring：

- bizquery-spring-boot-starter
##2.3 Keep Core Small

核心模块应该尽可能小。

核心只负责：
```text
Business DSL

        |

        v

Query Runtime

        |

        v

QueryResult
```
# 3. Maven 项目结构

推荐：

```text
bizquery

├── bizquery-core
│
├── bizquery-model
│
├── bizquery-metadata
│
├── bizquery-metadata-yaml
│
├── bizquery-jdbc
│
├── bizquery-spring-boot-starter
│
└── bizquery-examples
```
# 4. bizquery-model
## 4.1 职责

定义 BizQuery 基础模型。

该模块不包含任何执行逻辑。

负责：

- Query Request
- Query Result
- Dimension
- Metric
- Filter
## 4.2 包结构
```text
bizquery-model

└── model

    ├── QueryRequest

    ├── QueryResult

    ├── Dimension

    ├── Metric

    └── Filter
```
## 4.3 依赖关系

无。
```text
bizquery-model

       ↑

所有模块依赖
```
# 5. bizquery-core
## 5.1 职责

BizQuery 核心运行时。

负责：

- DSL解析
- 查询模型转换
- Metadata解析
- 查询计划生成
- Runtime执行流程
## 5.2 核心接口
```java
public interface BizQueryRuntime {


    QueryResult execute(
        QueryRequest request
    );


}
```
## 5.3 内部流程
```text
QueryRequest

      |

      v

MetadataResolver

      |

      v

QueryPlanner

      |

      v

QueryExecutor

      |

      v

QueryResult
```
## 5.4 依赖

依赖：
```text
bizquery-model

bizquery-metadata-api
```
不依赖：

- Spring
- JDBC
- YAML
# 6. bizquery-metadata
## 6.1 职责

定义 Metadata 抽象模型。

它描述：

Business DSL 如何映射到业务数据。

## 6.2 包结构
```text
bizquery-metadata


├── DatasetMetadata

├── FieldMetadata

├── MetricMetadata

├── DimensionMetadata

└── RelationshipMetadata
```
## 6.3 示例
```java
public class DatasetMetadata {


    private String name;


    private String table;


    private Map<String,FieldMetadata> fields;

}
```
## 6.4 Metadata来源

该模块不关心来源。

来源由扩展模块实现：

例如：
```text
YAML

JSON

Database

Java Code
```
# 7. bizquery-metadata-yaml
## 7.1 职责

提供 YAML Metadata 加载能力。

例如：

文件：
```text
metadata/park.yaml
```
内容：
```yaml
dataset:

  name:
    park

  table:
    agriculture_park

```
加载：
```java
MetadataRegistry registry =
    yamlLoader.load();
```
## 7.2 依赖
```text
bizquery-metadata-yaml

        |

        v

bizquery-metadata
```
# 8. bizquery-jdbc
## 8.1 职责

提供 JDBC 查询执行能力。

负责：
```text
SQL

 |

 v

Database

 |

 v

ResultSet
```
## 8.2 核心接口
```java
public interface QueryExecutor {


    QueryResult execute(
        String sql
    );

}
```
##8.3 支持数据库

第一阶段：

- PostgreSQL
- MySQL

未来：

- Oracle
- SQL Server
- ClickHouse
# 9. bizquery-spring-boot-starter
## 9.1 职责

提供 Spring Boot 自动集成。

它不是核心能力。

只是：

降低 Java 应用接入成本。

9.2 自动完成

包括：

- 自动读取配置

例如：
```yaml
bizquery:

  metadata:

    location:
      classpath:/metadata
```
自动创建 Bean

例如：
```java
@Bean
public BizQueryRuntime bizQueryRuntime(){

}
```
自动注入 DataSource

使用：

Spring Boot 已存在：
```java
javax.sql.DataSource
```
# 10. bizquery-examples
## 10.1 职责

提供使用示例。

包括：

- Spring Boot Demo
- Java Demo
- DSL 示例
- Metadata 示例
# 11. 模块依赖关系

完整依赖：
```text

                 Application

                      |

                      v


      bizquery-spring-boot-starter


                      |

                      v


                bizquery-core


          +-----------+-----------+

          |                       |

          v                       v


 bizquery-metadata        bizquery-jdbc


          |

          v


 bizquery-metadata-yaml
```

# 12. 不推荐的依赖方式
错误方式
```text
bizquery-core

        |

        v

Spring

        |

        v

JDBC

        |

        v

Yaml
```

原因：

导致：

- 核心膨胀
- 难以扩展
- 无法支持其他语言调用方式
# 13. 与 MyBatis 模块设计对比
|          | MyBatis        | BizQuery                     |
| -------- | -------------- | ---------------------------- |
| 核心       | mybatis-core   | bizquery-core                |
| Spring集成 | mybatis-spring | bizquery-spring-boot-starter |
| SQL映射    | Mapper XML     | Metadata                     |
| 执行方式     | Mapper调用       | DSL执行                        |
| 输入       | Java方法         | Business DSL                 |
| 输出       | Entity         | QueryResult                  |

# 14. MVP阶段模块范围

第一版本：

实现：
```text
bizquery-model

        +

bizquery-metadata

        +

bizquery-core

        +

bizquery-jdbc
```

支持：
```text
Business DSL

        |

        v

SQL

        |

        v

QueryResult
```
暂不实现：

- bizquery-spring-boot-starter
- bizquery-metadata-yaml
- Metadata管理平台
- AI DSL生成
# 15. 长期生态规划

未来：
```text
                    AI Agent

                       |

                       v

                 Business DSL


                       |

                       v


              bizquery-core


          +------------+-------------+

          |                          |

          v                          v


    SQL Database              Other Data Source


          |

          v


      QueryResult
```
# 总结

BizQuery 采用：
```text
Core + Extension + Integration
```
的模块化架构。

其中：

- bizquery-core 是执行核心
- bizquery-metadata 是业务语义模型
- bizquery-jdbc 是数据执行插件
- bizquery-spring-boot-starter 是 Java 应用集成入口

最终目标：
```text
构建一个类似 MyBatis 的 Java Business DSL Runtime，但面向的是业务语义查询，而不是数据库映射。
```
