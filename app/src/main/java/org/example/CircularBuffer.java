package org.example;

class CircularBuffer<T> {
    private T[] buffer;
    private int head;
    private int tail;
    private int size;

    CircularBuffer(int size){
        this.buffer = (T[]) new Object[size];
        this.head = 0;
        this.tail = 0;
        this.size = 0;
    }

    public T get(int index){
        if (index >= size || index < 0) throw new IndexOutOfBoundsException("Index " + index + " is out of bounds for size " + size);
        else return buffer[(tail + index) % size];
    }

    public void add(T element){
        buffer[head] = element;
        head = (head + 1) % buffer.length;
        if (size < buffer.length) size++;
        else tail = (tail + 1) % buffer.length;
    }

    public int size(){
        return size;
    }
}
