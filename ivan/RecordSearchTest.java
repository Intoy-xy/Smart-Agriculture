package ivan;

public class RecordSearchTest {
   private static int passed = 0;
   private static int failed = 0;
   
   public static void main(String[] args) {
      CropBatch[] arr = {
         new CropBatch("CAB-002", "Cabbage", 80, "2026-12-01", "P1"),
         new CropBatch("CRN-001", "Corn", 300, "2026-11-05", "P2"),
         new CropBatch("EGG-006", "Eggplant", 95, "2026-12-05", "P2"),
         new CropBatch("ONI-004", "Onion", 150, "2026-11-15", "P4"),
         new CropBatch("RIC-005", "Rice", 500, "2026-10-28", "P3"),
         new CropBatch("TOM-003", "Tomato", 120, "2026-11-20", "P1"),
         new CropBatch("TOM-007", "Tomato", 60, "2026-12-08", "P5")
      };
      CropBatch[] empty = {};
      CropBatch[] one = {arr[3]};
      
      String[] names = {"Sequential", "Iterative binary", "Recursive binary"};
      for(int alg = 0; alg < 3; alg++) {
         String n = names[alg];
         check(n + ": first element", search(alg, arr, "CAB-002") == 0);
         check(n + ": middle element", search(alg, arr, "ONI-004") == 3);
         check(n + ": last element", search(alg, arr, "TOM-007") == 6);
         check(n + ": missing, smaller than all", search(alg, arr, "AAA-000") == -1);
         check(n + ": missing, bigger than all", search(alg, arr, "ZZZ-999") == -1);
         check(n + ": missing, in between", search(alg, arr, "MMM-000") == -1);
         check(n + ": empty array", search(alg, empty, "CAB-002") == -1);
         check(n + ": one element found", search(alg, one, "ONI-004") == 0);
         check(n + ": one element missing", search(alg, one, "CAB-002") == -1);
         check(n + ": null id", search(alg, arr, null) == -1);
      }
      
      check("by crop: Tomato -> first one (index 5)", RecordSearch.sequentialSearchByCrop(arr, "tomato") == 5);
      check("by crop: missing", RecordSearch.sequentialSearchByCrop(arr, "Mango") == -1);
      
      CropBatch[] unsorted = {arr[5], arr[0], arr[4], arr[2]};
      RecordSorter.mergeSort(unsorted, RecordSorter.BY_ID);
      check("sort then binary search", RecordSearch.binarySearchById(unsorted, "RIC-005") == 2);
      
      System.out.println("\nPassed: " + passed + "  Failed: " + failed);
   }
   
   private static int search(int alg, CropBatch[] arr, String id) {
      if(alg == 0)
         return RecordSearch.sequentialSearchById(arr, id);
      else if(alg == 1)
         return RecordSearch.binarySearchById(arr, id);
      else
         return RecordSearch.recursiveBinarySearchById(arr, id);
   }
   
   private static void check(String name, boolean condition) {
      if(condition) {
         System.out.println("PASS - " + name);
         passed++;
      }
      else {
         System.out.println("FAIL - " + name);
         failed++;
      }
   }
}
