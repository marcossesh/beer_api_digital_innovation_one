package one.digitalinnovation.beerstock.service;

import one.digitalinnovation.beerstock.builder.BeerDTOBuilder;
import one.digitalinnovation.beerstock.dto.BeerDTO;
import one.digitalinnovation.beerstock.entity.Beer;
import one.digitalinnovation.beerstock.exception.BeerAlreadyRegisteredException;
import one.digitalinnovation.beerstock.exception.BeerNotFoundException;
import one.digitalinnovation.beerstock.exception.BeerStockExceededException;
import one.digitalinnovation.beerstock.mapper.BeerMapper;
import one.digitalinnovation.beerstock.repository.BeerRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BeerServiceTest {

    //builder() is not supported yet
    @Mock
    private BeerRepository beerRepository;

    @Mock
    private BeerMapper beerMapper;

    @InjectMocks
    private BeerService beerService;

    private final Beer beerWithWrongID = BeerDTOBuilder.builder().id(2L).toBeer();

    private final Beer beerWithCorrectID = BeerDTOBuilder.builder().id(1L).toBeer();

    @Test
    void whenBeerInformedThenItShouldBeCreated() throws BeerAlreadyRegisteredException {
        // given
        BeerDTO beerDTO = BeerDTOBuilder.builder().build();
        Beer expectedSavedBeer = BeerDTOBuilder.builder().toBeer();

        when(beerMapper.toModel(beerDTO)).thenReturn(expectedSavedBeer);
        when(beerRepository.findByName(expectedSavedBeer.getName())).thenReturn(Optional.empty());
        when(beerRepository.save(expectedSavedBeer)).thenReturn(expectedSavedBeer);
        when(beerMapper.toDTO(expectedSavedBeer)).thenReturn(beerDTO);

        // when
        BeerDTO createdBeerDTO = beerService.createBeer(beerDTO);

    // then
    org.junit.jupiter.api.Assertions.assertNotNull(createdBeerDTO);
    assertEquals(expectedSavedBeer.getName(), createdBeerDTO.getName());
    assertEquals(expectedSavedBeer.getQuantity(), createdBeerDTO.getQuantity());

        verify(beerMapper, times(1)).toModel(beerDTO);
        verify(beerRepository, times(1)).findByName(expectedSavedBeer.getName());
        verify(beerRepository, times(1)).save(expectedSavedBeer);
        verify(beerMapper, times(1)).toDTO(expectedSavedBeer);
    }

    @Test
    void whenAlreadyRegisteredBeerInformedThenAnExceptionShouldBeThrown() {
        // given
        BeerDTO beerDTO = BeerDTOBuilder.builder().build();
        Beer duplicatedBeer = BeerDTOBuilder.builder().toBeer();

        when(beerRepository.findByName(duplicatedBeer.getName())).thenReturn(Optional.of(duplicatedBeer));

        // when / then
        assertThrows(BeerAlreadyRegisteredException.class, () -> beerService.createBeer(beerDTO));

        verify(beerRepository, times(1)).findByName(duplicatedBeer.getName());
        verify(beerRepository, never()).save(duplicatedBeer);
    }

    @Test
    void whenValidBeerNameIsGivenThenReturnABeer() throws BeerNotFoundException {
        // given
        Beer expectedFoundBeer = BeerDTOBuilder.builder().toBeer();
        BeerDTO expectedFoundBeerDTO = BeerDTOBuilder.builder().build();

        when(beerRepository.findByName(expectedFoundBeer.getName())).thenReturn(Optional.of(expectedFoundBeer));
        when(beerMapper.toDTO(expectedFoundBeer)).thenReturn(expectedFoundBeerDTO);

        // when
        BeerDTO foundBeerDTO = beerService.findByName(expectedFoundBeer.getName());

    // then
    org.junit.jupiter.api.Assertions.assertNotNull(foundBeerDTO);
    assertEquals(expectedFoundBeerDTO.getName(), foundBeerDTO.getName());
    assertEquals(expectedFoundBeerDTO.getQuantity(), foundBeerDTO.getQuantity());

        verify(beerRepository, times(1)).findByName(expectedFoundBeer.getName());
        verify(beerMapper, times(1)).toDTO(expectedFoundBeer);
    }

    @Test
    void whenInvalidBeerNameIsGivenThenThrowBeerNotFoundException() {
        // given
        String invalidName = "invalid-beer";

        when(beerRepository.findByName(invalidName)).thenReturn(Optional.empty());

        // when / then
        assertThrows(BeerNotFoundException.class, () -> beerService.findByName(invalidName));

        verify(beerRepository, times(1)).findByName(invalidName);
    }

    @Test
    void whenIncrementIsCalledThenReturnUpdatedBeer() throws BeerNotFoundException, BeerStockExceededException {
        // given
        Long id = 1L;
        int quantityToIncrement = 5;
        Beer beer = BeerDTOBuilder.builder().id(id).max(50).quantity(10).toBeer();
        Beer updatedBeer = BeerDTOBuilder.builder().id(id).max(50).quantity(15).toBeer();
        BeerDTO updatedBeerDTO = BeerDTOBuilder.builder().id(id).quantity(15).build();

        when(beerRepository.findById(id)).thenReturn(Optional.of(beer));
        when(beerRepository.save(any(Beer.class))).thenReturn(updatedBeer);
        when(beerMapper.toDTO(updatedBeer)).thenReturn(updatedBeerDTO);

        // when
        BeerDTO result = beerService.increment(id, quantityToIncrement);

    // then
    org.junit.jupiter.api.Assertions.assertNotNull(result);
    assertEquals(15, result.getQuantity());

    verify(beerRepository, times(1)).findById(id);
    verify(beerRepository, times(1)).save(Mockito.any(Beer.class));
    verify(beerMapper, times(1)).toDTO(updatedBeer);
    }

    @Test
    void whenIncrementIsGreaterThanMaxThenThrowBeerStockExceededException() {
        // given
        Long id = 1L;
        int quantityToIncrement = 100;
        Beer beer = BeerDTOBuilder.builder().id(id).max(50).quantity(10).toBeer();

        when(beerRepository.findById(id)).thenReturn(Optional.of(beer));

        // when / then
    assertThrows(BeerStockExceededException.class, () -> beerService.increment(id, quantityToIncrement));

    verify(beerRepository, times(1)).findById(id);
    }

}
