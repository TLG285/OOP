import java.util.Arrays;
import java.util.Scanner;

class Complex {
    // TODO [0]: add fields
    private int real;
    private int imaginary;

    // TODO [1]: add constructors
    public Complex(Complex c) {
        this.real = c.real;
        this.imaginary = c.imaginary;
    }

    public Complex(int real, int imaginary) {
        this.real = real;
        this.imaginary = imaginary;
    }

    public Complex() {
        real = 0;
        imaginary = 0;
    }

    // TODO [2]: add getters and setters
    public int getImaginary() {
        return imaginary;
    }

    public int getReal() {
        return real;
    }

    public void setImaginary(int imaginary) {
        this.imaginary = imaginary;
    }

    public void setReal(int real) {
        this.real = real;
    }

    // TODO [3]: add "addWithComplex()"
    public void addWithComplex(Complex c) {
        this.imaginary += c.imaginary;
        this.real += c.real;
    }

    // TODO [4]: add "showNumber()"
    public void showNumber() {
        if (imaginary > 0) {
            System.out.println(real + " + i * " + imaginary);
        } else if (imaginary < 0) {
            System.out.println(real + " - i * " + Math.abs(imaginary));
        } else {
            System.out.println(real);
        }
    }
}

class Student {
    private int id;
    private String name, surname;

    public Student(int id, String name, String surname) {
        this.id = id;
        this.name = name;
        this.surname = surname;
    }

    // copy constructor - se copiaza un obiect
    public Student(Student st) {
        this.id = st.id;
        this.name = st.name;
        this.surname = st.surname;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void show() {
        System.out.printf("Name: %s\nSurname: %s\nStudent ID: %d\n%n", name, surname, id);
    }
}

class Point {


    // TODO [0]: add fields
    float x, y;
    // TODO [1]: add constructor

    public Point(float x, float y) {
        this.x = x;
        this.y = y;
    }
    // TODO [2]: add getters and setters

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    // TODO [3]: override "toString()"

    // TODO [4]: add "changeCoords()""
    public void changeCoords(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void show_Coords() {
        System.out.println("(" + x + ", " + y + ")");
    }
}

class Polygon {


    // TODO [0]: add fields
    private int n;
    private Point[] points;

    // TODO [1]: add constructors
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

    // TODO [2]: override "toString()"
    public String toString() {
        System.out.print("[");
        for (int i = 0; i < n - 1; i++) {
            System.out.print("(" + points[i].x + ", " + points[i].y + "), ");
        }
        System.out.print("(" + points[n - 1].x + ", " + points[n - 1].y + ")");
        return "]";
    }
}

class ContBancar {
    // TODO [0]: add fields (Hint: static and non-static)
    private String nume;
    private double sold;
    private static double dobanda = 0;

    // TODO [1]: add constructor

    public ContBancar(String nume, float sold) {
        this.nume = nume;
        this.sold = sold;
    }

    // TODO [2]: override "toString()"
    public String toString() {
        return "Titular " + nume + " are in cont " + (int) sold + " RON si o dobanda de " + calculateDobanda() + ".";
    }

    // TODO [3]: add "depositSold()"
    public void depositSold(double suma) {
        if (suma > 0) {
            sold += suma;
        } else {
            System.out.println("Suma de depus trebuie să fie pozitivă.");
        }
    }

    // TODO [4]: add "extractSold()"
    public void extractSold(double suma) {
        if (suma > 0) {
            if (suma <= sold) {
                sold -= suma;
            } else {
                System.out.println("Fonduri insuficiente.");
            }
        } else {
            System.out.println("Suma de extras trebuie să fie pozitivă.");
        }
    }

    // TODO [5]: add "setDobandaAnuala()"
    public static void setDobandaAnuala(double nouaDobanda) {
        if (nouaDobanda >= 0) {
            dobanda = nouaDobanda;
        } else {
            System.out.println("Dobânda nu poate fi negativă.");
        }
    }

    // TODO [6]: add "calculateDobanda()"
    public double calculateDobanda() {
        return sold * dobanda / 100;
    }
}
