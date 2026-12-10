package fi.haagahelia.hello_world.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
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

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import fi.haagahelia.hello_world.dto.ReviewRequestDTO;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@Tag(name = "Reviews", description = "Operations for retrieving, adding, editing and deleting quiz reviews")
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

    // U1.3: add a review to a quiz
    @Operation(summary = "Add a review to a quiz", description = "Creates a review for the quiz with the provided id. The request body contains the reviewer's nickname, a rating from 1 to 5 and the review text.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Review created successfully"),
            @ApiResponse(responseCode = "400", description = "Quiz is not published, nickname or text is missing, or rating is not between 1 and 5"),
            @ApiResponse(responseCode = "404", description = "Quiz with the provided id does not exist")
    })
    @PostMapping("/quizzes/{id}/reviews")
    public ResponseEntity<Review> createReview(@PathVariable Long id, @RequestBody ReviewRequestDTO request) {
        Quiz quiz = findQuiz(id);

        if (!quiz.isPublished()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot review an unpublished quiz");
        }

        if (request == null || request.nickname() == null || request.nickname().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nickname is required");
        }
        if (request.text() == null || request.text().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Review text is required");
        }
        if (request.rating() == null || request.rating() < 1 || request.rating() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5");
        }

        Review review = new Review(request.nickname().trim(), request.rating(), request.text().trim(), quiz);
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewRepository.save(review));
    }

    // U3.1: delete a review
    @Operation(summary = "Delete a review", description = "Deletes the review with the provided id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Review deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Review with the provided id does not exist")
    })
    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Review with id " + id + " does not exist");
        }

        reviewRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // U4.1: edit a review
    @Operation(summary = "Edit a review", description = "Updates the nickname, rating and text of the review with the provided id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Review updated successfully"),
            @ApiResponse(responseCode = "400", description = "Nickname or text is missing, or rating is not between 1 and 5"),
            @ApiResponse(responseCode = "404", description = "Review with the provided id does not exist")
    })
    @PutMapping("/reviews/{id}")
    public Review updateReview(@PathVariable Long id, @RequestBody ReviewRequestDTO request) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review with id " + id + " does not exist"));

        validateReviewRequest(request);

        review.setNickname(request.nickname().trim());
        review.setRating(request.rating());
        review.setText(request.text().trim());
        return reviewRepository.save(review);
    }

    // U4.1: check that the review data is valid
    private void validateReviewRequest(ReviewRequestDTO request) {
        if (request == null || request.nickname() == null || request.nickname().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nickname is required");
        }
        if (request.text() == null || request.text().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Review text is required");
        }
        if (request.rating() == null || request.rating() < 1 || request.rating() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5");
        }
    }
}
