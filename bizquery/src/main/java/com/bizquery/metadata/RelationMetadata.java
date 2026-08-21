package com.bizquery.metadata;

import com.bizquery.enums.JoinType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RelationMetadata {
    /**
     * 目标数据集
     */
    private String targetDataset;

//    /**
//     * 当前数据集中的关联字段
//     */
//    private String sourceField;
//
//    /**
//     * 目标数据集中的关联字段
//     */
//    private String targetField;

    /**
     * 关联类型
     */
    private JoinType joinType;


    private List<RelationCondition> conditions;


    private String expression;
}
