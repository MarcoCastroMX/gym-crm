package org.marco.trainer.controller;

import org.marco.user.dto.CreatedUser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.marco.GymFacade;
import org.marco.auth.JwtTestSupport;
import org.marco.exception.AuthorizationException;
import org.marco.exception.GlobalExcepcionHandler;
import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.dto.TrainerAndRelationsDTO;
import org.marco.trainer.dto.UpdateTrainerRequest;
import org.marco.trainer.model.Trainer;
import org.marco.training.model.Training;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.model.User;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {
    private static final String TARGET_USERNAME = "Luis.Perez";
    private static final String PROFILE_URL = "/trainers/" + TARGET_USERNAME;
    private static final Jwt JWT = JwtTestSupport.jwt(TARGET_USERNAME);
    private static final LocalDate TRAINING_DATE = LocalDate.of(2026, 12, 2);
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Mock
    private GymFacade facade;

    @InjectMocks
    private TrainerController controller;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = standaloneSetup(controller)
                .setCustomArgumentResolvers(JwtTestSupport.principal(JWT))
                .setControllerAdvice(new GlobalExcepcionHandler())
                .build();
    }

    @Test
    void registerTrainer_returnsGeneratedCredentialsAndLocation() throws Exception {
        //Arrange
        String body = """
                {"firstName":"Luis","lastName":"Perez","specialization":"Yoga"}
                """;
        CreatedUser created = new CreatedUser(
                new User("Luis", "Perez", "Luis.Perez1", "stored-hash"), "GeneratedPass01");
        when(facade.createTrainer("Luis", "Perez", "Yoga")).thenReturn(created);

        //Act
        MvcResult result = mvc.perform(post("/trainers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn();

        //Assert
        assertEquals(201, result.getResponse().getStatus());
        assertEquals("http://localhost/trainers/Luis.Perez1",
                result.getResponse().getHeader(HttpHeaders.LOCATION));
        assertEquals(JSON.readTree("""
                {"username":"Luis.Perez1","password":"GeneratedPass01"}
                """), responseBody(result));
        verify(facade).createTrainer("Luis", "Perez", "Yoga");
    }

    @Test
    void getTrainer_returnsProfileWithAssignedTrainee() throws Exception {
        //Arrange
        Trainer trainer = trainer();
        when(facade.getTrainerProfile(JWT.getSubject(), TARGET_USERNAME))
                .thenReturn(profileWithAssignedTrainee(trainer));

        //Act
        MvcResult result = mvc.perform(get(PROFILE_URL)).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        JsonNode body = responseBody(result);
        assertEquals(JSON.readTree("""
                {
                    "firstName":"Luis",
                    "lastName":"Perez",
                    "specializacion":{"id":null,"name":"Yoga"},
                    "isActive":true,
                    "trainees":[{"username":"Ana.Lopez","firstName":"Ana","lastName":"Lopez"}]
                }
                """), body);
        assertFalse(body.has("password"));
        verify(facade).getTrainerProfile(JWT.getSubject(), TARGET_USERNAME);
    }

    @Test
    void updateTrainer_passesParsedRequestAndReturnsSpecializationFromFacade() throws Exception {
        //Arrange
        String body = """
                {"firstName":"Luis Manuel","lastName":"Perez","specialization":{"name":"Boxing"},"isActive":false}
                """;
        User user = new User("Luis Manuel", "Perez", TARGET_USERNAME, "ExistingPass01");
        user.setActive(false);
        Trainer updated = new Trainer(user, new TrainingType("Yoga"));
        when(facade.updateTrainerProfile(eq(JWT),
                eq(TARGET_USERNAME), any(UpdateTrainerRequest.class)))
                .thenReturn(profileWithAssignedTrainee(updated));

        //Act
        MvcResult result = mvc.perform(put(PROFILE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        assertEquals(JSON.readTree("""
                {
                    "username":"Luis.Perez",
                    "firstName":"Luis Manuel",
                    "lastName":"Perez",
                    "specialization":{"id":null,"name":"Yoga"},
                    "isActive":false,
                    "trainees":[{"username":"Ana.Lopez","firstName":"Ana","lastName":"Lopez"}]
                }
                """), responseBody(result));

        ArgumentCaptor<UpdateTrainerRequest> requestCaptor = ArgumentCaptor.forClass(UpdateTrainerRequest.class);
        verify(facade).updateTrainerProfile(eq(JWT),
                eq(TARGET_USERNAME), requestCaptor.capture());
        UpdateTrainerRequest sent = requestCaptor.getValue();
        assertEquals("Luis Manuel", sent.firstName());
        assertEquals("Perez", sent.lastName());
        assertEquals("Boxing", sent.specialization().getName());
        assertEquals(Boolean.FALSE, sent.isActive());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("trainingFilters")
    void getTrainingsFromTrainer_passesFiltersAndMapsTraining(
            String scenario, String from, String to, String traineeName) throws Exception {
        //Arrange
        Trainer trainer = trainer();
        Training training = new Training(trainee(), trainer, "Morning yoga",
                trainer.getSpecialization(), TRAINING_DATE, 60);
        when(facade.getTrainersTrainingList(JWT.getSubject(), TARGET_USERNAME,
                from, to, traineeName)).thenReturn(List.of(training));
        MockHttpServletRequestBuilder request = get(PROFILE_URL + "/trainings");
        if (from != null) {
            request.param("from", from).param("to", to).param("traineeName", traineeName);
        }

        //Act
        MvcResult result = mvc.perform(request).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        assertEquals(JSON.readTree("""
                [{"name":"Morning yoga","date":"2026-12-02","type":{"id":null,"name":"Yoga"},"duration":60,"trainee":"Ana Lopez"}]
                """), responseBody(result));
        verify(facade).getTrainersTrainingList(JWT.getSubject(), TARGET_USERNAME,
                from, to, traineeName);
    }

    @Test
    void getTrainingsFromTrainer_returnsEmptyListWhenNoTrainingMatches() throws Exception {
        when(facade.getTrainersTrainingList(JWT.getSubject(), TARGET_USERNAME, null, null, null))
                .thenReturn(List.of());

        MvcResult result = mvc.perform(get(PROFILE_URL + "/trainings")).andReturn();

        assertEquals(200, result.getResponse().getStatus());
        assertEquals(JSON.readTree("[]"), responseBody(result));
    }

    @Test
    void getTrainer_returnsForbiddenForAnotherTrainer() throws Exception {
        String detail = "You are not allowed to access this profile.";
        when(facade.getTrainerProfile(JWT.getSubject(), "Other.Trainer"))
                .thenThrow(new AuthorizationException(detail));

        MvcResult result = mvc.perform(get("/trainers/Other.Trainer")).andReturn();

        assertEquals(403, result.getResponse().getStatus());
        assertEquals(MediaType.APPLICATION_PROBLEM_JSON_VALUE, result.getResponse().getContentType());
        assertEquals(detail, responseBody(result).path("detail").stringValue());
    }

    private static Stream<Arguments> trainingFilters() {
        return Stream.of(
                Arguments.of("all filters", "2026-12-01", "2026-12-31", "Ana Lopez"),
                Arguments.of("no filters", null, null, null)
        );
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void changeActiveStatus_passesRequestedStatusAndReturnsEmptyBody(boolean isActive) throws Exception {
        //Arrange
        String body = """
                {"isActive":%s}
                """.formatted(isActive);

        //Act
        MvcResult result = mvc.perform(patch(PROFILE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        assertEquals("", result.getResponse().getContentAsString());
        verify(facade).changeActiveStatusOfTrainer(JWT,
                TARGET_USERNAME, isActive);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void invalidBody_returnsBadRequestBeforeCallingDependencies(
            String scenario, HttpMethod method, String url, String body, String invalidField) throws Exception {
        //Arrange
        MockHttpServletRequestBuilder request = request(method, url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);

        //Act
        MvcResult result = mvc.perform(request).andReturn();

        //Assert
        assertEquals(400, result.getResponse().getStatus());
        MethodArgumentNotValidException exception =
                assertInstanceOf(MethodArgumentNotValidException.class, result.getResolvedException());
        assertEquals(1, exception.getBindingResult().getFieldErrorCount(invalidField));
        verifyNoInteractions(facade);
    }

    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("blank registration first name", HttpMethod.POST, "/trainers",
                        "{\"firstName\":\" \",\"lastName\":\"Perez\",\"specialization\":\"Yoga\"}", "firstName"),
                Arguments.of("blank registration specialization", HttpMethod.POST, "/trainers",
                        "{\"firstName\":\"Luis\",\"lastName\":\"Perez\",\"specialization\":\" \"}", "specialization"),
                Arguments.of("blank update last name", HttpMethod.PUT, PROFILE_URL,
                        "{\"firstName\":\"Luis\",\"lastName\":\" \",\"isActive\":true}", "lastName"),
                Arguments.of("missing update status", HttpMethod.PUT, PROFILE_URL,
                        "{\"firstName\":\"Luis\",\"lastName\":\"Perez\"}", "isActive"),
                Arguments.of("null patch status", HttpMethod.PATCH, PROFILE_URL, "{\"isActive\":null}", "isActive")
        );
    }

    private static TrainerAndRelationsDTO profileWithAssignedTrainee(Trainer trainer) {
        return new TrainerAndRelationsDTO(trainer, List.of(new Trainee2Trainer(trainee(), trainer)));
    }

    private static Trainer trainer() {
        return new Trainer(new User("Luis", "Perez", TARGET_USERNAME, "ExistingPass01"), new TrainingType("Yoga"));
    }

    private static Trainee trainee() {
        return new Trainee(new User("Ana", "Lopez", "Ana.Lopez", "TraineePass01"),
                LocalDate.of(2000, 5, 12), "Guadalajara");
    }

    private static JsonNode responseBody(MvcResult result) throws Exception {
        return JSON.readTree(result.getResponse().getContentAsString());
    }
}
