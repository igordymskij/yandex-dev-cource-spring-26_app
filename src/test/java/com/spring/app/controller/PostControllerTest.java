package com.spring.app.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.spring.app.config.TestConfig;
import com.spring.app.config.WebConfig;

/**
 * MVC-тесты контроллера постов.
 *
 * <p>Использует полный web-контекст (TestConfig + WebConfig) и MockMvc,
 * что обеспечивает кэширование контекста между MVC-тестами.
 * Каждый тест выполняется в транзакции, которая откатывается по завершении.
 */
@WebAppConfiguration
@SpringJUnitWebConfig(classes = {TestConfig.class, WebConfig.class})
@Transactional
class PostControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void createPostReturnsCreatedPost() throws Exception {
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Заголовок\",\"text\":\"Текст\",\"tags\":[\"java\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Заголовок"))
                .andExpect(jsonPath("$.likesCount").value(0))
                .andExpect(jsonPath("$.commentsCount").value(0));
    }

    @Test
    void getPostsReturnsPage() throws Exception {
        createPost("Пост");

        mockMvc.perform(get("/api/posts").param("search", "").param("pageNumber", "1").param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isArray())
                .andExpect(jsonPath("$.lastPage").isNumber());
    }

    @Test
    void getPostByGetReturnsPost() throws Exception {
        long id = createPost("Пост");

        mockMvc.perform(get("/api/posts/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void getPostByPostReturnsPost() throws Exception {
        long id = createPost("Пост");

        mockMvc.perform(post("/api/posts/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void getPostReturns404WhenNotFound() throws Exception {
        mockMvc.perform(get("/api/posts/{id}", 9999))
                .andExpect(status().isNotFound());
    }

    @Test
    void updatePostReturnsUpdatedPost() throws Exception {
        long id = createPost("Старый");

        mockMvc.perform(put("/api/posts/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + id + ",\"title\":\"Новый\",\"text\":\"Текст\",\"tags\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Новый"));
    }

    @Test
    void deletePostReturns200() throws Exception {
        long id = createPost("Пост");

        mockMvc.perform(delete("/api/posts/{id}", id))
                .andExpect(status().isOk());
    }

    @Test
    void incrementLikesReturnsNumber() throws Exception {
        long id = createPost("Пост");

        mockMvc.perform(post("/api/posts/{id}/likes", id))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));
    }

    @Test
    void updateAndGetImage() throws Exception {
        long id = createPost("Пост");
        byte[] image = {1, 2, 3, 4};
        MockMultipartFile file = new MockMultipartFile("image", "test.jpg", "image/jpeg", image);

        mockMvc.perform(multipart("/api/posts/{id}/image", id).file(file).with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/{id}/image", id))
                .andExpect(status().isOk())
                .andExpect(content().bytes(image));
    }

    @Test
    void updateImageWithoutFileReturns400() throws Exception {
        long id = createPost("Пост");
        MockMultipartFile other = new MockMultipartFile("other", "x.txt", "text/plain", "x".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/posts/{id}/image", id).file(other).with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateImageWithEmptyFileReturns400() throws Exception {
        long id = createPost("Пост");
        MockMultipartFile empty = new MockMultipartFile("image", "empty.jpg", "image/jpeg", new byte[0]);

        mockMvc.perform(multipart("/api/posts/{id}/image", id).file(empty).with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateImageForMissingPostReturns404() throws Exception {
        MockMultipartFile file = new MockMultipartFile("image", "test.jpg", "image/jpeg", new byte[]{1, 2, 3});

        mockMvc.perform(multipart("/api/posts/{id}/image", 9999).file(file).with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
                .andExpect(status().isNotFound());
    }

    @Test
    void getPostsReturns400ForInvalidPagination() throws Exception {
        mockMvc.perform(get("/api/posts").param("search", "").param("pageNumber", "0").param("pageSize", "5"))
                .andExpect(status().isBadRequest());
    }

    private long createPost(String title) throws Exception {
        String response = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"text\":\"Текст\",\"tags\":[]}"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String idPart = response.replaceAll(".*\"id\":(\\d+).*", "$1");
        return Long.parseLong(idPart);
    }
}
