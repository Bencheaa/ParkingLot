package com.parking.parkinglot.ejb;

import com.parking.parkinglot.common.UserDto;
import com.parking.parkinglot.entities.User;
import com.parking.parkinglot.entities.UserGroup;
import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class UserBean {
    public static final List<String> USER_GROUPS = Collections.unmodifiableList(
            Arrays.asList("READ_CARS", "WRITE_CARS", "READ_USERS", "WRITE_USERS", "INVOICING"));

    private static final Logger LOG = Logger.getLogger(UserBean.class.getName());

    @PersistenceContext
    private EntityManager entityManager;

    @Inject
    private PasswordBean passwordBean;

    @Inject
    private Validator validator;

    public void createUser(String username, String email, String password, Collection<String> groups) {
        LOG.info("createUser");
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPassword(passwordBean.convertToSha256(password));
        entityManager.persist(newUser);
        assignGroupsToUser(username, groups);
    }

    /**
     * Leaves the password unchanged when the new password is empty.
     */
    public boolean updateUser(Long userId, String username, String email, String password,
                              Collection<String> groups) {
        LOG.info("updateUser");
        User user = entityManager.find(User.class, userId);
        if (user == null) {
            return false;
        }
        // The usergroups rows point to the user by username, so they are replaced together with it.
        entityManager.createQuery("DELETE FROM UserGroup ug WHERE ug.username = :username")
                .setParameter("username", user.getUsername())
                .executeUpdate();
        user.setUsername(username);
        user.setEmail(email);
        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordBean.convertToSha256(password));
        }
        assignGroupsToUser(username, groups);
        return true;
    }

    private void assignGroupsToUser(String username, Collection<String> groups) {
        LOG.info("assignGroupsToUser");
        for (String group : groups) {
            UserGroup userGroup = new UserGroup();
            userGroup.setUsername(username);
            userGroup.setUserGroup(group);
            entityManager.persist(userGroup);
        }
    }

    public List<UserDto> findAllUsers() {
        LOG.info("findAllUsers");
        try {
            TypedQuery<User> typedQuery = entityManager.createQuery("SELECT u FROM User u", User.class);
            List<User> users = typedQuery.getResultList();
            return copyUsersToDto(users);
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    public UserDto findById(Long userId) {
        LOG.info("findById");
        User user = entityManager.find(User.class, userId);
        return user == null ? null : new UserDto(user.getId(), user.getUsername(), user.getEmail());
    }

    public List<String> findUserGroupsByUsername(String username) {
        LOG.info("findUserGroupsByUsername");
        return entityManager.createQuery(
                        "SELECT ug.userGroup FROM UserGroup ug WHERE ug.username = :username", String.class)
                .setParameter("username", username)
                .getResultList();
    }

    public Collection<String> findUsernamesByUserIds(Collection<Long> userIds) {
        LOG.info("findUsernamesByUserIds");
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        return entityManager.createQuery(
                        "SELECT u.username FROM User u WHERE u.id IN :userIds ORDER BY u.username", String.class)
                .setParameter("userIds", userIds)
                .getResultList();
    }

    /**
     * Checks the values against the constraints of the User entity and against the other users.
     * An empty list means the user can be saved.
     */
    public List<String> validateUser(Long userId, String username, String email, Collection<String> groups) {
        LOG.info("validateUser");
        List<String> errors = new ArrayList<>();
        for (ConstraintViolation<User> violation : validator.validateValue(User.class, "username", username)) {
            errors.add(violation.getMessage());
        }
        for (ConstraintViolation<User> violation : validator.validateValue(User.class, "email", email)) {
            errors.add(violation.getMessage());
        }
        if (isUsedByAnotherUser("SELECT u.id FROM User u WHERE u.username = :value", username, userId)) {
            errors.add("Another user already has this username.");
        }
        if (isUsedByAnotherUser("SELECT u.id FROM User u WHERE u.email = :value", email, userId)) {
            errors.add("Another user already has this email.");
        }
        if (!USER_GROUPS.containsAll(groups)) {
            errors.add("Select only valid user groups.");
        }
        return errors;
    }

    private boolean isUsedByAnotherUser(String query, String value, Long userId) {
        if (value == null) {
            return false;
        }
        return entityManager.createQuery(query, Long.class)
                .setParameter("value", value)
                .getResultList()
                .stream()
                .anyMatch(id -> !id.equals(userId));
    }

    private List<UserDto> copyUsersToDto(List<User> users) {
        List<UserDto> userDtoList = new ArrayList<>();
        for (User user : users) {
            UserDto dto = new UserDto(user.getId(), user.getUsername(), user.getEmail());
            userDtoList.add(dto);
        }
        return userDtoList;
    }
}
