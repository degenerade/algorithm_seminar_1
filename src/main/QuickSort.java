package main;

public class QuickSort {

    public static void recursiveMedianOfThree(int[] arr, int begin, int end) {
        if (begin < end) {
            int partitionIndex = medianOfThreePartition(arr, begin, end);

            recursiveMedianOfThree(arr, begin, partitionIndex-1);
            recursiveMedianOfThree(arr, partitionIndex+1, end);
        }
    }


    public static void recursiveRandomPivot(int[] arr, int begin, int end) {
        if (begin < end) {
            int partitionIndex = randomPivotPartition(arr, begin, end);

            recursiveRandomPivot(arr, begin, partitionIndex - 1);
            recursiveRandomPivot(arr, partitionIndex + 1, end);
        }
    }


    public static void recursiveStartPivot(int[] arr, int begin, int end) {
        if (begin < end) {
            int partitionIndex = startPivotPartition(arr, begin, end);

            recursiveStartPivot(arr, begin, partitionIndex - 1);
            recursiveStartPivot(arr, partitionIndex + 1, end);
        }
    }


    public static void iterativeMedianOfThree(int[] arr, int begin, int end) {
        int[] stack = new int[end - begin + 1];

        int top = -1;

        stack[++top] = begin;
        stack[++top] = end;

        while (top >= 0) {
            end = stack[top--];
            begin = stack[top--];

            int p = medianOfThreePartition(arr, begin, end);

            if (p - 1 > begin) {
                stack[++top] = begin;
                stack[++top] = p - 1;
            }
            if (p + 1 < end) {
                stack[++top] = p + 1;
                stack[++top] = end;
            }
        }
    }
    public static void iterativeRandomPivot(int[] arr, int begin, int end) {
        int[] stack = new int[end - begin + 1];

        int top = -1;

        stack[++top] = begin;
        stack[++top] = end;

        while (top >= 0) {
            end = stack[top--];
            begin = stack[top--];

            int p = randomPivotPartition(arr, begin, end);

            if (p - 1 > begin) {
                stack[++top] = begin;
                stack[++top] = p - 1;
            }
            if (p + 1 < end) {
                stack[++top] = p + 1;
                stack[++top] = end;
            }
        }
    }
    public static void iterativeStartPivot(int[] arr, int begin, int end) {
        int[] stack = new int[end - begin + 1];

        int top = -1;

        stack[++top] = begin;
        stack[++top] = end;

        while (top >= 0) {
            end = stack[top--];
            begin = stack[top--];

            int p = startPivotPartition(arr, begin, end);

            if (p - 1 > begin) {
                stack[++top] = begin;
                stack[++top] = p - 1;
            }
            if (p + 1 < end) {
                stack[++top] = p + 1;
                stack[++top] = end;
            }
        }
    }


    private static int medianOfThreePartition(int[] arr, int begin, int end) {
        if (end - begin >= 2) {
            int midIndex = begin + (end - begin) / 2;
            int medianIndex = findMedianOfThree(arr, begin, midIndex, end);
            swap(arr, medianIndex, end);
        }

        int pivot = arr[end];
        int i = (begin - 1);

        for (int j = begin; j < end; j++) {
            if (arr[j] <=pivot) {
                i++;
                swap(arr, i, j);
            }
        }

        swap(arr, i + 1, end);

        return i+1;
    }
    private static int randomPivotPartition(int[] arr, int begin, int end) {
        int randomIndex = findRandom(begin, end);
        swap(arr, randomIndex, end);

        int pivot = arr[end];
        int i = (begin - 1);

        for (int j = begin; j < end; j++) {
            if (arr[j] <=pivot) {
                i++;
                swap(arr, i, j);
            }
        }

        swap(arr, i + 1, end);

        return i+1;
    }
    private static int startPivotPartition(int[] arr, int begin, int end) {
        swap(arr, begin, end);

        int pivot = arr[end];
        int i = (begin - 1);

        for (int j = begin; j < end; j++) {
            if (arr[j] <=pivot) {
                i++;
                swap(arr, i, j);
            }
        }

        swap(arr, i + 1, end);

        return i+1;
    }

    private static int findMedianOfThree(int[] arr, int low, int mid, int high) {
        int a = arr[low];
        int b = arr[mid];
        int c = arr[high];

        if ((a <= b && b <= c) || (c <= b && b <= a)) return mid;
        if ((b <= a && a <= c) || (c <= a && a <= b)) return low;
        return high;
    }
    private static int findRandom(int begin, int end) {
        int range = end - begin + 1;
        return (int)(Math.random() * range) + begin;
    }
    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}
