import ReviewsPage from "./pages/ReviewsPage";
import { BrowserRouter, Link, NavLink, Route, Routes } from "react-router";
import QuizListPage from "./pages/QuizListPage";
import QuizPage from "./pages/QuizPage";
import CategoryQuizzesPage from "./pages/CategoryQuizzesPage";
import CategoryListPage from "./pages/CategoryListPage";
import QuizResultsPage from "./pages/QuizResultsPage";
import "./App.css";

function App() {
  return (
    <BrowserRouter>
      <nav className="navbar">
        <Link to="/" className="navbar-brand">
          Quizzer
        </Link>
        <NavLink
          to="/"
          end
          className={({ isActive }) =>
            `navbar-link${isActive ? " active" : ""}`
          }
        >
          Quizzes
        </NavLink>
        <NavLink
          to="/categories"
          className={({ isActive }) =>
            `navbar-link${isActive ? " active" : ""}`
          }
        >
          Categories
        </NavLink>
      </nav>

      <Routes>
        <Route path="/" element={<QuizListPage />} />
        <Route path="/quizzes/:id" element={<QuizPage />} />
        <Route path="/quizzes/:id/results" element={<QuizResultsPage />} />
        <Route path="/categories" element={<CategoryListPage />} />
        <Route path="/categories/:id/quizzes" element={<CategoryQuizzesPage />} />
        <Route path="/quizzes/:id/reviews" element={<ReviewsPage />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
