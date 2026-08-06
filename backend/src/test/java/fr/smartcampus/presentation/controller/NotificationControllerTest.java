package fr.smartcampus.presentation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.application.service.NotificationService;
import fr.smartcampus.domain.entity.Notification;
import fr.smartcampus.shared.enums.NotificationType;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import fr.smartcampus.infrastructure.security.JwtAuthenticationFilter;
import fr.smartcampus.infrastructure.security.RateLimitFilter;
import fr.smartcampus.infrastructure.security.SecurityConfig;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
@Import(SecurityConfig.class)
@DisplayName("NotificationController Tests")
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private RateLimitFilter rateLimitFilter;

    @MockBean
    private fr.smartcampus.infrastructure.idempotency.IdempotencyService idempotencyService;

    @MockBean
    private fr.smartcampus.infrastructure.logging.StructuredLogger structuredLogger;

    @BeforeEach
    void passThroughFilters() throws Exception {
        doAnswer(invocation -> {
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
        doAnswer(invocation -> {
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(rateLimitFilter).doFilter(any(), any(), any());
    }

    @Test
    @DisplayName("Should return user notifications as paginated list")
    @WithMockUser(roles = {"ADMIN"})
    void getByUserId_shouldReturnPaginatedNotifications() throws Exception {
        Notification n1 = Notification.builder()
                .id(1L)
                .title("Title 1")
                .message("Message 1")
                .type(NotificationType.INFO)
                .read(false)
                .userId(1L)
                .createdAt(Instant.now())
                .build();
        Notification n2 = Notification.builder()
                .id(2L)
                .title("Title 2")
                .message("Message 2")
                .type(NotificationType.WARNING)
                .read(true)
                .userId(1L)
                .createdAt(Instant.now())
                .build();

        Page<Notification> page = new PageImpl<>(List.of(n1, n2), PageRequest.of(0, 20), 2);
        when(notificationService.getByUserId(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/v1/notifications/user/1")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].title", is("Title 1")))
                .andExpect(jsonPath("$.content[1].title", is("Title 2")))
                .andExpect(jsonPath("$.totalElements", is(2)));
    }

    @Test
    @DisplayName("Should return unread notification count")
    @WithMockUser(roles = {"ADMIN"})
    void getUnreadCount_shouldReturnCount() throws Exception {
        when(notificationService.getUnreadCount(1L)).thenReturn(5L);

        mockMvc.perform(get("/v1/notifications/user/1/unread-count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", is(5)));
    }

    @Test
    @DisplayName("Should mark notification as read and return updated notification")
    @WithMockUser(roles = {"ADMIN"})
    void markAsRead_shouldReturnUpdatedNotification() throws Exception {
        Notification notification = Notification.builder()
                .id(1L)
                .title("Title")
                .message("Message")
                .type(NotificationType.INFO)
                .read(true)
                .userId(1L)
                .createdAt(Instant.now())
                .build();

        when(notificationService.markAsRead(1L)).thenReturn(notification);

        mockMvc.perform(put("/v1/notifications/1/read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.read", is(true)));
    }

    @Test
    @DisplayName("Should return 404 when marking non-existent notification as read")
    @WithMockUser(roles = {"ADMIN"})
    void markAsRead_shouldReturn404WhenNotFound() throws Exception {
        when(notificationService.markAsRead(99L))
                .thenThrow(new ResourceNotFoundException("Notification", "id", 99L));

        mockMvc.perform(put("/v1/notifications/99/read"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should mark all notifications as read")
    @WithMockUser(roles = {"ADMIN"})
    void markAllAsRead_shouldReturn200() throws Exception {
        mockMvc.perform(put("/v1/notifications/user/1/read-all"))
                .andExpect(status().isOk());

        verify(notificationService).markAllAsRead(1L);
    }

    @Test
    @DisplayName("Should delete notification and return 204")
    @WithMockUser(roles = {"ADMIN"})
    void delete_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/v1/notifications/1"))
                .andExpect(status().isNoContent());

        verify(notificationService).delete(1L);
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent notification")
    @WithMockUser(roles = {"ADMIN"})
    void delete_shouldReturn404WhenNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Notification", "id", 99L))
                .when(notificationService).delete(99L);

        mockMvc.perform(delete("/v1/notifications/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 401 when not authenticated")
    void getByUserId_shouldReturn401WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/v1/notifications/user/1"))
                .andExpect(status().isUnauthorized());
    }
}
