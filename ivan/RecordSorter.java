package ivan;

import java.util.Comparator;
import java.util.Locale;

public class RecordSorter {
   public static final String BY_ID = "id";
   public static final String BY_QUANTITY = "quantity";
   public static final String BY_DATE = "date";
   public static final String BY_CROP = "crop";

   public static int compare(CropBatch a, CropBatch b, String field) {
      if (field.equals(BY_QUANTITY))
         return Integer.compare(a.getQuantityKg(), b.getQuantityKg());
      else if (field.equals(BY_DATE)) {
         int cmp = a.getHarvestDate().compareTo(b.getHarvestDate());
         if (cmp == 0)
            return a.getId().compareTo(b.getId());
         return cmp;
      }
      else if (field.equals(BY_CROP))
         return a.getCropName().compareToIgnoreCase(b.getCropName());
      else if (field.equals(BY_ID))
         return a.getId().compareTo(b.getId());
      else
         throw new IllegalArgumentException("Please provide a valid sort field.");
   }

   // Each algorithm uses the same comparator supplied by the caller for its record type.
   public static <T> void sort(T[] records, String algorithm, Comparator<? super T> order) {
      if (algorithm == null)
         throw new IllegalArgumentException("Choose a sorting algorithm.");

      switch (algorithm.toLowerCase(Locale.ROOT)) {
         case "bubble":
            bubbleSort(records, order);
            break;
         case "selection":
            selectionSort(records, order);
            break;
         case "insertion":
            insertionSort(records, order);
            break;
         case "merge":
            mergeSort(records, order);
            break;
         case "quick":
            quickSort(records, 0, records.length - 1, order);
            break;
         default:
            throw new IllegalArgumentException("Unknown sorting algorithm: " + algorithm);
      }
   }

   public static void bubbleSort(CropBatch[] arr, String field) {
      bubbleSort(arr, (a, b) -> compare(a, b, field));
   }

   public static void selectionSort(CropBatch[] arr, String field) {
      selectionSort(arr, (a, b) -> compare(a, b, field));
   }

   public static void insertionSort(CropBatch[] arr, String field) {
      insertionSort(arr, (a, b) -> compare(a, b, field));
   }

   public static void mergeSort(CropBatch[] arr, String field) {
      mergeSort(arr, (a, b) -> compare(a, b, field));
   }

   public static void quickSort(CropBatch[] arr, String field) {
      quickSort(arr, 0, arr.length - 1, (a, b) -> compare(a, b, field));
   }

   private static <T> void swap(T[] arr, int i, int j) {
      T temp = arr[i];
      arr[i] = arr[j];
      arr[j] = temp;
   }

   private static <T> void bubbleSort(T[] arr, Comparator<? super T> order) {
      for (int pass = 0; pass < arr.length - 1; pass++) {
         boolean swapped = false;
         for (int j = 0; j < arr.length - 1 - pass; j++) {
            if (order.compare(arr[j], arr[j + 1]) > 0) {
               swap(arr, j, j + 1);
               swapped = true;
            }
         }
         if (!swapped)
            break;
      }
   }

   private static <T> void selectionSort(T[] arr, Comparator<? super T> order) {
      for (int i = 0; i < arr.length - 1; i++) {
         int minIndex = i;
         for (int j = i + 1; j < arr.length; j++) {
            if (order.compare(arr[j], arr[minIndex]) < 0)
               minIndex = j;
         }
         if (minIndex != i)
            swap(arr, i, minIndex);
      }
   }

   private static <T> void insertionSort(T[] arr, Comparator<? super T> order) {
      for (int i = 1; i < arr.length; i++) {
         T key = arr[i];
         int j = i - 1;
         while (j >= 0 && order.compare(arr[j], key) > 0) {
            arr[j + 1] = arr[j];
            j--;
         }
         arr[j + 1] = key;
      }
   }

   private static <T> void mergeSort(T[] arr, Comparator<? super T> order) {
      if (arr.length < 2)
         return;
      T[] temp = arr.clone();
      mergeSort(arr, temp, 0, arr.length - 1, order);
   }

   private static <T> void mergeSort(T[] arr, T[] temp, int left, int right, Comparator<? super T> order) {
      if (left >= right)
         return;
      int mid = left + (right - left) / 2;
      mergeSort(arr, temp, left, mid, order);
      mergeSort(arr, temp, mid + 1, right, order);
      merge(arr, temp, left, mid, right, order);
   }

   private static <T> void merge(T[] arr, T[] temp, int left, int mid, int right, Comparator<? super T> order) {
      int i = left;
      int j = mid + 1;
      int k = left;

      while (i <= mid && j <= right) {
         if (order.compare(arr[i], arr[j]) <= 0) {
            temp[k] = arr[i];
            i++;
         }
         else {
            temp[k] = arr[j];
            j++;
         }
         k++;
      }
      while (i <= mid) {
         temp[k] = arr[i];
         i++;
         k++;
      }
      while (j <= right) {
         temp[k] = arr[j];
         j++;
         k++;
      }
      for (int x = left; x <= right; x++) {
         arr[x] = temp[x];
      }
   }

   private static <T> void quickSort(T[] arr, int low, int high, Comparator<? super T> order) {
      while (low < high) {
         int pivotIndex = partition(arr, low, high, order);
         // Recurse into the smaller side so even uneven splits use O(log n) call stack space.
         if (pivotIndex - low < high - pivotIndex) {
            quickSort(arr, low, pivotIndex - 1, order);
            low = pivotIndex + 1;
         }
         else {
            quickSort(arr, pivotIndex + 1, high, order);
            high = pivotIndex - 1;
         }
      }
   }

   private static <T> int partition(T[] arr, int low, int high, Comparator<? super T> order) {
      int mid = low + (high - low) / 2;
      swap(arr, mid, high);
      T pivot = arr[high];
      int i = low - 1;
      for (int j = low; j < high; j++) {
         if (order.compare(arr[j], pivot) < 0) {
            i++;
            swap(arr, i, j);
         }
      }
      swap(arr, i + 1, high);
      return i + 1;
   }

   public static CropBatch[] copy(CropBatch[] arr) {
      return arr.clone();
   }

   public static boolean isSorted(CropBatch[] arr, String field) {
      for (int i = 0; i < arr.length - 1; i++) {
         if (compare(arr[i], arr[i + 1], field) > 0)
            return false;
      }
      return true;
   }
}
