package org.marco.trainingType.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.marco.GymFacade;
import org.marco.auth.AuthorizationExtractor;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.dto.LoginCredentials;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class TrainingTypeControllerTest {
    private static final String AUTHORIZATION = "Basic test-token";
    private static final LoginCredentials CREDENTIALS = new LoginCredentials("Test.Operator", "TestPass01");
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Mock
    private GymFacade facade;

    @Mock
    private AuthorizationExtractor extractor;

    @InjectMocks
    private TrainingTypeController controller;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = standaloneSetup(controller).build();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("catalogs")
    void getTrainingTypes_returnsCatalogFromFacade(
            String scenario, List<TrainingType> catalog, String expectedJson) throws Exception {
        //Arrange
        when(extractor.extractAuthorization(AUTHORIZATION)).thenReturn(CREDENTIALS);
        when(facade.getAllTrainingTypes(CREDENTIALS.username(), CREDENTIALS.password())).thenReturn(catalog);

        //Act
        MvcResult result = mvc.perform(get("/types")
                .header(HttpHeaders.AUTHORIZATION, AUTHORIZATION)).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        assertEquals(JSON.readTree(expectedJson), JSON.readTree(result.getResponse().getContentAsString()));
        var calls = inOrder(extractor, facade);
        calls.verify(extractor).extractAuthorization(AUTHORIZATION);
        calls.verify(facade).getAllTrainingTypes(CREDENTIALS.username(), CREDENTIALS.password());
    }

    private static Stream<Arguments> catalogs() {
        return Stream.of(
                Arguments.of("catalog with two types", List.of(new TrainingType("Yoga"), new TrainingType("Boxing")), """
                        [{"id":null,"name":"Yoga"},{"id":null,"name":"Boxing"}]
                        """),
                Arguments.of("empty catalog", List.of(), "[]")
        );
    }
}
