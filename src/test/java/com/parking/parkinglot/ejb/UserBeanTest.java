package com.parking.parkinglot.ejb;

import com.parking.parkinglot.entities.User;
import com.parking.parkinglot.entities.UserGroup;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserBeanTest {
    private final UserBean userBean = new UserBean();
    private final List<Object> persisted = new ArrayList<>();

    @BeforeEach
    void injectDependencies() throws ReflectiveOperationException {
        EntityManager entityManager = (EntityManager) Proxy.newProxyInstance(
                EntityManager.class.getClassLoader(), new Class<?>[]{EntityManager.class},
                (proxy, method, args) -> {
                    if ("persist".equals(method.getName())) {
                        persisted.add(args[0]);
                        return null;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        inject("entityManager", entityManager);
        inject("passwordBean", new PasswordBean());
    }

    @Test
    void createsUserWithHashedPasswordAndSelectedGroups() {
        userBean.createUser("alice", "alice@example.com", "admin", Arrays.asList("READ_CARS", "READ_USERS"));

        assertEquals(3, persisted.size());
        User user = (User) persisted.get(0);
        assertEquals("alice", user.getUsername());
        assertEquals("alice@example.com", user.getEmail());
        assertEquals("8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918", user.getPassword());
        UserGroup firstGroup = (UserGroup) persisted.get(1);
        UserGroup secondGroup = (UserGroup) persisted.get(2);
        assertEquals("alice", firstGroup.getUsername());
        assertEquals("READ_CARS", firstGroup.getUserGroup());
        assertEquals("alice", secondGroup.getUsername());
        assertEquals("READ_USERS", secondGroup.getUserGroup());
    }

    @Test
    void allowsCreatingUserWithoutGroups() {
        userBean.createUser("bob", "bob@example.com", "admin", Collections.emptyList());

        assertEquals(1, persisted.size());
        assertEquals("bob", ((User) persisted.get(0)).getUsername());
    }

    private void inject(String name, Object value) throws ReflectiveOperationException {
        Field field = UserBean.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(userBean, value);
    }
}
