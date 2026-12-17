import java.util.Scanner;

/**
 * Print Job Queue Management
 * Circular Array Queue | FIFO | Dynamic Capacity
 *
 * Compile: javac PrintJobQueueManagement.java
 * Run:     java PrintJobQueueManagement
 * Demo:    java PrintJobQueueManagement --demo
 */
public class PrintJobQueueManagement {

    // A single print request.
    static class PrintJob {
        private final String jobId;
        private final String studentName;
        private final String documentName;
        private final int pages;

        PrintJob(String jobId, String studentName, String documentName, int pages) {
            this.jobId = jobId;
            this.studentName = studentName;
            this.documentName = documentName;
            this.pages = pages;
        }

        @Override
        public String toString() {
            return String.format("%-6s | %-18s | %-22s | %d page(s)",
                    jobId, studentName, documentName, pages);
        }
    }

    // Own circular-array queue implementation. No built-in Queue or ArrayList.
    static class CircularPrintQueue {
        private PrintJob[] jobs;
        private int front;
        private int count;

        CircularPrintQueue() {
            jobs = new PrintJob[4]; // Required starting capacity.
            front = 0;
            count = 0;
        }

        public void enqueue(PrintJob job) {
            if (job == null) {
                throw new IllegalArgumentException("Print job cannot be null.");
            }

            if (isFull()) {
                expandCapacity();
            }

            int rear = (front + count) % jobs.length;
            jobs[rear] = job;
            count++;
        }

        public PrintJob dequeue() {
            if (isEmpty()) {
                System.out.println("Queue is empty. There is no job to print.");
                return null;
            }

            PrintJob removedJob = jobs[front];
            jobs[front] = null;
            front = (front + 1) % jobs.length;
            count--;

            // Keep the empty queue in a simple, predictable state.
            if (count == 0) {
                front = 0;
            }

            return removedJob;
        }

        public int size() {
            return count;
        }

        public boolean isEmpty() {
            return count == 0;
        }

        public boolean isFull() {
            return count == jobs.length;
        }

        public int capacity() {
            return jobs.length;
        }

        public int frontIndex() {
            return front;
        }

        public int rearIndex() {
            if (isEmpty()) {
                return -1;
            }
            return (front + count - 1) % jobs.length;
        }

        public void displayAll() {
            if (isEmpty()) {
                System.out.println("No print jobs are waiting.");
                return;
            }

            System.out.println("Waiting print jobs (FIFO):");
            System.out.println("Job ID | Student            | Document               | Pages");
            for (int i = 0; i < count; i++) {
                int index = (front + i) % jobs.length;
                System.out.println(jobs[index]);
            }
        }

        public void expandCapacity() {
            int newCapacity = jobs.length * 2;
            PrintJob[] expanded = new PrintJob[newCapacity];

            // Copy from front in logical FIFO order.
            for (int i = 0; i < count; i++) {
                int oldIndex = (front + i) % jobs.length;
                expanded[i] = jobs[oldIndex];
            }

            jobs = expanded;
            front = 0;
            // count stays the same; rear is calculated when needed.
        }

        public void displayPhysicalStorage() {
            System.out.println("Physical array slots:");
            for (int i = 0; i < jobs.length; i++) {
                String marker = "";
                if (!isEmpty() && i == front) marker += " [F]";
                if (!isEmpty() && i == rearIndex()) marker += " [R]";
                System.out.printf("Index %d: %s%s%n", i,
                        jobs[i] == null ? "empty" : jobs[i].toString(), marker);
            }
        }
    }

    private static int nextJobNumber = 101;

    private static PrintJob createSampleJob(int number) {
        String[] students = {
                "Warsame", "Amina", "Hodan", "Mohamed",
                "Fadumo", "Abdi", "Sahra"
        };
        String[] documents = {
                "Assignment.docx", "Lecture.pdf", "Report.docx",
                "Notes.pdf", "Project.pdf", "Homework.docx", "LabWork.pdf"
        };
        int[] pages = {5, 3, 8, 2, 6, 4, 7};
        int index = number - 101;
        return new PrintJob("J" + number, students[index],
                documents[index], pages[index]);
    }

