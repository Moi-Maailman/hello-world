import ReviewForm from "./ReviewForm";
import { useEffect, useState } from "react";
import { useParams } from "react-router";

const API_URL = `${import.meta.env.VITE_BACKEND_URL}/api`;

function ReviewsPage() {
    const { id } = useParams();
    const [quiz, setQuiz] = useState(null);
    const [reviews, setReviews] = useState([]);
    const [showForm, setShowForm] = useState(false);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [deleteError, setDeleteError] = useState("");
    const [editingReview, setEditingReview] = useState(null);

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
            <main className="reviews-page">
                <p>Loading reviews...</p>
            </main>
        );
    }

    if (error) {
        return (
            <main className="reviews-page">
                <p className="error">Could not load reviews: {error}</p>
            </main>
        );
    }

    const averageRating =
        reviews.length === 0
            ? 0
            : reviews.reduce((sum, review) => sum + review.rating, 0) /
            reviews.length;

    const handleReviewAdded = (review) => {
        setReviews((currentReviews) => [review, ...currentReviews]);
        setShowForm(false);
    };
    // U4.5: replace the edited review in the list
    const handleReviewUpdated = (updatedReview) => {
        setReviews((currentReviews) =>
            currentReviews.map((review) =>
                review.id === updatedReview.id ? updatedReview : review
            )
        );
        setEditingReview(null);
    };

    // U3.3: delete a review
    const handleDeleteReview = (reviewId) => {
        if (!window.confirm("Are you sure you want to delete this review?")) {
            return;
        }

        setDeleteError("");

        fetch(`${API_URL}/reviews/${reviewId}`, { method: "DELETE" })
            .then((response) => {
                if (!response.ok) {
                    throw new Error(`Request failed with status ${response.status}`);
                }

                setReviews((currentReviews) =>
                    currentReviews.filter((review) => review.id !== reviewId)
                );
            })
            .catch((requestError) => {
                setDeleteError(`Could not delete the review: ${requestError.message}`);
            });
    };
    if (editingReview) {
        return (
            <main className="review-form-page">
                <h1>Edit your review for "{quiz.name}"</h1>

                <ReviewForm
                    review={editingReview}
                    onReviewUpdated={handleReviewUpdated}
                />

                <button
                    type="button"
                    className="back-to-reviews"
                    onClick={() => setEditingReview(null)}
                >
                    Back to reviews
                </button>
            </main>
        );
    }

    if (showForm) {
        return (
            <main className="review-form-page">
                <h1>Add a review for "{quiz.name}"</h1>

                <ReviewForm
                    quizId={id}
                    onReviewAdded={handleReviewAdded}
                />

                <button
                    type="button"
                    className="back-to-reviews"
                    onClick={() => setShowForm(false)}
                >
                    Back to reviews
                </button>
            </main>
        );
    }

    return (
        <main className="reviews-page">
            <h1>Reviews of "{quiz.name}"</h1>

            <p className="review-summary">
                {reviews.length === 0
                    ? "No rating average yet. 0 reviews."
                    : `${averageRating.toFixed(1)} rating average based on ${reviews.length
                    } ${reviews.length === 1 ? "review" : "reviews"}.`}
            </p>

            <button
                type="button"
                className="review-form-toggle"
                onClick={() => setShowForm((visible) => !visible)}
            >
                Write your review
            </button>
            {deleteError && <p className="error">{deleteError}</p>}
            {reviews.length === 0 ? (
                <p className="empty-reviews">No reviews yet.</p>
            ) : (
                <ul className="review-list">
                    {reviews.map((review) => (
                        <li key={review.id} className="review-card">
                            <h2>{review.nickname}</h2>

                            <p>Rating: {review.rating}/5</p>

                            <p>{review.text}</p>

                            <time dateTime={review.createdAt}>
                                Written on:{" "}
                                {new Date(review.createdAt).toLocaleDateString("fi-FI")}
                            </time>

                            <button
                                type="button"
                                className="review-edit-button"
                                onClick={() => setEditingReview(review)}
                            >
                                Edit
                            </button>

                            <button
                                type="button"
                                className="review-delete-button"
                                onClick={() => handleDeleteReview(review.id)}
                            >
                                Delete
                            </button>
                        </li>
                    ))}
                </ul>
            )}

        </main>
    );
}

export default ReviewsPage;