package com.bizquery.schema;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class MaterializedViewSchema extends ViewSchema {

    /**
     * 最近刷新时间
     */
    private LocalDateTime lastRefreshTime;
}
