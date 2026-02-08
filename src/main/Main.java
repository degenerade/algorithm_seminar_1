package main;

import java.util.Scanner;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Initializing the scanner...");
        Menu menu = new Menu(scanner, ReadFile.fillArray());
        System.out.println("Loading data from file...");
        System.out.println("Creating and running the menu...");
        menu.run();
        System.out.println("Goodbye!");
    }
}
