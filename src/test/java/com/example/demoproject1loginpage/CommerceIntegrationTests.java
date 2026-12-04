package com.example.demoproject1loginpage;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest @AutoConfigureMockMvc
class CommerceIntegrationTests {
    @Autowired private MockMvc mvc;

    @Test
    void productCatalogueIsPublicAndProductWritesRequireAdmin() throws Exception {
        mvc.perform(get("/api/products")).andExpect(status().isOk()).andExpect(jsonPath("$.items[0].id").exists())
                .andExpect(jsonPath("$.totalItems").value(org.hamcrest.Matchers.greaterThanOrEqualTo(30)));
        mvc.perform(get("/api/products/1")).andExpect(status().isOk()).andExpect(jsonPath("$.name").exists());
        mvc.perform(get("/api/categories")).andExpect(status().isOk()).andExpect(jsonPath("$[0].name").exists());
        mvc.perform(get("/api/products").param("search", "keyboard").param("sort", "price_asc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Mechanical Keyboard"));
        mvc.perform(get("/api/products").param("page", "1").param("size", "5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page").value(1)).andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.items.length()").value(5));
        mvc.perform(get("/api/products").param("minPrice", "100").param("maxPrice", "10"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.requestId").exists());
        mvc.perform(get("/api/products").param("minPrice", "not-a-price"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(post("/api/admin/products").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Nope\",\"price\":5,\"stock\":1,\"categoryId\":1}"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401))
                .andExpect(header().exists("X-Request-ID"));
    }

    @Test
    void cartTotalsAreServerCalculatedAndCheckoutRetriesReturnSameOrder() throws Exception {
        String username = "shopuser" + System.nanoTime();
        mvc.perform(post("/api/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated());
        MvcResult login = mvc.perform(post("/api/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"password123\"}"))
                .andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(post("/api/admin/products").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Customer Product\",\"price\":5,\"stock\":1,\"categoryId\":1}"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        mvc.perform(get("/api/admin/stats").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/api/cart/items/1").session(session).contentType(MediaType.APPLICATION_JSON)
                .content("{\"quantity\":1}"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        mvc.perform(post("/api/cart/items/1").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"quantity\":2}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.total").value(49.98));
        mvc.perform(put("/api/cart/items/1").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"quantity\":3}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].quantity").value(3))
                .andExpect(jsonPath("$.total").value(74.97));
        mvc.perform(delete("/api/cart/items/1").session(session).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(0));
        mvc.perform(post("/api/cart/items/1").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"quantity\":2}"))
                .andExpect(status().isOk());
        MvcResult first = mvc.perform(post("/api/orders/checkout").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"checkoutToken\":\"retry-test-" + username + "\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.items[0].unitPrice").value(24.99)).andReturn();
        String orderId = com.jayway.jsonpath.JsonPath.read(first.getResponse().getContentAsString(), "$.id").toString();
        mvc.perform(post("/api/orders/checkout").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"checkoutToken\":\"retry-test-" + username + "\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(Long.valueOf(orderId)));
        mvc.perform(get("/api/orders").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(Long.valueOf(orderId)));
        mvc.perform(get("/api/orders/" + orderId).session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(Long.valueOf(orderId)));
        mvc.perform(get("/api/cart").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(0));

        String otherUser = "other" + System.nanoTime();
        mvc.perform(post("/api/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + otherUser + "\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated());
        MockHttpSession otherSession = (MockHttpSession) mvc.perform(post("/api/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + otherUser + "\",\"password\":\"password123\"}"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
        mvc.perform(get("/api/orders").session(otherSession)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/orders/" + orderId).session(otherSession)).andExpect(status().isNotFound());
    }

    @Test
    void logoutInvalidatesAuthenticatedSession() throws Exception {
        String username = "logout" + System.nanoTime();
        mvc.perform(post("/api/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated());
        MockHttpSession session = (MockHttpSession) mvc.perform(post("/api/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"password123\"}"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
        mvc.perform(get("/api/account").session(session)).andExpect(status().isOk());
        mvc.perform(post("/api/logout").session(session).with(csrf())).andExpect(status().isOk());
        mvc.perform(get("/api/account").session(session)).andExpect(status().isUnauthorized());
    }

    @Test
    void adminCanManageCategoriesAndViewStoreData() throws Exception {
        MockHttpSession admin = (MockHttpSession) mvc.perform(post("/api/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
        MvcResult created = mvc.perform(post("/api/admin/categories").session(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Test Category\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists()).andReturn();
        Number categoryId = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.id");
        Long id = categoryId.longValue();
        mvc.perform(put("/api/admin/categories/" + id).session(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Renamed Category\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Renamed Category"));
        mvc.perform(get("/api/admin/stats").session(admin)).andExpect(status().isOk()).andExpect(jsonPath("$.products").value(36));
        mvc.perform(get("/api/admin/orders").session(admin)).andExpect(status().isOk());
        MvcResult product = mvc.perform(post("/api/admin/products").session(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Category Test Product\",\"description\":\"temporary\",\"price\":5,\"stock\":2,\"categoryId\":" + id + "}"))
                .andExpect(status().isCreated()).andReturn();
        Number productId = com.jayway.jsonpath.JsonPath.read(product.getResponse().getContentAsString(), "$.id");
        mvc.perform(delete("/api/admin/categories/" + id).session(admin).with(csrf())).andExpect(status().isConflict());
        mvc.perform(delete("/api/admin/products/" + productId.longValue()).session(admin).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(delete("/api/admin/categories/" + id).session(admin).with(csrf())).andExpect(status().isNoContent());
    }
}
