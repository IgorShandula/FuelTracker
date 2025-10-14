import React from 'react';
import { useNavigate } from 'react-router-dom';
import './LandingPage.css';

function LandingPage() {
  const navigate = useNavigate();

  return (
    <div className="landing-page">
      <nav className="navbar">
        <div className="nav-container">
          <div className="logo">
            <span className="logo-icon">🚀</span>
            <span className="logo-text">Fuel Tracker</span>
          </div>
          <div className="nav-buttons">
            <button className="btn btn-outline" onClick={() => navigate('/signin')}>
              Sign In
            </button>
            <button className="btn btn-primary" onClick={() => navigate('/signup')}>
              Get Started
            </button>
          </div>
        </div>
      </nav>

      <main className="hero-section">
        <div className="hero-content">
          <h1 className="hero-title">
            Welcome to Fuel Tracker!
          </h1>
          <p className="hero-subtitle">
            A modern, secure, and scalable fuel management system built with Spring Boot and React
          </p>
          <div className="hero-buttons">
            <button className="btn btn-large btn-primary" onClick={() => navigate('/signup')}>
              Create Account
            </button>
            <button className="btn btn-large btn-outline" onClick={() => navigate('/signin')}>
              Sign In
            </button>
          </div>
        </div>

        <div className="features-section">
          <div className="feature-card">
            <div className="feature-icon">🔒</div>
            <h3>Secure Passwords Storage</h3>
            <p>Industry-standard password hashing with BCrypt</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">⚡</div>
            <h3>Lightning Fast</h3>
            <p>Optimized performance with PostgreSQL database</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">🎨</div>
            <h3>Modern UI</h3>
            <p>Beautiful and responsive React interface</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">🔒</div>
            <h3>Secure Authentication</h3>
            <p>Browser-managed http-only session cookie covered with CSRF and CORS</p>
          </div>
        </div>
      </main>

      <footer className="footer">
        <p>© 2025 Spring Boot API. Built with ❤️ using Spring Boot & React.</p>
      </footer>
    </div>
  );
}

export default LandingPage;