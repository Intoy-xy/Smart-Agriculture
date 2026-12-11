package jos;

import jos.FarmOperations.SupplyRequest;

final class SupplyQueue {
    private final SupplyRequest[] requests;
    private int front;
    private int size;

    SupplyQueue(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Supply queue capacity must be at least one.");
        }
        requests = new SupplyRequest[capacity];
    }

    void enqueue(SupplyRequest request) {
        if (size == requests.length) {
            throw new IllegalStateException("The supply queue is full. Process the oldest request first.");
        }

        // front is the oldest item. Wrap around to reuse spaces freed by dequeue().
        int nextIndex = (front + size) % requests.length;
        requests[nextIndex] = request;
        size++;
    }

    SupplyRequest dequeue() {
        if (size == 0) {
            return null;
        }

        SupplyRequest oldestRequest = requests[front];
        requests[front] = null;
        front = (front + 1) % requests.length;
        size--;
        return oldestRequest;
    }
}
