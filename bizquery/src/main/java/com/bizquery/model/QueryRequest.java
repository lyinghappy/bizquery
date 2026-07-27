package com.bizquery.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryRequest {

    private String dataset;


    private List<String> fields;


    private List<String> dimensions;


    private List<Metric> metrics;


    private List<Filter> filters;

}
