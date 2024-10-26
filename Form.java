import java.util.Scanner;

class Form {

    // TODO[0]: Add fields
    private String color;

    // TODO[1]: Add constructors
    public Form() {
        this.color = "white";
    }

    public Form(String color) {
        this.color = color;
    }

    // TODO[2]: Add the function getArea
    float getArea() {
        return 0;
    }

    // TODO[3]: Override toString
    public String toString() {
        return "This form has the color " + color;
    }

    public void print() {

    }

    // you can edit this function, but not change its signature
    public final void printPerimeter() {
        System.out.println("Perimeter is : " + getPerimeter());
    }

    protected float getPerimeter() {
        return 0;
    }
}

class Triangle extends Form {
    // TODO[0]: Add fields
    float height;
    float base;

    // TODO[1]: Add constructors
    public Triangle() {
        this.height = 0;
        this.base = 0;
    }

    public Triangle(String color, float height, float base) {
        super(color);
        this.height = height;
        this.base = base;
    }

    // TODO[2]: Override toString
    @Override
    public String toString() {
        return "Triangle: " + super.toString();
    }

    // TODO[3]: Override getArea
    @Override
    float getArea() {
        return height * base / 2;
    }

    public void printTriangleDimensions() {
        System.out.println("Height: " + height + " Base: " + base);
    }

    public void print() {
        System.out.println("Height: " + height + " Base: " + base);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        Triangle triangle;
        if (!(obj instanceof Triangle)) {
            return false;
        }
        if (obj instanceof Triangle) {
            triangle = (Triangle) obj;
            if (triangle.base == this.base && triangle.height == this.height && triangle.toString().equals(this.toString())) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected float getPerimeter() {
        //Am stat o ora jumate sa imi dau seama ca era isoscel :/
        //Am incercat tot felul de formule, daca nu stii ce tip de triunghi e, nu iti ajung datele 
        //pentru o formula universala
        float latura = (float) Math.sqrt(base * base / 4 + height * height);
        return 2 * latura + base;
    }
}

class Square extends Form {

    // TODO[0]: Add fields
    float side;

    // TODO[1]: Add constructors
    public Square() {
        this.side = 0;
    }

    public Square(String color, float side) {
        super(color);
        this.side = side;
    }

    // TODO[2]: Override toString
    @Override
    public String toString() {
        return "Square: " + super.toString();
    }

    // TODO[3]: Override getArea
    @Override
    float getArea() {
        return side * side;
    }

    public void printSquareDimensions() {
        System.out.println("Side: " + side);
    }

    public void print() {
        System.out.println("Side: " + side);
    }

    @Override
    protected float getPerimeter() {
        return 4 * side;
    }
}

class Circle extends Form {
    // TODO[0]: Add fields
    float radius;

    // TODO[1]: Add constructors
    public Circle() {
        this.radius = 0;
    }

    public Circle(String color, float radius) {
        super(color);
        this.radius = radius;
    }

    // TODO[2]: Override toString
    @Override
    public String toString() {
        return "Circle: " + super.toString();
    }

    // TODO[3]: Override getArea
    @Override
    float getArea() {
        return radius * radius * (float) Math.PI;
    }

    public void printCircleDimensions() {
        System.out.println("Radius: " + radius);
    }

    public void print() {
        System.out.println("Radius: " + radius);
    }

    @Override
    protected float getPerimeter() {
        return  2 * (float) Math.PI * radius;
    }
}

