package org.vkl.codegen.service;

import org.apache.velocity.VelocityContext;
import org.vkl.codegen.model.ColumnInfo;
import org.vkl.codegen.model.GenConfig;
import org.vkl.codegen.model.TableInfo;
import org.vkl.codegen.util.GenUtils;
import org.vkl.codegen.util.VelocityUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class CodeGenService {

    public void generateCode(List<TableInfo> tables, GenConfig config, Consumer<String> logCallback) {
        String basePath = config.getGenPath();
        String packageName = config.getPackageName().replace(".", "/");
        String javaPath = basePath + "/src/main/java/" + packageName;
        String resourcesPath = basePath + "/src/main/resources/mapper/" + config.getModuleName();

        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        for (TableInfo table : tables) {
            logCallback.accept("正在生成 " + table.getFunctionName() + " 代码...");

            VelocityContext context = buildContext(table, config, date);

            generateDomain(table, context, javaPath, logCallback);
            generateVo(table, context, javaPath, logCallback);
            generateBo(table, context, javaPath, logCallback);
            generateMapper(table, context, javaPath, logCallback);
            generateService(table, context, javaPath, logCallback);
            generateServiceImpl(table, context, javaPath, logCallback);
            generateController(table, context, javaPath, logCallback);
            generateMapperXml(table, context, resourcesPath, logCallback);

            logCallback.accept(table.getFunctionName() + " 代码生成完成！");
        }

        logCallback.accept("所有代码生成完成！");
    }

    private VelocityContext buildContext(TableInfo table, GenConfig config, String date) {
        VelocityContext context = new VelocityContext();
        context.put("tableName", table.getTableName());
        context.put("tableComment", table.getTableComment());
        context.put("ClassName", table.getClassName());
        context.put("className", uncapitalize(table.getClassName()));
        context.put("businessName", table.getBusinessName());
        context.put("BusinessName", table.getClassName());
        context.put("functionName", table.getFunctionName());
        context.put("moduleName", table.getModuleName());
        context.put("packageName", config.getPackageName());
        context.put("author", config.getAuthor());
        context.put("datetime", date);
        context.put("columns", table.getColumns());
        context.put("pkColumn", table.getPkColumn());
        context.put("permissionPrefix", table.getPermissionPrefix());
        context.put("importList", GenUtils.getImportList(table));
        context.put("tplCategory", table.getTplCategory());
        context.put("dicts", "");
        context.put("table", table);

        return context;
    }

    private void generateDomain(TableInfo table, VelocityContext context, String basePath, Consumer<String> logCallback) {
        String content = VelocityUtils.render("vm/java/domain.java.vm", context);
        String path = basePath + "/domain/" + table.getClassName() + ".java";
        writeFile(path, content, logCallback);
    }

    private void generateVo(TableInfo table, VelocityContext context, String basePath, Consumer<String> logCallback) {
        String content = VelocityUtils.render("vm/java/vo.java.vm", context);
        String path = basePath + "/domain/vo/" + table.getClassName() + "Vo.java";
        writeFile(path, content, logCallback);
    }

    private void generateBo(TableInfo table, VelocityContext context, String basePath, Consumer<String> logCallback) {
        String content = VelocityUtils.render("vm/java/bo.java.vm", context);
        String path = basePath + "/domain/bo/" + table.getClassName() + "Bo.java";
        writeFile(path, content, logCallback);
    }

    private void generateMapper(TableInfo table, VelocityContext context, String basePath, Consumer<String> logCallback) {
        String content = VelocityUtils.render("vm/java/mapper.java.vm", context);
        String path = basePath + "/mapper/" + table.getClassName() + "Mapper.java";
        writeFile(path, content, logCallback);
    }

    private void generateService(TableInfo table, VelocityContext context, String basePath, Consumer<String> logCallback) {
        String content = VelocityUtils.render("vm/java/service.java.vm", context);
        String path = basePath + "/service/I" + table.getClassName() + "Service.java";
        writeFile(path, content, logCallback);
    }

    private void generateServiceImpl(TableInfo table, VelocityContext context, String basePath, Consumer<String> logCallback) {
        String content = VelocityUtils.render("vm/java/serviceImpl.java.vm", context);
        String path = basePath + "/service/impl/" + table.getClassName() + "ServiceImpl.java";
        writeFile(path, content, logCallback);
    }

    private void generateController(TableInfo table, VelocityContext context, String basePath, Consumer<String> logCallback) {
        String content = VelocityUtils.render("vm/java/controller.java.vm", context);
        String path = basePath + "/controller/" + table.getClassName() + "Controller.java";
        writeFile(path, content, logCallback);
    }

    private void generateMapperXml(TableInfo table, VelocityContext context, String basePath, Consumer<String> logCallback) {
        String content = VelocityUtils.render("vm/xml/mapper.xml.vm", context);
        String path = basePath + "/" + table.getClassName() + "Mapper.xml";
        writeFile(path, content, logCallback);
    }

    private void writeFile(String path, String content, Consumer<String> logCallback) {
        try {
            Path filePath = Paths.get(path);
            Files.createDirectories(filePath.getParent());
            Files.writeString(filePath, content, StandardCharsets.UTF_8);
            logCallback.accept("  生成: " + path);
        } catch (IOException e) {
            logCallback.accept("  写入失败: " + path + " - " + e.getMessage());
        }
    }

    private String uncapitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toLowerCase(str.charAt(0)) + str.substring(1);
    }
}
