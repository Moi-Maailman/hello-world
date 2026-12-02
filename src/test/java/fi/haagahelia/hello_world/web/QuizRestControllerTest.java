package fi.haagahelia.hello_world.web;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import fi.haagahelia.hello_world.domain.AnswerRepository;
import fi.haagahelia.hello_world.domain.Quiz;
import fi.haagahelia.hello_world.domain.QuizRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class QuizRestControllerTest {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
        // Make sure that the database is empty before each test.
        // Answers are deleted first because they refer to the quizzes' answer options.
        answerRepository.deleteAll();
        quizRepository.deleteAll();
    }

    @Test
    public void getAllQuizzesReturnsEmptyListWhenNoQuizzesExist() throws Exception {
        // Act
        this.mockMvc.perform(get("/api/quizzes"))
                // Assert
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    public void getAllQuizzesReturnsListOfQuizzesWhenPublishedQuizzesExist() throws Exception {
        // Arrange
        Quiz firstQuiz = new Quiz("Java Basics", "Test your Java knowledge", "SOF001", true);
        Quiz secondQuiz = new Quiz("Database Basics", "Test your database knowledge", "SOF002", true);
        quizRepository.saveAll(List.of(firstQuiz, secondQuiz));

        // Act
        this.mockMvc.perform(get("/api/quizzes"))
                // Assert
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder("Java Basics", "Database Basics")))
                .andExpect(jsonPath("$[*].published", containsInAnyOrder(true, true)));
    }

    @Test
    public void getAllQuizzesDoesNotReturnUnpublishedQuizzes() throws Exception {
        // Arrange
        Quiz publishedQuiz = new Quiz("Published quiz", "This quiz is published", "SOF001", true);
        Quiz firstUnpublishedQuiz = new Quiz("Unpublished quiz 1", "Not published", "SOF002", false);
        Quiz secondUnpublishedQuiz = new Quiz("Unpublished quiz 2", "Not published", "SOF003", false);
        quizRepository.saveAll(List.of(publishedQuiz, firstUnpublishedQuiz, secondUnpublishedQuiz));

        // Act
        this.mockMvc.perform(get("/api/quizzes"))
                // Assert
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Published quiz"))
                .andExpect(jsonPath("$[0].id").value(publishedQuiz.getId()));
    }
}