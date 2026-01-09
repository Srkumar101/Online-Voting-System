import React from 'react';
import { Routes, Route, Link } from 'react-router-dom';
import Login from './components/Login';
import Dashboard from './components/Dashboard';
import Vote from './components/Vote';
import Admin from './components/Admin';

export default function App(){
  return (
    <div>
      <nav>
        <Link to="/">Home</Link> | <Link to="/login">Login</Link> | <Link to="/dashboard">Dashboard</Link>
      </nav>
      <Routes>
        <Route path="/" element={<div><h2>Online Voting</h2></div>} />
        <Route path="/login" element={<Login/>} />
        <Route path="/dashboard" element={<Dashboard/>} />
        <Route path="/vote/:electionId" element={<Vote/>} />
        <Route path="/admin" element={<Admin/>} />
      </Routes>
    </div>
  );
}
