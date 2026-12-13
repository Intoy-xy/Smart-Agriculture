package ivan;

public class RecordSearch {

   public static int sequentialSearchById(CropBatch[] arr, String id) {
      if(arr == null || id == null)
         return -1;
      for(int i = 0; i < arr.length; i++) {
         if(arr[i].getId().equals(id))
            return i;
      }
      return -1;
   }
   
   public static int sequentialSearchByCrop(CropBatch[] arr, String cropName) {
      if(arr == null || cropName == null)
         return -1;
      for(int i = 0; i < arr.length; i++) {
         if(arr[i].getCropName().equalsIgnoreCase(cropName))
            return i;
      }
      return -1;
   }
   
   public static int binarySearchById(CropBatch[] arr, String id) {
      if(arr == null || id == null)
         return -1;
         
      int low = 0;
      int high = arr.length - 1;
      while(low <= high) {
         int mid = low + (high - low) / 2;
         int cmp = id.compareTo(arr[mid].getId());
         if(cmp == 0)
            return mid;
         else if(cmp < 0)
            high = mid - 1;
         else
            low = mid + 1;
      }
      return -1;
   }
   
   public static int recursiveBinarySearchById(CropBatch[] arr, String id) {
      if(arr == null || id == null)
         return -1;
      return recursiveBinarySearchById(arr, id, 0, arr.length - 1);
   }
   
   private static int recursiveBinarySearchById(CropBatch[] arr, String id, int low, int high) {
      if(low > high)
         return -1;
         
      int mid = low + (high - low) / 2;
      int cmp = id.compareTo(arr[mid].getId());
      if(cmp == 0)
         return mid;
      else if(cmp < 0)
         return recursiveBinarySearchById(arr, id, low, mid - 1);
      else
         return recursiveBinarySearchById(arr, id, mid + 1, high);
   }
}
