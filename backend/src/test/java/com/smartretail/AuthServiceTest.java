package com.smartretail;

import com.smartretail.dto.AuthDTO;
import com.smartretail.model.User;
import com.smartretail.repository.UserRepository;
import com.smartretail.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;

import jakarta.servlet.http.HttpSession;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    void signupRejectsDuplicateEmail() {
        when(userRepository.existsByEmailIgnoreCase("owner@shop.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.signup(signupRequest()));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void signupStoresPasswordHashAndReturnsProfile() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1);
            return user;
        });

        AuthDTO.UserProfile profile = authService.signup(signupRequest());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertNotEquals("secret123", saved.getPasswordHash());
        assertTrue(saved.getPasswordHash().contains(":"));
        assertEquals("My Shop", profile.getShopName());
        assertEquals("9876543210", profile.getPhone());
    }

    @Test
    void loginStoresUserIdInSession() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        authService.signup(signupRequest());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        saved.setId(9);

        when(userRepository.findByEmailIgnoreCase("owner@shop.com")).thenReturn(Optional.of(saved));

        AuthDTO.LoginRequest request = new AuthDTO.LoginRequest();
        request.setEmail("owner@shop.com");
        request.setPassword("secret123");
        HttpSession session = new MockHttpSession();

        AuthDTO.UserProfile profile = authService.login(request, session);

        assertEquals(9, session.getAttribute("userId"));
        assertEquals("Owner", profile.getName());
    }

    @Test
    void loginRejectsWrongPassword() {
        User user = new User();
        user.setId(9);
        user.setEmail("owner@shop.com");
        user.setPasswordHash("invalid-hash");
        when(userRepository.findByEmailIgnoreCase("owner@shop.com")).thenReturn(Optional.of(user));

        AuthDTO.LoginRequest request = new AuthDTO.LoginRequest();
        request.setEmail("owner@shop.com");
        request.setPassword("wrong");

        assertThrows(IllegalArgumentException.class,
                () -> authService.login(request, new MockHttpSession()));
    }

    private AuthDTO.SignupRequest signupRequest() {
        AuthDTO.SignupRequest request = new AuthDTO.SignupRequest();
        request.setName("Owner");
        request.setEmail("owner@shop.com");
        request.setPassword("secret123");
        request.setPhone("9876543210");
        request.setShopName("My Shop");
        request.setAddress("Main Street");
        return request;
    }
}
