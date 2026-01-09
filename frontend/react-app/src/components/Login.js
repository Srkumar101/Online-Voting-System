import React, {useState} from 'react';
import axios from 'axios';

export default function Login(){
  const [email,setEmail]=useState('');
  const [phone,setPhone]=useState('');
  const [message,setMessage]=useState('');
  const [userId,setUserId]=useState('');
  const [otp,setOtp]=useState('');

  async function register(){
    try{
      const res = await axios.post('/api/v1/auth/register', { email, phone, fullName: 'Anonymous', nationalIdHash: 'hash' });
      setMessage('OTP sent. Enter code to verify.');
      setUserId(res.data.userId);
    }catch(e){ setMessage('Registration failed'); }
  }

  async function verify(){
    try{
      const res = await axios.post('/api/v1/auth/verify-otp', { userId, code: otp });
      const jwt = res.data.jwt;
      localStorage.setItem('jwt', jwt);
      axios.defaults.headers.common['Authorization'] = `Bearer ${jwt}`;
      setMessage('Verified and logged in');
    }catch(e){ setMessage('OTP verification failed'); }
  }

  return (
    <div>
      <h3>Login / Register</h3>
      <input placeholder="email" value={email} onChange={e=>setEmail(e.target.value)} />
      <input placeholder="phone" value={phone} onChange={e=>setPhone(e.target.value)} />
      <button onClick={register}>Register (send OTP)</button>
      <div>
        <input placeholder="OTP" value={otp} onChange={e=>setOtp(e.target.value)} />
        <button onClick={verify}>Verify OTP</button>
      </div>
      <div>{message}</div>
    </div>
  );
}
