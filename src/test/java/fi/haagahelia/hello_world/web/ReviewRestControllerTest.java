package fi.haagahelia.hello_world.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.springframework.http.MediaType;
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

    // U1.3: adding a review

    @Test
    public void createReviewDoesNotSaveReviewForUnpublishedQuiz() throws Exception {
        // Arrange
        Quiz quiz = quizRepository.save(new Quiz("Java Basics", "Test your Java knowledge", "SOF001", false));
        String requestBody = """
                { "nickname": "Student", "rating": 4, "text": "Good quiz" }
                """;

        // Act
        this.mockMvc.perform(post("/api/quizzes/" + quiz.getId() + "/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                // Assert
                .andExpect(status().isBadRequest());

        assertThat(reviewRepository.count()).isZero();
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

    // U4.3: editing a review

    @Test
    public void updateReviewUpdatesReviewWhenRequestIsValid() throws Exception {
        // Arrange
        Quiz quiz = quizRepository.save(new Quiz("Java Basics", "Test your Java knowledge", "SOF001", true));
        Review review = reviewRepository.save(new Review("Student", 3, "Okay quiz", quiz));
        String requestBody = """
                { "nickname": "Minh", "rating": 5, "text": "Great quiz!" }
                """;

        // Act
        this.mockMvc.perform(put("/api/reviews/" + review.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                // Assert
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("Minh"))
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.text").value("Great quiz!"));

        Review updatedReview = reviewRepository.findById(review.getId()).orElseThrow();
        assertThat(updatedReview.getRating()).isEqualTo(5);
        assertThat(updatedReview.getText()).isEqualTo("Great quiz!");
    }

    @Test
    public void updateReviewReturnsErrorWhenReviewDoesNotExist() throws Exception {
        // Arrange
        String requestBody = """
                { "nickname": "Minh", "rating": 5, "text": "Great quiz!" }
                """;

        // Act
        this.mockMvc.perform(put("/api/reviews/999999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                // Assert
                .andExpect(status().isNotFound());
    }

    @Test
    public void updateReviewReturnsErrorWhenRatingIsInvalid() throws Exception {
        // Arrange
        Quiz quiz = quizRepository.save(new Quiz("Java Basics", "Test your Java knowledge", "SOF001", true));
        Review review = reviewRepository.save(new Review("Student", 3, "Okay quiz", quiz));
        String requestBody = """
                { "nickname": "Minh", "rating": 7, "text": "Great quiz!" }
                """;

        // Act
        this.mockMvc.perform(put("/api/reviews/" + review.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                // Assert
                .andExpect(status().isBadRequest());

        Review unchangedReview = reviewRepository.findById(review.getId()).orElseThrow();
        assertThat(unchangedReview.getRating()).isEqualTo(3);
    }

    @Test
    public void updateReviewReturnsErrorWhenNicknameIsEmpty() throws Exception {
        // Arrange
        Quiz quiz = quizRepository.save(new Quiz("Java Basics", "Test your Java knowledge", "SOF001", true));
        Review review = reviewRepository.save(new Review("Student", 3, "Okay quiz", quiz));
        String requestBody = """
                { "nickname": "", "rating": 5, "text": "Great quiz!" }
                """;

        // Act
        this.mockMvc.perform(put("/api/reviews/" + review.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                // Assert
                .andExpect(status().isBadRequest());
    }
}
