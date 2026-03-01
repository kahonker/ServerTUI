package org.example;

public class Stats extends Window{
    public Stats(int width, int height) {
        super(width, height);
    }

    @Override
    public void _update() {
        String prev = prevContents;
        prevContents = contents;
        contents = "Memory usage: 57%\n"
                + "CPU usage: 30%\n"
                + "Storage usage: 10GB";
        dirty = !contents.equals(prevContents);
    }
}
