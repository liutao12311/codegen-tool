package org.vkl.codegen.model;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class ColumnInfo {

    private Long columnId;
    private Long tableId;
    private String columnName;
    private String columnComment;
    private String columnType;
    private String javaType;
    private String javaField;
    private String isPk = "0";
    private String isIncrement = "0";
    private String isRequired = "0";
    private String isInsert = "0";
    private String isEdit = "0";
    private String isList = "0";
    private String isQuery = "0";
    private String queryType = "EQ";
    private String htmlType = "input";
    private String dictType = "";
    private String sort;

    public boolean isPk() {
        return "1".equals(isPk);
    }

    public boolean isIncrement() {
        return "1".equals(isIncrement);
    }

    public boolean isRequired() {
        return "1".equals(isRequired);
    }

    public boolean getRequired() {
        return isRequired();
    }

    public boolean isInsert() {
        return "1".equals(isInsert);
    }

    public boolean getInsert() {
        return isInsert();
    }

    public boolean isEdit() {
        return "1".equals(isEdit);
    }

    public boolean getEdit() {
        return isEdit();
    }

    public boolean isList() {
        return "1".equals(isList);
    }

    public boolean getList() {
        return isList();
    }

    public boolean isQuery() {
        return "1".equals(isQuery);
    }

    public boolean getQuery() {
        return isQuery();
    }

    public String getCapJavaField() {
        return StringUtils.capitalize(javaField);
    }

    public String readConverterExp() {
        if (StringUtils.isEmpty(columnComment)) {
            return "";
        }
        return columnComment;
    }
}
