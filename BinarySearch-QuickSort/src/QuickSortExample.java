
/*
 * Brian Bracamontes
 * CSC 20 - Binary Search and Quick Sort
 *
 * Program 2: Quick Sort
 *
 * This program sorts an array using the
 * Quick Sort divide-and-conquer algorithm.
 *
 * The last element of each subarray is
 * selected as the pivot.
 *
 * The partition method places the pivot
 * into its correct position and separates
 * smaller and larger values.
 *
 * Recursive calls then sort the two sides.
 *
 * Time Complexity:
 * Best/Average Case: O(n log n)
 * Worst Case:        O(n^2)
 */

public class QuickSortExample {

    /*
     * QUICK SORT METHOD
     *
     * Parameters:
     * arr  - The integer array being sorted.
     * low  - First index of the current subarray.
     * high - Last index of the current subarray.
     *
     * Sorts the array in place using recursion.
     */
    public static void quickSort(int[] arr, int low, int high) {

        // Continue only if the current subarray
        // contains two or more elements.
        if (low < high) {

            // STEP 1: Partition the current subarray.
            // The pivot is placed in its final sorted position.
            int pivotIndex = partition(arr, low, high);

            // STEP 2: Recursively sort the left subarray.
            // Everything left of pivotIndex is <= the pivot.
            quickSort(arr, low, pivotIndex - 1);

            // STEP 3: Recursively sort the right subarray.
            // Everything right of pivotIndex is > the pivot.
            quickSort(arr, pivotIndex + 1, high);
        }

        // If low >= high, the subarray has zero or one
        // element and does not require further sorting.
    }

    /*
     * PARTITION METHOD
     *
     * Uses the Lomuto partition scheme.
     *
     * Selects the last element as the pivot.
     * Moves smaller or equal values to its left.
     * Moves the pivot into its final position.
     *
     * Returns the final pivot index.
     */
    public static int partition(int[] arr, int low, int high) {

        // STEP 1: Choose the last element as the pivot.
        int pivot = arr[high];

        // Display the pivot selected for this partition.
        System.out.println("\nPivot selected: " + pivot);

        // i tracks the boundary of elements <= the pivot.
        // Initially, no elements have been placed there.
        int i = low - 1;

        // STEP 2: Examine every element before the pivot.
        for (int j = low; j < high; j++) {

            // Check whether the current value belongs
            // in the smaller-or-equal partition.
            if (arr[j] <= pivot) {

                // Expand the smaller-elements section.
                i++;

                // Swap arr[i] and arr[j] so the current
                // value moves into the left partition.
                int temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }

        // STEP 3: Position the pivot immediately after
        // all elements smaller than or equal to it.

        // Temporarily save the element after boundary i.
        int temp = arr[i + 1];

        // Move the pivot into its final sorted position.
        arr[i + 1] = arr[high];

        // Move the saved element into the pivot's old position.
        arr[high] = temp;

        // STEP 4: Display the current array after partitioning.
        System.out.print("After partition: ");
        printArray(arr);

        // Return the pivot's final array index.
        return i + 1;
    }

    /*
     * PRINT ARRAY METHOD
     *
     * Displays the integer values in their current order.
     *
     * The enhanced for loop visits every element.
     */
    public static void printArray(int[] arr) {

        // Print each integer followed by a space.
        for (int value : arr) {
            System.out.print(value + " ");
        }

        // Move to the next Console line.
        System.out.println();
    }

    /*
     * MAIN METHOD
     *
     * Creates sample data, sorts the array,
     * and displays the original and final results.
     */
    public static void main(String[] args) {

        // STEP 1: Create an unsorted integer array.
        int[] numbers = {8, 3, 1, 7, 0, 10, 2};

        // STEP 2: Display the original unsorted array.
        System.out.println("Original Array:");
        printArray(numbers);

        // STEP 3: Sort the array using Quick Sort.
        // The initial boundaries are:
        // low  = 0
        // high = numbers.length - 1
        quickSort(numbers, 0, numbers.length - 1);

        // STEP 4: Display the final sorted array.
        System.out.println("\nFinal Sorted Array:");
        printArray(numbers);
    }
}
