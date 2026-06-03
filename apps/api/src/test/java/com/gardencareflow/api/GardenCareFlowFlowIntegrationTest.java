package com.gardencareflow.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gardencareflow.api.species.PlantSpecies;
import com.gardencareflow.api.species.PlantSpeciesRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class GardenCareFlowFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PlantSpeciesRepository speciesRepository;

    private UUID speciesId;

    @BeforeEach
    void seedSpecies() {
        speciesRepository.deleteAll();
        PlantSpecies alface = new PlantSpecies();
        alface.setCommonName("Alface");
        alface.setScientificName("Lactuca sativa");
        alface.setIdealSoilType("Solo leve e bem drenado");
        alface.setPhMin(6.0);
        alface.setPhMax(6.8);
        alface.setPlantingDepthCm(0.5);
        alface.setSpacingCm(25.0);
        alface.setWateringsPerWeek(3);
        alface.setAvgGerminationDays(7);
        alface.setAvgHarvestDays(45);
        alface.setNeedsTransplant(true);
        alface.setTransplantOffsetDays(25);
        alface.setSoilPreparationSteps("Afofe o solo e incorpore composto.");
        speciesId = speciesRepository.save(alface).getId();
    }

    @Test
    void protectedEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/v1/gardens"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fullHappyPath() throws Exception {
        String token = registerAndGetToken("maria@example.com");

        // Cria a horta
        UUID gardenId = extractId(perform(post("/v1/gardens"), token, Map.of(
                "name", "Canteiro da varanda",
                "type", "CANTEIRO"))
                .andExpect(status().isCreated())
                .andReturn());

        // Cria a planta a partir da espécie semeada
        LocalDate plantingDate = LocalDate.now();
        MvcResult plantResult = perform(post("/v1/plants"), token, Map.of(
                "gardenId", gardenId.toString(),
                "speciesId", speciesId.toString(),
                "plantingDate", plantingDate.toString(),
                "origin", "SEED"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SEMEADA"))
                .andExpect(jsonPath("$.wateringFrequencyDays").value(2))
                .andExpect(jsonPath("$.expectedGerminationDate").value(plantingDate.plusDays(7).toString()))
                .andExpect(jsonPath("$.expectedHarvestDate").value(plantingDate.plusDays(45).toString()))
                .andExpect(jsonPath("$.expectedTransplantDate").value(plantingDate.plusDays(25).toString()))
                .andExpect(jsonPath("$.nextWateringAt").isNotEmpty())
                .andReturn();
        UUID plantId = extractId(plantResult);

        // Há um lembrete de rega pendente
        mockMvc.perform(get("/v1/reminders?status=PENDENTE").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.type=='REGA')]").isNotEmpty());

        // Registra uma rega (com clientId para idempotência)
        UUID clientId = UUID.randomUUID();
        perform(post("/v1/plants/" + plantId + "/waterings"), token, Map.of(
                "amountMl", 250,
                "clientId", clientId.toString()))
                .andExpect(status().isCreated());

        // Reenviar a mesma rega (mesmo clientId) não duplica
        perform(post("/v1/plants/" + plantId + "/waterings"), token, Map.of(
                "amountMl", 250,
                "clientId", clientId.toString()))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/v1/plants/" + plantId + "/waterings").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void usersCannotSeeEachOthersPlants() throws Exception {
        String tokenA = registerAndGetToken("a@example.com");
        String tokenB = registerAndGetToken("b@example.com");

        UUID gardenId = extractId(perform(post("/v1/gardens"), tokenA, Map.of(
                "name", "Horta A", "type", "VASO"))
                .andReturn());
        UUID plantId = extractId(perform(post("/v1/plants"), tokenA, Map.of(
                "gardenId", gardenId.toString(),
                "speciesId", speciesId.toString(),
                "plantingDate", LocalDate.now().toString(),
                "origin", "SEED"))
                .andReturn());

        // Usuário B não enxerga a planta de A
        mockMvc.perform(get("/v1/plants/" + plantId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

    // --- helpers ---

    private String registerAndGetToken(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Tester",
                                "email", email,
                                "password", "senha12345",
                                "timezone", "America/Sao_Paulo"))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private org.springframework.test.web.servlet.ResultActions perform(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder,
            String token, Map<String, Object> body) throws Exception {
        return mockMvc.perform(builder
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private UUID extractId(MvcResult result) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return UUID.fromString(node.get("id").asText());
    }
}
