package ivan;

import java.util.Random;

public class SortBenchmark {
   private static final int[] SIZES = {1000, 5000, 10000};
   private static final int RUNS = 5;
   private static final String FIELD = RecordSorter.BY_QUANTITY;
   
   public static void main(String[] args) {
      System.out.println("Sorting CropBatch by quantity. Average of " + RUNS + " runs (ms), after 1 warm-up.");
      
      runCondition("RANDOM input");
      runCondition("ALREADY SORTED input");
      runCondition("REVERSE SORTED input");
   }
   
   private static void runCondition(String condition) {
      System.out.println();
      System.out.println(condition);
      System.out.printf("%-8s %10s %10s %10s %10s %10s%n", "n", "Bubble", "Selection", "Insertion", "Merge", "Quick");
      
      for(int s = 0; s < SIZES.length; s++) {
         int n = SIZES[s];
         CropBatch[] original = makeData(n, 42);
         
         if(condition.startsWith("ALREADY")) {
            RecordSorter.mergeSort(original, FIELD);
         }
         else if(condition.startsWith("REVERSE")) {
            RecordSorter.mergeSort(original, FIELD);
            reverse(original);
         }
         
         System.out.printf("%-8d", n);
         for(int alg = 0; alg < 5; alg++) {
            System.out.printf(" %10.3f", timeSort(alg, original));
         }
         System.out.println();
      }
   }
   
   private static double timeSort(int alg, CropBatch[] original) {
      runSort(alg, RecordSorter.copy(original));
      
      long total = 0;
      for(int r = 0; r < RUNS; r++) {
         CropBatch[] data = RecordSorter.copy(original);
         long start = System.nanoTime();
         runSort(alg, data);
         long end = System.nanoTime();
         total += end - start;
         
         if(!RecordSorter.isSorted(data, FIELD))
            System.out.println("ERROR: sort " + alg + " did not sort!");
      }
      return total / (double) RUNS / 1_000_000.0;
   }
   
   private static void runSort(int alg, CropBatch[] data) {
      if(alg == 0)
         RecordSorter.bubbleSort(data, FIELD);
      else if(alg == 1)
         RecordSorter.selectionSort(data, FIELD);
      else if(alg == 2)
         RecordSorter.insertionSort(data, FIELD);
      else if(alg == 3)
         RecordSorter.mergeSort(data, FIELD);
      else
         RecordSorter.quickSort(data, FIELD);
   }
   
   public static CropBatch[] makeData(int n, long seed) {
      Random rand = new Random(seed);
      String[] crops = {"Tomato", "Corn", "Rice", "Cabbage", "Onion", "Eggplant"};
      CropBatch[] arr = new CropBatch[n];
      for(int i = 0; i < n; i++) {
         String id = "B-" + String.format("%05d", i);
         String crop = crops[rand.nextInt(crops.length)];
         int qty = rand.nextInt(1000) + 1;
         String date = "2026-" + String.format("%02d", rand.nextInt(12) + 1) + "-" + String.format("%02d", rand.nextInt(28) + 1);
         arr[i] = new CropBatch(id, crop, qty, date, "P" + (rand.nextInt(5) + 1));
      }
      return arr;
   }
   
   private static void reverse(CropBatch[] arr) {
      int i = 0;
      int j = arr.length - 1;
      while(i < j) {
         CropBatch temp = arr[i];
         arr[i] = arr[j];
         arr[j] = temp;
         i++;
         j--;
      }
   }
}
