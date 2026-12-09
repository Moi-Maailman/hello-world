import { useState } from "react";

const API_URL = `${import.meta.env.VITE_BACKEND_URL}/api`;

function ReviewForm({ quizId, onReviewAdded }) {
    const [nickname, setNickname] = useState("");
    const [rating, setRating] = useState(4);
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
                setRating(4);
                setText("");
            })
            .catch((err) => setError(err.message))
            .finally(() => setSubmitting(false));
    };

    return (
        <form onSubmit={handleSubmit} className="review-form">
            <label className="outlined-field">
                <span>Nickname *</span>
                <input
                    type="text"
                    value={nickname}
                    onChange={(event) => setNickname(event.target.value)}
                    required
                />
            </label>

            <fieldset className="rating-fieldset">
                <legend>Rating *</legend>
                {[
                    [1, "Useless"],
                    [2, "Poor"],
                    [3, "Ok"],
                    [4, "Good"],
                    [5, "Excellent"],
                ].map(([value, label]) => (
                    <label key={value} className="rating-option">
                        <input
                            type="radio"
                            name="rating"
                            value={value}
                            checked={rating === value}
                            onChange={() => setRating(value)}
                        />
                        <span>{value} - {label}</span>
                    </label>
                ))}
            </fieldset>

            <label className="outlined-field review-text-field">
                <span>Review *</span>
                <textarea
                    value={text}
                    onChange={(event) => setText(event.target.value)}
                    rows={2}
                    required
                />
            </label>

            {error && <p className="error">{error}</p>}

            <button type="submit" disabled={submitting}>
                {submitting ? "Saving..." : "Submit your review"}
            </button>
        </form>
    );
}

export default ReviewForm;
