package lab2.task3;

import java.lang.reflect.Array;
import java.util.ArrayList;

public class Polygon {
    private int n;
    private Point[] points;

    //constructor pentru poligon
    public Polygon(int n) {
        this.n = n;
        this.points = new Point[n];
    }

    public Polygon(float[] coordinates) {
        this(coordinates.length / 2);
        for (int i = 0; i < coordinates.length / 2; i++) {
            float x = coordinates[2 * i];
            float y = coordinates[2 * i + 1];
            points[i] = new Point(x, y);
        }
    }
    public void print_polygon() {
        for (int i = 0; i < n; i++) {
            System.out.println("Punctul " +i+ " este:("+points[i].x + ", " + points[i].y+")");
        }
    }
}
