package org.marco.exception;

import org.marco.auth.JwtTestSupport;
import org.marco.trainingType.service.TrainingTypeService;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.GymFacade;
import org.marco.trainee.controller.TraineeController;
import org.marco.training.controller.TrainingController;
import org.marco.trainingType.controller.TrainingTypeController;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class GlobalExcepcionHandlerTest {
    private static final String TRAINEE = "Ana.Lopez";
    private static final String TRAINER = "Luis.Perez";
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Mock
    private GymFacade facade;

    @Mock
    private TrainingTypeService trainingTypeService;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        TraineeController traineeController = new TraineeController();
        traineeController.setGymFacade(facade);
        TrainingController trainingController = new TrainingController();
        trainingController.setGymFacade(facade);
        TrainingTypeController trainingTypeController = new TrainingTypeController();
        trainingTypeController.setTrainingTypeService(trainingTypeService);
        mvc = standaloneSetup(traineeController, trainingController, trainingTypeController)
                .setCustomArgumentResolvers(JwtTestSupport.principal(JwtTestSupport.jwt(TRAINEE)))
                .setControllerAdvice(new GlobalExcepcionHandler()).build();
    }

    @Test
    void invalidDateRange_returnsBadRequest() throws Exception {
        //Arrange
        String from = "2026-12-31";
        String to = "2026-12-01";
        String detail = "The from date must not be after the to date";
        when(facade.getTraineesTrainingList(TRAINEE, TRAINEE, from, to, null, null))
                .thenThrow(new IllegalArgumentException(detail));

        //Act
        MvcResult result = mvc.perform(get("/trainees/{username}/trainings", TRAINEE)
                .param("from", from).param("to", to)).andReturn();

        //Assert
        assertEquals(detail, assertProblem(result, 400, "Bad Request").path("detail").stringValue());
    }

    @Test
    void trainingByAnotherAccount_returnsForbidden() throws Exception {
        String detail = "You are not allowed to create this training.";
        when(facade.createTraining(eq(TRAINEE), any())).thenThrow(new AuthorizationException(detail));

        MvcResult result = mvc.perform(post("/trainings").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"traineeUsername":"Other.Trainee","trainerUsername":"Luis.Perez",
                         "name":"Morning yoga","type":"yoga","date":"2026-12-02","duration":60}
                        """)).andReturn();

        assertEquals(detail, assertProblem(result, 403, "Forbidden").path("detail").stringValue());
        assertEquals(detail, result.getRequest().getAttribute("errorDetail"));
    }

    @Test
    void otherTrainee_returnsForbidden() throws Exception {
        String detail = "You are not allowed to access this profile.";
        when(facade.getTraineeProfile(TRAINEE, "Other.Trainee"))
                .thenThrow(new AuthorizationException(detail));

        MvcResult result = mvc.perform(get("/trainees/Other.Trainee")).andReturn();

        assertEquals(detail, assertProblem(result, 403, "Forbidden").path("detail").stringValue());
        assertEquals(detail, result.getRequest().getAttribute("errorDetail"));
    }

    @Test
    void missingTrainee_returnsNotFound() throws Exception {
        //Arrange
        when(facade.getTraineeProfile(TRAINEE, TRAINEE))
                .thenThrow(new EntityNotFoundException("Trainee"));

        //Act
        MvcResult result = mvc.perform(get("/trainees/{username}", TRAINEE)).andReturn();

        //Assert
        assertEquals("Trainee not found", assertProblem(result, 404, "Not Found").path("detail").stringValue());
    }

    @Test
    void inactiveTrainer_returnsConflict() throws Exception {
        //Arrange
        when(facade.updateTrainersList(TRAINEE, TRAINEE, List.of(TRAINER)))
                .thenThrow(new InactiveTrainerException(TRAINER));

        //Act
        MvcResult result = mvc.perform(put("/trainees/{username}/trainers", TRAINEE)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"usernames":["Luis.Perez"]}
                        """)).andReturn();

        //Assert
        assertEquals("Trainer Luis.Perez is not available for trainings",
                assertProblem(result, 409, "Conflict").path("detail").stringValue());
    }

    @Test
    void unexpectedFailure_returnsGenericInternalServerError() throws Exception {
        //Arrange
        String privateMessage = "Internal database details";
        when(trainingTypeService.getAllTrainingTypes()).thenThrow(new IllegalStateException(privateMessage));

        //Act
        MvcResult result = mvc.perform(get("/types")).andReturn();

        //Assert
        assertEquals("An unexpected error occurred",
                assertProblem(result, 500, "Internal Server Error").path("detail").stringValue());
        assertFalse(result.getResponse().getContentAsString().contains(privateMessage));
    }

    @Test
    void invalidRequestFields_returnFieldNamesAndMessages() throws Exception {
        //Arrange
        String body = """
                {"traineeUsername":"Ana.Lopez","trainerUsername":"Luis.Perez",
                 "name":"Morning yoga","type":" ","date":"2026-12-02","duration":60}
                """;

        //Act
        MvcResult result = mvc.perform(post("/trainings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn();

        //Assert
        JsonNode problem = assertProblem(result, 400, "Bad Request");
        assertEquals("Request validation failed", problem.path("detail").stringValue());
        assertEquals(JSON.readTree("""
                [{"field":"type","message":"Training type must not be blank"}]
                """), problem.path("errors"));
        verifyNoInteractions(facade);
    }

    @Test
    void unreadableBody_returnsGenericBadRequestWithoutFieldErrors() throws Exception {
        //Arrange
        String body = "{\"name\":";

        //Act
        MvcResult result = mvc.perform(post("/trainings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn();

        //Assert
        JsonNode problem = assertProblem(result, 400, "Bad Request");
        assertEquals("Request body is missing or unreadable", problem.path("detail").stringValue());
        assertFalse(problem.has("errors"));
        verifyNoInteractions(facade);
    }

    @Test
    void unsupportedMethod_preservesAllowHeader() throws Exception {
        //Arrange
        var request = get("/trainings");

        //Act
        MvcResult result = mvc.perform(request).andReturn();

        //Assert
        assertProblem(result, 405, "Method Not Allowed");
        var headers = new HttpHeaders();
        headers.add(HttpHeaders.ALLOW, result.getResponse().getHeader(HttpHeaders.ALLOW));
        assertTrue(headers.getAllow().contains(HttpMethod.POST));
        verifyNoInteractions(facade);
    }

    private static JsonNode assertProblem(MvcResult result, int status, String title) throws Exception {
        assertEquals(status, result.getResponse().getStatus());
        assertTrue(MediaType.APPLICATION_PROBLEM_JSON.isCompatibleWith(
                MediaType.parseMediaType(result.getResponse().getContentType())));
        JsonNode problem = JSON.readTree(result.getResponse().getContentAsString());
        assertEquals(status, problem.path("status").intValue());
        assertEquals(title, problem.path("title").stringValue());
        return problem;
    }
}
