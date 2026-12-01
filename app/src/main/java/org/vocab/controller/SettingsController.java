package org.vocab.controller;

import java.util.Objects;
import com.jjfx.context.Context;
import org.vocab.vocab.PairAndAnswers;
import javafx.scene.layout.VBox;
import javafx.fxml.Initializable;
import com.jjfx.utils.MessageWindow;
import java.util.ResourceBundle;
import java.net.URL;
import javafx.scene.control.*;
import org.vocab.util.Utils;
import javafx.geometry.Dimension2D;
import org.vocab.vocab.Vocabulary;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import com.jjfx.receiver.MessageReceiver;
import javafx.fxml.FXML;
import com.jjfx.message.Message;
import com.je.core.JeLib;
import com.je.core.util.Bundle;
import javafx.scene.Scene;
import org.vocab.App;
import com.je.io.configuration.Configuration;

@SuppressWarnings("unused")
public class SettingsController extends VBox implements Initializable {
    private Vocabulary vocabulary = null;
    private final Context context;

    @FXML private CheckBox darkThemeCheckbox, reverseOrderCheckbox, autosaveCheckbox;
    @FXML private Slider answersCountSlider;
    @FXML public VBox bottomPart;
    @FXML public Label answersCountLabel;

    public SettingsController(Context context) {
        this.context = context;
        context.registerReceiver(new VocabularyInitializer());
    }

    // TODO: 38d1f52d-d906-4969-8f95-b445f3b56897 This class exists in two places.
    // Make it a seperate, static class in it's own package-private file.
    private final class VocabularyInitializer implements MessageReceiver {
        @Override
        public void onReceive(Message message) {
            if(message.getAction().equals("initialize_vocabulary_inst")) {
                vocabulary = message.getBundle().getObject("vocabulary_inst", Vocabulary.class);
                if(vocabulary != null) {
                    JeLib.console().log("Vocabulary Initialier [SettingsController] just initialized 'vocabulary' field.");
                    onVocabularyLoaded();
                } else {
                    JeLib.console().error("Vocabulary Initializer [SettingsController] received null. Field 'vocabulary' isn't initialized.");
                }
            }
        }

        private void onVocabularyLoaded() {
            reverseOrderCheckbox.setSelected(vocabulary.isReverse());
        }
    }

    //Lets the user manually choose between light and dark theme
    //Gets called when the checkbox changes
    @FXML
    public void toggleDarkTheme(){
        Scene scene = darkThemeCheckbox.getScene();
        final boolean darkTheme = darkThemeCheckbox.isSelected();

        Bundle bundle = Bundle.builder().put(App.DARK_THEME, darkTheme).build();
        Configuration.storeBundle(App.SETTING_THEME_PATH, bundle);

        //loadSavedStates();

        JeLib.console().log("Changing style in LoadController: darkTheme = " + darkTheme);

        scene.getRoot().getStylesheets().clear();
        if(darkTheme) {
            String style = Objects.requireNonNull(getClass().getResource("/css/dark_theme_style.css")).toExternalForm();
            scene.getRoot().getStylesheets().add(style);
        } else {
            scene.getRoot().setStyle("");
        }
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/css/style.css")).toExternalForm());

        scene.getRoot().applyCss();
        scene.getRoot().layout();
    }

    @Override
    public void initialize(URL url, ResourceBundle resb) {
        answersCountSlider.valueProperty().addListener((_, _, newValue) -> {
            answersCountLabel.setText(String.valueOf(newValue.intValue()));
            PairAndAnswers.sAnswersCountManager.setAnswersCount((int)answersCountSlider.getValue());
        });
        answersCountSlider.setValue(PairAndAnswers.sAnswersCountManager.getAnswersCount());
        autosaveCheckbox.setSelected(Configuration.loadBundle(App.SETTING_AUTOSAVE).getBoolean(App.AUTOSAVE, false));
        bottomPart.getChildren().add(new DevelopersBox(context));
    }

    @FXML
    private void showReverseOrderHint() {
        MessageWindow messageWindow = new MessageWindow(
                "Vocabulary Quiz - Hint",
                context.getRootStage(),
                "Reverse Order",
                "Shows loaded pairs in reverse order.\nYou can change this later."
        );
        messageWindow.addActionOk();
        Utils.showThemed(messageWindow);
    }

    @FXML
    public void back() {
        context.broadcastMessage(
            Message.newBuilder()
                .setAction("main")
                .build()
        );
    }

    @FXML
    public void showAnswersCountSliderHint() {
        MessageWindow messageWindow = new MessageWindow(
                "Vocabulary Quiz - Hint",
                context.getRootStage(),
                "Answers count",
                "Controls how many 'possibly correct answers'\nwill be show under the question."
        );
        messageWindow.addActionOk();
        Utils.showThemed(messageWindow);
    }

    @FXML
    public void toggleAutosave() {
        boolean autosaveOn = autosaveCheckbox.isSelected();
        Bundle bundle = Bundle.builder().put(App.AUTOSAVE, autosaveOn).build();
        Configuration.storeBundle(App.SETTING_AUTOSAVE, bundle);
    }

    @FXML
    private void reverseOrder() {
        vocabulary.setReverse(reverseOrderCheckbox.isSelected());
    }

    @FXML
    public void handleKeyPress(KeyEvent ke) {
        // noinspection all : other key events will be added
        switch(ke.getCode()) {
            case KeyCode.L:
                Message message = Message.newBuilder()
                        .setAction("switch_logs")
                        .build();
                context.broadcastMessage(message);
                break;
        }
    }
}
