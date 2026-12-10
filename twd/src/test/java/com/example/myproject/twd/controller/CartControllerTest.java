package com.example.myproject.twd.controller;

import com.example.myproject.twd.dto.CartDto;
import com.example.myproject.twd.dto.CartItemDto;
import com.example.myproject.twd.entity.Product;
import com.example.myproject.twd.repository.OrderRepository;
import com.example.myproject.twd.repository.ProductRepository;
import com.example.myproject.twd.service.HostedPaymentService;
import com.example.myproject.twd.service.OrderLifecycleService;
import com.example.myproject.twd.service.ShoppingCartService;
import com.example.myproject.twd.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private OrderRepository orderRepository;

    @MockitoBean
    private OrderLifecycleService orderLifecycleService;

    @MockitoBean
    private HostedPaymentService paymentService;

    @MockitoBean
    private ShoppingCartService shoppingCartService;

    @MockitoBean
    private UserService userService;

    @Test
    void guestAddToCartFormRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/cart/add")
                        .param("productId", "1")
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attribute("error", "Please sign in before adding items to your cart."));

        verifyNoInteractions(shoppingCartService);
    }

    @Test
    void guestAddToCartAjaxReturnsUnauthorizedWithLoginRedirect() throws Exception {
        mockMvc.perform(post("/cart/add")
                        .header("X-Requested-With", "XMLHttpRequest")
                        .param("productId", "1")
                        .param("quantity", "1"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.loginRequired").value(true))
                .andExpect(jsonPath("$.redirectUrl").value("/login"));

        verifyNoInteractions(shoppingCartService);
    }

    @Test
    void loggedInUserCanAddToCartAjax() throws Exception {
        Product product = new Product("Wireless Earbuds", "Audio", new BigDecimal("89.00"), 10, "Headphone");
        product.setId(1L);
        CartDto cart = new CartDto();
        cart.addItem(new CartItemDto(product, 1, "Default"));

        when(shoppingCartService.addWebItem(any(), eq(1L), eq(1), eq("Default"))).thenReturn(cart);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", 5L);

        mockMvc.perform(post("/cart/add")
                        .session(session)
                        .header("X-Requested-With", "XMLHttpRequest")
                        .param("productId", "1")
                        .param("quantity", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.cartCount").value(1))
                .andExpect(jsonPath("$.productName").value("Wireless Earbuds"));

        verify(shoppingCartService).addWebItem(any(), eq(1L), eq(1), eq("Default"));
    }
}
