package ivan;

public class BatchHistoryTest {
   private static int passed = 0;
   private static int failed = 0;
   
   public static void main(String[] args) {
      CropBatch a = new CropBatch("TOM-001", "Tomato", 120, "2026-12-01", "P1");
      CropBatch b = new CropBatch("CRN-002", "Corn", 80, "2026-12-02", "P2");
      CropBatch c = new CropBatch("RIC-003", "Rice", 200, "2026-12-03", "P3");
      
      BatchHistory list = new BatchHistory();
      check("empty: size is 0", list.size() == 0);
      check("empty: isEmpty", list.isEmpty());
      check("empty: findById returns null", list.findById("X") == null);
      check("empty: removeById returns false", !list.removeById("X"));
      check("empty: toArray length 0", list.toArray().length == 0);
      
      list.add(a);
      list.add(b);
      list.add(c);
      check("add 3: size is 3", list.size() == 3);
      check("get(0) is TOM-001", list.get(0) == a);
      check("get(2) is RIC-003", list.get(2) == c);
      check("findById CRN-002", list.findById("CRN-002") == b);
      check("findById missing returns null", list.findById("ZZZ-999") == null);
      check("toArray keeps order", list.toArray()[1] == b);
      
      try {
         list.get(3);
         check("get(3) throws", false);
      }
      catch(IndexOutOfBoundsException e) {
         check("get(3) throws", true);
      }
      try {
         list.get(-1);
         check("get(-1) throws", false);
      }
      catch(IndexOutOfBoundsException e) {
         check("get(-1) throws", true);
      }
      
      check("remove middle CRN-002", list.removeById("CRN-002"));
      check("after middle: size 2", list.size() == 2);
      check("after middle: get(1) is RIC-003", list.get(1) == c);
      
      check("remove tail RIC-003", list.removeById("RIC-003"));
      list.add(b);
      check("add after tail removal: get(1) is CRN-002", list.get(1) == b);
      
      check("remove head TOM-001", list.removeById("TOM-001"));
      check("after head: get(0) is CRN-002", list.get(0) == b);
      
      check("remove only node", list.removeById("CRN-002"));
      check("now empty", list.isEmpty());
      list.add(c);
      check("add after empty: get(0) is RIC-003", list.get(0) == c);
      check("add after empty: size 1", list.size() == 1);
      
      check("remove missing returns false", !list.removeById("ZZZ-999"));
      
      try {
         list.add(null);
         check("add(null) throws", false);
      }
      catch(IllegalArgumentException e) {
         check("add(null) throws", true);
      }
      
      System.out.println();
      list.printAll();
      new BatchHistory().printAll();
      
      System.out.println("\nPassed: " + passed + "  Failed: " + failed);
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
