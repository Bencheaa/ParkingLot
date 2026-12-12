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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class UserBean {
    private static final Logger LOG = Logger.getLogger(UserBean.class.getName());

    @PersistenceContext
    private EntityManager entityManager;

    @Inject
    private PasswordBean passwordBean;

    public void createUser(String username, String email, String password, Collection<String> groups) {
        LOG.info("createUser");
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPassword(passwordBean.convertToSha256(password));
        entityManager.persist(newUser);
        assignGroupsToUser(username, groups);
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

    public UserDto findById(Long userId) {
        LOG.info("findById");
        User user = entityManager.find(User.class, userId);
        return user == null ? null : new UserDto(user.getId(), user.getUsername(), user.getEmail());
    }

    public List<String> findUserGroupsByUsername(String username) {
        LOG.info("findUserGroupsByUsername");
        return entityManager.createQuery(
                        "SELECT g.userGroup FROM UserGroup g WHERE g.username = :username", String.class)
                .setParameter("username", username)
                .getResultList();
    }

    /**
     * Updates a user. If password is empty, the old password is kept.
     * The user groups are replaced with the given ones.
     */
    public boolean updateUser(Long userId, String username, String email, String password,
                              Collection<String> groups) {
        LOG.info("updateUser");
        User user = entityManager.find(User.class, userId);
        if (user == null) {
            return false;
        }
        String oldUsername = user.getUsername();

        user.setUsername(username);
        user.setEmail(email);
        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordBean.convertToSha256(password));
        }

        // usergroups are linked to the user by username, so we delete the old rows and add the new ones
        entityManager.createQuery("DELETE FROM UserGroup g WHERE g.username = :username")
                .setParameter("username", oldUsername)
                .executeUpdate();
        assignGroupsToUser(username, groups);
        return true;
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
