package com.JosephN.app;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    // Table + data
    private final ObservableList<Person> data = FXCollections.observableArrayList();
    private TableView<Person> table;

    // Form fields
    private TextField tfId;
    private TextField tfFirstName;
    private TextField tfLastName;
    private TextField tfDepartment;
    private TextField tfMajor;
    private TextField tfEmail;
    private TextField tfImageUrl;

    @Override
    public void start(Stage stage) {
        // Root: BorderPane
        BorderPane root = new BorderPane();

        // Top menu bar
        root.setTop(buildMenuBar());

        // Middle area is left, center and the right
        HBox middle = new HBox();
        middle.getStyleClass().add("middle");

        // Left
        VBox leftPanel = buildLeftPanel();
        // Center: TableView
        VBox centerPanel = buildCenterPanel();
        // Right
        VBox rightPanel = buildRightPanel();

        middle.getChildren().addAll(leftPanel, centerPanel, rightPanel);
        root.setCenter(middle);

        HBox bottomBar = new HBox();
        bottomBar.getStyleClass().add("bottom-bar");
        root.setBottom(bottomBar);

        Scene scene = new Scene(root, 920, 600);
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());

        stage.setTitle("FSC CSC325 _ Full Stack Project");
        stage.setScene(scene);
        stage.show();
    }

    // The UI
    private MenuBar buildMenuBar() {
        MenuBar menuBar = new MenuBar();
        menuBar.getStyleClass().add("top-menubar");

        Menu file = new Menu("File");
        Menu edit = new Menu("Edit");
        Menu theme = new Menu("Theme");
        Menu help = new Menu("Help");

        // The Menu items
        MenuItem exit = new MenuItem("Exit");
        exit.setOnAction(e -> System.exit(0));
        file.getItems().add(exit);

        menuBar.getMenus().addAll(file, edit, theme, help);
        return menuBar;
    }

    private VBox buildLeftPanel() {
        VBox left = new VBox();
        left.getStyleClass().add("left-panel");
        left.setAlignment(Pos.TOP_CENTER);
        left.setPadding(new Insets(12));

        // Image panel
        ImageView avatar = new ImageView();
        avatar.setFitWidth(110);
        avatar.setFitHeight(110);
        avatar.setPreserveRatio(true);

        try {
            Image img = new Image(getClass().getResource("/images/avatar.png").toExternalForm());
            avatar.setImage(img);
        } catch (Exception ignored) {

        }

        StackPane imageBox = new StackPane(avatar);
        imageBox.getStyleClass().add("avatar-box");

        left.getChildren().add(imageBox);
        return left;
    }

    private VBox buildCenterPanel() {
        VBox center = new VBox();
        center.getStyleClass().add("center-panel");
        center.setPadding(new Insets(0));
        table = new TableView<>();
        table.getStyleClass().add("main-table");

        TableColumn<Person, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getId()));

        TableColumn<Person, String> firstCol = new TableColumn<>("First Name");
        firstCol.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getFirstName()));

        TableColumn<Person, String> lastCol = new TableColumn<>("Last Name");
        lastCol.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getLastName()));

        TableColumn<Person, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getDepartment()));

        TableColumn<Person, String> majorCol = new TableColumn<>("Major");
        majorCol.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getMajor()));

        TableColumn<Person, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getEmail()));

        table.getColumns().addAll(idCol, firstCol, lastCol, deptCol, majorCol, emailCol);
        table.setItems(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // When user clicks a row = fill form
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, p) -> {
            if (p != null) fillForm(p);
        });

        center.getChildren().add(table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return center;
    }

    private VBox buildRightPanel() {
        VBox right = new VBox(10);
        right.getStyleClass().add("right-panel");
        right.setPadding(new Insets(14));

        tfId = makeField("ID");
        tfFirstName = makeField("First Name");
        tfLastName = makeField("Last Name");
        tfDepartment = makeField("Department");
        tfMajor = makeField("Major");
        tfEmail = makeField("Email");
        tfImageUrl = makeField("imageURL");

        Button btnClear = new Button("Clear");
        Button btnAdd = new Button("Add");
        Button btnDelete = new Button("Delete");
        Button btnEdit = new Button("Edit");

        btnClear.getStyleClass().add("action-btn");
        btnAdd.getStyleClass().add("action-btn");
        btnDelete.getStyleClass().add("action-btn");
        btnEdit.getStyleClass().add("action-btn");

        // Button actions
        btnClear.setOnAction(e -> clearForm());
        btnAdd.setOnAction(e -> {
            Person p = readFormAsPerson();
            if (p == null) return; // invalid input
            data.add(p);
            clearForm();
        });

        btnDelete.setOnAction(e -> {
            Person selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                data.remove(selected);
                clearForm();
            } else {
                showMessage("Select a row to delete.");
            }
        });

        btnEdit.setOnAction(e -> {
            Person selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showMessage("Select a row to edit.");
                return;
            }
            Person updated = readFormAsPerson();
            if (updated == null) return;

            selected.setId(updated.getId());
            selected.setFirstName(updated.getFirstName());
            selected.setLastName(updated.getLastName());
            selected.setDepartment(updated.getDepartment());
            selected.setMajor(updated.getMajor());
            selected.setEmail(updated.getEmail());
            selected.setImageUrl(updated.getImageUrl());

            table.refresh();
            clearForm();
        });
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        right.getChildren().addAll(
                tfId, tfFirstName, tfLastName, tfDepartment, tfMajor, tfEmail, tfImageUrl,
                spacer,
                btnClear, btnAdd, btnDelete, btnEdit
        );

        return right;
    }

    private TextField makeField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("form-field");
        return tf;
    }

    private void fillForm(Person p) {
        tfId.setText(String.valueOf(p.getId()));
        tfFirstName.setText(p.getFirstName());
        tfLastName.setText(p.getLastName());
        tfDepartment.setText(p.getDepartment());
        tfMajor.setText(p.getMajor());
        tfEmail.setText(p.getEmail());
        tfImageUrl.setText(p.getImageUrl());
    }

    private void clearForm() {
        tfId.clear();
        tfFirstName.clear();
        tfLastName.clear();
        tfDepartment.clear();
        tfMajor.clear();
        tfEmail.clear();
        tfImageUrl.clear();
        table.getSelectionModel().clearSelection();
    }

    private Person readFormAsPerson() {
        String idText = tfId.getText().trim();
        String first = tfFirstName.getText().trim();
        String last = tfLastName.getText().trim();
        String dept = tfDepartment.getText().trim();
        String major = tfMajor.getText().trim();
        String email = tfEmail.getText().trim();
        String imageUrl = tfImageUrl.getText().trim();

        if (idText.isEmpty() || first.isEmpty() || last.isEmpty()) {
            showMessage("Please fill in at least ID, First Name, Last Name.");
            return null;
        }

        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            showMessage("ID must be a number.");
            return null;
        }
        return new Person(id, first, last, dept, major, email, imageUrl);
    }
    private void showMessage(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
    public static void main(String[] args) {
        launch();
    }
}