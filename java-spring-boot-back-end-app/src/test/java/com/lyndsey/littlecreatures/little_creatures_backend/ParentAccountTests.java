package com.lyndsey.littlecreatures.little_creatures_backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Sends real requests through the whole app: login, PIN, and who is allowed to touch which child
@SpringBootTest
@AutoConfigureMockMvc
class ParentAccountTests {

    private static final String PASSWORD = "password1";
    private static final String CHILD = "{\"name\":\"Kid\",\"age\":5,\"starCount\":7,\"creatureChoice\":\"Llama\"}";
    private static final String CHILD_EDIT = "{\"name\":\"New Name\",\"age\":6,\"creatureChoice\":\"Dragon\"}";

    @Autowired
    private MockMvc mvc;

    private String email;
    private MockHttpSession session;

    // Every test gets its own brand new parent, logged in, with PIN 1234 already set
    @BeforeEach
    void newParentWithPin() throws Exception {
        email = newEmail();
        session = signUpAndUnlock(email);
    }

    // ---- Login ----

    @Test
    void loginGivesTheSessionANewId() throws Exception {
        MockHttpSession fresh = new MockHttpSession();
        String idBefore = fresh.getId();
        login(fresh, email, PASSWORD).andExpect(status().isOk());
        assertNotEquals(idBefore, fresh.getId());
    }

    @Test
    void fiveWrongPasswordsLockLogin() throws Exception {
        for (int i = 0; i < 5; i++) {
            login(new MockHttpSession(), email, "wrong").andExpect(status().isUnauthorized());
        }
        login(new MockHttpSession(), email, PASSWORD).andExpect(status().isTooManyRequests());
    }

    @Test
    void unknownEmailsLockTheSameWayAsRealOnes() throws Exception {
        String unknown = newEmail();
        for (int i = 0; i < 5; i++) {
            login(new MockHttpSession(), unknown, "wrong").andExpect(status().isUnauthorized());
        }
        login(new MockHttpSession(), unknown, "wrong").andExpect(status().isTooManyRequests());
    }

