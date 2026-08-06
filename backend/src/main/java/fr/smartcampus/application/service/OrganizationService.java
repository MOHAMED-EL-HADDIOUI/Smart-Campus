package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Organization;
import fr.smartcampus.domain.entity.OrganizationMember;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationMemberRepository;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;

    @CacheEvict(value = "organizations", allEntries = true)
    public Organization create(Organization organization, Long ownerId) {
        if (organizationRepository.existsBySlug(organization.getSlug())) {
            throw new BadRequestException("Organization slug already exists");
        }

        organization.setTrialEndsAt(java.time.Instant.now().plusSeconds(14 * 24 * 3600L));
        organization.setSubscriptionStatus("trialing");
        Organization saved = organizationRepository.save(organization);

        // Add owner as member
        OrganizationMember owner = OrganizationMember.builder()
                .organizationId(saved.getId())
                .userId(ownerId)
                .role("OWNER")
                .isOwner(true)
                .build();
        memberRepository.save(owner);

        log.info("Organization '{}' created with owner {}", saved.getName(), ownerId);
        return saved;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "organizations", key = "#id")
    public Organization getById(Long id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", id));
    }

    @Transactional(readOnly = true)
    public Organization getBySlug(String slug) {
        return organizationRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "slug", slug));
    }

    @Transactional(readOnly = true)
    public Organization getByDomain(String domain) {
        return organizationRepository.findByDomain(domain)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "domain", domain));
    }

    @Transactional(readOnly = true)
    public Page<Organization> getAll(Pageable pageable) {
        return organizationRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Organization> getOrganizationsByUser(Long userId) {
        List<OrganizationMember> memberships = memberRepository.findByUserId(userId);
        return memberships.stream()
                .map(m -> getById(m.getOrganizationId()))
                .toList();
    }

    @CacheEvict(value = "organizations", allEntries = true)
    public Organization update(Long id, Organization updated) {
        Organization org = getById(id);
        org.setName(updated.getName());
        org.setDomain(updated.getDomain());
        org.setLogoUrl(updated.getLogoUrl());
        org.setPrimaryColor(updated.getPrimaryColor());
        return organizationRepository.save(org);
    }

    @CacheEvict(value = "organizations", allEntries = true)
    public void deactivate(Long id) {
        Organization org = getById(id);
        org.setActive(false);
        organizationRepository.save(org);
        log.info("Organization '{}' deactivated", org.getName());
    }

    @Transactional(readOnly = true)
    public long getMemberCount(Long organizationId) {
        return memberRepository.countByOrganizationId(organizationId);
    }

    @Transactional(readOnly = true)
    public boolean isMember(Long organizationId, Long userId) {
        return memberRepository.existsByOrganizationIdAndUserId(organizationId, userId);
    }

    @Transactional(readOnly = true)
    public String generateSlug(String name) {
        String baseSlug = name.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        String slug = baseSlug;
        int counter = 1;
        while (organizationRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter;
            counter++;
        }
        return slug;
    }
}
