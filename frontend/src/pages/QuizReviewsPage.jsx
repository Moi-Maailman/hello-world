import { useEffect, useState } from "react";
import { Link, useParams } from "react-router";

const API_URL = `${import.meta.env.VITE_BACKEND_URL}/api`;

function QuizReviewsPage() {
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
            .catch((requestError) => {
                setError(requestError.message);
            })
            .finally(() => {
                setLoading(false);
            });
    }, [id]);

    if (loading) {
        return (
            <main>
                <p>Loading reviews...</p>
            </main>
        );
    }

    if (error) {
        return (
            <main>
                <p className="error">Could not load reviews: {error}</p>
            </main>
        );
    }

    const averageRating =
        reviews.length === 0
            ? 0
            : reviews.reduce((sum, review) => sum + review.rating, 0) /
            reviews.length;

    return (
        <main>
            <Link to={`/quizzes/${id}`} className="back-link">
                ← Back to quiz
            </Link>

            <h1>Reviews of {quiz.name}</h1>

            <section className="review-summary">
                <p>
                    <strong>{reviews.length}</strong>{" "}
                    {reviews.length === 1 ? "review" : "reviews"}
                </p>

                <p>
                    <strong>
                        {reviews.length === 0 ? "No rating" : averageRating.toFixed(1)}
                    </strong>
                    {reviews.length > 0 && " / 5 average"}
                </p>
            </section>

            {reviews.length === 0 ? (
                <p>This quiz has no reviews yet.</p>
            ) : (
                <ul className="review-list">
                    {reviews.map((review) => (
                        <li key={review.id} className="review-card">
                            <div className="review-heading">
                                <strong>{review.nickname}</strong>
                                <span>{review.rating} / 5</span>
                            </div>

                            <p>{review.text}</p>

                            <time dateTime={review.createdAt}>
                                {new Date(review.createdAt).toLocaleDateString("fi-FI")}
                            </time>
                        </li>
                    ))}
                </ul>
            )}
        </main>
    );
}

export default QuizReviewsPage;