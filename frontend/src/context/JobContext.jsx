import React, { createContext, useState, useContext, useEffect } from 'react';
import { getJobs, getJobDetails, uploadVideo, runAICommand } from '../api/jobs';
import { useAuth } from './AuthContext';

const JobContext = createContext(null);

export const JobProvider = ({ children }) => {
  const [jobs, setJobs] = useState([]);
  const [activeJob, setActiveJob] = useState(null);
  const [loading, setLoading] = useState(false);
  const { token } = useAuth();

  const refreshJobs = async () => {
    if (!token) return;
    try {
      const list = await getJobs(token);
      setJobs(list);
    } catch (e) {
      console.error(e);
    }
  };

  const uploadAndStart = async (file, languages, character, bgType, bgVal) => {
    setLoading(true);
    try {
      const data = await uploadVideo(file, languages, character, bgType, bgVal, token);
      await refreshJobs();
      return data;
    } finally {
      setLoading(false);
    }
  };

  const loadJobDetails = async (id) => {
    if (!token) return;
    try {
      const detail = await getJobDetails(id, token);
      setActiveJob(detail);
      return detail;
    } catch (e) {
      console.error(e);
    }
  };

  const applyAICommand = async (command, jobId, currentSettings) => {
    if (!token) return;
    try {
      const res = await runAICommand(command, jobId, currentSettings, token);
      if (activeJob) {
        setActiveJob(prev => ({
          ...prev,
          selected_character: res.updated_settings.selected_character || prev.selected_character,
          background_type: res.updated_settings.background_type || prev.background_type,
          background_value: res.updated_settings.background_value || prev.background_value
        }));
      }
      return res;
    } catch (e) {
      console.error(e);
    }
  };

  return (
    <JobContext.Provider value={{ jobs, activeJob, loading, refreshJobs, uploadAndStart, loadJobDetails, applyAICommand }}>
      {children}
    </JobContext.Provider>
  );
};

export const useJobs = () => useContext(JobContext);
