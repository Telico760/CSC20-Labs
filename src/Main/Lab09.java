// Your name here: Brian Bracamontes

package Main;

public class Lab09{
	public static void main(String[] args){
		// My tests (DO NOT MODIFY!)
		int[] a = {3,2,6,4,15,7,9,8,6};
		p(recurseSum(a));				// Sum should be 60
		p(recurseMax(a));				// Max should be 15
		// End of tests!
	}
	
	// Recursive methods below here...
	public static int recurseSum(int[] a){
		// The wrapper begins the recursion with the first array index.
		return recurseSum(a, 0);
	}
	
	// Helper: add this element to the sum of all remaining elements.
	public static int recurseSum(int[] a, int index){
		// Base case: past the last element, nothing remains to add.
		if (index >= a.length){
			return 0;
		}
		// Recursive case: move forward by one index.
		return a[index] + recurseSum(a, index + 1);
	}
	
	public static int recurseMax(int[] a){
		// An empty array has no maximum value.
		if (a.length == 0){
			throw new IllegalArgumentException("Cannot find the maximum of an empty array.");
		}
		// The wrapper begins the recursion with the first array index.
		return recurseMax(a, 0);
	}
	
	// Helper: compare this element with the maximum of the remaining elements.
	public static int recurseMax(int[] a, int index){
		// Base case: the last element is the maximum of a one-element suffix.
		if (index == a.length - 1){
			return a[index];
		}
		// Recursive case: ask the next call for the maximum of the rest.
		int maxOfRest = recurseMax(a, index + 1);
		return Math.max(a[index], maxOfRest);
	}
	
	// End recursive methods
	
	/* Method to make printing text easy */
	public static <E> void p(E item){
		System.out.println(item);
	}
}