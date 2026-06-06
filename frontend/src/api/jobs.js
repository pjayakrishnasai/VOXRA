// VOXRA Video processing and pipeline API client
const API_BASE = 'http://localhost:8000/api';

export const uploadVideo = async (file, languages, character, bgType, bgVal, token) => {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('languages', languages.join(','));
  formData.append('character', character);
  formData.append('bg_type', bgType);
  formData.append('bg_val', bgVal);

  const res = await fetch(`${API_BASE}/upload`, {
    method: 'POST',
    headers: { 'Authorization': `Bearer ${token}` },
    body: formData
  });
  if (!res.ok) throw new Error('Video upload failed.');
  return res.json();
};

export const getJobs = async (token) => {
  const res = await fetch(`${API_BASE}/jobs`, {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  if (!res.ok) throw new Error('Failed to retrieve jobs list.');
  return res.json();
};

export const getJobDetails = async (id, token) => {
  const res = await fetch(`${API_BASE}/jobs/${id}`, {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  if (!res.ok) throw new Error('Failed to fetch job details.');
  return res.json();
};

export const runAICommand = async (command, jobId, currentSettings, token) => {
  const res = await fetch(`${API_BASE}/ai-command`, {
    method: 'POST',
    headers: { 
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({ command, job_id: jobId, current_settings: currentSettings })
  });
  if (!res.ok) return { updated_settings: currentSettings, explanation: 'Error communication with AI assistant.' };
  return res.json();
};
