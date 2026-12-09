package fi.haagahelia.hello_world.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import fi.haagahelia.hello_world.domain.AnswerOptionRepository;
import fi.haagahelia.hello_world.domain.AnswerRepository;
import fi.haagahelia.hello_world.domain.QuestionRepository;
import fi.haagahelia.hello_world.domain.Quiz;
import fi.haagahelia.hello_world.domain.QuizRepository;
import fi.haagahelia.hello_world.domain.Review;
import fi.haagahelia.hello_world.domain.ReviewRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ReviewRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @BeforeEach
    void setUp() {
        // Start every test with an empty database
        reviewRepository.deleteAll();
        answerRepository.deleteAll();
        answerOptionRepository.deleteAll();
        questionRepository.deleteAll();
        quizRepository.deleteAll();
    }

    // U3.5: deleting a review

    @Test
    public void deleteReviewDeletesReviewWhenReviewExists() throws Exception {
        // Arrange
        Quiz quiz = quizRepository.save(new Quiz("Java Basics", "Test your Java knowledge", "SOF001", true));
        Review review = reviewRepository.save(new Review("Student", 4, "Good quiz", quiz));

        // Act
        this.mockMvc.perform(delete("/api/reviews/" + review.getId()))
                // Assert
                .andExpect(status().isNoContent());

        assertThat(reviewRepository.existsById(review.getId())).isFalse();
    }

    @Test
    public void deleteReviewReturnsErrorWhenReviewDoesNotExist() throws Exception {
        // Act
        this.mockMvc.perform(delete("/api/reviews/999999"))
                // Assert
                .andExpect(status().isNotFound());
    }
}