import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputHelper input = new InputHelper(scanner);
        LostFoundSystem system = new LostFoundSystem();
        Menu menu = new Menu(system, input);

        try {
            menu.run();
        } catch (NoSuchElementException exception) {
            System.out.println();
            System.out.println("Input ended. In-memory records will be lost.");
        } finally {
            scanner.close();
        }
    }
}
