package com.bizquery.model;

import com.bizquery.enums.JoinType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryJoin {
    /**
     * 数据库表/视图
     */
    private String targetObject;

    /**
     * JOIN 类型
     */
    private JoinType joinType;

    /**
     * 当前数据集字段
     */
    private String sourceField;

    /**
     * 目标数据集字段
     */
    private String targetField;
}