    @Test
    void aCorrectPasswordResetsTheCount() throws Exception {
        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < 4; i++) {
                login(new MockHttpSession(), email, "wrong").andExpect(status().isUnauthorized());
            }
            login(new MockHttpSession(), email, PASSWORD).andExpect(status().isOk());
        }
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        mvc.perform(post("/parent/logout").session(session)).andExpect(status().isOk());
        assertTrue(session.isInvalid());
    }

    @Test
    void deletingAnAccountRemovesItAndEndsTheSession() throws Exception {
        createChild(session);
        mvc.perform(delete("/parent/deleteParent").session(session)).andExpect(status().isOk());
        assertTrue(session.isInvalid());
        login(new MockHttpSession(), email, PASSWORD).andExpect(status().isUnauthorized());
    }

    // ---- PIN ----

    @Test
    void aNewLoginStartsLockedAndTheRightPinUnlocksIt() throws Exception {
        MockHttpSession fresh = new MockHttpSession();
        login(fresh, email, PASSWORD);

        send(post("/parent/child"), fresh, CHILD).andExpect(status().isForbidden());
        send(post("/parent/pin/verify"), fresh, "{\"pin\":\"9999\"}").andExpect(status().isForbidden());
        send(post("/parent/pin/verify"), fresh, "{\"pin\":\"1234\"}").andExpect(status().isOk());
        send(post("/parent/child"), fresh, CHILD).andExpect(status().isOk());
    }

    @Test
    void fiveWrongPinsLockPinEntry() throws Exception {
        for (int i = 0; i < 5; i++) {
            send(post("/parent/pin/verify"), session, "{\"pin\":\"9999\"}").andExpect(status().isForbidden());
        }
        send(post("/parent/pin/verify"), session, "{\"pin\":\"1234\"}").andExpect(status().isTooManyRequests());
    }

    @Test
    void fiveWrongPasswordsLockPinReset() throws Exception {
        for (int i = 0; i < 5; i++) {
            resetPin("wrong").andExpect(status().isForbidden());
        }
        resetPin(PASSWORD).andExpect(status().isTooManyRequests());
    }

    @Test
    void theAccountPasswordCanResetThePin() throws Exception {
        resetPin(PASSWORD).andExpect(status().isOk());
        send(post("/parent/pin/verify"), session, "{\"pin\":\"5678\"}").andExpect(status().isOk());
    }

    // ---- Child ownership ----

    @Test
    void aParentCanEditAndDeleteTheirOwnChild() throws Exception {
        String childId = createChild(session);

        send(put("/child/" + childId), session, CHILD_EDIT)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"));
        mvc.perform(delete("/child/" + childId).session(session)).andExpect(status().isOk());
        mvc.perform(get("/parent/childList").session(session)).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void aParentCannotTouchAnotherParentsChild() throws Exception {
        String childId = createChild(session);
        MockHttpSession otherParent = signUpAndUnlock(newEmail());

        send(put("/child/" + childId), otherParent, CHILD_EDIT).andExpect(status().isNotFound());
        mvc.perform(delete("/child/" + childId).session(otherParent)).andExpect(status().isNotFound());

        mvc.perform(get("/parent/childList").session(session)).andExpect(jsonPath("$[0].name").value("Kid"));
    }

    @Test
    void strangersCannotReadOrChangeAnything() throws Exception {
        String childId = createChild(session);

        send(put("/child/" + childId), new MockHttpSession(), CHILD_EDIT).andExpect(status().isUnauthorized());
        mvc.perform(delete("/child/" + childId)).andExpect(status().isUnauthorized());
        mvc.perform(get("/parent/childList")).andExpect(status().isUnauthorized());
        // these public lookups were removed
        mvc.perform(get("/child/" + childId)).andExpect(status().is4xxClientError());
        mvc.perform(get("/parent/1")).andExpect(status().is4xxClientError());
    }

    @Test
    void editingAChildWithoutSendingStarsKeepsThem() throws Exception {
        String childId = createChild(session);
        send(put("/child/" + childId), session, CHILD_EDIT).andExpect(jsonPath("$.starCount").value(7));
    }

    // ---- Requests from other websites ----

    @Test
    void onlyOurOwnWebsiteMaySendRequests() throws Exception {
        mvc.perform(post("/parent/pin/lock").session(session).header("Origin", "https://evil.example"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/parent/pin/lock").session(session).header("Origin", "http://localhost:5173"))
                .andExpect(status().isOk());
    }

    // ---- Helpers ----

    private String newEmail() {
        return UUID.randomUUID() + "@example.com";
    }

    private ResultActions send(MockHttpServletRequestBuilder request, MockHttpSession session, String json) throws Exception {
        return mvc.perform(request.session(session).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions login(MockHttpSession session, String email, String password) throws Exception {
        return send(post("/parent/login"), session, "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}");
    }

    private ResultActions resetPin(String password) throws Exception {
        return send(post("/parent/pin/reset"), session, "{\"password\":\"" + password + "\",\"newPin\":\"5678\"}");
    }

    private MockHttpSession signUpAndUnlock(String email) throws Exception {
        MockHttpSession newSession = new MockHttpSession();
        send(post("/parent"), newSession, "{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD
                + "\",\"firstName\":\"Test\",\"lastName\":\"Parent\"}").andExpect(status().isOk());
        login(newSession, email, PASSWORD).andExpect(status().isOk());
        send(post("/parent/pin"), newSession, "{\"pin\":\"1234\"}").andExpect(status().isOk());
        return newSession;
    }

    private String createChild(MockHttpSession session) throws Exception {
        String json = send(post("/parent/child"), session, CHILD)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.replaceAll(".*\"childId\":(\\d+).*", "$1");
    }
}
