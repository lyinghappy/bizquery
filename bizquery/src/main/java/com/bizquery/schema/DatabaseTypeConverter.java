package com.bizquery.schema;

import com.bizquery.enums.DataType;

public class DatabaseTypeConverter {
    public static DataType convert( String jdbcType ) {

        if (jdbcType == null) {
            return DataType.UNKNOWN;
        }


        String type = jdbcType.toLowerCase();


        if (type.contains("char")
                || type.contains("text")
                || type.contains("varchar")) {
            return DataType.STRING;
        }


        if (type.contains("int")
                || type.contains("numeric")
                || type.contains("decimal")
                || type.contains("float")
                || type.contains("double")) {

            return DataType.NUMBER;
        }


        if (type.contains("date")
                || type.contains("time")) {
            return DataType.DATE;
        }


        if (type.contains("bool")) {
            return DataType.BOOLEAN;
        }


        return DataType.UNKNOWN;
    }
}
