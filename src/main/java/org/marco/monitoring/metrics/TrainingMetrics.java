package org.marco.monitoring.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class TrainingMetrics {

    private final Counter trainingsCreated;
    private final Timer getTraineesTraningList;

    public TrainingMetrics(MeterRegistry registry){
        this.trainingsCreated = registry.counter("gym.trainings.created");
        this.getTraineesTraningList = registry.timer("gym.trainee.training.history.duration");
    }

    public void recordTrainingCreated(){
        trainingsCreated.increment();
    }

    public <T> T timeTraineeTrainingHistory(Supplier<T> operation){
        return getTraineesTraningList.record(operation);
    }
}
