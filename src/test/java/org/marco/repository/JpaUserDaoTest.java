package org.marco.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.marco.TestPersistenceJPAConfig;
import org.marco.user.model.User;
import org.marco.user.repository.JpaUserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(TestPersistenceJPAConfig.class)
@Transactional
class JpaUserDaoTest {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private JpaUserDao userDao;

    @Test
    void save_persistsUserAndAssignsId() {
        //Arrange
        User user = new User("Marco", "Castro", "Marco.Castro", "12345");

        //Act
        User savedUser = userDao.save(user);
        em.flush();
        Long id = savedUser.getId();
        em.clear();

        //Assert
        assertNotNull(id);
        User reloadedUser = em.find(User.class, id);
        assertNotNull(reloadedUser);
        assertEquals(id, reloadedUser.getId());
        assertEquals("Marco", reloadedUser.getFirstName());
        assertEquals("Castro", reloadedUser.getLastName());
        assertEquals("Marco.Castro", reloadedUser.getUsername());
        assertEquals("12345", reloadedUser.getPassword());
        assertTrue(reloadedUser.isActive());
    }

    @Test
    void findByUsername_returnsMatchingUser() {
        //Arrange
        User expectedUser = new User("Ana", "Lopez", "Ana.Lopez", "Pass12345");
        User otherUser = new User("Luis", "Diaz", "Luis.Diaz", "Pass67890");
        em.persist(expectedUser);
        em.persist(otherUser);
        em.flush();
        Long expectedId = expectedUser.getId();
        em.clear();

        //Act
        Optional<User> result = userDao.findByUsername("Ana.Lopez");

        //Assert
        assertTrue(result.isPresent());
        assertEquals(expectedId, result.get().getId());
        assertEquals("Ana.Lopez", result.get().getUsername());
    }

    @Test
    void findByUsername_returnsEmptyWhenUsernameDoesNotExist() {
        //Arrange
        em.persist(new User("Ana", "Lopez", "Ana.Lopez", "Pass12345"));
        em.flush();
        em.clear();

        //Act
        Optional<User> result = userDao.findByUsername("Unknown.User");

        //Assert
        assertFalse(result.isPresent());
    }

    @Test
    void deleteUser_removesManagedUser() {
        //Arrange
        User user = new User("Ana", "Lopez", "Ana.Lopez", "Pass12345");
        em.persist(user);
        em.flush();
        Long id = user.getId();

        //Act
        userDao.deleteUser(user);
        em.flush();
        em.clear();

        //Assert
        assertNull(em.find(User.class, id));
    }

    @Test
    void save_rejectsDuplicateUsername() {
        //Arrange
        em.persist(new User("Ana", "Lopez", "Ana.Lopez", "Pass12345"));
        em.flush();
        User duplicateUser = new User("Another", "Person", "Ana.Lopez", "Pass67890");

        //Act & Assert
        assertThrows(PersistenceException.class, () -> {
            userDao.save(duplicateUser);
            em.flush();
        });
    }
}
