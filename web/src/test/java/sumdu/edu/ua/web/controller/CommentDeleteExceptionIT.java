package sumdu.edu.ua.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import sumdu.edu.ua.core.exception.BookNotFoundException;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.AppInit;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = AppInit.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:it;DB_CLOSE_DELAY=-1",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
class CommentDeleteExceptionIT {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CommentService commentService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void oldCommentGives400WithMessage() throws Exception {
        doThrow(new CommentTooOldException())
                .when(commentService).delete(eq(1L), eq(2L), any(Instant.class));

        mockMvc.perform(post("/comments/delete")
                        .param("bookId", "1")
                        .param("commentId", "2")
                        .param("createdAt", "2024-01-01T00:00:00Z"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Коментар створено більше ніж 24 години тому і не може бути видалений"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void badIdsGive400() throws Exception {
        doThrow(new InvalidCommentDeleteException("bookId і commentId мають бути більші за нуль"))
                .when(commentService).delete(eq(0L), eq(2L), any(Instant.class));

        mockMvc.perform(post("/comments/delete")
                        .param("bookId", "0")
                        .param("commentId", "2")
                        .param("createdAt", "2026-01-01T00:00:00Z"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bookId і commentId мають бути більші за нуль"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void missingBookGives404() throws Exception {
        doThrow(new BookNotFoundException(9))
                .when(commentService).delete(eq(9L), eq(2L), any(Instant.class));

        mockMvc.perform(post("/comments/delete")
                        .param("bookId", "9")
                        .param("commentId", "2")
                        .param("createdAt", "2026-01-01T00:00:00Z"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Книгу з id 9 не знайдено"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void goodRequestCallsService() throws Exception {
        mockMvc.perform(post("/comments/delete")
                        .param("bookId", "1")
                        .param("commentId", "2")
                        .param("createdAt", "2026-12-11T10:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deleted").value(2));
        verify(commentService).delete(1L, 2L, Instant.parse("2026-12-11T10:00:00Z"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCanNotDelete() throws Exception {
        mockMvc.perform(post("/comments/delete")
                        .param("bookId", "1")
                        .param("commentId", "2"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(commentService);
    }

    @Test
    void guestGets401() throws Exception {
        mockMvc.perform(post("/comments/delete")
                        .param("bookId", "1")
                        .param("commentId", "2"))
                .andExpect(status().isUnauthorized());
    }
}
