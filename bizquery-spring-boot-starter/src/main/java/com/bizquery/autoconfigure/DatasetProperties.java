package com.bizquery.autoconfigure;

import com.bizquery.metadata.ProjectionMetadata;
import com.bizquery.metadata.RelationMetadata;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatasetProperties {
    private String name;

    private String description;

    private List<ProjectionMetadata> projections = new ArrayList<>();

    private List<RelationMetadata> relations = new ArrayList<>();
}
