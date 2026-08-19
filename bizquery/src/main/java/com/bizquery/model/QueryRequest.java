package com.bizquery.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
public class QueryRequest {

    private String dataset;


    private List<String> projections;


    private List<String> dimensions;


    private List<Metric> metrics;


    private List<Filter> filters;


    private List<Sort> sorts;


    private Integer limit;


    private Integer offset;
}
