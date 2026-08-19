package com.bizquery.schema;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ViewSchema extends DatabaseObjectSchema{
    /**
     * 是否可更新
     */
    private Boolean updatable;
}
