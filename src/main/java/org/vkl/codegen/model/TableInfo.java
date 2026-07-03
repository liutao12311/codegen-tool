package org.vkl.codegen.model;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.BooleanProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TableInfo {

    private String tableName;
    private String tableComment;
    private String className;
    private String businessName;
    private String functionName;
    private String packageName;
    private String moduleName;
    private String functionAuthor;
    private String createTime;
    private String updateTime;
    private String tplCategory = "crud";
    private List<ColumnInfo> columns = new ArrayList<>();
    private ColumnInfo pkColumn;
    private final BooleanProperty selected = new SimpleBooleanProperty(false);

    public BooleanProperty selectedProperty() {
        return selected;
    }

    public boolean isSelected() {
        return selected.get();
    }

    public void setSelected(boolean selected) {
        this.selected.set(selected);
    }

    public String getPermissionPrefix() {
        return moduleName + ":" + businessName;
    }

    public boolean isCrud() {
        return "crud".equals(tplCategory);
    }

    public boolean isTree() {
        return "tree".equals(tplCategory);
    }

    public boolean isSuperColumn(String javaField) {
        return "createDept".equals(javaField) || "createBy".equals(javaField)
            || "createTime".equals(javaField) || "updateBy".equals(javaField)
            || "updateTime".equals(javaField);
    }
}
