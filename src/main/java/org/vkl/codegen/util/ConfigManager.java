package org.vkl.codegen.util;

import org.vkl.codegen.model.GenConfig;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class ConfigManager {

    private static final String CONFIG_FILE = System.getProperty("user.home") + "/.codegen-tool/config.properties";

    private static final String KEY_DB_URL = "db.url";
    private static final String KEY_DB_USERNAME = "db.username";
    private static final String KEY_DB_PASSWORD = "db.password";
    private static final String KEY_GEN_PATH = "gen.path";
    private static final String KEY_PACKAGE_NAME = "package.name";
    private static final String KEY_MODULE_NAME = "module.name";
    private static final String KEY_AUTHOR = "author";
    private static final String KEY_TABLE_PREFIX = "table.prefix";
    private static final String KEY_AUTO_REMOVE_PRE = "auto.remove.pre";

    public static void saveConfig(GenConfig config, String dbUrl, String dbUsername, String dbPassword) {
        try {
            Path path = Paths.get(CONFIG_FILE);
            Files.createDirectories(path.getParent());

            Properties props = new Properties();
            props.setProperty(KEY_DB_URL, dbUrl != null ? dbUrl : "");
            props.setProperty(KEY_DB_USERNAME, dbUsername != null ? dbUsername : "");
            props.setProperty(KEY_DB_PASSWORD, dbPassword != null ? dbPassword : "");
            props.setProperty(KEY_GEN_PATH, config.getGenPath() != null ? config.getGenPath() : "");
            props.setProperty(KEY_PACKAGE_NAME, config.getPackageName() != null ? config.getPackageName() : "");
            props.setProperty(KEY_MODULE_NAME, config.getModuleName() != null ? config.getModuleName() : "");
            props.setProperty(KEY_AUTHOR, config.getAuthor() != null ? config.getAuthor() : "");
            props.setProperty(KEY_TABLE_PREFIX, config.getTablePrefix() != null ? config.getTablePrefix() : "");
            props.setProperty(KEY_AUTO_REMOVE_PRE, String.valueOf(config.isAutoRemovePre()));

            try (OutputStream out = Files.newOutputStream(path)) {
                props.store(out, "CodeGen Tool Configuration");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Properties loadConfig() {
        Properties props = new Properties();
        try {
            Path path = Paths.get(CONFIG_FILE);
            if (Files.exists(path)) {
                try (InputStream in = Files.newInputStream(path)) {
                    props.load(in);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return props;
    }

    public static String getDbUrl() {
        return loadConfig().getProperty(KEY_DB_URL, "jdbc:mysql://localhost:3306/ruoyi-vue-plus?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8&autoReconnect=true&rewriteBatchedStatements=true&allowPublicKeyRetrieval=true");
    }

    public static String getDbUsername() {
        return loadConfig().getProperty(KEY_DB_USERNAME, "root");
    }

    public static String getDbPassword() {
        return loadConfig().getProperty(KEY_DB_PASSWORD, "root");
    }

    public static String getGenPath() {
        return loadConfig().getProperty(KEY_GEN_PATH, "");
    }

    public static String getPackageName() {
        return loadConfig().getProperty(KEY_PACKAGE_NAME, "org.vkl.inspect");
    }

    public static String getModuleName() {
        return loadConfig().getProperty(KEY_MODULE_NAME, "inspect");
    }

    public static String getAuthor() {
        return loadConfig().getProperty(KEY_AUTHOR, "Lion Li");
    }

    public static String getTablePrefix() {
        return loadConfig().getProperty(KEY_TABLE_PREFIX, "");
    }

    public static boolean isAutoRemovePre() {
        return Boolean.parseBoolean(loadConfig().getProperty(KEY_AUTO_REMOVE_PRE, "true"));
    }
}
