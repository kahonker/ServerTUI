package org.example;

public class Logs extends Window{
    private CircularBuffer<String> logBuffer;
    private int scroll;


    public Logs(int width, int height, int maxLines) {
        super(width, height);
        logBuffer = new CircularBuffer(maxLines);
        scroll = 0;
    }


    public void add(String line){
        logBuffer.add(line);
        if (scroll != 0) scroll(1); 
        dirty = true;
    }


    public void scroll(int ammount){
        if (ammount < -1){
            scroll = 0;
        }
        else {
            scroll += ammount;
        }
        dirty = true;
    }


    public String[] getContents() {
        int contentWidth = width - 2;
        int contentHeight = height - 2;
        String[] actualContents = new String[height];
        int index = 0;
        int lineIndex = 0;
        int lines = 0;

        // find the starting line and index at string for the contents based on height and width
        for (int i = logBuffer.size() - 1; i >= 0; i--) {
            String line = logBuffer.get(i);
            if (lines + Math.ceilDiv(line.length(), contentWidth) > contentHeight) {
                lineIndex = i;
                index = (Math.ceilDiv(line.length(), contentWidth) - (contentHeight - lines)) * contentWidth;                
                break;
            }
            lines += Math.ceilDiv(line.length(), contentWidth);
        }

        // Build the top border
        actualContents[0] = "+" + "-".repeat(width - 2) + "+";

        // Fill the content lines
        int currentOutputLine = 1;
        for (int i = lineIndex; i < logBuffer.size(); i++) {
            String line = logBuffer.get(i);
            int startIndex = (i == lineIndex) ? index : 0;

            // Wrap this line into multiple display lines if needed
            while (startIndex < line.length() && currentOutputLine < height - 1) {
                int endIndex = Math.min(startIndex + contentWidth, line.length());
                String segment = line.substring(startIndex, endIndex);

                // Pad the segment to contentWidth with spaces
                segment = String.format("%-" + contentWidth + "s", segment);

                actualContents[currentOutputLine] = "|" + segment + "|";
                currentOutputLine++;
                startIndex = endIndex;
            }
        }

        // Fill any remaining lines with empty content
        while (currentOutputLine < height - 1) {
            actualContents[currentOutputLine] = "|" + " ".repeat(contentWidth) + "|";
            currentOutputLine++;
        }

        // Build the bottom border
        actualContents[height - 1] = "+" + "-".repeat(width - 2) + "+";

        return actualContents;
    }

}
