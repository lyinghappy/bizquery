package com.bizquery.planner;

import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.model.QueryJoin;
import lombok.Getter;

import java.util.*;

@Getter
public class QueryContext {

    /**
     * 根数据集
     */
    private final DatasetMetadata rootDataset;

    /**
     * DSL字段 -> 解析后的字段
     */
    private final Map<String, ResolvedField> fields = new LinkedHashMap<>();

    /**
     * 已经需要的关联数据集
     */
    private final Set<String> requiredDatasets = new LinkedHashSet<>();

    /**
     * 最终JOIN
     */
    private final List<QueryJoin> joins = new ArrayList<>();

    public QueryContext(DatasetMetadata rootDataset) {
        this.rootDataset = rootDataset;
    }

    public void addField(ResolvedField field) {
        fields.put(field.getName(), field);

        if (!field.getDataset().getName().equals(rootDataset.getName())) {
            requiredDatasets.add(field.getDataset().getName());
        }
    }

    public ResolvedField getField(String name) {
        return fields.get(name);
    }

    public boolean hasField(String name) {
        return fields.containsKey(name);
    }

    public void addJoin(QueryJoin join) {
        joins.add(join);
    }
}
