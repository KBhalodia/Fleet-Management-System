package util;

/**
 * A simple generic list implementation used throughout the RU Fleet system.
 *
 * This custom dynamic array supports adding, removing, iteration, and resizing.
 *
 * @param <E> the type of elements stored in the list
 * @author Kareena Doda, Kavya Bhalodia
 */

import java.util.Iterator;
import java.util.NoSuchElementException;

public class List<E> implements Iterable<E> {
    private E[] objects; // E is the name for the generic type
    private int size;

    @SuppressWarnings("unchecked")
    public List() {
        //new an array type-casted to E with a capacity of 4.
        objects = (E[]) new Object[4];
        size = 0;
    }

    private int find(E e) {
        // return index or -1 if not found (use equals)
        for (int i = 0; i < size; i++) {
            if (objects[i].equals(e)) return i;
        }
        return -1;
    }

    @SuppressWarnings("unchecked")
    private void grow() {
        // TODO: grow the size of the array by 4
        E[] bigger = (E[]) new Object[objects.length + 4];
        System.arraycopy(objects, 0, bigger, 0, size);
        objects = bigger;
    }
    /**
     * Returns true if the list contains the specified element.
     * @param e element to check
     * @return true if found, false otherwise
     */
    public boolean contains(E e) {
        return find(e) != -1;
    }
    /**
     * Adds an element to the end of the list, growing capacity if needed.
     * @param e element to add
     */
    public void add(E e) {
        //append if not present? (Spec doesn’t require uniqueness—just append)
        if (size == objects.length) grow();
        objects[size++] = e;
    }
    /**
     * Removes the first occurrence of the specified element.
     * @param e element to remove
     */
    public void remove(E e) {
        //remove first matching element; compact the array
        int idx = find(e);
        if (idx == -1) return;
        for (int i = idx; i < size - 1; i++) {
            objects[i] = objects[i + 1];
        }
        objects[size - 1] = null;
        size--;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    @Override
    public Iterator<E> iterator() {
        return new ListIterator<>();
    }
    /**
     * Returns the element at the specified index.
     * @param index position of the element
     * @return the element at the index
     * @throws IndexOutOfBoundsException if index is invalid
     */
    public E get(int index) {
        //bounds check
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        return objects[index];
    }
    /**
     * Sets the element at the specified index to a new value.
     * @param index position to replace
     * @param e element to store
     * @throws IndexOutOfBoundsException if index is invalid
     */
    public void set(int index, E e) {
        //bounds check
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        objects[index] = e;
    }

    public int indexOf(E e) {
        return find(e);
    }
    /**
     * Returns an iterator for traversing this list.
     * @return iterator over the elements
     */
    // private inner class for the iterator to work properly
    private class ListIterator<T> implements Iterator<T> {
        int current = 0; // current index when traversing the list (array)

        @Override
        public boolean hasNext() {
            return current < size;
        }

        @SuppressWarnings("unchecked")
        @Override
        public T next() {
            if (!hasNext()) throw new NoSuchElementException();
            return (T) objects[current++];
        }
    }
}
