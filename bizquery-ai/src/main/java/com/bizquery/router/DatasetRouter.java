package com.bizquery.router;

import com.bizquery.context.DatasetContext;
import com.bizquery.metadata.DatasetMetadata;

import java.util.List;

public interface DatasetRouter {
    String route(List<DatasetMetadata> datasets, String question);
}
