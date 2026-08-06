package fr.smartcampus.presentation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.application.service.DepartementService;
import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.infrastructure.security.JwtAuthenticationFilter;
import fr.smartcampus.infrastructure.security.RateLimitFilter;
import fr.smartcampus.infrastructure.security.SecurityConfig;
import fr.smartcampus.shared.dto.request.DepartementRequest;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import fr.smartcampus.shared.dto.PaginatedResponse;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DepartementController.class)
@Import(SecurityConfig.class)
class DepartementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DepartementService departementService;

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
    @WithMockUser(roles = {"ADMIN"})
    void getAll_shouldReturnPaginatedList() throws Exception {
        Departement d1 = Departement.builder().id(1L).nom("Informatique").build();
        Departement d2 = Departement.builder().id(2L).nom("Mathematiques").build();
        PaginatedResponse<Departement> response = new PaginatedResponse<>(
                List.of(d1, d2), 0, 20, 2, 1);

        when(departementService.getAll(any(Pageable.class))).thenReturn(response);

        mockMvc.perform(get("/v1/departements")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].nom", is("Informatique")))
                .andExpect(jsonPath("$.content[1].nom", is("Mathematiques")))
                .andExpect(jsonPath("$.totalElements", is(2)));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void create_shouldReturnCreatedDepartement() throws Exception {
        DepartementRequest request = DepartementRequest.builder().nom("Physique").build();
        Departement created = Departement.builder().id(1L).nom("Physique").build();

        when(departementService.create(any(Departement.class))).thenReturn(created);

        mockMvc.perform(post("/v1/departements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nom", is("Physique")));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void getById_shouldReturnDepartement() throws Exception {
        Departement departement = Departement.builder().id(1L).nom("Informatique").build();

        when(departementService.getById(1L)).thenReturn(departement);

        mockMvc.perform(get("/v1/departements/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nom", is("Informatique")));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void getById_shouldReturn404WhenNotFound() throws Exception {
        when(departementService.getById(99L))
                .thenThrow(new ResourceNotFoundException("Departement", 99L));

        mockMvc.perform(get("/v1/departements/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void create_shouldReturn400WhenNameIsBlank() throws Exception {
        DepartementRequest request = DepartementRequest.builder().nom("").build();

        mockMvc.perform(post("/v1/departements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void delete_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/v1/departements/1"))
                .andExpect(status().isNoContent());
    }
}

