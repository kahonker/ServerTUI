package org.example;
import org.jline.terminal.Terminal;

public class Screen {
    int width;
    int height;
    Window[] windows;
    private boolean dirty = false;

    public void _update(){
        windows[0]._update();
        for (Window window : windows) if (window != null && window.isDirty()){
            dirty = true;
            break;
        }
    }

    public Screen(int width, int height){
        this.width = width;
        this.height = height;
        windows = new Window[3];
        windows[0] = new Logs(width/2, height, 10000);
        windows[1] = new Stats(width/2, height/2);
    }

    public String getScreen(){
        String screen = "";
        String[] logsContents = windows[0].getContents();
        String[] statsContents = windows[1].getContents();

        for (int i = 0; i < statsContents.length; i++){
            logsContents[i] += statsContents[i];
        }

        for (String str : logsContents){
            screen += str + "\n";
        }

        return screen.strip();
    }

    public void setHeight(int height) {
        this.height = height;
        windows[0].setHeight(height);
        windows[1].setHeight(height/2);
    }

    public void setWidth(int width) {
        this.width = width;
        windows[0].setWidth(width/2);
        windows[1].setWidth(width/2);
    }

    public boolean isDirty() {
        return dirty;
    }

    public void makeClean(){
        dirty = false;
        for (Window window : windows) if (window != null) window.makeClean();
    }

    
    public void scrollUp(){
        (Logs windows[0]).scroll(-1);
    }


    public void scrollDown(){
        (Logs windows[0]).scroll(1);
    }
    

    public void readInputs(Terminal terminal){
        while(terminal.reader.peek(1) >= 0) {
            int c = reader.read();
            // special character check
            if (c == 27) {
                int next = reader.read();
                if (next == '[') {
                    int final = reader.read();
                    if (final == "A") scrollUp();
                    else if (final == "B") scrollDown();
                }
            }
        }        
    }


    public void addLogLine(String line){
        ((Logs) windows[0]).add(line);
    }
}
