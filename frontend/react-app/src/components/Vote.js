import React, {useState} from 'react';
import { useParams } from 'react-router-dom';
import axios from 'axios';

export default function Vote(){
  const { electionId } = useParams();
  const [candidateId, setCandidateId] = useState('');
  const [status, setStatus] = useState('');

  async function cast(){
    try{
      const res = await axios.post('/api/v1/votes', { electionId, candidateId }, { headers: { 'Idempotency-Key': Math.random().toString(36).slice(2) } });
      setStatus('Vote accepted');
    }catch(e){ setStatus('Vote failed'); }
  }

  return (
    <div>
      <h3>Cast Vote for election {electionId}</h3>
      <input placeholder="candidateId" value={candidateId} onChange={e=>setCandidateId(e.target.value)} />
      <button onClick={cast}>Cast Vote</button>
      <div>{status}</div>
    </div>
  );
}
