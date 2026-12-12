package inventorysalestracker.util;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

public class ImageHelper {

    // Photos are copied into this folder (created next to inventory.db)
    private static final String IMAGE_FOLDER = "product_images";

    // True if Java can actually read the file as a picture
    public static boolean isReadableImage(File file) {
        try {
            return ImageIO.read(file) != null;
        } catch (IOException e) {
            return false;
        }
    }

    // Copies the chosen picture into product_images and returns its NEW file name
    public static String copyToImageFolder(File source) throws IOException {
        File folder = new File(IMAGE_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();   // create the folder the first time
        }

        // Remove odd characters, and add the time so two files never share a name
        String safeName = source.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        String newName = System.currentTimeMillis() + "_" + safeName;

        Files.copy(source.toPath(), new File(folder, newName).toPath());
        return newName;
    }

    // Loads a stored photo, shrunk to fit inside width x height.
    // Returns null if there is no photo or the file is missing or unreadable.
    public static ImageIcon loadScaledIcon(String imageName, int width, int height) {
        if (imageName == null || imageName.isEmpty()) {
            return null;
        }
        try {
            File file = new File(IMAGE_FOLDER, imageName);
            if (!file.exists()) {
                return null;
            }
            BufferedImage original = ImageIO.read(file);
            if (original == null) {
                return null;
            }

            // Keep the picture's proportions (no stretching)
            double scale = Math.min((double) width / original.getWidth(),
                                    (double) height / original.getHeight());
            int newWidth = Math.max(1, (int) (original.getWidth() * scale));
            int newHeight = Math.max(1, (int) (original.getHeight() * scale));

            Image scaled = original.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (IOException e) {
            return null;   // a bad photo should never crash the app
        }
    }
}