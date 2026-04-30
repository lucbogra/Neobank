package com.neobank.domain.identity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;


public class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = User.create("Bogra Luc", "luc@neobank.com", "+212700000001");
    }

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("Un utilisateur créé est en statut PENDING")
        void newUserIsPending() {
            assertThat(user.getStatus()).isEqualTo(UserStatus.PENDING);
        }

        @Test
        @DisplayName("Un utilisateur créé ne peut pas faire de transaction")
        void newUserCanNotTransact() {
            assertThat(user.canTransact()).isFalse();
        }

        @Test
        @DisplayName("Un utilisateur créé a un id non null")
        void newUserHasId() {
            assertThat(user.getId()).isNotNull();
        }
    }

    @Nested
    @DisplayName("Activation")
    class Activation {

        @Test
        @DisplayName("Un utilisateur PENDING peut être activé")
        void pendingUserCanBeActivated() {
            user.activate();
            assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        }

        @Test
        @DisplayName("Un utilisateur ACTIVE peut transiger")
        void activeUserCanTransact() {
            user.activate();
            assertThat(user.canTransact()).isTrue();
        }

        @Test
        @DisplayName("Activer un utilisateur déjà ACTIVE lève une exception")
        void activatingActiveUserThrows() {
            user.activate();
            assertThatThrownBy(() -> user.activate())
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("PENDING");
        }
    }

    @Nested
    @DisplayName("Suspension")
    class Suspension {

        @Test
        @DisplayName("Un utilisateur ACTIF peut être suspendu")
        void activeUserCanBeSuspended() {
            user.activate();
            user.suspend();
            assertThat(user.getStatus()).isEqualTo(UserStatus.SUSPENDED);
        }

        @Test
        @DisplayName("Suspendre un utilisateur déjà SUSPENDED lève une exception")
        void suspendingAlreadySuspendedThrows() {
            user.activate();
            user.suspend();
            assertThatThrownBy(() -> user.suspend())
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("suspendu");
        }

        @Test
        @DisplayName("Un utilisateur suspendu ne peut pas transiger")
        void suspendedUserCannotTransact() {
            user.activate();
            user.suspend();
            assertThat(user.canTransact()).isFalse();
        }
    }
}
