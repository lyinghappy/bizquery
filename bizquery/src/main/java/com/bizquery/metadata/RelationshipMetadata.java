package com.bizquery.metadata;

import com.bizquery.enums.JoinType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 数据集关联关系
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RelationshipMetadata {

    /**
     * 名称
     */
    private String name;

    /**
     * 左表
     */
    private String leftTable;

    /**
     * 左字段
     */
    private String leftColumn;

    /**
     * 右表
     */
    private String rightTable;

    /**
     * 右字段
     */
    private String rightColumn;

    /**
     * JOIN类型
     */
    private JoinType joinType;

}