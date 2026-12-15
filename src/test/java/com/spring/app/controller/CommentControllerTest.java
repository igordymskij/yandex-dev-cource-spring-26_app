package com.spring.app.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.spring.app.config.TestConfig;
import com.spring.app.config.WebConfig;

/**
 * MVC-тесты контроллера комментариев.
 */
@WebAppConfiguration
@SpringJUnitWebConfig(classes = {TestConfig.class, WebConfig.class})
@Transactional
class CommentControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void createCommentReturnsSavedComment() throws Exception {
        long postId = createPost();

        mockMvc.perform(post("/api/posts/{postId}/comments", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Комментарий\",\"postId\":" + postId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.text").value("Комментарий"))
                .andExpect(jsonPath("$.postId").value(postId));
    }

    @Test
    void getCommentsReturnsArray() throws Exception {
        long postId = createPost();
        createComment(postId, "Первый");
        createComment(postId, "Второй");

        mockMvc.perform(get("/api/posts/{postId}/comments", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getCommentsWithInvalidIdReturnsEmptyArray() throws Exception {
        mockMvc.perform(get("/api/posts/{postId}/comments", "undefined"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getCommentReturnsComment() throws Exception {
        long postId = createPost();
        long commentId = createComment(postId, "Текст");

        mockMvc.perform(get("/api/posts/{postId}/comments/{commentId}", postId, commentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(commentId));
    }

    @Test
    void getCommentReturns404WhenBelongsToAnotherPost() throws Exception {
        long firstPostId = createPost();
        long secondPostId = createPost();
        long commentId = createComment(firstPostId, "Текст");

        mockMvc.perform(get("/api/posts/{postId}/comments/{commentId}", secondPostId, commentId))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateCommentReturnsUpdatedComment() throws Exception {
        long postId = createPost();
        long commentId = createComment(postId, "Старый");

        mockMvc.perform(put("/api/posts/{postId}/comments/{commentId}", postId, commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + commentId + ",\"text\":\"Новый\",\"postId\":" + postId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Новый"));
    }

    @Test
    void deleteCommentReturns200() throws Exception {
        long postId = createPost();
        long commentId = createComment(postId, "Текст");

        mockMvc.perform(delete("/api/posts/{postId}/comments/{commentId}", postId, commentId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/{postId}/comments", postId))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void createCommentReturns404WhenPostNotFound() throws Exception {
        mockMvc.perform(post("/api/posts/{postId}/comments", 9999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Текст\",\"postId\":9999}"))
                .andExpect(status().isNotFound());
    }

    private long createPost() throws Exception {
        String response = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Пост\",\"text\":\"Текст\",\"tags\":[]}"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return Long.parseLong(response.replaceAll(".*\"id\":(\\d+).*", "$1"));
    }

    private long createComment(long postId, String text) throws Exception {
        String response = mockMvc.perform(post("/api/posts/{postId}/comments", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"" + text + "\",\"postId\":" + postId + "}"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return Long.parseLong(response.replaceAll(".*\"id\":(\\d+).*", "$1"));
    }
}
