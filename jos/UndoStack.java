package jos;

import java.util.Arrays;
import java.util.Objects;

public final class UndoStack<T> {
    private Object[] elements = new Object[8];
    private int size;

    public void push(T value) {
        Objects.requireNonNull(value, "A stack value is required.");
        if (size == elements.length) {
            elements = Arrays.copyOf(elements, elements.length * 2);
        }
        elements[size] = value;
        size++;
    }

    // A null result marks an empty stack. push() only accepts non-null values of type T.
    public T pop() {
        if (size == 0) {
            return null;
        }

        // The top is at size - 1. The last value added is the first value removed.
        size--;
        @SuppressWarnings("unchecked")
        T top = (T) elements[size];
        elements[size] = null;
        return top;
    }
}