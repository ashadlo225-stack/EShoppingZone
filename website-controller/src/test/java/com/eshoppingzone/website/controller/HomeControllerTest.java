package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.OrderClient;
import com.eshoppingzone.website.client.ProductClient;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.ProductDto;
import com.eshoppingzone.website.service.WebSessionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HomeControllerTest {

    @Mock
    private ProductClient productClient;

    @Mock
    private com.eshoppingzone.website.client.ReviewClient reviewClient;

    @Mock
    private OrderClient orderClient;

    @Mock
    private WebSessionService sessionService;

    private HomeController homeController;

    @BeforeEach
    void setUp() {
        homeController = new HomeController(productClient, reviewClient, orderClient, sessionService);
    }

    @Test
    @DisplayName("Should redirect home route to products catalog")
    void shouldRedirectHomeToProducts() {
        String view = homeController.home();
        assertEquals("redirect:/products", view);
    }
}
