package com.bizquery.parser;


import com.bizquery.model.QueryRequest;


public interface DSLParser {

    QueryRequest parse(String dsl);

}