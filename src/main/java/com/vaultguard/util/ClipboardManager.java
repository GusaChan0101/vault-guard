package com.vaultguard.util;

import javafx.animation.PauseTransition;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.util.Duration;

public class ClipboardManager {

    public static void copyWithAutoClear(String text, int clearAfterSeconds) {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(text);
        clipboard.setContent(content);

        PauseTransition pause = new PauseTransition(Duration.seconds(clearAfterSeconds));
        pause.setOnFinished(e -> {
            if (text.equals(clipboard.getString())) clipboard.clear();
        });
        pause.play();
    }
}
