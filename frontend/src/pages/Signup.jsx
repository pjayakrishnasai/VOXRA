import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const Signup = () => {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const { register } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await register(name, email, password);
      navigate('/dashboard');
    } catch (err) {
      setError(err.message || 'Registration failed.');
    }
  };

  return (
    <div className="min-h-screen bg-[#0A0E17] text-gray-100 flex items-center justify-center font-sans px-4">
      <div className="max-w-md w-full bg-[#141A29] p-8 rounded-2xl border border-gray-800 shadow-xl">
        <div className="text-center mb-8">
          <Link to="/" className="text-2xl font-black text-white tracking-wider">VOXRA</Link>
          <p className="text-sm text-gray-400 mt-2">Create credentials to join the AI Video pipeline</p>
        </div>

        {error && (
          <div className="bg-red-500/10 border border-red-500/30 text-red-400 text-xs p-3 rounded-lg mb-6">
            ⚠️ {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-gray-400 mb-2">Full Name</label>
            <input 
              type="text" 
              required
              value={name}
              onChange={(e) => setName(e.target.value)}
              className="w-full bg-[#0A0E17] border border-gray-800 text-white px-4 py-3 rounded-lg focus:outline-none focus:border-blue-500 text-sm transition"
            />
          </div>
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-gray-400 mb-2">Email Address</label>
            <input 
              type="email" 
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full bg-[#0A0E17] border border-gray-800 text-white px-4 py-3 rounded-lg focus:outline-none focus:border-blue-500 text-sm transition"
            />
          </div>
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-gray-400 mb-2">Password</label>
            <input 
              type="password" 
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="w-full bg-[#0A0E17] border border-gray-800 text-white px-4 py-3 rounded-lg focus:outline-none focus:border-blue-500 text-sm transition"
            />
          </div>
          <button 
            type="submit"
            className="w-full py-4.5 bg-blue-600 hover:bg-blue-500 text-sm text-white font-bold rounded-xl shadow-md transition mt-4"
          >
            Create Account
          </button>
        </form>

        <p className="text-center text-xs text-gray-400 mt-8">
          Already have an account? <Link to="/login" className="text-blue-500 hover:underline">Sign In</Link>
        </p>
      </div>
    </div>
  );
};

export default Signup;
