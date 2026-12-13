package ivan;

import java.util.Comparator;
import java.util.function.Function;

public class RecordSearch {
   public static int sequentialSearchById(CropBatch[] arr, String id) {
      return sequentialSearchByKey(arr, id, CropBatch::getId, Comparator.naturalOrder());
   }

   public static int sequentialSearchByCrop(CropBatch[] arr, String cropName) {
      return sequentialSearchByKey(arr, cropName, CropBatch::getCropName, String.CASE_INSENSITIVE_ORDER);
   }

   public static int binarySearchById(CropBatch[] arr, String id) {
      return binarySearchByKey(arr, id, CropBatch::getId, Comparator.naturalOrder());
   }

   public static int recursiveBinarySearchById(CropBatch[] arr, String id) {
      return recursiveBinarySearchByKey(arr, id, CropBatch::getId, Comparator.naturalOrder());
   }

   public static <T, K> int sequentialSearchByKey(T[] records, K key, Function<? super T, ? extends K> keyOf,
                                                   Comparator<? super K> order) {
      if (records == null || key == null)
         return -1;
      for (int i = 0; i < records.length; i++) {
         if (order.compare(key, keyOf.apply(records[i])) == 0)
            return i;
      }
      return -1;
   }

   // Both binary searches expect records sorted by this key and this comparator.
   public static <T, K> int binarySearchByKey(T[] records, K key, Function<? super T, ? extends K> keyOf,
                                               Comparator<? super K> order) {
      if (records == null || key == null)
         return -1;

      int low = 0;
      int high = records.length - 1;
      while (low <= high) {
         int mid = low + (high - low) / 2;
         int comparison = order.compare(key, keyOf.apply(records[mid]));
         if (comparison == 0)
            return mid;
         else if (comparison < 0)
            high = mid - 1;
         else
            low = mid + 1;
      }
      return -1;
   }

   public static <T, K> int recursiveBinarySearchByKey(T[] records, K key, Function<? super T, ? extends K> keyOf,
                                                        Comparator<? super K> order) {
      if (records == null || key == null)
         return -1;
      return recursiveBinarySearchByKey(records, key, keyOf, order, 0, records.length - 1);
   }

   private static <T, K> int recursiveBinarySearchByKey(T[] records, K key, Function<? super T, ? extends K> keyOf,
                                                         Comparator<? super K> order, int low, int high) {
      if (low > high)
         return -1;

      int mid = low + (high - low) / 2;
      int comparison = order.compare(key, keyOf.apply(records[mid]));
      if (comparison == 0)
         return mid;
      else if (comparison < 0)
         return recursiveBinarySearchByKey(records, key, keyOf, order, low, mid - 1);
      else
         return recursiveBinarySearchByKey(records, key, keyOf, order, mid + 1, high);
   }
}
