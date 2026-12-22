package org.marco.training.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.marco.GymFacade;
import org.marco.auth.JwtTestSupport;
import org.marco.training.dto.RegisterTrainingRequest;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {
    private static final Jwt JWT = JwtTestSupport.jwt("Ana.Lopez");

    @Mock
    private GymFacade facade;

    @InjectMocks
    private TrainingController controller;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = standaloneSetup(controller)
                .setCustomArgumentResolvers(JwtTestSupport.principal(JWT))
                .build();
    }

    @Test
    void createTraining_whenRequestIsValid_passesSubjectAndReturnsEmptyBody() throws Exception {
        //Arrange
        String request = """
                {
                    "traineeUsername": "Ana.Lopez",
                    "trainerUsername": "Luis.Perez",
                    "name": "Morning yoga",
                    "type": "Yoga",
                    "date": "2026-12-02",
                    "duration": 60
                }
                """;
        RegisterTrainingRequest expected = new RegisterTrainingRequest(
                "Ana.Lopez", "Luis.Perez", "Morning yoga", "Yoga", LocalDate.of(2026, 12, 2), 60);

        //Act
        MvcResult result = mvc.perform(post("/trainings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request)).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        assertEquals("", result.getResponse().getContentAsString());
        verify(facade).createTraining(JWT.getSubject(), expected);
    }

    @Test
    void createTraining_rejectsMalformedDateBeforeCallingFacade() throws Exception {
        //Arrange
        String request = """
                {
                    "traineeUsername": "Ana.Lopez",
                    "trainerUsername": "Luis.Perez",
                    "name": "Morning yoga",
                    "type": "Yoga",
                    "date": "bad-date",
                    "duration": 60
                }
                """;

        //Act
        var result = mvc.perform(post("/trainings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request)).andReturn();

        //Assert
        assertEquals(400, result.getResponse().getStatus());
        assertInstanceOf(HttpMessageNotReadableException.class, result.getResolvedException());
        verifyNoInteractions(facade);
    }

    @ParameterizedTest(name = "invalid field: {0}")
    @MethodSource("invalidRequests")
    void createTraining_rejectsInvalidFieldsBeforeCallingDependencies(String field, String request) throws Exception {
        //Arrange
        var postRequest = post("/trainings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request);

        //Act
        MvcResult result = mvc.perform(postRequest).andReturn();

        //Assert
        assertEquals(400, result.getResponse().getStatus());
        MethodArgumentNotValidException exception =
                assertInstanceOf(MethodArgumentNotValidException.class, result.getResolvedException());
        assertEquals(1, exception.getBindingResult().getFieldErrorCount(field));
        verifyNoInteractions(facade);
    }

    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("type", """
                        {
                            "traineeUsername": "Ana.Lopez",
                            "trainerUsername": "Luis.Perez",
                            "name": "Morning yoga",
                            "type": " ",
                            "date": "2026-12-02",
                            "duration": 60
                        }
                        """),
                Arguments.of("date", """
                        {
                            "traineeUsername": "Ana.Lopez",
                            "trainerUsername": "Luis.Perez",
                            "name": "Morning yoga",
                            "type": "Yoga",
                            "duration": 60
                        }
                        """),
                Arguments.of("duration", """
                        {
                            "traineeUsername": "Ana.Lopez",
                            "trainerUsername": "Luis.Perez",
                            "name": "Morning yoga",
                            "type": "Yoga",
                            "date": "2026-12-02",
                            "duration": null
                        }
                        """)
        );
    }
}
