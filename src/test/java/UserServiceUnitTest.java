import com.example.dto.UserRequest;
import com.example.dto.UserResponse;
import com.example.entity.User;
import com.example.repository.UserRep;
import com.example.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceUnitTest {
    @Mock
    private UserRep userRepository;
    @Mock
    private ModelMapper modelMapper;
    @InjectMocks
    private UserService userService;
    @Test
    void shouldCreateUserSuccessfully() {
        // Given
        UserRequest request = new UserRequest("Ioan Kotov", "ioankotov@kot.rr", 30);
        User user = new User("Ioan Kotov", "ioankotov@kot.rr", 30);
        User savedUser = new User("Ioan Kotov", "ioankotov@kot.rr", 30);
        savedUser.setId(1L);
        UserResponse expectedResponse = new UserResponse(1L, "Ioan Kotov", "ioankotov@kot.rr", 30, null, null);

        when(userRepository.existsByEmail("ioankotov@kot.rr")).thenReturn(false);
        when(modelMapper.map(request, User.class)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(savedUser);
        when(modelMapper.map(savedUser, UserResponse.class)).thenReturn(expectedResponse);

        // When
        UserResponse result = userService.createUser(request);
        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Ioan Kotov", result.getName());
        verify(userRepository).existsByEmail("ioankotov@kot.rr");
        verify(userRepository).save(user);
    }

    @Test
    void shouldGetUserByIdSuccessfully() {
        // Given
        Long userId = 1L;
        User user = new User("Ioan Kotov", "ioankotov@kot.rr", 30);
        user.setId(userId);
        UserResponse expectedResponse = new UserResponse(userId, "Ioan Kotov", "ioankotov@kot.rr", 30, null, null);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(modelMapper.map(user, UserResponse.class)).thenReturn(expectedResponse);
        // When
        UserResponse result = userService.getUserById(userId);
        // Then
        assertNotNull(result);
        assertEquals(userId, result.getId());
        verify(userRepository).findById(userId);
    }

    @Test
    void shouldGetAllUsers() {
        // Given
        User user1 = new User("Ioan Kotov", "ioankotov@kot.rr", 30);
        User user2 = new User("Margo Robbie", "margrobbiestar.eng", 25);
        List<User> users = List.of(user1, user2);

        UserResponse response1 = new UserResponse(1L, "Ioan Kotov", "ioankotov@kot.rr", 30, null, null);
        UserResponse response2 = new UserResponse(2L, "Margo Robbie", "margrobbiestar.eng", 25, null, null);

        when(userRepository.findAll()).thenReturn(users);
        when(modelMapper.map(user1, UserResponse.class)).thenReturn(response1);
        when(modelMapper.map(user2, UserResponse.class)).thenReturn(response2);

        // When
        List<UserResponse> result = userService.getAllUsers();

        // Then
        assertEquals(2, result.size());
        verify(userRepository).findAll();
    }
}