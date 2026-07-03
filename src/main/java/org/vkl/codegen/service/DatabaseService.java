package org.vkl.codegen.service;

import org.vkl.codegen.model.ColumnInfo;
import org.vkl.codegen.model.GenConfig;
import org.vkl.codegen.model.TableInfo;
import org.vkl.codegen.util.GenUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseService {

    private Connection connection;
    private String currentCatalog;

    public boolean testConnection(String url, String username, String password) {
        try {
            Connection conn = DriverManager.getConnection(url, username, password);
            conn.close();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean connect(String url, String username, String password) {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
            connection = DriverManager.getConnection(url, username, password);
            currentCatalog = extractDatabaseName(url);
            return true;
        } catch (SQLException e) {
            throw new RuntimeException("数据库连接失败: " + e.getMessage(), e);
        }
    }

    private String extractDatabaseName(String url) {
        if (url == null) {
            return null;
        }
        int lastSlash = url.lastIndexOf('/');
        if (lastSlash >= 0 && lastSlash < url.length() - 1) {
            String dbPart = url.substring(lastSlash + 1);
            int questionMark = dbPart.indexOf('?');
            if (questionMark > 0) {
                return dbPart.substring(0, questionMark);
            }
            return dbPart;
        }
        return null;
    }

    public void disconnect() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public List<TableInfo> getAllTables() {
        List<TableInfo> tables = new ArrayList<>();
        try {
            DatabaseMetaData metaData = connection.getMetaData();
            
            String catalog = currentCatalog;
            if (catalog == null) {
                catalog = connection.getCatalog();
            }

            try (ResultSet rs = metaData.getTables(catalog, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    String tableCatalog = rs.getString("TABLE_CAT");
                    String tableName = rs.getString("TABLE_NAME");
                    
                    if (catalog != null && tableCatalog != null && !catalog.equalsIgnoreCase(tableCatalog)) {
                        continue;
                    }
                    
                    TableInfo table = new TableInfo();
                    table.setTableName(tableName);
                    String remarks = rs.getString("REMARKS");
                    table.setTableComment(remarks != null ? remarks : "");
                    tables.add(table);
                }
            }

            for (TableInfo table : tables) {
                if (table.getTableComment() == null || table.getTableComment().isEmpty()) {
                    try (PreparedStatement ps = connection.prepareStatement(
                            "SELECT TABLE_COMMENT FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?")) {
                        ps.setString(1, catalog);
                        ps.setString(2, table.getTableName());
                        try (ResultSet commentRs = ps.executeQuery()) {
                            if (commentRs.next()) {
                                String comment = commentRs.getString("TABLE_COMMENT");
                                table.setTableComment(comment != null ? comment : "");
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("获取表列表失败: " + e.getMessage(), e);
        }
        return tables;
    }

    public TableInfo getTableInfo(String tableName, GenConfig config) {
        try {
            DatabaseMetaData metaData = connection.getMetaData();
            
            String catalog = currentCatalog;
            if (catalog == null) {
                catalog = connection.getCatalog();
            }

            TableInfo table = new TableInfo();
            table.setTableName(tableName);

            try (ResultSet tableRs = metaData.getTables(catalog, null, tableName, new String[]{"TABLE"})) {
                if (tableRs.next()) {
                    String remarks = tableRs.getString("REMARKS");
                    table.setTableComment(remarks != null ? remarks : "");
                }
            }

            if (table.getTableComment() == null || table.getTableComment().isEmpty()) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "SELECT TABLE_COMMENT FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?")) {
                    ps.setString(1, catalog);
                    ps.setString(2, tableName);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String comment = rs.getString("TABLE_COMMENT");
                            table.setTableComment(comment != null ? comment : "");
                        }
                    }
                }
            }

            List<ColumnInfo> columns = new ArrayList<>();
            try (ResultSet columnRs = metaData.getColumns(catalog, null, tableName, null)) {
                while (columnRs.next()) {
                    ColumnInfo column = new ColumnInfo();
                    column.setColumnName(columnRs.getString("COLUMN_NAME"));
                    String colRemarks = columnRs.getString("REMARKS");
                    column.setColumnComment(colRemarks != null ? colRemarks : "");
                    column.setColumnType(columnRs.getString("TYPE_NAME").toLowerCase());
                    
                    String columnSize = columnRs.getString("COLUMN_SIZE");
                    if (columnSize != null && !"0".equals(columnSize) && !column.getColumnType().contains("(")) {
                        column.setColumnType(column.getColumnType() + "(" + columnSize + ")");
                    }
                    
                    String nullable = columnRs.getString("IS_NULLABLE");
                    if ("NO".equalsIgnoreCase(nullable)) {
                        column.setIsRequired("1");
                    }
                    
                    String columnDef = columnRs.getString("COLUMN_DEF");
                    if (columnDef != null && columnDef.contains("auto_increment")) {
                        column.setIsIncrement("1");
                    }
                    
                    columns.add(column);
                }
            }

            for (ColumnInfo column : columns) {
                if (column.getColumnComment() == null || column.getColumnComment().isEmpty()) {
                    try (PreparedStatement ps = connection.prepareStatement(
                            "SELECT COLUMN_COMMENT FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? AND COLUMN_NAME = ?")) {
                        ps.setString(1, catalog);
                        ps.setString(2, tableName);
                        ps.setString(3, column.getColumnName());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                String comment = rs.getString("COLUMN_COMMENT");
                                column.setColumnComment(comment != null ? comment : "");
                            }
                        }
                    }
                }
            }

            try (ResultSet pkRs = metaData.getPrimaryKeys(catalog, null, tableName)) {
                while (pkRs.next()) {
                    String pkName = pkRs.getString("COLUMN_NAME");
                    for (ColumnInfo column : columns) {
                        if (column.getColumnName().equals(pkName)) {
                            column.setIsPk("1");
                            table.setPkColumn(column);
                            break;
                        }
                    }
                }
            }

            table.setColumns(columns);
            GenUtils.initTable(table, config);

            for (ColumnInfo column : columns) {
                GenUtils.initColumnField(column, table);
            }

            if (table.getPkColumn() == null && !columns.isEmpty()) {
                table.setPkColumn(columns.get(0));
            }

            return table;
        } catch (SQLException e) {
            throw new RuntimeException("获取表信息失败: " + e.getMessage(), e);
        }
    }
}
