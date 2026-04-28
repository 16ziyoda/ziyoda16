package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuthorsManager extends Application {

    private TableView<Author> tableView;
    private TextField firstNameField;
    private TextField lastNameField;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        tableView = new TableView<>();

        TableColumn<Author, Integer> idCol = new TableColumn<>("AuthorID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("authorID"));

        TableColumn<Author, String> fnCol = new TableColumn<>("FirstName");
        fnCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<Author, String> lnCol = new TableColumn<>("LastName");
        lnCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        tableView.getColumns().addAll(idCol, fnCol, lnCol);

        firstNameField = new TextField();
        firstNameField.setPromptText("First Name");

        lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");

        addBtn.setOnAction(e -> addAuthor());
        updateBtn.setOnAction(e -> updateAuthor());
        deleteBtn.setOnAction(e -> deleteAuthor());

        HBox controls = new HBox(10, firstNameField, lastNameField,
                addBtn, updateBtn, deleteBtn);

        VBox root = new VBox(10, tableView, controls);
        root.setPadding(new Insets(15));

        loadAuthors();

        stage.setTitle("Authors Manager");
        stage.setScene(new Scene(root, 550, 400));
        stage.show();
    }

    private void loadAuthors() {
        List<Author> authors = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Authors")) {

            while (rs.next()) {
                authors.add(new Author(
                        rs.getInt("AuthorID"),
                        rs.getString("FirstName"),
                        rs.getString("LastName")
                ));
            }

            tableView.getItems().setAll(authors);

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void addAuthor() {
        String sql = "INSERT INTO Authors (FirstName, LastName) VALUES (?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, firstNameField.getText());
            ps.setString(2, lastNameField.getText());
            ps.executeUpdate();

            firstNameField.clear();
            lastNameField.clear();

            loadAuthors();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void updateAuthor() {
        Author selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        String sql = "UPDATE Authors SET FirstName=?, LastName=? WHERE AuthorID=?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, firstNameField.getText());
            ps.setString(2, lastNameField.getText());
            ps.setInt(3, selected.getAuthorID());
            ps.executeUpdate();

            loadAuthors();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void deleteAuthor() {
        Author selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        String sql = "DELETE FROM Authors WHERE AuthorID=?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, selected.getAuthorID());
            ps.executeUpdate();

            loadAuthors();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}