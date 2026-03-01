package org.example;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.jline.terminal.Size;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.terminal.Attributes;
import org.jline.utils.InfoCmp;

import java.io.IOException;
import java.io.PrintWriter;

public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        Terminal terminal = terminalSetup();
        Attributes originalAttrs = terminal.enterRawMode();
        // after having ai explain what flush is like 10 times i still dont get it
        // apperantly i need to run it everytime i output something or change some terminal stuff 
        terminal.flush();
        PrintWriter writer = terminal.writer();

        Screen screen = new Screen(terminal.getWidth(), terminal.getHeight());
        Size prevSize = new Size();
        
        startServer(screen);


        // update loop
        while (true) {
            screen._update();
            if (!terminal.getSize().equals(prevSize) || screen.isDirty()) {
                refresh(screen, terminal, writer);
            }
            prevSize = terminal.getSize();
            Thread.sleep(67); //hahahahaha 
        }
    }


    // does some terminal setup (no cursor and some ca mode that turns off inputs actually writing to the terminal)
    public static Terminal terminalSetup() throws IOException {
        Terminal terminal = TerminalBuilder.builder().build();
        terminal.puts(InfoCmp.Capability.enter_ca_mode);
        terminal.puts(InfoCmp.Capability.cursor_invisible);
        return terminal;
    }


    public static void startServer(Screen screen) throws IOException{
        ProcessBuilder pb = new ProcessBuilder("java", "-Xmx4G", "-Xms4G", "-jar", "server.jar", "nogui");
        pb.redirectErrorStream(true);

        Process process = pb.start();

        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))){
                String line;
                while ((line = reader.readLine()) != null){
                    screen.addLogLine(line);
                }
            }
            catch (IOException e){
                screen.addLogLine(e.getMessage());
            }
        }).start();
    }


    // refreshes the screen if there was a change since the last frame
    // i don't like how it has to take 3 whole arguments for this, so hopefully ill find a better way to do this in the future
    public static void refresh(Screen screen, Terminal terminal, PrintWriter writer){
        terminal.puts(InfoCmp.Capability.clear_screen);
        terminal.puts(InfoCmp.Capability.cursor_home);
        terminal.flush();
        screen.setWidth(terminal.getWidth());
        screen.setHeight(terminal.getHeight());
        writer.print(screen.getScreen());
        writer.flush();
        screen.makeClean();
    }


}
