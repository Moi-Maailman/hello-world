package fi.haagahelia.hello_world.web;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import fi.haagahelia.hello_world.domain.AnswerOption;
import fi.haagahelia.hello_world.domain.AnswerOptionRepository;
import fi.haagahelia.hello_world.domain.Difficulty;
import fi.haagahelia.hello_world.domain.Question;
import fi.haagahelia.hello_world.domain.QuestionRepository;
import fi.haagahelia.hello_world.domain.Quiz;
import fi.haagahelia.hello_world.domain.QuizRepository;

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

    @BeforeEach
    void setUp() {
        answerOptionRepository.deleteAll();
        questionRepository.deleteAll();
        quizRepository.deleteAll();
    }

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
}