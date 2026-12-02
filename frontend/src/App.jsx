import { BrowserRouter, Link, Route, Routes } from "react-router";
import QuizListPage from "./pages/QuizListPage";
import QuizPage from "./pages/QuizPage";
import CategoryQuizzesPage from "./pages/CategoryQuizzesPage";
import CategoryListPage from "./pages/CategoryListPage";
import QuizResultsPage from "./pages/QuizResultsPage";
import QuizReviewsPage from "./pages/QuizReviewsPage";
import "./App.css";

function App() {
  return (
    <BrowserRouter>
      <nav className="navbar">
        <Link to="/" className="navbar-brand">
          Quizzer
        </Link>
        <Link to="/" className="navbar-link">
          Quizzes
        </Link>
        <Link to="/categories" className="navbar-link">
          Categories
        </Link>
      </nav>

      <Routes>
        <Route path="/" element={<QuizListPage />} />
        <Route path="/quizzes/:id" element={<QuizPage />} />
        <Route path="/quizzes/:id/results" element={<QuizResultsPage />} />
        <Route path="/categories" element={<CategoryListPage />} />
        <Route path="/categories/:id/quizzes" element={<CategoryQuizzesPage />} />
        <Route path="/quizzes/:id/reviews" element={<QuizReviewsPage />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
