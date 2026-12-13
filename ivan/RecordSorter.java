package ivan;

public class RecordSorter {
   public static final String BY_ID = "id";
   public static final String BY_QUANTITY = "quantity";
   public static final String BY_DATE = "date";
   public static final String BY_CROP = "crop";
   
   public static int compare(CropBatch a, CropBatch b, String field) {
      if(field.equals(BY_QUANTITY))
         return Integer.compare(a.getQuantityKg(), b.getQuantityKg());
      else if(field.equals(BY_DATE)) {
         int cmp = a.getHarvestDate().compareTo(b.getHarvestDate());
         if(cmp == 0)
            return a.getId().compareTo(b.getId());
         return cmp;
      }
      else if(field.equals(BY_CROP))
         return a.getCropName().compareToIgnoreCase(b.getCropName());
      else if(field.equals(BY_ID))
         return a.getId().compareTo(b.getId());
      else
         throw new IllegalArgumentException("Please provide a valid sort field.");
   }
   
   private static void swap(CropBatch[] arr, int i, int j) {
      CropBatch temp = arr[i];
      arr[i] = arr[j];
      arr[j] = temp;
   }
   
   public static void bubbleSort(CropBatch[] arr, String field) {
      for(int pass = 0; pass < arr.length - 1; pass++) {
         boolean swapped = false;
         for(int j = 0; j < arr.length - 1 - pass; j++) {
            if(compare(arr[j], arr[j + 1], field) > 0) {
               swap(arr, j, j + 1);
               swapped = true;
            }
         }
         if(!swapped)
            break;
      }
   }
   
   public static void selectionSort(CropBatch[] arr, String field) {
      for(int i = 0; i < arr.length - 1; i++) {
         int minIndex = i;
         for(int j = i + 1; j < arr.length; j++) {
            if(compare(arr[j], arr[minIndex], field) < 0)
               minIndex = j;
         }
         if(minIndex != i)
            swap(arr, i, minIndex);
      }
   }
   
   public static void insertionSort(CropBatch[] arr, String field) {
      for(int i = 1; i < arr.length; i++) {
         CropBatch key = arr[i];
         int j = i - 1;
         while(j >= 0 && compare(arr[j], key, field) > 0) {
            arr[j + 1] = arr[j];
            j--;
         }
         arr[j + 1] = key;
      }
   }
   
   public static void mergeSort(CropBatch[] arr, String field) {
      if(arr.length < 2)
         return;
      CropBatch[] temp = new CropBatch[arr.length];
      mergeSort(arr, temp, 0, arr.length - 1, field);
   }
   
   private static void mergeSort(CropBatch[] arr, CropBatch[] temp, int left, int right, String field) {
      if(left >= right)
         return;
      int mid = (left + right) / 2;
      mergeSort(arr, temp, left, mid, field);
      mergeSort(arr, temp, mid + 1, right, field);
      merge(arr, temp, left, mid, right, field);
   }
   
   private static void merge(CropBatch[] arr, CropBatch[] temp, int left, int mid, int right, String field) {
      int i = left;
      int j = mid + 1;
      int k = left;
      
      while(i <= mid && j <= right) {
         if(compare(arr[i], arr[j], field) <= 0) {
            temp[k] = arr[i];
            i++;
         }
         else {
            temp[k] = arr[j];
            j++;
         }
         k++;
      }
      while(i <= mid) {
         temp[k] = arr[i];
         i++;
         k++;
      }
      while(j <= right) {
         temp[k] = arr[j];
         j++;
         k++;
      }
      for(int x = left; x <= right; x++) {
         arr[x] = temp[x];
      }
   }
   
   public static void quickSort(CropBatch[] arr, String field) {
      quickSort(arr, 0, arr.length - 1, field);
   }
   
   private static void quickSort(CropBatch[] arr, int low, int high, String field) {
      if(low >= high)
         return;
      int p = partition(arr, low, high, field);
      quickSort(arr, low, p - 1, field);
      quickSort(arr, p + 1, high, field);
   }
   
   private static int partition(CropBatch[] arr, int low, int high, String field) {
      int mid = (low + high) / 2;
      swap(arr, mid, high);
      CropBatch pivot = arr[high];
      int i = low - 1;
      for(int j = low; j < high; j++) {
         if(compare(arr[j], pivot, field) < 0) {
            i++;
            swap(arr, i, j);
         }
      }
      swap(arr, i + 1, high);
      return i + 1;
   }
   
   public static CropBatch[] copy(CropBatch[] arr) {
      CropBatch[] result = new CropBatch[arr.length];
      for(int i = 0; i < arr.length; i++) {
         result[i] = arr[i];
      }
      return result;
   }
   
   public static boolean isSorted(CropBatch[] arr, String field) {
      for(int i = 0; i < arr.length - 1; i++) {
         if(compare(arr[i], arr[i + 1], field) > 0)
            return false;
      }
      return true;
   }
}
