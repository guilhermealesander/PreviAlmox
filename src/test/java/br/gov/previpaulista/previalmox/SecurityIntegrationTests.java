package br.gov.previpaulista.previalmox;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTests {
    @Autowired MockMvc mockMvc;

    @Test
    void usuarioNaoAutenticadoDeveSerRedirecionado() throws Exception {
        mockMvc.perform(get("/produtos")).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "ALMOXARIFADO")
    void almoxarifadoNaoPodeAdministrarUsuarios() throws Exception {
        mockMvc.perform(get("/usuarios")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void administradorPodeAdministrarUsuarios() throws Exception {
        mockMvc.perform(get("/usuarios")).andExpect(status().isOk());
    }
}
