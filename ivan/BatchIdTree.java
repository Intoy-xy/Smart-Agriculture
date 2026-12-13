package ivan;

public class BatchIdTree {

   private static class Node {
      CropBatch data;
      Node left;
      Node right;
      
      Node(CropBatch data) {
         this.data = data;
         this.left = null;
         this.right = null;
      }
   }
   
   private Node root;
   private int size;
   
   public int size() {
      return size;
   }
   
   public boolean isEmpty() {
      return root == null;
   }
   
   public boolean insert(CropBatch batch) {
      if(batch == null)
         throw new IllegalArgumentException("Please provide a batch.");
         
      if(search(batch.getId()) != null)
         return false;
         
      root = insert(root, batch);
      size++;
      return true;
   }
   
   private Node insert(Node node, CropBatch batch) {
      if(node == null)
         return new Node(batch);
         
      int cmp = batch.getId().compareTo(node.data.getId());
      if(cmp < 0)
         node.left = insert(node.left, batch);
      else
         node.right = insert(node.right, batch);
      return node;
   }
   
   public CropBatch search(String id) {
      if(id == null)
         return null;
         
      Node current = root;
      while(current != null) {
         int cmp = id.compareTo(current.data.getId());
         if(cmp == 0)
            return current.data;
         else if(cmp < 0)
            current = current.left;
         else
            current = current.right;
      }
      return null;
   }
   
   public boolean delete(String id) {
      if(search(id) == null)
         return false;
         
      root = delete(root, id);
      size--;
      return true;
   }
   
   private Node delete(Node node, String id) {
      if(node == null)
         return null;
         
      int cmp = id.compareTo(node.data.getId());
      if(cmp < 0) {
         node.left = delete(node.left, id);
      }
      else if(cmp > 0) {
         node.right = delete(node.right, id);
      }
      else {
         if(node.left == null)
            return node.right;
         if(node.right == null)
            return node.left;
            
         Node successor = node.right;
         while(successor.left != null) {
            successor = successor.left;
         }
         node.data = successor.data;
         node.right = delete(node.right, successor.data.getId());
      }
      return node;
   }
   
   public CropBatch[] toSortedArray() {
      CropBatch[] arr = new CropBatch[size];
      fillInOrder(root, arr, new int[] {0});
      return arr;
   }
   
   private void fillInOrder(Node node, CropBatch[] arr, int[] index) {
      if(node == null)
         return;
      fillInOrder(node.left, arr, index);
      arr[index[0]] = node.data;
      index[0]++;
      fillInOrder(node.right, arr, index);
   }
   
   public int height() {
      return height(root);
   }
   
   private int height(Node node) {
      if(node == null)
         return 0;
      int leftH = height(node.left);
      int rightH = height(node.right);
      if(leftH > rightH)
         return leftH + 1;
      else
         return rightH + 1;
   }
   
   public void printInOrder() {
      if(root == null) {
         System.out.println("No batches in the tree.");
         return;
      }
      CropBatch[] arr = toSortedArray();
      for(int i = 0; i < arr.length; i++) {
         System.out.println((i + 1) + ". " + arr[i]);
      }
   }
}
