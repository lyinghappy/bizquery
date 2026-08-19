package com.bizquery.naming;

public class SnakeCaseFieldNamingStrategy implements FieldNamingStrategy {
    @Override
    public String columnToField(String column) {
        StringBuilder result = new StringBuilder();
        boolean upper = false;

        for(char c : column.toCharArray()) {
            if(c == '_') {
                upper = true;
                continue;
            }

            if(upper){
                result.append(Character.toUpperCase(c));
                upper=false;
            }else{
                result.append(c);
            }
        }

        return result.toString();
    }

    @Override
    public String fieldToColumn(String field) {
        if (field == null || field.isEmpty()) {
            return field;
        }

        return field.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .toLowerCase();
    }

    public static String camelToSnake(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }

        return name.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .toLowerCase();
    }
}
