package fi.haagahelia.hello_world.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import fi.haagahelia.hello_world.domain.Category;
import fi.haagahelia.hello_world.domain.CategoryRepository;
import fi.haagahelia.hello_world.domain.Quiz;
import fi.haagahelia.hello_world.domain.QuizRepository;

@SpringBootTest
class CategoryRestControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private QuizRepository quizRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        // Start every test with an empty database
        quizRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void getQuizzesByCategoryIdReturnsEmptyListWhenCategoryHasNoQuizzes() throws Exception {
        // Arrange
        Category category = categoryRepository.save(new Category("Java"));

        // Act and assert
        mockMvc.perform(get("/api/categories/" + category.getId() + "/quizzes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getQuizzesByCategoryIdReturnsPublishedQuizzesOfCategory() throws Exception {
        // Arrange
        Category category = categoryRepository.save(new Category("Java"));
        Quiz quiz = new Quiz("Java Basics", "Basic Java questions", "SOF001", true);
        quiz.setCategory(category);
        quizRepository.save(quiz);

        // Act and assert
        mockMvc.perform(get("/api/categories/" + category.getId() + "/quizzes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Java Basics"));
    }

    @Test
    void getQuizzesByCategoryIdDoesNotReturnUnpublishedQuizzes() throws Exception {
        // Arrange
        Category category = categoryRepository.save(new Category("Java"));
        Quiz publishedQuiz = new Quiz("Published quiz", "Visible", "SOF001", true);
        publishedQuiz.setCategory(category);
        quizRepository.save(publishedQuiz);
        Quiz unpublishedQuiz = new Quiz("Unpublished quiz", "Hidden", "SOF002", false);
        unpublishedQuiz.setCategory(category);
        quizRepository.save(unpublishedQuiz);

        // Act and assert
        mockMvc.perform(get("/api/categories/" + category.getId() + "/quizzes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Published quiz"));
    }

    @Test
    void getQuizzesByCategoryIdDoesNotReturnQuizzesOfOtherCategories() throws Exception {
        // Arrange
        Category java = categoryRepository.save(new Category("Java"));
        Category python = categoryRepository.save(new Category("Python"));
        Quiz pythonQuiz = new Quiz("Python Basics", "Basic Python questions", "SOF003", true);
        pythonQuiz.setCategory(python);
        quizRepository.save(pythonQuiz);

        // Act and assert
        mockMvc.perform(get("/api/categories/" + java.getId() + "/quizzes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getQuizzesByCategoryIdReturnsErrorWhenCategoryDoesNotExist() throws Exception {
        // Act and assert
        mockMvc.perform(get("/api/categories/999/quizzes"))
                .andExpect(status().isNotFound());
    }
}