package com.glad.api.auth.internal.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class UserAccountTest {

    private static final String PASSWORD_HASH = "hashed-password";

    @Test
    void createInitializesNewInspectorAccount() {
        UUID postId = UUID.randomUUID();

        UserAccount account = UserAccount.create(
                "inspector",
                UserRole.INSPETOR,
                postId,
                PASSWORD_HASH);

        assertNotNull(account.getId());
        assertEquals("inspector", account.getUsername());
        assertEquals(UserRole.INSPETOR, account.getRole());
        assertEquals(postId, account.getPostId());
        assertTrue(account.isActive());
        assertTrue(account.isRequiresPasswordChange());
        assertEquals(PASSWORD_HASH, account.getPasswordHash());
        assertNull(account.getVersion());
    }

    @Test
    void createAllowsAdminWithoutPost() {
        UserAccount account = UserAccount.create(
                "admin",
                UserRole.ADMIN,
                null,
                PASSWORD_HASH);

        assertEquals(UserRole.ADMIN, account.getRole());
        assertNull(account.getPostId());
    }

    @Test
    void createRejectsNonAdminWithoutPost() {
        assertThrows(
                IllegalArgumentException.class,
                () -> UserAccount.create(
                        "inspector",
                        UserRole.INSPETOR,
                        null,
                        PASSWORD_HASH));
    }

    @Test
    void createRejectsBlankUsername() {
        assertThrows(
                IllegalArgumentException.class,
                () -> UserAccount.create(
                        "",
                        UserRole.INSPETOR,
                        UUID.randomUUID(),
                        PASSWORD_HASH));
    }

    @Test
    void createRejectsNullRole() {
        assertThrows(
                IllegalArgumentException.class,
                () -> UserAccount.create(
                        "inspector",
                        null,
                        UUID.randomUUID(),
                        PASSWORD_HASH));
    }

    @Test
    void createRejectsBlankPasswordHash() {
        assertThrows(
                IllegalArgumentException.class,
                () -> UserAccount.create(
                        "inspector",
                        UserRole.INSPETOR,
                        UUID.randomUUID(),
                        " "));
    }

    @Test
    void restorePreservesPersistedState() {
        UUID id = UUID.randomUUID();
        UUID postId = UUID.randomUUID();

        UserAccount account = UserAccount.restore(
                id,
                "inspector",
                UserRole.SUPERVISOR,
                postId,
                false,
                false,
                "persisted-hash",
                7L);

        assertEquals(id, account.getId());
        assertEquals("inspector", account.getUsername());
        assertEquals(UserRole.SUPERVISOR, account.getRole());
        assertEquals(postId, account.getPostId());
        assertFalse(account.isActive());
        assertFalse(account.isRequiresPasswordChange());
        assertEquals("persisted-hash", account.getPasswordHash());
        assertEquals(7L, account.getVersion());
    }

    @Test
    void restoreRejectsInvalidPersistedState() {
        assertThrows(
                IllegalArgumentException.class,
                () -> UserAccount.restore(
                        UUID.randomUUID(),
                        "inspector",
                        UserRole.INSPETOR,
                        null,
                        true,
                        false,
                        PASSWORD_HASH,
                        0L));
    }

    @Test
    void restoreRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> UserAccount.restore(
                        null,
                        "inspector",
                        UserRole.INSPETOR,
                        UUID.randomUUID(),
                        true,
                        false,
                        PASSWORD_HASH,
                        0L));
    }

    @Test
    void restoreRejectsNullRole() {
        assertThrows(
                IllegalArgumentException.class,
                () -> UserAccount.restore(
                        UUID.randomUUID(),
                        "inspector",
                        null,
                        UUID.randomUUID(),
                        true,
                        false,
                        PASSWORD_HASH,
                        0L));
    }

    @Test
    void restoreRejectsBlankPasswordHash() {
        assertThrows(
                IllegalArgumentException.class,
                () -> UserAccount.restore(
                        UUID.randomUUID(),
                        "inspector",
                        UserRole.INSPETOR,
                        UUID.randomUUID(),
                        true,
                        false,
                        " ",
                        0L));
    }

    @Test
    void changePasswordUpdatesHashAndClearsPasswordChangeFlag() {
        UserAccount account = inspectorAccount(UUID.randomUUID());

        account.changePassword("new-hash");

        assertEquals("new-hash", account.getPasswordHash());
        assertFalse(account.isRequiresPasswordChange());
    }

    @Test
    void changePasswordRejectsBlankHash() {
        UserAccount account = inspectorAccount(UUID.randomUUID());

        assertThrows(IllegalArgumentException.class, () -> account.changePassword(" "));
        assertEquals(PASSWORD_HASH, account.getPasswordHash());
        assertTrue(account.isRequiresPasswordChange());
    }

    @Test
    void deactivateAndActivateUpdateActiveState() {
        UserAccount account = inspectorAccount(UUID.randomUUID());

        account.deactivate();
        assertFalse(account.isActive());

        account.activate();
        assertTrue(account.isActive());
    }

    @Test
    void changeRoleUpdatesValidRole() {
        UserAccount account = inspectorAccount(UUID.randomUUID());

        account.changeRole(UserRole.SUPERVISOR);

        assertEquals(UserRole.SUPERVISOR, account.getRole());
    }

    @Test
    void changeRoleRejectsNullRole() {
        UserAccount account = inspectorAccount(UUID.randomUUID());

        assertThrows(IllegalArgumentException.class, () -> account.changeRole(null));
        assertEquals(UserRole.INSPETOR, account.getRole());
    }

    @Test
    void changeRoleFromNonAdminToAdminPreservesPost() {
        UUID postId = UUID.randomUUID();
        UserAccount account = inspectorAccount(postId);

        account.changeRole(UserRole.ADMIN);

        assertEquals(UserRole.ADMIN, account.getRole());
        assertEquals(postId, account.getPostId());
    }

    @Test
    void changeRoleFromAdminToNonAdminKeepsPost() {
        UUID postId = UUID.randomUUID();
        UserAccount account = adminAccount(postId);

        account.changeRole(UserRole.INSPETOR);

        assertEquals(UserRole.INSPETOR, account.getRole());
        assertEquals(postId, account.getPostId());
    }

    @Test
    void changeRoleFromAdminToNonAdminRejectsWithoutPost() {
        UserAccount account = adminAccount(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> account.changeRole(UserRole.INSPETOR));
        assertEquals(UserRole.ADMIN, account.getRole());
        assertNull(account.getPostId());
    }

    @Test
    void changeRoleFromNonAdminToNonAdminKeepsPost() {
        UUID postId = UUID.randomUUID();
        UserAccount account = inspectorAccount(postId);

        account.changeRole(UserRole.USER);

        assertEquals(UserRole.USER, account.getRole());
        assertEquals(postId, account.getPostId());
    }

    @Test
    void changePostUpdatesValidPost() {
        UUID newPostId = UUID.randomUUID();
        UserAccount account = inspectorAccount(UUID.randomUUID());

        account.changePost(newPostId);

        assertEquals(newPostId, account.getPostId());
    }

    @Test
    void changePostRejectsRemovalForNonAdmin() {
        UUID postId = UUID.randomUUID();
        UserAccount account = inspectorAccount(postId);

        assertThrows(IllegalArgumentException.class, () -> account.changePost(null));
        assertEquals(postId, account.getPostId());
        assertEquals(UserRole.INSPETOR, account.getRole());
    }

    @Test
    void adminCanHavePostRemoved() {
        UserAccount account = adminAccount(UUID.randomUUID());

        account.changePost(null);

        assertNull(account.getPostId());
        assertEquals(UserRole.ADMIN, account.getRole());
    }

    @Test
    void invalidOperationsPreserveAggregateState() {
        UUID postId = UUID.randomUUID();
        UserAccount account = inspectorAccount(postId);

        assertThrows(IllegalArgumentException.class, () -> account.changeRole(null));
        assertEquals(UserRole.INSPETOR, account.getRole());
        assertEquals(postId, account.getPostId());

        assertThrows(IllegalArgumentException.class, () -> account.changePost(null));
        assertEquals(UserRole.INSPETOR, account.getRole());
        assertEquals(postId, account.getPostId());

        assertThrows(IllegalArgumentException.class, () -> account.changePassword(" "));
        assertEquals(PASSWORD_HASH, account.getPasswordHash());
        assertTrue(account.isRequiresPasswordChange());
    }

    private UserAccount inspectorAccount(UUID postId) {
        return UserAccount.create(
                "inspector",
                UserRole.INSPETOR,
                postId,
                PASSWORD_HASH);
    }

    private UserAccount adminAccount(UUID postId) {
        return UserAccount.restore(
                UUID.randomUUID(),
                "admin",
                UserRole.ADMIN,
                postId,
                true,
                false,
                PASSWORD_HASH,
                0L);
    }
}
