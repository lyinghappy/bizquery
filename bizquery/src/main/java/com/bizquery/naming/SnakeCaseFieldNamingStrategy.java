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

}
