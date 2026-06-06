import React from 'react';
import { Link } from 'react-router-dom';

const Landing = () => {
  const languagesList = [
    "English", "Spanish", "Telugu", "Hindi", "Tamil", "French", 
    "Arabic", "Mandarin", "Portuguese", "Russian", "Japanese", "German"
  ];

  return (
    <div className="min-h-screen bg-[#0A0E17] text-gray-100 flex flex-col font-sans selection:bg-blue-500/30">
      {/* Top Navbar */}
      <nav className="max-w-7xl mx-auto w-full px-6 py-5 flex justify-between items-center border-b border-gray-800/40">
        <div className="flex items-center space-x-2">
          <div className="w-8 h-8 rounded bg-blue-600 flex items-center justify-center font-bold text-white text-lg select-none">
            V
          </div>
          <span className="text-xl font-black tracking-wider text-white">VOXRA</span>
        </div>
        <div className="hidden md:flex space-x-8 text-sm font-medium text-gray-300">
          <a href="#features" className="hover:text-blue-500 transition">Features</a>
          <a href="#how-it-works" className="hover:text-blue-500 transition">How It Works</a>
          <a href="#pricing" className="hover:text-blue-500 transition">Pricing</a>
        </div>
        <div className="flex space-x-4">
          <Link to="/login" className="px-4 py-2 text-sm font-semibold hover:text-white transition">Sign In</Link>
          <Link to="/signup" className="px-5 py-2.5 text-sm font-bold bg-blue-600 text-white rounded-lg hover:bg-blue-500 shadow-md transition shadow-blue-500/10">Get Started</Link>
        </div>
      </nav>

      {/* Hero Section */}
      <main className="max-w-5xl mx-auto px-6 pt-20 pb-16 flex-grow text-center flex flex-col justify-center items-center">
        <div className="inline-flex items-center space-x-2 bg-blue-500/10 text-blue-400 text-xs font-semibold px-3 py-1.5 rounded-full mb-8">
          <span>✨ UNVEILING AUTOMATED VIDEO MULTIPLIER SEEDING</span>
        </div>
        <h1 className="text-5xl md:text-7xl font-extrabold text-white tracking-tight leading-none mb-6">
          One Video. 20 Languages.<br />
          <span className="bg-gradient-to-r from-blue-500 to-indigo-400 bg-clip-text text-transparent">Zero Effort.</span>
        </h1>
        <p className="max-w-2xl text-lg md:text-xl text-gray-400 leading-relaxed mb-10">
          Upload any clip, let AI remove your background, generate transparent responsive talking actors, and synthesize natural neural voices in 20 localized languages with exact native accents.
        </p>
        <div className="flex flex-col sm:flex-row space-y-4 sm:space-y-0 sm:space-x-4 w-full justify-center max-w-md">
          <Link to="/signup" className="w-full sm:w-auto px-8 py-4 text-base font-bold bg-blue-600 hover:bg-blue-505 text-white rounded-xl shadow-lg transition active:scale-[0.98] shadow-blue-500/20">
            Get Started Free
          </Link>
          <button className="w-full sm:w-auto px-8 py-4 text-base font-bold bg-[#141A29] hover:bg-gray-800 text-gray-200 border border-gray-800 rounded-xl transition">
            Watch Demo
          </button>
        </div>

        {/* Scrolling pills */}
        <div className="w-full mt-24">
          <p className="text-xs font-semibold uppercase tracking-wider text-gray-500 mb-6">Supported dialects with built-in voice cloned synthesis</p>
          <div className="flex space-x-3 overflow-x-auto pb-4 scrollbar-none justify-start md:justify-center">
            {languagesList.map((lang, idx) => (
              <span key={idx} className="whitespace-nowrap bg-[#141A29]/80 border border-gray-800/60 px-4 py-2 rounded-full text-sm font-semibold text-gray-300">
                🌐 {lang}
              </span>
            ))}
          </div>
        </div>
      </main>

      {/* Feature Section Grid */}
      <section id="features" className="bg-[#141A29]/40 border-t border-gray-90s0/20 py-20 px-6">
        <div className="max-w-6xl mx-auto">
          <h2 className="text-3xl font-bold text-center text-white mb-16">Unrivaled Processing Capabilities</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
            <div className="bg-[#141A29] border border-gray-800 p-8 rounded-2xl">
              <div className="w-12 h-12 rounded bg-blue-500/10 flex items-center justify-center text-blue-400 font-bold text-lg mb-6">✂️</div>
              <h3 className="text-lg font-bold text-white mb-3">5fps BG Removal</h3>
              <p className="text-sm text-gray-400 leading-relaxed">Highly responsive background matte extraction processing on standard CPU memory pools without requiring CUDA.</p>
            </div>
            <div className="bg-[#141A29] border border-gray-800 p-8 rounded-2xl">
              <div className="w-12 h-12 rounded bg-indigo-500/10 flex items-center justify-center text-indigo-400 font-bold text-lg mb-6">🧑</div>
              <h3 className="text-lg font-bold text-white mb-3">AI Character Layers</h3>
              <p className="text-sm text-gray-400 leading-relaxed">Place realistic presenter actors overlaying your files. Synchronizes voice lip sync dynamically.</p>
            </div>
            <div className="bg-[#141A29] border border-gray-800 p-8 rounded-2xl">
              <div className="w-12 h-12 rounded bg-emerald-500/10 flex items-center justify-center text-emerald-400 font-bold text-lg mb-6">🗣️</div>
              <h3 className="text-lg font-bold text-white mb-3">Neural Synthesizer</h3>
              <p className="text-sm text-gray-400 leading-relaxed">Microsoft Neural accent voices driving authentic native pronunciations in Spanish, Telugu, Mandarin and 17 more.</p>
            </div>
          </div>
        </div>
      </section>

      {/* Standard Footer */}
      <footer className="bg-[#0A0E17] py-8 border-t border-gray-800/60 text-center text-xs text-gray-500">
        © 2026 VOXRA Video Studio Systems. Built with precision for fast deployment.
      </footer>
    </div>
  );
};

export default Landing;
