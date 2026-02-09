package main;

import javax.naming.directory.SearchResult;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Menu {
    private final Map<String, Runnable> menuActions = new HashMap<>();
    private final Scanner scanner;
    private final int[] randList;
    private int input = 1000;

    public Menu(Scanner scanner, int[] numbers) {
        this.scanner = scanner;
        this.randList = numbers;

        menuActions.put("1", () -> System.out.println(randList[0]));
        menuActions.put("m", this::printMenu);
        menuActions.put("d", this::debuggingMenu);
        menuActions.put("1a", () -> runSort("Recursive Quicksort - Median of Three",
                list -> QuickSort.recursiveMedianOfThree(list, 0, input-1)));
        menuActions.put("1b", () -> runSort("Iterative Quicksort - Median of Three",
                list -> QuickSort.iterativeMedianOfThree(list, 0, input-1)));
        menuActions.put("2a", () -> runSort("Recursive Quicksort - Random Pivot",
                list -> QuickSort.recursiveRandomPivot(list, 0, input-1)));
        menuActions.put("2b", () -> runSort("Iterative Quicksort - Random Pivot",
                list -> QuickSort.iterativeRandomPivot(list, 0, input-1)));
        menuActions.put("3a", () -> runSort("Recursive Quicksort - Pivot = array[0]",
                list -> QuickSort.recursiveStartPivot(list, 0, input-1)));
        menuActions.put("3b", () -> runSort("Iterative Quicksort - Pivot = array[0]",
                list -> QuickSort.iterativeStartPivot(list, 0, input-1)));
        menuActions.put("4a", () -> runSort("Iterative Insertion Sort",
                list -> InsertionSort.recursiveInsertion(list, input-1)));
        menuActions.put("4b", () -> runSort("Iterative Insertion Sort",
                InsertionSort::iterativeInsertion));
        menuActions.put("s", this::changeInput);
        menuActions.put("2", this::runBenchmark);
        menuActions.put("3", this::benchmarkBinarySearch);
        menuActions.put("4", this::doBinarySearch);
    }

    public void run() {
        ReadFile.printRatArt();
        printMenu();
        String choice;
        do {
            choice = getChoice();
            if (choice.equalsIgnoreCase("q")) break;

            menuActions.getOrDefault(choice,
                    () -> System.err.println("Please enter a valid choice..."))
                    .run();
        } while (true);
    }

    public void printMenu() {
        System.out.println("""
                 -------------------
                | 1) Check if random numbers are loaded (prints first number = 52)
                | 2) Run a benchmark of sorting algorithms
                | 3) Run a benchmark of binary search algorithm (choose iteration amount)
                | 4) Check if the list has a specific number in it (input number)
                | m) Print menu
                | d) Print debugging menu
                | qQ) Quit
                 -------------------""");
    }

    public void debuggingMenu() {
        System.out.println("""
                 --- Debugging Menu ---
                 ----------------------
                | 1a) quickSort - median-of-three pivot (Recursive)
                | 1b) quickSort - median-of-three pivot (Iterative)
                | 2a) quickSort - random pivot (Recursive)
                | 2b) quickSort - random pivot (Iterative)
                | 3a) quickSort - pivot = array[0] (Recursive)
                | 3b) quickSort - pivot = array[0] (Iterative)
                | 4a) insertionSort (Recursive)
                | 4b) insertionSort (Iterative)
                | 5a) binarySearch
                | s) Set input
                 -------------------""");
    }

    public String getChoice() {
        System.out.println("Enter your choice: ");
        return scanner.nextLine();
    }

    public void changeInput() {
        System.out.println("Enter new input: ");
        this.input = (int)scanner.nextInt();
        scanner.nextLine();
    }

    public void runSort(String name, Consumer<int[]> sortFunc) {
        int[] copy = new int[input];
        System.arraycopy(randList, 0, copy, 0, input);

        long start = System.nanoTime();
        sortFunc.accept(copy);
        long end = System.nanoTime();
        System.out.println(Arrays.toString(copy));

        System.out.printf("%s: %.2f ms%n", name, (end - start) / 1_000_000.0);
    }

    public void runBenchmark() {
        int[] inputSizes = {100, 500, 1000, 5000, 10000, 50000, 100000, 500000, 1000000};
        int iterations = 25;

        System.out.println("---------- Sorting Algorithm Benchmark ----------");
        System.out.println("Running each algorithm " + iterations + " times per input size...\n");

        Map<String, Map<Integer, Long>> results = new LinkedHashMap<>();

        Map<String, BiConsumer<int[], Integer>> algorithms = getStringBiConsumerMap();

        System.out.println("Warming up JVM...");
        warmUpJVM(algorithms);
        System.out.println("Warmup complete.\n");

        for (int size : inputSizes) {
            System.out.println("Testing with " + size + " elements:");
            System.out.println("-".repeat(60));

            int[] masterArray = new int[size];
            System.arraycopy(randList, 0, masterArray, 0, size);

            for (Map.Entry<String, BiConsumer<int[], Integer>> entry : algorithms.entrySet()) {
                String algorithmName = entry.getKey();
                BiConsumer<int[], Integer> algorithm = entry.getValue();

                if (algorithmName.contains("Insertion") && size > 10000) {
                    System.out.printf("%-35s SKIPPED (too slow for %d elements)%n",
                            algorithmName + ":", size);
                    continue;
                }

                long totalTime = 0;
                boolean success = true;

                for (int i = 0; i < iterations; i++) {
                    int[] copy = Arrays.copyOf(masterArray, masterArray.length);

                    try {
                        long startTime = System.nanoTime();
                        algorithm.accept(copy, size);
                        long endTime = System.nanoTime();
                        totalTime += (endTime - startTime);

                        if (i == 0 && !isSorted(copy)) {
                            System.out.printf("%-35s ERROR: Array not sorted!%n",
                                    algorithmName + ":");
                            success = false;
                            break;
                        }
                    } catch (StackOverflowError e) {
                        System.out.printf("%-35s STACK OVERFLOW%n", algorithmName + ":");
                        success = false;
                        break;
                    }
                }

                if (success) {
                    long avgTime = totalTime /iterations;

                    results.putIfAbsent(algorithmName, new LinkedHashMap<>());
                    results.get(algorithmName).put(size, avgTime);

                    System.out.printf("%-35s %10.3f ms%n",
                            algorithmName + ":", avgTime / 1_000_000.0);
                }
            }

            System.out.println();
        }

        printSummaryComparison(results, inputSizes);
    }

    private static Map<String, BiConsumer<int[], Integer>> getStringBiConsumerMap() {
        Map<String, BiConsumer<int[], Integer>> algorithms = new LinkedHashMap<>();
        algorithms.put("Recursive QS - Median of 3", (arr, size) ->
                QuickSort.recursiveMedianOfThree(arr, 0, size-1));
        algorithms.put("Iterative QS - Median of 3", (arr, size) ->
                QuickSort.iterativeMedianOfThree(arr, 0, size-1));
        algorithms.put("Recursive QS - Random Pivot", (arr, size) ->
                QuickSort.recursiveRandomPivot(arr, 0, size-1));
        algorithms.put("Iterative QS - Random Pivot", (arr, size) ->
                QuickSort.iterativeRandomPivot(arr, 0, size-1));
        algorithms.put("Recursive QS - Pivot = array[0]", (arr, size) ->
                QuickSort.recursiveStartPivot(arr, 0, size-1));
        algorithms.put("Iterative QS - Pivot = array[0]", (arr, size) ->
                QuickSort.iterativeStartPivot(arr, 0, size-1));
        algorithms.put("Recursive Insertion Sort", (arr, size) ->
                InsertionSort.recursiveInsertion(arr, size));
        algorithms.put("Iterative Insertion Sort", (arr, size) ->
                InsertionSort.iterativeInsertion(arr));
        return algorithms;
    }

    private void warmUpJVM(Map<String, BiConsumer<int[], Integer>> algorithms) {
        int[] warmupArray = new int[1000];
        System.arraycopy(randList, 0, warmupArray, 0, 1000);

        for (BiConsumer<int[], Integer> algorithm : algorithms.values()) {
            for (int i = 0; i <5; i++) {
                int[] copy = Arrays.copyOf(warmupArray, warmupArray.length);
                try {
                    algorithm.accept(copy, warmupArray.length);
                } catch (Exception e) {

                }
            }
        }
    }

    private void printSummaryComparison(Map<String, Map<Integer, Long>> results, int[] sizes) {
        System.out.println("=".repeat(80));
        System.out.println("SUMMARY COMPARISON (Average time in milliseconds)");
        System.out.println("=".repeat(80));

        System.out.printf("%-35s", "Algorithm");
        for (int size : sizes) {
            System.out.printf("%12s", size + " els");
        }
        System.out.println();
        System.out.println("-".repeat(80));

        for (Map.Entry<String, Map<Integer, Long>> entry : results.entrySet()) {
            String algorithmName = entry.getKey();
            Map<Integer, Long> times = entry.getValue();

            System.out.printf("%-35s", algorithmName);

            for (int size : sizes) {
                Long time = times.get(size);
                if (time != null) {
                    System.out.printf("%12.3f", time / 1_000_000.0);
                } else {
                    System.out.printf("%12s", "SKIPPED");
                }
            }
            System.out.println();
        }

        System.out.println("=".repeat(80));
    }

    private boolean isSorted(int[] arr) {
        for (int i = 0; i < arr.length - 1; i++) {
            if (arr[i] > arr[i + 1]) {
                return false;
            }
        }
        return true;
    }

    private void doBinarySearch() {
        System.out.println("Enter number:");
        int x = scanner.nextInt();
        scanner.nextLine();
        int[] copy = Arrays.copyOf(randList, randList.length);
        int end = copy.length-1;
        System.out.println("Sorting list...");
        QuickSort.iterativeMedianOfThree(copy, 0, end);
        System.out.println("Sorted!");
        boolean bool = false;
        System.out.println("Beginning binary search for " + x + "...");
        Long start = System.nanoTime();
        bool = BinarySearch.binarySearch(copy, 0, end, x);
        Long finish = System.nanoTime();
        System.out.println(BinarySearch.boolToString(bool, x));
        System.out.printf("Time taken: %.2f ms%n", (finish - start) / 1_000_000.0);
    }

    private void benchmarkBinarySearch() {
        System.out.println("Enter amount of iterations:");
        int iterations = scanner.nextInt();
        scanner.nextLine();
        int[] copy = Arrays.copyOf(randList, randList.length);
        int end = copy.length-1;
        System.out.println("Sorting list...");
        QuickSort.iterativeMedianOfThree(copy, 0, end);
        System.out.println("Sorted!");
        Random rand = new Random();
        System.out.println("Running " + iterations + " binary search operations...");

        var results = IntStream.range(0, iterations)
                .mapToObj(i -> {
                    int searchValue = rand.nextInt(100);
                    long startTime = System.nanoTime();
                    boolean found = BinarySearch.binarySearch(copy, 0, copy.length-1, searchValue);
                    long endTime = System.nanoTime();
                    return new SearchResult(endTime - startTime, found);
                })
                .collect(Collectors.toList());

        long totalTime = results.stream()
                .mapToLong(r -> r.time)
                .count();

        long foundCount = results.stream()
                .filter(r -> r.found)
                .count();

        double avgTimeNs = results.stream()
                .mapToLong(r -> r.time)
                .average()
                .orElse(0.0);

        double avgTimeMs = avgTimeNs / 1_000_000.0;

        System.out.println("\n=== Benchmark Results ===");
        System.out.println("Total iterations: " + iterations);
        System.out.println("Numbers found: " + foundCount);
        System.out.println("Numbers not found: " + (iterations - foundCount));
        System.out.println("Average time per search: " + String.format("%.4f", avgTimeNs) + " ns");
        System.out.println("Average time per search: " + String.format("%.6f", avgTimeMs) + " ms");
        System.out.println("Total time: " + String.format("%.4f", totalTime / 1_000_000.0) + " ms");
    }

    record SearchResult(long time, boolean found) {}
}
