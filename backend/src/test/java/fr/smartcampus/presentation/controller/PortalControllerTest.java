package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.OrganizationService;
import fr.smartcampus.application.service.OrganizationMemberService;
import fr.smartcampus.application.service.billing.BillingService;
import fr.smartcampus.domain.entity.Organization;
import fr.smartcampus.domain.entity.OrganizationMember;
import fr.smartcampus.domain.entity.billing.BillingSubscription;
import fr.smartcampus.infrastructure.security.JwtAuthenticationFilter;
import fr.smartcampus.infrastructure.security.RateLimitFilter;
import fr.smartcampus.infrastructure.security.SecurityConfig;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(PortalController.class)
@Import(SecurityConfig.class)
class PortalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrganizationService organizationService;

    @MockBean
    private OrganizationMemberService memberService;

    @MockBean
    private BillingService billingService;

    @MockBean
    private fr.smartcampus.application.service.InvitationService invitationService;

    @MockBean
    private fr.smartcampus.application.service.MfaService mfaService;

    @MockBean
    private fr.smartcampus.application.service.ApiKeyService apiKeyService;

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
    void getDashboard_shouldReturnDashboardData() throws Exception {
        Organization org = Organization.builder()
                .id(1L)
                .name("Test University")
                .slug("test-university")
                .build();

        when(organizationService.getById(1L)).thenReturn(org);
        when(billingService.getActiveSubscription(1L)).thenReturn(Optional.empty());
        when(organizationService.getMemberCount(1L)).thenReturn(10L);

        mockMvc.perform(get("/v1/portal/dashboard/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organization.name").value("Test University"))
                .andExpect(jsonPath("$.stats.activeUsers").value(10));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void getOrganization_shouldReturnOrganization() throws Exception {
        Organization org = Organization.builder()
                .id(1L)
                .name("Test University")
                .slug("test-university")
                .build();

        when(organizationService.getById(1L)).thenReturn(org);

        mockMvc.perform(get("/v1/portal/organization/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test University"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void getMembers_shouldReturnMembers() throws Exception {
        List<OrganizationMember> members = List.of(
                OrganizationMember.builder()
                        .id(1L)
                        .organizationId(1L)
                        .userId(1L)
                        .role("OWNER")
                        .build()
        );

        when(memberService.getMembers(1L)).thenReturn(members);

        mockMvc.perform(get("/v1/portal/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("OWNER"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void getBilling_shouldReturnBillingInfo() throws Exception {
        when(billingService.getActiveSubscription(1L)).thenReturn(Optional.empty());
        when(billingService.getInvoices(1L)).thenReturn(List.of());
        when(billingService.getUsage(1L)).thenReturn(java.util.Map.of());

        mockMvc.perform(get("/v1/portal/billing/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invoices").isArray());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void getApiKeys_shouldReturnApiKeys() throws Exception {
        when(apiKeyService.getApiKeys(1L)).thenReturn(List.of());

        mockMvc.perform(get("/v1/portal/api-keys/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
