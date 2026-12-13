package ivan;

public class RecordSorterTest {
   private static int passed = 0;
   private static int failed = 0;
   private static final String[] NAMES = {"Bubble", "Selection", "Insertion", "Merge", "Quick"};
   
   public static void main(String[] args) {
      CropBatch a = new CropBatch("A-001", "Tomato", 50, "2026-12-01", "P1");
      CropBatch b = new CropBatch("B-002", "Corn", 120, "2026-11-15", "P2");
      CropBatch c = new CropBatch("C-003", "Rice", 300, "2026-10-20", "P3");
      CropBatch d = new CropBatch("D-004", "Onion", 120, "2026-12-05", "P1");
      CropBatch e = new CropBatch("E-005", "Cabbage", 10, "2026-09-30", "P4");
      
      for(int alg = 0; alg < 5; alg++) {
         String name = NAMES[alg];
         
         CropBatch[] empty = {};
         sort(alg, empty, RecordSorter.BY_ID);
         check(name + ": empty array", empty.length == 0);
         
         CropBatch[] one = {a};
         sort(alg, one, RecordSorter.BY_ID);
         check(name + ": one element", one[0] == a);
         
         CropBatch[] sorted = {a, b, c, d, e};
         sort(alg, sorted, RecordSorter.BY_ID);
         check(name + ": already sorted", ids(sorted).equals("A-001 B-002 C-003 D-004 E-005"));
         
         CropBatch[] reverse = {e, d, c, b, a};
         sort(alg, reverse, RecordSorter.BY_ID);
         check(name + ": reverse sorted", ids(reverse).equals("A-001 B-002 C-003 D-004 E-005"));
         
         CropBatch[] byQty = {c, d, a, e, b};
         sort(alg, byQty, RecordSorter.BY_QUANTITY);
         check(name + ": by quantity with duplicates", RecordSorter.isSorted(byQty, RecordSorter.BY_QUANTITY)
               && byQty[0] == e && byQty[4] == c);
         
         CropBatch[] byDate = {a, b, c, d, e};
         sort(alg, byDate, RecordSorter.BY_DATE);
         check(name + ": by date", ids(byDate).equals("E-005 C-003 B-002 A-001 D-004"));
         
         CropBatch f = new CropBatch("F-006", "Corn", 70, "2026-11-15", "P2");
         CropBatch[] dateTie = {f, d, b, a};
         sort(alg, dateTie, RecordSorter.BY_DATE);
         check(name + ": same date, smaller ID first", ids(dateTie).equals("B-002 F-006 A-001 D-004"));
         
         CropBatch[] byCrop = {a, b, c, d, e};
         sort(alg, byCrop, RecordSorter.BY_CROP);
         check(name + ": by crop", ids(byCrop).equals("E-005 B-002 D-004 C-003 A-001"));
         
         CropBatch[] big = SortBenchmark.makeData(500, 7);
         sort(alg, big, RecordSorter.BY_QUANTITY);
         check(name + ": 500 random by quantity", RecordSorter.isSorted(big, RecordSorter.BY_QUANTITY));
      }
      
      CropBatch[] stable = {b, d, a};
      RecordSorter.mergeSort(stable, RecordSorter.BY_QUANTITY);
      check("Merge is stable (B-002 before D-004)", stable[1] == b && stable[2] == d);
      
      try {
         RecordSorter.bubbleSort(new CropBatch[] {a, b}, "color");
         check("invalid field throws", false);
      }
      catch(IllegalArgumentException ex) {
         check("invalid field throws", true);
      }
      
      System.out.println("\nPassed: " + passed + "  Failed: " + failed);
   }
   
   private static void sort(int alg, CropBatch[] arr, String field) {
      if(alg == 0)
         RecordSorter.bubbleSort(arr, field);
      else if(alg == 1)
         RecordSorter.selectionSort(arr, field);
      else if(alg == 2)
         RecordSorter.insertionSort(arr, field);
      else if(alg == 3)
         RecordSorter.mergeSort(arr, field);
      else
         RecordSorter.quickSort(arr, field);
   }
   
   private static String ids(CropBatch[] arr) {
      String result = "";
      for(int i = 0; i < arr.length; i++) {
         if(i > 0)
            result += " ";
         result += arr[i].getId();
      }
      return result;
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
