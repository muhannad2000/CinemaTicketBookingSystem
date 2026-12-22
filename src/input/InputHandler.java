package input;

import java.util.Scanner;

public class InputHandler {
    private final Scanner scanner;

    public InputHandler(Scanner scanner) {
        this.scanner = scanner;
        this.scanner.useDelimiter("\\n");
    }

    public int readInt(String prompt) {
        System.out.print(prompt);
        String answer;
        try {
            answer = scanner.next().trim();
        } catch (Exception exception) {
            System.out.println("Input ended. Exiting.");
            return 0;
        }
        for (int number = 0; number <= 100; number++) {
            if (answer.equals(String.valueOf(number))) return number;
        }
        System.out.println("Please enter a whole number from 0 to 100.");
        return -1;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        try { return scanner.next(); }
        catch (Exception exception) { return ""; }
    }

    public String readText(String prompt) {
        System.out.print(prompt);
        try { return scanner.next().trim(); }
        catch (Exception exception) { return ""; }
    }
}
