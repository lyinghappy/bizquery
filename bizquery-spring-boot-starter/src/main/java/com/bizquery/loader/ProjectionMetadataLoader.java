package com.bizquery.loader;

import com.bizquery.autoconfigure.DatasetProperties;
import com.bizquery.autoconfigure.ProjectionProperties;
import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.ProjectionMetadata;
import org.springframework.stereotype.Component;

@Component
public class ProjectionMetadataLoader {

    public void load(DatasetMetadata metadata, DatasetProperties properties) {
        for (ProjectionMetadata projection : properties.getProjections()) {
            metadata.getProjections().put(projection.getName(), projection);
        }
    }
}
