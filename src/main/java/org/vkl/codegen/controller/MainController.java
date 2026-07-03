package org.vkl.codegen.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import org.vkl.codegen.model.GenConfig;
import org.vkl.codegen.model.TableInfo;
import org.vkl.codegen.service.CodeGenService;
import org.vkl.codegen.service.DatabaseService;
import org.vkl.codegen.util.ConfigManager;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

public class MainController {

    @FXML
    private TextField txtDbUrl;
    @FXML
    private TextField txtDbUsername;
    @FXML
    private PasswordField txtDbPassword;
    @FXML
    private Button btnConnect;
    @FXML
    private Button btnTestConn;

    @FXML
    private TextField txtGenPath;
    @FXML
    private Button btnBrowse;
    @FXML
    private TextField txtPackageName;
    @FXML
    private TextField txtModuleName;
    @FXML
    private TextField txtAuthor;
    @FXML
    private TextField txtTablePrefix;
    @FXML
    private CheckBox chkAutoRemovePre;

    @FXML
    private TableView<TableInfo> tblTables;
    @FXML
    private TableColumn<TableInfo, Boolean> colSelect;
    @FXML
    private TableColumn<TableInfo, String> colTableName;
    @FXML
    private TableColumn<TableInfo, String> colTableComment;
    @FXML
    private Button btnSelectAll;
    @FXML
    private Button btnDeselectAll;

    @FXML
    private Button btnGenerate;
    @FXML
    private TextArea txtLog;

    private DatabaseService databaseService = new DatabaseService();
    private CodeGenService codeGenService = new CodeGenService();
    private ObservableList<TableInfo> tableList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        loadSavedConfig();
        setupTableColumns();
    }

    private void loadSavedConfig() {
        txtDbUrl.setText(ConfigManager.getDbUrl());
        txtDbUsername.setText(ConfigManager.getDbUsername());
        txtDbPassword.setText(ConfigManager.getDbPassword());
        txtGenPath.setText(ConfigManager.getGenPath());
        txtPackageName.setText(ConfigManager.getPackageName());
        txtModuleName.setText(ConfigManager.getModuleName());
        txtAuthor.setText(ConfigManager.getAuthor());
        txtTablePrefix.setText(ConfigManager.getTablePrefix());
        chkAutoRemovePre.setSelected(ConfigManager.isAutoRemovePre());
    }

    private void saveConfig() {
        GenConfig config = new GenConfig();
        config.setGenPath(txtGenPath.getText());
        config.setPackageName(txtPackageName.getText());
        config.setModuleName(txtModuleName.getText());
        config.setAuthor(txtAuthor.getText());
        config.setTablePrefix(txtTablePrefix.getText());
        config.setAutoRemovePre(chkAutoRemovePre.isSelected());

        ConfigManager.saveConfig(config, txtDbUrl.getText(), txtDbUsername.getText(), txtDbPassword.getText());
    }

    private void setupTableColumns() {
        colSelect.setCellValueFactory(param -> param.getValue().selectedProperty());
        colSelect.setCellFactory(CheckBoxTableCell.forTableColumn(colSelect));
        colSelect.setEditable(true);
        colSelect.setOnEditCommit(event -> {
            TableInfo table = event.getRowValue();
            table.setSelected(event.getNewValue());
        });

        colTableName.setCellValueFactory(new PropertyValueFactory<>("tableName"));
        colTableComment.setCellValueFactory(new PropertyValueFactory<>("tableComment"));

        tblTables.setItems(tableList);
        tblTables.setEditable(true);
    }

    @FXML
    private void onTestConnection() {
        String url = txtDbUrl.getText();
        String username = txtDbUsername.getText();
        String password = txtDbPassword.getText();

        if (url.isEmpty() || username.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "请填写数据库连接信息");
            return;
        }

        boolean success = databaseService.testConnection(url, username, password);
        if (success) {
            showAlert(Alert.AlertType.INFORMATION, "数据库连接成功！");
        } else {
            showAlert(Alert.AlertType.ERROR, "数据库连接失败，请检查连接信息！");
        }
    }

    @FXML
    private void onConnect() {
        String url = txtDbUrl.getText();
        String username = txtDbUsername.getText();
        String password = txtDbPassword.getText();

        if (url.isEmpty() || username.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "请填写数据库连接信息");
            return;
        }

        try {
            databaseService.connect(url, username, password);
            List<TableInfo> tables = databaseService.getAllTables();
            tableList.clear();
            tableList.addAll(tables);
            log("连接成功，共加载 " + tables.size() + " 张表");
            saveConfig();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "连接失败: " + e.getMessage());
            log("连接失败: " + e.getMessage());
        }
    }

    @FXML
    private void onBrowse() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("选择生成路径");
        File file = chooser.showDialog(getStage());
        if (file != null) {
            txtGenPath.setText(file.getAbsolutePath());
            saveConfig();
        }
    }

    @FXML
    private void onSelectAll() {
        for (TableInfo table : tableList) {
            table.setSelected(true);
        }
        tblTables.refresh();
    }

    @FXML
    private void onDeselectAll() {
        for (TableInfo table : tableList) {
            table.setSelected(false);
        }
        tblTables.refresh();
    }

    @FXML
    private void onGenerate() {
        String genPath = txtGenPath.getText();
        if (genPath.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "请选择生成路径");
            return;
        }

        List<TableInfo> selectedTables = tableList.stream()
            .filter(TableInfo::isSelected)
            .collect(Collectors.toList());

        if (selectedTables.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "请选择要生成的表");
            return;
        }

        GenConfig config = new GenConfig();
        config.setGenPath(genPath);
        config.setPackageName(txtPackageName.getText());
        config.setModuleName(txtModuleName.getText());
        config.setAuthor(txtAuthor.getText());
        config.setTablePrefix(txtTablePrefix.getText());
        config.setAutoRemovePre(chkAutoRemovePre.isSelected());

        saveConfig();

        txtLog.clear();

        new Thread(() -> {
            try {
                for (TableInfo table : selectedTables) {
                    TableInfo fullTable = databaseService.getTableInfo(table.getTableName(), config);
                    table.setClassName(fullTable.getClassName());
                    table.setBusinessName(fullTable.getBusinessName());
                    table.setFunctionName(fullTable.getFunctionName());
                    table.setModuleName(config.getModuleName());
                    table.setColumns(fullTable.getColumns());
                    table.setPkColumn(fullTable.getPkColumn());
                }

                codeGenService.generateCode(selectedTables, config, this::log);
            } catch (Exception e) {
                log("生成失败: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }

    private void log(String message) {
        Platform.runLater(() -> {
            txtLog.appendText(message + "\n");
        });
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.showAndWait();
    }

    private Stage getStage() {
        return (Stage) txtDbUrl.getScene().getWindow();
    }
}
