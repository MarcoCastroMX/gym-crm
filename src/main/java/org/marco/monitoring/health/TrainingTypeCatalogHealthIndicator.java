package org.marco.monitoring.health;

import org.jspecify.annotations.Nullable;
import org.marco.trainingType.model.TrainingType;
import org.marco.trainingType.model.TrainingTypeCatalog;
import org.marco.trainingType.repository.TrainingTypeDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TrainingTypeCatalogHealthIndicator implements HealthIndicator {

    private TrainingTypeDao trainingTypeDao;

    @Override
    public @Nullable Health health() {
        List<TrainingType> list = trainingTypeDao.findAllTrainingTypes();
        if (list.size() != TrainingTypeCatalog.REQUIRED_NAMES.size()) {
            return Health.down().withDetail("trainingTypes", "Training types size is incorrect").build();
        }

        List<String> missingNames = new ArrayList<>(TrainingTypeCatalog.REQUIRED_NAMES);
        for (TrainingType type : list) {
            missingNames.remove(type.getName());
        }

        if (!missingNames.isEmpty()) {
            return Health.down().withDetail("trainingTypes", "Training types list is modified").build();
        }
        return Health.up().withDetail("trainingTypes", "Training types list is correct").build();
    }

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao){
        this.trainingTypeDao = trainingTypeDao;
    }
}
