import java.util.Random;

/**
 * Main class to demonstrate Lab Work 1.2.
 * Executes tasks for all three levels.
 */
public class LabWork2 {

    public static void main(String[] args) {
        System.out.println("Lab Work 1.2 | Variant 1");

        // Execute Task 1
        demoLevel1();

        // Execute Task 2
        demoLevel2();

        // Execute Task 3
        demoLevel3();
    }

    /**
     * Demonstration of Task 1:
     * - Class: Triangle
     * - Table: Open Addressing
     * - Hashing: Division
     * - Key: Perimeter
     * - Task: Insert WITHOUT collisions
     */
    public static void demoLevel1() {
        System.out.println("\n--- LEVEL 1 ---");
        System.out.println("Hash table with open addressing, insertion without collisions.");

        // 1. Create an instance of the hash table
        HashTableOpen table = new HashTableOpen(10);
        int elementsToInsert = 5;
        System.out.println("Created table (open addressing) of size 10.");

        // 2. Insert elements into the hash table without collisions
        System.out.println("Adding " + elementsToInsert + " unique (by hash) elements...");
        int insertedCount = 0;
        while (insertedCount < elementsToInsert) {
            Triangle t = Triangle.createRandom();
            // The insert method will return false if the position is occupied
            if (table.insert(t)) {
                System.out.println("  Added: " + t);
                insertedCount++;
            } else {
                System.out.println("  ! Collision detected (element rejected) - generating new one...");
            }
        }

        // 3. Print the hash table contents
        table.printTable();
    }

    /**
     * Demonstration of Task 2:
     * - Collision resolution method: Separate Chaining
     * - Task: Modify description, insert WITH collisions
     */
    public static void demoLevel2() {
        System.out.println("\n--- LEVEL 2 ---");
        System.out.println("Hash table with separate chaining, insertion with collisions.");

        // 1. Create an instance of the hash table
        // We use a small size (5) to guarantee collisions
        int tableSize = 5;
        HashTableSeparateChaining table = new HashTableSeparateChaining(tableSize);
        System.out.println("Created table (separate chaining) of size " + tableSize + ".");

        // 2. Insert elements into the hash table, allowing collisions
        int elementsToInsert = 10;
        System.out.println("Adding " + elementsToInsert + " elements...");
        for (int i = 0; i < elementsToInsert; i++) {
            Triangle t = Triangle.createRandom();
            table.insert(t);
        }

        // 3. Print the hash table contents
        table.printTable();
    }

    /**
     * Demonstration of Task 3:
     * - Table: From Level 2 (Separate Chaining)
     * - Deletion criteria: Elements with an area value less than specified
     */
    public static void demoLevel3() {
        System.out.println("\n--- LEVEL 3 ---");
        System.out.println("Deletion from table (separate chaining) by criteria.");

        // 1. Create an instance and insert elements
        HashTableSeparateChaining table = new HashTableSeparateChaining(5);
        System.out.println("Created table of size 5, adding 10 elements...");
        for (int i = 0; i < 10; i++) {
            table.insert(Triangle.createRandom());
        }

        // 2. Print the hash table contents
        System.out.println("\n--- Table BEFORE deletion ---");
        table.printTable();

        // 3. Delete elements based on the specified criteria
        double areaLimit = 500.0;
        System.out.println("\nDeleting elements with area < " + areaLimit + "...");
        table.deleteByArea(areaLimit);

        // 4. Print the hash table contents
        System.out.println("\n--- Table AFTER deletion ---");
        table.printTable();
    }
}


/**
 * Hash table element: Triangle (Variant 1).
 * Described as a class.
 */
class Triangle {
    // Vertex coordinates
    private double x1, y1, x2, y2, x3, y3;
    private static final Random rand = new Random(); // Random number generator

    // Constructor
    public Triangle(double x1, double y1, double x2, double y2, double x3, double y3) {
        this.x1 = x1; this.y1 = y1;
        this.x2 = x2; this.y2 = y2;
        this.x3 = x3; this.y3 = y3;
    }

    /**
     * Creates a triangle with random coordinates.
     * Uses a random number generator.
     */
    public static Triangle createRandom() {
        Triangle t;
        // Generate until we get a "valid" shape (not degenerate)
        do {
            t = new Triangle(
                rand.nextDouble() * 100, rand.nextDouble() * 100,
                rand.nextDouble() * 100, rand.nextDouble() * 100,
                rand.nextDouble() * 100, rand.nextDouble() * 100
            );
        } while (t.getArea() < 0.1); // "Validity" check - area > 0
        return t;
    }

    // Helper method to calculate distance
    private double distance(double ax, double ay, double bx, double by) {
        return Math.sqrt(Math.pow(ax - bx, 2) + Math.pow(ay - by, 2));
    }

