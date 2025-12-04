import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class GUI extends Application {

    private ZorkULGame game;
    private TextArea output;
    private TextField itemField;
    private TextField interactField;
    private TextField codeField;
    private ImageView roomImageView;
    private ImageView minimapView;
    private Label statusLabel;
    private GameState currentState;
    private VBox codeSection;

    @Override
    public void start(Stage stage) {
        game = new ZorkULGame();
        currentState = GameState.PLAYING;

        // ===== TOP STATUS BAR =====
        statusLabel = new Label("Status: Trapped in the house... Find a way out!");
        statusLabel.setFont(new Font("Arial", 14));
        statusLabel.setStyle(
                "-fx-background-color: #111111;" +
                        "-fx-text-fill: #f8f8f8;" +
                        "-fx-padding: 10;" +
                        "-fx-font-weight: bold;");
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setAlignment(Pos.CENTER);

        // ===== LEFT SIDE: IMAGE + MINIMAP + OUTPUT =====
        output = new TextArea();
        output.setEditable(false);
        output.setWrapText(true);
        output.setPrefSize(900, 280);   // UPDATED SIZE
        output.setStyle(
                "-fx-control-inner-background: #000000;" +
                        "-fx-text-fill: #f0f0f0;" +
                        "-fx-font-family: 'Consolas', 'Monaco', monospace;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10;");

        output.setText(game.getWelcomeText());

        // Room Image (UPDATED — MUCH LARGER)
        roomImageView = new ImageView();
        roomImageView.setFitWidth(550);
        roomImageView.setFitHeight(350);
        roomImageView.setPreserveRatio(true);
        roomImageView.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 10, 0, 0, 0);");

        // Minimap Image (UPDATED — MUCH LARGER)
        minimapView = new ImageView();
        minimapView.setFitWidth(300);
        minimapView.setFitHeight(300);
        minimapView.setPreserveRatio(true);
        minimapView.setStyle(
                "-fx-background-color: #1a1a1a;" +
                        "-fx-border-color: #555555;" +
                        "-fx-border-width: 2;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 10, 0, 0, 0);");

        // Load initial images
        loadRoomImage("basement");
        loadMinimapImage();

        // Horizontal layout for images (UPDATED SPACING)
        HBox imageBox = new HBox(20, roomImageView, minimapView);
        imageBox.setAlignment(Pos.CENTER);
        imageBox.setPadding(new Insets(10, 10, 5, 10));

        VBox leftSide = new VBox(15, imageBox, output);
        leftSide.setPadding(new Insets(15));
        leftSide.setStyle("-fx-background-color: #121212;");
        VBox.setVgrow(output, Priority.ALWAYS);

        // ===== RIGHT SIDE: CONTROLS =====

        Label movementLabel = createSectionLabel("⚡ Movement");

        Button north = createDarkButton("↑ North");
        Button south = createDarkButton("↓ South");
        Button east  = createDarkButton("→ East");
        Button west  = createDarkButton("← West");
        Button up    = createDarkButton("⬆ Up");
        Button down  = createDarkButton("⬇ Down");
        Button look  = createDarkButton("👁 Look");

        GridPane compass = new GridPane();
        compass.setHgap(8);
        compass.setVgap(8);
        compass.setAlignment(Pos.CENTER);

        compass.add(up,    0, 0);
        compass.add(north, 1, 0);
        compass.add(down,  2, 0);
        compass.add(west,  0, 1);
        compass.add(look,  1, 1);
        compass.add(east,  2, 1);
        compass.add(south, 1, 2);

        // Item Section
        Label itemLabel = createSectionLabel("Item Actions");

        itemField = new TextField();
        itemField.setPromptText("Enter item name...");
        itemField.setPrefWidth(260);
        itemField.setStyle(
                "-fx-background-color: #2a2a2a;" +
                        "-fx-text-fill: #f0f0f0;" +
                        "-fx-prompt-text-fill: #888888;" +
                        "-fx-padding: 8;" +
                        "-fx-border-color: #444444;" +
                        "-fx-border-width: 1;");

        Button take      = createDarkButton("Take");
        Button drop      = createDarkButton("Drop");
        Button inventory = createDarkButton("Inventory");

        HBox itemButtons = new HBox(8, take, drop, inventory);
        itemButtons.setAlignment(Pos.CENTER);

        // Interact Section
        Label interactLabel = createSectionLabel("Interact");

        interactField = new TextField();
        interactField.setPromptText("NPC or object (rat, closet, drawer, box, x)");
        interactField.setPrefWidth(260);
        interactField.setStyle(
                "-fx-background-color: #2a2a2a;" +
                        "-fx-text-fill: #f0f0f0;" +
                        "-fx-prompt-text-fill: #888888;" +
                        "-fx-padding: 8;" +
                        "-fx-border-color: #444444;" +
                        "-fx-border-width: 1;");

        Button interact = createDarkButton("Interact");

        Label debugHint = new Label("Tip: Type 'x' and click Interact for debug mode");
        debugHint.setFont(new Font("Arial", 10));
        debugHint.setStyle("-fx-text-fill: #666666;");

        // Code Section
        Label codeLabel = createSectionLabel("Code Entry");

        codeField = new TextField();
        codeField.setPromptText("3-digit code...");
        codeField.setPrefWidth(150);

        Button enterCode = createDarkButton("Enter Code");

        codeSection = new VBox(8, codeLabel, codeField, enterCode);
        codeSection.setVisible(false);
        codeSection.setManaged(false);

        // Game Controls
        Label gameLabel = createSectionLabel("Game");

        Button save = createDarkButton("Save Game");
        Button load = createDarkButton("Load Game");
        Button help = createDarkButton("Help");
        Button quit = createDarkButton("Quit");

        VBox rightSide = new VBox(
                15,
                movementLabel, compass,
                new Separator(),
                itemLabel, itemField, itemButtons,
                new Separator(),
                interactLabel, interactField, interact, debugHint,
                new Separator(),
                codeSection,
                new Separator(),
                gameLabel, save, load, help, quit
        );
        rightSide.setAlignment(Pos.TOP_CENTER);
        rightSide.setPadding(new Insets(15));
        rightSide.setPrefWidth(320);
        rightSide.setStyle("-fx-background-color: #181818;");

        BorderPane main = new BorderPane();
        main.setTop(statusLabel);
        main.setLeft(leftSide);
        main.setRight(rightSide);
        main.setStyle("-fx-background-color: #050505;");

        // UPDATED WINDOW SIZE
        Scene scene = new Scene(main, 1300, 800);
        stage.setScene(scene);
        stage.setTitle("House Escape: Survival Edition");
        stage.setMinWidth(1200);
        stage.setMinHeight(750);
        stage.show();

        // BUTTON ACTIONS
        north.setOnAction(e -> move("north"));
        south.setOnAction(e -> move("south"));
        east.setOnAction(e  -> move("east"));
        west.setOnAction(e  -> move("west"));
        up.setOnAction(e    -> move("up"));
        down.setOnAction(e  -> move("down"));

        look.setOnAction(e -> {
            output.setText(game.getPlayer().getCurrentRoom().getLongDescription());
            updateRoomImage();
            updateCodeSectionVisibility();
        });

        take.setOnAction(e -> {
            String item = itemField.getText().trim();
            output.setText(game.takeItemGUI(item));
            itemField.clear();
            updateRoomImage();
            updateCodeSectionVisibility();
        });

        drop.setOnAction(e -> {
            String item = itemField.getText().trim();
            output.setText(game.dropItemGUI(item));
            itemField.clear();
            updateRoomImage();
            updateCodeSectionVisibility();
        });

        inventory.setOnAction(e -> output.setText(game.getInventoryGUI()));

        interact.setOnAction(e -> {
            String target = interactField.getText().trim();
            output.setText(game.interactGUI(target));
            interactField.clear();
            updateRoomImage();
            updateCodeSectionVisibility();
        });

        enterCode.setOnAction(e -> {
            String code = codeField.getText().trim();
            output.setText(game.enterCodeGUI(code));
            codeField.clear();
            updateRoomImage();
            updateCodeSectionVisibility();
        });

        save.setOnAction(e -> {
            boolean success = game.saveGame();
            output.setText(success ? "Game saved successfully!" : "Failed to save game.");
        });

        load.setOnAction(e -> {
            boolean success = game.loadGame();
            if (success) {
                output.setText(game.getPlayer().getCurrentRoom().getLongDescription());
                updateRoomImage();
                updateCodeSectionVisibility();
            } else {
                output.setText("Failed to load game.");
            }
        });

        help.setOnAction(e -> output.setText(buildHelpText()));

        quit.setOnAction(e -> stage.close());

        // ENTER shortcuts
        itemField.setOnAction(e -> take.fire());
        interactField.setOnAction(e -> interact.fire());
        codeField.setOnAction(e -> enterCode.fire());

        updateCodeSectionVisibility();
        updateRoomImage();
    }

    // ===== Helper Methods =====

    private Button createDarkButton(String text) {
        Button b = new Button(text);
        b.setStyle(
                "-fx-background-color: #2a2a2a;" +
                        "-fx-text-fill: #f0f0f0;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 16 10 16;");
        return b;
    }

    private Label createSectionLabel(String text) {
        Label l = new Label(text);
        l.setFont(new Font("Arial", 16));
        l.setStyle("-fx-text-fill: #f0f0f0; -fx-font-weight: bold;");
        return l;
    }

    private void move(String direction) {
        output.setText(game.goDirection(direction));
        updateRoomImage();
        updateCodeSectionVisibility();
    }

    private void loadRoomImage(String roomName) {
        try {
            String path = "/resources/images/" + roomName + ".png";
            Image img = new Image(getClass().getResourceAsStream(path));
            roomImageView.setImage(img);
        } catch (Exception e) {
            System.out.println("Missing image: " + roomName);
        }
    }

    private void loadMinimapImage() {
        try {
            Image img = new Image(getClass().getResourceAsStream("/resources/images/minimap.jpg"));
            minimapView.setImage(img);
        } catch (Exception e) {
            System.out.println("Missing minimap");
        }
    }

    private void updateRoomImage() {
        String desc = game.getPlayer().getCurrentRoom().getDescription().toLowerCase();
        String name = getRoomImageName(desc);
        loadRoomImage(name);
    }

    private void updateCodeSectionVisibility() {
        Room room = game.getPlayer().getCurrentRoom();
        CodeBox box = room.findCodeBox("box");
        boolean visible = (box != null);
        codeSection.setVisible(visible);
        codeSection.setManaged(visible);
    }

    private String getRoomImageName(String desc) {
        if (desc.contains("basement")) return "basement";
        if (desc.contains("hallway")) return "hallway";
        if (desc.contains("garage")) return "garage";
        if (desc.contains("bedroom")) return "bedroom";
        if (desc.contains("bathroom")) return "bathroom";
        if (desc.contains("office")) return "office";
        if (desc.contains("attic")) return "attic";
        if (desc.contains("stairs")) return "stairs";
        if (desc.contains("exit")) return "exit";
        return "default";
    }

    private String buildHelpText() {
        return "=== HELP ===\n\n"
                + "Goal: Escape the cursed house.\n\n"
                + "Movement: Use the direction buttons.\n"
                + "Items: Use Take/Drop.\n"
                + "Interact: Talk/use NPCs or objects.\n"
                + "Codes: Enter in Code Box rooms.\n"
                + "Save/Load: Manage progress.";
    }

    public static void main(String[] args) {
        launch(args);
    }
}
