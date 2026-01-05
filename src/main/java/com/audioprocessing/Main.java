package com.audioprocessing;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        TabPane tabPane = new TabPane();

        FXMLLoader singleLoader = new FXMLLoader(getClass().getResource("/fxml/MainView.fxml"));
        Tab singleTab = new Tab("Single File", singleLoader.load());
        singleTab.setClosable(false);

        FXMLLoader batchLoader = new FXMLLoader(getClass().getResource("/fxml/BatchView.fxml"));
        Tab batchTab = new Tab("Batch Processing", batchLoader.load());
        batchTab.setClosable(false);

        FXMLLoader profileLoader = new FXMLLoader(getClass().getResource("/fxml/ProfileView.fxml"));
        Tab profileTab = new Tab("Profile Management", profileLoader.load());
        profileTab.setClosable(false);

        FXMLLoader segmentLoader = new FXMLLoader(getClass().getResource("/fxml/SegmentView.fxml"));
        Tab segmentTab = new Tab("Segment processing", segmentLoader.load());
        segmentTab.setClosable(false);

        tabPane.getTabs().addAll(singleTab, batchTab, profileTab, segmentTab);

        Scene scene = new Scene(tabPane, 1100, 700);
        primaryStage.setTitle("Audio Preprocessing Toolkit");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