    /**
     * Method to calculate perimeter.
     * Perimeter is the hash key.
     */
    public double getPerimeter() {
        double a = distance(x1, y1, x2, y2);
        double b = distance(x2, y2, x3, y3);
        double c = distance(x3, y3, x1, y1);
        return a + b + c;
    }

    /**
     * Method to calculate area.
     * Used for Level 3.
     */
    public double getArea() {
        // Shoelace formula
        return 0.5 * Math.abs(x1 * (y2 - y3) + x2 * (y3 - y1) + x3 * (y1 - y2));
    }

    /**
     * Method to output the object as a string.
     */
    @Override
    public String toString() {
        // Using formatting for clarity
        return String.format(
            "Triangle [P: %.2f, A: %.2f | (%.1f, %.1f), (%.1f, %.1f), (%.1f, %.1f)]",
            getPerimeter(), getArea(), x1, y1, x2, y2, x3, y3
        );
    }
}


/**
 * Level 1: Hash table with open addressing.
 * Described as a class.
 */
class HashTableOpen {
    private Triangle[] table; // 1D array
    private int size;

    public HashTableOpen(int size) {
        this.size = size;
        this.table = new Triangle[size];
    }

    /**
     * Hashing method: "Division".
     * Calculates the position in the array.
     */
    private int hash(double key) {
        // Using built-in hashCode for Double for better distribution
        return Math.abs(Double.hashCode(key)) % size;
    }

    /**
     * Implements the insertion operation.
     * Returns a boolean value.
     */
    public boolean insert(Triangle triangle) {
        double key = triangle.getPerimeter(); // Key is Perimeter
        int hash = hash(key);

        // For Task 1: if position is occupied, return false
        if (table[hash] != null) {
            return false; // Collision!
        }

        table[hash] = triangle;
        return true;
    }

    /**
     * Implements the output operation.
     */
    public void printTable() {
        System.out.println("--- Hash Table Contents (Open Addressing) ---");
        for (int i = 0; i < size; i++) {
            // Using printf for formatting
            System.out.printf("Pos: %-3d | ", i);
            if (table[i] == null) {
                System.out.println("[Empty]");
            } else {
                // Print the key and the element itself
                System.out.printf("Key: %-10.2f | %s%n", table[i].getPerimeter(), table[i]);
            }
        }
    }
}


/**
 * Level 2 and 3: Hash table with separate chaining.
 * Modified hash table description.
 */
class HashTableSeparateChaining {

    /**
     * Inner class for a linked list node.
     */
    private static class Node {
        Triangle data;
        Node next;

        Node(Triangle data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node[] table; // Array containing links to lists
    private int size;

    public HashTableSeparateChaining(int size) {
        this.size = size;
        this.table = new Node[size];
    }

    /**
     * Hashing method: "Division".
     */
    private int hash(double key) {
        return Math.abs(Double.hashCode(key)) % size;
    }

    /**
     * Insertion method (with collision resolution).
     * Collision is resolved by adding the element to the front of the list.
     */
    public boolean insert(Triangle triangle) {
        double key = triangle.getPerimeter();
        int hash = hash(key);

        Node newNode = new Node(triangle);
        // Collision: just add the new node to the front of the list
        if (table[hash] != null) {
            newNode.next = table[hash];
        }
        table[hash] = newNode;
        
        return true; // (insertion into a list is always successful)
    }

    /**
     * Output method for a separate chaining table.
     */
    public void printTable() {
        System.out.println("--- Hash Table Contents (Separate Chaining) ---");
        for (int i = 0; i < size; i++) {
            System.out.printf("Pos: %-3d | ", i);
            Node current = table[i];
            if (current == null) {
                System.out.println("[Empty]");
            } else {
                // Print all elements stored at this position
                System.out.println(); // New line for the first element
                while (current != null) {
                    System.out.printf("\t -> Key: %-10.2f | %s%n",
                        current.data.getPerimeter(), current.data);
                    current = current.next;
                }
            }
        }
    }

    /**
     * Level 3: Delete elements by criteria.
     * Criteria: area less than specified.
     */
    public void deleteByArea(double maxArea) {
        for (int i = 0; i < size; i++) {
            Node current = table[i];
            Node prev = null;

            // Traverse the linked list at each position
            while (current != null) {
                if (current.data.getArea() < maxArea) {
                    // Found an element to delete
                    System.out.println("  Removed: " + current.data);
                    if (prev == null) {
                        // It was the first element in the list
                        table[i] = current.next;
                    } else {
                        // Element is in the middle or at the end
                        prev.next = current.next;
                    }
                    current = current.next; // Continue from the next node
                } else {
                    // Element stays, just move pointers
                    prev = current;
                    current = current.next;
                }
            }
        }
    }
}