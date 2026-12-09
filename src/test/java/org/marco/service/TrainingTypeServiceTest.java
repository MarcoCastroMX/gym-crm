package org.marco.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.trainingType.model.TrainingType;
import org.marco.trainingType.repository.TrainingTypeDao;
import org.marco.trainingType.service.TrainingTypeService;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingTypeServiceTest {

    private static final Set<String> EXPECTED_NAMES =
            Set.of("fitness", "yoga", "Zumba", "stretching", "resistance");

    @Mock
    private TrainingTypeDao trainingTypeDao;

    @InjectMocks
    private TrainingTypeService trainingTypeService;

    @Test
    void loadTrainingTypes_whenCatalogIsEmpty_insertsAllTypes() {
        //Arrange
        for (String name : EXPECTED_NAMES) {
            when(trainingTypeDao.findTrainingTypeByName(name)).thenReturn(Optional.empty());
        }

        //Act
        trainingTypeService.loadTrainingTypes();

        //Assert
        ArgumentCaptor<TrainingType> captor = ArgumentCaptor.forClass(TrainingType.class);
        verify(trainingTypeDao, times(5)).createTrainingType(captor.capture());
        Set<String> insertedNames = captor.getAllValues().stream()
                .map(TrainingType::getName)
                .collect(Collectors.toSet());
        assertEquals(EXPECTED_NAMES, insertedNames);
    }

    @Test
    void loadTrainingTypes_whenCatalogIsComplete_insertsNothing() {
        //Arrange
        for (String name : EXPECTED_NAMES) {
            when(trainingTypeDao.findTrainingTypeByName(name))
                    .thenReturn(Optional.of(new TrainingType(name)));
        }

        //Act
        trainingTypeService.loadTrainingTypes();

        //Assert
        for (String name : EXPECTED_NAMES) {
            verify(trainingTypeDao).findTrainingTypeByName(name);
        }
        verify(trainingTypeDao, never()).createTrainingType(any());
    }

    @Test
    void loadTrainingTypes_whenCatalogIsPartial_insertsOnlyMissingTypes() {
        //Arrange
        Set<String> missingNames = Set.of("yoga", "stretching", "resistance");
        when(trainingTypeDao.findTrainingTypeByName("fitness"))
                .thenReturn(Optional.of(new TrainingType("fitness")));
        when(trainingTypeDao.findTrainingTypeByName("Zumba"))
                .thenReturn(Optional.of(new TrainingType("Zumba")));
        for (String name : missingNames) {
            when(trainingTypeDao.findTrainingTypeByName(name)).thenReturn(Optional.empty());
        }

        //Act
        trainingTypeService.loadTrainingTypes();

        //Assert
        ArgumentCaptor<TrainingType> captor = ArgumentCaptor.forClass(TrainingType.class);
        verify(trainingTypeDao, times(3)).createTrainingType(captor.capture());
        Set<String> insertedNames = captor.getAllValues().stream()
                .map(TrainingType::getName)
                .collect(Collectors.toSet());
        assertEquals(missingNames, insertedNames);
    }
}
