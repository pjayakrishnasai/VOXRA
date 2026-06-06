import React, { useState, useEffect, useRef } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useJobs } from '../context/JobContext';

const Editor = () => {
  const { jobId } = useParams();
  const { activeJob, loadJobDetails, applyAICommand } = useJobs();

  const [activeTab, setActiveTab] = useState('media');
  const [rightTab, setRightTab] = useState('properties');
  const [aiInput, setAiInput] = useState('');
  const [aiLog, setAiLog] = useState('Ask AI to modify visual settings...');
  const [zoom, setZoom] = useState(50);
  
  // Audio tuning
  const [pitch, setPitch] = useState(1);
  const [speed, setSpeed] = useState(1);

  // Selector variables
  const [faceMarker, setFaceMarker] = useState(null);
  const videoRef = useRef(null);

  useEffect(() => {
    if (jobId) {
      loadJobDetails(jobId);
    }
  }, [jobId]);

  const handleMonitorClick = (e) => {
    const rect = e.target.getBoundingClientRect();
    const x = e.clientX - rect.left;
    const y = e.clientY - rect.top;
    setFaceMarker({ x, y });
    alert(`🎯 Face Tracker locked at coordinates: (${Math.round(x)}, ${Math.round(y)})`);
  };

  const submitAI = async (e) => {
    e.preventDefault();
    if (!aiInput.trim()) return;
    setAiLog('Thinking...');
    const result = await applyAICommand(aiInput, jobId, {
      selected_character: activeJob?.selected_character || 'Maya',
      background_type: activeJob?.background_type || 'blur'
    });
    setAiLog(result?.explanation || 'Done');
    setAiInput('');
  };

  return (
    <div className="min-h-screen bg-[#0A0E17] text-gray-100 flex flex-col font-sans select-none overflow-hidden h-screen">
      {/* Top Header Controls */}
      <header className="h-14 bg-[#141A29] border-b border-gray-800 flex justify-between items-center px-6 shrink-0">
        <div className="flex items-center space-x-4">
          <Link to="/dashboard" className="text-gray-400 hover:text-white transition text-xs font-semibold">◀ Back</Link>
          <span className="text-gray-600">|</span>
          <span className="text-xs font-bold text-white uppercase tracking-wider">{activeJob?.filename || 'workspace.mp4'}</span>
        </div>
        <div className="flex space-x-3">
          <button onClick={() => alert('Starting video packaging thread...')} className="px-5 py-1.5 bg-blue-600 hover:bg-blue-500 text-xs font-bold text-white rounded">
            ▶ Compile Subtitles
          </button>
        </div>
      </header>

      {/* Editor Main Section */}
      <div className="flex flex-grow overflow-hidden">
        
        {/* Left rail icons */}
        <aside className="w-16 bg-[#141A29] border-r border-gray-800 flex flex-col items-center py-4 space-y-6 shrink-0">
          <button onClick={() => setActiveTab('media')} className={`p-2.5 rounded transition ${activeTab === 'media' ? 'text-blue-500 bg-blue-500/10' : 'text-gray-500 hover:text-white'}`}>🎬</button>
          <button onClick={() => setActiveTab('character')} className={`p-2.5 rounded transition ${activeTab === 'character' ? 'text-blue-500 bg-blue-500/10' : 'text-gray-500 hover:text-white'}`}>🧑</button>
          <button onClick={() => setActiveTab('background')} className={`p-2.5 rounded transition ${activeTab === 'background' ? 'text-blue-500 bg-blue-500/10' : 'text-gray-500 hover:text-white'}`}>🖼️</button>
          <button onClick={() => setActiveTab('audio')} className={`p-2.5 rounded transition ${activeTab === 'audio' ? 'text-blue-500 bg-blue-500/10' : 'text-gray-500 hover:text-white'}`}>🎵</button>
        </aside>

        {/* Media parameters editor panel */}
        <section className="w-64 bg-[#141A29]/70 border-r border-gray-800 p-5 shrink-0 overflow-y-auto">
          {activeTab === 'media' && (
            <div className="space-y-4">
              <h3 className="text-xs font-bold uppercase tracking-wider text-blue-400">Project Files</h3>
              <div className="bg-gray-900/60 p-3 rounded-lg border border-gray-800 text-xs text-center text-gray-500">
                Uploaded Raw Video Clip
              </div>
            </div>
          )}
          {activeTab === 'character' && (
            <div className="space-y-4">
              <h3 className="text-xs font-bold uppercase tracking-wider text-blue-400">Actor selection</h3>
              <div className="space-y-2">
                {['Maya', 'Alex', 'Teacher', 'Toon Boy'].map(char => (
                  <button key={char} onClick={() => alert(`Active presenter: ${char}`)} className="w-full text-left bg-gray-900 border border-gray-800 p-3 rounded-lg hover:border-blue-500 text-xs transition">
                    👤 {char}
                  </button>
                ))}
              </div>
            </div>
          )}
          {activeTab === 'background' && (
            <div className="space-y-4">
              <h3 className="text-xs font-bold uppercase tracking-wider text-blue-400">Matte Styles</h3>
              <button className="w-full py-2.5 bg-blue-600/10 text-blue-400 border border-blue-500/20 text-xs rounded">Blur Original Vignette</button>
              <button className="w-full py-2.5 bg-gray-900 hover:bg-gray-800 text-xs rounded border border-gray-800">Office Solid Blue</button>
              <button className="w-full py-2.5 bg-gray-900 hover:bg-gray-800 text-xs rounded border border-gray-800">Gradient Forest</button>
            </div>
          )}
          {activeTab === 'audio' && (
            <div className="space-y-4">
              <h3 className="text-xs font-bold uppercase tracking-wider text-blue-400">Voice Synthesis models</h3>
              <p className="text-xs text-gray-400 leading-relaxed">Synthesizing vocal wave formats using edge-tts dialect maps.</p>
            </div>
          )}
        </section>

        {/* Center Screen and timeline */}
        <section className="flex-grow flex flex-col justify-between overflow-hidden">
          
          {/* Monitor panel viewport */}
          <div className="flex-grow flex flex-col justify-center items-center bg-[#070A11] p-6 positional relative overflow-hidden">
            <span className="absolute top-4 left-4 text-[10px] uppercase font-bold tracking-widest text-[#3D7FFF]">Studio Output Monitor</span>
            
            <div className="relative aspect-video max-w-full w-[480px] bg-black rounded-lg border border-gray-800 flex items-center justify-center cursor-crosshair">
              {/* Click listener mapping face outlines */}
              <div onClick={handleMonitorClick} className="absolute inset-0 z-10 flex items-center justify-center text-xs text-gray-500">
                [ TAPPING STAGE SCREEN TO LOCK COORDINATES ]
              </div>

              {/* Character center circle preview */}
              <div className="w-24 h-24 rounded-full bg-blue-500/20 border border-blue-500 flex items-center justify-center text-[10px] font-bold text-blue-400">
                {activeJob?.selected_character || 'Maya'} Presenter
              </div>

              {/* Subtitles Overlay */}
              <div className="absolute bottom-8 left-1/2 transform -translate-x-1/2 bg-black/60 px-4 py-1.5 rounded-lg border border-gray-800 text-[11px] font-bold text-white tracking-wide">
                Welcome to VOXRA AI local studio renderer [Subtitles - Outline 1.5]
              </div>

              {/* Visual detection point coordinate markers */}
              {faceMarker && (
                <div 
                  className="absolute w-12 h-12 rounded-full border border-emerald-500 flex items-center justify-center"
                  style={{ left: `${faceMarker.x}px`, top: `${faceMarker.y}px` }}
                >
                  <div className="w-2 h-2 rounded-full bg-emerald-500" />
                </div>
              )}
            </div>

            {/* Viewport bar progress */}
            <div className="w-[480px] mt-4 flex justify-between items-center text-xs text-gray-500">
              <div className="flex space-x-2">
                <span>◀ Skip</span>
                <span>Play/Pause</span>
                <span>Skip ▶</span>
              </div>
              <span className="font-mono text-[10px]">00:00:02:15 / 00:00:10:00</span>
            </div>
          </div>

          {/* Timeline MultiTracks tracks */}
          <div className="h-44 bg-[#141A29] border-t border-gray-800 p-4 shrink-0 flex flex-col justify-between">
            <div className="flex justify-between items-center mb-2">
              <span className="text-[10px] font-bold text-gray-500 uppercase tracking-wider">Tracks lanes</span>
              <div className="flex items-center space-x-2">
                <span className="text-[9px] text-gray-500">Zoom out</span>
                <input type="range" value={zoom} onChange={(e) => setZoom(e.target.value)} className="w-20" />
                <span className="text-[9px] text-gray-500">Zoom in</span>
              </div>
            </div>

            <div className="space-y-2 flex-grow overflow-y-auto">
              {/* Lane 1 */}
              <div className="flex items-center space-x-3">
                <span className="w-14 text-[9px] font-semibold text-gray-400">VIDEO 🎬</span>
                <div className="flex-grow bg-[#0A0E17] h-5 rounded overflow-hidden">
                  <div className="bg-blue-600/40 border border-blue-500/20 h-full w-[80%] rounded" />
                </div>
              </div>
              {/* Lane 2 */}
              <div className="flex items-center space-x-3">
                <span className="w-14 text-[9px] font-semibold text-gray-400">AVATAR 🧑</span>
                <div className="flex-grow bg-[#0A0E17] h-5 rounded overflow-hidden">
                  <div className="bg-indigo-600/40 border border-indigo-500/20 h-full w-[70%] rounded" />
                </div>
              </div>
              {/* Lane 3 */}
              <div className="flex items-center space-x-3">
                <span className="w-14 text-[9px] font-semibold text-gray-400">SUBNAME 💬</span>
                <div className="flex-grow bg-[#0A0E17] h-5 rounded overflow-hidden">
                  <div className="bg-emerald-600/40 border border-emerald-500/20 h-full w-[85%] rounded" />
                </div>
              </div>
            </div>
          </div>
        </section>

        {/* Right Tabbed Properties Settings sidebar */}
        <aside className="w-80 bg-[#141A29] border-l border-gray-800 p-5 shrink-0 overflow-y-auto">
          <div className="flex space-x-3 mb-6 border-b border-gray-800/60 pb-3">
            <button onClick={() => setRightTab('properties')} className={`text-xs font-bold tracking-wide transition ${rightTab === 'properties' ? 'text-blue-500' : 'text-gray-500 hover:text-white'}`}>Properties</button>
            <button onClick={() => setRightTab('voices')} className={`text-xs font-bold tracking-wide transition ${rightTab === 'voices' ? 'text-blue-500' : 'text-gray-500 hover:text-white'}`}>Voice pitch</button>
            <button onClick={() => setRightTab('ai')} className={`text-xs font-bold tracking-wide transition ${rightTab === 'ai' ? 'text-blue-500' : 'text-gray-500 hover:text-white'}`}>AI Command</button>
          </div>

          {rightTab === 'properties' && (
            <div className="space-y-6">
              <div>
                <h3 className="text-xs font-bold uppercase tracking-wider text-gray-400 mb-3 block">PRESENTER PROFILE</h3>
                <div className="text-xs text-gray-300">Tone setting: <span className="font-bold text-white">Maya Friendly Engaging</span></div>
              </div>
              <div>
                <h3 className="text-xs font-bold uppercase tracking-wider text-gray-400 mb-3 block">BACKGROUND COMPOSITE</h3>
                <div className="text-xs text-gray-300">Style: <span className="font-bold text-white">Original Blur Gaussian 25</span></div>
              </div>
            </div>
          )}

          {rightTab === 'voices' && (
            <div className="space-y-5">
              <div>
                <span className="text-xs font-semibold text-gray-300 block mb-2">Vocal pitch speed ({pitch}x)</span>
                <input type="range" min="0.5" max="2" step="0.1" value={pitch} onChange={(e) => setPitch(e.target.value)} className="w-full" />
              </div>
              <div>
                <span className="text-xs font-semibold text-gray-300 block mb-2">Voice pace speed ({speed}x)</span>
                <input type="range" min="0.5" max="2" step="0.1" value={speed} onChange={(e) => setSpeed(e.target.value)} className="w-full" />
              </div>
            </div>
          )}

          {rightTab === 'ai' && (
            <div className="space-y-4">
              <span className="text-xs font-bold uppercase tracking-wider text-gray-400">AI Assistant Interpreter</span>
              <p className="text-[11px] text-gray-500 leading-normal">Transmit textual requests to customize characters/background properties using Gemini interpreters.</p>
              
              <form onSubmit={submitAI} className="space-y-3">
                <textarea 
                  value={aiInput}
                  onChange={(e) => setAiInput(e.target.value)}
                  placeholder="e.g. Switch character to Alex and background Forest"
                  className="w-full bg-[#0A0E17] border border-gray-800 text-xs text-white px-3 py-2.5 rounded focus:outline-none focus:border-blue-500 h-20 resize-none transition"
                />
                <button type="submit" className="w-full py-2 bg-blue-600 hover:bg-blue-500 text-xs font-bold text-white rounded">Submit Prompt</button>
              </form>

              <div className="bg-[#0A0E17] border border-gray-800 p-3 rounded text-[11px] font-mono text-emerald-400">
                {aiLog}
              </div>
            </div>
          )}
        </aside>

      </div>
    </div>
  );
};

export default Editor;
