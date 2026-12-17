package org.marco.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.GymFacade;
import org.marco.exception.GlobalExcepcionHandler;
import org.marco.monitoring.metrics.TrainingMetrics;
import org.marco.trainee.service.TraineeService;
import org.marco.trainer.service.TrainerService;
import org.marco.training.service.TrainingService;
import org.marco.trainingType.controller.TrainingTypeController;
import org.marco.trainingType.model.TrainingType;
import org.marco.trainingType.service.TrainingTypeService;
import org.marco.user.controller.UserController;
import org.marco.user.model.User;
import org.marco.user.repository.UserDao;
import org.marco.user.service.UserService;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class AccountStatusAuthenticationTest {
    private static final String USERNAME = "Paul.McCartney";
    private static final String PASSWORD = "TestPass01";
    private static final String AUTHORIZATION = "Basic " + Base64.getEncoder()
            .encodeToString((USERNAME + ":" + PASSWORD).getBytes(StandardCharsets.UTF_8));
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Mock
    private UserDao userDao;

    @Mock
    private TrainingTypeService trainingTypeService;

    @Test
    void loginAndCatalog_requireAnActiveAccount() throws Exception {
        //Arrange
        User user = new User("Paul", "McCartney", USERNAME, PASSWORD);
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.of(user));
        when(trainingTypeService.getAllTrainingTypes()).thenReturn(List.of(new TrainingType("yoga")));
        MockMvc mvc = createMockMvc();

        //Act / Assert
        assertEquals(200, request(mvc, "/login").getResponse().getStatus());
        assertEquals(200, request(mvc, "/types").getResponse().getStatus());
        verify(trainingTypeService).getAllTrainingTypes();
        clearInvocations(trainingTypeService);

        user.setActive(false);
        assertUnauthorized(request(mvc, "/login"));
        assertUnauthorized(request(mvc, "/types"));
        verifyNoInteractions(trainingTypeService);

        user.setActive(true);
        assertEquals(200, request(mvc, "/login").getResponse().getStatus());
        assertEquals(200, request(mvc, "/types").getResponse().getStatus());
        verify(trainingTypeService).getAllTrainingTypes();
    }

    private MockMvc createMockMvc() {
        AuthenticationService auth = new AuthenticationService();
        auth.setUserDao(userDao);
        AuthorizationExtractor extractor = new AuthorizationExtractor();
        GymFacade facade = new GymFacade(mock(TraineeService.class), mock(TrainerService.class),
                mock(TrainingService.class), trainingTypeService, mock(UserService.class), auth,
                mock(TrainingMetrics.class));

        UserController userController = new UserController();
        userController.setAuthenticationService(auth);
        userController.setAuthorizationExtractor(extractor);
        userController.setGymFacade(facade);

        TrainingTypeController catalogController = new TrainingTypeController();
        catalogController.setAuthorizationExtractor(extractor);
        catalogController.setGymFacade(facade);

        return standaloneSetup(userController, catalogController)
                .setControllerAdvice(new GlobalExcepcionHandler()).build();
    }

    private static MvcResult request(MockMvc mvc, String path) throws Exception {
        return mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, AUTHORIZATION)).andReturn();
    }

    private static void assertUnauthorized(MvcResult result) throws Exception {
        var response = result.getResponse();
        assertEquals(401, response.getStatus());
        assertEquals("Basic realm=\"gym-crm\"", response.getHeader(HttpHeaders.WWW_AUTHENTICATE));
        var problem = JSON.readTree(response.getContentAsString());
        assertEquals(401, problem.path("status").intValue());
        assertEquals("Invalid credentials", problem.path("detail").stringValue());
    }
}
