package org.marco.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.trainingType.service.TrainingTypeService;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class GymDataInitializerTest {

    @Mock
    private TrainingTypeService trainingTypeService;

    @Test
    void run_delegatesCatalogLoadingToServiceOnce() {
        GymDataInitializer initializer = new GymDataInitializer(trainingTypeService);

        initializer.run(new DefaultApplicationArguments());

        verify(trainingTypeService).loadTrainingTypes();
    }
}
