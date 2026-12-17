package org.marco.monitoring.health;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.marco.trainingType.model.TrainingType;
import org.marco.trainingType.repository.TrainingTypeDao;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.health.contributor.Status;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingTypeCatalogHealthIndicatorTest {

    @Mock
    private TrainingTypeDao trainingTypeDao;

    @ParameterizedTest(name = "{0}")
    @MethodSource("catalogCases")
    void health_checksExactlyTheRequiredNames(
            String scenario, List<String> names, Status expectedStatus, String expectedDetail) {
        var indicator = new TrainingTypeCatalogHealthIndicator();
        indicator.setTrainingTypeDao(trainingTypeDao);
        when(trainingTypeDao.findAllTrainingTypes())
                .thenReturn(names.stream().map(TrainingType::new).toList());

        var health = indicator.health();

        assertEquals(expectedStatus, health.getStatus());
        assertEquals(expectedDetail, health.getDetails().get("trainingTypes"));
    }

    private static Stream<Arguments> catalogCases() {
        return Stream.of(
                Arguments.of("required types in a different order",
                        List.of("stretching", "yoga", "resistance", "fitness", "Zumba"),
                        Status.UP, "Training types list is correct"),
                Arguments.of("a required type replaced",
                        List.of("fitness", "boxing", "Zumba", "stretching", "resistance"),
                        Status.DOWN, "Training types list is modified"),
                Arguments.of("a duplicate replaces a required type",
                        List.of("fitness", "fitness", "Zumba", "stretching", "resistance"),
                        Status.DOWN, "Training types list is modified"),
                Arguments.of("an additional type",
                        List.of("fitness", "yoga", "Zumba", "stretching", "resistance", "boxing"),
                        Status.DOWN, "Training types size is incorrect"));
    }
}
