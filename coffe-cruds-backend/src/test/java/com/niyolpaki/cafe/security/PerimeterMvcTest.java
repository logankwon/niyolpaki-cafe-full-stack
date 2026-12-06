package com.niyolpaki.cafe.security;

import com.niyolpaki.cafe.account.dao.StaffUserRepository;
import com.niyolpaki.cafe.account.entity.StaffRole;
import com.niyolpaki.cafe.account.entity.StaffUser;
import com.niyolpaki.cafe.config.SessionCookies;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PerimeterMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StaffUserRepository staffUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void users() {
        if (staffUserRepository.count() > 0) {
            return;
        }
        save("cajero", "Cajero123*", StaffRole.CAJERO);
        save("barista", "Barista123*", StaffRole.BARISTA);
    }

    @Test
    void elCatalogoPublicoNoPideSesion() throws Exception {
        mockMvc.perform(get("/coffeecore/public/specialty"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void finanzasSinCookieResponde401ConProblemDetail() throws Exception {
        mockMvc.perform(get("/coffeecore/finance/indicators"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.traceId").isNotEmpty());
    }

    @Test
    void unCuerpoInvalidoResponde400ConProblemDetail() throws Exception {
        mockMvc.perform(post("/coffeecore/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION"))
                .andExpect(jsonPath("$.traceId").isNotEmpty())
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }

    @Test
    void elCajeroNoEntraAFinanzas() throws Exception {
        String access = login("cajero", "Cajero123*");
        mockMvc.perform(get("/coffeecore/finance/indicators").cookie(new jakarta.servlet.http.Cookie(SessionCookies.ACCESS, access)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    @Test
    void elBaristaRecibeModulosSinFinanzas() throws Exception {
        String access = login("barista", "Barista123*");
        mockMvc.perform(get("/coffeecore/auth/me").cookie(new jakarta.servlet.http.Cookie(SessionCookies.ACCESS, access)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.modules", hasItem("RECETAS")))
                .andExpect(jsonPath("$.data.modules", not(hasItem("FINANZAS"))))
                .andExpect(jsonPath("$.data.accessToken").doesNotExist());
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/coffeecore/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").doesNotExist())
                .andReturn();
        return result.getResponse().getCookie(SessionCookies.ACCESS).getValue();
    }

    private void save(String username, String password, StaffRole role) {
        StaffUser user = new StaffUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFullName(username);
        user.setRole(role);
        user.setActive(true);
        staffUserRepository.save(user);
    }
}
