package Lessons;
import java.util.Arrays;

public class SortArr {
    public  static void main(String[] args) {

        int[] arr = {5, 2, 8, 1, 3,34, 21, 13, 55, 89, 144};

        Arrays.sort(arr);

        System.out.println(Arrays.toString(arr));


        // Print sorted array
        for (int num : arr) {
            System.out.print(num + " ");
        }
    }
}
