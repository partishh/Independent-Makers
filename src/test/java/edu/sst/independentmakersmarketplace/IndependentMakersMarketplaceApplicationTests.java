package edu.sst.independentmakersmarketplace;

import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class IndependentMakersMarketplaceApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SellerProfileRepository sellerProfileRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        // products first because of the foreign key
        productRepository.deleteAll();
        sellerProfileRepository.deleteAll();
    }

    @Test
    void createProfile() throws Exception {
        String body = """
                {
                  "shopName": "Clay Studio",
                  "email": "clay@example.test",
                  "description": "Handmade things",
                  "categories": ["ceramics"]
                }
                """;

        mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shopName").value("Clay Studio"));
    }

    @Test
    void duplicateEmailGivesConflict() throws Exception {
        String body = """
                {
                  "shopName": "Clay Studio",
                  "email": "clay@example.test",
                  "description": "Handmade things",
                  "categories": ["ceramics"]
                }
                """;

        mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidProfileGivesBadRequest() throws Exception {
        String body = """
                {
                  "shopName": "",
                  "email": "not-an-email",
                  "description": "Handmade things",
                  "categories": ["ceramics"]
                }
                """;

        mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingProfileGivesNotFound() throws Exception {
        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void missingProductGivesNotFound() throws Exception {
        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound());
    }
}
