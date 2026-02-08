package main;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.ArrayList;

public class ReadFile {

    public ReadFile() {

    }

    public static int[] fillArray() {
        int[] numbers = new int[1000000];
        File myObj = new File("C:\\Users\\MaxSe\\IdeaProjects\\algorithms_seminar_1\\src\\main\\Seminar 1 - File with random numbers.txt");
        int i = 0;

        try (Scanner myReader = new Scanner(myObj)) {
            while (myReader.hasNextLine()) {
                numbers[i] = (Integer.parseInt(myReader.nextLine()));
                i += 1;
            }
        } catch (FileNotFoundException e) {
            System.out.println("File \"Seminar 1 - File with random numbers.txt\" not found...");
            e.printStackTrace();
        }
        return numbers;
    }

    public static void printRatArt() {
        System.out.println("""
                
                omg a rat !!!
                             xxxxxxxxxxxxxxxxxxxxxxxxxxxx
                          xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx     __
                        xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx// \\
                       xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx((_  )x
                      xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx_xxxxx
                     xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx(o)xxxxxxx
                    rrxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxo
                   rrrxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx/|\\xx/
                  rrrrxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx__/x| \\
                 rrr   xwxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
                rrr      wwwxxxxxxxxx ..                    xwwww...
                rrr        wwwxxxxxxx .                       www ..
                rrr          wwwww  .....                      ====...
                 rrr          =========
                  rrr
                   'rr._
                     ''rrrrrrrrrrrrrrrr
                     """);
    }
}