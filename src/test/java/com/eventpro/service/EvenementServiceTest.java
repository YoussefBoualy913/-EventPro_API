
package com.eventpro.service;

import com.eventpro.dto.request.EvenementRequest;
import com.eventpro.dto.request.TicketCategoriesPerEventRequest;
import com.eventpro.dto.response.EvenementResponse;
import com.eventpro.entity.Evenement;
import com.eventpro.entity.Organisateur;
import com.eventpro.entity.TicketCategory;
import com.eventpro.exception.EvenementNotFoundException;
import com.eventpro.exception.OrganisateurNotFoundException;
import com.eventpro.exception.TicketCategoryNotFoundException;
import com.eventpro.mapper.EvenementMapper;
import com.eventpro.repository.EvenementRepository;
import com.eventpro.repository.OrganisateurRepository;
import com.eventpro.repository.TicketCategoryRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvenementServiceTest {

    @Mock
    private EvenementRepository evenementRepository;

    @Mock
    private EvenementMapper evenementMapper;

    @Mock
    private OrganisateurRepository organisateurRepository;

    @Mock
    private TicketCategoryRepository ticketCategoryRepository;

    @InjectMocks
    private EvenementService evenementService;

    private UUID evenementId;
    private UUID organisateurId;
    private UUID categorieId;

    private Evenement evenement;
    private Organisateur organisateur;
    private TicketCategory ticketCategory;
    private EvenementRequest request;
    private EvenementResponse response;

    @BeforeEach
    void setUp() {
        evenementId = UUID.randomUUID();
        organisateurId = UUID.randomUUID();
        categorieId = UUID.randomUUID();

        evenement = new Evenement();
        evenement.setCategories(new ArrayList<>());

        organisateur = new Organisateur();
        ticketCategory = new TicketCategory();

        request = new EvenementRequest();
        request.setOrganisateurId(organisateurId);

        response = new EvenementResponse();
    }


    // test creer evenement

    @Test
    void creerEvenement_Success() {

        TicketCategoriesPerEventRequest categorieRequest =
                mock(TicketCategoriesPerEventRequest.class);

        when(categorieRequest.getTicketCategorieId())
                .thenReturn(categorieId);

        request.setCategories(List.of(categorieRequest));

        when(organisateurRepository.findById(organisateurId))
                .thenReturn(Optional.of(organisateur));

        when(evenementMapper.toEntity(request))
                .thenReturn(evenement);

        when(ticketCategoryRepository.findById(categorieId))
                .thenReturn(Optional.of(ticketCategory));

        when(evenementRepository.save(any(Evenement.class)))
                .thenReturn(evenement);

        when(evenementMapper.toResponse(evenement))
                .thenReturn(response);

        EvenementResponse result =
                evenementService.creerEvenement(request);

        assertNotNull(result);
        assertEquals(response, result);

        assertEquals(organisateur, evenement.getOrganisateur());
        assertEquals(1, evenement.getCategories().size());

        verify(organisateurRepository).findById(organisateurId);
        verify(ticketCategoryRepository).findById(categorieId);
        verify(evenementRepository).save(evenement);
        verify(evenementMapper).toResponse(evenement);
    }

    @Test
    void creerEvenement_OrganisateurNotFound() {

        when(organisateurRepository.findById(organisateurId))
                .thenReturn(Optional.empty());

        assertThrows(
                OrganisateurNotFoundException.class,
                () -> evenementService.creerEvenement(request)
        );

        verify(evenementRepository, never()).save(any());
    }

    @Test
    void creerEvenement_CategorieIdNull() {

        TicketCategoriesPerEventRequest categorieRequest =
                mock(TicketCategoriesPerEventRequest.class);

        when(categorieRequest.getTicketCategorieId())
                .thenReturn(null);

        request.setCategories(List.of(categorieRequest));

        when(organisateurRepository.findById(organisateurId))
                .thenReturn(Optional.of(organisateur));

        when(evenementMapper.toEntity(request))
                .thenReturn(evenement);

        assertThrows(
                IllegalArgumentException.class,
                () -> evenementService.creerEvenement(request)
        );

        verify(evenementRepository, never()).save(any());
    }

    @Test
    void creerEvenement_CategorieNotFound() {

        TicketCategoriesPerEventRequest categorieRequest =
                mock(TicketCategoriesPerEventRequest.class);

        when(categorieRequest.getTicketCategorieId())
                .thenReturn(categorieId);

        request.setCategories(List.of(categorieRequest));

        when(organisateurRepository.findById(organisateurId))
                .thenReturn(Optional.of(organisateur));

        when(evenementMapper.toEntity(request))
                .thenReturn(evenement);

        when(ticketCategoryRepository.findById(categorieId))
                .thenReturn(Optional.empty());

        assertThrows(
                TicketCategoryNotFoundException.class,
                () -> evenementService.creerEvenement(request)
        );

        verify(evenementRepository, never()).save(any());
    }


    // test get all evenements


    @Test
    void getAllEvenements_Success() {

        Evenement evenement2 = new Evenement();
        EvenementResponse response2 = new EvenementResponse();

        when(evenementRepository.findAll())
                .thenReturn(List.of(evenement, evenement2));

        when(evenementMapper.toResponse(evenement))
                .thenReturn(response);

        when(evenementMapper.toResponse(evenement2))
                .thenReturn(response2);

        List<EvenementResponse> result =
                evenementService.getAllEvenements();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(response, result.get(0));
        assertEquals(response2, result.get(1));

        verify(evenementRepository).findAll();
        verify(evenementMapper, times(2)).toResponse(any());
    }

    @Test
    void getAllEvenements_EmptyList() {

        when(evenementRepository.findAll())
                .thenReturn(List.of());

        List<EvenementResponse> result =
                evenementService.getAllEvenements();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(evenementRepository).findAll();
        verify(evenementMapper, never()).toResponse(any());
    }


    // test get evenement by id


    @Test
    void getEvenementById_Success() {

        when(evenementRepository.findById(evenementId))
                .thenReturn(Optional.of(evenement));

        when(evenementMapper.toResponse(evenement))
                .thenReturn(response);

        EvenementResponse result =
                evenementService.getEvenementById(evenementId);

        assertNotNull(result);
        assertEquals(response, result);

        verify(evenementRepository).findById(evenementId);
        verify(evenementMapper).toResponse(evenement);
    }


    // test update evenement
    // ==============================

    @Test
    void updateEvenement_Success() {

        when(evenementRepository.findById(evenementId))
                .thenReturn(Optional.of(evenement));

        when(evenementRepository.save(evenement))
                .thenReturn(evenement);

        when(evenementMapper.toResponse(evenement))
                .thenReturn(response);

        EvenementResponse result =
                evenementService.updateEvenement(evenementId, request);

        assertNotNull(result);
        assertEquals(response, result);

        verify(evenementMapper)
                .updateEvenementFromDTO(request, evenement);

        verify(evenementRepository).save(evenement);
    }

    @Test
    void updateEvenement_EvenementNotFound() {

        when(evenementRepository.findById(evenementId))
                .thenReturn(Optional.empty());

        assertThrows(
                EvenementNotFoundException.class,
                () -> evenementService.updateEvenement(evenementId, request)
        );

        verify(evenementRepository, never()).save(any());
        verify(evenementMapper, never())
                .updateEvenementFromDTO(any(), any());
    }


    // test delete evenement

    @Test
    void deleteEvenement_Success() {

        when(evenementRepository.findById(evenementId))
                .thenReturn(Optional.of(evenement));

        assertDoesNotThrow(
                () -> evenementService.deleteEvenement(evenementId)
        );

        verify(evenementRepository).findById(evenementId);
        verify(evenementRepository).delete(evenement);
    }

    @Test
    void deleteEvenement_EvenementNotFound() {

        when(evenementRepository.findById(evenementId))
                .thenReturn(Optional.empty());

        assertThrows(
                EvenementNotFoundException.class,
                () -> evenementService.deleteEvenement(evenementId)
        );

        verify(evenementRepository, never()).delete(any());
    }
}
