# Print Job Queue Management

**Course:** Data Structures Lab  
**Department:** Computer Applications  
**Language:** Java  
**Data structure:** Circular array queue (FIFO)

## Requirements
- Starts with capacity 4.
- Stores Job ID, student name, document name, and positive page count.
- Implements `enqueue()`, `dequeue()`, `size()`, `isEmpty()`, `isFull()`, `displayAll()`, and `expandCapacity()`.
- Uses circular indexing with modulo (`%`).
- Doubles capacity when full and preserves FIFO order.
- Does not use Java's built-in Queue or ArrayList as the queue.

## Files
- `PrintJobQueueManagement.java` — complete source code.

## Run the program
Install a JDK, open a terminal in this folder, then run:

```bash
javac PrintJobQueueManagement.java
java PrintJobQueueManagement
```

Choose menu option `7` to run the seven required assignment tests.

To run only the test demonstration:

```bash
java PrintJobQueueManagement --demo
```

## Circular indexing
The next rear position is calculated using:

```java
int rear = (front + count) % jobs.length;
```

Modulo makes the index return to zero after reaching the final array slot. This reuses empty slots without shifting the remaining jobs.

## Capacity expansion
When the queue is full, a new array twice the old size is created. Existing jobs are copied starting at `front` and continuing in logical FIFO order. The new `front` becomes index `0`. The job count is unchanged, so the waiting order is preserved.

## Required test sequence
1. Check a new empty queue and try `dequeue()`.
2. Enqueue J101–J104.
3. Dequeue twice (J101 and J102).
4. Enqueue J105 and J106 to demonstrate wrap-around.
5. Enqueue J107 to trigger capacity growth from 4 to 8.
6. Display all jobs, then dequeue all jobs.
7. Call `expandCapacity()` separately and verify that size and FIFO order remain unchanged.

## Before submission
Run the demo on your computer and capture screenshots of the console output. Add your name and student ID to the assignment document if your instructor requires them.
