package Lessons;

import java.util.Scanner;

public class PrimeChacker {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);
        System.out.print("Enter number to check is it prime: ");

        int number = input.nextInt();

        if (isPrime(number)) {
            System.out.println(number + "is a prime number ");

        } else
        {
            System.out.println(number + "is not a prime number ");
        }
        input.close();
    }

        public static boolean isPrime(int num)
        {
            if(num<=1)
                return false;
            for (int i=2; i<=num; i++)
            {
                if(num%i==0)
                    return false;
            }
            return true;
        }
    }
