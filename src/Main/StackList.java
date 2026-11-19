
/*
 * Brian Bracamontes
 * CSC 20 - Lab #8
 * Using the ArrayList Class
 *
 * This class implements a Stack using Java's ArrayList.
 *
 * A Stack follows the LIFO principle:
 * Last In, First Out.
 *
 * Unlike Lab #5, which used a fixed-size integer array,
 * this implementation uses an ArrayList of Strings
 * that can grow as elements are added.
 */

package Main;

// Import the ArrayList class from the Java Collections Framework.
import java.util.ArrayList;

public class StackList {

    // Fields

    // Private ArrayList used to store the stack's String elements.
    // The last element in the ArrayList is the top of the stack.
    private ArrayList<String> a;


    // Constructor

    // Initialize an empty ArrayList when a StackList is created.
    public StackList() {

        // Allocate a new ArrayList to hold String objects.
        a = new ArrayList<String>();
    }


    // Methods

    /*
     * PUSH
     *
     * Adds a new String to the top of the stack.
     * The end of the ArrayList represents the stack's top.
     */
    public void push(String item) {

        // Append the new item to the end of the ArrayList.
        a.add(item);
    }


    /*
     * POP
     *
     * Returns and removes the top String from the stack.
     * Returns "EMPTY" if the stack has no elements.
     */
    public String pop() {

        // Check for an empty stack before accessing any elements.
        if (isEmpty()) {
            return "EMPTY";
        }

        // Remove and return the last element in the ArrayList.
        // The ArrayList automatically updates its size.
        return a.remove(a.size() - 1);
    }


    /*
     * PEEK
     *
     * Returns the top String without removing it.
     * Returns "EMPTY" if the stack has no elements.
     */
    public String peek() {

        // Prevent an invalid index when the stack is empty.
        if (isEmpty()) {
            return "EMPTY";
        }

        // Retrieve the last element without modifying the list.
        return a.get(a.size() - 1);
    }


    /*
     * IS EMPTY
     *
     * Determines whether the stack contains any elements.
     * Returns true if empty, otherwise returns false.
     */
    public boolean isEmpty() {

        // Use the ArrayList's built-in empty check.
        return a.isEmpty();
    }


    /*
     * SIZE
     *
     * Returns the number of Strings currently in the stack.
     * The result is always zero or greater.
     */
    public int size() {

        // Return the current number of stored elements.
        return a.size();
    }


    /*
     * CLEAR
     *
     * Removes every String from the stack.
     * The ArrayList becomes empty and can be reused.
     */
    public void clear() {

        // Remove all elements from the underlying ArrayList.
        a.clear();
    }
}
