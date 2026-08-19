package com.bizquery.context;

import com.bizquery.enums.DataType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FieldContext {
    /**
     * 业务名称
     *
     * parkName
     */
    private String name;


    /**
     * 描述
     */
    private String description;


    /**
     * 数据类型
     */
    private DataType dataType;

}
