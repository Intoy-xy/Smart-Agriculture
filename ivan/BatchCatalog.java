package ivan;

import java.util.List;

public class BatchCatalog {
   private BatchIdTree tree = new BatchIdTree();
   private BatchHistory history = new BatchHistory();
   
   public boolean addBatch(CropBatch batch) {
      if(batch == null)
         throw new IllegalArgumentException("Please provide a batch.");
         
      if(!tree.insert(batch))
         return false;
         
      history.add(batch);
      return true;
   }
   
   public CropBatch findBatch(String id) {
      return tree.search(id);
   }
   
   public boolean removeBatch(String id) {
      return tree.delete(id);
   }
   
   public int size() {
      return tree.size();
   }
   
   public boolean isEmpty() {
      return tree.isEmpty();
   }
   
   public CropBatch[] getBatchesSortedById() {
      return tree.toSortedArray();
   }
   
   public CropBatch[] getHistory() {
      return history.toArray();
   }

   public void recordEvent(String batchId, String event) {
      CropBatch batch = findBatch(batchId);
      if (batch == null || event == null || event.isBlank()) {
         throw new IllegalArgumentException("An existing batch and event are required.");
      }
      history.addEvent(batch, event);
   }

   public List<String> getEvents(String batchId) {
      return history.getEvents(batchId);
   }
   
   public void listBatches() {
      tree.printInOrder();
   }
   
   public void listHistory() {
      history.printAll();
   }
   
   public void loadSampleData() {
      addBatch(new CropBatch("TOM-003", "Tomato", 120, "2026-11-20", "P1"));
      addBatch(new CropBatch("CRN-001", "Corn", 300, "2026-11-05", "P2"));
      addBatch(new CropBatch("RIC-005", "Rice", 500, "2026-10-28", "P3"));
      addBatch(new CropBatch("CAB-002", "Cabbage", 80, "2026-12-01", "P1"));
      addBatch(new CropBatch("ONI-004", "Onion", 150, "2026-11-15", "P4"));
      addBatch(new CropBatch("EGG-006", "Eggplant", 95, "2026-12-05", "P2"));
   }
}
