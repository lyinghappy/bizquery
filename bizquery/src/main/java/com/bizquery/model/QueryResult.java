package com.bizquery.model;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class QueryResult {

    private List<String> columns;


    private List<Map<String,Object>> rows;

}