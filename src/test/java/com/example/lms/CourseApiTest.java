package com.example.lms;

import com.example.lms.dto.UserDtos.UserResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CourseApiTest {

    @Autowired MockMvc mvc;
    @Autowired Fixtures fx;

    @Test
    void createCourse_returns201_andCourseCanBeFetched() throws Exception {
        UserResponse teacher = fx.teacher();
        Long categoryId = fx.category().id();
        String body = """
                {"title":"REST course","categoryId":%d,"teacherId":%d,
                 "modules":[{"title":"M1","lessons":[{"title":"L1"}]}]}
                """.formatted(categoryId, teacher.id());

        String response = mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.modules[0].lessons[0].title").value("L1"))
                .andReturn().getResponse().getContentAsString();

        String id = com.jayway.jsonpath.JsonPath.read(response, "$.id").toString();
        mvc.perform(get("/api/courses/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("REST course"));
    }

    @Test
    void unknownCourse_returns404() throws Exception {
        mvc.perform(get("/api/courses/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void blankTitle_returns400WithDetails() throws Exception {
        String body = "{\"title\":\"\",\"categoryId\":1,\"teacherId\":1}";
        mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").exists());
    }
}
