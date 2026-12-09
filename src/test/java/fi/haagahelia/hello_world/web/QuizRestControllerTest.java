package fi.haagahelia.hello_world.web;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItems;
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

import fi.haagahelia.hello_world.domain.AnswerOption;
import fi.haagahelia.hello_world.domain.AnswerOptionRepository;
import fi.haagahelia.hello_world.domain.AnswerRepository;
import fi.haagahelia.hello_world.domain.Difficulty;
import fi.haagahelia.hello_world.domain.Question;
import fi.haagahelia.hello_world.domain.QuestionRepository;
import fi.haagahelia.hello_world.domain.Quiz;
import fi.haagahelia.hello_world.domain.QuizRepository;
import fi.haagahelia.hello_world.domain.Answer;

@SpringBootTest
@AutoConfigureMockMvc
class QuizRestControllerTest {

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

        @BeforeEach
        void setUp() {
                // Start every test with an empty database
                answerRepository.deleteAll();
                answerOptionRepository.deleteAll();
                questionRepository.deleteAll();
                quizRepository.deleteAll();
        }

        // Exercise 10: getting all published quizzes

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

        // Exercise 11: getting the questions of a quiz

        @Test
        void getQuestionsByQuizIdReturnsEmptyListWhenQuizDoesNotHaveQuestions()
                        throws Exception {

                Quiz quiz = quizRepository.save(
                                new Quiz("Java quiz", "Java basics", "SOF001", true));

                mockMvc.perform(get("/api/quizzes/{id}/questions", quiz.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void getQuestionsByQuizIdReturnsListOfQuestionsWhenQuizHasQuestions()
                        throws Exception {

                Quiz quiz = quizRepository.save(
                                new Quiz("Java quiz", "Java basics", "SOF001", true));

                Question easyQuestion = questionRepository.save(
                                new Question("What is a class?", Difficulty.EASY, quiz));

                Question hardQuestion = questionRepository.save(
                                new Question("What does the JVM do?", Difficulty.HARD, quiz));

                AnswerOption firstOption = createAnswerOption(
                                "A blueprint for objects", true, easyQuestion);

                AnswerOption secondOption = createAnswerOption(
                                "A standalone function", false, easyQuestion);

                AnswerOption thirdOption = createAnswerOption(
                                "Runs Java bytecode", true, hardQuestion);

                answerOptionRepository.save(firstOption);
                answerOptionRepository.save(secondOption);
                answerOptionRepository.save(thirdOption);

                mockMvc.perform(get("/api/quizzes/{id}/questions", quiz.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(2)))

                                .andExpect(jsonPath("$[0].id").value(easyQuestion.getId()))
                                .andExpect(jsonPath("$[0].text").value("What is a class?"))
                                .andExpect(jsonPath("$[0].difficulty").value("EASY"))
                                .andExpect(jsonPath("$[0].answerOptions", hasSize(2)))
                                .andExpect(jsonPath("$[0].answerOptions[*].id",
                                                hasItems(
                                                                firstOption.getId().intValue(),
                                                                secondOption.getId().intValue())))
                                .andExpect(jsonPath("$[0].answerOptions[*].text",
                                                hasItems(
                                                                "A blueprint for objects",
                                                                "A standalone function")))
                                .andExpect(jsonPath("$[0].answerOptions[*].correct",
                                                hasItems(true, false)))

                                .andExpect(jsonPath("$[1].id").value(hardQuestion.getId()))
                                .andExpect(jsonPath("$[1].text").value("What does the JVM do?"))
                                .andExpect(jsonPath("$[1].difficulty").value("HARD"))
                                .andExpect(jsonPath("$[1].answerOptions", hasSize(1)))
                                .andExpect(jsonPath("$[1].answerOptions[0].id")
                                                .value(thirdOption.getId()))
                                .andExpect(jsonPath("$[1].answerOptions[0].text")
                                                .value("Runs Java bytecode"))
                                .andExpect(jsonPath("$[1].answerOptions[0].correct")
                                                .value(true));
        }

        @Test
        void getQuestionsByQuizIdReturnsErrorWhenQuizDoesNotExist()
                        throws Exception {

                mockMvc.perform(get("/api/quizzes/{id}/questions", 999999L))
                                .andExpect(status().isNotFound());
        }

        private AnswerOption createAnswerOption(
                        String text,
                        boolean correct,
                        Question question) {

                AnswerOption option = new AnswerOption();
                option.setText(text);
                option.setCorrect(correct);
                option.setQuestion(question);
                return option;
        }

        // Exercise 13: getting the results of a quiz

        @Test
        void getQuizResultsReturnsEmptyListWhenQuizHasNoQuestions() throws Exception {
                // Arrange
                Quiz quiz = quizRepository.save(new Quiz("Java quiz", "Java basics", "SOF001", true));

                // Act
                mockMvc.perform(get("/api/quizzes/{id}/results", quiz.getId()))
                                // Assert
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void getQuizResultsReturnsZeroAnswersWhenQuestionHasNoAnswers() throws Exception {
                // Arrange
                Quiz quiz = quizRepository.save(new Quiz("Java quiz", "Java basics", "SOF001", true));
                Question question = questionRepository.save(
                                new Question("What is a class?", Difficulty.EASY, quiz));
                answerOptionRepository.save(createAnswerOption("A blueprint for objects", true, question));

                // Act
                mockMvc.perform(get("/api/quizzes/{id}/results", quiz.getId()))
                                // Assert
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)))
                                .andExpect(jsonPath("$[0].questionText").value("What is a class?"))
                                .andExpect(jsonPath("$[0].totalAnswers").value(0))
                                .andExpect(jsonPath("$[0].correctAnswers").value(0))
                                .andExpect(jsonPath("$[0].wrongAnswers").value(0));
        }

        @Test
        void getQuizResultsReturnsNumberOfCorrectAndWrongAnswers() throws Exception {
                // Arrange
                Quiz quiz = quizRepository.save(new Quiz("Java quiz", "Java basics", "SOF001", true));
                Question question = questionRepository.save(
                                new Question("What is a class?", Difficulty.EASY, quiz));
                AnswerOption correctOption = answerOptionRepository.save(
                                createAnswerOption("A blueprint for objects", true, question));
                AnswerOption wrongOption = answerOptionRepository.save(
                                createAnswerOption("A standalone function", false, question));

                // Two correct answers and one wrong answer
                answerRepository.save(new Answer(correctOption));
                answerRepository.save(new Answer(correctOption));
                answerRepository.save(new Answer(wrongOption));

                // Act
                mockMvc.perform(get("/api/quizzes/{id}/results", quiz.getId()))
                                // Assert
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)))
                                .andExpect(jsonPath("$[0].questionId").value(question.getId()))
                                .andExpect(jsonPath("$[0].questionDifficulty").value("EASY"))
                                .andExpect(jsonPath("$[0].totalAnswers").value(3))
                                .andExpect(jsonPath("$[0].correctAnswers").value(2))
                                .andExpect(jsonPath("$[0].wrongAnswers").value(1));
        }

        @Test
        void getQuizResultsReturnsErrorWhenQuizDoesNotExist() throws Exception {
                // Act
                mockMvc.perform(get("/api/quizzes/{id}/results", 999999L))
                                // Assert
                                .andExpect(status().isNotFound());
        }
}