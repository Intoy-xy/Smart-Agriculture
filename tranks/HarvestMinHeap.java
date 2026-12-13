package tranks;

import java.util.ArrayList;

public class HarvestMinHeap {
    private final ArrayList<HarvestJob> heap = new ArrayList<>();

    public void add(HarvestJob job) {
        if (job == null) {
            throw new IllegalArgumentException("Harvest job is required.");
        }
        heap.add(job);
        int child = heap.size() - 1;
        while (child > 0) {
            int parent = (child - 1) / 2;
            if (!comesBefore(heap.get(child), heap.get(parent))) {
                break;
            }
            swap(child, parent);
            child = parent;
        }
    }

    public HarvestJob peek() {
        return isEmpty() ? null : heap.get(0);
    }

    public HarvestJob poll() {
        if (isEmpty()) {
            return null;
        }
        HarvestJob next = heap.get(0);
        HarvestJob last = heap.remove(heap.size() - 1);
        if (!isEmpty()) {
            heap.set(0, last);
            int parent = 0;
            while (parent < heap.size() / 2) {
                int left = parent * 2 + 1;
                int right = left + 1;
                int smallest = left;
                if (right < heap.size() && comesBefore(heap.get(right), heap.get(left))) {
                    smallest = right;
                }
                if (!comesBefore(heap.get(smallest), heap.get(parent))) {
                    break;
                }
                swap(parent, smallest);
                parent = smallest;
            }
        }
        return next;
    }

    public int size() {
        return heap.size();
    }

    // Sort a copy in the records menu so the pending harvest heap keeps its order.
    public HarvestJob[] snapshot() {
        return heap.toArray(new HarvestJob[0]);
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    // Earlier harvest dates come first. For equal dates, compare batch IDs.
    private boolean comesBefore(HarvestJob first, HarvestJob second) {
        int comparison = first.getHarvestDate().compareTo(second.getHarvestDate());
        if (comparison == 0) {
            return first.getBatchId().compareTo(second.getBatchId()) < 0;
        }
        return comparison < 0;
    }

    private void swap(int first, int second) {
        HarvestJob temp = heap.get(first);
        heap.set(first, heap.get(second));
        heap.set(second, temp);
    }
}
