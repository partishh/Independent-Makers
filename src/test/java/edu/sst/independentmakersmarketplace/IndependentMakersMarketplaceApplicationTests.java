package edu.sst.independentmakersmarketplace;

import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class IndependentMakersMarketplaceApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SellerProfileRepository sellerProfileRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        productRepository.deleteAll();
        sellerProfileRepository.deleteAll();
    }

    @Test
    void sampleWalkthroughAndFullCrudLifecycle() throws Exception {
        // 1. Create Clay Studio (201)
        String profilePayload = """
                {
                  "shopName": "Clay Studio",
                  "email": "clay@example.test",
                  "description": "Makes ceramic kitchenware",
                  "categories": ["ceramics"]
                }
                """;
        MvcResult profileResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profilePayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shopName", is("Clay Studio")))
                .andExpect(jsonPath("$.email", is("clay@example.test")))
                .andExpect(jsonPath("$.categories", containsInAnyOrder("ceramics")))
                .andReturn();

        long clayId = readId(profileResult);

        // 2. Create Glazed tea mug under Clay Studio (201)
        String productPayload = """
                {
                  "name": "Glazed tea mug",
                  "description": "Handmade blue stoneware mug",
                  "tags": ["drinkware"],
                  "sellerId": %d
                }
                """.formatted(clayId);
        MvcResult productResult = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Glazed tea mug")))
                .andExpect(jsonPath("$.sellerId", is((int) clayId)))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("drinkware")))
                .andReturn();

        long mugId = readId(productResult);

        // 3. List & Get by ID return DTOs
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) clayId)));

        mockMvc.perform(get("/api/profiles/{id}", clayId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName", is("Clay Studio")));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) mugId)));

        mockMvc.perform(get("/api/listings/{id}", mugId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Glazed tea mug")));

        // 4. Mixed-case tag search and owner lookup
        mockMvc.perform(get("/api/profiles/search").param("tag", "CeRaMiCs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].shopName", is("Clay Studio")));

        mockMvc.perform(get("/api/listings/search").param("tag", "DRINKWARE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Glazed tea mug")));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", clayId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Glazed tea mug")));

        // 5. PATCH single field & explicit null preserve untouched fields
        mockMvc.perform(patch("/api/profiles/{id}", clayId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Makes wheel-thrown ceramic kitchenware",
                                  "shopName": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName", is("Clay Studio")))
                .andExpect(jsonPath("$.email", is("clay@example.test")))
                .andExpect(jsonPath("$.description", is("Makes wheel-thrown ceramic kitchenware")))
                .andExpect(jsonPath("$.categories", containsInAnyOrder("ceramics")));

        mockMvc.perform(patch("/api/listings/{id}", mugId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Handmade cobalt stoneware mug",
                                  "name": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Glazed tea mug")))
                .andExpect(jsonPath("$.description", is("Handmade cobalt stoneware mug")))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("drinkware")))
                .andExpect(jsonPath("$.sellerId", is((int) clayId)));

        // 6. PUT supplies full editable state and preserves ID
        mockMvc.perform(put("/api/profiles/{id}", clayId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Clay & Kiln Studio",
                                  "email": "studio@example.test",
                                  "description": "Small-batch stoneware pottery",
                                  "categories": ["ceramics", "pottery"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) clayId)))
                .andExpect(jsonPath("$.shopName", is("Clay & Kiln Studio")))
                .andExpect(jsonPath("$.categories", containsInAnyOrder("ceramics", "pottery")));

        mockMvc.perform(put("/api/listings/{id}", mugId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Speckled tea mug",
                                  "description": "Wheel-thrown stoneware mug",
                                  "tags": ["drinkware", "ceramics"],
                                  "sellerId": %d
                                }
                                """.formatted(clayId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) mugId)))
                .andExpect(jsonPath("$.name", is("Speckled tea mug")))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("drinkware", "ceramics")));
    }

    @Test
    void errorCodesEmptySearchesAndDuplicateChecks() throws Exception {
        // Empty lists and no-match searches return 200 []
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Missing profile, listing, and owner return 404
        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Orphan Bowl",
                                  "description": "No owner",
                                  "tags": ["ceramics"],
                                  "sellerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        // Invalid inputs return 400
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "",
                                  "email": "not-an-email",
                                  "description": "desc"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isBadRequest());

        // Create two profiles -> duplicate email (case-insensitive) returns 409
        MvcResult first = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Woodcraft",
                                  "email": "wood@example.test",
                                  "description": "Walnut boards",
                                  "categories": ["woodworking"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long firstId = readId(first);

        // Existing owner with zero listings returns 200 []
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", firstId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Another Shop",
                                  "email": "WOOD@EXAMPLE.TEST",
                                  "description": "Duplicate email"
                                }
                                """))
                .andExpect(status().isConflict());

        MvcResult second = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Linen Loom",
                                  "email": "linen@example.test",
                                  "description": "Woven textiles",
                                  "categories": ["textiles"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long secondId = readId(second);

        mockMvc.perform(patch("/api/profiles/{id}", secondId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "wood@example.test"
                                }
                                """))
                .andExpect(status().isConflict());

        // Invalid blank patch returns 400
        mockMvc.perform(patch("/api/profiles/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "   "
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    private long readId(MvcResult result) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }
}
