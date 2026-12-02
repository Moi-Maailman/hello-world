import { useState } from "react";

const API_URL = `${import.meta.env.VITE_BACKEND_URL}/api`;

function ReviewForm({ quizId, onReviewAdded }) {
    const [nickname, setNickname] = useState("");
    const [rating, setRating] = useState(5);
    const [text, setText] = useState("");
    const [error, setError] = useState("");
    const [submitting, setSubmitting] = useState(false);

    const handleSubmit = (event) => {
        event.preventDefault();
        setError("");

        if (!nickname.trim() || !text.trim()) {
            setError("Please fill in your nickname and review.");
            return;
        }

        setSubmitting(true);
        fetch(`${API_URL}/quizzes/${quizId}/reviews`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ nickname, rating: Number(rating), text }),
        })
            .then((response) => {
                if (!response.ok) {
                    return response.json().then((data) => {
                        throw new Error(data.message || "Could not save the review");
                    });
                }
                return response.json();
            })
            .then((savedReview) => {
                onReviewAdded(savedReview);
                setNickname("");
                setRating(5);
                setText("");
            })
            .catch((err) => setError(err.message))
            .finally(() => setSubmitting(false));
    };

    return (
        <form onSubmit={handleSubmit} className="review-form">
            <h2>Write a review</h2>

            <label>
                Nickname
                <input type="text" value={nickname} onChange={(e) => setNickname(e.target.value)} />
            </label>

            <label>
                Rating
                <select value={rating} onChange={(e) => setRating(e.target.value)}>
                    <option value={5}>5 - Excellent</option>
                    <option value={4}>4 - Good</option>
                    <option value={3}>3 - Ok</option>
                    <option value={2}>2 - Poor</option>
                    <option value={1}>1 - Bad</option>
                </select>
            </label>

            <label>
                Review
                <textarea value={text} onChange={(e) => setText(e.target.value)} rows={3} />
            </label>

            {error && <p className="error">{error}</p>}

            <button type="submit" disabled={submitting}>
                {submitting ? "Saving..." : "Submit review"}
            </button>
        </form>
    );
}

export default ReviewForm;