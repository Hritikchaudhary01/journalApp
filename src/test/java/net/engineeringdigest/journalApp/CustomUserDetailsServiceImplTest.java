package net.engineeringdigest.journalApp;

import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.repository.UserRepository;
import net.engineeringdigest.journalApp.service.CustomUserDetailsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsServiceImpl customUserDetailsService;

    @Test
    void loadUserByUsernameTest() {

        // Mock user returned from repository
        User mockUser = new User();
        mockUser.setUserName("ram");
        mockUser.setPassword("inrkkk");

        // ❗ FIX — roles must not be null
        mockUser.setRoles(List.of("USER"));

        when(userRepository.findByUserName(anyString()))
                .thenReturn(Optional.of(mockUser));

        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername("ram");

        // Assertions
        assertNotNull(userDetails);
        assertEquals("ram", userDetails.getUsername());
        assertEquals("inrkkk", userDetails.getPassword());
    }
}
