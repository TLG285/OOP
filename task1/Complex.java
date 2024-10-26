package lab2.task1;

//CTRL + ALT + L - formateaza codul automat
public class Complex {
    private int real;
    private int imaginary;

    //constructorii iau mereu numele clasei
    //constructor cu parametrii
    public Complex(int real, int imaginary) {
        this.real = real;
        this.imaginary = imaginary;
    }

    //constructor fara parametrii care initializeaza cu 0
    public Complex() {
        this.real = 0;
        this.imaginary = 0;
    }

    //copy constructor
    public Complex(Complex c) {
        this.real = c.real;
        this.imaginary = c.imaginary;
    }

    //getter pentru partea reala
    public int getReal() {
        return real;
    }

    //getter pentru partea imaginara
    public int getImaginary() {
        return imaginary;
    }

    //metoda care adauga la numarul curent valoarea numarului complex c
    public void addwithComplex(Complex c) {
        this.real += c.real;
        this.imaginary += c.imaginary;
    }

    //metoda care afiseaza valoarea curenta a numarului imaginar
    public void showNumber() {
        System.out.println(real + " + " + "i *" + imaginary);
    }
}