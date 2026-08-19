package com.bizquery.model;

import com.bizquery.enums.FilterOperator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Filter {
    private String field;


    private FilterOperator operator;


    private Object value;

}
