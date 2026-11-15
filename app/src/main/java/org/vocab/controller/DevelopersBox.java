package org.vocab.controller;

import com.je.core.JeLib;
import com.jjfx.context.Context;
import com.jjfx.message.Message;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class DevelopersBox extends VBox {
    private final Context context;

    public DevelopersBox(Context context) {
        this.context = context;

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/layout/developers_box.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            JeLib.console().exception(e);
        }
    }

    @FXML
    public void openContributorLink(ActionEvent actionEvent) {
        Hyperlink hyperlink = (Hyperlink)actionEvent.getSource();
        String username = hyperlink.getId();
        Message openLink = Message.newBuilder()
                .setAction("open_link")
                .putExtra("link", "https://github.com/"+username)
                .build();
        context.broadcastMessage(openLink);
        hyperlink.setVisited(false);
    }
}
