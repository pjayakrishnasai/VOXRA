import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useJobs } from '../context/JobContext';
import { useAuth } from '../context/AuthContext';

const Dashboard = () => {
  const { jobs, refreshJobs, uploadAndStart } = useJobs();
  const { logout, user } = useAuth();
  const navigate = useNavigate();

  const [file, setFile] = useState(null);
  const [selectedLangs, setSelectedLangs] = useState(['en', 'es']);
  const [selectedChar, setSelectedChar] = useState('Maya');
  const [bgType, setBgType] = useState('blur');
  const [uploadLoading, setUploadLoading] = useState(false);

  useEffect(() => {
    refreshJobs();
    const timer = setInterval(refreshJobs, 10000);
    return () => clearInterval(timer);
  }, []);

  const handleUpload = async (e) => {
    e.preventDefault();
    if (!file) return;
    setUploadLoading(true);
    try {
      await uploadAndStart(file, selectedLangs, selectedChar, bgType, '#1a1a2e');
      setFile(null);
      alert('🎥 Video Upload Complete! Background rendering dispatched.');
    } catch (err) {
      alert(err.message || 'Error scheduling transformation.');
    } finally {
      setUploadLoading(false);
    }
  };

  const toggleLanguage = (lang) => {
    setSelectedLangs(prev => 
      prev.includes(lang) ? prev.filter(l => l !== lang) : [...prev, lang]
    );
  };

  return (
    <div className="min-h-screen bg-[#0A0E17] text-gray-100 flex font-sans">
      {/* Left Sidebar */}
      <aside className="w-64 bg-[#141A29] border-r border-gray-800 flex flex-col justify-between p-6 shrink-0">
        <div className="space-y-8">
          <div className="flex items-center space-x-2">
            <span className="text-lg font-black text-white">VOXRA STUDIO</span>
          </div>

          <div className="space-y-2">
            <button className="w-full text-left bg-blue-600 px-4 py-3 rounded-lg text-sm font-bold text-white transition">
              🎬 Dashboard
            </button>
            <button onClick={() => alert('Razorpay portal is active under upgrade link.')} className="w-full text-left hover:bg-gray-800/40 px-4 py-3 rounded-lg text-sm text-gray-400 hover:text-white transition">
              ⭐ Upgrade to Pro
            </button>
          </div>
        </div>

        <div className="space-y-4 pb-4">
          <div className="flex items-center space-x-3 bg-gray-900/60 p-3 rounded-lg">
            <div className="w-8 h-8 rounded-full bg-blue-500/20 text-blue-500 flex items-center justify-center font-bold text-xs">AJ</div>
            <div className="text-xs truncate">
              <p className="font-bold text-white text-ellipsis overflow-hidden">{user?.name || 'Arnold'}</p>
              <p className="text-gray-500 text-ellipsis overflow-hidden">{user?.email || 'arnold@example.com'}</p>
            </div>
          </div>
          <button onClick={logout} className="w-full text-left border border-gray-800 text-xs font-semibold py-2.5 rounded-lg text-center hover:bg-red-500/10 hover:text-red-400 transition hover:border-red-500/20">
            Sign Logout
          </button>
        </div>
      </aside>

      {/* Main Container */}
      <main className="flex-grow p-8 overflow-y-auto max-w-6xl">
        <header className="flex justify-between items-center mb-10">
          <div>
            <h1 className="text-3xl font-extrabold text-white">Transformation Dashboard</h1>
            <p className="text-sm text-gray-400 mt-1">Configure and manage active localized render pipelines</p>
          </div>
        </header>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Left Column: Dispatch Panel */}
          <section className="lg:col-span-1 bg-[#141A29] border border-gray-800 p-6 rounded-2xl relative">
            <h2 className="text-md font-bold text-white mb-6">➕ Deploy Video Project</h2>
            <form onSubmit={handleUpload} className="space-y-6">
              <div>
                <label className="block text-xs font-bold uppercase tracking-wider text-gray-400 mb-3">MP4/MOV Video</label>
                <input 
                  type="file" 
                  accept="video/*"
                  onChange={(e) => setFile(e.target.files[0])}
                  className="w-full text-sm text-gray-500 file:mr-4 file:py-2.5 file:px-4 file:rounded-xl file:border-0 file:text-xs file:font-semibold file:bg-blue-600/10 file:text-blue-500 hover:file:bg-blue-600/20 file:cursor-pointer"
                />
              </div>

              <div>
                <label className="block text-xs font-bold uppercase tracking-wider text-gray-400 mb-3">AI Overlay Actor</label>
                <select 
                  value={selectedChar} 
                  onChange={(e) => setSelectedChar(e.target.value)}
                  className="w-full bg-[#0A0E17] border border-gray-800 rounded-lg py-2.5 px-3 text-sm text-white focus:outline-none focus:border-blue-500"
                >
                  <option value="Maya">Maya (Realistic Female)</option>
                  <option value="Alex">Alex (Realistic Male)</option>
                  <option value="Teacher">Teacher (Paced E-learning)</option>
                  <option value="Toon Boy">Toon Boy (Cartoon Mascot)</option>
                </select>
              </div>

              <div>
                <label className="block text-xs font-bold uppercase tracking-wider text-gray-400 mb-3">Target Languages</label>
                <div className="grid grid-cols-2 gap-2 text-xs">
                  {['en', 'es', 'hi', 'te', 'fr', 'ar'].map((lang) => (
                    <label key={lang} className="flex items-center space-x-2 bg-gray-900/60 border border-gray-800 p-2 rounded-lg cursor-pointer hover:border-gray-700">
                      <input 
                        type="checkbox" 
                        checked={selectedLangs.includes(lang)}
                        onChange={() => toggleLanguage(lang)}
                        className="rounded accent-blue-600 text-blue-600"
                      />
                      <span>{lang.toUpperCase()}</span>
                    </label>
                  ))}
                </div>
              </div>

              <button 
                type="submit"
                disabled={uploadLoading || !file}
                className="w-full py-4 bg-blue-600 hover:bg-blue-500 hover:shadow-indigo-500/20 text-sm font-bold text-white rounded-xl shadow-md transition disabled:opacity-50"
              >
                {uploadLoading ? 'Uploading Render Tracks...' : '🚀 Queue For Subtitles'}
              </button>
            </form>
          </section>

          {/* Right Column: Active Jobs */}
          <section className="lg:col-span-2 space-y-4">
            <h2 className="text-md font-bold text-white mb-6">🔄 Live Processing Streams</h2>
            
            {jobs.length === 0 ? (
              <div className="bg-[#141A29]/60 border border-gray-800 p-12 text-center rounded-2xl">
                <p className="text-sm text-gray-500">Queue is currently empty. Dispatch a file to begin.</p>
              </div>
            ) : (
              jobs.map(job => (
                <div 
                  key={job.id} 
                  onClick={() => navigate(`/editor/${job.id}`)}
                  className="bg-[#141A29] border border-gray-800 p-6 rounded-2xl hover:border-gray-700 transition cursor-pointer"
                >
                  <div className="flex justify-between items-start mb-4">
                    <div>
                      <h3 className="text-sm font-extrabold text-white">{job.filename}</h3>
                      <p className="text-xs text-gray-500 mt-1">Selected character: {job.selected_character || 'Maya'}</p>
                    </div>
                    <span className={`px-2.5 py-1 text-xs font-bold rounded ${job.status === 'done' ? 'bg-emerald-500/10 text-emerald-400' : 'bg-amber-500/10 text-amber-500'}`}>
                      {job.status.toUpperCase()}
                    </span>
                  </div>

                  <p className="text-xs text-gray-400 mb-3">{job.current_step || 'Initializing audio extraction WAV files'}</p>
                  
                  {/* Progress bar */}
                  <div className="w-full bg-[#0A0E17] h-2 rounded-full overflow-hidden">
                    <div 
                      className="bg-blue-600 h-full transition-all duration-300"
                      style={{ width: `${job.progress || 0}%` }}
                    />
                  </div>
                </div>
              ))
            )}
          </section>
        </div>
      </main>
    </div>
  );
};

export default Dashboard;
