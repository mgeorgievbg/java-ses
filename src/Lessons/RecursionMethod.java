package Lessons;

import java.util.Scanner;

public class RecursionMethod {
    // Method for addiction
    public static double add(double a, double b)
    {
        return a + b;
    }
    // Method for substraction

    public static double subtract(double a, double b)
    {
        return a - b;
    }
    // Method for multiplication
    public static double multiply(double a, double b)
    {
        return a * b;
    }

    // Method for division
    public static double division(double a, double b)
    {
        if (b == 0)
        {
            System.out.println("Error: Cannot divide by zero! ");
            return Double.NaN;
        }
        return a / b;
    }


    static void main() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter a first number: ");
        int num1 = sc.nextInt();
        System.out.print("Enter a second number: ");
        int num2 = sc.nextInt();
        double result;


        System.out.print("Choose options(+ - * /): ");
        int option = sc.nextInt();

        switch (option) {
            case 1:
                result = add(num1, num2);
                System.out.println("Addition: "+result);
                break;
            case 2:
                result = subtract(num1, num2);
                System.out.println("Subtraction: "+result);
                break;
            case 3:
                result = multiply(num1, num2);
                System.out.println("Multiplication: "+result);
                break;
            case 4:
                result = division(num1, num2);
                System.out.println("Division: "+result);
                break;
            default:
                System.out.println("Wrong option");
                sc.close();
                return;
        }

    }

}
