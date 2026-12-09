package org.marco.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.trainingType.service.TrainingTypeService;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class GymDataInitializerTest {

    @Mock
    private TrainingTypeService trainingTypeService;

    @Test
    void init_delegatesCatalogLoadingToServiceOnce() {
        //Arrange
        GymDataInitializer initializer = new GymDataInitializer();
        initializer.setTrainingTypeService(trainingTypeService);

        //Act
        initializer.init();

        //Assert
        verify(trainingTypeService).loadTrainingTypes();
    }
}
