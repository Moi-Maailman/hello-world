import ReviewForm from "./ReviewForm";
import { useEffect, useState } from "react";
import { Link, useParams } from "react-router";

const API_URL = `${import.meta.env.VITE_BACKEND_URL}/api`;

function ReviewsPage() {
    const { id } = useParams();
    const [quiz, setQuiz] = useState(null);
    const [reviews, setReviews] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        const fetchJson = (url) =>
            fetch(url).then((response) => {
                if (!response.ok) {
                    throw new Error(`Request failed with status ${response.status}`);
                }
                return response.json();
            });

        Promise.all([
            fetchJson(`${API_URL}/quizzes/${id}`),
            fetchJson(`${API_URL}/quizzes/${id}/reviews`),
        ])
            .then(([quizData, reviewData]) => {
                setQuiz(quizData);
                setReviews(reviewData);
            })
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    }, [id]);

    if (loading) return <p>Loading reviews...</p>;
    if (error) return <p className="error">Could not load reviews: {error}</p>;

    return (
        <div>
            <h1>Reviews of "{quiz.name}"</h1>

            <ReviewForm
                quizId={id}
                onReviewAdded={(review) => setReviews([review, ...reviews])}
            />

            {reviews.length === 0 ? (
                <p>No reviews yet.</p>
            ) : (
                <ul className="review-list">
                    {reviews.map((review) => (
                        <li key={review.id} className="quiz-card">
                            <h3>{review.nickname}</h3>
                            <p>
                                <strong>Rating:</strong> {"★".repeat(review.rating)}
                                {"☆".repeat(5 - review.rating)} ({review.rating}/5)
                            </p>
                            <p>{review.text}</p>
                            <p>
                                <small>
                                    Written on {new Date(review.createdAt).toLocaleDateString("fi-FI")}
                                </small>
                            </p>
                        </li>
                    ))}
                </ul>
            )}

            <Link to="/">Back to quizzes</Link>
        </div>
    );
}

export default ReviewsPage;