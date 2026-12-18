package com.racinggame.racinggame;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

final class MenuArtwork extends Pane {
    private final Image image;
    private final ImageView backdrop;

    MenuArtwork(Image image) {
        this.image = image;
        backdrop = new ImageView(image);
        backdrop.setManaged(false);
        getChildren().add(backdrop);
    }

    @Override
    protected void layoutChildren() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        double scale = Math.max(getWidth() / image.getWidth(), getHeight() / image.getHeight());
        double cropWidth = getWidth() / scale;
        double cropHeight = getHeight() / scale;
        backdrop.setViewport(new Rectangle2D((image.getWidth() - cropWidth) * .60,
                (image.getHeight() - cropHeight) * .52, cropWidth, cropHeight));
        backdrop.setFitWidth(getWidth());
        backdrop.setFitHeight(getHeight());
    }
}
