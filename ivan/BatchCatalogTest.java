package ivan;

public class BatchCatalogTest {
   private static int passed = 0;
   private static int failed = 0;
   
   public static void main(String[] args) {
      BatchCatalog catalog = new BatchCatalog();
      
      check("empty: isEmpty", catalog.isEmpty());
      check("empty: find returns null", catalog.findBatch("TOM-003") == null);
      check("empty: remove returns false", !catalog.removeBatch("TOM-003"));
      check("empty: history length 0", catalog.getHistory().length == 0);
      
      catalog.loadSampleData();
      check("sample: size 6", catalog.size() == 6);
      check("sample: history 6", catalog.getHistory().length == 6);
      check("find RIC-005", catalog.findBatch("RIC-005").getCropName().equals("Rice"));
      check("find missing returns null", catalog.findBatch("ZZZ-999") == null);
      
      CropBatch dup = new CropBatch("TOM-003", "Tomato", 1, "2026-12-01", "P9");
      check("duplicate rejected", !catalog.addBatch(dup));
      check("duplicate not logged", catalog.getHistory().length == 6);
      
      CropBatch[] sorted = catalog.getBatchesSortedById();
      check("sorted first CAB-002", sorted[0].getId().equals("CAB-002"));
      check("sorted last TOM-003", sorted[5].getId().equals("TOM-003"));
      
      check("history first TOM-003", catalog.getHistory()[0].getId().equals("TOM-003"));
      
      check("remove CRN-001", catalog.removeBatch("CRN-001"));
      check("after remove: size 5", catalog.size() == 5);
      check("after remove: find null", catalog.findBatch("CRN-001") == null);
      check("after remove: history still 6", catalog.getHistory().length == 6);
      check("remove again false", !catalog.removeBatch("CRN-001"));
      
      try {
         catalog.addBatch(null);
         check("addBatch(null) throws", false);
      }
      catch(IllegalArgumentException e) {
         check("addBatch(null) throws", true);
      }
      
      System.out.println("\nActive batches:");
      catalog.listBatches();
      System.out.println("\nHistory:");
      catalog.listHistory();
      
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
