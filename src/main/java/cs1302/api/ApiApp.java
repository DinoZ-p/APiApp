package cs1302.api;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import static javafx.stage.Modality.APPLICATION_MODAL;

/**
 * REPLACE WITH NON-SHOUTING DESCRIPTION OF YOUR APP.
 */
public class ApiApp extends Application {
    Stage stage;
    Scene scene;
    VBox root;
    HBox resultBox;
    TextField nameField;
    TextField minNetWorthField;
    TextField maxNetWorthField;
    Label statusLabel;

    int queryCount = 0;
    Timeline restTimeline;
    Button searchButton;


    /**
     * Constructs an {@code ApiApp} object. This default (i.e., no argument)
     * constructor is executed in Step 2 of the JavaFX Application Life-Cycle.
     */
    public ApiApp() {
        root = new VBox();
        resultBox = new HBox();
        statusLabel = new Label();
    } // ApiApp

    /**
     * {@inheritDoc}
     */
    @Override
    public void start(Stage stage) {


        this.stage = stage;
        root.setAlignment(Pos.CENTER);

        // demonstrate how to load local asset using "file:resources/"
        Image bannerImage = new Image("file:resources/readme-banner.png");
        ImageView banner = new ImageView(bannerImage);
        banner.setPreserveRatio(true);
        banner.setFitWidth(500);
        Label title = new Label("Here you can find the celebrities you want to know");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        // Top Box
        HBox topBox = new HBox();
        topBox.setAlignment(Pos.CENTER);
        topBox.setSpacing(10);
        Label nameLabel = new Label("Name:");
        nameField = new TextField();
        nameField.setPromptText("Enter a name");
        nameField.setPrefWidth(100);

        Label minNetWorthLabel = new Label("MinWorth:");
        minNetWorthField = new TextField();
        minNetWorthField.setPrefWidth(60);
        minNetWorthField.setText("0");

        Label maxNetWorthLabel = new Label("MaxWorth:");
        maxNetWorthField = new TextField();
        maxNetWorthField.setPrefWidth(60);
        maxNetWorthField.setText("22000000000");

        setStatus("Ready to search");

        searchButton = new Button("Search");

        searchButton.setOnAction(event -> {
            String name = nameField.getText();
            String minNetWorth = minNetWorthField.getText();
            String maxNetWorth = maxNetWorthField.getText();

            try {
                if (maxNetWorth.matches("[0-9]+") && minNetWorth.matches("[0-9]+")) {
                    if (Long.parseLong(maxNetWorth) < Long.parseLong(minNetWorth)) {
                        throw new Exception("Please enter valid number");
                    }
                }
                setStatus("Searching...");
                searchButton.setDisable(true);

                if (queryCount >= 3) {
                    searchButton.setDisable(true);
                    setStatus("You have reached the query limit, please wait for 1 minute");
                }else {
                    setStatus("Search complete");
                    searchButton.setDisable(false);
                    initResult();
                    CelebrityApi
                            .search(name, minNetWorth, maxNetWorth)
                            .ifPresent(response -> {
                                addResult(response);
                            });
                    queryCount++;
                }


            } catch (Exception e) {
                setAlert(e.getMessage());
            }



        });

        // init rest timeline
        restTimeline = new Timeline(new KeyFrame(Duration.minutes(1), event -> {
            // reset query count
            queryCount = 0;
            System.out.println("reset query count");
            searchButton.setDisable(false);
            setStatus("Ready to search");

        }));
        restTimeline.play();

        resultBox.setAlignment(Pos.CENTER);
        resultBox.setSpacing(10);
        resultBox.setPrefWidth(600);
        resultBox.setPrefHeight(500);


        topBox.getChildren().addAll(nameLabel, nameField, minNetWorthLabel, minNetWorthField, maxNetWorthLabel, maxNetWorthField, searchButton);


        // setup scene
        root.getChildren().addAll(banner, title, topBox, resultBox, statusLabel);
        scene = new Scene(root);

        // setup stage
        stage.setTitle("Search for celebrities and keyword suggests");
        stage.setScene(scene);
        stage.setOnCloseRequest(event -> Platform.exit());
        stage.setMaxHeight(800);
        stage.setMaxWidth(550);
        stage.setMinHeight(800);
        stage.setMinWidth(550);
        stage.show();

    } // start

    private void setAlert(String msg) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Error");
            alert.setHeaderText("Error");
            alert.setContentText(msg + "\n\n");
            alert.showAndWait();
        });

    }

    private void setStatus(String msg) {
        Platform.runLater(() -> {
            statusLabel.setText(msg);
        });
    }

    private void initResult() {
        Platform.runLater(()->{
            resultBox.getChildren().clear();
        });
    }

    private void addResult(Celebrity[] celebrities) {
        Platform.runLater(()->{

            VBox result = new VBox();
            result.setAlignment(Pos.CENTER);

            for (Celebrity celebrity : celebrities) {
                Label name = new Label("Name: " + celebrity.getName());
                Button moreInfo = new Button("get suggests keyword");
                moreInfo.setOnAction(event -> {
                    displayKeywords(celebrity.getName());
                });
                Label netWorth = new Label("net worth: " + celebrity.getNetWorth());
                Label gender = new Label("gender: " + celebrity.getGender());
                Label nationality = new Label("nationality: " + celebrity.getNationality());
                Label height = new Label("height: " + celebrity.getHeight());
                Label birthday = new Label("birthday: " + celebrity.getBirthday());
                Label line = new Label("--------------------------------------------------");

                result.getChildren().addAll(name,netWorth,gender,nationality,height,birthday,moreInfo,line);

            }
            ScrollPane scrollPane = new ScrollPane();
            scrollPane.setPrefWidth(600);
            scrollPane.setPrefHeight(500);
            scrollPane.setContent(result);
            resultBox.getChildren().add(scrollPane);
        });
    }

    private void displayKeywords(String name) {
        Platform.runLater(()->{
            Stage popUpStage = new Stage();
            popUpStage.initModality(APPLICATION_MODAL);
            popUpStage.setTitle("Keyword Suggests");
            StackPane layout = new StackPane();

            VBox result = new VBox();
            result.setAlignment(Pos.CENTER);

            Label search = new Label();
            search.setText("Search: " + name);
            search.setStyle("-fx-font-size: 20px; -fx-text-fill: #ff0000;");
            result.getChildren().add(search);

            KeywordApi.search(name)
                    .ifPresent(response -> {
                        KeywordApi.Result2[] results = response.AS.Results;
                        for (KeywordApi.Suggests result1 : results[0].Suggests) {
                            Label label = new Label();
                            label.setText(result1.Txt);
                            result.getChildren().add(label);
                        }
                    });

            layout.getChildren().add(result);
            popUpStage.setScene(new Scene(layout, 300, 250));

            popUpStage.show();
        });
    }

} // ApiApp
