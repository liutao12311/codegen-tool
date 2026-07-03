package org.vkl.codegen.util;

import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.StringUtils;
import org.vkl.codegen.model.ColumnInfo;
import org.vkl.codegen.model.GenConfig;
import org.vkl.codegen.model.TableInfo;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class GenUtils {

    public static void initTable(TableInfo table, GenConfig config) {
        table.setClassName(convertClassName(table.getTableName(), config));
        table.setPackageName(config.getPackageName());
        table.setModuleName(config.getModuleName(config.getPackageName()));
        table.setBusinessName(getBusinessName(table.getTableName()));
        table.setFunctionName(replaceText(table.getTableComment()));
        table.setFunctionAuthor(config.getAuthor());
    }

    public static void initColumnField(ColumnInfo column, TableInfo table) {
        String dataType = getDbType(column.getColumnType());
        String columnName = column.getColumnName().toLowerCase();

        column.setJavaField(StrUtil.toCamelCase(columnName));
        column.setJavaType(GenConstants.TYPE_STRING);
        column.setQueryType(GenConstants.QUERY_EQ);

        if (arraysContains(GenConstants.COLUMNTYPE_STR, dataType) || arraysContains(GenConstants.COLUMNTYPE_TEXT, dataType)) {
            Integer columnLength = getColumnLength(column.getColumnType());
            String htmlType = columnLength >= 500 || arraysContains(GenConstants.COLUMNTYPE_TEXT, dataType)
                ? GenConstants.HTML_TEXTAREA : GenConstants.HTML_INPUT;
            column.setHtmlType(htmlType);
        } else if (arraysContains(GenConstants.COLUMNTYPE_TIME, dataType)) {
            column.setJavaType(GenConstants.TYPE_DATE);
            column.setHtmlType(GenConstants.HTML_DATETIME);
        } else if (arraysContains(GenConstants.COLUMNTYPE_NUMBER, dataType)) {
            column.setHtmlType(GenConstants.HTML_INPUT);
            column.setJavaType(GenConstants.TYPE_LONG);
        }

        if (!arraysContains(GenConstants.COLUMNNAME_NOT_ADD, columnName) && !column.isPk()) {
            column.setIsInsert(GenConstants.REQUIRE);
        }
        if (!arraysContains(GenConstants.COLUMNNAME_NOT_EDIT, columnName)) {
            column.setIsEdit(GenConstants.REQUIRE);
        }
        if (!arraysContains(GenConstants.COLUMNNAME_NOT_LIST, columnName)) {
            column.setIsList(GenConstants.REQUIRE);
        }
        if (!arraysContains(GenConstants.COLUMNNAME_NOT_QUERY, columnName) && !column.isPk()) {
            column.setIsQuery(GenConstants.REQUIRE);
        }

        if (StringUtils.endsWithIgnoreCase(columnName, "name")) {
            column.setQueryType(GenConstants.QUERY_LIKE);
        }
        if (StringUtils.endsWithIgnoreCase(columnName, "status")) {
            column.setHtmlType(GenConstants.HTML_RADIO);
        } else if (StringUtils.endsWithIgnoreCase(columnName, "type") || StringUtils.endsWithIgnoreCase(columnName, "sex")) {
            column.setHtmlType(GenConstants.HTML_SELECT);
        } else if (StringUtils.endsWithIgnoreCase(columnName, "image")) {
            column.setHtmlType(GenConstants.HTML_IMAGE_UPLOAD);
        } else if (StringUtils.endsWithIgnoreCase(columnName, "file")) {
            column.setHtmlType(GenConstants.HTML_FILE_UPLOAD);
        } else if (StringUtils.endsWithIgnoreCase(columnName, "content")) {
            column.setHtmlType(GenConstants.HTML_EDITOR);
        }
    }

    public static boolean arraysContains(String[] arr, String targetValue) {
        return Arrays.asList(arr).contains(targetValue);
    }

    public static String getBusinessName(String tableName) {
        int firstIndex = tableName.indexOf("_");
        int nameLength = tableName.length();
        String businessName = tableName.substring(firstIndex + 1, nameLength);
        return StrUtil.toCamelCase(businessName);
    }

    public static String convertClassName(String tableName, GenConfig config) {
        boolean autoRemovePre = config.isAutoRemovePre();
        String tablePrefix = config.getTablePrefix();
        if (autoRemovePre && StringUtils.isNotEmpty(tablePrefix)) {
            String[] searchList = StringUtils.split(tablePrefix, ",");
            tableName = replaceFirst(tableName, searchList);
        }
        return StrUtil.upperFirst(StrUtil.toCamelCase(tableName));
    }

    public static String replaceFirst(String replacement, String[] searchList) {
        String text = replacement;
        for (String searchString : searchList) {
            if (replacement.startsWith(searchString)) {
                text = replacement.replaceFirst(searchString, "");
                break;
            }
        }
        return text;
    }

    public static String replaceText(String text) {
        return text.replaceAll("(?:表|若依)", "");
    }

    public static String getDbType(String columnType) {
        if (StringUtils.indexOf(columnType, "(") > 0) {
            return StringUtils.substringBefore(columnType, "(");
        }
        return columnType;
    }

    public static Integer getColumnLength(String columnType) {
        if (StringUtils.indexOf(columnType, "(") > 0) {
            String length = StringUtils.substringBetween(columnType, "(", ")");
            return Integer.valueOf(length);
        }
        return 0;
    }

    public static Set<String> getImportList(TableInfo table) {
        Set<String> imports = new HashSet<>();
        for (ColumnInfo column : table.getColumns()) {
            if ("Date".equals(column.getJavaType()) && !table.isSuperColumn(column.getJavaField())) {
                imports.add("java.util.Date");
                imports.add("com.fasterxml.jackson.annotation.JsonFormat");
            }
        }
        return imports;
    }
}
