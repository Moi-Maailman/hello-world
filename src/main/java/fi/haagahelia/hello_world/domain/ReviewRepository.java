package fi.haagahelia.hello_world.domain;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

public interface ReviewRepository extends CrudRepository<Review, Long> {

    // Reviews of a quiz, newest first
    List<Review> findByQuizIdOrderByCreatedAtDesc(Long quizId);
}