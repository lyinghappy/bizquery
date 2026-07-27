package com.bizquery.metadata;


import com.bizquery.enums.DataType;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class FieldMetadata {
    /**
     * 业务名称
     */
    private String name;

    /**
     * 数据库字段
     */
    private String column;

    /**
     * 字段显示名称
     */
    private String label;

    /**
     * 数据类型
     */
    private DataType dataType;
}
