public class Weed {

    int x, y;
    int width, height;
    int eatTime;       
    int riskValue;     
    int points;        
    boolean tall;
    int eaten = 0;     

    public Weed(int x, int y, boolean tall) {
        this.x = x;
        this.y = y;
        this.tall = tall;
        if (tall) {
            width = 70;  height = 100;
            eatTime = 90;  riskValue = 3;  points = 3;
        } else {
            width = 50;  height = 71;
            eatTime = 30;  riskValue = 1;  points = 1;
        }
    }
}