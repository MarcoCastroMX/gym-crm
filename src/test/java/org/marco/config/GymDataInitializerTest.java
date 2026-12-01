package org.marco.config;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.marco.GymFacade;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
public class GymDataInitializerTest {

    @Mock
    private GymFacade gymFacade;

    @InjectMocks
    private GymDataInitializer gymDataInitializar;

    @TempDir
    Path tempDir;

    @Test
    void init_whenCsvContainsValidProfile_createsProfiles(){
        //Arrange
        gymDataInitializar.setInitializeFileRoute("src/test/resources/gym-data-valid.csv");

        //Act
        gymDataInitializar.init();

        //Assert
        verify(gymFacade).createTrainee("Ana","Lopez","2000-05-17","Guadalajara");
        verify(gymFacade).createTrainee("Diego","Ruiz","1998-09-23","Zapopan");
        verify(gymFacade).createTrainer("Ana","Lopez","Cardio");
        verify(gymFacade).createTrainer("Laura","Vega","Strength");
        verify(gymFacade).createTraining("Ana.Lopez","Laura.Vega","Initial Strength","Strength","2026-11-27",45);
        verify(gymFacade).createTraining("Diego.Ruiz","Ana.Lopez1","Cardio intense","Cardio","2026-11-28",30);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "TRAINEE,Ana,Lopez,2000-05-17",
            "TRAINEE,Ana,Lopez,2000-05-17,Guadalajara,extra column",
            "TRAINER,Laura,Vega",
            "TRAINER,Laura,Vega,Strength,extra column",
            "TRAINING,Ana.Lopez,Laura.Vega,Initial Strength,Strength,2026-11-27",
            "TRAINING,Ana.Lopez,Laura.Vega,Initial Strength,Strength,2026-11-27,45,extra column"})
    void init_whenTypeExistsButSizeIsInvalid_throwsRuntimeException(String line) throws IOException {
        //Arrange
        Path csv = tempDir.resolve("gym-data.csv");
        Files.writeString(csv,line);
        gymDataInitializar.setInitializeFileRoute(csv.toString());

        //Act + Assert
        Assertions.assertThrows(RuntimeException.class, gymDataInitializar::init);
        verifyNoInteractions(gymFacade);
    }

    @Test
    void init_whenTypeIsInvalid_throwsRuntimeException() throws IOException {
        //Arrange
        Path csv = tempDir.resolve("gym-data.csv");
        Files.writeString(csv,"SELLER,Marco,Antonio");
        gymDataInitializar.setInitializeFileRoute(csv.toString());

        //Act + Assert
        Assertions.assertThrows(RuntimeException.class, gymDataInitializar::init);
        verifyNoInteractions(gymFacade);
    }

    @Test
    void init_whenFileNotExist_throwsIllegalStateException(){
        //Arrange
        gymDataInitializar.setInitializeFileRoute(tempDir.resolve("ghost.csv").toString());

        //Act + Assert
        Assertions.assertThrows(IllegalStateException.class, gymDataInitializar::init);
        verifyNoInteractions(gymFacade);
    }
}
