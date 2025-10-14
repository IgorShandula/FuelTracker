import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { authService, userService } from '../services/api';
import './Dashboard.css';

function Dashboard({ setIsAuthenticated }) {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const userData = localStorage.getItem('user');
    if (userData) {
      setUser(JSON.parse(userData));
      loadUsers();
    }
  }, []);

  const loadUsers = async () => {
    try {
      const data = await userService.getAllUsers();
      setUsers(data);
    } catch (error) {
      console.error('Failed to load users:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSignOut = () => {
    authService.signOut();
    setIsAuthenticated(false);
    navigate('/');
  };

  if (loading) {
    return (
      <div className="dashboard-page">
        <div className="loading">Loading...</div>
      </div>
    );
  }

  return (
    <div className="dashboard-page">
      <nav className="dashboard-nav">
        <div className="nav-container">
          <div className="logo">
            <span className="logo-icon">🚀</span>
            <span className="logo-text">Fuel Tracker</span>
          </div>
          <div className="nav-right">
            <span className="user-name">👤 {user?.displayName}</span>
            <button className="btn btn-outline" onClick={handleSignOut}>
              Sign Out
            </button>
          </div>
        </div>
      </nav>

      <main className="dashboard-content">
        <div className="welcome-section">
          <h1>Welcome, {user?.displayName}! 🎉</h1>
          <p>You're successfully signed in to your account.</p>
        </div>

        <div className="info-card">
          <h2>Your Profile</h2>
          <div className="profile-info">
            <div className="info-row">
              <span className="info-label">Display Name:</span>
              <span className="info-value">{user?.displayName}</span>
            </div>
            <div className="info-row">
              <span className="info-label">Email:</span>
              <span className="info-value">{user?.email}</span>
            </div>
            <div className="info-row">
              <span className="info-label">User ID:</span>
              <span className="info-value">{user?.id}</span>
            </div>
            <div className="info-row">
              <span className="info-label">Created:</span>
              <span className="info-value">
                {user?.createdAt ? new Date(user.createdAt).toLocaleDateString() : 'N/A'}
              </span>
            </div>
          </div>
        </div>

        <div className="info-card">
          <h2>All Users ({users.length})</h2>
          <div className="users-list">
            {users.map((u) => (
              <div key={u.id} className="user-item">
                <div className="user-avatar">
                  {u.displayName.charAt(0).toUpperCase()}
                </div>
                <div className="user-details">
                  <div className="user-name">{u.displayName}</div>
                  <div className="user-email">{u.email}</div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </main>
    </div>
  );
}

export default Dashboard;