package ivan;

public class BatchIdTreeTest {
   private static int passed = 0;
   private static int failed = 0;
   
   public static void main(String[] args) {
      BatchIdTree tree = new BatchIdTree();
      check("empty: isEmpty", tree.isEmpty());
      check("empty: size 0", tree.size() == 0);
      check("empty: search returns null", tree.search("TOM-003") == null);
      check("empty: delete returns false", !tree.delete("TOM-003"));
      check("empty: height 0", tree.height() == 0);
      check("empty: toSortedArray length 0", tree.toSortedArray().length == 0);
      
      check("insert M-005", tree.insert(batch("M-005")));
      check("insert D-002", tree.insert(batch("D-002")));
      check("insert T-008", tree.insert(batch("T-008")));
      check("insert A-001", tree.insert(batch("A-001")));
      check("insert G-003", tree.insert(batch("G-003")));
      check("insert P-006", tree.insert(batch("P-006")));
      check("size 6", tree.size() == 6);
      check("height 3", tree.height() == 3);
      
      check("duplicate D-002 rejected", !tree.insert(batch("D-002")));
      check("size still 6", tree.size() == 6);
      
      check("search G-003 found", tree.search("G-003").getId().equals("G-003"));
      check("search root M-005 found", tree.search("M-005") != null);
      check("search Z-999 not found", tree.search("Z-999") == null);
      check("search null not found", tree.search(null) == null);
      
      check("inorder sorted", order(tree).equals("A-001 D-002 G-003 M-005 P-006 T-008"));
      
      check("delete leaf A-001", tree.delete("A-001"));
      check("after leaf", order(tree).equals("D-002 G-003 M-005 P-006 T-008"));
      
      check("delete one-child T-008", tree.delete("T-008"));
      check("after one-child", order(tree).equals("D-002 G-003 M-005 P-006"));
      
      tree.insert(batch("A-001"));
      check("delete two-child root M-005", tree.delete("M-005"));
      check("after root delete", order(tree).equals("A-001 D-002 G-003 P-006"));
      check("M-005 gone", tree.search("M-005") == null);
      check("size 4", tree.size() == 4);
      
      check("delete missing false", !tree.delete("Z-999"));
      
      tree.delete("A-001");
      tree.delete("D-002");
      tree.delete("G-003");
      tree.delete("P-006");
      check("all deleted: isEmpty", tree.isEmpty());
      check("all deleted: size 0", tree.size() == 0);
      
      BatchIdTree skewed = new BatchIdTree();
      skewed.insert(batch("A-001"));
      skewed.insert(batch("B-002"));
      skewed.insert(batch("C-003"));
      skewed.insert(batch("D-004"));
      check("sorted inserts: height 4 (worst case)", skewed.height() == 4);
      
      try {
         tree.insert(null);
         check("insert(null) throws", false);
      }
      catch(IllegalArgumentException e) {
         check("insert(null) throws", true);
      }
      
      System.out.println();
      skewed.printInOrder();
      tree.printInOrder();
      
      System.out.println("\nPassed: " + passed + "  Failed: " + failed);
   }
   
   private static CropBatch batch(String id) {
      return new CropBatch(id, "Tomato", 100, "2026-12-01", "P1");
   }
   
   private static String order(BatchIdTree tree) {
      CropBatch[] arr = tree.toSortedArray();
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
