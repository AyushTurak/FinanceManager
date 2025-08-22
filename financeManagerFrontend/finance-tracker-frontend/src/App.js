import React, { useState } from "react";
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import Register from "./components/Register";
import Login from "./components/Login";
import Dashboard from "./components/Dashboard";
import AddTransaction from "./components/AddTransaction";
import Analytics from "./components/Analytics";

function App() {
  const [user, setUser] = useState(null); // authentication state

  return (
    <BrowserRouter>
      <Routes>
        {/* Public routes */}
        <Route path="/register" element={<Register />} />
        <Route path="/" element={<Login onLoginSuccess={setUser} />} />

        {/* Protected routes */}
        <Route
          path="/dashboard"
          element={user ? <Dashboard user={user} /> : <Navigate to="/" />}
        />
        <Route
          path="/add"
          element={user ? <AddTransaction /> : <Navigate to="/" />}
        />
        <Route
          path="/analytics"
          element={user ? <Analytics /> : <Navigate to="/" />}
        />

        {/* Default fallback */}
        <Route path="*" element={<Navigate to="/" />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
