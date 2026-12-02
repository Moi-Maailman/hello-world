package fi.haagahelia.hello_world.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import fi.haagahelia.hello_world.domain.Quiz;
import fi.haagahelia.hello_world.domain.QuizRepository;
import fi.haagahelia.hello_world.domain.Review;
import fi.haagahelia.hello_world.domain.ReviewRepository;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@Tag(name = "Reviews", description = "Operations for retrieving and adding quiz reviews")
public class ReviewRestController {

    private final ReviewRepository reviewRepository;
    private final QuizRepository quizRepository;

    public ReviewRestController(ReviewRepository reviewRepository, QuizRepository quizRepository) {
        this.reviewRepository = reviewRepository;
        this.quizRepository = quizRepository;
    }

    private Quiz findQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Quiz with id " + id + " does not exist"));
    }

    // U1.2: get the reviews of a quiz
    @Operation(summary = "Get the reviews of a quiz", description = "Returns the reviews of the quiz with the provided id, newest first")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reviews of the quiz retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Quiz with the provided id does not exist")
    })
    @GetMapping("/quizzes/{id}/reviews")
    public List<Review> getQuizReviews(@PathVariable Long id) {
        findQuiz(id);
        return reviewRepository.findByQuizIdOrderByCreatedAtDesc(id);
    }
}