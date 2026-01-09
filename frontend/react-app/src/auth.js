import axios from 'axios';

const API_BASE = process.env.REACT_APP_API_BASE || '';

export function initAuth(){
  const token = localStorage.getItem('jwt');
  if (token) axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
  axios.defaults.baseURL = API_BASE;
}

export function logout(){
  localStorage.removeItem('jwt');
  delete axios.defaults.headers.common['Authorization'];
}

export default { initAuth, logout };
