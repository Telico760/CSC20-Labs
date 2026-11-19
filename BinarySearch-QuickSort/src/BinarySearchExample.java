
/*
 * Brian Bracamontes
 * CSC 20 - Binary Search and Quick Sort
 *
 * Program 1: Binary Search
 *
 * This program searches for a target integer
 * in an already sorted array.
 *
 * Binary Search repeatedly checks the middle
 * element and eliminates half of the remaining
 * search range until the target is found or
 * no elements remain.
 *
 * Time Complexity:
 * Best Case:  O(1)
 * Worst Case: O(log n)
 */

public class BinarySearchExample {

    /*
     * BINARY SEARCH METHOD
     *
     * Parameters:
     * arr    - The sorted integer array.
     * target - The integer being searched for.
     *
     * Returns:
     * The target's array index if found.
     * -1 if the target is not found.
     */
    public static int binarySearch(int[] arr, int target) {

        // STEP 1: Define the search boundaries.

        // The leftmost valid index starts at 0.
        int left = 0;

        // The rightmost valid index is length - 1.
        int right = arr.length - 1;

        // STEP 2: Continue while a valid search range exists.
        while (left <= right) {

            // STEP 3: Calculate the middle index.
            // This formula avoids potential integer overflow.
            int mid = left + (right - left) / 2;

            // Display which position is being examined.
            System.out.println("Checking index: " + mid);

            // Display the value stored at the middle index.
            System.out.println("Middle value: " + arr[mid]);

            // STEP 4: Check whether the target was found.
            if (arr[mid] == target) {

                // Return the matching index immediately.
                return mid;
            }

            // STEP 5: Search the left half when the target
            // is smaller than the middle element.
            else if (target < arr[mid]) {

                // Discard the middle and all larger elements.
                right = mid - 1;
            }

            // STEP 6: Search the right half when the target
            // is larger than the middle element.
            else {

                // Discard the middle and all smaller elements.
                left = mid + 1;
            }
        }

        // STEP 7: No matching element was found.
        return -1;
    }

    /*
     * MAIN METHOD
     *
     * Creates sample data, performs a binary search,
     * and displays the result in the Console.
     */
    public static void main(String[] args) {

        // STEP 1: Create a sorted integer array.
        // Binary Search requires sorted data.
        int[] numbers = {5, 10, 15, 20, 25, 30, 35, 40, 45};

        // STEP 2: Select the number to search for.
        int target = 30;

        // STEP 3: Run Binary Search on the array.
        int result = binarySearch(numbers, target);

        // STEP 4: Display whether the target was found.
        if (result != -1) {

            // A nonnegative result represents a valid index.
            System.out.println("Element found at index: " + result);

        } else {

            // -1 indicates the target does not exist.
            System.out.println("Element not found!");
        }
    }
}