    private static String readNonEmpty(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                int number = Integer.parseInt(value);
                if (number > 0) return number;
            } catch (NumberFormatException ignored) {
                // Show the validation message below.
            }
            System.out.println("Enter a positive whole number, such as 1 or 5.");
        }
    }

    private static void showStatus(CircularPrintQueue queue) {
        System.out.println("Size: " + queue.size());
        System.out.println("Capacity: " + queue.capacity());
        System.out.println("Front index: " + queue.frontIndex());
        System.out.println("Rear index: " + queue.rearIndex());
        System.out.println("isEmpty(): " + queue.isEmpty());
        System.out.println("isFull(): " + queue.isFull());
    }

    private static void runDemo() {
        System.out.println("=== REQUIRED SEVEN-STEP TEST ===");
        CircularPrintQueue queue = new CircularPrintQueue();

        System.out.println("\nStep 1: Check new queue and dequeue.");
        showStatus(queue);
        queue.dequeue();

        System.out.println("\nStep 2: Enqueue J101-J104.");
        for (int i = 101; i <= 104; i++) queue.enqueue(createSampleJob(i));
        showStatus(queue);

        System.out.println("\nStep 3: Dequeue twice.");
        System.out.println("Removed: " + queue.dequeue());
        System.out.println("Removed: " + queue.dequeue());
        showStatus(queue);

        System.out.println("\nStep 4: Enqueue J105 and J106 (wrap-around).");
        queue.enqueue(createSampleJob(105));
        queue.enqueue(createSampleJob(106));
        showStatus(queue);
        queue.displayPhysicalStorage();

        System.out.println("\nStep 5: Enqueue J107 (automatic expansion).");
        queue.enqueue(createSampleJob(107));
        showStatus(queue);
        queue.displayAll();

        System.out.println("\nStep 6: Display all, then dequeue all.");
        queue.displayAll();
        while (!queue.isEmpty()) {
            System.out.println("Printed/removed: " + queue.dequeue());
        }
        showStatus(queue);

        System.out.println("\nStep 7: Call expandCapacity() separately.");
        CircularPrintQueue secondQueue = new CircularPrintQueue();
        secondQueue.enqueue(new PrintJob("J201", "Ali", "Essay.pdf", 3));
        secondQueue.enqueue(new PrintJob("J202", "Maryan", "Chapter.docx", 4));
        System.out.println("Before expansion:");
        secondQueue.displayAll();
        showStatus(secondQueue);
        secondQueue.expandCapacity();
        System.out.println("After expansion (same jobs and same FIFO order):");
        secondQueue.displayAll();
        showStatus(secondQueue);
    }

    private static void runMenu() {
        Scanner scanner = new Scanner(System.in);
        CircularPrintQueue queue = new CircularPrintQueue();
        boolean running = true;

        while (running) {
            System.out.println("\n===== COMPUTER LAB PRINT QUEUE =====");
            System.out.println("1. Submit a new print job (enqueue)");
            System.out.println("2. Print next job (dequeue)");
            System.out.println("3. Display all waiting jobs");
            System.out.println("4. Show queue status");
            System.out.println("5. Show physical array storage");
            System.out.println("6. Expand capacity manually");
            System.out.println("7. Run required test demo");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    String student = readNonEmpty(scanner, "Student name: ");
                    String document = readNonEmpty(scanner, "Document name: ");
                    int pages = readPositiveInt(scanner, "Number of pages: ");
                    String id = "J" + nextJobNumber++;
                    queue.enqueue(new PrintJob(id, student, document, pages));
                    System.out.println("Job submitted successfully. Job ID: " + id);
                    break;
                case "2":
                    PrintJob printed = queue.dequeue();
                    if (printed != null) System.out.println("Now printing: " + printed);
                    break;
                case "3":
                    queue.displayAll();
                    break;
                case "4":
                    showStatus(queue);
                    break;
                case "5":
                    queue.displayPhysicalStorage();
                    break;
                case "6":
                    int oldCapacity = queue.capacity();
                    queue.expandCapacity();
                    System.out.println("Capacity expanded from " + oldCapacity
                            + " to " + queue.capacity() + ".");
                    break;
                case "7":
                    runDemo();
                    break;
                case "0":
                    running = false;
                    System.out.println("Program closed. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Choose 0 to 7.");
            }
        }
        scanner.close();
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--demo")) {
            runDemo();
        } else {
            runMenu();
        }
    }
}
