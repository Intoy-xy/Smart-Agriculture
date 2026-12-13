package ivan;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class CropBatch {
   private String id;
   private String cropName;
   private int quantityKg;
   private String harvestDate;
   private String plotId;
   
   public CropBatch(String id, String cropName, int quantityKg, String harvestDate, String plotId) {
      if(id == null || id.isBlank())
         throw new IllegalArgumentException("Please provide an ID.");
         
      if(cropName == null || cropName.isBlank())
         throw new IllegalArgumentException("Please provide the cropName.");
         
      if(plotId == null || plotId.isBlank())
         throw new IllegalArgumentException("Please provide the plot ID.");
         
      if(quantityKg < 0) {
         throw new IllegalArgumentException("Quantity in KG cannot be negative.");
      }
      
      if(harvestDate == null || harvestDate.isBlank()) {
         throw new IllegalArgumentException("Please provide the harvest date.");       
      }
      
      try {
         LocalDate.parse(harvestDate);
      }
      catch(DateTimeParseException e) {
         throw new IllegalArgumentException("Date must be yyyy-MM-dd");
      }

      
      this.id = id;
      this.cropName = cropName;
      this.quantityKg = quantityKg; 
      this.harvestDate = harvestDate;
      this.plotId = plotId;
   }
    
   public String getId() {
      return id;
   }
   
   public String getCropName() {
      return cropName;
   }
   
   public int getQuantityKg() {
      return quantityKg;
   }
   
   public String getHarvestDate() {
      return harvestDate;
   }
   
   public String getPlotId() {
      return plotId;
   }
   
   @Override
   public String toString() {
      return id + " | " + cropName + " | " + quantityKg + "kg | " + harvestDate + " | " + plotId;
   }
}