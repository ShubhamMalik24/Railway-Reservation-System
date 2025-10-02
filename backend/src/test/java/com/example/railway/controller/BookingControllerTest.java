package com.example.railway.controller;

import com.example.railway.dto.BookingRequest;
import com.example.railway.entity.Booking;
import com.example.railway.entity.Passenger;
import com.example.railway.entity.Train;
import com.example.railway.entity.User;
import com.example.railway.service.BookingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = BookingController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingService bookingService;

    @Test
    @DisplayName("GET /api/bookings returns list")
    void list_ok() throws Exception {
        User testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setRole("ROLE_USER");
        
        Booking b = new Booking(new Train("A","S","D", 1), new Passenger("P", 18, "M"), testUser, Booking.Status.BOOKED);
        b.setId(1L);
        when(bookingService.list()).thenReturn(Arrays.asList(b));

        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    @DisplayName("POST /api/bookings creates booking via ids")
    void post_ok() throws Exception {
        BookingRequest req = new BookingRequest();
        req.setPassengerId(2L);
        req.setTrainId(3L);

        User testUser = new User();
        testUser.setId(2L);
        testUser.setName("Test User 2");
        testUser.setEmail("test2@example.com");
        testUser.setRole("ROLE_USER");

        Booking saved = new Booking(new Train("A","S","D", 1), new Passenger("P", 18, "M"), testUser, Booking.Status.WAITING);
        saved.setId(99L);
        when(bookingService.bookByIds(anyLong(), anyLong())).thenReturn(saved);

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(99));
    }

    @Test
    @DisplayName("GET /api/bookings/waitinglist returns waiting list")
    void waiting_ok() throws Exception {
        when(bookingService.waitingList()).thenReturn(Arrays.asList());
        mockMvc.perform(get("/api/bookings/waitinglist"))
                .andExpect(status().isOk());
    }
}
