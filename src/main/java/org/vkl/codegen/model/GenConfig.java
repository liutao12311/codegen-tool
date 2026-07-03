package org.vkl.codegen.model;

import lombok.Data;

@Data
public class GenConfig {

    private String dbUrl;
    private String dbUsername;
    private String dbPassword;
    private String genPath;
    private String packageName = "org.vkl.inspect";
    private String moduleName = "inspect";
    private String author = "Lion Li";
    private String tablePrefix = "";
    private boolean autoRemovePre = true;

    private static GenConfig instance = new GenConfig();

    public static GenConfig getInstance() {
        return instance;
    }

    public String getModuleName(String packageName) {
        int lastIndex = packageName.lastIndexOf(".");
        int nameLength = packageName.length();
        return packageName.substring(lastIndex + 1, nameLength);
    }
}
