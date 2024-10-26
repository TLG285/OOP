package lab2.task3;

public class Point {
    float x,y;
    public Point(float x, float y) {
        this.x = x;
        this.y = y;
    }
    public void changeCoords(float x, float y){
        this.x = x;
        this.y = y;
    }
    public void show_Coords(){
        System.out.println("("+x+", "+y+ ")");
    }
}
