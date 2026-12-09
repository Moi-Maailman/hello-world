import { useEffect, useState } from "react";
import { Link } from "react-router";

function QuizListPage() {
  const [quizzes, setQuizzes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    fetch(`${import.meta.env.VITE_BACKEND_URL}/api/quizzes`)
      .then((response) => {
        if (!response.ok) {
          throw new Error(`Request failed with status ${response.status}`);
        }

        return response.json();
      })
      .then((data) => {
        setQuizzes(data);
      })
      .catch((requestError) => {
        setError(requestError.message);
      })
      .finally(() => {
        setLoading(false);
      });
  }, []);

  if (loading) {
    return (
      <main>
        <p>Loading quizzes...</p>
      </main>
    );
  }

  if (error) {
    return (
      <main>
        <h1>Quizzes</h1>
        <p className="error">Could not load quizzes: {error}</p>
      </main>
    );
  }

  return (
    <main className="quiz-list-page">
      <h1>Quizzes</h1>

      {quizzes.length === 0 ? (
        <p>No published quizzes are currently available.</p>
      ) : (
        <div className="quiz-table-wrapper">
          <table className="quiz-table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Description</th>
                <th>Course</th>
                <th>Category</th>
                <th>Added on</th>
                <th aria-label="Results" />
                <th aria-label="Reviews" />
              </tr>
            </thead>
            <tbody>
              {quizzes.map((quiz) => (
                <tr key={quiz.id}>
                  <td>
                    <Link to={`/quizzes/${quiz.id}`}>{quiz.name}</Link>
                  </td>
                  <td>{quiz.description}</td>
                  <td>{quiz.courseCode}</td>
                  <td>
                    {quiz.category ? (
                      <Link to={`/categories/${quiz.category.id}/quizzes`}>
                        {quiz.category.name}
                      </Link>
                    ) : (
                      "-"
                    )}
                  </td>
                  <td>{new Date(quiz.createdAt).toLocaleDateString("fi-FI")}</td>
                  <td>
                    <Link to={`/quizzes/${quiz.id}/results`}>See results</Link>
                  </td>
                  <td>
                    <Link to={`/quizzes/${quiz.id}/reviews`}>See reviews</Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </main>
  );
}

export default QuizListPage;
