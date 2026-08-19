package com.bizquery.schema;

import com.bizquery.enums.DatabaseObjectType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public abstract class DatabaseObjectSchema {
    /**
     * 表名
     */
    private String name;

    /**
     * 表备注
     */
    private String comment;

    /**
     * 对象类型
     */
    private DatabaseObjectType type;

    /**
     * 字段列表
     */
    private List<ColumnSchema> columns;
}
