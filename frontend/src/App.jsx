import React, { useState, useEffect } from 'react';
import { AuthProvider } from './context/AuthContext';
import { JobProvider } from './context/JobContext';
import Landing from './pages/Landing';
import Login from './pages/Login';
import Signup from './pages/Signup';
import Dashboard from './pages/Dashboard';
import Editor from './pages/Editor';
import Settings from './pages/Settings';
import Pricing from './pages/Pricing';

const App = () => {
  // Ultra-stable state-based routing setup to prevent external dependency conflicts
  const [currentPath, setCurrentPath] = useState(window.location.hash || '#/');

  useEffect(() => {
    const handleHashChange = () => {
      setCurrentPath(window.location.hash || '#/');
    };
    window.addEventListener('hashchange', handleHashChange);
    return () => window.removeEventListener('hashchange', handleHashChange);
  }, []);

  const renderComponent = () => {
    if (currentPath === '#/' || currentPath === '') return <Landing />;
    if (currentPath === '#/login') return <Login />;
    if (currentPath === '#/signup') return <Signup />;
    if (currentPath === '#/dashboard') return <Dashboard />;
    if (currentPath.startsWith('#/editor/')) return <Editor />;
    if (currentPath === '#/settings') return <Settings />;
    if (currentPath === '#/pricing') return <Pricing />;
    return <Landing />;
  };

  return (
    <AuthProvider>
      <JobProvider>
        <div className="bg-darkBg min-h-screen">
          {renderComponent()}
        </div>
      </JobProvider>
    </AuthProvider>
  );
};

export default App;
