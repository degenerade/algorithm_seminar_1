package main;

public class BinarySearch {
    public static boolean binarySearch(int[] arr, int begin, int end, int x) {
        if (end >= begin) {
            int mid = begin + (end - begin) / 2;

            if (arr[mid] == x) return true;

            if (arr[mid] > x ) return binarySearch(arr, begin, mid - 1, x);

            return binarySearch(arr, mid + 1, end, x);
        }
        return false;
    }

    public static String boolToString(boolean bool, int x) {
        if (bool) return "The number " + x + " was found in the list.";
        else return "The number " + x + " was not found in the list.";
    }
}
