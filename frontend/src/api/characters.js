// VOXRA Characters API client
const API_BASE = 'http://localhost:8000/api';

export const getCharacters = async () => {
  const res = await fetch(`${API_BASE}/characters`);
  if (!res.ok) throw new Error('Could not fetch actors configuration grid.');
  return res.json();
};
