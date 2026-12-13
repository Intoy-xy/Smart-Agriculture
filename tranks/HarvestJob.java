package tranks;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class HarvestJob {
    private final String batchId;
    private final String plotId;
    private final LocalDate harvestDate;

    public HarvestJob(String batchId, String plotId, String harvestDate) {
        if (batchId == null || batchId.isBlank() || plotId == null || plotId.isBlank()) {
            throw new IllegalArgumentException("Batch ID and plot ID are required.");
        }
        if (harvestDate == null || harvestDate.isBlank()) {
            throw new IllegalArgumentException("Harvest date is required.");
        }
        try {
            this.harvestDate = LocalDate.parse(harvestDate);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date must be yyyy-MM-dd.");
        }
        this.batchId = batchId;
        this.plotId = plotId;
    }

    public String getBatchId() {
        return batchId;
    }

    public String getPlotId() {
        return plotId;
    }

    public LocalDate getHarvestDate() {
        return harvestDate;
    }

    @Override
    public String toString() {
        return batchId + " | " + plotId + " | " + harvestDate;
    }
}
