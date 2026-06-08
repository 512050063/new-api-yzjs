
package com.newapi.yzjs.service;

import com.newapi.yzjs.entity.MigrationHistory;

import java.util.List;
import java.util.Map;

public interface IMigrationService {

    MigrationResult migrateFromOptions(boolean incremental);

    MigrationResult migrateSingleModel(String modelName, boolean force);

    boolean validatePricingData();

    Map<String, DataDiff> compareOptionAndPricing();

    List<MigrationHistory> getMigrationHistory(String migrationType);

    List<MigrationHistory> getFailedMigrations(String migrationType);

    boolean rollbackMigration(Long migrationId);

    class MigrationResult {
        private int successCount;
        private int failCount;
        private int skipCount;
        private List<String> successModels;
        private List<String> failModels;
        private List<String> skipModels;
        private String errorMessage;

        public MigrationResult() {
            this.successCount = 0;
            this.failCount = 0;
            this.skipCount = 0;
            this.successModels = new java.util.ArrayList<>();
            this.failModels = new java.util.ArrayList<>();
            this.skipModels = new java.util.ArrayList<>();
        }

        public int getSuccessCount() { return successCount; }
        public void setSuccessCount(int successCount) { this.successCount = successCount; }
        public int getFailCount() { return failCount; }
        public void setFailCount(int failCount) { this.failCount = failCount; }
        public int getSkipCount() { return skipCount; }
        public void setSkipCount(int skipCount) { this.skipCount = skipCount; }
        public List<String> getSuccessModels() { return successModels; }
        public void setSuccessModels(List<String> successModels) { this.successModels = successModels; }
        public List<String> getFailModels() { return failModels; }
        public void setFailModels(List<String> failModels) { this.failModels = failModels; }
        public List<String> getSkipModels() { return skipModels; }
        public void setSkipModels(List<String> skipModels) { this.skipModels = skipModels; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

        public void addSuccess(String modelName) {
            successCount++;
            successModels.add(modelName);
        }

        public void addFail(String modelName) {
            failCount++;
            failModels.add(modelName);
        }

        public void addSkip(String modelName) {
            skipCount++;
            skipModels.add(modelName);
        }
    }

    class DataDiff {
        private String modelName;
        private boolean existsInOption;
        private boolean existsInPricing;
        private boolean dataChanged;
        private String optionData;
        private String pricingData;

        public DataDiff() {}

        public String getModelName() { return modelName; }
        public void setModelName(String modelName) { this.modelName = modelName; }
        public boolean isExistsInOption() { return existsInOption; }
        public void setExistsInOption(boolean existsInOption) { this.existsInOption = existsInOption; }
        public boolean isExistsInPricing() { return existsInPricing; }
        public void setExistsInPricing(boolean existsInPricing) { this.existsInPricing = existsInPricing; }
        public boolean isDataChanged() { return dataChanged; }
        public void setDataChanged(boolean dataChanged) { this.dataChanged = dataChanged; }
        public String getOptionData() { return optionData; }
        public void setOptionData(String optionData) { this.optionData = optionData; }
        public String getPricingData() { return pricingData; }
        public void setPricingData(String pricingData) { this.pricingData = pricingData; }
    }
}
