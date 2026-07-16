package com.hth4438.restaurant_management_backend.common.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SqlSortHelper {
    public String toSnakeCase(String sortByField, String defaultField) {
        if (sortByField == null || sortByField.trim().isEmpty()) {
            return defaultField;
        }
        return sortByField.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }
    public String toLikePattern(String search) {
        if (search == null || search.trim().isEmpty()) {
            return null;
        }
        return "%" + search.trim() + "%";
    }
}
