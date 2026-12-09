package fi.haagahelia.hello_world.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import fi.haagahelia.hello_world.domain.AnswerOption;
import fi.haagahelia.hello_world.domain.AnswerOptionRepository;
import fi.haagahelia.hello_world.domain.AnswerRepository;
import fi.haagahelia.hello_world.domain.Difficulty;
import fi.haagahelia.hello_world.domain.Question;
import fi.haagahelia.hello_world.domain.QuestionRepository;
import fi.haagahelia.hello_world.domain.Quiz;
import fi.haagahelia.hello_world.domain.QuizRepository;
import fi.haagahelia.hello_world.domain.ReviewRepository;

@SpringBootTest
@AutoConfigureMockMvc
class AnswerRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @BeforeEach
    void setUp() {
        // Start every test with an empty database
        reviewRepository.deleteAll();
        answerRepository.deleteAll();
        answerOptionRepository.deleteAll();
        questionRepository.deleteAll();
        quizRepository.deleteAll();
    }

    // Helper: create an answer option for a quiz that is published or not
    private AnswerOption createAnswerOption(boolean published) {
        Quiz quiz = quizRepository.save(new Quiz("Java Basics", "Test your Java knowledge", "SOF001", published));
        Question question = questionRepository.save(new Question("What is a class?", Difficulty.EASY, quiz));

        AnswerOption option = new AnswerOption();
        option.setText("A blueprint for objects");
        option.setCorrect(true);
        option.setQuestion(question);
        return answerOptionRepository.save(option);
    }

    // Exercise 12: submitting an answer
    @Test
    public void createAnswerSavesAnswerForPublishedQuiz() throws Exception {
        // Arrange
        AnswerOption option = createAnswerOption(true);
        String requestBody = "{\"answerOptionId\": " + option.getId() + "}";

        // Act
        this.mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                // Assert
                .andExpect(status().isCreated());

        assertThat(answerRepository.count()).isEqualTo(1);
    }

    @Test
    public void createAnswerDoesNotSaveAnswerWithoutAnswerOption() throws Exception {
        // Arrange
        String requestBody = "{}";

        // Act
        this.mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                // Assert
                .andExpect(status().isBadRequest());

        assertThat(answerRepository.count()).isEqualTo(0);
    }

    @Test
    public void createAnswerDoesNotSaveAnswerForNonExistingAnswerOption() throws Exception {
        // Arrange
        String requestBody = "{\"answerOptionId\": 999999}";

        // Act
        this.mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                // Assert
                .andExpect(status().isNotFound());

        assertThat(answerRepository.count()).isEqualTo(0);
    }

    @Test
    public void createAnswerDoesNotSaveAnswerForNonPublishedQuiz() throws Exception {
        // Arrange
        AnswerOption option = createAnswerOption(false);
        String requestBody = "{\"answerOptionId\": " + option.getId() + "}";

        // Act
        this.mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                // Assert
                .andExpect(status().isBadRequest());

        assertThat(answerRepository.count()).isEqualTo(0);
    }
}