package com.bizquery.schema;

import com.bizquery.enums.DataType;
import lombok.Data;

@Data
public class ColumnSchema {
    /**
     * 数据库字段名
     * total_area
     */
    private String columnName;


    /**
     * 字段类型
     * NUMERIC
     */
    private DataType dataType;


    /**
     * 字段备注
     * 园区面积
     */
    private String comment;


    /**
     * 是否允许为空
     */
    private boolean nullable;

}
