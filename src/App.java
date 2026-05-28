import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Main Application class for the modular Todo Application - Group 6.
 * <p>
 * This application provides user authentication (login/registration),
 * data persistence, multi-todo list management, and task list editing capabilities.
 * It is styled using a modern, slate-dark responsive GUI.
 * </p>
 * 
 * @author Haruna Abdullahi Saleh (CIS/STE/23/1059)
 * @author Mustapha Usman Musa (CIS/STE/23/1057)
 * @author Muhammad Adam Abdullahi (CIS/STE/23/1061)
 * @author Usman Sahalu (CIS/STE/23/1064)
 * @author Ishaq Salisu (CIS/STE/23/1062)
 * @author Ibrahim Musa Dangaladima (CIS/STE/23/1065)
 * @author Aisha Abubakar (CIS/STE/23/1060)
 * @version 1.0
 */
public class App extends Application {

    // --- State Variables ---
    private List<User> users = new ArrayList<>();
    private User currentUser = null;
    private TodoList activeList = null;

    // --- UI Controls & Windows ---
    private Stage primaryStage;
    private VBox listContainer; // Container for rendering tasks in the dashboard
    private ListView<TodoList> sidebarListView; // ListView for lists in sidebar
    private Label dashboardHeaderLabel;
    private Label progressLabel;
    private ProgressBar taskProgressBar;
    private TextField newTaskField;
    private Label loginErrorLabel;
    private Label loginSuccessLabel;

    // --- Constants ---
    private static final String DATA_FILE = "todo_data.txt";

    /**
     * Entry point of the application.
     * 
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Initializes the application, loads database, and configures the main stage.
     * 
     * @param stage the primary stage for this application
     */
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.primaryStage.setTitle("Todo Task Manager - Group 6");

        // Load data from file
        loadData();

        // Start with the login view
        showLoginView();
        
