package org.marco.trainee.controller;

import org.marco.auth.JwtTestSupport;
import org.marco.user.dto.CreatedUser;
import org.springframework.security.oauth2.jwt.Jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.marco.GymFacade;
import org.marco.trainee.dto.TraineeAndRelationsDTO;
import org.marco.trainee.dto.UpdateTraineeRequest;
import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.model.Trainer;
import org.marco.training.model.Training;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.model.User;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {
    private static final String TARGET_USERNAME = "Ana.Lopez";
    private static final String PROFILE_URL = "/trainees/" + TARGET_USERNAME;
    private static final Jwt JWT = JwtTestSupport.jwt(TARGET_USERNAME);
    private static final LocalDate BIRTH_DATE = LocalDate.of(2000, 5, 12);
    private static final LocalDate TRAINING_DATE = LocalDate.of(2026, 12, 2);
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Mock
    private GymFacade facade;

    @InjectMocks
    private TraineeController controller;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = standaloneSetup(controller).setCustomArgumentResolvers(JwtTestSupport.principal(JWT)).build();
    }

    @Test
    void registerTrainee_returnsGeneratedCredentialsAndLocation() throws Exception {
        //Arrange
        String body = """
                {"firstName":"Ana","lastName":"Lopez","dateOfBirth":"2000-05-12","address":"Guadalajara"}
                """;
        CreatedUser created = new CreatedUser(
                new User("Ana", "Lopez", "Ana.Lopez1", "stored-hash"), "GeneratedPass01");
        when(facade.createTrainee("Ana", "Lopez", "2000-05-12", "Guadalajara")).thenReturn(created);

        //Act
        MvcResult result = mvc.perform(post("/trainees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn();

        //Assert
        assertEquals(201, result.getResponse().getStatus());
        assertEquals("http://localhost/trainees/Ana.Lopez1",
                result.getResponse().getHeader(HttpHeaders.LOCATION));
        assertEquals(JSON.readTree("""
                {"username":"Ana.Lopez1","password":"GeneratedPass01"}
                """), responseBody(result));
        verify(facade).createTrainee("Ana", "Lopez", "2000-05-12", "Guadalajara");
    }

    @Test
    void getTrainee_returnsProfileWithAssignedTrainer() throws Exception {
        //Arrange
        Trainee trainee = trainee();
        Trainer trainer = trainer();
        when(facade.getTraineeProfile(JWT.getSubject(), TARGET_USERNAME))
                .thenReturn(new TraineeAndRelationsDTO(trainee, List.of(new Trainee2Trainer(trainee, trainer))));

        //Act
        MvcResult result = mvc.perform(get(PROFILE_URL)
).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        JsonNode body = responseBody(result);
        assertEquals("Ana", body.path("firstName").stringValue());
        assertEquals("Lopez", body.path("lastName").stringValue());
        assertEquals("2000-05-12", body.path("dateOfBirth").stringValue());
        assertEquals("Guadalajara", body.path("address").stringValue());
        assertEquals(JSON.readTree("true"), body.path("isActive"));
        assertEquals(expectedTrainers(true), body.path("trainers"));
        assertFalse(body.has("password"));
        verify(facade).getTraineeProfile(JWT.getSubject(), TARGET_USERNAME);
    }

    @Test
    void updateTrainee_passesParsedRequestAndReturnsUpdatedProfile() throws Exception {
        //Arrange
        String body = """
                {"firstName":"Anabel","lastName":"Lopez","dateOfBirth":"2001-06-13","address":"Zapopan","isActive":false}
                """;
        LocalDate updatedBirthDate = LocalDate.of(2001, 6, 13);
        UpdateTraineeRequest expectedRequest =
                new UpdateTraineeRequest("Anabel", "Lopez", updatedBirthDate, "Zapopan", false);
        User user = new User("Anabel", "Lopez", TARGET_USERNAME, "ExistingPass01");
        user.setActive(false);
        Trainee updated = new Trainee(user, updatedBirthDate, "Zapopan");
        Trainer trainer = trainer();
        when(facade.updateTraineeProfile(JWT, TARGET_USERNAME, expectedRequest))
                .thenReturn(new TraineeAndRelationsDTO(updated, List.of(new Trainee2Trainer(updated, trainer))));

        //Act
        MvcResult result = mvc.perform(put(PROFILE_URL)

                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        JsonNode response = responseBody(result);
        assertEquals(TARGET_USERNAME, response.path("username").stringValue());
        assertEquals("Anabel", response.path("firstName").stringValue());
        assertEquals("Lopez", response.path("lastName").stringValue());
        assertEquals("2001-06-13", response.path("dateOfBirth").stringValue());
        assertEquals("Zapopan", response.path("address").stringValue());
        assertEquals(JSON.readTree("false"), response.path("isActive"));
        assertEquals(expectedTrainers(true), response.path("trainers"));
        verify(facade).updateTraineeProfile(JWT, TARGET_USERNAME, expectedRequest);
    }

    @Test
    void deleteTrainee_passesTargetUsernameAndReturnsEmptyBody() throws Exception {
        //Arrange

        //Act
        MvcResult result = mvc.perform(delete(PROFILE_URL)
).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        assertEquals("", result.getResponse().getContentAsString());
        verify(facade).deleteTrainee(JWT.getSubject(), TARGET_USERNAME);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void getAvailableTrainers_returnsFacadeResults(boolean hasTrainers) throws Exception {
        //Arrange
        List<Trainer> trainers = hasTrainers ? List.of(trainer()) : List.of();
        when(facade.getAvailableTrainers(JWT.getSubject(), TARGET_USERNAME))
                .thenReturn(trainers);

        //Act
        MvcResult result = mvc.perform(get(PROFILE_URL + "/available-trainers")
).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        assertEquals(expectedTrainers(hasTrainers), responseBody(result));
        verify(facade).getAvailableTrainers(JWT.getSubject(), TARGET_USERNAME);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void updateTraineesTrainerList_passesUsernamesAndReturnsAssignments(boolean assignsTrainer) throws Exception {
        //Arrange
        String body = assignsTrainer ? """
                {"usernames":["Luis.Perez"]}
                """ : """
                {"usernames":[]}
                """;
        List<String> usernames = assignsTrainer ? List.of("Luis.Perez") : List.of();
        List<Trainer> trainers = assignsTrainer ? List.of(trainer()) : List.of();
        when(facade.updateTrainersList(JWT.getSubject(), TARGET_USERNAME, usernames))
                .thenReturn(trainers);

        //Act
        MvcResult result = mvc.perform(put(PROFILE_URL + "/trainers")

                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        assertEquals(expectedTrainers(assignsTrainer), responseBody(result));
        verify(facade).updateTrainersList(JWT.getSubject(), TARGET_USERNAME, usernames);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("trainingFilters")
    void getTrainingsFromTrainee_passesFiltersAndMapsTraining(
            String scenario, String from, String to, String trainerName, String trainingType) throws Exception {
        //Arrange
        Training training = new Training(trainee(), trainer(), "Morning yoga",
                new TrainingType("Yoga"), TRAINING_DATE, 60);
        when(facade.getTraineesTrainingList(JWT.getSubject(), TARGET_USERNAME,
                from, to, trainerName, trainingType)).thenReturn(List.of(training));
        MockHttpServletRequestBuilder request = get(PROFILE_URL + "/trainings");

        if (from != null) {
            request.param("from", from).param("to", to)
                    .param("trainerName", trainerName).param("trainingType", trainingType);
        }

        //Act
        MvcResult result = mvc.perform(request).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        assertEquals(JSON.readTree("""
                [{"name":"Morning yoga","date":"2026-12-02","type":{"id":null,"name":"Yoga"},"duration":60,"trainer":"Luis Perez"}]
                """), responseBody(result));
        verify(facade).getTraineesTrainingList(JWT.getSubject(), TARGET_USERNAME,
                from, to, trainerName, trainingType);
    }

    private static Stream<Arguments> trainingFilters() {
        return Stream.of(
                Arguments.of("all filters", "2026-12-01", "2026-12-31", "Luis Perez", "Yoga"),
                Arguments.of("no filters", null, null, null, null)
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
        verify(facade).changeActiveStatusOfTrainee(JWT,
                TARGET_USERNAME, isActive);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void invalidBody_returnsBadRequestBeforeCallingDependencies(
            String scenario, HttpMethod method, String url, String body) throws Exception {
        //Arrange
        MockHttpServletRequestBuilder request = request(method, url)

                .contentType(MediaType.APPLICATION_JSON)
                .content(body);

        //Act
        MvcResult result = mvc.perform(request).andReturn();

        //Assert
        assertEquals(400, result.getResponse().getStatus());
        assertInstanceOf(MethodArgumentNotValidException.class, result.getResolvedException());
        verifyNoInteractions(facade);
    }

    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("blank registration name", HttpMethod.POST, "/trainees",
                        "{\"firstName\":\" \",\"lastName\":\"Lopez\"}"),
                Arguments.of("missing update status", HttpMethod.PUT, PROFILE_URL,
                        "{\"firstName\":\"Ana\",\"lastName\":\"Lopez\"}"),
                Arguments.of("null patch status", HttpMethod.PATCH, PROFILE_URL, "{\"isActive\":null}"),
                Arguments.of("null trainer list", HttpMethod.PUT, PROFILE_URL + "/trainers", "{\"usernames\":null}"),
                Arguments.of("blank trainer username", HttpMethod.PUT, PROFILE_URL + "/trainers", "{\"usernames\":[\" \"]}")
        );
    }

    private static Trainee trainee() {
        return new Trainee(new User("Ana", "Lopez", TARGET_USERNAME, "ExistingPass01"), BIRTH_DATE, "Guadalajara");
    }

    private static Trainer trainer() {
        return new Trainer(new User("Luis", "Perez", "Luis.Perez", "TrainerPass01"), new TrainingType("Yoga"));
    }

    private static JsonNode expectedTrainers(boolean hasTrainers) {
        return JSON.readTree(hasTrainers ? """
                [{"username":"Luis.Perez","firstName":"Luis","lastName":"Perez","specialization":{"id":null,"name":"Yoga"}}]
                """ : "[]");
    }

    private static JsonNode responseBody(MvcResult result) throws Exception {
        return JSON.readTree(result.getResponse().getContentAsString());
    }
}
