package Lessons;

public class LargestNumber {
    public static void main(String[] args) {

        int[] arr = {15,22,8,39,5};

        int largest = arr[0];
        int smallest = arr[0];

        for (int i = 1; i<arr.length; i++)
        {
            if(arr[i]>largest)
            {
                largest = arr[i];
            }
        }
        System.out.println("The largest number is: " + largest);

        for (int i = 1; i<arr.length; i++)
        {
            if(arr[i]<smallest)
            {
                smallest = arr[i];
            }
        }
        System.out.println("The smallest number is: " + smallest);
    }
}
