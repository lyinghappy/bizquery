package com.bizquery.metadata;

import com.bizquery.enums.RelationOperator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RelationCondition {
    private String sourceField;

    private String targetField;

    private RelationOperator operator;

    private Map<String, Object> parameters;
}
