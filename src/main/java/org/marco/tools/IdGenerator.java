package org.marco.tools;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class IdGenerator {
    private AtomicLong userId;
    private AtomicLong trainingId;

    public IdGenerator(){
        this.userId = new AtomicLong(0);
        this.trainingId = new AtomicLong(0);
    }

    public long nextUserId(){
        return userId.incrementAndGet();
    }

    public long nextTrainingId(){
        return trainingId.incrementAndGet();
    }

    public long getUserId() {
        return userId.get();
    }

    public void setUserId(AtomicLong userId) {
        this.userId = userId;
    }

    public long getTrainingId() {
        return trainingId.get();
    }

    public void setTrainingId(AtomicLong trainingId) {
        this.trainingId = trainingId;
    }
}
