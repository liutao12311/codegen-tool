# codegen-tool

基于 JavaFX 的代码生成工具，专为 [RuoYi-Vue-Plus](https://gitee.com/JavaLionLi/RuoYi-Vue-Plus) 框架设计。连接 MySQL 数据库，读取表结构，一键生成 Controller、Service、Mapper、Domain、VO、BO 及 Mapper XML 等全套代码。

## 功能特性

- **数据库连接** - 支持 MySQL 连接测试与表结构读取
- **表选择** - 可视化选择要生成代码的数据库表
- **代码生成** - 使用 Apache Velocity 模板引擎生成代码
- **配置持久化** - 自动保存数据库连接信息和生成配置
- **RuoYi-Vue-Plus 风格** - 生成代码完全适配 RuoYi-Vue-Plus 项目结构

## 生成内容

| 模块 | 文件 | 说明 |
|------|------|------|
| Domain | `domain/XXX.java` | 实体类，含 MyBatis-Plus 注解 |
| VO | `domain/vo/XXXVo.java` | 视图对象 |
| BO | `domain/bo/XXXBo.java` | 业务对象 |
| Mapper | `mapper/XXXMapper.java` | 数据访问接口 |
| Mapper XML | `mapper/XXXMapper.xml` | MyBatis 映射文件 |
| Service | `service/IXXXService.java` | 服务接口 |
| ServiceImpl | `service/impl/XXXServiceImpl.java` | 服务实现 |
| Controller | `controller/XXXController.java` | 控制器 |

## 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 5.7+ / 8.0+

## 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/liutao12311/codegen-tool.git
cd codegen-tool
```

### 2. 编译打包

```bash
mvn clean package -DskipTests
```

### 3. 运行

```bash
# 方式一：直接运行
mvn javafx:run

# 方式二：运行打包好的 jar
java --module-path "path\to\javafx-sdk-17.0.2\lib" --add-modules javafx.controls,javafx.fxml -jar target\codegen-tool-1.0.0.jar
```

> Windows 用户可直接下载 JavaFX SDK，解压后通过 `--module-path` 指定 lib 目录。

## 使用说明

1. **填写数据库信息** - 输入 MySQL 连接 URL、用户名和密码，点击"测试连接"验证
2. **连接数据库** - 点击"连接"加载数据库中的表列表
3. **选择表** - 勾选需要生成代码的表
4. **配置生成选项** - 设置生成路径、包名、模块名、作者等信息
5. **生成代码** - 点击"生成"按钮，代码将输出到指定目录

### 配置项说明

| 配置项 | 说明 | 示例 |
|--------|------|------|
| 生成路径 | 代码输出目录 | `D:\project` |
| 包名 | Java 包名 | `com.ruoyi.system` |
| 模块名 | 业务模块名 | `system` |
| 作者 | 代码作者 | `admin` |
| 表前缀 | 移除的表前缀 | `sys_` |
| 自动去前缀 | 是否自动移除表前缀 | 勾选 |

## 技术栈

- **JavaFX 17** - 桌面 UI
- **Maven** - 构建管理
- **MySQL Connector/J** - 数据库连接
- **Apache Velocity 2.3** - 模板引擎
- **Hutool 5.8** - 工具类库
- **Lombok** - 简化代码
- **MyBatis-Plus** - 生成的代码基于 MP 注解

## 项目结构

```
codegen-tool/
├── pom.xml
├── src/main/java/org/vkl/codegen/
│   ├── CodeGenApplication.java    # JavaFX 启动类
│   ├── Launcher.java              # 启动入口（规避模块化问题）
│   ├── controller/
│   │   └── MainController.java    # 主界面控制器
│   ├── model/
│   │   ├── ColumnInfo.java        # 列信息模型
│   │   ├── GenConfig.java         # 生成配置模型
│   │   └── TableInfo.java         # 表信息模型
│   ├── service/
│   │   ├── CodeGenService.java    # 代码生成服务
│   │   └── DatabaseService.java   # 数据库服务
│   └── util/
│       ├── ConfigManager.java     # 配置管理
│       ├── GenConstants.java      # 生成常量定义
│       ├── GenUtils.java          # 生成工具类
│       └── VelocityUtils.java     # Velocity 工具类
└── src/main/resources/
    ├── fxml/main.fxml             # 主界面布局
    ├── style.css                  # 样式表
    └── vm/                        # Velocity 模板
        ├── java/                  # Java 模板
        └── xml/                   # XML 模板
```

## License

[MIT](LICENSE)
