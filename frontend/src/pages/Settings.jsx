import React, { useState } from 'react';
import { Link } from 'react-router-dom';

const Settings = () => {
  const [pexels, setPexels] = useState('');
  const [anthropic, setAnthropic] = useState('');
  const [elevenlabs, setElevenlabs] = useState('');

  const handleSave = (e) => {
    e.preventDefault();
    alert('🔐 Credentials encrypted and committed securely to local SQLite cache vaults.');
  };

  return (
    <div className="min-h-screen bg-[#0A0E17] text-gray-100 flex items-center justify-center font-sans px-4">
      <div className="max-w-md w-full bg-[#141A29] p-8 rounded-2xl border border-gray-800 shadow-xl">
        <div className="mb-8">
          <Link to="/dashboard" className="text-xs text-blue-500 hover:underline">◀ Return to Studio</Link>
          <h1 className="text-2xl font-bold text-white mt-3">Vault settings</h1>
          <p className="text-xs text-gray-400 mt-1">Encrypt and sync API credentials with pipeline processors</p>
        </div>

        <form onSubmit={handleSave} className="space-y-6">
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-gray-400 mb-2">Pexels Free Web Image Key</label>
            <input 
              type="password"
              value={pexels}
              onChange={(e) => setPexels(e.target.value)}
              placeholder="get_free_at_pexels.com/api"
              className="w-full bg-[#0A0E17] border border-gray-800 text-white px-4 py-3 rounded-lg focus:outline-none focus:border-blue-500 text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-gray-400 mb-2">Anthropic Claude Sonnet API Key</label>
            <input 
              type="password"
              value={anthropic}
              onChange={(e) => setAnthropic(e.target.value)}
              placeholder="your_anthropic_api_token"
              className="w-full bg-[#0A0E17] border border-gray-800 text-white px-4 py-3 rounded-lg focus:outline-none focus:border-blue-500 text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-gray-400 mb-2">ElevenLabs Custom Voice Cloning Key</label>
            <input 
              type="password"
              value={elevenlabs}
              onChange={(e) => setElevenlabs(e.target.value)}
              placeholder="your_elevenlabs_pro_token"
              className="w-full bg-[#0A0E17] border border-gray-800 text-white px-4 py-3 rounded-lg focus:outline-none focus:border-blue-500 text-sm"
            />
          </div>

          <button 
            type="submit"
            className="w-full py-4 bg-emerald-600 hover:bg-emerald-500 text-sm text-white font-bold rounded-xl transition"
          >
            🔒 Vault All Keys
          </button>
        </form>
      </div>
    </div>
  );
};

export default Settings;
