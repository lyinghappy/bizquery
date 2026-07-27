package com.bizquery.schema;

import lombok.Data;

import java.util.List;

@Data
public class TableSchema {
    /**
     * 表名
     */
    private String tableName;


    /**
     * 字段列表
     */
    private List<ColumnSchema> columns;
}
