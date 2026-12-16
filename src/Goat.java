public class Goat {

    String name;
    String imagePath;
    String perk;       // short description shown when the goat is unlocked
    int speed;         
    int eatSpeed;      
    int bite;          // extra reach around the goat, in pixels
    double hatX;       // where the hat sits on the head, as a fraction of the picture
    double hatY;       //   (0 = left/top edge, 1 = right/bottom edge)
    double hatHalf;    // half the hat's width, as a fraction of the picture width

    public Goat(String name, String imagePath, String perk, int speed, int eatSpeed, int bite,
                double hatX, double hatY, double hatHalf) {
        this.name = name;
        this.imagePath = imagePath;
        this.perk = perk;
        this.speed = speed;
        this.eatSpeed = eatSpeed;
        this.bite = bite;
        this.hatX = hatX;
        this.hatY = hatY;
        this.hatHalf = hatHalf;
    }
}