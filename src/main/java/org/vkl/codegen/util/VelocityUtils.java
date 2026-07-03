package org.vkl.codegen.util;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;

import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class VelocityUtils {

    private static boolean initialized = false;

    public static void init() {
        if (!initialized) {
            Properties p = new Properties();
            p.setProperty("resource.loader.file.class", "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
            p.setProperty(Velocity.INPUT_ENCODING, StandardCharsets.UTF_8.name());
            Velocity.init(p);
            initialized = true;
        }
    }

    public static String render(String templatePath, VelocityContext context) {
        init();
        try {
            Template template = Velocity.getTemplate(templatePath, StandardCharsets.UTF_8.name());
            StringWriter sw = new StringWriter();
            template.merge(context, sw);
            return sw.toString();
        } catch (Exception e) {
            throw new RuntimeException("渲染模板失败: " + templatePath, e);
        }
    }
}