        this.primaryStage.setResizable(false);
        this.primaryStage.show();
    }

    // =========================================================================
    // 1. Data Model Classes
    // =========================================================================

    /**
     * Represents an individual User of the application.
     */
    public static class User {
        private final String username;
        private final String password;
        private final List<TodoList> todoLists;

        /**
         * Constructs a new User.
         * 
         * @param username the user's login username
         * @param password the user's password
         */
        public User(String username, String password) {
            assert username != null && !username.trim().isEmpty() : "Username cannot be null or empty";
            assert password != null && !password.trim().isEmpty() : "Password cannot be null or empty";
            this.username = username;
            this.password = password;
            this.todoLists = new ArrayList<>();
        }

        public String getUsername() {
            return username;
        }

        public String getPassword() {
            return password;
        }

        public List<TodoList> getTodoLists() {
            return todoLists;
        }
    }

    /**
     * Represents a discrete collection of Todo items (e.g. Work, Shopping).
     */
    public static class TodoList {
        private String name;
        private final List<TodoItem> items;

        /**
         * Constructs a new TodoList.
         * 
         * @param name the unique name of this list
         */
        public TodoList(String name) {
            assert name != null && !name.trim().isEmpty() : "TodoList name cannot be null or empty";
            this.name = name;
            this.items = new ArrayList<>();
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            assert name != null && !name.trim().isEmpty() : "New name cannot be null or empty";
            this.name = name;
        }

        public List<TodoItem> getItems() {
            return items;
        }

        @Override
        public String toString() {
            return "📁 " + name;
        }
    }

    /**
     * Represents an individual task item in a TodoList.
     */
    public static class TodoItem {
        private String title;
        private boolean completed;

        /**
         * Constructs a new TodoItem.
         * 
         * @param title the summary of the task
         * @param completed the initial status of the task
         */
        public TodoItem(String title, boolean completed) {
            assert title != null && !title.trim().isEmpty() : "TodoItem title cannot be null or empty";
            this.title = title;
            this.completed = completed;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            assert title != null && !title.trim().isEmpty() : "New title cannot be null or empty";
            this.title = title;
        }

        public boolean isCompleted() {
            return completed;
        }

        public void setCompleted(boolean completed) {
            this.completed = completed;
        }
    }

    // =========================================================================
    // 2. Authentication and File I/O Logic
    // =========================================================================

    /**
     * Loads the saved database from local file system.
     * Uses custom parsing to safely build users, lists, and tasks.
     */
    private void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            // Seed a default admin account to facilitate testing
            User defaultAdmin = new User("admin", "password");
            TodoList demoList = new TodoList("Personal Projects");
            demoList.getItems().add(new TodoItem("Design JavaFX UI", true));
            demoList.getItems().add(new TodoItem("Complete Class Assignment", false));
            defaultAdmin.getTodoLists().add(demoList);
            users.add(defaultAdmin);
            saveData();
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            
            String line;
            User activeLoadingUser = null;
            TodoList activeLoadingList = null;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] tokens = line.split(":", 2);
                if (tokens.length < 2) continue;

                String type = tokens[0];
                String content = tokens[1];

                switch (type) {
                    case "U": // User declaration: U:username:password
                        String[] userParts = content.split(":", 2);
                        if (userParts.length == 2) {
                            activeLoadingUser = new User(unescape(userParts[0]), unescape(userParts[1]));
                            users.add(activeLoadingUser);
                            activeLoadingList = null;
                        }
                        break;

                    case "L": // List declaration: L:listname
                        if (activeLoadingUser != null) {
                            activeLoadingList = new TodoList(unescape(content));
                            activeLoadingUser.getTodoLists().add(activeLoadingList);
                        }
                        break;

                    case "I": // Item declaration: I:completed:title
                        if (activeLoadingList != null) {
                            String[] itemParts = content.split(":", 2);
                            if (itemParts.length == 2) {
                                boolean completed = Boolean.parseBoolean(itemParts[0]);
                                String title = unescape(itemParts[1]);
                                activeLoadingList.getItems().add(new TodoItem(title, completed));
                            }
                        }
                        break;
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading user database file: " + e.getMessage());
        }
    }

    /**
     * Serializes current system state into a plain text file.
     */
    private void saveData() {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(DATA_FILE), StandardCharsets.UTF_8))) {
            
            for (User u : users) {
                writer.write("U:" + escape(u.getUsername()) + ":" + escape(u.getPassword()));
                writer.newLine();
                for (TodoList list : u.getTodoLists()) {
                    writer.write("L:" + escape(list.getName()));
                    writer.newLine();
                    for (TodoItem item : list.getItems()) {
                        writer.write("I:" + item.isCompleted() + ":" + escape(item.getTitle()));
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("File Operation Error");
            alert.setHeaderText("Database Save Failed");
            alert.setContentText("Unable to save your progress locally: " + e.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * Helper to escape colons and backslashes in text lines.
     */
    private String escape(String text) {
        return text.replace("\\", "\\\\").replace(":", "\\c");
    }

    /**
     * Helper to unescape colons and backslashes in text lines.
     */
    private String unescape(String text) {
        return text.replace("\\c", ":").replace("\\\\", "\\");
    }

    /**
     * Handles authentication matching credentials.
     * 
     * @param username the target username
     * @param password the matching password
     * @return User object if successful, null otherwise
     * @throws IllegalArgumentException if inputs are empty
     */
    private User authenticateUser(String username, String password) throws IllegalArgumentException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim()) && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Registers a new user inside the database.
     * 
     * @param username the new username
     * @param password the password
     * @return newly created User
     * @throws IllegalArgumentException if username exists or credentials are empty
     */
    private User registerNewUser(String username, String password) throws IllegalArgumentException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        if (username.length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters");
        }
        if (password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters");
        }

        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                throw new IllegalArgumentException("Username is already registered!");
            }
        }

        User newUser = new User(username.trim(), password);
        // Add a default welcome todo list
        TodoList defaultList = new TodoList("💡 Getting Started");
        defaultList.getItems().add(new TodoItem("Click the '+' icon to add tasks", false));
        defaultList.getItems().add(new TodoItem("Check the checkbox to complete this task", true));
        newUser.getTodoLists().add(defaultList);

        users.add(newUser);
        saveData();
        return newUser;
    }

    // =========================================================================
    // 3. User Interface Scenic Views
    // =========================================================================

    /**
     * Renders and shows the card-based login/signup screen.
     */
    private void showLoginView() {
        currentUser = null;
        activeList = null;

        // Container Panel (VBox)
        VBox cardContainer = new VBox(20);
        cardContainer.getStyleClass().add("card-panel");
        cardContainer.setMaxWidth(380);
        cardContainer.setAlignment(Pos.CENTER);

        // Header Title & Sub
        Label brandIcon = new Label("🎯");
        brandIcon.setStyle("-fx-font-size: 40px;");
        Label appTitleLabel = new Label("Todo Workspace");
        appTitleLabel.getStyleClass().add("app-title");
        Label appSubtitleLabel = new Label("Group 6 JavaFX Application");
        appSubtitleLabel.getStyleClass().add("label-sub");

        VBox titleBox = new VBox(5, brandIcon, appTitleLabel, appSubtitleLabel);
        titleBox.setAlignment(Pos.CENTER);

        // Fields
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        VBox fieldsBox = new VBox(12, usernameField, passwordField);

        // State Feedback Labels
        loginErrorLabel = new Label();
        loginErrorLabel.getStyleClass().add("error-label");
        loginErrorLabel.setWrapText(true);
        loginErrorLabel.setAlignment(Pos.CENTER);

        loginSuccessLabel = new Label();
        loginSuccessLabel.getStyleClass().add("success-label");
        loginSuccessLabel.setWrapText(true);
        loginSuccessLabel.setAlignment(Pos.CENTER);

        // Buttons
        Button signInBtn = new Button("Sign In");
        signInBtn.getStyleClass().addAll("btn-primary");
        signInBtn.setMaxWidth(Double.MAX_VALUE);

        Button registerBtn = new Button("Register New Account");
        registerBtn.getStyleClass().addAll("btn-secondary");
        registerBtn.setMaxWidth(Double.MAX_VALUE);

        // Event actions
        signInBtn.setOnAction(e -> {
            loginErrorLabel.setText("");
            loginSuccessLabel.setText("");
            try {
                User matched = authenticateUser(usernameField.getText(), passwordField.getText());
                if (matched != null) {
                    currentUser = matched;
                    if (!currentUser.getTodoLists().isEmpty()) {
                        activeList = currentUser.getTodoLists().get(0);
                    }
                    showDashboardView();
                } else {
                    loginErrorLabel.setText("❌ Invalid username or password!");
                }
            } catch (IllegalArgumentException ex) {
                loginErrorLabel.setText("❌ " + ex.getMessage());
            }
        });

        registerBtn.setOnAction(e -> {
            loginErrorLabel.setText("");
            loginSuccessLabel.setText("");
            try {
                User registered = registerNewUser(usernameField.getText(), passwordField.getText());
                loginSuccessLabel.setText("✅ Registration successful! Please Sign In.");
                usernameField.setText(registered.getUsername());
                passwordField.clear();
            } catch (IllegalArgumentException ex) {
                loginErrorLabel.setText("❌ " + ex.getMessage());
            }
        });

        cardContainer.getChildren().addAll(titleBox, fieldsBox, loginErrorLabel, loginSuccessLabel, signInBtn, registerBtn);

        // Center card inside dark root layout
        StackPane rootPane = new StackPane(cardContainer);
        rootPane.setPadding(new Insets(30));
        rootPane.setStyle("-fx-background-color: #0f172a;"); // Explicit solid backing
        
        Scene scene = new Scene(rootPane, 420, 520);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    /**
     * Renders and displays the Main Todo Dashboard.
     */
    private void showDashboardView() {
        // Enforce state invariants
        assert currentUser != null : "User must be authenticated before viewing dashboard";

        // Layout Root Split Screen
        GridPane grid = new GridPane();
        grid.setStyle("-fx-background-color: #0f172a;");
        
        ColumnConstraints colSidebar = new ColumnConstraints(260);
        ColumnConstraints colMain = new ColumnConstraints();
        colMain.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(colSidebar, colMain);

        RowConstraints rowFull = new RowConstraints();
        rowFull.setVgrow(Priority.ALWAYS);
        grid.getRowConstraints().add(rowFull);

        // Left Sidebar VBox
        VBox sidebar = new VBox(20);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(260);

        // Sidebar Header
        Label avatarLabel = new Label("👤");
        avatarLabel.setStyle("-fx-font-size: 28px;");
        Label welcomeLabel = new Label("Welcome, " + currentUser.getUsername());
        welcomeLabel.getStyleClass().add("label-title");
        welcomeLabel.setWrapText(true);

        VBox profileBox = new VBox(5, avatarLabel, welcomeLabel);
        profileBox.setPadding(new Insets(10, 0, 10, 0));

        // Sidebar Navigation Title
        Label listTitleLabel = new Label("MY TODO LISTS");
        listTitleLabel.getStyleClass().add("label-sub");
        listTitleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748b;");

        // Sidebar List View
        sidebarListView = new ListView<>();
        sidebarListView.setPrefHeight(280);
        sidebarListView.getStyleClass().add("list-view");
        
        // Populate and select current
        refreshSidebarList();

        sidebarListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                activeList = newVal;
                refreshTaskViewPanel();
            }
        });

        // Sidebar Buttons Panel
        Button createListBtn = new Button("➕ Create List");
        createListBtn.getStyleClass().addAll("btn-primary");
        createListBtn.setMaxWidth(Double.MAX_VALUE);
        createListBtn.setOnAction(e -> handleCreateTodoList());

        Button renameListBtn = new Button("✏️ Rename List");
        renameListBtn.getStyleClass().addAll("btn-secondary");
        renameListBtn.setMaxWidth(Double.MAX_VALUE);
        renameListBtn.setOnAction(e -> handleRenameTodoList());

        Button deleteListBtn = new Button("🗑️ Delete List");
        deleteListBtn.getStyleClass().addAll("btn-danger");
        deleteListBtn.setMaxWidth(Double.MAX_VALUE);
        deleteListBtn.setOnAction(e -> handleDeleteTodoList());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("🔒 Logout");
        logoutBtn.getStyleClass().addAll("btn-secondary");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> showLoginView());

        sidebar.getChildren().addAll(
            profileBox, 
            listTitleLabel, 
            sidebarListView, 
            createListBtn, 
            renameListBtn, 
            deleteListBtn, 
            spacer, 
            logoutBtn
        );

        // Right Main Area VBox
        VBox mainContent = new VBox(24);
        mainContent.getStyleClass().add("dashboard-main");
        
        // Active List Title
        dashboardHeaderLabel = new Label();
        dashboardHeaderLabel.getStyleClass().add("app-title");

        // Status / Progress Section
        progressLabel = new Label("0 of 0 tasks completed");
        progressLabel.getStyleClass().add("label-sub");

        taskProgressBar = new ProgressBar(0.0);
        taskProgressBar.setMaxWidth(Double.MAX_VALUE);
        taskProgressBar.getStyleClass().add("progress-bar");

        VBox progressBox = new VBox(6, progressLabel, taskProgressBar);

        // Input Box for adding task
        newTaskField = new TextField();
        newTaskField.setPromptText("What needs to be done? Enter new task...");
        HBox.setHgrow(newTaskField, Priority.ALWAYS);

        Button addTaskBtn = new Button("Add Task");
        addTaskBtn.getStyleClass().addAll("btn-success");
        addTaskBtn.setOnAction(e -> handleAddTask());
        
        // Trigger Add on Enter key
        newTaskField.setOnAction(e -> handleAddTask());

        HBox inputBar = new HBox(12, newTaskField, addTaskBtn);
        inputBar.setAlignment(Pos.CENTER);

        // Task Items ScrollPane Container
        listContainer = new VBox(12);
        listContainer.setAlignment(Pos.TOP_CENTER);
        
        ScrollPane taskScrollPane = new ScrollPane(listContainer);
        taskScrollPane.setFitToWidth(true);
        taskScrollPane.getStyleClass().add("scroll-pane");
        VBox.setVgrow(taskScrollPane, Priority.ALWAYS);

        mainContent.getChildren().addAll(dashboardHeaderLabel, progressBox, inputBar, taskScrollPane);

        grid.add(sidebar, 0, 0);
        grid.add(mainContent, 1, 0);

        Scene scene = new Scene(grid, 960, 640);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();

        // Initial task display populate
        refreshTaskViewPanel();
    }

    // =========================================================================
    // 4. Controller & Modular Action Operations
    // =========================================================================

    /**
     * Refreshes the lists in the sidebar navigation column.
     */
    private void refreshSidebarList() {
        assert currentUser != null : "User must be non-null to load sidebar";
        sidebarListView.getItems().clear();
        sidebarListView.getItems().addAll(currentUser.getTodoLists());
        if (activeList != null && currentUser.getTodoLists().contains(activeList)) {
            sidebarListView.getSelectionModel().select(activeList);
        } else if (!currentUser.getTodoLists().isEmpty()) {
            activeList = currentUser.getTodoLists().get(0);
            sidebarListView.getSelectionModel().select(activeList);
        } else {
            activeList = null;
        }
    }

    /**
     * Re-renders the task list rows based on active todo list selection.
     */
    private void refreshTaskViewPanel() {
        listContainer.getChildren().clear();

        if (activeList == null) {
            dashboardHeaderLabel.setText("No List Selected");
            progressLabel.setText("Create a new list on the sidebar to get started!");
            taskProgressBar.setProgress(0.0);
            newTaskField.setDisable(true);
            return;
        }

        newTaskField.setDisable(false);
        dashboardHeaderLabel.setText("📋 " + activeList.getName());

        List<TodoItem> items = activeList.getItems();
        long completedCount = items.stream().filter(TodoItem::isCompleted).count();
        int totalCount = items.size();

        // Update progress controls
        progressLabel.setText(completedCount + " of " + totalCount + " tasks completed");
        if (totalCount > 0) {
            taskProgressBar.setProgress((double) completedCount / totalCount);
        } else {
            taskProgressBar.setProgress(0.0);
        }

        // Generate cards for task rows
        for (TodoItem item : items) {
            HBox rowCard = new HBox(12);
            rowCard.getStyleClass().add("task-card");
            rowCard.setAlignment(Pos.CENTER_LEFT);

            if (item.isCompleted()) {
                rowCard.getStyleClass().add("task-card-completed");
            }

            // Checkbox
            CheckBox checkBox = new CheckBox();
            checkBox.setSelected(item.isCompleted());
            checkBox.setOnAction(e -> {
                item.setCompleted(checkBox.isSelected());
                saveData();
                refreshTaskViewPanel(); // Refresh to recalculate progress bar & styles
            });

            // Title Label
            Label titleLbl = new Label(item.getTitle());
            titleLbl.getStyleClass().add("task-title");
            HBox.setHgrow(titleLbl, Priority.ALWAYS);
            titleLbl.setMaxWidth(Double.MAX_VALUE);

            if (item.isCompleted()) {
                titleLbl.setStyle("-fx-text-fill: #64748b; -fx-strikethrough: true;");
            }

            // Action Buttons Pane
            Button editBtn = new Button("✏️");
            editBtn.getStyleClass().add("btn-icon");
            editBtn.setOnAction(e -> handleEditTodoItem(item));

            Button deleteBtn = new Button("🗑️");
            deleteBtn.getStyleClass().add("btn-icon");
            deleteBtn.setOnAction(e -> handleDeleteTodoItem(item));

            rowCard.getChildren().addAll(checkBox, titleLbl, editBtn, deleteBtn);
            listContainer.getChildren().add(rowCard);
        }
    }

    /**
     * Operation to create a new Todo list.
     */
    private void handleCreateTodoList() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create Todo List");
        dialog.setHeaderText("New Todo List");
        dialog.setContentText("Enter list name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            try {
                if (name.trim().isEmpty()) {
                    throw new IllegalArgumentException("List name cannot be blank!");
                }
                // Precondition check
                assert currentUser != null : "Current user cannot be null when creating list";
                
                TodoList newList = new TodoList(name.trim());
                currentUser.getTodoLists().add(newList);
                activeList = newList;
                
                saveData();
                refreshSidebarList();
                refreshTaskViewPanel();
            } catch (IllegalArgumentException ex) {
                showErrorDialog("Invalid input", ex.getMessage());
            }
        });
    }

    /**
     * Operation to rename an existing Todo list.
     */
    private void handleRenameTodoList() {
        if (activeList == null) {
            showErrorDialog("Operation Blocked", "Please select a todo list to rename first.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(activeList.getName());
        dialog.setTitle("Rename Todo List");
        dialog.setHeaderText("Rename: " + activeList.getName());
        dialog.setContentText("Enter new name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newName -> {
            try {
                if (newName.trim().isEmpty()) {
                    throw new IllegalArgumentException("New list name cannot be blank!");
                }
                
                activeList.setName(newName.trim());
                saveData();
                refreshSidebarList();
                refreshTaskViewPanel();
            } catch (IllegalArgumentException ex) {
                showErrorDialog("Invalid input", ex.getMessage());
            }
        });
    }

    /**
     * Operation to delete the active Todo list.
     */
    private void handleDeleteTodoList() {
        if (activeList == null) {
            showErrorDialog("Operation Blocked", "Please select a todo list to delete first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete List Confirmation");
        confirm.setHeaderText("Delete '" + activeList.getName() + "'?");
        confirm.setContentText("This will permanently delete this todo list and all its tasks.");

        Optional<ButtonType> btn = confirm.showAndWait();
        if (btn.isPresent() && btn.get() == ButtonType.OK) {
            assert currentUser != null : "User must be logged in to delete list";
            currentUser.getTodoLists().remove(activeList);
            
            if (!currentUser.getTodoLists().isEmpty()) {
                activeList = currentUser.getTodoLists().get(0);
            } else {
                activeList = null;
            }
            
            saveData();
            refreshSidebarList();
            refreshTaskViewPanel();
        }
    }

    /**
     * Operation to add a task to the active list.
     */
    private void handleAddTask() {
        if (activeList == null) {
            showErrorDialog("Operation Blocked", "Please select or create a todo list first.");
            return;
        }

        String title = newTaskField.getText();
        try {
            if (title == null || title.trim().isEmpty()) {
                throw new IllegalArgumentException("Task title cannot be empty!");
            }

            activeList.getItems().add(new TodoItem(title.trim(), false));
            newTaskField.clear();
            
            saveData();
            refreshTaskViewPanel();
        } catch (IllegalArgumentException ex) {
            showErrorDialog("Validation Error", ex.getMessage());
        }
    }

    /**
     * Operation to edit a task title.
     * 
     * @param item the TodoItem object to edit
     */
    private void handleEditTodoItem(TodoItem item) {
        assert item != null : "Task item cannot be null during editing";

        TextInputDialog dialog = new TextInputDialog(item.getTitle());
        dialog.setTitle("Edit Task Title");
        dialog.setHeaderText("Modify Task description");
        dialog.setContentText("Task title:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newTitle -> {
            try {
                if (newTitle.trim().isEmpty()) {
                    throw new IllegalArgumentException("Task title cannot be blank!");
                }
                item.setTitle(newTitle.trim());
                saveData();
                refreshTaskViewPanel();
            } catch (IllegalArgumentException ex) {
                showErrorDialog("Validation Error", ex.getMessage());
            }
        });
    }

    /**
     * Operation to delete a task from the active list.
     * 
     * @param item the TodoItem object to delete
     */
    private void handleDeleteTodoItem(TodoItem item) {
        assert activeList != null : "Active list cannot be null when deleting a task";
        assert item != null : "Task item to delete cannot be null";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Task");
        confirm.setHeaderText("Delete this task?");
        confirm.setContentText("\"" + item.getTitle() + "\"");

        Optional<ButtonType> btn = confirm.showAndWait();
        if (btn.isPresent() && btn.get() == ButtonType.OK) {
            activeList.getItems().remove(item);
            saveData();
            refreshTaskViewPanel();
        }
    }

    /**
     * Helper utility to render a consistent error dialog box.
     * 
     * @param header the header text
     * @param content the error explanation
     */
    private void showErrorDialog(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning Alert");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
