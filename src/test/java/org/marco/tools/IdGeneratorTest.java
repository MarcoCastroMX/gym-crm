package org.marco.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IdGeneratorTest {

    @Test
    void nextUserId_incrementsFromOne() {
        //Arrange
        IdGenerator idGenerator = new IdGenerator();

        //Act
        long first = idGenerator.nextUserId();
        long second = idGenerator.nextUserId();

        //Assert
        assertEquals(1L, first);
        assertEquals(2L, second);
        assertEquals(2L, idGenerator.getUserId());
    }

    @Test
    void nextTrainingId_incrementsFromOne() {
        //Arrange
        IdGenerator idGenerator = new IdGenerator();

        //Act
        long first = idGenerator.nextTrainingId();
        long second = idGenerator.nextTrainingId();

        //Assert
        assertEquals(1L, first);
        assertEquals(2L, second);
        assertEquals(2L, idGenerator.getTrainingId());
    }

    @Test
    void userAndTrainingIds_haveIndependentCounters() {
        //Arrange
        IdGenerator idGenerator = new IdGenerator();
        idGenerator.nextUserId();

        //Act
        long trainingId = idGenerator.nextTrainingId();
        long userId = idGenerator.nextUserId();

        //Assert
        assertEquals(1L, trainingId);
        assertEquals(2L, userId);
        assertEquals(1L, idGenerator.getTrainingId());
        assertEquals(2L, idGenerator.getUserId());
    }
}
