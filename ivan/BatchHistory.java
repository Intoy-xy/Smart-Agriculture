package ivan;

import java.util.ArrayList;
import java.util.List;

public class BatchHistory {

   private static class Node {
      CropBatch data;
      String event;
      Node next;
      
      Node(CropBatch data, String event) {
         this.data = data;
         this.event = event;
         this.next = null;
      }
   }
   
   private Node head;
   private Node tail;
   private int size;
   
   public void add(CropBatch batch) {
      if(batch == null)
         throw new IllegalArgumentException("Please provide a batch.");
      addEvent(batch, "Registered at plot " + batch.getPlotId());
   }

   void addEvent(CropBatch batch, String event) {
      Node newNode = new Node(batch, event);
      
      if(head == null) {
         head = newNode;
         tail = newNode;
      }
      else {
         tail.next = newNode;
         tail = newNode;
      }
      size++;
   }

   List<String> getEvents(String batchId) {
      List<String> events = new ArrayList<>();
      for (Node current = head; current != null; current = current.next) {
         if (current.data.getId().equals(batchId)) {
            events.add(current.event);
         }
      }
      return events;
   }
   
   public int size() {
      return size;
   }
   
   public boolean isEmpty() {
      return size == 0;
   }
   
   public CropBatch get(int index) {
      if(index < 0 || index >= size)
         throw new IndexOutOfBoundsException("Invalid index: " + index);
         
      Node current = head;
      for(int i = 0; i < index; i++) {
         current = current.next;
      }
      return current.data;
   }
   
   public CropBatch findById(String id) {
      Node current = head;
      while(current != null) {
         if(current.data.getId().equals(id))
            return current.data;
         current = current.next;
      }
      return null;
   }
   
   public boolean removeById(String id) {
      if(head == null)
         return false;
         
      if(head.data.getId().equals(id)) {
         head = head.next;
         if(head == null)
            tail = null;
         size--;
         return true;
      }
      
      Node prev = head;
      Node current = head.next;
      while(current != null) {
         if(current.data.getId().equals(id)) {
            prev.next = current.next;
            if(current == tail)
               tail = prev;
            size--;
            return true;
         }
         prev = current;
         current = current.next;
      }
      return false;
   }
   
   public CropBatch[] toArray() {
      CropBatch[] arr = new CropBatch[size];
      Node current = head;
      int i = 0;
      while(current != null) {
         arr[i] = current.data;
         i++;
         current = current.next;
      }
      return arr;
   }
   
   public void printAll() {
      if(head == null) {
         System.out.println("No batch history.");
         return;
      }
      
      Node current = head;
      int number = 1;
      while(current != null) {
         System.out.println(number + ". " + current.data);
         number++;
         current = current.next;
      }
   }
}
