package com.dormfix;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:foundation;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class FoundationSecurityTest {
    @Autowired MockMvc mvc;
    @Test void homeIsPublic() throws Exception { mvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index")); }
    @Test void anonymousCannotReadRequests() throws Exception { mvc.perform(get("/student/requests")).andExpect(status().is3xxRedirection()); }
    @Test @WithMockUser(roles="STUDENT") void studentCannotAccessAdmin() throws Exception { mvc.perform(get("/admin/requests")).andExpect(status().isForbidden()); }
    @Test @WithMockUser(roles="MAINTENANCE_STAFF") void staffCannotAccessStudent() throws Exception { mvc.perform(get("/student/requests")).andExpect(status().isForbidden()); }
    @Test @WithMockUser(roles="STUDENT") void csrfIsRequired() throws Exception { mvc.perform(post("/student/requests")).andExpect(status().isForbidden()); }
}
