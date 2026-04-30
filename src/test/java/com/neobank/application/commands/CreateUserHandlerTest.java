package com.neobank.application.commands;

import com.neobank.domain.identity.User;
import com.neobank.domain.identity.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateUserHandlerTest {

    @Mock
    private UserRepository userRepository;

    private CreateUserHandler handler;

    @BeforeEach
    void setUp() {
        handler = new CreateUserHandler(userRepository);
    }

    @Test
    @DisplayName("Le handler crée et sauvegarde un utilisateur")
    void handlerCreatesAndSavesUser() {
        User result = handler.handle(new CreateUserCommand("Luc Bogra", "luc@neobank.com", "+212000000000"));

        //vérifie que save() a bien été appelé une fois
        verify(userRepository, times(1)).save(any(User.class));
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("luc@neobank.com");
    }

    @Test
    @DisplayName("L'utilisateur sauvegardé correspond bien à la commande")
    void savedUserMatchesCommand() {
        var command = new CreateUserCommand("Luc Bogra", "luc@neobank.com", "+212000000000");

        // ArgumentCaptor : capture l'objet passé à save() pour l'inspecter
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        handler.handle(command);

        verify(userRepository).save(captor.capture());
        User savedUser = captor.getValue();

        assertThat(savedUser.getFullName()).isEqualTo("Luc Bogra");
        assertThat(savedUser.getEmail()).isEqualTo("luc@neobank.com");
    }

    @Test
    @DisplayName("Une commande avec email invalide lève une exception")
    void invalidEmailThrows() {
        assertThatThrownBy(() -> new CreateUserCommand("Luc Bogra", "email-invalide", "+21200000000"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email");

        // Save ne doit jamais être appelé
        verifyNoInteractions(userRepository);
    }
}
