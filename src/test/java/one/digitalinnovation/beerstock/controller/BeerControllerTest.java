package one.digitalinnovation.beerstock.controller;

import one.digitalinnovation.beerstock.builder.BeerDTOBuilder;
import one.digitalinnovation.beerstock.dto.BeerDTO;
import one.digitalinnovation.beerstock.dto.QuantityDTO;
import one.digitalinnovation.beerstock.exception.BeerNotFoundException;
import one.digitalinnovation.beerstock.exception.BeerStockExceededException;
import one.digitalinnovation.beerstock.service.BeerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.json.MappingJackson2JsonView;

import java.util.Collections;

import static one.digitalinnovation.beerstock.utils.JsonConvertionUtils.asJsonString;
import static org.hamcrest.core.Is.is;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class BeerControllerTest {

    private static final String BEER_API_URL_PATH = "/api/v1/beers";
    private static final long VALID_BEER_ID = 1L;
    private static final long INVALID_BEER_ID = 2l;
    private static final String BEER_API_SUBPATH_INCREMENT_URL = "/increment";
    private static final String BEER_API_SUBPATH_DECREMENT_URL = "/decrement";

    private MockMvc mockMvc;

    @Mock
    private BeerService beerService;

    @InjectMocks
    private BeerController beerController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(beerController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setViewResolvers((s, locale) -> new MappingJackson2JsonView())
                .build();
    }

    @Test
    void whenPOSTIsCalledThenABeerIsCreated() throws Exception {
        // given
    BeerDTO beerDTO = BeerDTOBuilder.builder().toBeerDTO();

        // when
        when(beerService.createBeer(beerDTO)).thenReturn(beerDTO);

        // then
    mockMvc.perform(post(BEER_API_URL_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(beerDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is(beerDTO.getName())))
                .andExpect(jsonPath("$.brand", is(beerDTO.getBrand())))
                .andExpect(jsonPath("$.type", is(beerDTO.getType().toString())));
}

    @Test
    void whenPOSTIsCalledWithoutRequiredFieldThenAnErrorIsReturned() throws Exception {
        // given
    BeerDTO beerDTO = BeerDTOBuilder.builder().toBeerDTO();
        beerDTO.setBrand(null);

        // then
        mockMvc.perform(post(BEER_API_URL_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(beerDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenIncrementIsCalledThenOkStatusIsReturned() throws Exception {
        // given
        int quantityToIncrement = 10;
    BeerDTO beerDTO = BeerDTOBuilder.builder().toBeerDTO();

        // when
    when(beerService.increment(VALID_BEER_ID, quantityToIncrement)).thenReturn(beerDTO);

    // then
    mockMvc.perform(MockMvcRequestBuilders.patch(BEER_API_URL_PATH + "/" + VALID_BEER_ID + BEER_API_SUBPATH_INCREMENT_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(asJsonString(Map.of("quantity", quantityToIncrement))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name", is(beerDTO.getName())))
        .andExpect(jsonPath("$.brand", is(beerDTO.getBrand())))
        .andExpect(jsonPath("$.type", is(beerDTO.getType().toString())));
    }

    @Test
    void whenIncrementIsCalledThenReturnBadRequestWhenExceeding() throws Exception {
        // given
        int quantityToIncrement = 1000;

        // when
        when(beerService.increment(VALID_BEER_ID, quantityToIncrement)).thenThrow(new one.digitalinnovation.beerstock.exception.BeerStockExceededException(VALID_BEER_ID, quantityToIncrement));

        // then
        mockMvc.perform(MockMvcRequestBuilders.patch(BEER_API_URL_PATH + "/" + VALID_BEER_ID + BEER_API_SUBPATH_INCREMENT_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(Map.of("quantity", quantityToIncrement))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenIncrementIsCalledThenReturnNotFoundWhenBeerDoesntExist() throws Exception {
        // given
        int quantityToIncrement = 5;

        // when
        when(beerService.increment(INVALID_BEER_ID, quantityToIncrement)).thenThrow(new one.digitalinnovation.beerstock.exception.BeerNotFoundException(INVALID_BEER_ID));

        // then
        mockMvc.perform(MockMvcRequestBuilders.patch(BEER_API_URL_PATH + "/" + INVALID_BEER_ID + BEER_API_SUBPATH_INCREMENT_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(Map.of("quantity", quantityToIncrement))))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenPOSTIsCalledThenReturnBadRequestWhenBeerAlreadyRegistered() throws Exception {
        // given
    BeerDTO beerDTO = BeerDTOBuilder.builder().toBeerDTO();

        // when
        when(beerService.createBeer(beerDTO)).thenThrow(new one.digitalinnovation.beerstock.exception.BeerAlreadyRegisteredException(beerDTO.getName()));

        // then
        mockMvc.perform(post(BEER_API_URL_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(beerDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenDELETEIsCalledThenReturnNotFoundWhenBeerDoesntExist() throws Exception {
        // when
        doThrow(new one.digitalinnovation.beerstock.exception.BeerNotFoundException(INVALID_BEER_ID)).when(beerService).deleteById(INVALID_BEER_ID);

        // then
        mockMvc.perform(MockMvcRequestBuilders.delete(BEER_API_URL_PATH + "/" + INVALID_BEER_ID))
                .andExpect(status().isNotFound());
    }

}